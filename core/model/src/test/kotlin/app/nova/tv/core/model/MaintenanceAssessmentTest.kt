package app.nova.tv.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class MaintenanceAssessmentTest {
    @Test
    fun warnsWhenStorageIsCriticallyLow() {
        val findings = MaintenanceAssessment.evaluate(1000, 40, 1000, 500, 12)
        assertEquals(HealthSeverity.WARNING, findings.first { it.id == "storage" }.severity)
    }

    @Test
    fun reportsLowMemoryWithoutSuggestingProcessKilling() {
        val finding = MaintenanceAssessment.evaluate(1000, 500, 1000, 50, 8).first { it.id == "memory" }
        assertEquals(HealthSeverity.WARNING, finding.severity)
        org.junit.Assert.assertTrue(finding.detail.contains("Android сам управляет"))
    }

    @Test
    fun handlesMissingSystemMetricsSafely() {
        val findings = MaintenanceAssessment.evaluate(0, 0, 0, 0, 0)
        assertEquals(HealthSeverity.NOTICE, findings.first { it.id == "storage" }.severity)
        assertEquals(HealthSeverity.NOTICE, findings.first { it.id == "memory" }.severity)
    }

    @Test
    fun clampsImpossibleResourceValuesToValidBounds() {
        val findings = MaintenanceAssessment.evaluate(1000, 5000, 1000, 5000, -4)
        assertEquals(HealthSeverity.GOOD, findings.first { it.id == "storage" }.severity)
        assertEquals(HealthSeverity.GOOD, findings.first { it.id == "memory" }.severity)
        org.junit.Assert.assertTrue(findings.first { it.id == "apps" }.detail.contains(": 0"))
    }

    @Test
    fun marksHealthyDeviceWhenResourcesAreAvailable() {
        val findings = MaintenanceAssessment.evaluate(1000, 400, 1000, 300, 25)
        assertEquals(HealthSeverity.GOOD, findings.first { it.id == "storage" }.severity)
        assertEquals(HealthSeverity.GOOD, findings.first { it.id == "memory" }.severity)
    }
}
