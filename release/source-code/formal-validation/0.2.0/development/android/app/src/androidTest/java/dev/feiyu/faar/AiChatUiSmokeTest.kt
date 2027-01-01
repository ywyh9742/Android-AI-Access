package dev.feiyu.faar

import android.content.Context
import android.graphics.Rect
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AiChatUiSmokeTest {
    @Test
    fun conversationWorkspaceRendersOnAndroid() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("faar_ai_provider_config", Context.MODE_PRIVATE)
            .edit().clear().commit()
        val chatPreferences = context.getSharedPreferences("faar_ai_chat_preferences", Context.MODE_PRIVATE)
        chatPreferences.edit().clear().commit()

        ActivityScenario.launch(AiChatActivity::class.java).use { scenario ->
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            scenario.onActivity { activity ->
                val content = activity.findViewById<ViewGroup>(android.R.id.content)
                assertTrue("Chat title should be visible", containsText(content, "FAAR 智能助手"))
                assertTrue("Model access entry should be visible", containsText(content, "模型接入"))
                assertTrue("Composer should contain an EditText", containsView(content, EditText::class.java))
                assertTrue("Composer should contain a send Button", containsView(content, Button::class.java))
                assertTrue("Web search toggle label should be visible", containsText(content, "联网搜索"))
                val searchSwitch = findSwitch(content, "联网搜索开关")
                    ?: throw AssertionError("Web search must be an actual Android Switch")
                assertVisibleInViewport(searchSwitch, "Chat web-search switch")
                assertFalse("Web search must default to off", searchSwitch.isChecked)
                searchSwitch.performClick()
                assertTrue("Web search switch must respond to user input", searchSwitch.isChecked)
                assertTrue("Web search preference must persist", chatPreferences.getBoolean("web_search_enabled", false))
                assertTrue("Empty-model guidance should be visible", containsText(content, "还没有可用模型"))
            }
        }
    }

    @Test
    fun hallQuickChatExposesAndPersistsTheSameWebSearchToggle() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("faar_ai_provider_config", Context.MODE_PRIVATE)
            .edit().clear().commit()
        val chatPreferences = context.getSharedPreferences("faar_ai_chat_preferences", Context.MODE_PRIVATE)
        chatPreferences.edit().clear().commit()
        context.getSharedPreferences("faar_legal", Context.MODE_PRIVATE)
            .edit().putString("accepted_version", "4.3.0").commit()

        ActivityScenario.launch(FaarControlCenterActivity::class.java).use { scenario ->
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            scenario.onActivity { activity ->
                val content = activity.findViewById<ViewGroup>(android.R.id.content)
                val scroll = findFirstView(content, ScrollView::class.java) as? ScrollView
                    ?: throw AssertionError("Hall content must be scrollable")
                scroll.fullScroll(View.FOCUS_DOWN)
            }
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            scenario.onActivity { activity ->
                val content = activity.findViewById<ViewGroup>(android.R.id.content)
                assertTrue("Hall quick-chat section should be visible", containsText(content, "AI 聊天"))
                val searchSwitch = findSwitch(content, "联网搜索")
                    ?: throw AssertionError("Hall quick chat must expose the web-search Switch")
                assertVisibleInViewport(searchSwitch, "Hall web-search switch")
                assertFalse("Hall web search must default to off", searchSwitch.isChecked)
                searchSwitch.performClick()
                assertTrue("Hall switch must respond to user input", searchSwitch.isChecked)
                assertTrue("Hall switch must persist the shared preference",
                    chatPreferences.getBoolean("web_search_enabled", false))
            }
        }

        ActivityScenario.launch(AiChatActivity::class.java).use { scenario ->
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            scenario.onActivity { activity ->
                val content = activity.findViewById<ViewGroup>(android.R.id.content)
                val searchSwitch = findSwitch(content, "联网搜索")
                    ?: throw AssertionError("Conversation workspace must expose the shared web-search Switch")
                assertTrue("Chat page must reflect the Hall preference", searchSwitch.isChecked)
            }
        }
    }

    private fun assertVisibleInViewport(view: View, description: String) {
        assertTrue("$description must be attached and shown", view.isShown && view.alpha > 0f)
        assertTrue("$description must have laid-out dimensions", view.width > 0 && view.height > 0)
        val visible = Rect()
        assertTrue("$description must intersect the actual visible viewport", view.getGlobalVisibleRect(visible))
        val minimumHeight = (40f * view.resources.displayMetrics.density).toInt()
        assertTrue("$description is clipped: visible height=${visible.height()}px", visible.height() >= minimumHeight)
        assertTrue("$description is clipped: visible width=${visible.width()}px", visible.width() >= (100f * view.resources.displayMetrics.density).toInt())
    }

    private fun findSwitch(view: View, expectedText: String): Switch? {
        if (view is Switch && (view.contentDescription?.toString()?.contains(expectedText) == true ||
            view.text?.toString()?.contains(expectedText) == true)) return view
        if (view is ViewGroup) {
            for (index in 0 until view.childCount) {
                findSwitch(view.getChildAt(index), expectedText)?.let { return it }
            }
        }
        return null
    }

    private fun findFirstView(view: View, target: Class<out View>): View? {
        if (target.isInstance(view)) return view
        if (view is ViewGroup) {
            for (index in 0 until view.childCount) {
                findFirstView(view.getChildAt(index), target)?.let { return it }
            }
        }
        return null
    }

    private fun containsText(view: View, expected: String): Boolean {
        if (view is TextView && view.text?.toString()?.contains(expected) == true) return true
        if (view is ViewGroup) {
            for (index in 0 until view.childCount) {
                if (containsText(view.getChildAt(index), expected)) return true
            }
        }
        return false
    }

    private fun containsView(view: View, target: Class<out View>): Boolean {
        if (target.isInstance(view)) return true
        if (view is ViewGroup) {
            for (index in 0 until view.childCount) {
                if (containsView(view.getChildAt(index), target)) return true
            }
        }
        return false
    }
}
