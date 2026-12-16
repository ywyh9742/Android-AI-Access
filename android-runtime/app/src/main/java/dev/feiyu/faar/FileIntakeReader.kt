package dev.feiyu.faar

import android.content.Context
import android.net.Uri
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.provider.OpenableColumns
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction
import java.util.concurrent.TimeUnit

data class FileIntakeItem(
    val displayName: String,
    val mimeType: String,
    val byteCount: Int,
    val text: String,
    val imageBytes: ByteArray? = null,
    val imageMimeType: String? = null
)

/** Bounded local-only document intake. The caller owns explicit remote-egress consent. */
object FileIntakeReader {
    const val MAX_BYTES = 256 * 1024
    const val MAX_TEXT_CHARS = 12_000
    private const val MAX_DOCUMENT_BYTES = 8 * 1024 * 1024
    private const val MAX_JSON_BYTES = 2 * 1024 * 1024
    private const val MAX_APK_BYTES = 32 * 1024 * 1024
    private const val MAX_NDJSON_BYTES = 256 * 1024
    private const val MAX_PDF_PAGES = 30
    private const val MAX_IMAGE_PIXELS = 20_000_000
    private const val MAX_OCR_DIMENSION = 2048
    private const val MAX_IMAGE_EGRESS_DIMENSION = 1536
    private const val MAX_IMAGE_EGRESS_BYTES = 1024 * 1024

    private val supportedMimeTypes = setOf(
        "text/plain", "text/markdown", "text/x-markdown", "text/csv",
        "text/tab-separated-values", "application/json", "application/xml", "text/xml",
        "text/x-java-source", "text/x-java", "text/x-kotlin", "text/x-smali", "application/x-smali", "application/x-ndjson"
    )

    const val MAX_BATCH_FILES = 5
    const val MAX_BATCH_BYTES = 32 * 1024 * 1024
    const val MAX_BATCH_TEXT_CHARS = 20_000
    const val MAX_BATCH_IMAGE_EGRESS_BYTES = 3 * 1024 * 1024

    internal fun validateBatchBounds(fileCount: Int, totalBytes: Long, totalChars: Int) {
        require(fileCount in 1..MAX_BATCH_FILES) { "一次最多导入 $MAX_BATCH_FILES 个文件。" }
        require(totalBytes in 0L..MAX_BATCH_BYTES.toLong()) { "所选文件合计超过 32 MiB 上限。" }
        require(totalChars in 0..MAX_BATCH_TEXT_CHARS) { "所选文件提取文本合计超过 20,000 字符上限，请分批导入。" }
    }

    internal fun validateImageBatchBounds(totalImageBytes: Int) {
        require(totalImageBytes in 0..MAX_BATCH_IMAGE_EGRESS_BYTES) {
            "图片压缩后合计超过 3 MiB 上限，请分批发送。"
        }
    }

    fun readDocuments(context: Context, uris: List<Uri>, declaredMimeTypes: List<String?> = emptyList()): List<FileIntakeItem> {
        require(uris.isNotEmpty()) { "至少选择一个文件。" }
        validateBatchBounds(uris.size, 0L, 0)
        val items = ArrayList<FileIntakeItem>(uris.size)
        var totalBytes = 0L
        var totalChars = 0
        var totalImageBytes = 0
        uris.forEachIndexed { index, uri ->
            val item = readDocument(context, uri, declaredMimeTypes.getOrNull(index))
            totalBytes += item.byteCount
            totalChars += item.text.length
            totalImageBytes += item.imageBytes?.size ?: 0
            validateBatchBounds(items.size + 1, totalBytes, totalChars)
            validateImageBatchBounds(totalImageBytes)
            items += item
        }
        return items
    }

    fun readDocument(context: Context, uri: Uri, declaredMimeType: String? = null): FileIntakeItem {
        val (name, _) = metadata(context, uri)
        val actual = context.contentResolver.getType(uri)?.substringBefore(';')?.trim()?.lowercase()
        val declared = declaredMimeType?.substringBefore(';')?.trim()?.lowercase()
        val mime = actual?.takeIf { it != "application/octet-stream" } ?: declared ?: actual ?: inferMimeType(name)
        return when {
            mime == "application/vnd.android.package-archive" || name.endsWith(".apk", true) -> readApk(context, uri, name)
            mime == "application/x-ndjson" || name.endsWith(".jsonl", true) -> readChimeraJsonLines(context, uri, name)
            mime == "application/pdf" || name.endsWith(".pdf", true) -> readPdf(context, uri, name)
            mime == "application/json" || name.endsWith(".json", true) -> readJson(context, uri, name)
            mime.startsWith("image/") || name.substringAfterLast('.', "").lowercase() in setOf("jpg", "jpeg", "png", "webp", "bmp") ->
                readImage(context, uri, name, mime)
            else -> readText(context, uri, mime)
        }
    }

    fun readText(context: Context, uri: Uri, declaredMimeType: String? = null): FileIntakeItem {
        val (name, declaredSize) = metadata(context, uri)
        val actual = context.contentResolver.getType(uri)?.substringBefore(';')?.trim()?.lowercase()
        val declared = declaredMimeType?.substringBefore(';')?.trim()?.lowercase()
        val mime = actual?.takeIf { it != "application/octet-stream" } ?: declared ?: actual ?: inferMimeType(name)
        require(mime in supportedMimeTypes) { "暂不支持该文件类型（" + mime + "）。目前支持文本、Java/Kotlin/Smali、APK 静态分析、PDF 和常见图片。" }
        require(declaredSize < 0L || declaredSize <= MAX_BYTES) { "文本文件超过 256 KiB 上限，已拒绝读取。" }
        val bytes = readBounded(context, uri, MAX_BYTES)
        val decoder = Charsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT)
        val text = decoder.decode(ByteBuffer.wrap(bytes)).toString().removePrefix("\uFEFF")
        require('\u0000' !in text) { "文件包含二进制内容，不是受支持的 UTF-8 文本。" }
        require(text.length <= MAX_TEXT_CHARS) { "文本超过 12,000 字符上限，请先拆分文件。" }
        return FileIntakeItem(name, mime, bytes.size, text)
    }

    private fun readJson(context: Context, uri: Uri, name: String): FileIntakeItem {
        val bytes = readBounded(context, uri, MAX_JSON_BYTES)
        val raw = String(bytes, Charsets.UTF_8).removePrefix(String(charArrayOf(0xFEFF.toChar())))
        val summary = BlueSharkEvidenceAnalyzer.summarize(raw)
        val text = summary ?: raw.takeIf { it.length <= MAX_TEXT_CHARS }
            ?: throw IllegalArgumentException("普通 JSON 超过 12,000 字符上限；BlueShark schema v1 evidence bundle 可由本机分析器压缩提取。")
        return FileIntakeItem(name, "application/json", bytes.size, text)
    }
    private fun readChimeraJsonLines(context: Context, uri: Uri, name: String): FileIntakeItem {
        val bytes = readBounded(context, uri, MAX_NDJSON_BYTES)
        val source = String(bytes, Charsets.UTF_8).removePrefix(String(charArrayOf(0xFEFF.toChar())))
        val report = BleProtocolAnalyzer.analyzeChimeraJsonLines(source).toString().take(12_000)
        return FileIntakeItem(name, "application/x-ndjson", bytes.size, report)
    }

    private fun readApk(context: Context, uri: Uri, name: String): FileIntakeItem {
        val bytes = readBounded(context, uri, MAX_APK_BYTES)
        val report = ApkStaticAnalyzer.summarize(bytes)
            ?: throw IllegalArgumentException("APK/Dex 静态分析失败：文件无效、没有 classes.dex 或超过解析边界。")
        return FileIntakeItem(name, "application/vnd.android.package-archive", bytes.size, report)
    }
    private fun readPdf(context: Context, uri: Uri, name: String): FileIntakeItem {
        val bytes = readBounded(context, uri, MAX_DOCUMENT_BYTES)
        PDFBoxResourceLoader.init(context.applicationContext)
        PDDocument.load(bytes).use { document ->
            require(!document.isEncrypted) { "暂不支持加密 PDF，请先在本机解除密码保护。" }
            require(document.numberOfPages in 1..MAX_PDF_PAGES) { "PDF 页数必须在 1 到 30 页之间。" }
            val stripper = PDFTextStripper().apply { sortByPosition = true; startPage = 1; endPage = document.numberOfPages }
            val extracted = stripper.getText(document).trim()
            require(extracted.isNotBlank()) { "PDF 中没有可提取的文本；扫描版 PDF 请转换为图片后导入。" }
            require(extracted.length <= MAX_TEXT_CHARS) { "PDF 提取文本超过 12,000 字符，请拆分文件。" }
            return FileIntakeItem(name, "application/pdf", bytes.size, extracted)
        }
    }

    private fun readImage(context: Context, uri: Uri, name: String, mime: String): FileIntakeItem {
        val bytes = readBounded(context, uri, MAX_DOCUMENT_BYTES)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        require(bounds.outWidth > 0 && bounds.outHeight > 0) { "无法识别图片格式。" }
        require(bounds.outWidth.toLong() * bounds.outHeight.toLong() <= MAX_IMAGE_PIXELS) { "图片分辨率过大，请先缩小图片后重试。" }
        var sample = 1
        while (maxOf(bounds.outWidth / sample, bounds.outHeight / sample) > MAX_OCR_DIMENSION) sample *= 2
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }) ?: throw IllegalArgumentException("图片解码失败。")
        try {
            val extracted = try {
                val recognizer = TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())
                try {
                    Tasks.await(recognizer.process(InputImage.fromBitmap(bitmap, 0)), 15, TimeUnit.SECONDS).text.trim()
                } finally {
                    recognizer.close()
                }
            } catch (interrupted: InterruptedException) {
                Thread.currentThread().interrupt()
                throw interrupted
            } catch (_: Exception) {
                // Vision payload remains useful even when local OCR or model initialization is unavailable.
                ""
            }
            require(extracted.length <= MAX_TEXT_CHARS) { "图片 OCR 结果超过 12,000 字符。" }
            val compressed = compressForModel(bitmap)
            return FileIntakeItem(
                name,
                if (mime.startsWith("image/")) mime else "image/unknown",
                bytes.size,
                extracted,
                compressed,
                "image/jpeg"
            )
        } finally { bitmap.recycle() }
    }

    private fun compressForModel(source: Bitmap): ByteArray {
        val scale = minOf(1f, MAX_IMAGE_EGRESS_DIMENSION.toFloat() / maxOf(source.width, source.height))
        val resized = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                source,
                (source.width * scale).toInt().coerceAtLeast(1),
                (source.height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else source
        try {
            val output = ByteArrayOutputStream()
            for (quality in intArrayOf(82, 74, 66, 58)) {
                output.reset()
                require(resized.compress(Bitmap.CompressFormat.JPEG, quality, output)) { "图片压缩失败。" }
                if (output.size() <= MAX_IMAGE_EGRESS_BYTES) return output.toByteArray()
            }
            throw IllegalArgumentException("图片压缩后仍超过 1 MiB，请先裁剪或缩小图片。")
        } finally {
            if (resized !== source) resized.recycle()
        }
    }

    private fun metadata(context: Context, uri: Uri): Pair<String, Long> {
        var name = "shared-file"
        var size = -1L
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val ni = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val si = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (ni >= 0) name = cursor.getString(ni)?.take(180) ?: name
                if (si >= 0 && !cursor.isNull(si)) size = cursor.getLong(si)
            }
        }
        return name to size
    }

    private fun readBounded(context: Context, uri: Uri, limit: Int): ByteArray {
        val output = ByteArrayOutputStream()
        context.contentResolver.openInputStream(uri)?.use { input ->
            val buffer = ByteArray(8192)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                require(output.size() + count <= limit) { "文件超过 " + (limit / (1024 * 1024)) + " MiB 上限，已停止读取。" }
                output.write(buffer, 0, count)
            }
        } ?: throw IllegalArgumentException("无法打开该文件，可能已被移动或撤销访问权限。")
        return output.toByteArray()
    }

    private fun inferMimeType(name: String): String = when (name.substringAfterLast('.', "").lowercase()) {
        "txt" -> "text/plain"
        "md", "markdown" -> "text/markdown"
        "csv" -> "text/csv"
        "tsv" -> "text/tab-separated-values"
        "json" -> "application/json"
        "jsonl", "ndjson" -> "application/x-ndjson"
        "xml" -> "application/xml"
        "java" -> "text/x-java-source"
        "kt", "kts" -> "text/x-kotlin"
        "smali" -> "text/x-smali"
        "gradle", "properties" -> "text/plain"
        "apk" -> "application/vnd.android.package-archive"
        "pdf" -> "application/pdf"
        "jpg", "jpeg" -> "image/jpeg"
        "png" -> "image/png"
        "webp" -> "image/webp"
        "bmp" -> "image/bmp"
        else -> "application/octet-stream"
    }
}
