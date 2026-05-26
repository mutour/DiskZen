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
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
import com.diskzen.data.store.Settings
import com.diskzen.resources.menu_file
import com.diskzen.resources.menu_open_folder
import com.diskzen.resources.menu_settings
import com.diskzen.resources.picker_title
import com.diskzen.resources.title_bar_default
import com.diskzen.resources.title_bar_with_root
import com.diskzen.ui.FilePicker
import com.diskzen.ui.SystemActions
import com.diskzen.ui.SystemSettings
import com.diskzen.ui.vault.VaultScreen
import com.diskzen.ui.browser.BrowserScreen
import com.diskzen.ui.detail.DetailPanel
import com.diskzen.ui.sidebar.Sidebar
import com.diskzen.ui.settings.SettingsWindow
import com.diskzen.ui.theme.DZ
import com.diskzen.ui.theme.DarkDZScheme
import com.diskzen.ui.theme.LightDZScheme
import com.diskzen.ui.theme.LocalDZScheme
import com.diskzen.ui.toast.BatchBar
import com.diskzen.ui.toast.UndoToast
import com.diskzen.ui.welcome.WelcomeScreen
import org.jetbrains.compose.resources.stringResource
import java.nio.file.Paths
import javax.swing.SwingUtilities

/**
 * 应用入口.
 *
 * 三栏布局: [Sidebar 196] | [Main flex] | [Detail 200].
 * 直接用 macOS 原生标题栏 — 不再叠一个自绘 TitleBar (双层会割裂).
 * ⌘1 / ⌘2 折叠改为纯键盘绑定.
 *
 * 完整功能:
 *   - 选目录 → 一阶段同步列举 → 二阶段后台递归累加文件夹大小 (Flow 渐进)
 *   - 大小降序排序, 文件夹算完后自动重排
 *   - 软删除: 一键移到 ~/Library/Application Support/DiskZen/Trash/<uuid>/
 *   - 5 秒撤回 toast + ⌘Z
 *   - 权限被拒时显示横幅, 一键跳到 系统设置 → 完全磁盘访问
 */
fun main() {
    System.setProperty("apple.laf.useScreenMenuBar", "true")
    System.setProperty("apple.awt.application.name", "DiskZen")
    System.setProperty("apple.awt.application.appearance", "system")

    // 启动诊断: 验证 JVM 内存上限是否真按 build.gradle.kts 里的 -Xmx 配置生效.
    // 如果是从 IntelliJ ▶︎ Run 启动, jvmArgs 不会被读, max heap 会是默认的
    // RAM 25% (32GB 机器 = 8GB), 内存压力会爆.
    val maxMb = Runtime.getRuntime().maxMemory() / 1024 / 1024
    val jvmArgs = java.lang.management.ManagementFactory.getRuntimeMXBean().inputArguments
    val log = org.slf4j.LoggerFactory.getLogger("DiskZen")
    log.info("JVM input args: {}", jvmArgs)
    log.info("Max heap: {} MB (期望 ~512 MB)", maxMb)
    if (maxMb > 1024) {
        log.warn("⚠️ -Xmx 未生效. 请用 './gradlew :composeApp:run' 启动, 或在 IntelliJ Run Config 的 VM options 里加: -Xmx512m -XX:+UseG1GC")
    }

    // 初始化持久化 cache (~/Library/Application Support/DiskZen/cache.db).
    // 进程退出时通过 ShutdownHook 自动 close, 把 WAL flush 到主 db 文件.
    com.diskzen.data.store.DiskZenDb.init()

    application {
        val app = rememberAppState()
        val pickerTitle = stringResource(Res.string.picker_title)
        var settingsOpen by remember { mutableStateOf(false) }
        // 主题状态 — 改设置后 settingsTick 递增触发重读 Settings
        var settingsTick by remember { mutableStateOf(0) }
        val themeMode = remember(settingsTick) { Settings.theme }
        val systemDark = isSystemInDarkTheme()
        val scheme = when (themeMode) {
            Settings.ThemeMode.Dark -> DarkDZScheme
            Settings.ThemeMode.Light -> LightDZScheme
            Settings.ThemeMode.System -> if (systemDark) DarkDZScheme else LightDZScheme
        }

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
                    Item(
                        text = stringResource(Res.string.menu_settings),
                        shortcut = KeyShortcut(Key.Comma, meta = true),
                        onClick = { settingsOpen = true },
                    )
                }
            }
            CompositionLocalProvider(LocalDZScheme provides scheme) {
                AppRoot(app, pickerTitle, onOpenSettings = { settingsOpen = true })
            }
        }

        // 设置窗口 — 单独的 Compose Window
        SettingsWindow(
            open = settingsOpen,
            onClose = { settingsOpen = false },
            onSettingsChanged = { settingsTick++ },
        )
    }
}


private fun pickFolder(app: AppState, dialogTitle: String) {
    SwingUtilities.invokeLater {
        val p = FilePicker.chooseDirectory(dialogTitle)
        if (p != null) app.openFolder(p)
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AppRoot(app: AppState, pickerTitle: String, onOpenSettings: () -> Unit) {
    val keyHandler: (KeyEvent) -> Boolean = remember(app, pickerTitle, onOpenSettings) {
        { ev: KeyEvent ->
            when {
                ev.type != KeyEventType.KeyDown -> false
                // Esc: 1) 关搜索 2) 取消扫描. 优先级 搜索 > 扫描.
                !ev.isMetaPressed && ev.key == Key.Escape -> {
                    when {
                        app.searchActive -> { app.closeSearch(); true }
                        app.scanning -> { app.cancelScan(); true }
                        else -> false
                    }
                }
                // Space: Quick Look 预览焦点项 (无 ⌘, 不在搜索框激活时)
                !ev.isMetaPressed && ev.key == Key.Spacebar && !app.searchActive -> {
                    app.focusedItem?.let { SystemActions.openQuickLook(it.path) }
                    true
                }
                // Backspace / Delete (含 ⌘ 与裸键): 软删除焦点 / 选中项.
                // 搜索激活时让位给 BasicTextField, 避免吞掉文本编辑按键.
                (ev.key == Key.Backspace || ev.key == Key.Delete) && !app.searchActive -> {
                    val targets = if (app.selected.isNotEmpty()) {
                        app.columns.flatMap { it.items }.filter { it.id in app.selected.toSet() }
                    } else listOfNotNull(app.focusedItem)
                    if (targets.isNotEmpty()) {
                        app.softDelete(targets)
                        true
                    } else false
                }
                !ev.isMetaPressed -> false
                // KIP-15: 搜索激活时让 BasicTextField 自己处理 ⌘Z/⌘O/⌘1/⌘2/⌘, —
                // 文本编辑 / 系统级语义优先于全局快捷键, 否则 ⌘Z 在搜索框里会
                // 跑去撤回上一次软删除, 而不是撤回文字编辑.
                app.searchActive && (
                    ev.key == Key.Z ||
                        ev.key == Key.O ||
                        ev.key == Key.One ||
                        ev.key == Key.Two ||
                        ev.key == Key.Comma
                    ) -> false
                ev.key == Key.One -> { app.leftCollapsed = !app.leftCollapsed; true }
                ev.key == Key.Two -> { app.rightCollapsed = !app.rightCollapsed; true }
                ev.key == Key.O -> { pickFolder(app, pickerTitle); true }
                ev.key == Key.Comma -> { onOpenSettings(); true }
                ev.key == Key.F -> { app.openSearch(); true }
                ev.key == Key.Z -> { app.undo(); true }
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
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
        ) {
            if (!app.leftCollapsed) {
                Sidebar(
                    selectedPath = app.rootPath,
                    onPickQuick = {
                        app.closeVault()
                        app.openFolder(it)
                    },
                    onChooseFolder = {
                        app.closeVault()
                        pickFolder(app, pickerTitle)
                    },
                    onOpenVault = { app.openVault() },
                    vaultActive = app.showVault,
                    trashCount = app.trashCount,
                    diskInfo = app.diskInfo,
                )
                Spacer(Modifier.width(10.dp))
            }

            // 主内容 + Toast 叠加
            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                when {
                    app.showVault -> {
                        VaultScreen(
                            entries = app.vaultEntries,
                            loading = app.vaultLoading,
                            emptying = app.vaultEmptying,
                            emptyProgress = app.vaultEmptyProgress,
                            sortKey = app.vaultSortKey,
                            sortOrder = app.vaultSortOrder,
                            focusedId = app.vaultFocusedId,
                            onSortChange = { k, o -> app.setVaultSort(k, o) },
                            onPickEntry = { app.pickVaultEntry(it) },
                            onBack = { app.closeVault() },
                            onRestore = { app.restoreFromVault(it) },
                            onPurgeOne = { app.purgeFromVault(it) },
                            onReveal = { SystemActions.revealInFinder(it.payload) },
                            onEmptyAll = { app.emptyVault() },
                            onRevealTrashDir = {
                                SystemActions.revealInFinder(
                                    com.diskzen.domain.trash.TrashManager.defaultTrashRoot(),
                                )
                            },
                        )
                    }
                    app.rootPath == null -> {
                        WelcomeScreen(
                            onChooseFolder = { pickFolder(app, pickerTitle) },
                            onScanHome = {
                                System.getProperty("user.home")?.let { app.openFolder(Paths.get(it)) }
                            },
                        )
                    }
                    else -> {
                        BrowserScreen(
                            columns = app.columns,
                            columnWidths = app.columnWidths,
                            rootName = app.rootPath?.fileName?.toString().orEmpty(),
                            focusedId = app.focusedItem?.id,
                            selected = app.selected.toSet(),
                            scanning = app.scanning,
                            progress = app.scanProgress,
                            permissionDenied = app.error is AppError.PermissionDenied,
                            leftCollapsed = app.leftCollapsed,
                            rightCollapsed = app.rightCollapsed,
                            onPickInColumn = { idx, item, mode -> app.pickInColumn(idx, item, mode) },
                            searchActive = app.searchActive,
                            searchQuery = app.searchQuery,
                            onSearchQueryChange = { app.searchQuery = it },
                            onSearchClose = { app.closeSearch() },
                            onResizeColumn = { idx, delta -> app.resizeColumnByDelta(idx, delta) },
                            onDelete = { app.softDelete(listOf(it)) },
                            onReveal = { SystemActions.revealInFinder(it.path) },
                            onCopyPath = { SystemActions.copyPathToClipboard(it.path) },
                            onOpenInTerminal = { SystemActions.openInTerminal(it.path) },
                            onRefresh = { if (it.isDir) app.refreshDir(it.path) },
                            onMoveToSystemTrash = { app.moveToSystemTrash(listOf(it)) },
                            onCopyCurrentPath = {
                                app.columns.lastOrNull()?.parentPath?.let {
                                    SystemActions.copyPathToClipboard(it)
                                }
                            },
                            onOpenSettings = { SystemSettings.openFullDiskAccess() },
                            onDismissBanner = { app.dismissError() },
                            onToggleLeft = { app.leftCollapsed = !app.leftCollapsed },
                            onToggleRight = { app.rightCollapsed = !app.rightCollapsed },
                            onCancelScan = { app.cancelScan() },
                            sortKey = app.sortKey,
                            sortOrder = app.sortOrder,
                            onSortChange = { k, o -> app.setSort(k, o) },
                        )
                    }
                }

                // 多选时优先显示 BatchBar, 单选删除显示 UndoToast
                val multiActive = app.selected.size > 1
                val selectedItems = if (multiActive) {
                    app.columns.flatMap { it.items }.filter { it.id in app.selected.toSet() }
                } else emptyList()
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 18.dp),
                ) {
                    if (multiActive) {
                        BatchBar(
                            visible = true,
                            count = app.selected.size,
                            totalSize = selectedItems.sumOf { it.size },
                            onCancel = { app.selected.clear() },
                            onDelete = { app.softDelete(selectedItems) },
                        )
                    } else {
                        UndoToast(model = app.toast, onUndo = { app.undo() })
                    }
                }
            }

            if (!app.rightCollapsed) {
                Spacer(Modifier.width(10.dp))
                DetailPanel(
                    focused = app.focusedItem,
                    onReveal = { SystemActions.revealInFinder(it.path) },
                    onDelete = { app.softDelete(listOf(it)) },
                )
            }
        }
    }
}
