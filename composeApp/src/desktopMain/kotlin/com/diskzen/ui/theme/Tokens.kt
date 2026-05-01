package com.diskzen.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * DESIGN.md token. 主题相关的颜色 (Bg/Text 等) 现在通过 [LocalDZScheme]
 * CompositionLocal 提供, 因此 [DZ.Bg] 等是 @Composable getter.
 *
 * 不主题相关的 (品牌色 / 文件类型色 / 间距 / 字体) 仍是静态常量, 直接访问.
 */

/** 主题方案 — 切 light / dark 时只换这些. */
data class DZColorScheme(
    val bg: Color,
    val contentBg: Color,
    val sidebarBg: Color,
    val text: Color,
    val textMuted: Color,
    val textFaint: Color,
    val border: Color,
    val borderStrong: Color,
)

val LightDZScheme = DZColorScheme(
    bg = Color(0xFFFAF7F2),
    contentBg = Color(0xFFFFFFFF),
    sidebarBg = Color(0xFFF4EFE6),
    text = Color(0xFF1B1A1F),
    textMuted = Color(0xFF6E6B72),
    textFaint = Color(0xFFA39FA8),
    border = Color(0x14140F1E),
    borderStrong = Color(0x24140F1E),
)

val DarkDZScheme = DZColorScheme(
    bg = Color(0xFF1B1A1F),
    contentBg = Color(0xFF24232A),
    sidebarBg = Color(0xFF1F1E24),
    text = Color(0xFFEEEAF1),
    textMuted = Color(0xFF9F9CA6),
    textFaint = Color(0xFF6E6B72),
    border = Color(0x1FFFFFFF),
    borderStrong = Color(0x33FFFFFF),
)

val LocalDZScheme = staticCompositionLocalOf { LightDZScheme }

/**
 * 设计 token 单点入口. 主题相关的属性是 @Composable getter, 必须在 composable 调用.
 * 品牌 / 状态 / 类型颜色是静态.
 */
object DZ {

    // ── 主题相关 (随 LocalDZScheme 切换) ──────────────────
    val Bg: Color @Composable get() = LocalDZScheme.current.bg
    val ContentBg: Color @Composable get() = LocalDZScheme.current.contentBg
    val SidebarBg: Color @Composable get() = LocalDZScheme.current.sidebarBg
    val Text: Color @Composable get() = LocalDZScheme.current.text
    val TextMuted: Color @Composable get() = LocalDZScheme.current.textMuted
    val TextFaint: Color @Composable get() = LocalDZScheme.current.textFaint
    val Border: Color @Composable get() = LocalDZScheme.current.border
    val BorderStrong: Color @Composable get() = LocalDZScheme.current.borderStrong

    // ── 品牌 / 状态 / 类型 (静态) ────────────────────────
    val Blurple = Color(0xFF5865F2)
    val BlurpleLight = Color(0xFF7983F5)
    val BlurpleSoft = Color(0x1A5865F2)
    val BlurpleHover = Color(0x0D5865F2)

    val KindFolder = Blurple
    val KindVideo = Color(0xFFEB459E)
    val KindArchive = Color(0xFFF0B232)
    val KindImage = Color(0xFF23A55A)
    val KindDoc = Blurple
    val KindAudio = Color(0xFFF23F42)

    val Success = Color(0xFF23A55A)
    val Warning = Color(0xFFF0B232)
    val Danger = Color(0xFFF23F42)

    // ── 间距 ────────────────────────────────────────────
    val SpaceXs: Dp = 4.dp
    val SpaceSm: Dp = 6.dp
    val SpaceMd: Dp = 8.dp
    val SpaceLg: Dp = 10.dp
    val SpaceXl: Dp = 14.dp
    val Space2xl: Dp = 20.dp

    val RowCompact: Dp = 26.dp
    val RowComfortable: Dp = 32.dp
    val RowSparse: Dp = 40.dp

    // ── 圆角 ────────────────────────────────────────────
    val RadiusXs: Dp = 3.dp
    val RadiusSm: Dp = 4.dp
    val RadiusMd: Dp = 6.dp
    val RadiusLg: Dp = 10.dp
    val RadiusXl: Dp = 12.dp
    val Radius2xl: Dp = 16.dp

    // ── 固定宽度 ────────────────────────────────────────
    val SidebarWidth: Dp = 196.dp
    val MillerColumnWidth: Dp = 224.dp
    val DetailPanelWidth: Dp = 200.dp

    // ── 字体 ────────────────────────────────────────────
    val FontSystem: FontFamily = FontFamily.Default
    val FontMono: FontFamily = FontFamily.Monospace
}

object DZType {
    data class Style(
        val size: androidx.compose.ui.unit.TextUnit,
        val weight: FontWeight,
        val mono: Boolean = false,
        val letterSpacing: androidx.compose.ui.unit.TextUnit = 0.sp,
    )

    val Display = Style(36.sp, FontWeight.Bold)
    val H1 = Style(18.sp, FontWeight.Bold)
    val H2 = Style(14.sp, FontWeight.Bold)
    val Body = Style(13.sp, FontWeight.Medium)
    val BodySm = Style(12.sp, FontWeight.Medium)
    val Caption = Style(11.5.sp, FontWeight.Medium)
    val Meta = Style(11.sp, FontWeight.Medium)
    val Mono = Style(10.5.sp, FontWeight.Medium, mono = true)
    val Micro = Style(10.sp, FontWeight.Bold, letterSpacing = 0.5.sp)
    val Nano = Style(9.5.sp, FontWeight.Bold)
}

enum class FileKind { Folder, Video, Archive, Image, Doc, Audio }

fun kindColor(kind: FileKind): Color = when (kind) {
    FileKind.Folder -> DZ.KindFolder
    FileKind.Video -> DZ.KindVideo
    FileKind.Archive -> DZ.KindArchive
    FileKind.Image -> DZ.KindImage
    FileKind.Doc -> DZ.KindDoc
    FileKind.Audio -> DZ.KindAudio
}
