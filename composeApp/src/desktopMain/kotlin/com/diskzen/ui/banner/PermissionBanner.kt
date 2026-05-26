package com.diskzen.ui.banner

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.diskzen.resources.Res
import com.diskzen.resources.banner_dismiss
import com.diskzen.resources.banner_permission_body
import com.diskzen.resources.banner_permission_open
import com.diskzen.resources.banner_permission_title
import com.diskzen.ui.icons.DZIcon
import com.diskzen.ui.theme.DZ
import org.jetbrains.compose.resources.stringResource

/**
 * macOS 权限引导横幅.
 *
 * 触发: 用户选了一个目录, Scanner 抛 AccessDeniedException → AppState.error =
 * AppError.PermissionDenied. 横幅显示在主区顶部, 让用户一键跳到 系统设置 →
 * 隐私与安全 → 完全磁盘访问.
 */
@Composable
fun PermissionBanner(
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(DZ.Warning.copy(alpha = 0.12f))
            .border(width = 1.dp, color = DZ.Warning.copy(alpha = 0.4f), shape = RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Box(
            modifier = Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(DZ.Warning),
            contentAlignment = Alignment.Center,
        ) { DZIcon.Shield(14.dp, Color.White) }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.banner_permission_title),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = DZ.Text,
            )
            Spacer(Modifier.size(2.dp))
            Text(
                text = stringResource(Res.string.banner_permission_body),
                fontSize = 11.sp,
                color = DZ.TextMuted,
            )
        }
        Spacer(Modifier.width(10.dp))
        SmallButton(
            label = stringResource(Res.string.banner_dismiss),
            primary = false,
            onClick = onDismiss,
        )
        Spacer(Modifier.width(6.dp))
        SmallButton(
            label = stringResource(Res.string.banner_permission_open),
            primary = true,
            onClick = onOpenSettings,
        )
    }
}

@Composable
private fun SmallButton(label: String, primary: Boolean, onClick: () -> Unit) {
    val bg = if (primary) DZ.Blurple else DZ.ContentBg
    val fg = if (primary) Color.White else DZ.Text
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .border(width = if (primary) 0.dp else 1.dp, color = DZ.BorderStrong, shape = RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(label, color = fg, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
    }
}
