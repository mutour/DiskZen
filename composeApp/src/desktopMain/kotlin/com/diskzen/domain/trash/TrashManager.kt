package com.diskzen.domain.trash

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.IOException
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import java.util.UUID
import kotlin.io.path.isDirectory
import kotlin.io.path.name

/**
 * 软删除回收站 (PRD F-04 / F-05).
 *
 * 实现策略:
 *  - 删除 = 把文件 / 文件夹 move 到 ~/Library/Application Support/DiskZen/Trash/<uuid>/
 *    每次删除一个独立 UUID 子目录, 避免名字冲突
 *  - 子目录里写 meta.json 记录原路径 / 删除时间 / 大小 / 类型
 *  - 跨卷 move 失败时退化成 copy + delete (PRD 风险表第 2 行)
 *  - 永久删除 (purge) 由调用方决定时机, 这里只提供 [purgeExpired] 工具
 *
 * 该类是无状态的 (只读 trash root 文件系统), 线程安全交给调用方 (Dispatchers.IO).
 */
class TrashManager(
    private val trashRoot: Path = defaultTrashRoot(),
    private val retentionMs: Long = DEFAULT_RETENTION_MS,
) {

    init {
        Files.createDirectories(trashRoot)
    }

    /**
     * 把 [src] 软删除到回收站. 返回 trash 入口 (用于撤回).
     * 若 src 不存在或删除失败, 抛出对应异常 (调用方负责吞).
     */
    fun moveIn(src: Path, knownSizeBytes: Long? = null): TrashEntry {
        require(Files.exists(src)) { "src does not exist: $src" }

        val id = UUID.randomUUID().toString()
        val box = trashRoot.resolve(id)
        Files.createDirectory(box)

        val payloadName = src.fileName?.toString() ?: "item"
        val payload = box.resolve(payloadName)

        // move 优先, 跨卷失败时回退到 copy + delete
        try {
            Files.move(src, payload, StandardCopyOption.ATOMIC_MOVE)
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(src, payload)
        } catch (_: IOException) {
            // 跨卷或权限问题, 走 copy + delete
            copyTree(src, payload)
            deleteTree(src)
        }

        val meta = TrashMeta(
            id = id,
            originalPath = src.toString(),
            originalName = payloadName,
            deletedAtMs = System.currentTimeMillis(),
            isDir = payload.isDirectory(),
            sizeBytes = knownSizeBytes,
        )
        Files.writeString(box.resolve(META_NAME), JSON.encodeToString(TrashMeta.serializer(), meta))
        return TrashEntry(meta = meta, box = box, payload = payload)
    }

    /**
     * 从 trash 恢复 [entry] 到原路径. 若原路径已存在, 追加 ` (1)` 后缀直到不冲突.
     * 返回最终落地的路径.
     */
    fun restore(entry: TrashEntry): Path {
        val originalPath = Paths.get(entry.meta.originalPath)
        val target = uniqueDest(originalPath)
        // 确保父目录存在
        target.parent?.let { Files.createDirectories(it) }
        try {
            Files.move(entry.payload, target, StandardCopyOption.ATOMIC_MOVE)
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(entry.payload, target)
        } catch (_: IOException) {
            copyTree(entry.payload, target)
            deleteTree(entry.payload)
        }
        // 删掉 box (meta.json + 已为空)
        deleteTree(entry.box)
        return target
    }

    /** 永久删除单个 entry (清空保险箱时调用). */
    fun purge(entry: TrashEntry) {
        deleteTree(entry.box)
    }

    /** 把保险箱 entry 整个盒子移到系统垃圾桶. Finder 放回时可恢复到 DiskZen 保险箱. */
    fun moveToSystemTrash(entry: TrashEntry, moveToTrash: (Path) -> Boolean): Boolean {
        return moveToTrash(entry.box)
    }

    /** 列出所有 trash entry (按删除时间倒序). */
    fun list(): List<TrashEntry> {
        if (!Files.isDirectory(trashRoot)) return emptyList()
        return Files.list(trashRoot).use { stream ->
            stream
                .filter { Files.isDirectory(it) }
                .map(::loadEntry)
                .filter { it != null }
                .map { it!! }
                .toList()
        }.sortedByDescending { it.meta.deletedAtMs }
    }

    /** 清理超过保留期的条目, 返回被清理的数量. */
    fun purgeExpired(now: Long = System.currentTimeMillis()): Int {
        if (retentionMs <= 0) return 0
        var n = 0
        for (entry in list()) {
            if (now - entry.meta.deletedAtMs > retentionMs) {
                purge(entry)
                n++
            }
        }
        return n
    }

    /** 当前条目数 — 供 sidebar 徽章. */
    fun count(): Int = list().size

    // ── 实现细节 ──────────────────────────────────────────

    private fun loadEntry(box: Path): TrashEntry? = try {
        val metaFile = box.resolve(META_NAME)
        if (!Files.exists(metaFile)) return null
        val meta = JSON.decodeFromString(TrashMeta.serializer(), Files.readString(metaFile))
        // 找 payload (除 meta.json 外唯一的子项)
        val payload = Files.list(box).use { stream ->
            stream.filter { it.name != META_NAME }.findFirst().orElse(null)
        } ?: return null
        TrashEntry(meta = meta, box = box, payload = payload)
    } catch (_: Throwable) {
        null
    }

    private fun uniqueDest(target: Path): Path {
        if (!Files.exists(target)) return target
        val parent = target.parent ?: return target
        val baseName = target.fileName.toString()
        val (stem, ext) = splitExt(baseName)
        var i = 1
        while (true) {
            val candidate = parent.resolve("$stem ($i)$ext")
            if (!Files.exists(candidate)) return candidate
            i++
        }
    }

    private fun splitExt(name: String): Pair<String, String> {
        val dot = name.lastIndexOf('.')
        return if (dot <= 0) name to "" else name.substring(0, dot) to name.substring(dot)
    }

    private fun copyTree(src: Path, dst: Path) {
        if (Files.isDirectory(src)) {
            Files.createDirectories(dst)
            Files.list(src).use { ds ->
                for (child in ds) {
                    copyTree(child, dst.resolve(child.fileName))
                }
            }
        } else {
            Files.copy(src, dst, StandardCopyOption.COPY_ATTRIBUTES)
        }
    }

    private fun deleteTree(p: Path) {
        if (!Files.exists(p)) return
        if (Files.isDirectory(p)) {
            Files.list(p).use { ds ->
                for (child in ds) deleteTree(child)
            }
        }
        try {
            Files.delete(p)
        } catch (_: Throwable) {
            // 忽略, 单个文件失败不阻塞整棵
        }
    }

    companion object {
        private const val META_NAME = "meta.json"
        private val JSON = Json { prettyPrint = true; ignoreUnknownKeys = true }

        /** PRD F-06: 默认 7 天保留. */
        const val DEFAULT_RETENTION_MS: Long = 7L * 24 * 60 * 60 * 1000

        fun defaultTrashRoot(): Path {
            val home = System.getProperty("user.home") ?: "."
            return Paths.get(home, "Library", "Application Support", "DiskZen", "Trash")
        }
    }
}

/** 回收站元数据, 写入 meta.json. */
@Serializable
data class TrashMeta(
    val id: String,
    val originalPath: String,
    val originalName: String,
    val deletedAtMs: Long,
    val isDir: Boolean,
    val sizeBytes: Long? = null,
)

/** 内存中的 trash 入口. */
data class TrashEntry(
    val meta: TrashMeta,
    val box: Path,
    val payload: Path,
)
