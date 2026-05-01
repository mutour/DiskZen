package com.diskzen.domain.smart

import com.diskzen.domain.model.FileItem
import com.diskzen.resources.Res
import com.diskzen.resources.detail_smart_archive
import com.diskzen.resources.detail_smart_audio
import com.diskzen.resources.detail_smart_default
import com.diskzen.resources.detail_smart_doc
import com.diskzen.resources.detail_smart_folder
import com.diskzen.resources.detail_smart_image
import com.diskzen.resources.detail_smart_video
import com.diskzen.resources.smart_derived_data
import com.diskzen.resources.smart_dot_git
import com.diskzen.resources.smart_dot_gradle
import com.diskzen.resources.smart_dot_idea
import com.diskzen.resources.smart_dot_next
import com.diskzen.resources.smart_node_modules
import com.diskzen.resources.smart_target
import com.diskzen.ui.theme.FileKind
import org.jetbrains.compose.resources.StringResource

/**
 * 智能识别 — 把已知的 cache / 元数据夹映射到对应文案 (PRD 第 9 节).
 *
 * 优先级: 名字精确匹配 > 文件类型默认提示.
 */
object SmartRecognition {

    /** 返回该 item 的智能识别 string resource. */
    fun describe(item: FileItem?): StringResource {
        if (item == null) return Res.string.detail_smart_default
        // 文件夹精确匹配
        if (item.isDir) {
            when (item.name) {
                "node_modules" -> return Res.string.smart_node_modules
                "DerivedData" -> return Res.string.smart_derived_data
                ".next" -> return Res.string.smart_dot_next
                ".gradle" -> return Res.string.smart_dot_gradle
                "target" -> return Res.string.smart_target
                ".idea" -> return Res.string.smart_dot_idea
                ".git" -> return Res.string.smart_dot_git
            }
        }
        // 文件类型默认
        return when (item.kind) {
            FileKind.Folder -> Res.string.detail_smart_folder
            FileKind.Video -> Res.string.detail_smart_video
            FileKind.Archive -> Res.string.detail_smart_archive
            FileKind.Image -> Res.string.detail_smart_image
            FileKind.Audio -> Res.string.detail_smart_audio
            FileKind.Doc -> Res.string.detail_smart_doc
        }
    }
}
