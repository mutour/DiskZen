package com.diskzen.ui.theme

import kotlin.math.ln
import kotlin.math.pow

/**
 * 文件大小格式化, 与 design/data.js 中 fmtSize 行为对齐.
 * 输入: 字节数 (Long)
 * 输出: 1.5 GB / 320 MB / 12 KB / 540 B
 */
fun formatBytes(bytes: Long): String {
    if (bytes < 0) return "—"
    if (bytes == 0L) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB", "TB", "PB")
    val base = 1024.0
    val exp = (ln(bytes.toDouble()) / ln(base)).toInt().coerceIn(0, units.lastIndex)
    val value = bytes / base.pow(exp.toDouble())
    val precision = when {
        exp == 0 -> 0
        value >= 100 -> 0
        value >= 10 -> 1
        else -> 1
    }
    val str = if (precision == 0) "%.0f".format(value) else "%.${precision}f".format(value)
    return "$str ${units[exp]}"
}

/**
 * 设计稿中大多数大小用 GB 浮点表示 (例如 62.3GB). 这里复刻只显示数字的版本.
 */
fun formatGB(bytes: Long): String {
    val gb = bytes.toDouble() / (1024.0 * 1024 * 1024)
    return when {
        gb >= 10 -> "%.1f".format(gb)
        gb >= 0.1 -> "%.2f".format(gb)
        else -> "%.3f".format(gb)
    }
}

/**
 * 把字节数粗分为 size 等级, 用于决定字重 (DESIGN.md 3.3).
 *  - > 5 GB: Bold (700)
 *  - > 1 GB: Medium (500)
 *  - 其他:   Normal (400)
 */
enum class SizeWeight { Bold, Medium, Normal }
fun sizeWeight(bytes: Long): SizeWeight {
    val gb = bytes.toDouble() / (1024.0 * 1024 * 1024)
    return when {
        gb > 5 -> SizeWeight.Bold
        gb > 1 -> SizeWeight.Medium
        else -> SizeWeight.Normal
    }
}
