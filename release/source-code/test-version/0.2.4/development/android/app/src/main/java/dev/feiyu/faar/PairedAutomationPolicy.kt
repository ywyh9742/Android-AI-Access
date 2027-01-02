package dev.feiyu.faar

/**
 * Shared effective gate for paired-client touch control.
 *
 * Local-AI control uses invocation-bound bus approvals and is intentionally
 * separate from this persistent paired-client consent policy.
 */
object PairedAutomationPolicy {
    const val RUNTIME_MASTER_DISABLED = "runtime_master_disabled"
    const val HIGH_PRIVILEGE_REQUIRED = "high_privilege_mode_required"
    const val CONSENT_REQUIRED = "user_consent_required"
    const val ACCESSIBILITY_NOT_ENABLED = "accessibility_not_enabled"

    fun blockReason(
        runtimeMasterEnabled: Boolean,
        highPrivilegeEnabled: Boolean,
        consentEnabled: Boolean,
        accessibilityServiceEnabled: Boolean
    ): String? = when {
        !runtimeMasterEnabled -> RUNTIME_MASTER_DISABLED
        !highPrivilegeEnabled -> HIGH_PRIVILEGE_REQUIRED
        !consentEnabled -> CONSENT_REQUIRED
        !accessibilityServiceEnabled -> ACCESSIBILITY_NOT_ENABLED
        else -> null
    }

    fun isAllowed(
        runtimeMasterEnabled: Boolean,
        highPrivilegeEnabled: Boolean,
        consentEnabled: Boolean,
        accessibilityServiceEnabled: Boolean
    ): Boolean = blockReason(
        runtimeMasterEnabled, highPrivilegeEnabled, consentEnabled, accessibilityServiceEnabled
    ) == null
}
