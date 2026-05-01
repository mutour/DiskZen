package com.diskzen.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.diskzen.domain.model.FileItem
import com.diskzen.resources.Res
import com.diskzen.resources.detail_action_delete
import com.diskzen.resources.detail_action_reveal
import com.diskzen.resources.detail_meta_kind
import com.diskzen.resources.detail_meta_modified
import com.diskzen.resources.detail_meta_size
import com.diskzen.resources.detail_no_selection
import com.diskzen.resources.detail_smart_archive
import com.diskzen.resources.detail_smart_audio
import com.diskzen.resources.detail_smart_default
import com.diskzen.resources.detail_smart_doc
import com.diskzen.resources.detail_smart_folder
import com.diskzen.resources.detail_smart_image
import com.diskzen.resources.detail_smart_label
import com.diskzen.resources.detail_smart_video
import com.diskzen.resources.placeholder_dash
import com.diskzen.resources.shortcut_delete
import com.diskzen.ui.icons.KindGlyph
import com.diskzen.ui.theme.DZ
import com.diskzen.ui.theme.FileKind
import com.diskzen.ui.theme.formatBytes
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.tooling.preview.Preview
import java.nio.file.Paths
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 右侧详情面板 (DESIGN.md 7.7).
 * - 200dp 固定宽
 * - 顶部 80dp 渐变封面 + 大字形 + 角标大小
 * - 文件名 + 元数据 grid
 * - "✦ 智能识别" 卡片
 * - 底部双按钮
 */
@Composable
fun DetailPanel(
    focused: FileItem?,
    onReveal: (FileItem) -> Unit,
    onDelete: (FileItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dash = stringResource(Res.string.placeholder_dash)
    Column(
        modifier = modifier
            .width(DZ.DetailPanelWidth)
            .fillMaxHeight()
            .clip(RoundedCornerShape(16.dp))
            .background(DZ.SidebarBg)
            .padding(14.dp),
    ) {
        // 渐变封面
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(DZ.Blurple, DZ.BlurpleLight))),
            contentAlignment = Alignment.Center,
        ) {
            KindGlyph(
                kind = focused?.kind ?: FileKind.Folder,
                color = Color.White,
                size = 38.dp,
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White.copy(alpha = 0.22f))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text(
                    text = focused?.let { if (it.sizePending) dash else formatBytes(it.size) } ?: dash,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontFamily = DZ.FontMono,
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        Text(
            text = focused?.name ?: stringResource(Res.string.detail_no_selection),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = DZ.Text,
        )
        Spacer(Modifier.height(8.dp))

        MetaGrid(focused, dash)

        Spacer(Modifier.height(10.dp))

        // 智能识别卡片
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(DZ.ContentBg)
                .border(width = 1.dp, color = DZ.Border, shape = RoundedCornerShape(10.dp))
                .padding(10.dp),
        ) {
            Column {
                Text(
                    text = stringResource(Res.string.detail_smart_label),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = DZ.Blurple,
                    letterSpacing = 0.5.sp,
                )
                Spacer(Modifier.height(4.dp))
                val tipRes = focused?.kind?.let(::tipForKind) ?: Res.string.detail_smart_default
                Text(
                    text = stringResource(tipRes),
                    fontSize = 11.sp,
                    color = DZ.Text,
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        SecondaryButton(
            label = stringResource(Res.string.detail_action_reveal),
            enabled = focused != null,
        ) { focused?.let { onReveal(it) } }
        Spacer(Modifier.height(8.dp))
        PrimaryButton(
            label = stringResource(Res.string.detail_action_delete),
            shortcut = stringResource(Res.string.shortcut_delete),
            enabled = focused != null,
        ) { focused?.let { onDelete(it) } }
    }
}

private fun tipForKind(kind: FileKind): StringResource = when (kind) {
    FileKind.Folder -> Res.string.detail_smart_folder
    FileKind.Video -> Res.string.detail_smart_video
    FileKind.Archive -> Res.string.detail_smart_archive
    FileKind.Image -> Res.string.detail_smart_image
    FileKind.Doc -> Res.string.detail_smart_doc
    FileKind.Audio -> Res.string.detail_smart_audio
}

@Composable
private fun MetaGrid(focused: FileItem?, dash: String) {
    val rows = listOf(
        stringResource(Res.string.detail_meta_size) to
            (focused?.let { if (it.sizePending) dash else formatBytes(it.size) } ?: dash),
        stringResource(Res.string.detail_meta_kind) to
            (focused?.kind?.name?.lowercase(Locale.US) ?: dash),
        stringResource(Res.string.detail_meta_modified) to
            (focused?.modifiedMs?.let {
                SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(it))
            } ?: dash),
    )
    val sizeLabel = stringResource(Res.string.detail_meta_size)
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        rows.forEach { (k, v) ->
            Row {
                Text(k, fontSize = 11.sp, color = DZ.TextMuted, modifier = Modifier.width(40.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    text = v,
                    fontSize = 11.sp,
                    color = DZ.Text,
                    fontWeight = if (k == sizeLabel) FontWeight.Bold else FontWeight.Medium,
                    fontFamily = if (k == sizeLabel) DZ.FontMono else DZ.FontSystem,
                )
            }
        }
    }
}

@Composable
private fun PrimaryButton(label: String, shortcut: String?, enabled: Boolean, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 12.dp, shape = RoundedCornerShape(10.dp), clip = false)
            .clip(RoundedCornerShape(10.dp))
            .background(if (enabled) DZ.Blurple else DZ.Blurple.copy(alpha = 0.4f))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 8.dp),
    ) {
        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        if (shortcut != null) {
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.White.copy(alpha = 0.22f))
                    .padding(horizontal = 5.dp, vertical = 1.dp),
            ) {
                Text(shortcut, color = Color.White, fontSize = 10.sp, fontFamily = DZ.FontMono)
            }
        }
    }
}

@Composable
private fun SecondaryButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(DZ.ContentBg)
            .border(width = 1.dp, color = DZ.BorderStrong, shape = RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = DZ.Text)
    }
}

// ────────── Preview ──────────
@Preview
@Composable
private fun DetailPanelPreview() {
    val mock = FileItem(
        path = Paths.get("/preview/产品发布会.mov"),
        name = "产品发布会.mov",
        size = 9L * 1024 * 1024 * 1024 + 800L * 1024 * 1024,
        isDir = false,
        sizePending = false,
        kind = FileKind.Video,
        modifiedMs = 1735000000_000L,
    )
    Box(modifier = Modifier.size(220.dp, 600.dp).background(DZ.Bg).padding(10.dp)) {
        DetailPanel(focused = mock, onReveal = {}, onDelete = {})
    }
}

@Preview
@Composable
private fun DetailPanelEmptyPreview() {
    Box(modifier = Modifier.size(220.dp, 600.dp).background(DZ.Bg).padding(10.dp)) {
        DetailPanel(focused = null, onReveal = {}, onDelete = {})
    }
}
