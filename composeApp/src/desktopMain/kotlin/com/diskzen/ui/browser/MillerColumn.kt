package com.diskzen.ui.browser

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.diskzen.ColumnData
import com.diskzen.ui.icons.DZIcon
import com.diskzen.ui.theme.DZ

/**
 * 多栏列 (Miller Column, DESIGN.md 7.2).
 * - 224dp 固定宽
 * - 顶部 head: 24dp 高, 灰底, 显示父目录名 + 项目数
 * - 列间 0.5px hairline 分隔
 *
 * M1 阶段只渲染一栏 (root 直接子项), 但组件本身就支持多栏;
 * 后续 M2 加钻入与异步累加大小.
 */
@Composable
fun MillerColumn(
    column: ColumnData,
    width: androidx.compose.ui.unit.Dp,
    focusedId: String?,
    selectedSet: Set<String>,
    /** 该列里"对应下一列的目录"的 path. 用于在父列中给已钻入项加浅蓝底, 提示用户当前路径. */
    childPath: java.nio.file.Path?,
    isLast: Boolean,
    onPick: (item: com.diskzen.domain.model.FileItem, mode: com.diskzen.PickMode) -> Unit,
    onDelete: (item: com.diskzen.domain.model.FileItem) -> Unit = {},
    onReveal: (item: com.diskzen.domain.model.FileItem) -> Unit = {},
    onCopyPath: (item: com.diskzen.domain.model.FileItem) -> Unit = {},
    onOpenInTerminal: (item: com.diskzen.domain.model.FileItem) -> Unit = {},
    onRefresh: (item: com.diskzen.domain.model.FileItem) -> Unit = {},
    onMoveToSystemTrash: (item: com.diskzen.domain.model.FileItem) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    // 钻入到不同目录时, 列表滚到第一项, 避免之前列在中间位置导致用户看不到顶
    val listState = rememberLazyListState()
    LaunchedEffect(column.parentPath) {
        listState.scrollToItem(0)
    }

    Column(
        modifier = modifier
            .width(width)
            .fillMaxHeight()
            .background(DZ.ContentBg),
    ) {
        // 顶部 head
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .background(Color(0xFFFAFAFA))
                .padding(horizontal = 12.dp),
        ) {
            DZIcon.Folder(9.dp, DZ.TextMuted)
            Spacer(Modifier.width(6.dp))
            Text(
                text = column.parentName,
                modifier = Modifier.weight(1f),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = DZ.TextMuted,
                letterSpacing = 0.3.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = column.items.size.toString(),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = DZ.TextMuted,
                fontFamily = DZ.FontMono,
            )
        }

        // 分隔横线
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(DZ.Border),
        )

        // 列表
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            items(items = column.items, key = { it.id }) { item ->
                FileRow(
                    item = item,
                    focused = focusedId == item.id,
                    selected = selectedSet.contains(item.id),
                    isAncestor = childPath != null && item.path == childPath,
                    onClick = { mode -> onPick(item, mode) },
                    onDelete = { onDelete(item) },
                    onReveal = { onReveal(item) },
                    onCopyPath = { onCopyPath(item) },
                    onOpenInTerminal = { onOpenInTerminal(item) },
                    onRefresh = { onRefresh(item) },
                    onMoveToSystemTrash = { onMoveToSystemTrash(item) },
                )
            }
        }
    }
}
