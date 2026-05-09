package com.diskzen.ui.icons

import androidx.compose.foundation.layout.size
import androidx.compose.material.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DesktopMac
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import com.diskzen.ui.theme.FileKind

/**
 * 图标库. 直接复用 Material Icons Extended (artifact 1.7.3, 与 CMP 1.10 主库混用).
 *
 * 调用约定保持 DZIcon.Xxx(size, color, modifier), 不影响外部. Icon 内部用 SrcIn
 * blend 着色, 任意尺寸保持 crisp.
 */
object DZIcon {

    @Composable fun Folder(size: Dp, color: Color, modifier: Modifier = Modifier) =
        Render(Icons.Filled.Folder, size, color, modifier)

    @Composable fun Video(size: Dp, color: Color, modifier: Modifier = Modifier) =
        Render(Icons.Filled.Movie, size, color, modifier)

    @Composable fun Archive(size: Dp, color: Color, modifier: Modifier = Modifier) =
        Render(Icons.Outlined.Archive, size, color, modifier)

    @Composable fun Image(size: Dp, color: Color, modifier: Modifier = Modifier) =
        Render(Icons.Filled.Image, size, color, modifier)

    @Composable fun Doc(size: Dp, color: Color, modifier: Modifier = Modifier) =
        Render(Icons.Filled.Description, size, color, modifier)

    @Composable fun Audio(size: Dp, color: Color, modifier: Modifier = Modifier) =
        Render(Icons.Filled.MusicNote, size, color, modifier)

    @Composable fun ChevronRight(size: Dp, color: Color, modifier: Modifier = Modifier) =
        Render(Icons.Filled.ChevronRight, size, color, modifier)

    @Composable fun ChevronDown(size: Dp, color: Color, modifier: Modifier = Modifier) =
        Render(Icons.Filled.ExpandMore, size, color, modifier)

    @Composable fun Trash(size: Dp, color: Color, modifier: Modifier = Modifier) =
        Render(Icons.Filled.Delete, size, color, modifier)

    @Composable fun Search(size: Dp, color: Color, modifier: Modifier = Modifier) =
        Render(Icons.Filled.Search, size, color, modifier)

    @Composable fun Home(size: Dp, color: Color, modifier: Modifier = Modifier) =
        Render(Icons.Filled.Home, size, color, modifier)

    @Composable fun Download(size: Dp, color: Color, modifier: Modifier = Modifier) =
        Render(Icons.Filled.Download, size, color, modifier)

    @Composable fun Desktop(size: Dp, color: Color, modifier: Modifier = Modifier) =
        Render(Icons.Filled.DesktopMac, size, color, modifier)

    @Composable fun App(size: Dp, color: Color, modifier: Modifier = Modifier) =
        Render(Icons.Filled.Apps, size, color, modifier)

    @Composable fun Shield(size: Dp, color: Color, modifier: Modifier = Modifier) =
        Render(Icons.Filled.Shield, size, color, modifier)

    @Composable fun Storage(size: Dp, color: Color, modifier: Modifier = Modifier) =
        Render(Icons.Filled.Storage, size, color, modifier)

    @Composable fun Spark(size: Dp, color: Color, modifier: Modifier = Modifier) =
        Render(Icons.Filled.AutoAwesome, size, color, modifier)

    @Composable fun Copy(size: Dp, color: Color, modifier: Modifier = Modifier) =
        Render(Icons.Filled.ContentCopy, size, color, modifier)
}

@Composable
private fun Render(vector: ImageVector, size: Dp, color: Color, modifier: Modifier) {
    Icon(
        imageVector = vector,
        contentDescription = null,
        modifier = Modifier.size(size).then(modifier),
        tint = color,
    )
}

/**
 * 文件类型 → 字形, 详情面板 / 行内图标都用得上.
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
