package com.diskzen.domain.model

import com.diskzen.ui.theme.FileKind
import java.nio.file.Path

/**
 * 浏览器列表中的一行. 不可变, 可被 Compose 安全 diff.
 *
 * @param path     绝对路径
 * @param name     展示名 (Path.fileName.toString)
 * @param size     字节数. 文件夹在 M1 阶段为 0 (尚未递归累加), 文件直接为 attr.size()
 * @param isDir    是否文件夹
 * @param sizePending 文件夹大小是否还在计算中 (M2 引入异步累加后区分用)
 * @param kind     UI 用的类型, 决定颜色与图标
 * @param modifiedMs 最后修改时间, ms since epoch
 */
data class FileItem(
    val path: Path,
    val name: String,
    val size: Long,
    val isDir: Boolean,
    val sizePending: Boolean = false,
    val kind: FileKind,
    val modifiedMs: Long,
) {
    /** 用作 Compose LazyColumn 的稳定 key. */
    val id: String get() = path.toString()
    val hasChildren: Boolean get() = isDir
}
