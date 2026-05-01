package com.diskzen.ui.browser

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.diskzen.ColumnData
import com.diskzen.domain.model.FileItem
import com.diskzen.resources.Res
import com.diskzen.resources.hero_scanning_hint
import com.diskzen.resources.hero_scanning_title
import com.diskzen.resources.hero_search_placeholder
import com.diskzen.resources.hero_size_unit
import com.diskzen.resources.hero_status
import com.diskzen.resources.placeholder_dash
import com.diskzen.ui.icons.DZIcon
import com.diskzen.ui.theme.DZ
import com.diskzen.ui.theme.FileKind
import com.diskzen.ui.theme.kindColor
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.tooling.preview.Preview
import java.nio.file.Paths

/**
 * 主浏览页 (PRD P-03 / DESIGN.md 4 / 7).
 * 由 hero (面包屑 + 总量 + 类型条) 与多栏列表组成.
 *
 * M1 入参:
 *  - columns: 当前已展开的列
 *  - rootName: 顶部面包屑首段, 例如 "开发"
 *  - focusedId / selected: 选中状态
 */
@Composable
fun BrowserScreen(
    columns: List<ColumnData>,
    rootName: String,
    focusedId: String?,
    selected: Set<String>,
    scanning: Boolean,
    onPick: (FileItem) -> Unit,
    onDelete: (FileItem) -> Unit = {},
    onReveal: (FileItem) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(DZ.ContentBg),
    ) {
        // ── Hero strip ───────────────────────────────────────
        HeroStrip(rootName = rootName, columns = columns, focusedId = focusedId)

        // ── 多栏列表 ────────────────────────────────────────
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (scanning && columns.isEmpty()) {
                ScanningPlaceholder()
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .horizontalScroll(rememberScrollState()),
                ) {
                    columns.forEachIndexed { index, col ->
                        MillerColumn(
                            column = col,
                            focusedId = focusedId,
                            selectedSet = selected,
                            isLast = index == columns.lastIndex,
                            onPick = onPick,
                            onDelete = onDelete,
                            onReveal = onReveal,
                        )
                        if (index != columns.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(1.dp)
                                    .background(DZ.Border),
                            )
                        }
                    }
                    // 尾部留白 (设计稿在最后一列后有 #FAFAFA 灰条)
                    Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFFFAFAFA)))
                }
            }
        }
    }
}

/**
 * Hero 顶部条 (DESIGN.md 第 3 节示意图).
 * 包含面包屑、搜索占位、总容量 + 类型分布横条.
 */
@Composable
private fun HeroStrip(
    rootName: String,
    columns: List<ColumnData>,
    focusedId: String?,
) {
    val total: Long = columns.firstOrNull()?.items?.sumOf { it.size } ?: 0
    val groups: List<Pair<FileKind, Long>> =
        columns.firstOrNull()?.items
            ?.groupBy { it.kind }
            ?.mapValues { (_, list) -> list.sumOf { it.size } }
            ?.toList()
            ?.sortedByDescending { it.second }
            ?: emptyList()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    listOf(DZ.Blurple.copy(alpha = 0.06f), Color(0xFFF4F2FF)),
                ),
            )
            .border(width = 1.dp, color = DZ.Border)
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        // 面包屑 + 搜索
        BreadcrumbRow(rootName = rootName, columns = columns, focusedId = focusedId)
        Spacer(Modifier.height(12.dp))
        // 总量 + 类型条
        Row(verticalAlignment = Alignment.Bottom) {
            Column {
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
                val totalCount = columns.firstOrNull()?.items?.size ?: 0
                Text(
                    text = stringResource(Res.string.hero_status, totalCount),
                    fontSize = 11.sp,
                    color = DZ.TextMuted,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Spacer(Modifier.width(18.dp))
            // 类型分布横条
            if (total > 0 && groups.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(22.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.04f)),
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        groups.forEach { (kind, value) ->
                            val pct = value.toFloat() / total.toFloat()
                            if (pct > 0f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .weight(pct)
                                        .background(kindColor(kind)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (pct > 0.18f) {
                                        Text(
                                            text = "${(pct * 100).toInt()}%",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun BreadcrumbRow(
    rootName: String,
    columns: List<ColumnData>,
    focusedId: String?,
) {
    // 面包屑路径: rootName + 中间各栏的 parent + 末尾 focused 名称 (若有)
    val placeholderDash = stringResource(Res.string.placeholder_dash)
    val crumbs = mutableListOf<String>()
    crumbs += rootName.ifEmpty { columns.firstOrNull()?.parent ?: placeholderDash }
    for ((i, col) in columns.withIndex()) {
        if (i == 0) continue
        crumbs += col.parent
    }
    val focusedName: String? = columns.firstNotNullOfOrNull { col ->
        col.items.firstOrNull { it.id == focusedId }?.name
    }
    if (focusedName != null && (columns.size > 1 || crumbs.last() != focusedName)) {
        crumbs += focusedName
    }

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
        Spacer(Modifier.weight(1f))
        // 搜索占位 (M2/M3 才接入)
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

@Composable
private fun ScanningPlaceholder() {
    Box(
        modifier = Modifier.fillMaxSize().background(DZ.ContentBg),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(Res.string.hero_scanning_title),
                fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DZ.Text,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(Res.string.hero_scanning_hint),
                fontSize = 11.sp, color = DZ.TextMuted,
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
        previewFile(".git", FileKind.Folder, 14L * 1024 * 1024 * 1024, isDir = true),
        previewFile("产品发布会.mov", FileKind.Video, 9L * 1024 * 1024 * 1024 + 800L * 1024 * 1024),
        previewFile("backup-2025-12.zip", FileKind.Archive, 5L * 1024 * 1024 * 1024 + 200L * 1024 * 1024),
        previewFile("设计稿合集.psd", FileKind.Image, 3L * 1024 * 1024 * 1024 + 600L * 1024 * 1024),
    )
    val column = ColumnData(parent = "开发", items = mockItems)
    Box(modifier = Modifier.size(880.dp, 600.dp).background(DZ.ContentBg)) {
        BrowserScreen(
            columns = listOf(column),
            rootName = "开发",
            focusedId = null,
            selected = emptySet(),
            scanning = false,
            onPick = {},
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
