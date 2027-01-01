package dev.feiyu.faar

import android.content.Context
import android.text.Selection
import android.text.Spannable
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class DeviceDiagnosticsUiTest {
    private fun context(): Context = RuntimeEnvironment.getApplication()

    private fun selectableText(view: View): TextView? {
        if (view is TextView && view.isTextSelectable) return view
        if (view is ViewGroup) {
            for (index in 0 until view.childCount) {
                selectableText(view.getChildAt(index))?.let { return it }
            }
        }
        return null
    }

    @Test
    fun reportAndPanelShowOverallRuntimeInsteadOfTreatingScreenCaptureAsTheWholeApp() {
        val context = context()
        DeviceDiagnostics.record(context, "INFO", "DiagnosticsUiTest", "overall-runtime-probe")
        val activity = Robolectric.buildActivity(DeviceDiagnosticsActivity::class.java).setup().get()
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        assertTrue(containsText(root, "应用功能检修"))
        assertTrue(containsText(root, "重新检查全部功能"))
        assertTrue(containsText(root, "运行状态："))
        assertTrue(containsText(root, "原生能力："))
        assertTrue(containsText(root, "屏幕会话："))
        assertTrue(containsText(root, "设备与系统："))
        assertTrue(containsText(root, "权限概览："))
        assertTrue(containsText(root, "CPU 逻辑核心："))
        assertTrue(containsText(root, "应用数据分区："))
        val report = DeviceDiagnostics.report(context)
        assertTrue(report.contains("APPLICATION FUNCTION INSPECTION"))
        assertTrue(report.contains("thinking"))
        assertTrue(report.contains("web_search"))
        assertTrue(report.contains("OVERALL RUNTIME STATUS"))
        assertTrue(report.contains("overallStatus"))
        assertTrue(report.contains("commandBridge"))
        assertTrue(report.contains("aiProvider"))
        activity.finish()
    }

    @Test
    fun periodicRefreshDoesNotReplaceSelectedLogText() {
        val context = context()
        DeviceDiagnostics.record(context, "INFO", "SelectionGuardTest", "stable-entry-before-refresh")
        val activity = Robolectric.buildActivity(DeviceDiagnosticsActivity::class.java).setup().get()
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        val logView = selectableText(root)
        assertNotNull("diagnostic log must support long-press text selection", logView)
        val text = logView!!.text as Spannable
        assertTrue(text.isNotEmpty())
        Selection.setSelection(text, 0, text.length)
        val retainedText = logView.text.toString()

        DeviceDiagnostics.record(context, "INFO", "SelectionGuardTest", "new-entry-must-not-clear-selection")
        val refresh = DeviceDiagnosticsActivity::class.java.getDeclaredMethod(
            "refresh", java.lang.Boolean.TYPE
        ).apply { isAccessible = true }
        refresh.invoke(activity, false)

        assertEquals("periodic refresh must leave the selected log buffer unchanged", retainedText, logView.text.toString())
        val after = logView.text as Spannable
        assertTrue(Selection.getSelectionStart(after) >= 0)
        assertTrue(Selection.getSelectionEnd(after) >= 0)
        activity.finish()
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
}
