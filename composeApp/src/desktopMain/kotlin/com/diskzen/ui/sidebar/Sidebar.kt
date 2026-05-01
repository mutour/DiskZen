package com.diskzen.ui.sidebar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.diskzen.domain.disk.DiskInfo
import com.diskzen.resources.Res
import com.diskzen.resources.app_name
import com.diskzen.resources.app_version_label
import com.diskzen.resources.disk_section_title
import com.diskzen.resources.disk_used_of_total
import com.diskzen.resources.sidebar_choose_folder
import com.diskzen.resources.sidebar_loc_applications
import com.diskzen.resources.sidebar_loc_desktop
import com.diskzen.resources.sidebar_loc_documents
import com.diskzen.resources.sidebar_loc_downloads
import com.diskzen.resources.sidebar_loc_home
import com.diskzen.resources.sidebar_loc_root
import com.diskzen.resources.sidebar_section_locations
import com.diskzen.resources.sidebar_section_trash
import com.diskzen.resources.sidebar_vault
import com.diskzen.ui.icons.AppLogo
import com.diskzen.ui.icons.DZIcon
import com.diskzen.ui.theme.DZ
import com.diskzen.ui.theme.formatBytes
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.tooling.preview.Preview
import java.nio.file.Path
import java.nio.file.Paths

/**
 * 左侧栏 (DESIGN.md 7.6).
 * - 196px 固定宽
 * - 顶部品牌区: logo + 名称 + 版本
 * - "位置" section: 5 个 Quick Locations
 * - "保险箱" 入口 (M3 才接逻辑, 当前展示徽标 0)
 *
 * onPickQuick(path) 回调把选中目录抛给上层.
 */
@Composable
fun Sidebar(
    selectedPath: Path?,
    onPickQuick: (Path) -> Unit,
    onChooseFolder: () -> Unit,
    onOpenVault: () -> Unit = {},
    vaultActive: Boolean = false,
    trashCount: Int = 0,
    diskInfo: DiskInfo? = null,
    modifier: Modifier = Modifier,
) {
    val home = System.getProperty("user.home") ?: "/"
    val locations = listOf(
        QuickLocation(Res.string.sidebar_loc_home, Paths.get(home), DZ.Blurple) { c, m ->
            DZIcon.Home(11.dp, c, m)
        },
        QuickLocation(Res.string.sidebar_loc_downloads, Paths.get(home, "Downloads"), Color(0xFF3BA55D)) { c, m ->
            DZIcon.Download(11.dp, c, m)
        },
        QuickLocation(Res.string.sidebar_loc_desktop, Paths.get(home, "Desktop"), Color(0xFFF0B232)) { c, m ->
            DZIcon.Desktop(11.dp, c, m)
        },
        QuickLocation(Res.string.sidebar_loc_documents, Paths.get(home, "Documents"), DZ.Blurple) { c, m ->
            DZIcon.Doc(11.dp, c, m)
        },
        QuickLocation(Res.string.sidebar_loc_applications, Paths.get("/Applications"), Color(0xFFEB459E)) { c, m ->
            DZIcon.App(11.dp, c, m)
        },
        // 全盘 / — 用户可能要扫整个磁盘. 首次扫 /System/Library 等目录会触发权限横幅.
        QuickLocation(Res.string.sidebar_loc_root, Paths.get("/"), Color(0xFF6E6B72)) { c, m ->
            DZIcon.Storage(11.dp, c, m)
        },
    )

    Column(
        modifier = modifier
            .width(DZ.SidebarWidth)
            .fillMaxHeight()
            .clip(RoundedCornerShape(16.dp))
            .background(DZ.SidebarBg)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 12.dp),
    ) {
        // 品牌区
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 14.dp),
        ) {
            AppLogo(
                size = 28.dp,
                modifier = Modifier.shadow(elevation = 4.dp, shape = RoundedCornerShape(8.dp), clip = false),
            )
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = stringResource(Res.string.app_name),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DZ.Text,
                )
                Text(
                    text = stringResource(Res.string.app_version_label),
                    fontSize = 9.5.sp,
                    color = DZ.TextMuted,
                    fontFamily = DZ.FontMono,
                )
            }
        }

        SectionLabel(stringResource(Res.string.sidebar_section_locations))

        for (loc in locations) {
            val sel = selectedPath != null && selectedPath == loc.path
            SidebarItem(
                label = stringResource(loc.labelRes),
                accent = loc.accent,
                selected = sel,
                onClick = { onPickQuick(loc.path) },
                icon = { color, mod -> loc.icon(color, mod) },
            )
        }

        // 选择其他目录
        Spacer(Modifier.height(4.dp))
        SidebarItem(
            label = stringResource(Res.string.sidebar_choose_folder),
            accent = DZ.TextMuted,
            selected = false,
            onClick = onChooseFolder,
            icon = { color, mod -> DZIcon.Folder(11.dp, color, mod) },
        )

        Spacer(Modifier.height(16.dp))
        SectionLabel(stringResource(Res.string.sidebar_section_trash))
        SidebarItem(
            label = stringResource(Res.string.sidebar_vault),
            accent = DZ.Success,
            selected = vaultActive,
            onClick = onOpenVault,
            icon = { color, mod -> DZIcon.Shield(12.dp, color, mod) },
            badge = trashCount.takeIf { it > 0 }?.toString(),
        )

        // 底部: 磁盘容量
        if (diskInfo != null) {
            Spacer(Modifier.height(16.dp))
            SectionLabel(stringResource(Res.string.disk_section_title))
            DiskUsageBlock(
                info = diskInfo,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}

/**
 * 磁盘容量小卡片 — 总量 / 已用 + 横条.
 */
@Composable
private fun DiskUsageBlock(info: DiskInfo, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(
                Res.string.disk_used_of_total,
                formatBytes(info.used),
                formatBytes(info.total),
            ),
            fontSize = 11.sp,
            color = DZ.TextMuted,
            fontFamily = DZ.FontMono,
        )
        Spacer(Modifier.height(4.dp))
        // 进度条: 用 Row + weight 切已用 / 空闲两段
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color.Black.copy(alpha = 0.06f)),
        ) {
            val ratio = info.usedRatio.coerceIn(0f, 1f)
            val barColor = if (ratio > 0.85f) DZ.Danger else DZ.Blurple
            if (ratio > 0f) {
                Box(modifier = Modifier.weight(ratio).fillMaxHeight().background(barColor))
            }
            if (ratio < 1f) {
                Box(modifier = Modifier.weight(1f - ratio).fillMaxHeight())
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 6.dp),
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        color = DZ.TextFaint,
    )
}

@Composable
private fun SidebarItem(
    label: String,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable (Color, Modifier) -> Unit,
    badge: String? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 1.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) DZ.ContentBg else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
    ) {
        // 22×22 彩色图标块
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(accent),
            contentAlignment = Alignment.Center,
        ) {
            icon(Color.White, Modifier)
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = DZ.Text,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (badge != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(DZ.Blurple)
                    .padding(horizontal = 6.dp, vertical = 1.dp),
            ) {
                Text(
                    text = badge,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
        }
    }
}

private data class QuickLocation(
    val labelRes: StringResource,
    val path: Path,
    val accent: Color,
    val icon: @Composable (Color, Modifier) -> Unit,
)

// ────────── Preview ──────────
@Preview
@Composable
private fun SidebarPreview() {
    Box(modifier = Modifier.size(220.dp, 700.dp).background(DZ.Bg).padding(10.dp)) {
        Sidebar(
            selectedPath = null,
            onPickQuick = {},
            onChooseFolder = {},
            trashCount = 12,
            diskInfo = DiskInfo(
                total = 500L * 1024 * 1024 * 1024,
                available = 120L * 1024 * 1024 * 1024,
            ),
        )
    }
}

@Preview
@Composable
private fun SidebarFullPreview() {
    Box(modifier = Modifier.size(220.dp, 700.dp).background(DZ.Bg).padding(10.dp)) {
        Sidebar(
            selectedPath = null,
            onPickQuick = {},
            onChooseFolder = {},
            trashCount = 0,
            diskInfo = DiskInfo(
                total = 500L * 1024 * 1024 * 1024,
                available = 50L * 1024 * 1024 * 1024,  // 90% used → 红色
            ),
        )
    }
}
