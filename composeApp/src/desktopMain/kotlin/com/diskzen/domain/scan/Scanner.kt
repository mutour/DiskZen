package com.diskzen.domain.scan

import com.diskzen.domain.model.FileItem
import com.diskzen.domain.model.KindResolver
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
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
     * 推流模型:
     *  - 第 1 帧: 一级子项 (folder size = 0, sizePending = true)
     *  - 第 N+1 帧: 每完成一个 folder 的递归累加, 整列重新发出 (该项 size 已填)
     *  - 最后一帧: 所有 folder 都算完, sizePending 全部 false
     *
     * 选 conflate 不会丢"算完"事件因为我们每次发的是完整列表 (immutable).
     */
    fun scanWithSizes(root: Path): Flow<ScanFrame> = flow {
        val first = readChildren(root)
        emit(first)

        if (first.permissionDenied || first.items.isEmpty()) return@flow

        // 复制一份可变列表用于增量更新
        var current = first.items
        emit(ScanFrame(items = current, permissionDenied = false))

        for ((idx, item) in current.withIndex()) {
            if (!item.isDir) continue
            val total = recursiveSize(item.path)
            // 替换该位置的 item, sizePending = false
            current = current.toMutableList().also {
                it[idx] = item.copy(size = total, sizePending = false)
            }
            emit(ScanFrame(items = current, permissionDenied = false))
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
     */
    private fun recursiveSize(root: Path): Long {
        var total = 0L
        // 用 Files.walk 同样会跳过 NOFOLLOW; 但 walk 读不到所有 attr, 自己迭代更可控.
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
        }
        return total
    }

    /**
     * 默认排序: 大小降序; sizePending 的项 (文件夹尚未算完) 排在最后.
     * 用户可通过 [SortKey] / [SortOrder] 切换.
     */
    fun sort(
        items: List<FileItem>,
        key: SortKey = SortKey.Size,
        order: SortOrder = SortOrder.Desc,
    ): List<FileItem> {
        // 第一优先: 已知大小的优先 (避免 pending 项乱跳)
        val pendingFirst = compareByDescending<FileItem> { !it.sizePending }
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
        return items.sortedWith(pendingFirst.then(byKey).thenBy { it.name.lowercase() })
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
