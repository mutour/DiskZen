package com.diskzen.domain.disk

import java.nio.file.Files
import java.nio.file.Path

/**
 * 磁盘容量信息. 单位: 字节.
 *
 * @param total      文件系统总容量
 * @param available  对当前用户可用 (剩余 - 系统保留)
 * @param used       total - available
 */
data class DiskInfo(
    val total: Long,
    val available: Long,
) {
    val used: Long get() = (total - available).coerceAtLeast(0)
    /** 已用占比 0-1, 防 NaN. */
    val usedRatio: Float get() = if (total <= 0) 0f else (used.toFloat() / total.toFloat()).coerceIn(0f, 1f)
}

/**
 * 用 java.nio.file.FileStore 读取容量. macOS 上对一个挂在该卷的任意 path 调用即可.
 */
object DiskInfoProvider {

    fun read(anyPathOnVolume: Path): DiskInfo {
        val store = Files.getFileStore(anyPathOnVolume)
        val total = store.totalSpace
        val available = store.usableSpace
        return DiskInfo(total = total, available = available)
    }
}
