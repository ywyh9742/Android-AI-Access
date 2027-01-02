package dev.feiyu.faar

import android.content.Context
import android.content.Intent
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class AiChatActivityDraftTest {
    private fun resetChatState(context: Context) {
        context.getSharedPreferences("faar_ai_provider_config", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("faar_ai_provider_secrets", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("faar_encrypted_chat_history", Context.MODE_PRIVATE).edit().clear().commit()
    }

    private fun findInput(view: View): EditText? {
        if (view is EditText) return view
        if (view is ViewGroup) {
            for (index in 0 until view.childCount) {
                findInput(view.getChildAt(index))?.let { return it }
            }
        }
        return null
    }

    private fun containsText(view: View, expected: String): Boolean {
        if (view is TextView && view.text?.toString() == expected) return true
        if (view is ViewGroup) {
            for (index in 0 until view.childCount) {
                if (containsText(view.getChildAt(index), expected)) return true
            }
        }
        return false
    }

    @Test
    fun lobbyDraftIsRestoredIntoTheFullChatComposer() {
        val context = RuntimeEnvironment.getApplication()
        resetChatState(context)
        val draft = "请检查当前设备状态"
        val controller = Robolectric.buildActivity(AiChatActivity::class.java)
        controller.get().setIntent(
            Intent(context, AiChatActivity::class.java)
                .putExtra("draft_prompt", draft)
        )
        val activity = controller.setup().get()
        shadowOf(Looper.getMainLooper()).idle()

        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        val input = findInput(root)
        assertNotNull("Full chat must expose its message composer", input)
        assertEquals(draft, input?.text?.toString())
        activity.finish()
    }

    @Test
    fun explicitLobbySendWithoutConfiguredModelKeepsDraftEditable() {
        val context = RuntimeEnvironment.getApplication()
        resetChatState(context)
        val draft = "先检查网络连接"
        val controller = Robolectric.buildActivity(AiChatActivity::class.java)
        controller.get().setIntent(
            Intent(context, AiChatActivity::class.java)
                .putExtra("draft_prompt", draft)
                .putExtra("auto_send", true)
        )
        val activity = controller.setup().get()
        shadowOf(Looper.getMainLooper()).idle()

        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        assertEquals(draft, findInput(root)?.text?.toString())
        assertTrue("Missing model must produce a setup prompt, not a network request",
            containsText(root, "请先配置一个模型。"))
        activity.finish()
    }
}
