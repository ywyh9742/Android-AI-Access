package dev.feiyu.faar

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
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

        ActivityScenario.launch(AiChatActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val content = activity.findViewById<ViewGroup>(android.R.id.content)
                assertTrue("Chat title should be visible", containsText(content, "FAAR 智能助手"))
                assertTrue("Model access entry should be visible", containsText(content, "模型接入"))
                assertTrue("Composer should contain an EditText", containsView(content, EditText::class.java))
                assertTrue("Composer should contain a send Button", containsView(content, Button::class.java))
                assertTrue("Web search toggle should be visible in chat model panel", containsText(content, "联网搜索"))
                assertTrue("Empty-model guidance should be visible", containsText(content, "还没有可用模型"))
            }
        }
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
