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
import com.diskzen.domain.scan.DirCache
import com.diskzen.domain.scan.ScanFrame
import com.diskzen.domain.scan.Scanner
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.diskzen.domain.scan.SortKey
import com.diskzen.domain.scan.SortOrder
import com.diskzen.domain.trash.TrashEntry
import com.diskzen.domain.trash.TrashManager
import com.diskzen.ui.SystemActions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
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
 *
 * 扫描调度:
 *   - 全程只有 1 个活跃 scan job (currentScanJob), 永远扫"最深一列".
 *   - 切换目录时旧 job 被 cancel, 但已写入 DirCache 的 subdir size 不丢, 下次秒回.
 *   - refreshDir(path): 失效该路径 + 所有后代 cache, 重启 scan.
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
    var vaultLoading by mutableStateOf(false)
        private set
    var vaultEmptying by mutableStateOf(false)
        private set
    var vaultEmptyProgress by mutableStateOf<Pair<Int, Int>?>(null)
        private set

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
    /** 全局只有一个活跃 scan job. */
    private var currentScanJob: Job? = null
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

        currentScanJob?.cancel()
        currentScanJob = null

        // 第 0 列 — 根目录
        columns += ColumnData(parentPath = path, parentName = path.fileName?.toString() ?: path.toString(), items = emptyList())
        columnWidths += DEFAULT_COLUMN_WIDTH
        startScanForLastColumn()

        // 同步刷一次磁盘容量
        refreshDiskInfo(path)
    }

    /**
     * 启动"最深一列"的扫描. 全局只允许一个活跃 scan job.
     *
     * Scanner 会优先从 DirCache 取一级子项快照 (秒回 UI), 然后只对仍 sizePending
     * 的 subdir 做递归累加. 取消时已落 cache 的 subdir 不丢, 下次进入秒开.
     */
    private fun startScanForLastColumn() {
        currentScanJob?.cancel()
        if (columns.isEmpty()) {
            scanning = false
            scanProgress = null
            return
        }
        // 切换前: 把非最深列的 items 从 cache 重读, 抹掉上次扫描留下的 partial running total
        // 残影 (e.g. "subA = 1.2GB…" 实际是中途快照, cancel 后该值会和真实子树总数不符).
        // Cache 里只存已 finalize 的真值, 重读后未算完的回到 sizePending=true / size=0 -> 显示"计算中…".
        for (i in 0 until columns.lastIndex) {
            val cachedItems = DirCache.get(columns[i].parentPath)
            if (cachedItems != null) {
                columns[i] = columns[i].copy(items = Scanner.sort(cachedItems, sortKey, sortOrder))
            }
        }
        val colIndex = columns.lastIndex
        val col = columns[colIndex]
        val targetPath = col.parentPath
        currentScanJob = scope.launch {
            // 仅根列 (colIndex == 0) 才驱动 scanning 顶部状态; 子列扫描走 scanProgress.
            if (colIndex == 0) scanning = true
            var sawPermissionDenied = false
            try {
                Scanner.scanWithSizes(targetPath).collect { frame: ScanFrame ->
                    if (frame.permissionDenied) {
                        sawPermissionDenied = true
                        // 任意列 (根列或钻入的子列) 读不开都置 banner — 否则用户钻进
                        // ~/Library/Application Support 下的沙箱目录会看到空列表无提示, 误判为空.
                        error = AppError.PermissionDenied(targetPath.toString())
                        return@collect
                    }
                    val sorted = Scanner.sort(frame.items, sortKey, sortOrder)
                    // 写回前先确认 UI 上这一列还没被替换 (用户可能已经又点别的目录)
                    if (colIndex < columns.size && columns[colIndex].parentPath == targetPath) {
                        columns[colIndex] = columns[colIndex].copy(items = sorted)
                    }
                    val fid = focusedItem?.id
                    if (fid != null) {
                        sorted.firstOrNull { it.id == fid }?.let { focusedItem = it }
                    }
                    scanProgress = ScanProgress(
                        scannedCount = sorted.size,
                        currentPath = sorted.lastOrNull { !it.sizePending }?.name,
                        finished = sorted.all { !it.sizePending },
                    )
                }
                // 扫描正常结束 (无异常) -> 把当前列的真实总和回传到父列 "这一项" 的 size 上.
                // permissionDenied 时不写, 避免把"读不到"误算成 size=0 覆盖父列原本的真值.
                if (!sawPermissionDenied) {
                    propagateTotalToParentColumn(colIndex, targetPath)
                }
            } catch (_: Throwable) {
                if (colIndex == 0) error = AppError.ScanFailed(null)
            } finally {
                if (colIndex == 0) scanning = false
                scanProgress = null
            }
        }
    }

    /**
     * 子列扫描完成后, 把它当前 items 的真实 sum 回传到父列里 "对应这个目录" 的那条 item.size.
     *
     * 适用场景:
     *  - 用户右键 Refresh 子目录后, 父列里显示的旧 size 同步更新到新真值.
     *  - 一般首次钻入扫完后, 父列的 size 已是真值, 但写一遍也无害 (== sum, no-op).
     *
     * 安全检查:
     *  - colIndex == 0 (根列, 没有父列) -> 跳过.
     *  - 用户已经导航到别处 (columns 结构变了) -> 跳过.
     *  - 子列还有 sizePending 项 -> 跳过, 等下一次 emit.
     */
    private fun propagateTotalToParentColumn(colIndex: Int, expectedTargetPath: Path) {
        if (colIndex <= 0) return
        val childCol = columns.getOrNull(colIndex) ?: return
        if (childCol.parentPath != expectedTargetPath) return
        if (childCol.items.any { it.sizePending }) return
        val parentCol = columns.getOrNull(colIndex - 1) ?: return
        val newTotal = childCol.items.sumOf { it.size }
        val updated = parentCol.items.map {
            if (it.path == expectedTargetPath) it.copy(size = newTotal, sizePending = false) else it
        }
        if (updated != parentCol.items) {
            columns[colIndex - 1] = parentCol.copy(items = Scanner.sort(updated, sortKey, sortOrder))
            DirCache.put(parentCol.parentPath, updated)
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

        // 截掉点击列右侧的所有列
        var trimmed = false
        while (columns.size > colIndex + 1) {
            columns.removeAt(columns.lastIndex)
            if (columnWidths.size > columns.size) columnWidths.removeAt(columnWidths.lastIndex)
            trimmed = true
        }

        if (item.isDir) {
            // 钻入: 在末尾追加新列, 触发 scan
            columns += ColumnData(parentPath = item.path, parentName = item.name, items = emptyList())
            columnWidths += DEFAULT_COLUMN_WIDTH
            startScanForLastColumn()
        } else if (trimmed) {
            // 点了文件 + 截掉了右侧列 -> 当前最深列变了, 重启 scan (一般已 cache, 秒回)
            startScanForLastColumn()
        }
        // 否则: 在同一列点同一文件, 不动扫描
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

    /**
     * 删除 / 移动后, 上游列里的 item 被 `.copy()` 换成了新实例 (size 已减).
     * 此时 [focusedItem] 还指向旧实例, 详情面板会读到陈旧的 size.
     * 这里在 columns 里按 id 找回当前实例并重新赋值; 找不到 (已删除) -> null.
     */
    private fun refreshFocusedItemRef() {
        val fid = focusedItem?.id ?: return
        for (col in columns) {
            val found = col.items.firstOrNull { it.id == fid }
            if (found != null) {
                focusedItem = found
                return
            }
        }
        focusedItem = null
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

            // 同步把删除反映到 DirCache, 避免下次进入这列又把删掉的项读出来
            DirCache.put(col.parentPath, newItems)

            // 上游每列里"对应当前列父路径的那个 item" size 减去 deletedSize
            for (i in (containingColIdx - 1) downTo 0) {
                val higher = columns[i]
                val deeperPath = columns[i + 1].parentPath
                val updated = higher.items.map { it ->
                    if (it.path == deeperPath) it.copy(size = (it.size - deletedSize).coerceAtLeast(0)) else it
                }
                columns[i] = higher.copy(items = Scanner.sort(updated, sortKey, sortOrder))
                // 同步写回上游 cache
                DirCache.put(higher.parentPath, updated)
            }
        }

        if (focusedItem?.id in removedIds) focusedItem = null else refreshFocusedItemRef()
        selected.removeAll { it in removedIds }

        // 后台真正 move 到 trash
        scope.launch {
            val entries = withContext(Dispatchers.IO) {
                toRemove.mapNotNull { item ->
                    runCatching {
                        trash.moveIn(item.path, item.size.takeIf { !item.sizePending })
                    }.getOrNull()
                }
            }
            // 删掉的若是文件夹, 把它及后代 cache 全部清掉 (不再有效)
            toRemove.filter { it.isDir }.forEach { DirCache.invalidateRecursive(it.path) }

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

    /**
     * ⌘Z / Toast 撤回 (KIP-18).
     *
     * 不再 `columns.clear()` 推倒重建, 也不再无差别失效所有已打开目录的 cache.
     * 只对受影响那一列局部插回项 + 反向把上游列对应父项的 size 加回去,
     * focusedItem / selected / 每列 scrollState (rememberLazyListState) 全部保留.
     * 最后再触发 deepest 扫描把恢复文件夹的真实 size 校正到位; cache 已写回, 通常秒回.
     */
    fun undo() {
        val snap = undoStack.pollFirst() ?: return
        scope.launch {
            // 1) 真正把文件从保险箱拿回原路径
            withContext(Dispatchers.IO) {
                snap.entries.forEach { entry ->
                    runCatching { trash.restore(entry) }
                }
            }
            trashCount = withContext(Dispatchers.IO) { runCatching { trash.count() }.getOrDefault(trashCount) }

            // 2) 还原 columns 视图: 对应列 items 加回, 上游 size 反向加回
            applyRestoreToColumns(snap.items)

            // 3) deepest 列重扫: cache 命中应当秒回; 若恢复的是文件夹, 这步会重算它的真实 size,
            //    并通过 propagateTotalToParentColumn 把 ancestor 那条的 size 校正成真值.
            startScanForLastColumn()
            rootPath?.let { refreshDiskInfo(it) }
            toast = null
        }
    }

    /**
     * 把 [restoredItems] 重新装回 columns 视图. 同步, 不动 focusedItem / selected / scrollState —
     * 仅替换受影响列的 items 字段, Compose 在 column.parentPath 不变的情况下复用同一个
     * LazyColumn slot, rememberLazyListState 自然保留.
     *
     * 步骤:
     *   1. 用父路径定位"删除时所在的那一列" — snapshot 的 deletedAtColIdx 在用户导航后可能错位,
     *      改用 restoredItems[0].path.parent 兜底.
     *   2. col.items += restoredItems, 排序后写回 column + DirCache.
     *   3. 上游每列里"对应当前列父目录的那条 item"的 size 反向 += restoredSize (softDelete 的逆).
     *   4. 恢复的文件夹: 后代 cache 在 softDelete 时被清空, 这里保持清空, 留待 deepest scan 重建.
     *
     * 若 [restoredItems] 的父目录已不在任何已打开列里 (用户已切换根目录), 只清恢复目录的后代
     * cache, 不动 columns.
     */
    internal fun applyRestoreToColumns(restoredItems: List<FileItem>) {
        if (restoredItems.isEmpty()) return
        val parentPath = restoredItems.first().path.parent
        val colIdx = if (parentPath != null) {
            columns.indexOfFirst { it.parentPath == parentPath }
        } else -1

        if (colIdx < 0) {
            // 用户已经导航离开 — 没有可见列对应这次恢复. 只清后代 cache.
            restoredItems.filter { it.isDir }.forEach { DirCache.invalidateRecursive(it.path) }
            return
        }

        val restoredSize = restoredItems.sumOf { it.size }
        val col = columns[colIdx]
        val mergedItems = Scanner.sort(col.items + restoredItems, sortKey, sortOrder)
        columns[colIdx] = col.copy(items = mergedItems)
        DirCache.put(col.parentPath, mergedItems)

        // 上游列对应父项 size 加回 (softDelete 的反操作)
        for (i in (colIdx - 1) downTo 0) {
            val higher = columns[i]
            val deeperPath = columns[i + 1].parentPath
            val updated = higher.items.map {
                if (it.path == deeperPath) it.copy(size = it.size + restoredSize) else it
            }
            columns[i] = higher.copy(items = Scanner.sort(updated, sortKey, sortOrder))
            DirCache.put(higher.parentPath, updated)
        }

        // 恢复的文件夹: 后代 cache 在 softDelete 时被 invalidateRecursive 清空, 这里显式再清一次, 保证幂等.
        restoredItems.filter { it.isDir }.forEach { DirCache.invalidateRecursive(it.path) }
    }

    /**
     * 右键 -> 移到系统垃圾桶 (~/.Trash, 不进 DiskZen 保险箱).
     *
     * 跟 [softDelete] 的区别: 不进 vault, 不生成 UndoSnapshot, 不弹 toast.
     * 用户在 Finder 自己「放回」恢复. 适合"明确要扔的文件" 不想占保险箱配额的场景.
     */
    fun moveToSystemTrash(items: List<FileItem>) {
        if (items.isEmpty()) return
        val toRemove = items.distinctBy { it.id }
        scope.launch {
            val moved = withContext(Dispatchers.IO) {
                toRemove.filter { com.diskzen.ui.SystemActions.moveToSystemTrash(it.path) }
            }
            if (moved.isEmpty()) return@launch

            val movedIds = moved.map { it.id }.toSet()
            val movedSize = moved.sumOf { it.size }

            // UI 立即响应: 从含该项的列移除 (与 softDelete 同样逻辑)
            val containingColIdx = columns.indexOfFirst { col -> col.items.any { it.id in movedIds } }
            if (containingColIdx >= 0) {
                val col = columns[containingColIdx]
                val newItems = col.items.filterNot { it.id in movedIds }
                columns[containingColIdx] = col.copy(items = newItems)
                DirCache.put(col.parentPath, newItems)

                // 上游列对应父项的 size 减
                for (i in (containingColIdx - 1) downTo 0) {
                    val higher = columns[i]
                    val deeperPath = columns[i + 1].parentPath
                    val updated = higher.items.map {
                        if (it.path == deeperPath) it.copy(size = (it.size - movedSize).coerceAtLeast(0)) else it
                    }
                    columns[i] = higher.copy(items = Scanner.sort(updated, sortKey, sortOrder))
                    DirCache.put(higher.parentPath, updated)
                }
            }

            if (focusedItem?.id in movedIds) focusedItem = null else refreshFocusedItemRef()
            selected.removeAll { it in movedIds }
            // 文件夹被移走, 后代 cache 也失效
            moved.filter { it.isDir }.forEach { DirCache.invalidateRecursive(it.path) }
            rootPath?.let { refreshDiskInfo(it) }
        }
    }

    /**
     * 右键 -> 刷新某目录: 失效 cache + 重启扫描.
     *
     * 失效是递归的 (path 自己 + 所有后代 entry), 因为该目录里若有文件夹的 size
     * 是基于"当时读到的子树"算出来的, 现在必须从头算.
     *
     * 若该 path 当前是 columns 中某一列, 这一列会立即看到 sizePending 的过渡态;
     * 若不是 (比如刷新了一个未打开的子目录), 仅清缓存, 下次进入时重算.
     */
    fun refreshDir(path: Path) {
        DirCache.invalidateRecursive(path)
        // 若目标在 columns 中, 把对应列 items 清空, 触发 UI 显示 placeholder, 然后重扫
        val idx = columns.indexOfFirst { it.parentPath == path }
        if (idx >= 0) {
            columns[idx] = columns[idx].copy(items = emptyList())
        }
        // 若不是当前 deepest, 也安全 — 我们只 scan deepest, deepest 会读 cache 命中
        // 当前 path 已经清空 cache 的话, deepest 扫描时该 path 的子目录算完会重新落 cache
        startScanForLastColumn()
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
        vaultLoading = true
        scope.launch {
            try {
                val list = withContext(Dispatchers.IO) { runCatching { trash.list() }.getOrDefault(emptyList()) }
                vaultEntries.clear()
                vaultEntries.addAll(list)
                trashCount = list.size
            } finally {
                vaultLoading = false
            }
        }
    }

    /** 从保险箱恢复一项 → 回到原路径, 同名时追加 (1). */
    fun restoreFromVault(entry: TrashEntry) {
        // 乐观移除: 用户感觉立即生效, 真正的 IO 在后台
        val entryId = entry.meta.id
        vaultEntries.removeAll { it.meta.id == entryId }
        trashCount = (trashCount - 1).coerceAtLeast(0)

        scope.launch {
            withContext(Dispatchers.IO) { runCatching { trash.restore(entry) } }
            // 恢复目标的父目录 cache 失效; 若该父路径正展开为某列, 立即清空 + 重扫,
            // 避免用户切回浏览仍看不到刚恢复的文件 (KIP-20).
            originalParentOrNull(entry)?.let { refreshIfColumnOpen(it) }
            rootPath?.let { refreshDiskInfo(it) }
        }
    }

    /** 从 DiskZen 保险箱移到系统垃圾桶. */
    fun purgeFromVault(entry: TrashEntry) {
        val entryId = entry.meta.id

        scope.launch {
            val moved = withContext(Dispatchers.IO) {
                runCatching { trash.moveToSystemTrash(entry, SystemActions::moveToSystemTrash) }.getOrDefault(false)
            }
            if (moved) {
                vaultEntries.removeAll { it.meta.id == entryId }
                trashCount = (trashCount - 1).coerceAtLeast(0)
                if (vaultFocusedId == entryId) vaultFocusedId = null
                // 已不再可恢复, 若原父路径正展开, 同步重扫 (KIP-20).
                originalParentOrNull(entry)?.let { refreshIfColumnOpen(it) }
            }
            rootPath?.let { refreshDiskInfo(it) }
        }
    }

    /** 把保险箱里所有项逐个移到系统垃圾桶. 调用前 UI 应该弹确认. */
    fun emptyVault() {
        if (vaultEmptying) return
        val snapshot = vaultEntries.toList()
        if (snapshot.isEmpty()) return
        vaultEmptying = true
        vaultEmptyProgress = 0 to snapshot.size

        scope.launch {
            val affectedParents = mutableSetOf<Path>()
            var done = 0
            for (entry in snapshot) {
                val moved = withContext(Dispatchers.IO) {
                    runCatching { trash.moveToSystemTrash(entry, SystemActions::moveToSystemTrash) }.getOrDefault(false)
                }
                if (moved) {
                    vaultEntries.removeAll { it.meta.id == entry.meta.id }
                    if (vaultFocusedId == entry.meta.id) vaultFocusedId = null
                    trashCount = (trashCount - 1).coerceAtLeast(0)
                    originalParentOrNull(entry)?.let { affectedParents.add(it) }
                }
                done++
                vaultEmptyProgress = done to snapshot.size
            }
            // 去重后统一刷新, 避免同一父路径反复 clear+scan (KIP-20).
            affectedParents.forEach { refreshIfColumnOpen(it) }
            refreshVaultEntries()
            vaultEmptying = false
            vaultEmptyProgress = null
            rootPath?.let { refreshDiskInfo(it) }
        }
    }

    private fun originalParentOrNull(entry: TrashEntry): Path? =
        runCatching { Paths.get(entry.meta.originalPath).parent }.getOrNull()

    /**
     * 若 [path] 当前是 columns 中某一列, 清空该列并 startScanForLastColumn —
     * 用户停留在该路径时立即看到新内容; 否则仅失效 cache, 下次进入再扫.
     *
     * 这是 [refreshDir] 的"被动版": 不强制重扫深列, 避免保险箱操作影响无关列.
     */
    private fun refreshIfColumnOpen(path: Path) {
        DirCache.invalidateRecursive(path)
        val idx = columns.indexOfFirst { it.parentPath == path }
        if (idx >= 0) {
            columns[idx] = columns[idx].copy(items = emptyList())
            startScanForLastColumn()
        }
    }

    /** 取消当前 scan job. 当前列表保留, 文件夹未算完的保持 sizePending 状态. */
    fun cancelScan() {
        currentScanJob?.cancel()
        currentScanJob = null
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
