package com.diskzen.ui.vault

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class VaultSizeSummaryTest {
    @Test
    fun `全部已知 sizeBytes 时累加为 AllKnown`() {
        val summary = vaultSizeSummary(listOf(100L, 200L, 300L))
        assertEquals(VaultSizeSummary.AllKnown(600L), summary)
    }

    @Test
    fun `全部缺失 sizeBytes 时返回 AllUnknown`() {
        val summary = vaultSizeSummary(listOf(null, null, null))
        assertEquals(VaultSizeSummary.AllUnknown, summary)
    }

    @Test
    fun `混合已知与未知时返回 Partial 并只累加已知部分`() {
        val summary = vaultSizeSummary(listOf(100L, null, 250L, null))
        assertEquals(VaultSizeSummary.Partial(350L), summary)
    }

    @Test
    fun `空列表视为 AllKnown 0 字节`() {
        val summary = vaultSizeSummary(emptyList())
        assertEquals(VaultSizeSummary.AllKnown(0L), summary)
    }

    @Test
    fun `单个已知条目为 AllKnown`() {
        val summary = vaultSizeSummary(listOf(42L))
        assertEquals(VaultSizeSummary.AllKnown(42L), summary)
    }

    @Test
    fun `单个未知条目为 AllUnknown`() {
        val summary = vaultSizeSummary(listOf<Long?>(null))
        assertEquals(VaultSizeSummary.AllUnknown, summary)
    }
}
