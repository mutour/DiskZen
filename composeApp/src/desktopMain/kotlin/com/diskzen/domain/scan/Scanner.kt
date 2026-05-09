package com.diskzen.domain.scan

import com.diskzen.domain.model.FileItem
import com.diskzen.domain.model.KindResolver
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import java.nio.file.AccessDeniedException
import java.nio.file.Files
import java.nio.file.LinkOption
import java.nio.file.NoSuchFileException
import java.nio.file.NotDirectoryException
import java.nio.file.Path
import java.nio.file.attribute.BasicFileAttributes
import kotlin.io.path.name

/**
 * 扫描器.
 *
 * 1) [listChildren]   — 立即返回当前目录直接子项 (PRD 3.2 第一阶段).
 *    文件大小直接读 attr; 文件夹大小先填 0, sizePending = true.
 *
 * 2) [scanWithSizes]  — Flow 形式的渐进扫描:
 *    a) 第一帧立即推送一级子项 (同 listChildren)
 *    b) 后续每完成一个文件夹的递归累加, 推送一帧新列表 (该项 size 更新, sizePending=false)
 *    c) 全部算完后 Flow close
 *
 *    UI 把 Flow collect 到 SnapshotStateList 即可看到列表逐行刷新.
 *
 * 异常处理 (PRD 5.2 安全): 单条目失败 (AccessDenied / NoSuchFile / 其他) 静默跳过,
 * 但调用方可以通过 [scanWithSizes] 第一帧推送的 [ScanFrame.permissionDenied] 判断
 * 是否整个目录都打不开 → 上层显示权限横幅.
 */
object Scanner {

    /** 第一阶段同步列举 — 用于已经知道目录可读时的 fast path. */
    fun listChildren(root: Path): List<FileItem> = readChildren(root).items

    /**
     * 带渐进式大小累加的扫描. 在 IO 派发器执行.
     *
     * 缓存语义 (DirCache):
     *  - 命中 cache: 第 1 帧立即用 cache 的快照 emit (秒回 UI), 然后只对 sizePending 的项续算.
     *  - 未命中: 走 readChildren 落库, 再按 pending 项依次递归.
     *  - 每完成一个 subdir, 立刻 finalizeChildSize 写回 cache; coroutine 被 cancel 时
     *    已落定的 subdir 不会丢, 下次进入同一目录可秒开 (并跳过已算的项).
     *
     * 推流模型:
     *  - 第 1 帧: 一级子项快照 (含 cache 中已知的 final size)
     *  - 第 N+1 帧: 每完成一个 pending folder 的递归累加, 整列重新发出
     *  - 最后一帧: 所有 folder 都算完, sizePending 全部 false (除非中途 cancel)
     */
    fun scanWithSizes(root: Path): Flow<ScanFrame> = channelFlow {
        // 1) 取或建一级子项快照. 优先 L1 (memory), miss 时 fallback L2 (SQLite).
        val cached = DirCache.get(root) ?: DirCache.loadFromDb(root)
        var current: List<FileItem>
        if (cached != null) {
            current = cached
            send(ScanFrame(items = current, permissionDenied = false))
        } else {
            val first = readChildren(root)
            if (first.permissionDenied || first.items.isEmpty()) {
                if (!first.permissionDenied) DirCache.put(root, first.items)
                send(first)
                return@channelFlow
            }
            DirCache.put(root, first.items)
            current = first.items
            send(first)
        }

        // 2) 找出所有仍 pending 的 folder, 并发扫描 (上限 [MAX_PARALLEL_SCANS]).
        //    一个慢目录 (e.g. ~/Library) 不再卡住其它项 — 同时最多 N 个 subdir 在算.
        //    [mutex] 保护共享 [current] + [send] 顺序; [semaphore] 控制并发上限.
        val pendingIndices = current.withIndex()
            .filter { (_, it) -> it.isDir && it.sizePending }
            .map { it.index }
        if (pendingIndices.isEmpty()) return@channelFlow

        val mutex = Mutex()
        val semaphore = Semaphore(MAX_PARALLEL_SCANS)

        coroutineScope {
            for (idx in pendingIndices) {
                launch {
                    semaphore.withPermit {
                        val itemAtStart = current.getOrNull(idx) ?: return@withPermit
                        if (!itemAtStart.isDir || !itemAtStart.sizePending) return@withPermit
                        val itemPath = itemAtStart.path

                        val total = recursiveSize(itemPath) { running ->
                            // 用当前累计值刷新该项 size, 仍 sizePending=true (UI 显示 "1.2 GB…")
                            val frame = mutex.withLock {
                                if (idx < current.size && current[idx].path == itemPath) {
                                    current = current.toMutableList().also { list ->
                                        list[idx] = list[idx].copy(size = running, sizePending = true)
                                    }
                                    ScanFrame(items = current, permissionDenied = false)
                                } else null
                            }
                            // send 在 lock 外 — 避免 channel rendezvous 阻塞其它 worker 拿锁
                            if (frame != null) send(frame)
                        }

                        DirCache.finalizeChildSize(root, itemPath, total)
                        val frame = mutex.withLock {
                            if (idx < current.size && current[idx].path == itemPath) {
                                current = current.toMutableList().also { list ->
                                    list[idx] = list[idx].copy(size = total, sizePending = false)
                                }
                                ScanFrame(items = current, permissionDenied = false)
                            } else null
                        }
                        if (frame != null) send(frame)
                    }
                }
            }
        }
    }.flowOn(Dispatchers.IO)

    // ── 实现 ──

    private fun readChildren(root: Path): ScanFrame {
        if (!Files.isDirectory(root, LinkOption.NOFOLLOW_LINKS)) {
            return ScanFrame(items = emptyList(), permissionDenied = false)
        }
        val out = ArrayList<FileItem>()
        try {
            Files.newDirectoryStream(root).use { stream ->
                for (entry in stream) {
                    val it = toItemSafe(entry) ?: continue
                    out += it
                }
            }
        } catch (_: AccessDeniedException) {
            return ScanFrame(items = emptyList(), permissionDenied = true)
        } catch (_: SecurityException) {
            return ScanFrame(items = emptyList(), permissionDenied = true)
        } catch (_: NotDirectoryException) {
            return ScanFrame(items = emptyList(), permissionDenied = false)
        } catch (_: NoSuchFileException) {
            return ScanFrame(items = emptyList(), permissionDenied = false)
        }
        // 这里只需稳定的初始顺序; 真正按 user sort 排是 AppState.startColumnScan 收到帧后做的
        return ScanFrame(items = sort(out), permissionDenied = false)
    }

    private fun toItemSafe(p: Path): FileItem? = try {
        val attr = Files.readAttributes(p, BasicFileAttributes::class.java, LinkOption.NOFOLLOW_LINKS)
        val isDir = attr.isDirectory
        FileItem(
            path = p,
            name = p.name,
            size = if (isDir) 0L else attr.size(),
            isDir = isDir,
            sizePending = isDir,
            kind = KindResolver.fromName(p.name, isDir),
            modifiedMs = attr.lastModifiedTime().toMillis(),
        )
    } catch (_: AccessDeniedException) {
        null
    } catch (_: SecurityException) {
        null
    } catch (_: NoSuchFileException) {
        null
    } catch (_: Throwable) {
        null
    }

    /**
     * 递归累加文件夹大小. 单线程深度优先, 避免并发 IO 在同一磁盘上抢占.
     * 跳过符号链接 (LinkOption.NOFOLLOW_LINKS) 避免环路.
     *
     * [onIntermediate] 给调用方汇报"当前累计值"用, **时间窗节流**:
     * 至少距上次回调 [EMIT_INTERVAL_NANOS] (250ms) 才再 emit 一次.
     * 这样大目录里不会每秒 emit 几千次 -> 减少 Compose snapshot churn 与 List rebuild.
     */
    private suspend fun recursiveSize(
        root: Path,
        onIntermediate: suspend (Long) -> Unit = {},
    ): Long {
        var total = 0L
        var lastEmitNanos = System.nanoTime()
        val stack = ArrayDeque<Path>()
        stack.addLast(root)
        while (stack.isNotEmpty()) {
            val p = stack.removeLast()
            try {
                val attr = Files.readAttributes(p, BasicFileAttributes::class.java, LinkOption.NOFOLLOW_LINKS)
                when {
                    attr.isSymbolicLink -> Unit  // 跳过软链
                    attr.isDirectory -> {
                        try {
                            Files.newDirectoryStream(p).use { ds ->
                                for (child in ds) stack.addLast(child)
                            }
                        } catch (_: AccessDeniedException) { /* 子树读不到, 跳过 */ }
                          catch (_: SecurityException) { /* 同上 */ }
                          catch (_: NoSuchFileException) { /* 同上 */ }
                    }
                    else -> total += attr.size()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                // 单条目异常忽略, 继续算其他的
            }
            val now = System.nanoTime()
            if (now - lastEmitNanos >= EMIT_INTERVAL_NANOS) {
                onIntermediate(total)
                lastEmitNanos = now
            }
        }
        return total
    }

    /** 250ms 的时间窗 — UI 看上去仍是流畅"数字往上跳", 但 emit 频率降一个数量级. */
    private const val EMIT_INTERVAL_NANOS: Long = 250L * 1_000_000L

    /**
     * 单次 [scanWithSizes] 的并发 subdir 扫描上限.
     *
     * 4 是 SSD/NVMe 上的甜蜜点 — 太低 (1) 一个慢目录卡死其他, 太高 (>8) 在 HDD 上抢
     * 磁盘头, 在 SSD 上 GC/分配压力大. 之后想暴露到 Settings 改这一个 const 即可.
     */
    private const val MAX_PARALLEL_SCANS: Int = 4

    /**
     * 默认排序: 大小降序. sizePending 的项不再强制下沉 — 这样递归扫描中
     * 累计大小不断增长的目录, 可以自然往上冒, 用户能直观看到扫描进度.
     */
    fun sort(
        items: List<FileItem>,
        key: SortKey = SortKey.Size,
        order: SortOrder = SortOrder.Desc,
    ): List<FileItem> {
        val byKey: Comparator<FileItem> = when (key) {
            SortKey.Size -> if (order == SortOrder.Desc)
                compareByDescending { it.size }
            else
                compareBy { it.size }
            SortKey.Name -> if (order == SortOrder.Asc)
                compareBy { it.name.lowercase() }
            else
                compareByDescending { it.name.lowercase() }
            SortKey.Modified -> if (order == SortOrder.Desc)
                compareByDescending { it.modifiedMs }
            else
                compareBy { it.modifiedMs }
        }
        return items.sortedWith(byKey.thenBy { it.name.lowercase() })
    }
}

/** 排序字段. */
enum class SortKey { Size, Name, Modified }

/** 升降序. */
enum class SortOrder { Asc, Desc }

/**
 * 扫描帧.
 *
 * @param items            当前列表快照
 * @param permissionDenied 整个目录读不开 (例如未授予 Full Disk Access)
 */
data class ScanFrame(
    val items: List<FileItem>,
    val permissionDenied: Boolean,
)
