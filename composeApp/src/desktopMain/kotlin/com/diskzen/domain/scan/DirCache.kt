package com.diskzen.domain.scan

import com.diskzen.data.store.DiskZenDb
import com.diskzen.domain.model.FileItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.nio.file.Path

/**
 * 进程内目录扫描缓存. 两级:
 *  - L1: in-memory LRU (LinkedHashMap accessOrder=true), 上限 [MAX_ENTRIES] 256.
 *  - L2: SQLite (DiskZenDb), 应用关掉再开仍有效, 不重扫历史目录.
 *
 * 读: get() 命中 L1 直接返回; UI 想找回 L2 数据用 [loadFromDb] (suspend, IO scheduler).
 * 写: 写 L1 立即返回 (不阻塞 UI); fire-and-forget launch 在 [dbScope] 串行写 DB.
 *
 * limitedParallelism(1) 让所有 DB 写按顺序执行, 避免 SQLite 多 Connection 写冲突.
 *
 * 语义:
 *  - 每条 entry = 某 Path 的"一级子项快照".
 *  - 文件: size = attr.size(), sizePending=false.
 *  - 文件夹: sizePending=true 表示还没递归累加; sizePending=false 时 size 为递归后的真值.
 *  - Refresh -> [invalidateRecursive] 清 L1 + L2 的目标 + 所有后代 entry.
 */
object DirCache {
    private const val MAX_ENTRIES = 256

    /** accessOrder=true 让 get/put 触发 LRU 重排; removeEldestEntry 控制上限. */
    private val map: MutableMap<Path, List<FileItem>> =
        object : LinkedHashMap<Path, List<FileItem>>(64, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Path, List<FileItem>>?): Boolean {
                return size > MAX_ENTRIES
            }
        }

    private val lock = Any()

    /** 单线程 DB 写 scope, 串行化所有 SQLite 写, 避免冲突. */
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val dbScope = CoroutineScope(SupervisorJob() + Dispatchers.IO.limitedParallelism(1))

    /** 命中 L1 直接返回; 不查 L2. */
    fun get(path: Path): List<FileItem>? = synchronized(lock) { map[path] }

    /**
     * L1 miss 时由 Scanner 调用: 异步从 DB 读, 命中后写回 L1.
     * 没数据返回 null. 不抛异常 (DB 故障静默忽略, 退化为重扫).
     */
    suspend fun loadFromDb(path: Path): List<FileItem>? {
        val items = withContext(Dispatchers.IO) {
            runCatching { DiskZenDb.getByParent(path.toString()) }.getOrDefault(emptyList())
        }
        if (items.isEmpty()) return null
        synchronized(lock) { map[path] = items }
        return items
    }

    /** 写入或覆盖一级子项快照. L1 即时, L2 异步. */
    fun put(path: Path, items: List<FileItem>) {
        synchronized(lock) { map[path] = items }
        dbScope.launch {
            runCatching { DiskZenDb.replaceByParent(path.toString(), items) }
        }
    }

    /**
     * 把 [parent] 下匹配 [childPath] 的子项 size 落定 (sizePending=false).
     * 若该 entry 已被 invalidate 或换了内容, L1 静默忽略 (避免被取消的旧 worker 写脏数据).
     * L2 不论 L1 命中, 都尝试更新一行 (UPDATE WHERE 没匹配自动 no-op).
     */
    fun finalizeChildSize(parent: Path, childPath: Path, newSize: Long) {
        synchronized(lock) {
            val cur = map[parent]
            if (cur != null) {
                val idx = cur.indexOfFirst { it.path == childPath }
                if (idx >= 0) {
                    val item = cur[idx]
                    if (item.sizePending || item.size != newSize) {
                        val updated = cur.toMutableList().also {
                            it[idx] = item.copy(size = newSize, sizePending = false)
                        }
                        map[parent] = updated
                    }
                }
            }
        }
        dbScope.launch {
            runCatching { DiskZenDb.finalizeChildSize(parent.toString(), childPath.toString(), newSize) }
        }
    }

    /**
     * 失效目标 + 所有后代 entry. L1 + L2 同步清.
     * 用 Path.startsWith 判断后代关系, 避免 "/foo" 误匹配 "/foobar".
     */
    fun invalidateRecursive(path: Path) {
        synchronized(lock) {
            val keys = map.keys.filter { it == path || it.startsWith(path) }
            keys.forEach { map.remove(it) }
        }
        dbScope.launch {
            runCatching { DiskZenDb.deleteRecursive(path.toString()) }
        }
    }
}
