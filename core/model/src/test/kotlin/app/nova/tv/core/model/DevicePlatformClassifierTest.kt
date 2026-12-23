package app.nova.tv.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class DevicePlatformClassifierTest {
    @Test
    fun recognizesSberByVendorIdentity() {
        assertEquals(
            "Салют ТВ / Sber (семейство SDX; требуется проверка прошивки)",
            classifyDevicePlatform("SberDevices", "Unknown", true)
        )
    }

    @Test
    fun recognizesSdxModelFamilyWithoutVendorBrand() {
        assertEquals(
            "Салют ТВ / Sber (семейство SDX; требуется проверка прошивки)",
            classifyDevicePlatform("OEM", "SDX-20A-123", true)
        )
    }

    @Test
    fun fallsBackToAndroidTvWhenLeanbackIsAvailable() {
        assertEquals("Android TV / Google TV", classifyDevicePlatform("Generic", "TV-Box", true))
    }

    @Test
    fun fallsBackToAndroidForNonTvDevices() {
        assertEquals("Android", classifyDevicePlatform("Generic", "Tablet", false))
    }

    @Test
    fun doesNotTreatNearMatchAsSdxModel() {
        assertEquals("Android TV / Google TV", classifyDevicePlatform("OEM", "SDX-2A", true))
    }
}
