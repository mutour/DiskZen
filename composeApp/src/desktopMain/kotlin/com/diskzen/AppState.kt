package com.diskzen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.diskzen.domain.model.FileItem
import com.diskzen.domain.scan.Scanner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.nio.file.Files
import java.nio.file.Path

/**
 * 应用顶层状态. M1 只包含:
 *  - rootPath: 当前已选目录
 *  - 一栏 children + path chain (单层就够, 但提前用列表存以便 M2 多栏)
 *  - focusedId: 当前主选项
 *  - leftCollapsed / rightCollapsed: 折叠态
 *  - scanning: 列举进行中
 *
 * 不引入 ViewModel / DI, Compose State 足够. (PRD 6.3)
 */
class AppState(private val scope: CoroutineScope) {

    var rootPath by mutableStateOf<Path?>(null)
        private set

    /** 多栏数据: 每个 ColumnData 对应一栏. M1 只会有 1 栏 (root 的直接子项). */
    val columns = mutableStateListOf<ColumnData>()

    var focusedItem by mutableStateOf<FileItem?>(null)
    val selected = mutableStateListOf<String>()  // FileItem.id

    var leftCollapsed by mutableStateOf(false)
    var rightCollapsed by mutableStateOf(false)

    var scanning by mutableStateOf(false)
        private set

    /**
     * 最近一次错误. 用 sealed class 携带"错误种类 + 上下文", UI 层负责把它翻译成文案.
     * 这样 AppState 不耦合 strings.xml.
     */
    var lastError by mutableStateOf<AppError?>(null)
        private set

    /** 选目录入口: 启动协程异步扫描. 已经在扫描时忽略. */
    fun openFolder(path: Path) {
        if (!Files.isDirectory(path)) {
            lastError = AppError.NotADirectory(path.toString())
            return
        }
        rootPath = path
        focusedItem = null
        selected.clear()
        columns.clear()
        scope.launch {
            scanning = true
            try {
                val items = Scanner.listChildren(path)
                columns += ColumnData(parent = path.fileName?.toString() ?: path.toString(), items = items)
                lastError = null
            } catch (t: Throwable) {
                lastError = AppError.ScanFailed(t.message)
            } finally {
                scanning = false
            }
        }
    }

    /** 行点击: M1 只处理"设为 focused". 钻入下一级, 多选都留给 M2. */
    fun pick(item: FileItem) {
        focusedItem = item
        selected.clear()
    }
}

/**
 * 单栏数据. 用 data class 不直接放 SnapshotStateList — 整列一次性替换更简单.
 */
data class ColumnData(
    val parent: String,
    val items: List<FileItem>,
)

/**
 * 错误种类. UI 层解析为 strings.xml 里的本地化文案.
 */
sealed class AppError {
    data class NotADirectory(val path: String) : AppError()
    data class ScanFailed(val cause: String?) : AppError()
}

@Composable
fun rememberAppState(): AppState {
    val scope = rememberCoroutineScope()
    return remember(scope) { AppState(scope) }
}
