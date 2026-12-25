package com.efu.bancacase

import com.efu.bancacase.model.CaseData
import com.efu.bancacase.model.FormatUtils
import com.efu.bancacase.ocr.CnicParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CnicParserTest {

    @Test
    fun parsesSmartCnicFieldsAccurately() {
        val sampleOcr = """
            PAKISTAN National Identity Card
            ISLAMIC REPUBLIC OF PAKISTAN
            Name
            Muhammad Usman Khan
            Father Name
            Tariq Khan
            Gender Country of Stay
            M Pakistan
            Identity Number
            35202-1234567-1
            Date of Birth
            15.08.1990
            Date of Issue
            10.01.2020
            Date of Expiry
            10.01.2030
        """.trimIndent()

        val result = CnicParser.parse(sampleOcr)
        assertEquals("Muhammad Usman Khan", result.name)
        assertEquals("35202-1234567-1", result.cnicNumber)
        assertEquals("15/08/1990", result.dateOfBirth)
        assertEquals("10/01/2020", result.dateOfIssue)
        assertEquals("10/01/2030", result.dateOfExpiry)
    }

    @Test
    fun fallsBackToSortedDatesAndLifetimeExpiry() {
        val sampleOcr = """
            Name: Ayesha Siddiqui
            35201-9876543-2
            12-03-1962
            05-05-2021
            Lifetime
        """.trimIndent()

        val result = CnicParser.parse(sampleOcr)
        assertEquals("Ayesha Siddiqui", result.name)
        assertEquals("35201-9876543-2", result.cnicNumber)
        assertEquals("12/03/1962", result.dateOfBirth)
        assertEquals("05/05/2021", result.dateOfIssue)
        assertEquals("Lifetime", result.dateOfExpiry)
    }

    @Test
    fun minorNomineeDetectionAndFormatting() {
        val minorCase = CaseData(nomineeAge = "12")
        assertTrue(minorCase.isNomineeMinor)
        assertFalse(minorCase.isGuardianComplete)

        val minorWithGuardian = minorCase.copy(
            guardianName = "Imran Ali",
            guardianRelation = "Father"
        )
        assertTrue(minorWithGuardian.isGuardianComplete)

        val adultCase = CaseData(nomineeAge = "18")
        assertFalse(adultCase.isNomineeMinor)

        assertEquals("35202-1234567-1", FormatUtils.formatCnicInput("3520212345671"))
        assertEquals("0300-1234567", FormatUtils.formatMobileInput("03001234567"))
        assertEquals("15/08/1990", FormatUtils.formatDateInput("15081990"))
    }
}
