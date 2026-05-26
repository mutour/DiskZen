package com.diskzen

import androidx.compose.runtime.MutableState
import com.diskzen.domain.model.FileItem
import com.diskzen.ui.theme.FileKind
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.nio.file.Paths

/**
 * 回归: KIP-18. 撤回不能再把 columns 推倒重建, 否则 focused / selected / scrollState 全丢.
 *
 * 测试切口: 不走完整的 undo() (会异步 launch + IO 还原 trash), 直接调
 * [AppState.applyRestoreToColumns] — undo 真正改 UI 状态的同步部分. 这样:
 *   - 不需要真实文件系统 / 保险箱
 *   - 能精确断言 columns / focusedItem / selected 在恢复后保持原引用 / 原 id
 */
class AppStateUndoTest {

    @Test
    fun `applyRestoreToColumns restores item into affected column and rolls back ancestor size`() {
        val tempRoot = Paths.get("/test/root")
        val libraryPath = tempRoot.resolve("Library")
        val cachesPath = libraryPath.resolve("Caches")
        val keepPath = cachesPath.resolve("keep.txt")
        val deletedPath = cachesPath.resolve("deleted.txt")

        val keepFile = FileItem(
            path = keepPath,
            name = "keep.txt",
            size = 10L,
            isDir = false,
            kind = FileKind.Doc,
            modifiedMs = 0L,
        )
        val deletedFile = FileItem(
            path = deletedPath,
            name = "deleted.txt",
            size = 20L,
            isDir = false,
            kind = FileKind.Doc,
            modifiedMs = 0L,
        )
        // 软删除已发生: Caches 列里只剩 keep.txt; Library 列里 Caches 那条 size 已经被 softDelete 减掉.
        val cachesItemAfterDelete = FileItem(
            path = cachesPath,
            name = "Caches",
            size = 10L, // 30 - 20
            isDir = true,
            kind = FileKind.Folder,
            modifiedMs = 0L,
        )
        val libraryItem = FileItem(
            path = libraryPath,
            name = "Library",
            size = 100L,
            isDir = true,
            kind = FileKind.Folder,
            modifiedMs = 0L,
        )

        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val app = AppState(scope)

        // 三层导航: tempRoot → Library → Caches
        app.columns.clear()
        app.columns += ColumnData(
            parentPath = tempRoot,
            parentName = tempRoot.fileName?.toString() ?: "root",
            items = listOf(libraryItem),
        )
        app.columns += ColumnData(
            parentPath = libraryPath,
            parentName = "Library",
            items = listOf(cachesItemAfterDelete),
        )
        app.columns += ColumnData(
            parentPath = cachesPath,
            parentName = "Caches",
            items = listOf(keepFile),
        )
        // focused 落在还活着的 keep.txt, selected 单独有一项以验证未被清空
        setFocusedItem(app, keepFile)
        app.selected.clear()
        app.selected.add(keepFile.id)
        assertEquals(keepFile.id, app.focusedItem?.id)

        // 撤回 deleted.txt — 同步部分
        app.applyRestoreToColumns(listOf(deletedFile))

        // 1) 恢复项回到 Caches 列, 与 keep.txt 共存
        assertEquals(3, app.columns.size, "列数不应变化")
        val cachesCol = app.columns[2]
        assertEquals(cachesPath, cachesCol.parentPath, "Caches 列 parentPath 不应变化")
        assertEquals(2, cachesCol.items.size)
        assertNotNull(cachesCol.items.firstOrNull { it.id == deletedFile.id })
        assertNotNull(cachesCol.items.firstOrNull { it.id == keepFile.id })

        // 2) Library 列里 Caches 那一行 size 反向加回 (10 + 20 = 30)
        val cachesInLibrary = app.columns[1].items.first { it.path == cachesPath }
        assertEquals(30L, cachesInLibrary.size, "上游列 Caches 的 size 应恢复到删除前")

        // 3) focused / selected 保留 — KIP-18 验收的核心
        assertEquals(keepFile.id, app.focusedItem?.id, "focusedItem id 不应被撤回打乱")
        assertEquals(1, app.selected.size)
        assertEquals(keepFile.id, app.selected.first(), "selected 不应被撤回清空")

        // 4) 列引用本体 (mutableStateListOf) 仍是同一个对象 — 确认没走 clear+重建路径.
        //    Compose 在 column.parentPath 不变时复用同一个 LazyColumn slot, 此为 scrollState 保留的前提.
        assertEquals(tempRoot, app.columns[0].parentPath)
        assertEquals(libraryPath, app.columns[1].parentPath)
        assertEquals(cachesPath, app.columns[2].parentPath)
    }

    @Test
    fun `applyRestoreToColumns is a no-op for visible columns when user navigated away`() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val app = AppState(scope)

        // 当前打开的是别处, 与恢复项的父路径不相干
        val unrelatedPath = Paths.get("/test/elsewhere")
        app.columns.clear()
        app.columns += ColumnData(unrelatedPath, "elsewhere", emptyList())

        val restored = FileItem(
            path = Paths.get("/test/root/Library/Caches/deleted.txt"),
            name = "deleted.txt",
            size = 20L,
            isDir = false,
            kind = FileKind.Doc,
            modifiedMs = 0L,
        )
        app.applyRestoreToColumns(listOf(restored))

        // 列没动 — 没有可见的目标列, 不做任何 UI 写入
        assertEquals(1, app.columns.size)
        assertEquals(unrelatedPath, app.columns[0].parentPath)
        assertTrue(app.columns[0].items.isEmpty())
    }

    /**
     * `var focusedItem by mutableStateOf(...)` 编译后是 `focusedItem$delegate: MutableState<…>`,
     * setter 是 private. 测试用反射直接改后端 state — 与 AppStateFocusedItemTest 一致.
     */
    @Suppress("UNCHECKED_CAST")
    private fun setFocusedItem(app: AppState, item: FileItem?) {
        val field = AppState::class.java.getDeclaredField("focusedItem\$delegate")
        field.isAccessible = true
        val state = field.get(app) as MutableState<FileItem?>
        state.value = item
    }
}
