package com.diskzen.ui.vault

import androidx.compose.foundation.ContextMenuArea
import androidx.compose.foundation.ContextMenuItem
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.AlertDialog
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.diskzen.VaultSortKey
import com.diskzen.domain.scan.SortOrder
import com.diskzen.domain.trash.TrashEntry
import com.diskzen.domain.trash.TrashManager
import com.diskzen.resources.Res
import com.diskzen.resources.vault_action_purge
import com.diskzen.resources.vault_action_restore
import com.diskzen.resources.vault_action_reveal
import com.diskzen.resources.vault_back
import com.diskzen.resources.vault_open_in_finder
import com.diskzen.resources.vault_col_deleted
import com.diskzen.resources.vault_col_name
import com.diskzen.resources.vault_col_origin
import com.diskzen.resources.vault_col_remaining
import com.diskzen.resources.vault_col_size
import com.diskzen.resources.vault_confirm_empty
import com.diskzen.resources.vault_confirm_no
import com.diskzen.resources.vault_confirm_yes
import com.diskzen.resources.vault_empty_all
import com.diskzen.resources.vault_remaining_days
import com.diskzen.resources.vault_remaining_never
import com.diskzen.resources.vault_sort_deleted_asc
import com.diskzen.resources.vault_sort_deleted_desc
import com.diskzen.resources.vault_sort_name_asc
import com.diskzen.resources.vault_sort_name_desc
import com.diskzen.resources.vault_sort_remaining_asc
import com.diskzen.resources.vault_sort_remaining_desc
import com.diskzen.resources.vault_sort_size_asc
import com.diskzen.resources.vault_sort_size_desc
import com.diskzen.resources.vault_status
import com.diskzen.resources.vault_status_empty
import com.diskzen.resources.vault_status_emptying
import com.diskzen.resources.vault_status_loading
import com.diskzen.resources.vault_status_partial
import com.diskzen.resources.vault_status_unknown
import com.diskzen.resources.vault_title
import com.diskzen.resources.sort_by
import com.diskzen.ui.icons.DZIcon
import com.diskzen.ui.theme.DZ
import com.diskzen.ui.theme.formatBytes
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 保险箱视图.
 *
 * 顶部 toolbar: ← 返回 / 标题 / 排序下拉 / 清空全部
 * 表头: 各列权重布局, 不再用固定宽 (避免长路径把恢复按钮挤出可视区)
 * 行: 可点击选中 (focused), hover 高亮, 右键菜单 / 行尾恢复按钮恒可见
 */
@Composable
fun VaultScreen(
    entries: List<TrashEntry>,
    loading: Boolean = false,
    emptying: Boolean = false,
    emptyProgress: Pair<Int, Int>? = null,
    sortKey: VaultSortKey,
    sortOrder: SortOrder,
    focusedId: String?,
    onSortChange: (VaultSortKey, SortOrder) -> Unit,
    onPickEntry: (String?) -> Unit,
    onBack: () -> Unit,
    onRestore: (TrashEntry) -> Unit,
    onPurgeOne: (TrashEntry) -> Unit,
    onReveal: (TrashEntry) -> Unit,
    onEmptyAll: () -> Unit,
    onRevealTrashDir: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var confirmEmpty by remember { mutableStateOf(false) }

    val entriesSnapshot = entries.toList()
    val sized = entriesSnapshot.map { it to it.meta.sizeBytes }
    val sorted = remember(sized, sortKey, sortOrder) {
        sortEntries(sized, sortKey, sortOrder)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(DZ.ContentBg),
    ) {
        // 顶部 toolbar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 14.dp),
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onBack)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(stringResource(Res.string.vault_back), fontSize = 12.sp, color = DZ.TextMuted, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.width(12.dp))
            Text(stringResource(Res.string.vault_title), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DZ.Text)
            Spacer(Modifier.weight(1f))
            // 在 Finder 中打开保险箱目录 — 永远可见, 即使保险箱为空
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .border(width = 1.dp, color = DZ.Border, shape = RoundedCornerShape(6.dp))
                    .clickable(onClick = onRevealTrashDir)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                DZIcon.Folder(11.dp, DZ.TextMuted)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(Res.string.vault_open_in_finder),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = DZ.TextMuted,
                )
            }
            Spacer(Modifier.width(8.dp))
            VaultSortDropdown(sortKey, sortOrder, onSortChange)
            Spacer(Modifier.width(8.dp))
            if (emptying) {
                val progress = emptyProgress
                Text(
                    text = if (progress != null)
                        stringResource(Res.string.vault_status_emptying, progress.first, progress.second)
                    else
                        stringResource(Res.string.vault_status_loading),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = DZ.TextMuted,
                )
            } else if (entries.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(DZ.Danger.copy(alpha = 0.10f))
                        .border(width = 1.dp, color = DZ.Danger.copy(alpha = 0.4f), shape = RoundedCornerShape(6.dp))
                        .clickable { confirmEmpty = true }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    DZIcon.Trash(11.dp, DZ.Danger)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(Res.string.vault_empty_all), fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = DZ.Danger)
                }
            }
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(DZ.Border))

        // 表头 — 用 weight 让路径列吃剩余空间, 其他固定窄
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .background(Color.Black.copy(alpha = 0.02f))
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VaultHeaderCell(stringResource(Res.string.vault_col_name), modifier = Modifier.width(180.dp))
            VaultHeaderCell(stringResource(Res.string.vault_col_origin), modifier = Modifier.weight(1f))
            VaultHeaderCell(stringResource(Res.string.vault_col_size), modifier = Modifier.width(70.dp))
            VaultHeaderCell(stringResource(Res.string.vault_col_deleted), modifier = Modifier.width(120.dp))
            VaultHeaderCell(stringResource(Res.string.vault_col_remaining), modifier = Modifier.width(60.dp))
            Spacer(Modifier.width(110.dp))  // 留给 actions
        }

        // 列表
        if (loading && entries.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text(stringResource(Res.string.vault_status_loading), fontSize = 13.sp, color = DZ.TextMuted)
            }
        } else if (entries.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text(stringResource(Res.string.vault_status_empty), fontSize = 13.sp, color = DZ.TextMuted)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(vertical = 4.dp),
            ) {
                items(items = sorted, key = { it.first.meta.id }) { (entry, sizeBytes) ->
                    VaultRow(
                        entry = entry,
                        sizeBytes = sizeBytes,
                        focused = focusedId == entry.meta.id,
                        enabled = !emptying,
                        onClick = {
                            onPickEntry(if (focusedId == entry.meta.id) null else entry.meta.id)
                        },
                        onRestore = { onRestore(entry) },
                        onPurge = { onPurgeOne(entry) },
                        onReveal = { onReveal(entry) },
                    )
                }
            }
        }

        // 底部状态栏
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(DZ.Border))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 老条目可能没有 sizeBytes; 按 "全已知 / 全未知 / 部分缺失" 分别给出不同文案,
            // 避免出现 "X 项 · 共 0 B" 这种把 GB 级实际占用显示成 0 的误导.
            val statusText = when (val summary = vaultSizeSummary(sized.map { it.second })) {
                is VaultSizeSummary.AllKnown ->
                    stringResource(Res.string.vault_status, entries.size, formatBytes(summary.totalBytes))
                VaultSizeSummary.AllUnknown ->
                    stringResource(Res.string.vault_status_unknown, entries.size)
                is VaultSizeSummary.Partial ->
                    stringResource(Res.string.vault_status_partial, entries.size, formatBytes(summary.knownBytes))
            }
            Text(
                text = statusText,
                fontSize = 11.sp,
                color = DZ.TextMuted,
                fontFamily = DZ.FontMono,
            )
        }
    }

    if (confirmEmpty) {
        AlertDialog(
            onDismissRequest = { confirmEmpty = false },
            title = { Text(stringResource(Res.string.vault_empty_all)) },
            text = { Text(stringResource(Res.string.vault_confirm_empty, entries.size)) },
            confirmButton = {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(DZ.Danger)
                        .clickable {
                            confirmEmpty = false
                            onEmptyAll()
                        }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                ) {
                    Text(stringResource(Res.string.vault_confirm_yes), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { confirmEmpty = false }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                ) {
                    Text(stringResource(Res.string.vault_confirm_no), color = DZ.Text, fontSize = 12.sp)
                }
            },
            backgroundColor = DZ.ContentBg,
        )
    }
}

@Composable
private fun VaultHeaderCell(label: String, modifier: Modifier = Modifier) {
    Text(
        text = label,
        modifier = modifier.padding(horizontal = 6.dp),
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = DZ.TextFaint,
        letterSpacing = 0.5.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun VaultRow(
    entry: TrashEntry,
    sizeBytes: Long?,
    focused: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    onRestore: () -> Unit,
    onPurge: () -> Unit,
    onReveal: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val deletedAt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(entry.meta.deletedAtMs))
    val remainingDays = remainingDays(entry.meta.deletedAtMs)

    val restoreLabel = stringResource(Res.string.vault_action_restore)
    val purgeLabel = stringResource(Res.string.vault_action_purge)
    val revealLabel = stringResource(Res.string.vault_action_reveal)

    val bg = when {
        focused -> DZ.BlurpleSoft
        hovered && enabled -> DZ.BlurpleHover
        else -> Color.Transparent
    }

    ContextMenuArea(
        items = {
            if (enabled) {
                listOf(
                    ContextMenuItem(restoreLabel) { onRestore() },
                    ContextMenuItem(revealLabel) { onReveal() },
                    ContextMenuItem(purgeLabel) { onPurge() },
                )
            } else {
                emptyList()
            }
        },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .background(bg)
                .hoverable(interaction)
                .clickable(enabled = enabled, onClick = onClick)
                .padding(horizontal = 16.dp),
        ) {
            // 名称
            Text(
                text = entry.meta.originalName,
                modifier = Modifier.width(180.dp).padding(horizontal = 6.dp),
                fontSize = 12.sp, fontWeight = FontWeight.Medium, color = DZ.Text,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            // 原路径 — 占剩余空间
            Text(
                text = entry.meta.originalPath,
                modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
                fontSize = 10.5.sp, color = DZ.TextMuted, fontFamily = DZ.FontMono,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            // 旧版本元数据没有 sizeBytes, 显示占位符, 避免进入保险箱时全量递归扫文件树.
            Text(
                text = sizeBytes?.let(::formatBytes) ?: "—",
                modifier = Modifier.width(70.dp).padding(horizontal = 6.dp),
                fontSize = 11.sp, fontFamily = DZ.FontMono,
                color = if (sizeBytes == null || !enabled) DZ.TextFaint else DZ.Text,
            )
            // 删除时间
            Text(
                text = deletedAt,
                modifier = Modifier.width(120.dp).padding(horizontal = 6.dp),
                fontSize = 10.5.sp, color = DZ.TextMuted, fontFamily = DZ.FontMono,
            )
            // 剩余
            Text(
                text = if (remainingDays < 0) stringResource(Res.string.vault_remaining_never)
                else stringResource(Res.string.vault_remaining_days, remainingDays),
                modifier = Modifier.width(60.dp).padding(horizontal = 6.dp),
                fontSize = 11.sp,
                color = if (remainingDays in 0..2) DZ.Warning else DZ.TextMuted,
                fontWeight = if (remainingDays in 0..2) FontWeight.Bold else FontWeight.Medium,
            )
            // 操作 — 恒定可见, 不再被路径挤掉. Hover 时多出 Reveal/Purge 两个小图标按钮.
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.width(110.dp),
            ) {
                if (enabled && (hovered || focused)) {
                    SmallIconButton(onClick = onReveal, tint = DZ.TextMuted) {
                        DZIcon.Search(10.dp, DZ.TextMuted)
                    }
                    Spacer(Modifier.width(4.dp))
                    SmallIconButton(onClick = onPurge, tint = DZ.Danger) {
                        DZIcon.Trash(10.dp, DZ.Danger)
                    }
                    Spacer(Modifier.width(6.dp))
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (enabled) DZ.Blurple else DZ.Blurple.copy(alpha = 0.45f))
                        .clickable(enabled = enabled, onClick = onRestore)
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                ) {
                    Text(restoreLabel, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun SmallIconButton(onClick: () -> Unit, tint: Color, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(RoundedCornerShape(4.dp))
            .border(width = 0.5.dp, color = DZ.BorderStrong, shape = RoundedCornerShape(4.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun VaultSortDropdown(
    sortKey: VaultSortKey,
    sortOrder: SortOrder,
    onSortChange: (VaultSortKey, SortOrder) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val options: List<Triple<VaultSortKey, SortOrder, StringResource>> = listOf(
        Triple(VaultSortKey.Deleted, SortOrder.Desc, Res.string.vault_sort_deleted_desc),
        Triple(VaultSortKey.Deleted, SortOrder.Asc, Res.string.vault_sort_deleted_asc),
        Triple(VaultSortKey.Name, SortOrder.Asc, Res.string.vault_sort_name_asc),
        Triple(VaultSortKey.Name, SortOrder.Desc, Res.string.vault_sort_name_desc),
        Triple(VaultSortKey.Size, SortOrder.Desc, Res.string.vault_sort_size_desc),
        Triple(VaultSortKey.Size, SortOrder.Asc, Res.string.vault_sort_size_asc),
        Triple(VaultSortKey.Remaining, SortOrder.Asc, Res.string.vault_sort_remaining_asc),
        Triple(VaultSortKey.Remaining, SortOrder.Desc, Res.string.vault_sort_remaining_desc),
    )
    val currentLabel = options.firstOrNull { it.first == sortKey && it.second == sortOrder }?.third
        ?: Res.string.vault_sort_deleted_desc

    Box {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(DZ.ContentBg)
                .border(width = 1.dp, color = DZ.Border, shape = RoundedCornerShape(6.dp))
                .clickable { expanded = true }
                .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Text(text = stringResource(Res.string.sort_by) + ": ", fontSize = 11.sp, color = DZ.TextMuted)
            Text(text = stringResource(currentLabel), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = DZ.Text)
            Spacer(Modifier.width(4.dp))
            DZIcon.ChevronDown(11.dp, DZ.TextMuted)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (key, order, label) ->
                DropdownMenuItem(
                    onClick = {
                        onSortChange(key, order)
                        expanded = false
                    },
                ) {
                    val isCurrent = sortKey == key && sortOrder == order
                    Text(
                        text = stringResource(label),
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = 12.sp,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                        color = if (isCurrent) DZ.Blurple else DZ.Text,
                    )
                }
            }
        }
    }
}

private fun sortEntries(
    items: List<Pair<TrashEntry, Long?>>,
    key: VaultSortKey,
    order: SortOrder,
): List<Pair<TrashEntry, Long?>> {
    val cmp: Comparator<Pair<TrashEntry, Long?>> = when (key) {
        VaultSortKey.Name -> compareBy { it.first.meta.originalName.lowercase() }
        VaultSortKey.Size -> compareBy { it.second ?: -1L }
        VaultSortKey.Deleted -> compareBy { it.first.meta.deletedAtMs }
        VaultSortKey.Remaining -> compareBy { it.first.meta.deletedAtMs }  // 剩余天数与删除时间负相关
    }
    return if (order == SortOrder.Asc) items.sortedWith(cmp) else items.sortedWith(cmp.reversed())
}

private fun remainingDays(deletedAtMs: Long): Int {
    val elapsed = System.currentTimeMillis() - deletedAtMs
    val totalDays = TrashManager.DEFAULT_RETENTION_MS / (24L * 60 * 60 * 1000)
    val elapsedDays = elapsed / (24L * 60 * 60 * 1000)
    return (totalDays - elapsedDays).toInt().coerceAtLeast(0)
}
