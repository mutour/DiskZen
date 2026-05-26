package com.diskzen

import androidx.compose.runtime.MutableState
import com.diskzen.domain.model.FileItem
import com.diskzen.ui.theme.FileKind
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import kotlin.io.path.createTempDirectory

/**
 * 回归: KIP-17. 删除子项后, focusedItem 必须从父列里捡回当前实例, 否则
 * DetailPanel 读到的 size 是 .copy() 前的陈旧值.
 */
class AppStateFocusedItemTest {

    @Test
    fun `softDelete refreshes focusedItem to new parent-column instance`() {
        val tempRoot = createTempDirectory()
        val libraryPath = tempRoot.resolve("Library")
        val childAPath = libraryPath.resolve("childA")
        val childBPath = libraryPath.resolve("childB")

        val library12gb = FileItem(
            path = libraryPath,
            name = "Library",
            size = 12_000_000_000L,
            isDir = true,
            kind = FileKind.Folder,
            modifiedMs = 0L,
        )
        val childA3gb = FileItem(
            path = childAPath,
            name = "childA",
            size = 3_000_000_000L,
            isDir = true,
            kind = FileKind.Folder,
            modifiedMs = 0L,
        )
        val childB9gb = FileItem(
            path = childBPath,
            name = "childB",
            size = 9_000_000_000L,
            isDir = true,
            kind = FileKind.Folder,
            modifiedMs = 0L,
        )

        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val app = AppState(scope)

        // 模拟用户在 ~ 列只看到 Library, 已钻入 Library 子列
        app.columns.clear()
        app.columns += ColumnData(
            parentPath = tempRoot,
            parentName = tempRoot.fileName?.toString() ?: "root",
            items = listOf(library12gb),
        )
        app.columns += ColumnData(
            parentPath = libraryPath,
            parentName = "Library",
            items = listOf(childA3gb, childB9gb),
        )
        // focused 落在父列的 Library 行 (DetailPanel 显示 12GB)
        setFocusedItem(app, library12gb)
        assertEquals(12_000_000_000L, app.focusedItem?.size)

        // 删除子列里的 childA (3GB) → 父列 Library 行应当减到 9GB
        app.softDelete(listOf(childA3gb))

        val parentColLibrary = app.columns[0].items.first { it.path == libraryPath }
        assertEquals(9_000_000_000L, parentColLibrary.size)

        // 关键: focusedItem 也指向更新后的实例, 详情面板读到的 size 与父列一致
        assertNotNull(app.focusedItem)
        assertEquals(parentColLibrary.size, app.focusedItem!!.size)
    }

    /**
     * `var focusedItem by mutableStateOf(...)` 编译后是 `focusedItem$delegate: MutableState<…>`,
     * setter 是 private. 测试用反射直接改后端 state.
     */
    @Suppress("UNCHECKED_CAST")
    private fun setFocusedItem(app: AppState, item: FileItem?) {
        val field = AppState::class.java.getDeclaredField("focusedItem\$delegate")
        field.isAccessible = true
        val state = field.get(app) as MutableState<FileItem?>
        state.value = item
    }
}
