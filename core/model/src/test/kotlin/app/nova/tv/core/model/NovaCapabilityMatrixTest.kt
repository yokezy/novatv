package app.nova.tv.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NovaCapabilityMatrixTest {
    @Test
    fun stockAndroidReportsAllEighteenCapabilities() {
        val matrix = NovaCapabilityMatrix.forStockAndroid(
            speechRecognitionAvailable = true,
            canInspectAppPermissions = false,
            localNetworkAvailable = true
        )
        assertEquals(NovaCapability.values().toSet(), matrix.keys)
        assertEquals(18, matrix.size)
    }

    @Test
    fun stockAndroidDoesNotPretendPrivilegedFeaturesAreAvailable() {
        val matrix = NovaCapabilityMatrix.forStockAndroid(false, false, false)
        assertEquals(CapabilityState.FUTURE_OS, matrix.getValue(NovaCapability.NOVA_OS_SERVICES).state)
        assertEquals(CapabilityState.LIMITED_BY_FIRMWARE, matrix.getValue(NovaCapability.CHILD_MODE).state)
        assertEquals(CapabilityState.REQUIRES_PROVIDER, matrix.getValue(NovaCapability.NOVA_STORE).state)
        assertEquals(CapabilityState.NOT_IMPLEMENTED, matrix.getValue(NovaCapability.VOICE_COMMANDS).state)
        assertEquals(CapabilityState.REQUIRES_PERMISSION, matrix.getValue(NovaCapability.NETWORK_DIAGNOSTICS).state)
    }

    @Test
    fun stockAndroidDoesNotMarkUnbuiltProductDirectionsAsAvailable() {
        val matrix = NovaCapabilityMatrix.forStockAndroid(true, true, true)
        val unfinished = setOf(NovaCapability.APP_UPDATE_CATALOG, NovaCapability.VOICE_COMMANDS, NovaCapability.CHILD_MODE, NovaCapability.GUEST_MODE, NovaCapability.NOTIFICATION_CENTER, NovaCapability.NOVA_CONNECT)
        unfinished.forEach { capability -> assertEquals(CapabilityState.NOT_IMPLEMENTED, matrix.getValue(capability).state) }
    }

    @Test
    fun everyStatusIsKeyedToItsOwnCapability() {
        val matrix = NovaCapabilityMatrix.forStockAndroid(true, true, true)
        assertTrue(matrix.all { (key, value) -> key == value.capability })
    }

    @Test
    fun novaOsMatrixCoversEveryCapability() {
        val matrix = NovaCapabilityMatrix.forNovaOs()
        assertEquals(NovaCapability.values().toSet(), matrix.keys)
        assertEquals(CapabilityState.AVAILABLE, matrix.getValue(NovaCapability.NOVA_OS_SERVICES).state)
    }
}
