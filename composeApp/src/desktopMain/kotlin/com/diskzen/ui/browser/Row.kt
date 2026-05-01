package com.diskzen.ui.browser

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.diskzen.domain.model.FileItem
import com.diskzen.ui.icons.DZIcon
import com.diskzen.ui.icons.KindGlyph
import com.diskzen.ui.theme.DZ
import com.diskzen.ui.theme.FileKind
import com.diskzen.ui.theme.SizeWeight
import com.diskzen.ui.theme.formatBytes
import com.diskzen.ui.theme.kindColor
import com.diskzen.ui.theme.sizeWeight
import java.nio.file.Paths

/**
 * 文件行 (DESIGN.md 7.1).
 *
 * 布局: [大小 64][类型图标 13][名称 1fr][hover 操作 / chevron 9]
 * 高度: 26dp
 * 选中三态:
 *  - focused: 实色 Blurple, 白字 (单选主选)
 *  - selected: blurpleSoft, 黑字 (多选)
 *  - hover:    blurpleHover
 *
 * Hover 检测用 hoverable + collectIsHoveredAsState — 非实验 API,
 * 比 onPointerEvent (那是 @ExperimentalComposeUiApi) 稳.
 */
@Composable
fun FileRow(
    item: FileItem,
    focused: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit = {},
    onReveal: () -> Unit = {},
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val c = kindColor(item.kind)

    val bg: Color = when {
        focused -> DZ.Blurple
        selected -> DZ.BlurpleSoft
        hovered -> DZ.BlurpleHover
        else -> Color.Transparent
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 1.dp)
            .height(DZ.RowCompact)
            .clip(RoundedCornerShape(5.dp))
            .background(bg)
            .hoverable(interaction)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
    ) {
        // 1. 大小
        val sw = sizeWeight(item.size)
        val sizeText = if (item.sizePending) "—" else formatBytes(item.size)
        Text(
            text = sizeText,
            modifier = Modifier.width(64.dp),
            textAlign = TextAlign.End,
            fontSize = 10.5.sp,
            fontFamily = DZ.FontMono,
            fontWeight = when (sw) {
                SizeWeight.Bold -> FontWeight.Bold
                SizeWeight.Medium -> FontWeight.Medium
                SizeWeight.Normal -> FontWeight.Normal
            },
            color = when {
                focused -> Color.White.copy(alpha = 0.85f)
                item.size > 1024L * 1024L * 1024L -> DZ.Text
                else -> DZ.TextMuted
            },
            maxLines = 1,
        )
        Spacer(Modifier.width(6.dp))

        // 2. 类型图标
        KindGlyph(
            kind = item.kind,
            color = if (focused) Color.White else c,
            size = 13.dp,
        )
        Spacer(Modifier.width(6.dp))

        // 3. 文件名
        Text(
            text = item.name,
            modifier = Modifier.weight(1f),
            fontSize = 11.5.sp,
            fontWeight = if (focused) FontWeight.SemiBold else FontWeight.Medium,
            color = if (focused) Color.White else DZ.Text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        // 4. 行右侧: hover 时显示 [Finder][Trash], 否则若是文件夹显示 chevron
        if (hovered) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MiniButton(
                    bg = if (focused) Color.White.copy(alpha = 0.2f) else Color.White,
                    onClick = onReveal,
                ) {
                    DZIcon.Search(9.dp, if (focused) Color.White else DZ.TextMuted)
                }
                Spacer(Modifier.width(3.dp))
                MiniButton(bg = DZ.Danger, onClick = onDelete) {
                    DZIcon.Trash(9.dp, Color.White)
                }
            }
        } else if (item.hasChildren) {
            DZIcon.ChevronRight(
                size = 9.dp,
                color = if (focused) Color.White.copy(alpha = 0.7f) else DZ.TextFaint,
            )
        }
    }
}

@Composable
private fun MiniButton(bg: Color, onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(18.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

// ────────── Preview ──────────
@Preview
@Composable
private fun FileRowPreview() {
    val mock = FileItem(
        path = Paths.get("/preview/node_modules"),
        name = "node_modules",
        size = 62L * 1024 * 1024 * 1024,
        isDir = true,
        sizePending = false,
        kind = FileKind.Folder,
        modifiedMs = 1735000000_000L,
    )
    Box(modifier = Modifier.size(280.dp, 30.dp).background(DZ.ContentBg)) {
        FileRow(item = mock, focused = false, selected = false, onClick = {})
    }
}

@Preview
@Composable
private fun FileRowFocusedPreview() {
    val mock = FileItem(
        path = Paths.get("/preview/产品发布会.mov"),
        name = "产品发布会.mov",
        size = 9L * 1024 * 1024 * 1024 + 800L * 1024 * 1024,
        isDir = false,
        sizePending = false,
        kind = FileKind.Video,
        modifiedMs = 1735000000_000L,
    )
    Box(modifier = Modifier.size(280.dp, 30.dp).background(DZ.ContentBg)) {
        FileRow(item = mock, focused = true, selected = false, onClick = {})
    }
}
