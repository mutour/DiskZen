package com.diskzen.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import com.diskzen.ui.theme.FileKind

/**
 * SVG 图标的 Compose 移植. 与 design/icons.jsx 一一对应.
 *
 * 实现策略: 用 Canvas + 路径手绘, viewBox 与原 SVG 一致, 渲染时按 size 等比缩放.
 * 这样每个图标的源代码贴合 SVG 数值, 后续要改也直接抄 SVG.
 */
object DZIcon {

    @Composable
    fun Folder(size: Dp, color: Color, modifier: Modifier = Modifier) =
        IconCanvas(size, modifier, viewBox = 24f) {
            // M3 6 a2 2 0 0 1 2-2 h4 l2 2 h8 a2 2 0 0 1 2 2 v10 a2 2 0 0 1-2 2 H5 a2 2 0 0 1-2-2 z
            val p = Path().apply {
                moveTo(3f, 6f)
                cubicTo(3f, 4.9f, 3.9f, 4f, 5f, 4f)
                lineTo(9f, 4f); lineTo(11f, 6f); lineTo(19f, 6f)
                cubicTo(20.1f, 6f, 21f, 6.9f, 21f, 8f)
                lineTo(21f, 18f)
                cubicTo(21f, 19.1f, 20.1f, 20f, 19f, 20f)
                lineTo(5f, 20f)
                cubicTo(3.9f, 20f, 3f, 19.1f, 3f, 18f)
                close()
            }
            drawPath(p, color)
        }

    @Composable
    fun Video(size: Dp, color: Color, modifier: Modifier = Modifier) =
        IconCanvas(size, modifier, viewBox = 24f) {
            val rect = Path().apply { addRoundRect(RoundRect(3f, 6f, 17f, 18f, 2f, 2f)) }
            val tri = Path().apply {
                moveTo(17f, 10f); lineTo(22f, 7f); lineTo(22f, 17f); lineTo(17f, 13f); close()
            }
            drawPath(rect, color)
            drawPath(tri, color)
        }

    @Composable
    fun Archive(size: Dp, color: Color, modifier: Modifier = Modifier) =
        IconCanvas(size, modifier, viewBox = 24f) {
            val top = Path().apply { addRoundRect(RoundRect(3f, 4f, 21f, 8f, 1f, 1f)) }
            val body = Path().apply {
                fillType = PathFillType.EvenOdd
                moveTo(5f, 9f); lineTo(19f, 9f); lineTo(19f, 19f)
                cubicTo(19f, 20.1f, 18.1f, 21f, 17f, 21f)
                lineTo(7f, 21f)
                cubicTo(5.9f, 21f, 5f, 20.1f, 5f, 19f)
                close()
                addRoundRect(RoundRect(10f, 13f, 14f, 15f, 0f, 0f))
            }
            drawPath(top, color)
            drawPath(body, color)
        }

    @Composable
    fun Image(size: Dp, color: Color, modifier: Modifier = Modifier) =
        IconCanvas(size, modifier, viewBox = 24f) {
            val rect = Path().apply { addRoundRect(RoundRect(3f, 4f, 21f, 20f, 2f, 2f)) }
            val sun = Path().apply { addOval(Rect(7f, 8f, 11f, 12f)) }
            val mountain = Path().apply {
                moveTo(5f, 18f); lineTo(9f, 13f); lineTo(12f, 16f); lineTo(15f, 12f); lineTo(20f, 18f); close()
            }
            drawPath(rect, color)
            drawPath(sun, Color.White)
            drawPath(mountain, Color.White)
        }

    @Composable
    fun Doc(size: Dp, color: Color, modifier: Modifier = Modifier) =
        IconCanvas(size, modifier, viewBox = 24f) {
            val body = Path().apply {
                moveTo(6f, 2f); lineTo(14f, 2f); lineTo(19f, 7f); lineTo(19f, 20f)
                cubicTo(19f, 21.1f, 18.1f, 22f, 17f, 22f)
                lineTo(6f, 22f)
                cubicTo(4.9f, 22f, 4f, 21.1f, 4f, 20f)
                lineTo(4f, 4f)
                cubicTo(4f, 2.9f, 4.9f, 2f, 6f, 2f)
                close()
            }
            val flap = Path().apply {
                moveTo(14f, 2f); lineTo(14f, 7f); lineTo(19f, 7f); close()
            }
            drawPath(body, color)
            drawPath(flap, Color.White.copy(alpha = 0.4f))
        }

    @Composable
    fun Audio(size: Dp, color: Color, modifier: Modifier = Modifier) =
        IconCanvas(size, modifier, viewBox = 24f) {
            val stem = Path().apply {
                moveTo(9f, 18f); lineTo(9f, 8f); lineTo(19f, 5f); lineTo(19f, 15f)
            }
            stroke(stem, color, w = 1.5f)
            drawPath(Path().apply { addOval(Rect(3f, 15f, 9f, 21f)) }, color)
            drawPath(Path().apply { addOval(Rect(13f, 12f, 19f, 18f)) }, color)
        }

    @Composable
    fun ChevronRight(size: Dp, color: Color, modifier: Modifier = Modifier) =
        IconCanvas(size, modifier, viewBox = 12f) {
            stroke(Path().apply { moveTo(4.5f, 3f); lineTo(7.5f, 6f); lineTo(4.5f, 9f) }, color, w = 1.6f)
        }

    @Composable
    fun ChevronDown(size: Dp, color: Color, modifier: Modifier = Modifier) =
        IconCanvas(size, modifier, viewBox = 12f) {
            stroke(Path().apply { moveTo(3f, 4.5f); lineTo(6f, 7.5f); lineTo(9f, 4.5f) }, color, w = 1.6f)
        }

    @Composable
    fun Trash(size: Dp, color: Color, modifier: Modifier = Modifier) =
        IconCanvas(size, modifier, viewBox = 16f) {
            // 上沿
            stroke(Path().apply { moveTo(2.5f, 4.5f); lineTo(13.5f, 4.5f) }, color, w = 1.4f)
            // 把手
            stroke(Path().apply {
                moveTo(6f, 4.5f); lineTo(6f, 3f)
                cubicTo(6f, 2.45f, 6.45f, 2f, 7f, 2f)
                lineTo(9f, 2f)
                cubicTo(9.55f, 2f, 10f, 2.45f, 10f, 3f)
                lineTo(10f, 4.5f)
            }, color, w = 1.4f)
            // 桶身
            stroke(Path().apply {
                moveTo(4f, 4.5f); lineTo(4f, 13f)
                cubicTo(4f, 13.83f, 4.67f, 14.5f, 5.5f, 14.5f)
                lineTo(10.5f, 14.5f)
                cubicTo(11.33f, 14.5f, 12f, 13.83f, 12f, 13f)
                lineTo(12f, 4.5f)
            }, color, w = 1.4f)
        }

    @Composable
    fun Search(size: Dp, color: Color, modifier: Modifier = Modifier) =
        IconCanvas(size, modifier, viewBox = 14f) {
            stroke(Path().apply { addOval(Rect(1.5f, 1.5f, 10.5f, 10.5f)) }, color, w = 1.5f)
            stroke(Path().apply { moveTo(9.5f, 9.5f); lineTo(13f, 13f) }, color, w = 1.5f)
        }

    @Composable
    fun Home(size: Dp, color: Color, modifier: Modifier = Modifier) =
        IconCanvas(size, modifier, viewBox = 16f) {
            val p = Path().apply {
                moveTo(8f, 1f); lineTo(15f, 7f); lineTo(15f, 15f)
                cubicTo(15f, 15.55f, 14.55f, 16f, 14f, 16f)
                lineTo(11f, 16f); lineTo(11f, 11f); lineTo(5f, 11f); lineTo(5f, 16f); lineTo(2f, 16f)
                cubicTo(1.45f, 16f, 1f, 15.55f, 1f, 15f)
                lineTo(1f, 7f)
                close()
            }
            drawPath(p, color)
        }

    @Composable
    fun Download(size: Dp, color: Color, modifier: Modifier = Modifier) =
        IconCanvas(size, modifier, viewBox = 16f) {
            stroke(Path().apply { moveTo(8f, 2f); lineTo(8f, 11f) }, color, w = 1.5f)
            stroke(Path().apply { moveTo(5f, 8f); lineTo(8f, 11f); lineTo(11f, 8f) }, color, w = 1.5f)
            stroke(Path().apply { moveTo(2f, 13f); lineTo(14f, 13f) }, color, w = 1.5f)
        }

    @Composable
    fun Desktop(size: Dp, color: Color, modifier: Modifier = Modifier) =
        IconCanvas(size, modifier, viewBox = 16f) {
            stroke(Path().apply { addRoundRect(RoundRect(2f, 3f, 14f, 11f, 1f, 1f)) }, color, w = 1.5f)
            stroke(Path().apply { moveTo(6f, 14f); lineTo(10f, 14f) }, color, w = 1.5f)
            stroke(Path().apply { moveTo(8f, 11f); lineTo(8f, 14f) }, color, w = 1.5f)
        }

    @Composable
    fun App(size: Dp, color: Color, modifier: Modifier = Modifier) =
        IconCanvas(size, modifier, viewBox = 16f) {
            listOf(
                RoundRect(2f, 2f, 7f, 7f, 1f, 1f),
                RoundRect(9f, 2f, 14f, 7f, 1f, 1f),
                RoundRect(2f, 9f, 7f, 14f, 1f, 1f),
                RoundRect(9f, 9f, 14f, 14f, 1f, 1f),
            ).forEach { r -> drawPath(Path().apply { addRoundRect(r) }, color) }
        }

    @Composable
    fun Shield(size: Dp, color: Color, modifier: Modifier = Modifier) =
        IconCanvas(size, modifier, viewBox = 16f) {
            val p = Path().apply {
                moveTo(8f, 1f); lineTo(14f, 3f); lineTo(14f, 8f)
                cubicTo(14f, 12f, 11.5f, 14.5f, 8f, 15f)
                cubicTo(4.5f, 14.5f, 2f, 12f, 2f, 8f)
                lineTo(2f, 3f)
                close()
            }
            drawPath(p, color)
        }

    @Composable
    fun Spark(size: Dp, color: Color, modifier: Modifier = Modifier) =
        IconCanvas(size, modifier, viewBox = 16f) {
            val p = Path().apply {
                moveTo(8f, 1f); lineTo(9.5f, 6.5f); lineTo(14f, 8f)
                lineTo(9.5f, 9.5f); lineTo(8f, 14f); lineTo(6.5f, 9.5f)
                lineTo(2f, 8f); lineTo(6.5f, 6.5f); close()
            }
            drawPath(p, color)
        }
}

/**
 * 通用图标容器: 内部传入 viewBox, 把 DrawScope 缩放到 viewBox 单位下绘图.
 */
@Composable
private fun IconCanvas(
    size: Dp,
    modifier: Modifier = Modifier,
    viewBox: Float,
    draw: DrawScope.() -> Unit,
) {
    Canvas(modifier = modifier.then(Modifier.size(size))) {
        val s = this.size.minDimension / viewBox
        scale(scaleX = s, scaleY = s, pivot = Offset.Zero) {
            draw()
        }
    }
}

/** 描边帮手, 简化重复的 Stroke 配置. */
private fun DrawScope.stroke(path: Path, color: Color, w: Float) {
    drawPath(path, color, style = Stroke(width = w, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/**
 * 文件类型 → 字形, 详情面板大图标用得上.
 */
@Composable
fun KindGlyph(kind: FileKind, color: Color, size: Dp, modifier: Modifier = Modifier) {
    when (kind) {
        FileKind.Folder -> DZIcon.Folder(size, color, modifier)
        FileKind.Video -> DZIcon.Video(size, color, modifier)
        FileKind.Archive -> DZIcon.Archive(size, color, modifier)
        FileKind.Image -> DZIcon.Image(size, color, modifier)
        FileKind.Doc -> DZIcon.Doc(size, color, modifier)
        FileKind.Audio -> DZIcon.Audio(size, color, modifier)
    }
}
