package com.diskzen.ui.toolbar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuOpen
import androidx.compose.material.icons.filled.ViewSidebar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.diskzen.resources.Res
import com.diskzen.resources.toolbar_collapse_left
import com.diskzen.resources.toolbar_collapse_right
import com.diskzen.ui.theme.DZ
import org.jetbrains.compose.resources.stringResource

/**
 * 主区上方的薄 toolbar.
 * - 左端: 折叠左侧栏 按钮
 * - 中部: 当前路径标题 (灰字, 居中)
 * - 右端: 折叠右详情面板 按钮
 *
 * 高度 32dp, 拼在主内容卡片顶部, 视觉上是"内容的一部分", 不和 macOS 原生标题栏争夺.
 */
@Composable
fun ContentToolbar(
    title: String,
    leftCollapsed: Boolean,
    rightCollapsed: Boolean,
    onToggleLeft: () -> Unit,
    onToggleRight: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .height(32.dp)
            .background(DZ.ContentBg)
            .padding(horizontal = 6.dp),
    ) {
        ToolbarButton(
            icon = Icons.Filled.ViewSidebar,
            active = leftCollapsed,
            tooltip = stringResource(Res.string.toolbar_collapse_left),
            onClick = onToggleLeft,
        )
        Spacer(Modifier.width(2.dp))
        Text(
            text = title,
            modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = DZ.TextMuted,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.width(2.dp))
        ToolbarButton(
            // 用 ViewSidebar 镜像翻转表达"右侧栏"
            icon = Icons.Filled.MenuOpen,
            mirror = true,
            active = rightCollapsed,
            tooltip = stringResource(Res.string.toolbar_collapse_right),
            onClick = onToggleRight,
        )
    }
}

// ────────── Preview ──────────
@Preview
@Composable
private fun ContentToolbarPreview() {
    Box(modifier = Modifier.size(720.dp, 40.dp).background(DZ.Bg)) {
        ContentToolbar(
            title = "开发  ›  node_modules  ›  .pnpm",
            leftCollapsed = false,
            rightCollapsed = false,
            onToggleLeft = {},
            onToggleRight = {},
        )
    }
}

@Composable
private fun ToolbarButton(
    icon: ImageVector,
    active: Boolean,
    tooltip: String,
    onClick: () -> Unit,
    mirror: Boolean = false,
) {
    val bg = if (active) DZ.BlurpleSoft else Color.Transparent
    val tint = if (active) DZ.Blurple else DZ.TextMuted
    Box(
        modifier = Modifier
            .size(width = 28.dp, height = 22.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = tooltip,
            modifier = Modifier
                .size(14.dp)
                .then(if (mirror) Modifier.graphicsLayer(scaleX = -1f) else Modifier),
            tint = tint,
        )
    }
}
