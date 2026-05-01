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
}
