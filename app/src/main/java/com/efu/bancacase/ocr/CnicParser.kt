package com.efu.bancacase.ocr

import java.text.SimpleDateFormat
import java.util.Locale

data class ParsedCnicData(
    val name: String = "",
    val cnicNumber: String = "",
    val dateOfBirth: String = "",
    val dateOfIssue: String = "",
    val dateOfExpiry: String = "",
    val rawText: String = ""
) {
    val fieldsFoundCount: Int
        get() = listOf(name, cnicNumber, dateOfBirth, dateOfIssue, dateOfExpiry)
            .count { it.isNotBlank() }
}

/**
 * Extracts fields from Pakistani NADRA CNIC / Smart Card English side OCR text.
 */
object CnicParser {

    private val cnicRegex = Regex("""\b(\d{5})[-\s]?(\d{7})[-\s]?(\d)\b""")
    private val dateRegex = Regex("""\b(\d{2})[./\-](\d{2})[./\-](\d{4})\b""")

    private val ignoredNameLines = listOf(
        "PAKISTAN",
        "ISLAMIC REPUBLIC",
        "NATIONAL IDENTITY",
        "IDENTITY CARD",
        "SMART",
        "NADRA",
        "GOVERNMENT",
        "SIGNATURE",
        "HOLDER",
        "FATHER",
        "HUSBAND",
        "GENDER",
        "COUNTRY",
        "STAY",
        "DATE OF",
        "BIRTH",
        "ISSUE",
        "EXPIRY",
        "LIFETIME",
        "NAME",
        "MALE",
        "FEMALE"
    )

    private val nameLabels = listOf("name")
    private val dobLabels = listOf("date of birth", "birth", "dob", "d.o.b")
    private val issueLabels = listOf("date of issue", "issue")
    private val expiryLabels = listOf("date of expiry", "expiry", "valid thru", "expire")

    fun parse(rawText: String): ParsedCnicData {
        val lines = rawText
            .lines()
            .map { it.trim().replace(Regex("""\s+"""), " ") }
            .filter { it.isNotBlank() }

        val cnic = extractCnic(rawText)
        val name = extractName(lines)

        var dob = extractDateNearLabel(lines, dobLabels)
        var issue = extractDateNearLabel(lines, issueLabels)
        var expiry = extractDateNearLabel(lines, expiryLabels)

        // Fallback: sort all unique valid dates chronologically (DOB < Issue < Expiry)
        val allDates = extractAllDates(rawText)
            .distinct()
            .sortedBy { dateSortKey(it) }

        if (allDates.size >= 3) {
            if (dob.isBlank()) dob = allDates.first()
            if (issue.isBlank()) {
                val middleCandidates = allDates.filter { it != dob && it != expiry }
                if (middleCandidates.isNotEmpty()) issue = middleCandidates.first()
            }
            if (expiry.isBlank()) {
                val last = allDates.last()
                if (last != dob && last != issue) expiry = last
            }
        } else if (allDates.size == 2) {
            if (dob.isBlank()) dob = allDates.first()
            if (expiry.isBlank() && rawText.contains("lifetime", ignoreCase = true)) {
                expiry = "Lifetime"
            }
            if (issue.isBlank() && allDates.last() != dob) {
                issue = allDates.last()
            }
        } else if (allDates.size == 1 && dob.isBlank()) {
            dob = allDates.first()
        }

        if (expiry.isBlank() && rawText.contains("lifetime", ignoreCase = true)) {
            expiry = "Lifetime"
        }

        return ParsedCnicData(
            name = name,
            cnicNumber = cnic,
            dateOfBirth = dob,
            dateOfIssue = issue,
            dateOfExpiry = expiry,
            rawText = rawText
        )
    }

    private fun extractCnic(text: String): String {
        val directMatch = cnicRegex.find(text)
        if (directMatch != null) {
            val (p1, p2, p3) = directMatch.destructured
            return "$p1-$p2-$p3"
        }

        // Handle common OCR letter confusions inside numeric lines
        for (line in text.lines()) {
            val cleaned = line
                .replace('O', '0')
                .replace('o', '0')
                .replace('I', '1')
                .replace('l', '1')
                .replace('S', '5')
            val match = cnicRegex.find(cleaned)
            if (match != null) {
                val (p1, p2, p3) = match.destructured
                return "$p1-$p2-$p3"
            }
        }
        return ""
    }

    private fun extractName(lines: List<String>): String {
        for (i in lines.indices) {
            val lower = lines[i].lowercase(Locale.US)
            // Skip "Father Name" or "Husband Name"
            if (lower.contains("father") || lower.contains("husband")) continue

            if (nameLabels.any { lower == it || lower.startsWith("$it:") || lower.startsWith("$it ") }) {
                // Case 1: "Name: Muhammad Ali" on same line
                val afterColon = lines[i].substringAfter(":", "").trim()
                if (isLikelyPersonName(afterColon)) return normalizeName(afterColon)

                // Case 2: value after "Name " on same line
                val afterLabel = lines[i].replace(Regex("""(?i)^name\s*[:\-]?\s*"""), "").trim()
                if (isLikelyPersonName(afterLabel)) return normalizeName(afterLabel)

                // Case 3: value on next 1..2 lines
                for (offset in 1..2) {
                    val idx = i + offset
                    if (idx < lines.size && isLikelyPersonName(lines[idx])) {
                        return normalizeName(lines[idx])
                    }
                }
            }
        }
        return ""
    }

    private fun isLikelyPersonName(candidate: String): Boolean {
        val trimmed = candidate.trim()
        if (trimmed.length < 3) return false
        val upper = trimmed.uppercase(Locale.US)
        if (ignoredNameLines.any { upper.contains(it) }) return false
        val digitCount = trimmed.count { it.isDigit() }
        if (digitCount > 0) return false
        val letterCount = trimmed.count { it.isLetter() }
        return letterCount >= 3
    }

    private fun normalizeName(raw: String): String {
        return raw
            .replace(Regex("""[^A-Za-z\s.'-]"""), "")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    private fun extractDateNearLabel(lines: List<String>, labels: List<String>): String {
        for (i in lines.indices) {
            val lower = lines[i].lowercase(Locale.US)
            if (labels.any { lower.contains(it) }) {
                // Check same line first
                val sameLineDates = extractAllDates(lines[i])
                if (sameLineDates.isNotEmpty()) return sameLineDates.first()

                // Check next 1..2 lines
                for (offset in 1..2) {
                    val idx = i + offset
                    if (idx < lines.size) {
                        val nextDates = extractAllDates(lines[idx])
                        if (nextDates.isNotEmpty()) return nextDates.first()
                    }
                }
            }
        }
        return ""
    }

    private fun extractAllDates(text: String): List<String> {
        return dateRegex.findAll(text).mapNotNull { match ->
            val (dd, mm, yyyy) = match.destructured
            val day = dd.toIntOrNull() ?: return@mapNotNull null
            val month = mm.toIntOrNull() ?: return@mapNotNull null
            val year = yyyy.toIntOrNull() ?: return@mapNotNull null
            if (day !in 1..31 || month !in 1..12 || year !in 1900..2100) return@mapNotNull null
            "%02d/%02d/%04d".format(Locale.US, day, month, year)
        }.toList()
    }

    private fun dateSortKey(dateStr: String): Long {
        val fmt = SimpleDateFormat("dd/MM/yyyy", Locale.US)
        return runCatching { fmt.parse(dateStr)?.time ?: 0L }.getOrDefault(0L)
    }
}
