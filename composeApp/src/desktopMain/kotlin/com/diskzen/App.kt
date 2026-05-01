package com.diskzen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.diskzen.resources.Res
import com.diskzen.resources.menu_file
import com.diskzen.resources.menu_open_folder
import com.diskzen.resources.picker_title
import com.diskzen.resources.title_bar_default
import com.diskzen.resources.title_bar_with_root
import com.diskzen.ui.FilePicker
import com.diskzen.ui.browser.BrowserScreen
import com.diskzen.ui.detail.DetailPanel
import com.diskzen.ui.sidebar.Sidebar
import com.diskzen.ui.theme.DZ
import com.diskzen.ui.welcome.WelcomeScreen
import com.diskzen.ui.window.TitleBar
import org.jetbrains.compose.resources.stringResource
import java.awt.Desktop
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import javax.swing.SwingUtilities

/**
 * 应用入口.
 * - 启动前设置 macOS 相关 system property (顶部菜单栏 / 应用名).
 * - 三栏布局: Sidebar (196) | 主内容区 (flex) | Detail (200).
 * - M1: 选目录 → 列出一级子项 → 点击行设置 focused; 文件夹大小不递归累加.
 *
 * AppState 提升到 ApplicationScope, 这样 OS 级 Window 标题也能随选中目录刷新.
 */
fun main() {
    // 必须在 AWT 启动前设置, 否则 Mac 系统菜单栏不生效
    System.setProperty("apple.laf.useScreenMenuBar", "true")
    System.setProperty("apple.awt.application.name", "DiskZen")
    System.setProperty("apple.awt.application.appearance", "system")

    application {
        val app = rememberAppState()
        val pickerTitle = stringResource(Res.string.picker_title)

        // 标题: 已选目录时拼接, 否则显示品牌名. Window 会随状态重组.
        val rootName = app.rootPath?.fileName?.toString()
        val osTitle = if (rootName != null)
            stringResource(Res.string.title_bar_with_root, rootName)
        else stringResource(Res.string.title_bar_default)

        val windowState = rememberWindowState(width = 1200.dp, height = 760.dp)
        Window(
            onCloseRequest = ::exitApplication,
            title = osTitle,
            state = windowState,
        ) {
            MenuBar {
                Menu(text = stringResource(Res.string.menu_file), mnemonic = 'F') {
                    Item(
                        text = stringResource(Res.string.menu_open_folder),
                        shortcut = KeyShortcut(Key.O, meta = true),
                        onClick = { pickFolder(app, pickerTitle) },
                    )
                }
            }
            AppRoot(app, pickerTitle, osTitle)
        }
    }
}

/** 调起原生选目录, 选中的目录交给 AppState 异步扫描. */
private fun pickFolder(app: AppState, dialogTitle: String) {
    SwingUtilities.invokeLater {
        val p = FilePicker.chooseDirectory(dialogTitle)
        if (p != null) app.openFolder(p)
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AppRoot(app: AppState, pickerTitle: String, titleText: String) {
    val keyHandler: (KeyEvent) -> Boolean = remember(app, pickerTitle) {
        { ev: KeyEvent ->
            when {
                ev.type != KeyEventType.KeyDown -> false
                !ev.isMetaPressed -> false
                ev.key == Key.One -> { app.leftCollapsed = !app.leftCollapsed; true }
                ev.key == Key.Two -> { app.rightCollapsed = !app.rightCollapsed; true }
                ev.key == Key.O -> { pickFolder(app, pickerTitle); true }
                else -> false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DZ.Bg)
            .onPreviewKeyEvent(keyHandler),
    ) {
        TitleBar(
            title = titleText,
            leftCollapsed = app.leftCollapsed,
            rightCollapsed = app.rightCollapsed,
            onToggleLeft = { app.leftCollapsed = !app.leftCollapsed },
            onToggleRight = { app.rightCollapsed = !app.rightCollapsed },
            showTrafficLights = false,
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 10.dp, end = 10.dp, bottom = 10.dp),
        ) {
            if (!app.leftCollapsed) {
                Sidebar(
                    selectedPath = app.rootPath,
                    onPickQuick = { app.openFolder(it) },
                    onChooseFolder = { pickFolder(app, pickerTitle) },
                    trashCount = 0,
                )
                Spacer(Modifier.width(10.dp))
            }

            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                if (app.rootPath == null) {
                    WelcomeScreen(
                        onChooseFolder = { pickFolder(app, pickerTitle) },
                        onScanHome = {
                            System.getProperty("user.home")?.let { app.openFolder(Paths.get(it)) }
                        },
                    )
                } else {
                    BrowserScreen(
                        columns = app.columns,
                        rootName = app.rootPath?.fileName?.toString().orEmpty(),
                        focusedId = app.focusedItem?.id,
                        selected = app.selected.toSet(),
                        scanning = app.scanning,
                        onPick = { app.pick(it) },
                        onDelete = { /* M3 实现 */ },
                        onReveal = { revealInFinder(it.path) },
                    )
                }
            }

            if (!app.rightCollapsed) {
                Spacer(Modifier.width(10.dp))
                DetailPanel(
                    focused = app.focusedItem,
                    onReveal = { revealInFinder(it.path) },
                    onDelete = { /* M3 实现 */ },
                )
            }
        }
    }
}

private fun revealInFinder(path: Path) {
    try {
        val target = if (Files.isDirectory(path)) path.toFile() else (path.parent ?: path).toFile()
        if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(target)
    } catch (_: Throwable) {
        // 忽略, 后续用 toast 反馈
    }
}
