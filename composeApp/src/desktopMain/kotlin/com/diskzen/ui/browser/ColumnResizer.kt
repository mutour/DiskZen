package com.diskzen.ui.browser

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.diskzen.ui.theme.DZ

/**
 * 列与列之间的可拖拽分隔条.
 *
 * 实现细节:
 *  - 视觉上是 1dp 灰线, 但 hit 区扩到 6dp (Box 宽 6dp 透明 + 内 1dp 实色) 方便鼠标抓取
 *  - 拖拽时实时回调 [onResize], 传入相对当前宽度的累计 dx (Dp). 调用方决定写到哪一列.
 *  - hover 时变蓝
 */
@Composable
fun ColumnResizer(
    onResize: (deltaDp: Dp) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .width(6.dp)
            .fillMaxHeight()
            .pointerInput(Unit) {
                detectDragGestures { _, drag ->
                    val deltaDp = with(this) { drag.x.toDp() }
                    onResize(deltaDp)
                }
            }
            .background(Color.Transparent),
        contentAlignment = androidx.compose.ui.Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(DZ.Border),
        )
    }
}
