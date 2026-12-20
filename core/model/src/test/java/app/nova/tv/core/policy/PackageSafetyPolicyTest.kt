package app.nova.tv.core.policy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PackageSafetyPolicyTest {
    private fun safeCandidate() = PackageCandidate(
        packageName = "com.example.streaming",
        isSystemApp = false,
        selectedByUser = true,
        deviceIdentityVerified = true,
        baselineCaptured = true,
    )

    @Test
    fun allowsOnlyAUserSelectedVerifiedAppWithBaseline() {
        val result = PackageSafetyPolicy.assess(safeCandidate())
        assertEquals(PolicyDecision.ALLOW_DISABLE_PROPOSAL, result.decision)
        assertTrue(result.mayProposeDisable)
    }

    @Test
    fun blocksSystemPackagesEvenWhenSelected() {
        val result = PackageSafetyPolicy.assess(
            safeCandidate().copy(packageName = "com.android.systemui", isSystemApp = true)
        )
        assertEquals(PolicyDecision.PROTECTED_PACKAGE, result.decision)
        assertFalse(result.mayProposeDisable)
    }

    @Test
    fun blocksAllSystemApps() {
        val result = PackageSafetyPolicy.assess(safeCandidate().copy(isSystemApp = true))
        assertEquals(PolicyDecision.SYSTEM_PACKAGE, result.decision)
    }

    @Test
    fun requiresVerifiedDeviceIdentity() {
        val result = PackageSafetyPolicy.assess(
            safeCandidate().copy(deviceIdentityVerified = false)
        )
        assertEquals(PolicyDecision.DEVICE_IDENTITY_UNVERIFIED, result.decision)
    }

    @Test
    fun requiresRestoreBaseline() {
        val result = PackageSafetyPolicy.assess(safeCandidate().copy(baselineCaptured = false))
        assertEquals(PolicyDecision.BASELINE_REQUIRED, result.decision)
    }

    @Test
    fun blocksSpecialRoles() {
        val result = PackageSafetyPolicy.assess(safeCandidate().copy(isAccessibilityService = true))
        assertEquals(PolicyDecision.SPECIAL_ROLE_PACKAGE, result.decision)
    }

    @Test
    fun doesNotProposeChangesWithoutUserSelection() {
        val result = PackageSafetyPolicy.assess(safeCandidate().copy(selectedByUser = false))
        assertEquals(PolicyDecision.NOT_SELECTED, result.decision)
    }

    @Test
    fun doesNotProposeChangesForAlreadyDisabledApps() {
        val result = PackageSafetyPolicy.assess(safeCandidate().copy(isEnabled = false))
        assertEquals(PolicyDecision.ALREADY_DISABLED, result.decision)
    }
}
