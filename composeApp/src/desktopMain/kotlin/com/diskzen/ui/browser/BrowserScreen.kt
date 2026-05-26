package com.diskzen.ui.browser

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.diskzen.ColumnData
import com.diskzen.ScanProgress
import com.diskzen.domain.model.FileItem
import com.diskzen.domain.scan.SortKey
import com.diskzen.domain.scan.SortOrder
import com.diskzen.resources.Res
import com.diskzen.resources.hero_scanning_hint
import com.diskzen.resources.hero_scanning_title
import com.diskzen.resources.hero_search_placeholder
import com.diskzen.resources.hero_size_unit
import com.diskzen.resources.hero_status
import com.diskzen.resources.hero_top_items_caption
import com.diskzen.resources.hero_top_items_tooltip
import com.diskzen.resources.placeholder_dash
import com.diskzen.resources.action_cancel_scan
import com.diskzen.resources.scan_progress_count
import com.diskzen.resources.scan_progress_path
import com.diskzen.ui.icons.DZIcon
import com.diskzen.ui.theme.DZ
import com.diskzen.ui.theme.FileKind
import com.diskzen.ui.theme.formatBytes
import com.diskzen.ui.theme.kindColor
import com.diskzen.ui.toolbar.ContentToolbar
import com.diskzen.ui.toolbar.SortMenu
import org.jetbrains.compose.resources.stringResource
import java.nio.file.Paths

/**
 * 主浏览页.
 *
 * 结构: Toolbar (折叠按钮 + 标题) → Hero (面包屑 + 数字 + 类型条) → 多栏列表.
 *
 * Miller 钻入: 单击文件夹 → AppState 在 columns 末尾追加新列 → 这里把所有列横向铺开.
 */
@Composable
fun BrowserScreen(
    columns: List<ColumnData>,
    columnWidths: List<androidx.compose.ui.unit.Dp>,
    rootName: String,
    focusedId: String?,
    selected: Set<String>,
    scanning: Boolean,
    progress: ScanProgress?,
    permissionDenied: Boolean,
    leftCollapsed: Boolean,
    rightCollapsed: Boolean,
    onPickInColumn: (Int, FileItem, com.diskzen.PickMode) -> Unit,
    /** 拖拽分隔条时按增量更新 (delta, 不是绝对宽度). */
    onResizeColumn: (colIndex: Int, delta: androidx.compose.ui.unit.Dp) -> Unit = { _, _ -> },
    /** 搜索状态 + 回调. */
    searchActive: Boolean = false,
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    onSearchClose: () -> Unit = {},
    onDelete: (FileItem) -> Unit = {},
    onReveal: (FileItem) -> Unit = {},
    onCopyPath: (FileItem) -> Unit = {},
    onOpenInTerminal: (FileItem) -> Unit = {},
    onRefresh: (FileItem) -> Unit = {},
    onMoveToSystemTrash: (FileItem) -> Unit = {},
    onCopyCurrentPath: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onDismissBanner: () -> Unit = {},
    onToggleLeft: () -> Unit = {},
    onToggleRight: () -> Unit = {},
    onCancelScan: () -> Unit = {},
    sortKey: SortKey = SortKey.Size,
    sortOrder: SortOrder = SortOrder.Desc,
    onSortChange: (SortKey, SortOrder) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val crumbs = buildBreadcrumb(columns, rootName, focusedId)

    Column(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(DZ.ContentBg),
    ) {
        // 顶部 toolbar (折叠 + 标题 + 排序)
        Row(
            modifier = Modifier.fillMaxWidth().background(DZ.ContentBg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ContentToolbar(
                title = crumbs.joinToString("  ›  "),
                leftCollapsed = leftCollapsed,
                rightCollapsed = rightCollapsed,
                onToggleLeft = onToggleLeft,
                onToggleRight = onToggleRight,
                modifier = Modifier.weight(1f),
            )
            SortMenu(
                current = sortKey to sortOrder,
                onChange = onSortChange,
                modifier = Modifier.padding(end = 8.dp),
            )
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(DZ.Border))

        HeroStrip(
            rootName = rootName,
            columns = columns,
            scanning = scanning,
            progress = progress,
            searchActive = searchActive,
            searchQuery = searchQuery,
            onSearchQueryChange = onSearchQueryChange,
            onSearchClose = onSearchClose,
            onCancelScan = onCancelScan,
            onCopyCurrentPath = onCopyCurrentPath,
        )

        if (permissionDenied) {
            com.diskzen.ui.banner.PermissionBanner(
                onOpenSettings = onOpenSettings,
                onDismiss = onDismissBanner,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            )
        }

        // 多列列表
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(rememberScrollState()),
            ) {
                columns.forEachIndexed { index, col ->
                    val width = columnWidths.getOrElse(index) { 224.dp }
                    val childPath = columns.getOrNull(index + 1)?.parentPath
                    // 搜索激活时按 query 子串过滤当前列
                    val filteredCol = if (searchActive && searchQuery.isNotBlank()) {
                        col.copy(items = col.items.filter { it.name.contains(searchQuery, ignoreCase = true) })
                    } else col
                    MillerColumn(
                        column = filteredCol,
                        width = width,
                        focusedId = focusedId,
                        selectedSet = selected,
                        childPath = childPath,
                        isLast = index == columns.lastIndex,
                        onPick = { item, mode -> onPickInColumn(index, item, mode) },
                        onDelete = onDelete,
                        onReveal = onReveal,
                        onCopyPath = onCopyPath,
                        onOpenInTerminal = onOpenInTerminal,
                        onRefresh = onRefresh,
                        onMoveToSystemTrash = onMoveToSystemTrash,
                    )
                    ColumnResizer(
                        onResize = { delta -> onResizeColumn(index, delta) },
                    )
                }
                // 末尾灰条 (设计稿) — 比列略深的容器色, 暗示 "到底了"
                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(DZ.SidebarBg))
            }
        }
    }
}

/** 面包屑: rootName + 中间各列 + 末尾 focused. */
private fun buildBreadcrumb(
    columns: List<ColumnData>,
    rootName: String,
    focusedId: String?,
): List<String> {
    if (columns.isEmpty()) return listOf(rootName.ifEmpty { "—" })
    val crumbs = mutableListOf<String>()
    crumbs += rootName.ifEmpty { columns.first().parentName }
    for (i in 1 until columns.size) crumbs += columns[i].parentName
    val focusedName = columns.firstNotNullOfOrNull { col ->
        col.items.firstOrNull { it.id == focusedId }?.name
    }
    if (focusedName != null && crumbs.lastOrNull() != focusedName) {
        crumbs += focusedName
    }
    return crumbs
}

/**
 * Hero 顶部条.
 * 扫描中: 显示进度文本.
 * 扫描完: 显示总容量 + 类型分布横条.
 */
@Composable
private fun HeroStrip(
    rootName: String,
    columns: List<ColumnData>,
    scanning: Boolean,
    progress: ScanProgress?,
    searchActive: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearchClose: () -> Unit,
    onCancelScan: () -> Unit,
    onCopyCurrentPath: () -> Unit,
) {
    val rootCol = columns.firstOrNull()
    val total: Long = rootCol?.items?.sumOf { it.size } ?: 0L
    val anyPending = rootCol?.items?.any { it.sizePending } == true

    // Top-N 占用项 (替代之前 by-kind 聚合那种"99% 都是 Folder 类型"的废话):
    // 取按 size 降序的前 8 个 size > 0 的 item, 每个一个段, 颜色按 kind. 剩余的合并成一段.
    val (topItems, otherSize) = remember(rootCol?.items) {
        val items = rootCol?.items?.filter { it.size > 0 }?.sortedByDescending { it.size } ?: emptyList()
        val top = items.take(8)
        val remaining = items.drop(8).sumOf { it.size }
        top to remaining
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    // 第二个端点用主题相关 ContentBg, 避免 dark 模式下硬编码浅紫白色断层
                    listOf(DZ.Blurple.copy(alpha = 0.06f), DZ.ContentBg),
                ),
            )
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        if (searchActive) {
            SearchBar(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                onClose = onSearchClose,
            )
        } else {
            BreadcrumbAndSearch(rootName = rootName, columns = columns, onCopyCurrentPath = onCopyCurrentPath)
        }

        Spacer(Modifier.height(12.dp))

        // 给数字区固定最小高度, 避免扫描中 (短文字) → 完成 (大数字) 切换时整个 hero 抖动
        Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.defaultMinSize(minHeight = 64.dp)) {
            Column(modifier = Modifier.defaultMinSize(minHeight = 60.dp)) {
                if (scanning || anyPending) {
                    // 扫描中: 显示进度
                    Text(
                        text = stringResource(Res.string.hero_scanning_title),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = DZ.Blurple,
                        letterSpacing = (-0.6).sp,
                    )
                    val count = progress?.scannedCount ?: rootCol?.items?.size ?: 0
                    Text(
                        text = stringResource(Res.string.scan_progress_count, count),
                        fontSize = 11.sp,
                        color = DZ.TextMuted,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                    progress?.currentPath?.let { p ->
                        Text(
                            text = stringResource(Res.string.scan_progress_path, p),
                            fontSize = 10.5.sp,
                            color = DZ.TextFaint,
                            fontFamily = DZ.FontMono,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                } else {
                    // 完成: 显示总容量
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "%.1f".format(total.toDouble() / (1024.0 * 1024 * 1024)),
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-1.2).sp,
                            color = DZ.Blurple,
                            fontFamily = DZ.FontMono,
                        )
                        Text(
                            text = " " + stringResource(Res.string.hero_size_unit),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DZ.TextMuted,
                        )
                    }
                    val totalCount = rootCol?.items?.size ?: 0
                    Text(
                        text = stringResource(Res.string.hero_status, totalCount),
                        fontSize = 11.sp,
                        color = DZ.TextMuted,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }

            Spacer(Modifier.width(18.dp))

            // 扫描中: 显示取消按钮
            if (scanning || anyPending) {
                CancelScanButton(onClick = onCancelScan)
                Spacer(Modifier.weight(1f))
            }
            // Top-N 占用条 — 完成态才显示
            else if (total > 0 && topItems.isNotEmpty() && !anyPending) {
                TopItemsBar(
                    topItems = topItems,
                    otherSize = otherSize,
                    total = total,
                    modifier = Modifier.weight(1f),
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

/**
 * Top-N 占用条. 每段 = 一个具体 item, 颜色按 kind, 宽度按 size 比例.
 * 段 hover 显示 tooltip (item 名 + 大小). 段中心不再写百分比 (那是噪音).
 */
@Composable
private fun TopItemsBar(
    topItems: List<FileItem>,
    otherSize: Long,
    total: Long,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(Res.string.hero_top_items_caption),
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            color = DZ.TextFaint,
            letterSpacing = 0.5.sp,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(22.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.Black.copy(alpha = 0.04f)),
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                topItems.forEach { item ->
                    val pct = item.size.toFloat() / total.toFloat()
                    if (pct > 0f) {
                        TopItemSegment(
                            item = item,
                            weight = pct,
                            color = kindColor(item.kind),
                        )
                    }
                }
                if (otherSize > 0) {
                    val pct = otherSize.toFloat() / total.toFloat()
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(pct)
                            .background(DZ.TextFaint.copy(alpha = 0.4f)),
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.TopItemSegment(
    item: FileItem,
    weight: Float,
    color: Color,
) {
    val interaction = remember { MutableInteractionSource() }
    val isHovered by interaction.collectIsHoveredAsState()
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .weight(weight)
            .background(if (isHovered) color.copy(alpha = 0.85f) else color)
            .hoverable(interaction),
        contentAlignment = Alignment.Center,
    ) {
        // hover 时浮出小气泡 (item 名 + 大小); 不 hover 不显示, 节省视觉噪音
        if (isHovered) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(horizontal = 4.dp, vertical = 1.dp),
            ) {
                Text(
                    text = stringResource(
                        Res.string.hero_top_items_tooltip,
                        item.name,
                        formatBytes(item.size),
                    ),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun CancelScanButton(onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(DZ.ContentBg)
            .border(width = 1.dp, color = DZ.BorderStrong, shape = RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(
            text = stringResource(Res.string.action_cancel_scan),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = DZ.TextMuted,
        )
    }
}

@Composable
private fun BreadcrumbAndSearch(
    rootName: String,
    columns: List<ColumnData>,
    onCopyCurrentPath: () -> Unit = {},
) {
    val placeholderDash = stringResource(Res.string.placeholder_dash)
    val crumbs = mutableListOf<String>()
    crumbs += rootName.ifEmpty { columns.firstOrNull()?.parentName ?: placeholderDash }
    for (i in 1 until columns.size) crumbs += columns[i].parentName

    Row(verticalAlignment = Alignment.CenterVertically) {
        crumbs.forEachIndexed { i, s ->
            if (i > 0) {
                DZIcon.ChevronRight(9.dp, DZ.TextFaint)
                Spacer(Modifier.width(4.dp))
            }
            val isLast = i == crumbs.lastIndex
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isLast) DZ.ContentBg else Color.Transparent)
                    .padding(horizontal = 6.dp, vertical = 1.dp),
            ) {
                Text(
                    text = s,
                    fontSize = 11.sp,
                    fontWeight = if (isLast) FontWeight.Bold else FontWeight.Medium,
                    color = if (isLast) DZ.Blurple else DZ.TextMuted,
                    fontFamily = DZ.FontMono,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (i != crumbs.lastIndex) Spacer(Modifier.width(4.dp))
        }
        // 复制当前目录绝对路径 — 紧贴面包屑右边
        Spacer(Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .clickable(onClick = onCopyCurrentPath)
                .padding(horizontal = 5.dp, vertical = 3.dp),
        ) {
            DZIcon.Copy(11.dp, DZ.TextMuted)
        }
        Spacer(Modifier.weight(1f))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(DZ.ContentBg)
                .border(width = 1.dp, color = DZ.Border, shape = RoundedCornerShape(999.dp))
                .padding(horizontal = 10.dp, vertical = 3.dp),
        ) {
            DZIcon.Search(11.dp, DZ.TextMuted)
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(Res.string.hero_search_placeholder),
                fontSize = 11.sp,
                color = DZ.TextMuted,
            )
        }
    }
}

// ────────── Preview ──────────
@Preview
@Composable
private fun BrowserScreenPreview() {
    val mockItems = listOf(
        previewFile("node_modules", FileKind.Folder, 62L * 1024 * 1024 * 1024, isDir = true),
        previewFile("DerivedData", FileKind.Folder, 28L * 1024 * 1024 * 1024, isDir = true),
        previewFile("产品发布会.mov", FileKind.Video, 9L * 1024 * 1024 * 1024 + 800L * 1024 * 1024),
        previewFile("backup.zip", FileKind.Archive, 5L * 1024 * 1024 * 1024 + 200L * 1024 * 1024),
    )
    val column = ColumnData(parentPath = Paths.get("/preview"), parentName = "开发", items = mockItems)
    Box(modifier = Modifier.size(880.dp, 600.dp).background(DZ.ContentBg)) {
        BrowserScreen(
            columns = listOf(column),
            columnWidths = listOf(224.dp),
            rootName = "开发",
            focusedId = null,
            selected = emptySet(),
            scanning = false,
            progress = null,
            permissionDenied = false,
            leftCollapsed = false,
            rightCollapsed = false,
            onPickInColumn = { _, _, _: com.diskzen.PickMode -> },
        )
    }
}

private fun previewFile(name: String, kind: FileKind, size: Long, isDir: Boolean = false): FileItem =
    FileItem(
        path = Paths.get("/preview", name),
        name = name,
        size = size,
        isDir = isDir,
        sizePending = false,
        kind = kind,
        modifiedMs = 1735000000_000L,
    )
