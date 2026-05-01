package com.diskzen.domain.scan

import com.diskzen.domain.model.FileItem
import com.diskzen.domain.model.KindResolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.attribute.BasicFileAttributes
import kotlin.io.path.name

/**
 * M1 扫描器: 仅做"列出当前目录直接子项", 文件夹大小不递归累加.
 *
 * 第二阶段 (M2) 会接入 Flow 增量推送, 现在为了简单返回 List.
 * 异常 (符号链接、权限不足、特殊文件) 静默跳过, 与 PRD 3.2 一致.
 */
object Scanner {

    /**
     * 列出 [root] 下的直接子项. 阻塞 IO, 调用方需切到 Dispatchers.IO.
     */
    suspend fun listChildren(root: Path): List<FileItem> = withContext(Dispatchers.IO) {
        if (!Files.isDirectory(root)) return@withContext emptyList()
        val out = mutableListOf<FileItem>()
        Files.newDirectoryStream(root).use { stream ->
            for (entry in stream) {
                try {
                    out += toItem(entry)
                } catch (_: Throwable) {
                    // 单条目失败不影响整次列举
                }
            }
        }
        // 默认大小降序; 文件夹大小未计算时排在前面 (按设计稿"folder 也按 size 排序")
        out.sortedWith(compareByDescending<FileItem> { it.size }.thenBy { it.name.lowercase() })
    }

    private fun toItem(p: Path): FileItem {
        val attr = Files.readAttributes(p, BasicFileAttributes::class.java)
        val isDir = attr.isDirectory
        val size = if (isDir) 0L else attr.size()
        return FileItem(
            path = p,
            name = p.name,
            size = size,
            isDir = isDir,
            sizePending = isDir, // M1: 文件夹大小尚未计算
            kind = KindResolver.fromName(p.name, isDir),
            modifiedMs = attr.lastModifiedTime().toMillis(),
        )
    }
}
