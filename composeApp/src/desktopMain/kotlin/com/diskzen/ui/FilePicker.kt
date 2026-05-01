package com.diskzen.ui

import java.awt.FileDialog
import java.awt.Frame
import java.io.File
import java.nio.file.Path
import javax.swing.JFileChooser
import javax.swing.UIManager

/**
 * 选目录的小封装. macOS 上优先使用 AWT FileDialog (会调起原生 NSOpenPanel),
 * 设置 system property `apple.awt.fileDialogForDirectories=true` 后, FileDialog
 * 会以"选目录"模式显示. 失败回退到 Swing JFileChooser.
 *
 * 必须在 EDT (Swing event dispatch thread) 调用以避免黑屏 / 卡死.
 *
 * 对话框标题由调用方 (composable) 从 strings.xml 解析后传入, 保证文案不写死在代码里.
 */
object FilePicker {

    fun chooseDirectory(title: String, initial: Path? = null): Path? {
        val osName = System.getProperty("os.name", "").lowercase()
        return if (osName.contains("mac")) {
            chooseWithAwt(title, initial)
        } else {
            chooseWithSwing(title, initial)
        }
    }

    private fun chooseWithAwt(title: String, initial: Path?): Path? {
        // macOS 下, FileDialog 在该 property 为 true 时变成"选目录"模式
        System.setProperty("apple.awt.fileDialogForDirectories", "true")
        val dlg = FileDialog(null as Frame?, title, FileDialog.LOAD)
        if (initial != null) dlg.directory = initial.toString()
        dlg.isVisible = true
        val dir = dlg.directory
        val file = dlg.file
        return when {
            dir != null && file != null -> File(dir, file).toPath()
            dir != null -> File(dir).toPath()
            else -> null
        }
    }

    private fun chooseWithSwing(title: String, initial: Path?): Path? {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName())
        } catch (_: Throwable) {
            // 用默认 LAF
        }
        val chooser = JFileChooser().apply {
            fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
            dialogTitle = title
            if (initial != null) currentDirectory = initial.toFile()
        }
        val result = chooser.showOpenDialog(null)
        return if (result == JFileChooser.APPROVE_OPTION) chooser.selectedFile?.toPath() else null
    }
}
