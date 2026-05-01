package com.diskzen.ui.toast

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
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
import com.diskzen.resources.Res
import com.diskzen.resources.batch_action_delete
import com.diskzen.resources.batch_cancel
import com.diskzen.resources.batch_count
import com.diskzen.resources.shortcut_delete
import com.diskzen.ui.theme.DZ
import com.diskzen.ui.theme.formatBytes
import org.jetbrains.compose.resources.stringResource

/**
 * 多选批量操作栏 (DESIGN.md 7.5).
 * - 出现条件: 选中数 > 1
 * - Blurple 实色填充, 与 UndoToast 同位置
 * - 内容: [N 项徽章] [总大小] [取消] [移到保险箱 ⌘⌫]
 */
@Composable
fun BatchBar(
    visible: Boolean,
    count: Int,
    totalSize: Long,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .widthIn(min = 380.dp)
                .shadow(elevation = 32.dp, shape = RoundedCornerShape(12.dp), clip = false)
                .clip(RoundedCornerShape(12.dp))
                .background(DZ.Blurple)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            // 项数徽章
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.22f))
                    .padding(horizontal = 9.dp, vertical = 2.dp),
            ) {
                Text(
                    text = stringResource(Res.string.batch_count, count),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = DZ.FontMono,
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = "共 ${formatBytes(totalSize)}",
                modifier = Modifier.weight(1f),
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            )
            // 取消按钮
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .border(width = 1.dp, color = Color.White.copy(alpha = 0.3f), shape = RoundedCornerShape(6.dp))
                    .clickable(onClick = onCancel)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = stringResource(Res.string.batch_cancel),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.width(6.dp))
            // 主按钮: 移到保险箱 (反白)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White)
                    .clickable(onClick = onDelete)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
            ) {
                Text(
                    text = stringResource(Res.string.batch_action_delete),
                    color = DZ.Blurple,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(3.dp))
                        .background(DZ.BlurpleSoft)
                        .padding(horizontal = 4.dp, vertical = 1.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.shortcut_delete),
                        color = DZ.Blurple,
                        fontSize = 10.sp,
                        fontFamily = DZ.FontMono,
                    )
                }
            }
        }
    }
}
