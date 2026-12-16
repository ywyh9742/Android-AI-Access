package dev.feiyu.faar

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction

data class FileIntakeItem(
    val displayName: String,
    val mimeType: String,
    val byteCount: Int,
    val text: String
)

/**
 * Bounded, local-only text intake. This class never uploads content and never
 * executes or renders imported markup. The caller must obtain separate consent
 * before placing the returned text in a remote model request.
 */
object FileIntakeReader {
    const val MAX_BYTES = 256 * 1024
    const val MAX_TEXT_CHARS = 12_000

    private val supportedMimeTypes = setOf(
        "text/plain", "text/markdown", "text/x-markdown", "text/csv",
        "text/tab-separated-values", "application/json", "application/xml", "text/xml"
    )

    fun readText(context: Context, uri: Uri, declaredMimeType: String? = null): FileIntakeItem {
        val resolver = context.contentResolver
        var displayName = "shared-file"
        var declaredSize = -1L
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIndex >= 0) displayName = cursor.getString(nameIndex)?.take(180) ?: displayName
                if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) declaredSize = cursor.getLong(sizeIndex)
            }
        }
        val resolvedMime = resolver.getType(uri)?.substringBefore(';')?.trim()?.lowercase()
        val fallbackMime = declaredMimeType?.substringBefore(';')?.trim()?.lowercase()
        val mimeType = (resolvedMime?.takeIf { it != "application/octet-stream" } ?: fallbackMime ?: resolvedMime ?: inferMimeType(displayName))
        require(mimeType in supportedMimeTypes) {
            "暂不支持该文件类型（$mimeType）。目前可安全导入 TXT、Markdown、CSV、JSON 和 XML。"
        }
        require(declaredSize < 0L || declaredSize <= MAX_BYTES) { "文件超过 256 KiB 上限，已拒绝读取。" }
        val bytes = ByteArrayOutputStream()
        resolver.openInputStream(uri)?.use { input ->
            val buffer = ByteArray(8192)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                require(bytes.size() + count <= MAX_BYTES) { "文件读取超过 256 KiB 上限，已停止。" }
                bytes.write(buffer, 0, count)
            }
        } ?: throw IllegalArgumentException("无法打开该文件，可能已被移动或撤销访问权限。")
        val decoder = Charsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
        val text = decoder.decode(ByteBuffer.wrap(bytes.toByteArray())).toString().removePrefix("\uFEFF")
        require('\u0000' !in text) { "文件包含二进制内容，不是受支持的 UTF-8 文本。" }
        require(text.length <= MAX_TEXT_CHARS) { "文本超过 12,000 字符上限，请先拆分文件。" }
        return FileIntakeItem(displayName, mimeType, bytes.size(), text)
    }

    private fun inferMimeType(name: String): String = when (name.substringAfterLast('.', "").lowercase()) {
        "txt" -> "text/plain"
        "md", "markdown" -> "text/markdown"
        "csv" -> "text/csv"
        "tsv" -> "text/tab-separated-values"
        "json" -> "application/json"
        "xml" -> "application/xml"
        else -> "application/octet-stream"
    }
}