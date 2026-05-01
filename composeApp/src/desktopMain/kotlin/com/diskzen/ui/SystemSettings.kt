package com.diskzen.ui

import java.awt.Desktop
import java.net.URI

/**
 * 一键跳转到 macOS 系统设置 → 隐私与安全 → 完全磁盘访问 (Full Disk Access).
 *
 * 用 `x-apple.systempreferences:` URL scheme. 现代 macOS (Ventura+) 仍支持.
 * 不可用时退化到打开通用的"隐私与安全"面板.
 */
object SystemSettings {

    private const val FULL_DISK_ACCESS_URL =
        "x-apple.systempreferences:com.apple.settings.PrivacySecurity.extension?Privacy_AllFiles"
    private const val PRIVACY_FALLBACK_URL =
        "x-apple.systempreferences:com.apple.preference.security"

    /** 打开"完全磁盘访问"设置面板. */
    fun openFullDiskAccess() {
        if (!Desktop.isDesktopSupported()) return
        val desktop = Desktop.getDesktop()
        if (!desktop.isSupported(Desktop.Action.BROWSE)) return
        try {
            desktop.browse(URI(FULL_DISK_ACCESS_URL))
        } catch (_: Throwable) {
            try {
                desktop.browse(URI(PRIVACY_FALLBACK_URL))
            } catch (_: Throwable) { /* 忽略 */ }
        }
    }
}
