package dev.feiyu.faar

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Looper
import android.view.View
import org.robolectric.Shadows
import org.robolectric.shadows.ShadowAlertDialog
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Switch
import android.widget.Spinner
import android.widget.TextView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class ControlCenterNavigationUiTest {
    private fun context(): Context = RuntimeEnvironment.getApplication()

    private fun launch(page: String? = null): FaarControlCenterActivity {
        val context = context()
        context.getSharedPreferences("faar_legal", Context.MODE_PRIVATE).edit()
            .putString("accepted_version", "4.3.0").commit()
        context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE).edit()
            .putBoolean("runtime_master_enabled", false)
            .putBoolean("high_privilege_mode", false)
            .commit()
        val intent = Intent(context, FaarControlCenterActivity::class.java).apply {
            if (page != null) putExtra("page", page)
        }
        return Robolectric.buildActivity(FaarControlCenterActivity::class.java, intent).setup().get()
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

    private fun containsTextContaining(view: View, expected: String): Boolean {
        if (view is TextView && view.text?.toString()?.contains(expected) == true) return true
        if (view is ViewGroup) {
            for (index in 0 until view.childCount) {
                if (containsTextContaining(view.getChildAt(index), expected)) return true
            }
        }
        return false
    }

    private fun editTexts(view: View): List<EditText> {
        if (view !is ViewGroup) return if (view is EditText) listOf(view) else emptyList()
        return buildList {
            for (index in 0 until view.childCount) addAll(editTexts(view.getChildAt(index)))
        }
    }

    private fun switches(view: View): List<Switch> {
        if (view !is ViewGroup) return if (view is Switch) listOf(view) else emptyList()
        return buildList {
            for (index in 0 until view.childCount) addAll(switches(view.getChildAt(index)))
        }
    }

    private fun dp(value: Int): Int = (value * context().resources.displayMetrics.density).toInt()

    private fun findViewByTextView(root: View, expected: String): TextView? {
        if (root is TextView && root.text?.toString() == expected) return root
        if (root is ViewGroup) {
            for (index in 0 until root.childCount) {
                findViewByTextView(root.getChildAt(index), expected)?.let { return it }
            }
        }
        return null
    }

    @Test
    fun defaultLaunchShowsDirectHallChatComposerWithoutMultiAiPanel() {
        val activity = launch()
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        assertTrue(containsText(root, "运行状态"))
        assertTrue(containsText(root, "AI 聊天"))
        assertTrue(containsText(root, "发送"))
        assertFalse(containsText(root, "完整聊天"))
        assertTrue(containsText(root, "当前模型"))
        assertTrue(containsText(root, "思考强度"))
        assertTrue(containsText(root, "配置模型") || containsText(root, "管理模型"))
        assertEquals(1, editTexts(root).size)
        assertFalse(containsText(root, "多 AI 协作实验"))
        assertEquals(2, switches(root).size)
        assertTrue("Hall web-search label is visible", containsText(root, "联网搜索"))
        val webSearch = switches(root).single { it.contentDescription?.toString() == "联网搜索开关" }
        assertFalse("Hall web-search toggle defaults to off", webSearch.isChecked)
        assertTrue("Hall web-search toggle remains visible and clickable", webSearch.visibility == View.VISIBLE && webSearch.isClickable)
        assertFalse(containsText(root, "运行总开关"))
        assertFalse(containsText(root, "应用进程"))
        assertTrue(containsText(root, "本机命令桥"))
        assertTrue(containsText(root, "原生语音引擎"))
        assertTrue(containsText(root, "蓝牙 BLE"))
        assertTrue(containsText(root, "运行记录"))
        activity.finish()
    }

    @Test
    fun resumedControlCenterRebuildsDetachedSettingsHierarchy() {
        val context = context()
        context.getSharedPreferences("faar_legal", Context.MODE_PRIVATE).edit()
            .putString("accepted_version", "4.3.0").commit()
        context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE).edit()
            .putBoolean("runtime_master_enabled", false)
            .putBoolean("high_privilege_mode", false)
            .commit()
        val intent = Intent(context, FaarControlCenterActivity::class.java).putExtra("page", "settings")
        val controller = Robolectric.buildActivity(FaarControlCenterActivity::class.java, intent)
        val activity = controller.setup().get()
        activity.setContentView(TextView(activity).apply { text = "temporary external view" })
        // Exercise the public lifecycle transition instead of calling protected onResume().
        controller.pause().resume()
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        assertTrue(containsText(root, "显示与体验"))
        assertTrue(containsText(root, "沉浸式全屏"))
        activity.finish()
    }

    @Test
    fun externalSettingsReturnRestoresCurrentSettingsSubpanel() {
        val pages = listOf(
            "settings" to "显示与体验",
            "permissions" to "设备授权",
            "ai_permissions" to "AI 权限"
        )
        pages.forEach { (page, expected) ->
            val context = context()
            context.getSharedPreferences("faar_legal", Context.MODE_PRIVATE).edit()
                .putString("accepted_version", "4.3.0").commit()
            val controller = Robolectric.buildActivity(
                FaarControlCenterActivity::class.java,
                Intent(context, FaarControlCenterActivity::class.java).putExtra("page", page)
            )
            val activity = controller.setup().get()
            activity.setContentView(TextView(activity).apply { text = "temporary external settings view" })
            controller.pause().resume()
            assertTrue("$page should restore its UI after external panel return",
                containsText(activity.findViewById(android.R.id.content), expected))
            activity.finish()
        }
    }

    @Test
    fun chatPageShowsOnlyOrdinaryChatWithoutMultiAiLabEntry() {
        val activity = launch("chat")
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        assertTrue(containsText(root, "AI 聊天"))
        assertFalse(containsText(root, "多 AI 协作实验"))
        activity.finish()
    }

    @Test
    fun nativePageExplainsPausedStateWithoutStartingNativeAdaptersWhenMasterIsOff() {
        val activity = launch("native")
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        assertFalse(containsText(root, "原生数据状态"))
        assertTrue(containsTextContaining(root, "运行总开关尚未开启，设备数据读取与原生能力暂停；Android 已授予的系统权限仍会保留。"))
        assertFalse(containsText(root, "可配置项状态"))
        assertFalse(containsText(root, "AI 权限状态"))
        assertFalse(containsText(root, "无障碍服务"))
        assertFalse(containsText(root, "屏幕采集与识别"))
        assertFalse(containsText(root, "蓝牙 BLE 设备与 GATT 数据"))
        assertFalse(containsText(root, "AI 高权限模式"))
        assertFalse(containsText(root, "设备状态"))
        assertEquals(0, switches(root).size)
        activity.finish()
    }

    @Test
    fun aiAuthorizationAndFullscreenSwitchesRemainVisibleAndAccessible() {
        val permissions = launch("ai_permissions")
        val permissionSwitches = switches(permissions.findViewById(android.R.id.content))
        assertEquals(9, permissionSwitches.size)
        assertEquals(9, permissionSwitches.map { it.contentDescription.toString() }.toSet().size)
        assertTrue(permissionSwitches.all {
            it.visibility == View.VISIBLE && it.isEnabled && it.isClickable && it.isFocusable &&
                it.contentDescription.toString().endsWith("开关") &&
                it.minimumWidth >= dp(88) && it.minimumHeight >= dp(52)
        })
        permissions.finish()

        val settings = launch("settings")
        val fullscreenButton = findViewByTextView(settings.findViewById(android.R.id.content), "开启")
            ?: throw AssertionError("Fullscreen state button should be visible")
        assertTrue(fullscreenButton.contentDescription.toString().startsWith("沉浸式全屏，当前"))
        assertTrue(fullscreenButton.isClickable && fullscreenButton.isFocusable)
        assertTrue(fullscreenButton.layoutParams.width >= dp(92))
        assertTrue(fullscreenButton.layoutParams.height >= dp(42))
        settings.finish()
    }

    @Test
    fun settingsExposeOneCompactApplicationInspectionEntry() {
        val activity = launch("settings")
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        assertTrue(containsText(root, "应用检修"))
        assertTrue(containsTextContaining(root, "全面检查 AI、思考参数、联网搜索"))
        assertFalse(containsText(root, "设备诊断"))
        activity.finish()
    }

    @Test
    fun appInfoEntryOpensAndroidSystemApplicationDetails() {
        val activity = launch("settings")
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        findClickableParent(root, "应用信息")?.performClick()
            ?: throw AssertionError("App info settings card is not clickable")
        val launched = Shadows.shadowOf(activity).nextStartedActivity
        assertEquals(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, launched.action)
        assertEquals("package:" + activity.packageName, launched.data.toString())
        activity.finish()
    }

    @Test
    fun lobbyShowsConfiguredModelAndKeepsUnsupportedEffortControlsDisabled() {
        context().getSharedPreferences("faar_ai_provider_config", Context.MODE_PRIVATE).edit()
            .putString("custom_base", "http://127.0.0.1:11434/v1")
            .putString("custom_models", AiModelSelectionStore.encode(listOf("qwen3.5-plus")))
            .putString("custom_model", "qwen3.5-plus")
            .commit()
        val activity = launch()
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        val spinners = mutableListOf<Spinner>()
        fun collect(view: View) {
            if (view is Spinner) spinners.add(view)
            if (view is ViewGroup) for (index in 0 until view.childCount) collect(view.getChildAt(index))
        }
        collect(root)
        assertEquals(2, spinners.size)
        assertTrue(spinners[0].selectedItem.toString().contains("qwen3.5-plus"))
        assertEquals("当前模型不支持调节", spinners[1].selectedItem.toString())
        assertFalse(containsText(root, "完整聊天"))
        activity.finish()
    }

    @Test
    fun settingsLegalAndDiagnosticsEntriesLaunchTheirActivitiesAndFeedbackStaysInPlace() {
        val legal = launch("settings")
        val legalRoot = legal.findViewById<ViewGroup>(android.R.id.content)
        findClickableParent(legalRoot, "用户协议与隐私")?.performClick()
            ?: throw AssertionError("Legal settings card is not clickable")
        assertEquals(FaarLegalActivity::class.java.name,
            Shadows.shadowOf(legal).nextStartedActivity.component?.className)
        legal.finish()

        val feedback = launch("settings")
        val feedbackRoot = feedback.findViewById<ViewGroup>(android.R.id.content)
        findClickableParent(feedbackRoot, "反馈与问题报告")?.performClick()
            ?: throw AssertionError("Feedback settings card is not clickable")
        assertTrue(ShadowAlertDialog.getLatestAlertDialog().isShowing)
        ShadowAlertDialog.getLatestAlertDialog().dismiss()
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertTrue(containsText(feedback.findViewById(android.R.id.content), "反馈与问题报告"))
        feedback.finish()

        val diagnostics = launch("settings")
        val diagnosticsRoot = diagnostics.findViewById<ViewGroup>(android.R.id.content)
        findClickableParent(diagnosticsRoot, "应用检修")?.performClick()
            ?: throw AssertionError("Application inspection settings card is not clickable")
        assertEquals(DeviceDiagnosticsActivity::class.java.name,
            Shadows.shadowOf(diagnostics).nextStartedActivity.component?.className)
        diagnostics.finish()
    }

    @Test
    fun masterSwitchUsesClearlyDistinctOnAndOffColorsAcrossAllEightThemes() {
        val prefs = context().getSharedPreferences("faar_settings", Context.MODE_PRIVATE)
        FaarAppearance.styles.forEach { style ->
            prefs.edit().putString("ui_style", style.id).putString("appearance", "dark").commit()
            val activity = launch("home")
            val master = switches(activity.findViewById(android.R.id.content)).single {
                it.contentDescription?.toString() == "FAAR 运行总开关"
            }
            val track = master.trackTintList
                ?: throw AssertionError("master switch track tint must exist for ${style.id}")
            val checked = track.getColorForState(intArrayOf(android.R.attr.state_checked), 0)
            val unchecked = track.getColorForState(intArrayOf(), 0)
            assertTrue("master switch on/off colors must differ for ${style.id}", checked != unchecked)
            activity.finish()
        }
    }

    @Test
    fun screenSessionHasOneCanonicalEntryAndSettingsHaveNoMorePermissionsPage() {
        val settings = launch("settings")
        val settingsRoot = settings.findViewById<ViewGroup>(android.R.id.content)
        assertFalse(containsText(settingsRoot, "更多权限"))
        settings.finish()

        val permissions = launch("permissions")
        val permissionRoot = permissions.findViewById<ViewGroup>(android.R.id.content)
        assertFalse(containsText(permissionRoot, "屏幕采集单次授权"))
        permissions.finish()
    }
    @Test
    fun screenSessionStaysInsideControlCenterAndExplainsAllPrerequisites() {
        val activity = launch("screen")
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        assertTrue(containsText(root, "屏幕识别"))
        assertTrue(containsText(root, "授权并启动屏幕采集"))
        assertTrue(containsTextContaining(root, "等待实时预览出现后，识别按钮才可用"))
        assertTrue(containsTextContaining(root, "无障碍服务不是文字识别的前置条件"))
        assertTrue(containsText(root, "本机识别屏幕文字"))
        activity.finish()
    }

    @Test
    fun screenSessionPageExplainsMasterPrerequisiteWhenMasterSwitchIsOff() {
        val activity = launch("screen")
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        assertTrue(containsText(root, "授权并启动屏幕采集"))
        assertTrue(containsText(root, "前往大厅开启运行总开关"))
        activity.finish()
    }

    private fun findClickableParent(root: View, expected: String): View? {
        if (root is TextView && root.text?.toString() == expected) {
            var parent = root.parent
            while (parent is View) {
                if (parent.isClickable) return parent
                parent = parent.parent
            }
        }
        if (root is ViewGroup) {
            for (index in 0 until root.childCount) {
                findClickableParent(root.getChildAt(index), expected)?.let { return it }
            }
        }
        return null
    }

    @Test
    fun cancellingFeedbackDialogRestoresSettingsAndCanBeOpenedAgain() {
        val activity = launch("settings")
        val openDialog = FaarControlCenterActivity::class.java.getDeclaredMethod("feedbackDialog").apply {
            isAccessible = true
        }
        openDialog.invoke(activity)
        val first = ShadowAlertDialog.getLatestAlertDialog()
        assertTrue(first.isShowing)
        first.getButton(android.app.AlertDialog.BUTTON_NEGATIVE).performClick()
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        assertTrue(containsText(root, "反馈与问题报告"))
        openDialog.invoke(activity)
        val second = ShadowAlertDialog.getLatestAlertDialog()
        assertTrue("feedback dialog must remain reusable after Cancel", second.isShowing)
        second.dismiss()
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertTrue(containsText(activity.findViewById(android.R.id.content), "反馈与问题报告"))
        activity.finish()
    }

    @Test
    fun returningFromFeedbackShareRebuildsTheSettingsPage() {
        val activity = launch("settings")
        activity.setContentView(TextView(activity).apply { text = "temporary share-return surface" })
        val callback = FaarControlCenterActivity::class.java.getDeclaredMethod(
            "onActivityResult", Integer.TYPE, Integer.TYPE, Intent::class.java
        )
        callback.isAccessible = true
        callback.invoke(activity, 7102, Activity.RESULT_CANCELED, null)
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        assertTrue(containsText(root, "显示与体验"))
        assertTrue(containsText(root, "沉浸式全屏"))
        activity.finish()
    }

    @Test
    fun legacyScreenCaptureEntryDoesNotFinishWhenMasterSwitchIsOff() {
        val context = context()
        context.getSharedPreferences("faar_legal", Context.MODE_PRIVATE).edit()
            .putString("accepted_version", "4.3.0").commit()
        context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE).edit()
            .putBoolean("runtime_master_enabled", false).commit()
        val intent = Intent(context, MainActivity::class.java).putExtra("open_screen_capture", true)
        val activity = Robolectric.buildActivity(MainActivity::class.java, intent).setup().get()
        assertFalse(activity.isFinishing)
        activity.finish()
    }

    @Test
    fun aiConnectionCenterShowsOneUnifiedProviderAndModelManagementPanel() {
        val context = context()
        context.getSharedPreferences("faar_legal", Context.MODE_PRIVATE).edit()
            .putString("accepted_version", "4.3.0").commit()
        val activity = Robolectric.buildActivity(
            MainActivity::class.java,
            Intent(context, MainActivity::class.java).putExtra("open_ai_center", true)
        ).setup().get()
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        assertTrue(containsText(root, "AI 接入管理"))
        assertTrue(containsText(root, "全部 AI 服务商与模型"))
        assertTrue(containsText(root, "DeepSeek"))
        assertTrue(containsText(root, "自定义接入"))
        assertTrue(containsText(root, "当前默认模型"))
        activity.finish()
    }

    @Test
    fun standaloneAiChatKeepsModelAndThinkingControlsOutsideTheHall() {
        val activity = Robolectric.buildActivity(AiChatActivity::class.java).setup().get()
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        assertTrue(containsText(root, "当前模型"))
        assertTrue(containsText(root, "思考强度"))
        assertTrue(containsText(root, "↑"))
        activity.finish()
    }

    @Test
    fun multiAiCollaborationLoadsAsASeparateWorkspace() {
        val activity = Robolectric.buildActivity(CollaborationActivity::class.java).setup().get()
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        assertTrue(containsText(root, "模型交叉验证"))
        activity.finish()
    }

}
