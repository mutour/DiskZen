package com.diskzen.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Switch
import androidx.compose.material.SwitchDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.rememberWindowState
import com.diskzen.data.store.Settings
import com.diskzen.resources.Res
import com.diskzen.resources.settings_retention
import com.diskzen.resources.settings_retention_1d
import com.diskzen.resources.settings_retention_30d
import com.diskzen.resources.settings_retention_7d
import com.diskzen.resources.settings_retention_never
import com.diskzen.resources.settings_show_hidden
import com.diskzen.resources.settings_skip_system
import com.diskzen.resources.settings_tab_advanced
import com.diskzen.resources.settings_tab_general
import com.diskzen.resources.settings_tab_trash
import com.diskzen.resources.settings_theme
import com.diskzen.resources.settings_theme_dark
import com.diskzen.resources.settings_theme_light
import com.diskzen.resources.settings_theme_system
import com.diskzen.resources.settings_title
import com.diskzen.ui.theme.DZ
import com.diskzen.ui.theme.LocalDZScheme
import com.diskzen.ui.theme.LightDZScheme
import com.diskzen.ui.theme.DarkDZScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.isSystemInDarkTheme
import org.jetbrains.compose.resources.stringResource

/**
 * 独立设置窗口. 通过 [open] / [close] 控制可见性 — 父级 application 持 state.
 * 包含 General (主题) / Trash (保留期) / Advanced (隐藏文件 / 跳系统目录) 三 tab.
 */
@Composable
fun SettingsWindow(
    open: Boolean,
    onClose: () -> Unit,
    onSettingsChanged: () -> Unit,
) {
    if (!open) return
    val windowState = rememberWindowState(width = 540.dp, height = 360.dp)
    Window(
        onCloseRequest = onClose,
        title = stringResource(Res.string.settings_title),
        state = windowState,
        resizable = false,
    ) {
        // 也用主题包裹 settings 窗口本身, 保证其本身也响应深色模式
        val theme = remember { mutableStateOf(Settings.theme) }
        val systemDark = isSystemInDarkTheme()
        val scheme = when (theme.value) {
            Settings.ThemeMode.Dark -> DarkDZScheme
            Settings.ThemeMode.Light -> LightDZScheme
            Settings.ThemeMode.System -> if (systemDark) DarkDZScheme else LightDZScheme
        }
        CompositionLocalProvider(LocalDZScheme provides scheme) {
            SettingsContent(
                onAnyChange = {
                    theme.value = Settings.theme
                    onSettingsChanged()
                },
            )
        }
    }
}

@Composable
private fun SettingsContent(onAnyChange: () -> Unit) {
    var activeTab by remember { mutableStateOf(SettingsTab.General) }
    Row(
        modifier = Modifier.fillMaxSize().background(DZ.Bg),
    ) {
        // 左 tabs
        Column(
            modifier = Modifier
                .width(140.dp)
                .fillMaxHeight()
                .background(DZ.SidebarBg)
                .padding(vertical = 14.dp, horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            TabItem(
                label = stringResource(Res.string.settings_tab_general),
                active = activeTab == SettingsTab.General,
                onClick = { activeTab = SettingsTab.General },
            )
            TabItem(
                label = stringResource(Res.string.settings_tab_trash),
                active = activeTab == SettingsTab.Trash,
                onClick = { activeTab = SettingsTab.Trash },
            )
            TabItem(
                label = stringResource(Res.string.settings_tab_advanced),
                active = activeTab == SettingsTab.Advanced,
                onClick = { activeTab = SettingsTab.Advanced },
            )
        }

        // 右内容
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            when (activeTab) {
                SettingsTab.General -> ThemeSection(onAnyChange)
                SettingsTab.Trash -> RetentionSection(onAnyChange)
                SettingsTab.Advanced -> AdvancedSection(onAnyChange)
            }
        }
    }
}

private enum class SettingsTab { General, Trash, Advanced }

@Composable
private fun TabItem(label: String, active: Boolean, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(if (active) DZ.ContentBg else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
    ) {
        Text(
            text = label,
            fontSize = 12.5.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
            color = DZ.Text,
        )
    }
}

@Composable
private fun ThemeSection(onAnyChange: () -> Unit) {
    SectionTitle(stringResource(Res.string.settings_theme))
    var current by remember { mutableStateOf(Settings.theme) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        ChoiceRow(
            label = stringResource(Res.string.settings_theme_system),
            selected = current == Settings.ThemeMode.System,
            onClick = {
                current = Settings.ThemeMode.System
                Settings.theme = current
                onAnyChange()
            },
        )
        ChoiceRow(
            label = stringResource(Res.string.settings_theme_light),
            selected = current == Settings.ThemeMode.Light,
            onClick = {
                current = Settings.ThemeMode.Light
                Settings.theme = current
                onAnyChange()
            },
        )
        ChoiceRow(
            label = stringResource(Res.string.settings_theme_dark),
            selected = current == Settings.ThemeMode.Dark,
            onClick = {
                current = Settings.ThemeMode.Dark
                Settings.theme = current
                onAnyChange()
            },
        )
    }
}

@Composable
private fun RetentionSection(onAnyChange: () -> Unit) {
    SectionTitle(stringResource(Res.string.settings_retention))
    var current by remember { mutableStateOf(Settings.retentionDays) }
    val options = listOf(
        1 to Res.string.settings_retention_1d,
        7 to Res.string.settings_retention_7d,
        30 to Res.string.settings_retention_30d,
        -1 to Res.string.settings_retention_never,
    )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEach { (days, label) ->
            ChoiceRow(
                label = stringResource(label),
                selected = current == days,
                onClick = {
                    current = days
                    Settings.retentionDays = days
                    onAnyChange()
                },
            )
        }
    }
}

@Composable
private fun AdvancedSection(onAnyChange: () -> Unit) {
    var showHidden by remember { mutableStateOf(Settings.showHidden) }
    var skipSystem by remember { mutableStateOf(Settings.skipSystemDirs) }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ToggleRow(
            label = stringResource(Res.string.settings_show_hidden),
            checked = showHidden,
            onChange = {
                showHidden = it
                Settings.showHidden = it
                onAnyChange()
            },
        )
        ToggleRow(
            label = stringResource(Res.string.settings_skip_system),
            checked = skipSystem,
            onChange = {
                skipSystem = it
                Settings.skipSystemDirs = it
                onAnyChange()
            },
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = DZ.Text,
    )
}

@Composable
private fun ChoiceRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) DZ.BlurpleSoft else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Box(
            modifier = Modifier
                .clip(androidx.compose.foundation.shape.CircleShape)
                .border(
                    width = 1.5.dp,
                    color = if (selected) DZ.Blurple else DZ.BorderStrong,
                    shape = androidx.compose.foundation.shape.CircleShape,
                )
                .padding(2.dp),
        ) {
            Box(
                modifier = Modifier
                    .height(8.dp)
                    .width(8.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(if (selected) DZ.Blurple else Color.Transparent),
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            fontSize = 12.5.sp,
            color = DZ.Text,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        )
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            fontSize = 12.5.sp,
            color = DZ.Text,
        )
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = DZ.Blurple,
            ),
        )
    }
}
