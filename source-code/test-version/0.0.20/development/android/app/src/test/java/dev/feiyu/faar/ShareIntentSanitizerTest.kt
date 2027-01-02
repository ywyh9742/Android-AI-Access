package dev.feiyu.faar

import android.content.Intent
import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ShareIntentSanitizerTest {
    private val context get() = RuntimeEnvironment.getApplication()

    @Test
    fun forwardsUserSharedContentButDropsAppControlExtras() {
        val uri = Uri.parse("content://example.provider/shared.txt")
        val incoming = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "shared text")
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra("auto_send", true)
            putExtra("preferred_provider_id", "attacker-provider")
            putExtra("preferred_effort", "maximum")
        }

        val forwarded = ShareIntentSanitizer.buildForwardIntent(context, incoming)
            ?: throw AssertionError("Expected a safe share intent")

        assertEquals(AiChatActivity::class.java.name, forwarded.component?.className)
        assertEquals(Intent.ACTION_SEND, forwarded.action)
        assertEquals("shared text", forwarded.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString())
        assertEquals(uri, forwarded.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java))
        assertFalse(forwarded.hasExtra("auto_send"))
        assertFalse(forwarded.hasExtra("preferred_provider_id"))
        assertFalse(forwarded.hasExtra("preferred_effort"))
        assertTrue(forwarded.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
    }

    @Test
    fun rejectsUnsupportedActionsAndNonContentUris() {
        assertNull(ShareIntentSanitizer.buildForwardIntent(context, Intent(Intent.ACTION_VIEW)))
        val unsafe = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, Uri.parse("file:///sdcard/private.txt"))
        }
        assertNull(ShareIntentSanitizer.buildForwardIntent(context, unsafe))
    }

    @Test
    fun capsMultipleSharedUrisAtOneAboveTheReaderLimit() {
        val uris = ArrayList((0..9).map { Uri.parse("content://example.provider/$it.txt") })
        val incoming = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = "text/plain"
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
        }
        val forwarded = ShareIntentSanitizer.buildForwardIntent(context, incoming)
            ?: throw AssertionError("Expected a safe multiple-share intent")
        val streams = forwarded.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java)
        assertEquals(FileIntakeReader.MAX_BATCH_FILES + 1, streams?.size)
    }
}
