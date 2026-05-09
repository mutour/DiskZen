package com.diskzen.domain.preview

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import org.apache.pdfbox.Loader
import org.apache.pdfbox.rendering.ImageType
import org.apache.pdfbox.rendering.PDFRenderer
import org.jetbrains.skia.Image as SkiaImage
import java.nio.file.Files
import java.nio.file.Path
import java.util.Locale

/**
 * 文件预览加载器 — 详情面板调用. 全部 IO 必须在 IO scope 上.
 *
 * - 图片: Skia decode (CMP 内置), 大于 [MAX_IMAGE_BYTES] 拒绝避免一张大图把 -Xmx512m 撑爆.
 * - 文本: 读首 [MAX_TEXT_BYTES] (~16KB) UTF-8 (lenient, 非 UTF-8 字节用 U+FFFD 替换),
 *         显示前 [MAX_TEXT_LINES] 行 (源代码也只看到顶部 ~30 行, 够"判断是不是这个文件").
 * - PDF: PDFBox 把第 0 页 96 DPI 渲染成 BufferedImage, 转 ImageBitmap.
 *        大于 [MAX_PDF_BYTES] 拒绝 (扫描件 PDF 单页几百 MB 时太重).
 */
object PreviewLoader {
    private const val MAX_IMAGE_BYTES = 50L * 1024L * 1024L
    private const val MAX_PDF_BYTES = 100L * 1024L * 1024L
    private const val MAX_TEXT_BYTES = 16_384
    private const val MAX_TEXT_LINES = 30

    private val imageExts = setOf("jpg", "jpeg", "png", "gif", "webp", "bmp")

    private val textExts = setOf(
        "txt", "md", "markdown", "rst",
        "json", "yaml", "yml", "toml", "xml", "ini", "properties", "conf", "cfg", "env",
        "log", "csv", "tsv",
        "kt", "kts", "java", "py", "js", "ts", "tsx", "jsx", "html", "css", "scss", "less",
        "vue", "svelte", "go", "rs", "rb", "php", "swift", "c", "cpp", "h", "hpp", "cc",
        "m", "mm", "sh", "bash", "zsh", "fish", "pl", "lua", "r", "sql", "dockerfile",
        "gradle", "vim", "el", "lisp", "scala", "groovy", "dart", "ex", "exs", "clj", "tex",
    )

    fun classify(path: Path): PreviewKind {
        val name = path.fileName?.toString().orEmpty()
        val ext = name.substringAfterLast('.', "").lowercase(Locale.US)
        return when {
            ext == "pdf" -> PreviewKind.Pdf
            ext in imageExts -> PreviewKind.Image
            ext in textExts -> PreviewKind.Text
            else -> PreviewKind.None
        }
    }

    fun loadImage(path: Path): ImageBitmap? {
        val size = runCatching { Files.size(path) }.getOrDefault(Long.MAX_VALUE)
        if (size > MAX_IMAGE_BYTES) return null
        return runCatching {
            val bytes = Files.readAllBytes(path)
            SkiaImage.makeFromEncoded(bytes).toComposeImageBitmap()
        }.getOrNull()
    }

    fun loadText(path: Path): String? {
        return runCatching {
            val buf = ByteArray(MAX_TEXT_BYTES)
            val n = Files.newInputStream(path).use { it.read(buf) }
            if (n <= 0) return@runCatching ""
            // String(byte[], Charset) 默认 lenient, 非 UTF-8 字节会被 U+FFFD 替换, 不抛.
            val raw = String(buf, 0, n, Charsets.UTF_8)
            raw.lineSequence().take(MAX_TEXT_LINES).joinToString("\n")
        }.getOrNull()
    }

    fun loadPdfFirstPage(path: Path): ImageBitmap? {
        val size = runCatching { Files.size(path) }.getOrDefault(Long.MAX_VALUE)
        if (size > MAX_PDF_BYTES) return null
        return runCatching {
            Loader.loadPDF(path.toFile()).use { doc ->
                if (doc.numberOfPages == 0) return null
                val renderer = PDFRenderer(doc)
                val bi = renderer.renderImageWithDPI(0, 96f, ImageType.RGB)
                bi.toComposeImageBitmap()
            }
        }.getOrNull()
    }
}

enum class PreviewKind { None, Image, Text, Pdf }
