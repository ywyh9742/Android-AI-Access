package dev.feiyu.faar

import android.app.Activity
import android.content.ClipData
import android.content.ClipDescription
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast

/**
 * Exported share target. It forwards only user-shared text/content URIs to the
 * private chat Activity and never forwards app-control extras such as auto_send.
 */
class ShareToAiActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val forwarded = ShareIntentSanitizer.buildForwardIntent(this, intent)
        if (forwarded == null) {
            Toast.makeText(this, "没有可导入的分享内容。", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        try {
            startActivity(forwarded)
        } catch (_: Exception) {
            Toast.makeText(this, "无法打开 FAAR AI 聊天。", Toast.LENGTH_LONG).show()
        }
        finish()
    }
}

internal object ShareIntentSanitizer {
    fun buildForwardIntent(context: Context, incoming: Intent?): Intent? {
        val source = incoming ?: return null
        val originalAction = source.action
        if (originalAction != Intent.ACTION_SEND && originalAction != Intent.ACTION_SEND_MULTIPLE) return null

        val sharedText = try {
            source.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()
                ?.takeIf { it.length <= FileIntakeReader.MAX_TEXT_CHARS }
        } catch (_: Exception) { null }
        val uris = LinkedHashSet<Uri>()

        if (originalAction == Intent.ACTION_SEND_MULTIPLE) {
            val streams = try {
                if (Build.VERSION.SDK_INT >= 33) {
                    source.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    source.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM)
                }
            } catch (_: Exception) { null }
            streams.orEmpty().forEach { uri ->
                if (uri.scheme == "content" && uris.size < FileIntakeReader.MAX_BATCH_FILES + 1) uris.add(uri)
            }
        } else {
            val stream = try {
                if (Build.VERSION.SDK_INT >= 33) {
                    source.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    source.getParcelableExtra<android.os.Parcelable>(Intent.EXTRA_STREAM) as? Uri
                }
            } catch (_: Exception) { null }
            if (stream?.scheme == "content") uris.add(stream)
        }

        source.clipData?.let { clip ->
            for (index in 0 until minOf(clip.itemCount, FileIntakeReader.MAX_BATCH_FILES + 1)) {
                val uri = clip.getItemAt(index).uri
                if (uri?.scheme == "content" && uris.size < FileIntakeReader.MAX_BATCH_FILES + 1) uris.add(uri)
            }
        }

        if (uris.isEmpty() && sharedText.isNullOrBlank()) return null
        val forwardAction = if (originalAction == Intent.ACTION_SEND_MULTIPLE && uris.isEmpty()) {
            Intent.ACTION_SEND
        } else originalAction
        val mime = source.type?.takeIf { it.length in 1..128 } ?: if (sharedText != null) "text/plain" else "*/*"

        return Intent(context, AiChatActivity::class.java).apply {
            action = forwardAction
            type = mime
            if (sharedText != null) putExtra(Intent.EXTRA_TEXT, sharedText)
            val subject = try { source.getCharSequenceExtra(Intent.EXTRA_SUBJECT)?.toString()?.take(2000) } catch (_: Exception) { null }
            if (!subject.isNullOrBlank()) putExtra(Intent.EXTRA_SUBJECT, subject)

            if (forwardAction == Intent.ACTION_SEND_MULTIPLE && uris.isNotEmpty()) {
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
            } else if (uris.size == 1) {
                putExtra(Intent.EXTRA_STREAM, uris.first())
            }

            if (uris.isNotEmpty()) {
                val description = source.clipData?.description
                    ?: ClipDescription("FAAR shared content", arrayOf(mime))
                val iterator = uris.iterator()
                val safeClip = ClipData(description, ClipData.Item(iterator.next()))
                while (iterator.hasNext()) safeClip.addItem(ClipData.Item(iterator.next()))
                clipData = safeClip
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
    }
}
