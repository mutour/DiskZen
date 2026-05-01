package com.diskzen.ui.icons

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.diskzen.ui.theme.DZ
import org.jetbrains.skia.Image as SkiaImage
import androidx.compose.ui.graphics.toComposeImageBitmap

/**
 * 应用 logo. 优先读 desktopMain/resources/app-icon.png, 读不到时回退到一个
 * 简单的 Blurple 方块 (避免空白).
 *
 * 用户把外部 PNG 落到该路径后重新跑就能看到真图.
 */
@Composable
fun AppLogo(size: Dp, modifier: Modifier = Modifier) {
    val painter = remember { loadAppIconPainter() }
    if (painter != null) {
        Image(
            painter = painter,
            contentDescription = "DiskZen",
            modifier = modifier.size(size).clip(RoundedCornerShape(size * 0.22f)),
            contentScale = ContentScale.Fit,
        )
    } else {
        FallbackLogo(size = size, modifier = modifier)
    }
}

/**
 * 占位 logo: Blurple 圆角方块 + 内嵌白方块. 跟之前的设计一致.
 */
@Composable
private fun FallbackLogo(size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.22f))
            .background(DZ.Blurple),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(size * 0.5f)
                .clip(RoundedCornerShape(size * 0.1f))
                .background(Color.White),
        )
    }
}

/**
 * 从 classpath 读 app-icon.png. 若读到的是占位 1x1 png, 也返回 painter; UI 看起来会
 * 是一个细小色块 — 用户要看到真 logo 必须把真图替换到 desktopMain/resources/app-icon.png.
 *
 * 失败时返回 null, 由调用方走 [FallbackLogo] 路径.
 */
private fun loadAppIconPainter(): Painter? = try {
    val bytes = AppIconLoader::class.java.classLoader
        ?.getResourceAsStream("app-icon.png")
        ?.use { it.readAllBytes() }
        ?: return null
    if (bytes.size < 200) return null   // 1x1 占位 PNG 大小约 68 字节, 视为"未替换", 走回退
    val skiaImage = SkiaImage.makeFromEncoded(bytes)
    BitmapPainter(skiaImage.toComposeImageBitmap())
} catch (_: Throwable) {
    null
}

private object AppIconLoader
