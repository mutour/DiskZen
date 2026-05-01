package com.diskzen.domain.model

import com.diskzen.ui.theme.FileKind
import java.util.Locale

/**
 * 根据文件名后缀粗分类. M1 只支持 6 种常见类型.
 * 全靠拓展名, 不读 magic bytes — 列表性能优先.
 */
object KindResolver {

    private val videoExt = setOf("mp4", "mov", "mkv", "avi", "webm", "flv", "wmv", "m4v", "mpg", "mpeg")
    private val imageExt = setOf("jpg", "jpeg", "png", "gif", "webp", "bmp", "tiff", "psd", "ai", "sketch", "fig", "svg", "heic", "raw")
    private val audioExt = setOf("mp3", "wav", "flac", "aac", "ogg", "m4a", "aiff", "ape", "wma")
    private val archiveExt = setOf("zip", "rar", "7z", "tar", "gz", "tgz", "bz2", "xz", "dmg", "iso", "pkg")

    fun fromName(name: String, isDir: Boolean): FileKind {
        if (isDir) return FileKind.Folder
        val ext = name.substringAfterLast('.', "").lowercase(Locale.US)
        return when (ext) {
            in videoExt -> FileKind.Video
            in imageExt -> FileKind.Image
            in audioExt -> FileKind.Audio
            in archiveExt -> FileKind.Archive
            else -> FileKind.Doc
        }
    }
}
