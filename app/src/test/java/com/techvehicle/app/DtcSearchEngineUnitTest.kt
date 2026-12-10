package com.techvehicle.app

import com.techvehicle.app.data.catalog.DtcCodeType
import com.techvehicle.app.data.catalog.DtcSearchEngine
import com.techvehicle.app.data.catalog.DtcValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DtcSearchEngineUnitTest {

    @Test
    fun dtcValidator_validatesStandardObd2PowertrainCode() {
        val result = DtcValidator.validate("P0400")
        assertTrue(result.isValid)
        assertFalse(result.isPartial)
        assertEquals(DtcCodeType.OBD2_POWERTRAIN, result.codeType)
        assertEquals("P0400", result.normalizedCode)
        assertTrue(result.categoryLabel.contains("Powertrain"))
        assertTrue(result.subsystemLabel.contains("Emissions"))
    }

    @Test
    fun dtcValidator_validatesStandardObd2NetworkChassisAndBodyCodes() {
        val network = DtcValidator.validate("u0100")
        assertTrue(network.isValid)
        assertEquals(DtcCodeType.OBD2_NETWORK, network.codeType)
        assertEquals("U0100", network.normalizedCode)
        assertTrue(network.categoryLabel.contains("Network"))

        val chassis = DtcValidator.validate("C0035")
        assertTrue(chassis.isValid)
        assertEquals(DtcCodeType.OBD2_CHASSIS, chassis.codeType)
        assertTrue(chassis.categoryLabel.contains("Chassis"))

        val body = DtcValidator.validate("B1000")
        assertTrue(body.isValid)
        assertEquals(DtcCodeType.OBD2_BODY, body.codeType)
        assertTrue(body.categoryLabel.contains("Body"))
    }

    @Test
    fun dtcValidator_validatesHeavyMachineryAndSpnCodes() {
        val jcb = DtcValidator.validate("JCB-2001")
        assertTrue(jcb.isValid)
        assertEquals(DtcCodeType.HEAVY_MACHINERY_JCB, jcb.codeType)
        assertTrue(jcb.categoryLabel.contains("JCB"))

        val spn = DtcValidator.validate("SPN-3251")
        assertTrue(spn.isValid)
        assertEquals(DtcCodeType.HEAVY_MACHINERY_SPN, spn.codeType)
        assertTrue(spn.categoryLabel.contains("J1939"))
    }

    @Test
    fun dtcValidator_detectsPartialAndInvalidFormats() {
        val partial = DtcValidator.validate("P04")
        assertFalse(partial.isValid)
        assertTrue(partial.isPartial)
        assertEquals(DtcCodeType.PARTIAL_OBD2, partial.codeType)

        val invalid = DtcValidator.validate("INVALID999")
        assertFalse(invalid.isValid)
        assertFalse(invalid.isPartial)
        assertEquals(DtcCodeType.INVALID_FORMAT, invalid.codeType)
    }

    @Test
    fun dtcSearchEngine_retrievesCatalogExactMatch() {
        val search = DtcSearchEngine.search("P0400")
        assertTrue(search.validation.isValid)
        assertFalse(search.records.isEmpty())
        val record = search.records.first()
        assertEquals("P0400", record.code)
        assertEquals("JCB", record.domain)
        assertFalse(record.diagnosticChecks.isEmpty())
    }

    @Test
    fun dtcSearchEngine_retrievesCommonObdLibraryCode() {
        val search = DtcSearchEngine.search("U0100")
        assertTrue(search.validation.isValid)
        assertFalse(search.records.isEmpty())
        val record = search.records.first()
        assertEquals("U0100", record.code)
        assertTrue(record.faultDescription.contains("Communication"))
        assertTrue(record.diagnosticChecks.size >= 2)
        assertEquals("CRITICAL", record.severity)
    }

    @Test
    fun dtcSearchEngine_synthesizesDiagnosticDataForAnyValidObd2Code() {
        val uncatalogedCode = "P0850"
        val search = DtcSearchEngine.search(uncatalogedCode)
        assertTrue(search.validation.isValid)
        assertTrue(search.isDynamicRetrieval)
        assertFalse(search.records.isEmpty())

        val record = search.records.first()
        assertEquals("P0850", record.code)
        assertNotNull(record.hindiSummary)
        assertTrue(record.diagnosticChecks.size >= 2)
        assertFalse(record.correctiveActions.isEmpty())
        assertFalse(record.possibleCauses.isEmpty())
        assertFalse(record.symptoms.isEmpty())
    }

    @Test
    fun dtcSearchEngine_filtersByDomainAndSystemType() {
        val jcbOnly = DtcSearchEngine.search(query = "", selectedDomain = "JCB", selectedSystem = "ALL")
        assertTrue(jcbOnly.records.all { it.domain == "JCB" })

        val electricalOnly = DtcSearchEngine.search(query = "", selectedDomain = "ALL", selectedSystem = "ELECTRICAL")
        assertTrue(electricalOnly.records.all { it.systemType == "ELECTRICAL" })
    }
}
