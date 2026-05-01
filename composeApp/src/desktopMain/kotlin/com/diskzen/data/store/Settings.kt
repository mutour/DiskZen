package com.diskzen.data.store

import java.util.prefs.Preferences

/**
 * 用户偏好设置. 用 java.util.prefs 持久化到 ~/Library/Preferences/com.diskzen.app.plist (macOS).
 *
 * 不在 AppState 里直接 read/write — UI 层调本对象.
 */
object Settings {

    private val prefs: Preferences = Preferences.userRoot().node("com/diskzen/app")

    enum class ThemeMode { System, Light, Dark }
    enum class Retention(val days: Int) { Day1(1), Day7(7), Day30(30), Never(-1) }

    private const val KEY_THEME = "theme"
    private const val KEY_RETENTION = "trash_retention_days"
    private const val KEY_SHOW_HIDDEN = "show_hidden"
    private const val KEY_SKIP_SYSTEM = "skip_system_dirs"

    var theme: ThemeMode
        get() = ThemeMode.entries.firstOrNull { it.name == prefs.get(KEY_THEME, ThemeMode.System.name) }
            ?: ThemeMode.System
        set(value) = prefs.put(KEY_THEME, value.name)

    var retentionDays: Int
        get() = prefs.getInt(KEY_RETENTION, 7)
        set(value) = prefs.putInt(KEY_RETENTION, value)

    var showHidden: Boolean
        get() = prefs.getBoolean(KEY_SHOW_HIDDEN, false)
        set(value) = prefs.putBoolean(KEY_SHOW_HIDDEN, value)

    var skipSystemDirs: Boolean
        get() = prefs.getBoolean(KEY_SKIP_SYSTEM, true)
        set(value) = prefs.putBoolean(KEY_SKIP_SYSTEM, value)
}
