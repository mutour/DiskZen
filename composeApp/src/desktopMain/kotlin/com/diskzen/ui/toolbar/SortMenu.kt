package com.diskzen.ui.toolbar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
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
import com.diskzen.domain.scan.SortKey
import com.diskzen.domain.scan.SortOrder
import com.diskzen.resources.Res
import com.diskzen.resources.sort_by
import com.diskzen.resources.sort_modified_asc
import com.diskzen.resources.sort_modified_desc
import com.diskzen.resources.sort_name_asc
import com.diskzen.resources.sort_name_desc
import com.diskzen.resources.sort_size_asc
import com.diskzen.resources.sort_size_desc
import com.diskzen.ui.icons.DZIcon
import com.diskzen.ui.theme.DZ
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Toolbar 上的排序下拉. 一次切换字段+方向, 共 6 选项.
 */
@Composable
fun SortMenu(
    current: Pair<SortKey, SortOrder>,
    onChange: (SortKey, SortOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val options: List<Triple<SortKey, SortOrder, StringResource>> = listOf(
        Triple(SortKey.Size, SortOrder.Desc, Res.string.sort_size_desc),
        Triple(SortKey.Size, SortOrder.Asc, Res.string.sort_size_asc),
        Triple(SortKey.Name, SortOrder.Asc, Res.string.sort_name_asc),
        Triple(SortKey.Name, SortOrder.Desc, Res.string.sort_name_desc),
        Triple(SortKey.Modified, SortOrder.Desc, Res.string.sort_modified_desc),
        Triple(SortKey.Modified, SortOrder.Asc, Res.string.sort_modified_asc),
    )
    val currentLabelRes = options.firstOrNull { it.first == current.first && it.second == current.second }?.third
        ?: Res.string.sort_size_desc

    Box(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(Color.White)
                .border(width = 1.dp, color = DZ.Border, shape = RoundedCornerShape(6.dp))
                .clickable { expanded = true }
                .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Text(
                text = stringResource(Res.string.sort_by) + ": ",
                fontSize = 11.sp,
                color = DZ.TextMuted,
            )
            Text(
                text = stringResource(currentLabelRes),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = DZ.Text,
            )
            Spacer(Modifier.width(4.dp))
            DZIcon.ChevronDown(11.dp, DZ.TextMuted)
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { (key, order, label) ->
                DropdownMenuItem(
                    onClick = {
                        onChange(key, order)
                        expanded = false
                    },
                ) {
                    Text(
                        text = stringResource(label),
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = 12.sp,
                        fontWeight = if (current.first == key && current.second == order) FontWeight.Bold else FontWeight.Medium,
                        color = if (current.first == key && current.second == order) DZ.Blurple else DZ.Text,
                    )
                }
            }
        }
    }
}
