package com.techvehicle.app

import com.techvehicle.app.data.catalog.DtcCatalogData
import com.techvehicle.app.data.catalog.MarketplaceAndLibraryData
import com.techvehicle.app.data.catalog.SymptomWizardData
import com.techvehicle.app.data.model.RecordedBenchTest
import com.techvehicle.app.network.GeminiWorkshopClient
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TvaSynthesisUnitTest {

    @Test
    fun verifiedDtcCatalog_containsMultiDomainCodes() {
        val codes = DtcCatalogData.verifiedDtcRecords.map { it.code }
        assertTrue(codes.contains("JCB-2001"))
        assertTrue(codes.contains("P0AA6"))
        assertTrue(codes.contains("P0299"))
    }

    @Test
    fun synthesizeDossier_flagsOutOfSpecHydraulicPressureAndHighSeverity() {
        val jcbModel = SymptomWizardData.verifiedModels.first { it.machineType == "JCB" }
        val mrvBenchmark = SymptomWizardData.testBenchmarks.first { it.id == "bench-jcb-mrv" }
        val lowPressureTest = RecordedBenchTest(benchmark = mrvBenchmark, measuredValue = 185.0)

        assertTrue(lowPressureTest.isOutOfSpec)

        val dossier = SymptomWizardData.synthesizeDossier(
            model = jcbModel,
            selectedSymptoms = emptyList(),
            enteredDtcs = listOf("JCB-2001"),
            benchTests = listOf(lowPressureTest)
        )

        assertEquals("HIGH", dossier.overallSeverity)
        assertFalse(dossier.confirmedFaults.isEmpty())
        assertTrue(dossier.recommendedParts.any { it.contains("25/222658") })
    }

    @Test
    fun analyzeEngineComponentScan_correlatesSubsystemFocusAndSymptomNotes() = runBlocking {
        val turboFocus = MarketplaceAndLibraryData.engineFocusSystems.first { it.id == "turbo_intake" }
        val client = GeminiWorkshopClient()

        val result = client.analyzeEngineComponentScan(
            bitmap = null,
            focusSystem = turboFocus,
            preset = null,
            technicianNotes = "Visible oil leak around compressor hose clamp"
        )

        assertTrue(result.componentIdentified.contains("Turbocharger", ignoreCase = true))
        assertEquals("HIGH", result.severity)
        assertFalse(result.detectedIssues.isEmpty())
        assertFalse(result.recommendedChecks.isEmpty())
        assertEquals("P0299", result.relatedDtc)
    }
}
