package dev.feiyu.faar

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class MainActivityNavigationUiTest {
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
    fun liveSessionHasOneClearReturnToUnifiedHomeAction() {
        val context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("faar_legal", Context.MODE_PRIVATE).edit()
            .putString("accepted_version", "4.3.0").commit()
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        assertTrue(containsText(root, "实时屏幕会话"))
        assertTrue(containsText(root, "返回新版首页"))
        assertTrue(!containsText(root, "打开 AI 接入中心"))
        assertTrue(!containsText(root, "打开设置"))
        activity.finish()
    }
}
