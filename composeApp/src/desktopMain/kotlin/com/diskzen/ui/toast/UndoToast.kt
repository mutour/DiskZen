package com.diskzen.ui.toast

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.diskzen.ToastEvent
import com.diskzen.ToastModel
import com.diskzen.resources.Res
import com.diskzen.resources.toast_deleted_batch
import com.diskzen.resources.toast_deleted_single
import com.diskzen.resources.toast_undo
import com.diskzen.ui.icons.DZIcon
import com.diskzen.ui.theme.DZ
import com.diskzen.ui.theme.formatBytes
import org.jetbrains.compose.resources.stringResource

/**
 * 撤回 Toast (DESIGN.md 7.4):
 * - 黑底白字, 圆角 12, shadow-2
 * - 内容: [shield 图标][文案][Undo 按钮 + ⌘Z]
 * - 5 秒后自动消失 (定时由 AppState 控制, UI 只负责显示)
 *
 * 该组件本身无定位逻辑, 由父级用 Box.align 等放在合适位置.
 */
@Composable
fun UndoToast(
    model: ToastModel?,
    onUndo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = model != null,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
        modifier = modifier,
    ) {
        val m = model ?: return@AnimatedVisibility
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .widthIn(min = 380.dp)
                .shadow(elevation = 32.dp, shape = RoundedCornerShape(12.dp), clip = false)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1B1A1F))
                .padding(start = 14.dp, end = 12.dp, top = 9.dp, bottom = 9.dp),
        ) {
            DZIcon.Shield(14.dp, DZ.Success)
            Spacer(Modifier.width(10.dp))
            val text = when (val e = m.event) {
                is ToastEvent.DeletedSingle -> stringResource(Res.string.toast_deleted_single, e.name)
                is ToastEvent.DeletedBatch -> stringResource(Res.string.toast_deleted_batch, e.count)
            }
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = text,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )
                if (m.sizeBytes > 0) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "(${formatBytes(m.sizeBytes)})",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                        fontFamily = DZ.FontMono,
                    )
                }
            }
            if (m.canUndo) {
                Spacer(Modifier.width(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onUndo)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = "↶ " + stringResource(Res.string.toast_undo),
                        color = DZ.BlurpleLight,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color.White.copy(alpha = 0.10f))
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                    ) {
                        Text(
                            text = "⌘Z",
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 10.sp,
                            fontFamily = DZ.FontMono,
                        )
                    }
                }
            }
        }
    }
}
