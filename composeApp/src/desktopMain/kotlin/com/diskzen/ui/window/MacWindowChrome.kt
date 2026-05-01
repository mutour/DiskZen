package com.diskzen.ui.window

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.diskzen.ui.theme.DZ
import androidx.compose.ui.tooling.preview.Preview

/**
 * 自绘 macOS 风格标题栏.
 * 设计稿在嵌入预览里画了红/黄/绿圆点; 真机上 macOS 自带的窗口控件已存在,
 * 这里仅当 undecorated window 时使用; M1 用 Compose 默认装饰窗口, 此组件
 * 仍提供 "折叠左/右栏" 两个按钮, 整体风格保持低调.
 */
@Composable
fun TitleBar(
    title: String,
    leftCollapsed: Boolean,
    rightCollapsed: Boolean,
    onToggleLeft: () -> Unit,
    onToggleRight: () -> Unit,
    showTrafficLights: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .padding(horizontal = 14.dp),
    ) {
        if (showTrafficLights) {
            // 红黄绿
            listOf(Color(0xFFFF5F57), Color(0xFFFEBC2E), Color(0xFF28C840)).forEach { c ->
                Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(c))
                Spacer(Modifier.width(7.dp))
            }
            Spacer(Modifier.width(3.dp))
        }
        CollapseButton(side = Side.Left, collapsed = leftCollapsed, onClick = onToggleLeft)
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = DZ.TextMuted,
        )
        Spacer(modifier = Modifier.weight(1f))
        CollapseButton(side = Side.Right, collapsed = rightCollapsed, onClick = onToggleRight)
    }
}

// ────────── Preview ──────────
@Preview
@Composable
private fun TitleBarPreview() {
    Box(modifier = Modifier.fillMaxWidth().background(DZ.Bg)) {
        TitleBar(
            title = "DiskZen — 开发",
            leftCollapsed = false,
            rightCollapsed = false,
            onToggleLeft = {},
            onToggleRight = {},
            showTrafficLights = true,
        )
    }
}

private enum class Side { Left, Right }

@Composable
private fun CollapseButton(side: Side, collapsed: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(width = 26.dp, height = 22.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (collapsed) DZ.BlurpleSoft else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        // 简化绘制: 用两个矩形拼出"分栏小图标"
        Row(verticalAlignment = Alignment.CenterVertically) {
            val active = if (collapsed) DZ.Blurple else DZ.TextMuted
            Box(
                modifier = Modifier
                    .size(width = 4.dp, height = 11.dp)
                    .clip(RoundedCornerShape(1.5.dp))
                    .background(if (side == Side.Left && !collapsed) active.copy(alpha = 0.4f) else Color.Transparent)
                    .padding(0.dp),
            )
            Box(
                modifier = Modifier
                    .size(width = 1.dp, height = 11.dp)
                    .background(active),
            )
            Box(
                modifier = Modifier
                    .size(width = 6.dp, height = 11.dp)
                    .background(active.copy(alpha = if (side == Side.Left) 0f else 0.4f)),
            )
            Box(
                modifier = Modifier
                    .size(width = 1.dp, height = 11.dp)
                    .background(active),
            )
            Box(
                modifier = Modifier
                    .size(width = 4.dp, height = 11.dp)
                    .background(if (side == Side.Right && !collapsed) active.copy(alpha = 0.4f) else Color.Transparent),
            )
        }
    }
}
