package dev.feiyu.faar

import android.content.Context
import android.content.Intent
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.EditText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class FaarHomeActivityUiTest {
    private fun launch(page: String): FaarHomeActivity {
        val context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("faar_legal", Context.MODE_PRIVATE).edit()
            .putString("accepted_version", "4.3.0").commit()
        context.getSharedPreferences("faar_settings", Context.MODE_PRIVATE).edit()
            .clear().commit()
        val controller = Robolectric.buildActivity(FaarHomeActivity::class.java)
        controller.get().setIntent(Intent(context, FaarHomeActivity::class.java).putExtra("page", page))
        return controller.setup().get()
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

    private fun findTextView(view: View, expected: String): TextView? {
        if (view is TextView && view.text?.toString() == expected) return view
        if (view is ViewGroup) {
            for (index in 0 until view.childCount) {
                findTextView(view.getChildAt(index), expected)?.let { return it }
            }
        }
        return null
    }

    private fun findEditText(view: View, expectedHint: String): EditText? {
        if (view is EditText && view.hint?.toString() == expectedHint) return view
        if (view is ViewGroup) {
            for (index in 0 until view.childCount) {
                findEditText(view.getChildAt(index), expectedHint)?.let { return it }
            }
        }
        return null
    }

    private fun clickableAncestor(view: View): View? {
        var current: View? = view
        while (current != null) {
            if (current.isClickable) return current
            current = current.parent as? View
        }
        return null
    }

    private fun containsDescription(view: View, expected: String): Boolean {
        if (view.contentDescription?.toString() == expected) return true
        if (view is ViewGroup) {
            for (index in 0 until view.childCount) {
                if (containsDescription(view.getChildAt(index), expected)) return true
            }
        }
        return false
    }

    @Test
    fun launcherResolvesToTheSingleUnifiedHomeActivity() {
        val context = RuntimeEnvironment.getApplication()
        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        assertTrue("The app must expose a launcher intent", launchIntent != null)
        assertEquals(FaarHomeActivity::class.java.name, launchIntent?.component?.className)
    }

    @Test
    fun primaryNavigationHasFiveStableDestinationsAndKeepsSecondaryWorkspacesReachable() {
        val activity = launch("home")
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        listOf("大厅", "原生", "接入", "聊天", "设置").forEach {
            assertTrue("Missing primary destination: $it", containsText(root, it))
        }
        assertTrue("Legacy duplicate home tab should not remain", !containsText(root, "首页"))
        assertTrue("Legacy connection tab should not remain", !containsText(root, "连接"))
        assertTrue("Lobby collaboration workspace must remain reachable", containsText(root, "多 AI 协作"))
        activity.finish()
    }

    @Test
    fun homeShowsCompactRuntimeMasterControlAndGuidedEnableAction() {
        val activity = launch("home")
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        assertTrue(containsText(root, "FAAR 运行总开关"))
        assertTrue(containsText(root, "启用 FAAR 运行总开关"))
        assertTrue(containsDescription(root, "FAAR 运行总开关"))
        activity.finish()
    }

    @Test
    fun lobbyRestoresInlineChatComposerAndOffersModelSetup() {
        val activity = launch("home")
        var root = activity.findViewById<ViewGroup>(android.R.id.content)
        assertTrue(containsText(root, "AI 聊天"))
        assertTrue(containsText(root, "发送"))
        val configure = findTextView(root, "配置模型")
        assertTrue("Unconfigured lobby must offer a model setup route", configure != null)
        clickableAncestor(configure!!)?.performClick()
        root = activity.findViewById(android.R.id.content)
        assertTrue("Model setup should open the existing Access workspace", containsText(root, "AI 模型与服务"))
        activity.finish()
    }

    @Test
    fun lobbySendHandsOffDraftWithoutAutoSendingWhenNoModelIsConfigured() {
        val activity = launch("home")
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        val draft = findEditText(root, "输入消息…")
        assertTrue("Lobby composer input must be available", draft != null)
        draft!!.setText("保留这条大厅草稿")
        val send = findTextView(root, "发送")
        assertTrue("Lobby composer send action must be available", send != null)
        clickableAncestor(send!!)?.performClick()

        val intent = shadowOf(activity).nextStartedActivity
        assertEquals(AiChatActivity::class.java.name, intent?.component?.className)
        assertEquals("保留这条大厅草稿", intent?.getStringExtra("draft_prompt"))
        assertTrue("No model is configured in this test; the draft must not be sent automatically",
            !intent!!.getBooleanExtra("auto_send", true))
        activity.finish()
    }

    @Test
    fun chatDestinationOpensTheExistingFullChatActivity() {
        val activity = launch("home")
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        val chatTab = findTextView(root, "聊天")
        assertTrue("Chat destination must exist", chatTab != null)
        val chatTarget = clickableAncestor(chatTab!!)
        assertTrue("Chat destination container must be clickable", chatTarget != null)
        chatTarget!!.performClick()
        assertEquals(
            AiChatActivity::class.java.name,
            shadowOf(activity).nextStartedActivity?.component?.className
        )
        activity.finish()
    }

    @Test
    fun nativeWorkspaceExposesScreenSessionAccessibilityAndBleExplorer() {
        val activity = launch("native")
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        assertTrue(containsText(root, "原生能力中心"))
        assertTrue(containsText(root, "实时屏幕会话"))
        assertTrue(containsText(root, "本机接口与配对状态"))
        assertTrue(containsText(root, "BLE 探索器"))
        assertTrue(containsText(root, "无障碍服务"))
        activity.finish()
    }

    @Test
    fun nativeScreenSessionEntryOpensExistingMainActivity() {
        val activity = launch("native")
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        val label = findTextView(root, "实时屏幕会话")
        assertTrue("Screen session entry must exist", label != null)
        val target = clickableAncestor(label!!)
        assertTrue("Screen session card must be clickable", target != null)
        target!!.performClick()
        assertEquals(
            MainActivity::class.java.name,
            shadowOf(activity).nextStartedActivity?.component?.className
        )
        activity.finish()
    }

    @Test
    fun nativeBleExplorerEntryOpensExistingBleActivity() {
        val activity = launch("native")
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        val label = findTextView(root, "BLE 探索器")
        assertTrue("BLE Explorer entry must exist", label != null)
        val target = clickableAncestor(label!!)
        assertTrue("BLE Explorer card must be clickable", target != null)
        target!!.performClick()
        assertEquals(
            BleExplorerActivity::class.java.name,
            shadowOf(activity).nextStartedActivity?.component?.className
        )
        activity.finish()
    }

    @Test
    fun settingsWorkspaceExposesPermissionsMcpAndAuditWorkspaces() {
        val activity = launch("settings")
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        assertTrue(containsText(root, "权限与授权"))
        assertTrue(containsText(root, "MCP 外部工具"))
        assertTrue(containsText(root, "AI 活动记录"))
        activity.finish()
    }

    @Test
    fun aiWorkspaceShowsFullChatEntryAndConfiguredModelStatus() {
        val activity = launch("ai")
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        assertTrue(containsText(root, "打开完整 AI 聊天"))
        assertTrue(containsText(root, "AI 能力目录"))
        assertTrue(containsText(root, "当前模型"))
        activity.finish()
    }

    @Test
    fun permissionsCenterExposesActionableBluetoothAndNotificationGrants() {
        val activity = launch("permissions")
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        assertTrue(containsText(root, "蓝牙扫描与连接权限"))
        assertTrue(containsText(root, "授予蓝牙扫描与连接权限"))
        assertTrue(containsText(root, "通知权限"))
        assertTrue(containsText(root, "授予通知权限"))
        assertTrue(containsText(root, "无障碍设置"))
        assertTrue(containsText(root, "屏幕采集授权"))
        activity.finish()
    }

    @Test
    fun collaborationRouteReturnsToHomeWithoutAutoRelaunching() {
        val context = RuntimeEnvironment.getApplication()
        context.getSharedPreferences("faar_legal", Context.MODE_PRIVATE).edit()
            .putString("accepted_version", "4.3.0").commit()
        val controller = Robolectric.buildActivity(FaarHomeActivity::class.java)
        controller.get().setIntent(Intent(context, FaarHomeActivity::class.java).putExtra("page", "collaboration"))
        val activity = controller.setup().get()
        controller.resume()
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        assertTrue(containsText(root, "打开多 AI 协作工作区"))
        assertEquals(FaarHomeActivity::class.java, activity.javaClass)
        activity.finish()
    }

    @Test
    fun settingsDisplaysTheBuiltApplicationVersion() {
        val activity = launch("settings")
        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        assertTrue(containsText(root, "Android AI Access · ${BuildConfig.VERSION_NAME}"))
        activity.finish()
    }
}
