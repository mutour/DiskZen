package com.diskzen.ui

import java.awt.Desktop
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path

/**
 * 与 macOS 系统交互的工具集 — 剪贴板 / Finder / 终端.
 */
object SystemActions {

    /** 把 [path] 的字符串写到剪贴板. */
    fun copyPathToClipboard(path: Path) {
        try {
            val transferable = StringSelection(path.toString())
            Toolkit.getDefaultToolkit().systemClipboard.setContents(transferable, transferable)
        } catch (_: Throwable) {
            // 剪贴板不可用时静默忽略
        }
    }

    /** 在 Finder 中显示 [path]. 文件夹直接 open, 文件 open 父目录. */
    fun revealInFinder(path: Path) {
        try {
            val target = if (Files.isDirectory(path)) path.toFile() else (path.parent ?: path).toFile()
            if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(target)
        } catch (_: Throwable) {
            // 忽略
        }
    }

    /**
     * 在 macOS 终端打开 [path]. 文件夹直接 cd, 文件 cd 到父目录.
     * 用 `open -a Terminal <dir>`.
     */
    fun openInTerminal(path: Path) {
        try {
            val target = if (Files.isDirectory(path)) path else (path.parent ?: path)
            ProcessBuilder("open", "-a", "Terminal", target.toString()).start()
        } catch (_: IOException) {
            // 忽略
        } catch (_: Throwable) {
            // 忽略
        }
    }

    /**
     * 把 [path] 移到系统垃圾桶 (~/.Trash). 用户可在 Finder 「放回」恢复.
     * 走 JDK 9+ [Desktop.moveToTrash], 是 macOS 原生 Finder API, 保留 "Put back" 元数据.
     *
     * 返回 true 表示移动成功; 失败 (平台不支持 / 文件被占用 / 权限不足) 返回 false.
     */
    fun moveToSystemTrash(path: Path): Boolean {
        return try {
            if (Desktop.isDesktopSupported() &&
                Desktop.getDesktop().isSupported(Desktop.Action.MOVE_TO_TRASH)
            ) {
                Desktop.getDesktop().moveToTrash(path.toFile())
            } else {
                false
            }
        } catch (_: Throwable) {
            false
        }
    }

    /**
     * macOS Quick Look — 弹原生预览窗口 (空格在 Finder 一样的体验).
     * 命令: `qlmanage -p <path>`. 阻塞直到关闭, 所以异步起.
     */
    fun openQuickLook(path: Path) {
        try {
            ProcessBuilder("qlmanage", "-p", path.toString())
                .redirectErrorStream(true)
                .start()
        } catch (_: Throwable) {
            // 忽略 (非 macOS / 没装 qlmanage 直接吞)
        }
    }
}
