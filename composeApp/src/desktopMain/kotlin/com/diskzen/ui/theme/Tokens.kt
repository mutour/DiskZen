package com.diskzen.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * DESIGN.md 第 2 / 3 / 4 / 5 / 6 节的色彩 / 字体 / 间距 / 圆角 / 阴影 token.
 * 严格 1:1 复刻设计规范, 不引入 Material Theme, 因为 macOS 风格有大量自定义.
 */
object DZ {

    // ── 2.1 主色 (Brand) ─────────────────────────────────────
    val Blurple = Color(0xFF5865F2)
    val BlurpleLight = Color(0xFF7983F5)
    val BlurpleSoft = Color(0x1A5865F2)   // alpha 0.10
    val BlurpleHover = Color(0x0D5865F2)  // alpha 0.05

    // ── 2.2 中性色 (Light) ───────────────────────────────────
    val Bg = Color(0xFFFAF7F2)
    val ContentBg = Color(0xFFFFFFFF)
    val SidebarBg = Color(0xFFF4EFE6)
    val Text = Color(0xFF1B1A1F)
    val TextMuted = Color(0xFF6E6B72)
    val TextFaint = Color(0xFFA39FA8)
    val Border = Color(0x14140F1E)         // rgba(20,15,30,0.08)
    val BorderStrong = Color(0x24140F1E)   // rgba(20,15,30,0.14)

    // ── 2.3 文件类型色 (严禁装饰使用) ────────────────────────
    val KindFolder = Blurple
    val KindVideo = Color(0xFFEB459E)
    val KindArchive = Color(0xFFF0B232)
    val KindImage = Color(0xFF23A55A)
    val KindDoc = Blurple
    val KindAudio = Color(0xFFF23F42)

    // ── 2.4 状态色 ───────────────────────────────────────────
    val Success = Color(0xFF23A55A)
    val Warning = Color(0xFFF0B232)
    val Danger = Color(0xFFF23F42)

    // ── 4 间距 ───────────────────────────────────────────────
    val SpaceXs: Dp = 4.dp
    val SpaceSm: Dp = 6.dp
    val SpaceMd: Dp = 8.dp
    val SpaceLg: Dp = 10.dp
    val SpaceXl: Dp = 14.dp
    val Space2xl: Dp = 20.dp

    // 4.1 行高 (List Density)
    val RowCompact: Dp = 26.dp
    val RowComfortable: Dp = 32.dp
    val RowSparse: Dp = 40.dp

    // ── 5 圆角 ───────────────────────────────────────────────
    val RadiusXs: Dp = 3.dp
    val RadiusSm: Dp = 4.dp
    val RadiusMd: Dp = 6.dp
    val RadiusLg: Dp = 10.dp
    val RadiusXl: Dp = 12.dp
    val Radius2xl: Dp = 16.dp

    // ── 7.6 侧栏 / 7.2 多栏列 / 7.7 详情面板 固定宽度 ────────
    val SidebarWidth: Dp = 196.dp
    val MillerColumnWidth: Dp = 224.dp
    val DetailPanelWidth: Dp = 200.dp

    // ── 字体族 (DESIGN.md 3.1) ──────────────────────────────
    /**
     * 系统默认字体族. macOS 上自动解析为 SF / PingFang.
     * Compose Desktop 不支持 -apple-system 字符串, FontFamily.Default 即为系统字体.
     */
    val FontSystem: FontFamily = FontFamily.Default

    /**
     * 等宽字体族, 用于大小数字与 kbd. 优先 SF Mono, 回退到 Monospace.
     * Compose Desktop 没有内建 SF Mono FontFamily, 保留 Monospace 占位,
     * 后续可通过 Resources.font 加载系统 SF Mono 文件.
     */
    val FontMono: FontFamily = FontFamily.Monospace
}

/**
 * Type Scale (DESIGN.md 3.2). 用结构化对象, 避免散落的 sp/Weight 字面量.
 */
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

/**
 * 文件类型枚举与对应颜色映射.
 */
enum class FileKind { Folder, Video, Archive, Image, Doc, Audio }

fun kindColor(kind: FileKind): Color = when (kind) {
    FileKind.Folder -> DZ.KindFolder
    FileKind.Video -> DZ.KindVideo
    FileKind.Archive -> DZ.KindArchive
    FileKind.Image -> DZ.KindImage
    FileKind.Doc -> DZ.KindDoc
    FileKind.Audio -> DZ.KindAudio
}
