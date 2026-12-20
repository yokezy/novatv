package app.nova.tv.core.policy

/**
 * Conservative, read-only policy gate for reversible package disable proposals.
 *
 * This module never executes package operations. A caller must still obtain a fresh,
 * explicit confirmation immediately before execution and verify the target device again.
 */
data class PackageCandidate(
    val packageName: String,
    val isSystemApp: Boolean,
    val isUpdatedSystemApp: Boolean = false,
    val isLauncher: Boolean = false,
    val isInputMethod: Boolean = false,
    val isAccessibilityService: Boolean = false,
    val isDeviceAdmin: Boolean = false,
    val isPermissionController: Boolean = false,
    val isCoreSystemComponent: Boolean = false,
    val isEnabled: Boolean = true,
    val selectedByUser: Boolean = false,
    val deviceIdentityVerified: Boolean = false,
    val baselineCaptured: Boolean = false,
)

enum class PolicyDecision {
    ALLOW_DISABLE_PROPOSAL,
    ALREADY_DISABLED,
    NOT_SELECTED,
    DEVICE_IDENTITY_UNVERIFIED,
    BASELINE_REQUIRED,
    PROTECTED_PACKAGE,
    SYSTEM_PACKAGE,
    SPECIAL_ROLE_PACKAGE,
}

data class PolicyAssessment(
    val packageName: String,
    val decision: PolicyDecision,
    val explanation: String,
) {
    val mayProposeDisable: Boolean
        get() = decision == PolicyDecision.ALLOW_DISABLE_PROPOSAL
}

object PackageSafetyPolicy {
    private val protectedExact = setOf(
        "android",
        "com.android.systemui",
        "com.android.settings",
        "com.android.providers.settings",
        "com.android.providers.media",
        "com.android.providers.downloads",
        "com.android.permissioncontroller",
        "com.google.android.permissioncontroller",
        "com.android.packageinstaller",
        "com.google.android.packageinstaller",
        "com.android.inputmethod.latin",
        "com.google.android.inputmethod.latin",
        "com.google.android.tvlauncher",
        "com.google.android.leanbacklauncher",
        "com.android.tv.settings",
        "com.android.server.telecom",
        "com.android.shell",
    )

    private val protectedPrefixes = listOf(
        "com.android.providers.",
        "com.android.server.",
        "com.android.system.",
        "com.google.android.gms",
        "com.google.android.gsf",
    )

    /**
     * Returns an assessment only. It does not change the package or device.
     * Unknown or incomplete safety information always fails closed.
     */
    fun assess(candidate: PackageCandidate): PolicyAssessment {
        val name = candidate.packageName.trim()
        if (name.isEmpty() || isProtectedName(name) || candidate.isCoreSystemComponent ||
            candidate.isPermissionController
        ) {
            return result(candidate, PolicyDecision.PROTECTED_PACKAGE,
                "Компонент относится к защищённым системным функциям.")
        }

        if (candidate.isSystemApp || candidate.isUpdatedSystemApp) {
            return result(candidate, PolicyDecision.SYSTEM_PACKAGE,
                "Системные приложения NOVA не предлагает отключать.")
        }

        if (candidate.isLauncher || candidate.isInputMethod ||
            candidate.isAccessibilityService || candidate.isDeviceAdmin
        ) {
            return result(candidate, PolicyDecision.SPECIAL_ROLE_PACKAGE,
                "Приложение выполняет специальную роль; отключение заблокировано.")
        }

        if (!candidate.isEnabled) {
            return result(candidate, PolicyDecision.ALREADY_DISABLED,
                "Приложение уже отключено.")
        }

        if (!candidate.selectedByUser) {
            return result(candidate, PolicyDecision.NOT_SELECTED,
                "Нужно явное решение пользователя для этого приложения.")
        }

        if (!candidate.deviceIdentityVerified) {
            return result(candidate, PolicyDecision.DEVICE_IDENTITY_UNVERIFIED,
                "Сначала необходимо проверить личность целевого устройства.")
        }

        if (!candidate.baselineCaptured) {
            return result(candidate, PolicyDecision.BASELINE_REQUIRED,
                "Сначала необходимо сохранить исходное состояние для восстановления.")
        }

        return result(candidate, PolicyDecision.ALLOW_DISABLE_PROPOSAL,
            "Можно показать обратимое отключение в плане; выполнение требует отдельного подтверждения.")
    }

    private fun isProtectedName(packageName: String): Boolean =
        packageName in protectedExact || protectedPrefixes.any(packageName::startsWith)

    private fun result(
        candidate: PackageCandidate,
        decision: PolicyDecision,
        explanation: String,
    ) = PolicyAssessment(candidate.packageName, decision, explanation)
}
