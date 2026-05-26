package com.diskzen.ui.vault

/**
 * 保险箱底部状态栏的总大小汇总.
 *
 * 早期版本写入的 meta.json 没有 sizeBytes 字段, 直接 sum + 跳过 null 会得到一个
 * 比真实占用小得多的数 (常见情况下显示为 "0 B"), 严重误导用户. 这里把 "是否有
 * 缺失大小" 提到模型层, 让 UI 可以按情况选择文案.
 */
sealed class VaultSizeSummary {
    /** 所有条目都有 sizeBytes (或列表为空). */
    data class AllKnown(val totalBytes: Long) : VaultSizeSummary()

    /** 所有条目的 sizeBytes 都缺失 (老条目). */
    data object AllUnknown : VaultSizeSummary()

    /** 部分条目缺 sizeBytes. knownBytes 只累加已知的部分. */
    data class Partial(val knownBytes: Long) : VaultSizeSummary()
}

/**
 * 按 sizeBytes 是否缺失把条目列表归类. 空列表视为 AllKnown(0L) — UI 上空保险箱
 * 不会显示这个状态栏, 即便显示也以 "0 项 · 共 0 B" 为准.
 */
fun vaultSizeSummary(sizes: List<Long?>): VaultSizeSummary {
    if (sizes.isEmpty()) return VaultSizeSummary.AllKnown(0L)
    val hasUnknown = sizes.any { it == null }
    val hasKnown = sizes.any { it != null }
    val knownSum = sizes.sumOf { it ?: 0L }
    return when {
        !hasUnknown -> VaultSizeSummary.AllKnown(knownSum)
        !hasKnown -> VaultSizeSummary.AllUnknown
        else -> VaultSizeSummary.Partial(knownSum)
    }
}
