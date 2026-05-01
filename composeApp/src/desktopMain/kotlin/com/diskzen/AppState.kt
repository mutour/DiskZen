package com.diskzen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.diskzen.domain.disk.DiskInfo
import com.diskzen.domain.disk.DiskInfoProvider
import com.diskzen.domain.model.FileItem
import com.diskzen.domain.scan.ScanFrame
import com.diskzen.domain.scan.Scanner
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.diskzen.domain.scan.SortKey
import com.diskzen.domain.scan.SortOrder
import com.diskzen.domain.trash.TrashEntry
import com.diskzen.domain.trash.TrashManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.nio.file.Files
import java.nio.file.Path
import java.util.LinkedList

/**
 * 应用顶层状态.
 *
 * 多栏钻入语义:
 *   columns[0] = 用户选定的根目录
 *   columns[i] = 在 columns[i-1] 钻入了某个 folder 后展开的子目录
 *
 * 单击文件 / 文件夹: 选中 (focused). 文件夹同时在右边新开一列展示其子项;
 * 在已展开的某列里再点别的 folder, 替换该列右边所有列.
 *
 * 删除后立即从对应列移除, 并向上游每列减去对应父项 size, hero / 磁盘面板自动跟随.
 */
class AppState(private val scope: CoroutineScope) {

    // ── 浏览状态 ────────────────────────────────────────
    var rootPath by mutableStateOf<Path?>(null)
        private set

    val columns = mutableStateListOf<ColumnData>()

    /**
     * 每列的宽度, 平行于 [columns]. 用户拖拽分隔条时更新.
     * 默认 224.dp (设计稿值), 最小 140.dp, 最大 800.dp.
     */
    val columnWidths = mutableStateListOf<Dp>()

    var focusedItem by mutableStateOf<FileItem?>(null)
        private set
    val selected = mutableStateListOf<String>()

    var leftCollapsed by mutableStateOf(false)
    var rightCollapsed by mutableStateOf(false)

    /** 搜索框激活态. ⌘F 打开, Esc 关闭. */
    var searchActive by mutableStateOf(false)
        private set
    /** 当前过滤词. searchActive=false 时忽略. */
    var searchQuery by mutableStateOf("")

    fun openSearch() { searchActive = true }
    fun closeSearch() { searchActive = false; searchQuery = "" }

    var scanning by mutableStateOf(false)
        private set

    /** 排序设置 — UI 可切换. 切换后所有 column 重排. */
    var sortKey by mutableStateOf(SortKey.Size)
        private set
    var sortOrder by mutableStateOf(SortOrder.Desc)
        private set

    fun setSort(key: SortKey, order: SortOrder) {
        sortKey = key
        sortOrder = order
        // 立即对所有当前列重排
        for (i in columns.indices) {
            columns[i] = columns[i].copy(items = Scanner.sort(columns[i].items, key, order))
        }
    }

    /** 用户感知的扫描进度 (当前扫到的路径 + 已完成的文件夹个数 / 总数). */
    var scanProgress by mutableStateOf<ScanProgress?>(null)
        private set

    var error by mutableStateOf<AppError?>(null)
        private set

    // ── 磁盘容量 ──────────────────────────────────────
    var diskInfo by mutableStateOf<DiskInfo?>(null)
        private set

    // ── 回收站 ────────────────────────────────────────
    private val trash = TrashManager()
    var trashCount by mutableIntStateOf(0)
        private set

    private val undoStack = LinkedList<UndoSnapshot>()
    var toast by mutableStateOf<ToastModel?>(null)
        private set

    /** 当前是否在保险箱视图 — 主区切换内容用. */
    var showVault by mutableStateOf(false)
        private set

    /** 保险箱条目快照, 打开 vault 视图时刷新. */
    val vaultEntries = mutableStateListOf<TrashEntry>()

    /** 保险箱排序状态. */
    var vaultSortKey by mutableStateOf(VaultSortKey.Deleted)
        private set
    var vaultSortOrder by mutableStateOf(SortOrder.Desc)
        private set

    /** 保险箱里当前选中的条目 id (用于点击行高亮). null 表示无选中. */
    var vaultFocusedId by mutableStateOf<String?>(null)
        private set

    fun setVaultSort(key: VaultSortKey, order: SortOrder) {
        vaultSortKey = key
        vaultSortOrder = order
    }

    fun pickVaultEntry(id: String?) {
        vaultFocusedId = id
    }

    // ── 内部 ──────────────────────────────────────────
    /** key = column index, value = scan job for that column. */
    private val scanJobs = mutableMapOf<Int, Job>()
    private var toastJob: Job? = null

    init {
        scope.launch(Dispatchers.IO) {
            try { trash.purgeExpired() } catch (_: Throwable) {}
            val n = runCatching { trash.count() }.getOrDefault(0)
            withContext(Dispatchers.Main) { trashCount = n }
        }
    }

    // ── 选目录 ──────────────────────────────────────────
    fun openFolder(path: Path) {
        if (!Files.isDirectory(path)) {
            error = AppError.NotADirectory(path.toString())
            return
        }
        rootPath = path
        focusedItem = null
        selected.clear()
        columns.clear()
        columnWidths.clear()
        error = null
        scanProgress = null

        // 取消所有进行中的扫描
        scanJobs.values.forEach { it.cancel() }
        scanJobs.clear()

        // 第 0 列 — 根目录
        columns += ColumnData(parentPath = path, parentName = path.fileName?.toString() ?: path.toString(), items = emptyList())
        columnWidths += DEFAULT_COLUMN_WIDTH
        startColumnScan(0)

        // 同步刷一次磁盘容量
        refreshDiskInfo(path)
    }

    /** 启动第 [colIndex] 列的扫描 (异步, Flow 渐进推送). */
    private fun startColumnScan(colIndex: Int) {
        val col = columns.getOrNull(colIndex) ?: return
        scanJobs[colIndex]?.cancel()
        scanJobs[colIndex] = scope.launch {
            if (colIndex == 0) scanning = true
            try {
                Scanner.scanWithSizes(col.parentPath).collect { frame: ScanFrame ->
                    if (frame.permissionDenied) {
                        if (colIndex == 0) error = AppError.PermissionDenied(col.parentPath.toString())
                        return@collect
                    }
                    val sorted = Scanner.sort(frame.items, sortKey, sortOrder)
                    if (colIndex < columns.size) {
                        columns[colIndex] = columns[colIndex].copy(items = sorted)
                    }
                    // 同步 focused 的最新 size
                    val fid = focusedItem?.id
                    if (fid != null) {
                        sorted.firstOrNull { it.id == fid }?.let { focusedItem = it }
                    }
                    // ⚠️ 不再向上游 column 传递 size — 父列里的 size 是它自己递归算出来的
                    // 真值, 子列扫描中的部分总和会"缩水"它, 导致点击文件夹时跳位.
                    // 删除时 softDelete 自己会上溯减.
                    scanProgress = ScanProgress(
                        scannedCount = sorted.size,
                        currentPath = sorted.lastOrNull { !it.sizePending }?.name,
                        finished = sorted.all { !it.sizePending },
                    )
                }
            } catch (_: Throwable) {
                if (colIndex == 0) error = AppError.ScanFailed(null)
            } finally {
                if (colIndex == 0) scanning = false
                if (colIndex == columns.size - 1) scanProgress = null
            }
        }
    }

    /**
     * 把 [colIndex] 列的最新总和反映到 [colIndex-1] 列里"那个父文件夹项"的 size 字段上.
     * (注意只更新 size 显示, 不会触发更上游 column 的 recompute — 那需要每一列都自己扫.)
     */
    private fun propagateSizeUpward(colIndex: Int, currentTotal: Long, fullyComputed: Boolean) {
        if (colIndex <= 0 || colIndex > columns.size) return
        val parentCol = columns[colIndex - 1]
        val childPath = columns[colIndex].parentPath
        val newItems = parentCol.items.map { item ->
            if (item.path == childPath) item.copy(size = currentTotal, sizePending = !fullyComputed) else item
        }
        if (newItems != parentCol.items) {
            columns[colIndex - 1] = parentCol.copy(items = Scanner.sort(newItems, sortKey, sortOrder))
        }
    }

    // ── 选中 / 钻入 ────────────────────────────────────
    /**
     * 用户在第 [colIndex] 列点击了 [item].
     *
     * @param mode  Single (普通单击, 钻入) / Toggle (⌘ 单击, 加入选中集合) /
     *              Range (Shift 单击, 选 anchor → 当前 之间所有同列项)
     *
     * Range 与 anchor:
     *   - 普通单击会把 anchor 设到 [item] (作为下次 Range 的起点)
     *   - ⌘ 单击不动 anchor, 只 toggle
     *   - Shift 单击使用 anchor → item 范围, 不动 anchor
     */
    fun pickInColumn(colIndex: Int, item: FileItem, mode: PickMode = PickMode.Single) {
        when (mode) {
            PickMode.Toggle -> {
                if (selected.contains(item.id)) {
                    selected.remove(item.id)
                } else {
                    focusedItem?.id?.let { fid -> if (fid !in selected) selected.add(fid) }
                    selected.add(item.id)
                }
                return
            }
            PickMode.Range -> {
                val col = columns.getOrNull(colIndex) ?: return
                val anchorId = selectionAnchor?.id ?: focusedItem?.id ?: return
                val anchorIdx = col.items.indexOfFirst { it.id == anchorId }
                val targetIdx = col.items.indexOfFirst { it.id == item.id }
                if (anchorIdx < 0 || targetIdx < 0) return
                val (lo, hi) = if (anchorIdx <= targetIdx) anchorIdx to targetIdx else targetIdx to anchorIdx
                selected.clear()
                for (i in lo..hi) selected.add(col.items[i].id)
                focusedItem = item   // focused 跟到当前点击项, 详情面板能切
                return
            }
            PickMode.Single -> { /* fallthrough */ }
        }

        focusedItem = item
        selectionAnchor = item
        selected.clear()

        while (columns.size > colIndex + 1) {
            scanJobs.remove(columns.lastIndex)?.cancel()
            columns.removeAt(columns.lastIndex)
            if (columnWidths.size > columns.size) columnWidths.removeAt(columnWidths.lastIndex)
        }

        if (item.isDir) {
            columns += ColumnData(parentPath = item.path, parentName = item.name, items = emptyList())
            columnWidths += DEFAULT_COLUMN_WIDTH
            startColumnScan(columns.lastIndex)
        }
    }

    /** Range 选择的 anchor — 普通单击时更新, ⌘ / Shift 不动. */
    private var selectionAnchor: FileItem? = null

    /**
     * 用户拖拽分隔条时按增量更新. 用 delta 而不是绝对值, 因为
     * detectDragGestures 高频回调时 capture 的旧 width 会丢中间帧.
     */
    fun resizeColumnByDelta(colIndex: Int, delta: Dp) {
        if (colIndex !in columnWidths.indices) return
        columnWidths[colIndex] = (columnWidths[colIndex] + delta).coerceIn(MIN_COLUMN_WIDTH, MAX_COLUMN_WIDTH)
    }

    // ── 软删除 ──────────────────────────────────────────
    fun softDelete(items: List<FileItem>) {
        if (items.isEmpty()) return
        val toRemove = items.distinctBy { it.id }
        val removedIds = toRemove.map { it.id }.toSet()
        val deletedSize = toRemove.sumOf { it.size }

        // UI 立即响应: 从含该项的列移除
        val containingColIdx = columns.indexOfFirst { col -> col.items.any { it.id in removedIds } }
        if (containingColIdx >= 0) {
            val col = columns[containingColIdx]
            val newItems = col.items.filterNot { it.id in removedIds }
            columns[containingColIdx] = col.copy(items = newItems)

            // 上游每列里"对应当前列父路径的那个 item" size 减去 deletedSize
            for (i in (containingColIdx - 1) downTo 0) {
                val higher = columns[i]
                val deeperPath = columns[i + 1].parentPath
                val updated = higher.items.map { it ->
                    if (it.path == deeperPath) it.copy(size = (it.size - deletedSize).coerceAtLeast(0)) else it
                }
                columns[i] = higher.copy(items = Scanner.sort(updated, sortKey, sortOrder))
            }
        }

        if (focusedItem?.id in removedIds) focusedItem = null
        selected.removeAll { it in removedIds }

        // 后台真正 move 到 trash
        scope.launch {
            val entries = withContext(Dispatchers.IO) {
                toRemove.mapNotNull { item ->
                    runCatching { trash.moveIn(item.path) }.getOrNull()
                }
            }
            val snapshot = UndoSnapshot(items = toRemove, entries = entries, deletedAtColIdx = containingColIdx)
            undoStack.addFirst(snapshot)
            trashCount = withContext(Dispatchers.IO) { runCatching { trash.count() }.getOrDefault(trashCount) }
            // 删除后磁盘容量同步刷新
            rootPath?.let { refreshDiskInfo(it) }
            showToast(
                ToastModel(
                    event = if (toRemove.size == 1)
                        ToastEvent.DeletedSingle(toRemove[0].name)
                    else
                        ToastEvent.DeletedBatch(toRemove.size),
                    canUndo = true,
                    snapshot = snapshot,
                    sizeBytes = deletedSize,
                ),
            )
        }
    }

    /** ⌘Z / Toast 撤回. */
    fun undo() {
        val snap = undoStack.pollFirst() ?: return
        scope.launch {
            withContext(Dispatchers.IO) {
                snap.entries.forEach { entry ->
                    runCatching { trash.restore(entry) }
                }
            }
            trashCount = withContext(Dispatchers.IO) { runCatching { trash.count() }.getOrDefault(trashCount) }
            // 简单粗暴: 重扫所有当前打开的列, 让 size 恢复
            val openedPaths = columns.map { it.parentPath }
            columns.clear()
            for ((idx, p) in openedPaths.withIndex()) {
                columns += ColumnData(
                    parentPath = p,
                    parentName = if (idx == 0) p.fileName?.toString() ?: p.toString() else p.fileName?.toString() ?: "",
                    items = emptyList(),
                )
                startColumnScan(idx)
            }
            rootPath?.let { refreshDiskInfo(it) }
            toast = null
        }
    }

    private fun showToast(model: ToastModel) {
        toast = model
        toastJob?.cancel()
        toastJob = scope.launch {
            delay(TOAST_AUTO_DISMISS_MS)
            toast = null
            undoStack.remove(model.snapshot)
        }
    }

    fun dismissError() { error = null }

    // ── 保险箱视图 ────────────────────────────────────
    fun openVault() {
        showVault = true
        refreshVaultEntries()
    }

    fun closeVault() { showVault = false }

    private fun refreshVaultEntries() {
        scope.launch {
            val list = withContext(Dispatchers.IO) { runCatching { trash.list() }.getOrDefault(emptyList()) }
            vaultEntries.clear()
            vaultEntries.addAll(list)
            trashCount = list.size
        }
    }

    /** 从保险箱恢复一项 → 回到原路径, 同名时追加 (1). */
    fun restoreFromVault(entry: TrashEntry) {
        scope.launch {
            withContext(Dispatchers.IO) { runCatching { trash.restore(entry) } }
            refreshVaultEntries()
            rootPath?.let { refreshDiskInfo(it) }
        }
    }

    /** 永久删除单个保险箱条目. */
    fun purgeFromVault(entry: TrashEntry) {
        scope.launch {
            withContext(Dispatchers.IO) { runCatching { trash.purge(entry) } }
            refreshVaultEntries()
            rootPath?.let { refreshDiskInfo(it) }
        }
    }

    /** 永久删除保险箱里所有项. 调用前 UI 应该弹确认. */
    fun emptyVault() {
        scope.launch {
            withContext(Dispatchers.IO) {
                trash.list().forEach { runCatching { trash.purge(it) } }
            }
            refreshVaultEntries()
            rootPath?.let { refreshDiskInfo(it) }
        }
    }

    /** 取消所有 scan job. 当前列表保留, 文件夹未算完的保持 sizePending 状态. */
    fun cancelScan() {
        scanJobs.values.forEach { it.cancel() }
        scanJobs.clear()
        scanning = false
        scanProgress = null
    }

    // ── 磁盘容量 ──────────────────────────────────────
    private fun refreshDiskInfo(anyPathOnTheVolume: Path) {
        scope.launch(Dispatchers.IO) {
            val info = runCatching { DiskInfoProvider.read(anyPathOnTheVolume) }.getOrNull()
            withContext(Dispatchers.Main) { diskInfo = info }
        }
    }

    companion object {
        private const val TOAST_AUTO_DISMISS_MS = 5500L
        val DEFAULT_COLUMN_WIDTH: Dp = 224.dp
        val MIN_COLUMN_WIDTH: Dp = 140.dp
        val MAX_COLUMN_WIDTH: Dp = 800.dp
    }
}

/**
 * 单栏数据.
 *
 * @param parentPath 这一栏代表的目录
 * @param parentName 用于显示, 通常是 parentPath.fileName
 * @param items      子项 (异步填充)
 */
data class ColumnData(
    val parentPath: Path,
    val parentName: String,
    val items: List<FileItem>,
)

/** 错误种类. */
sealed class AppError {
    data class NotADirectory(val path: String) : AppError()
    data class PermissionDenied(val path: String) : AppError()
    data class ScanFailed(val cause: String?) : AppError()
}

/** Toast 模型. UI 层把 event 翻译成本地化文案. */
data class ToastModel(
    val event: ToastEvent,
    val canUndo: Boolean,
    val snapshot: UndoSnapshot?,
    val sizeBytes: Long,
)

sealed class ToastEvent {
    data class DeletedSingle(val name: String) : ToastEvent()
    data class DeletedBatch(val count: Int) : ToastEvent()
}

data class UndoSnapshot(
    val items: List<FileItem>,
    val entries: List<TrashEntry>,
    val deletedAtColIdx: Int,
)

/** 保险箱排序字段. */
enum class VaultSortKey { Name, Size, Deleted, Remaining }

/** 行点击模式. */
enum class PickMode { Single, Toggle, Range }

/** 扫描进度 — 单列粒度. */
data class ScanProgress(
    val scannedCount: Int,
    val currentPath: String?,
    val finished: Boolean,
)

@Composable
fun rememberAppState(): AppState {
    val scope = rememberCoroutineScope()
    return remember(scope) { AppState(scope) }
}
