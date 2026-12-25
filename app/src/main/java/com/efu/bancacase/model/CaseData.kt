package com.efu.bancacase.model

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class AppLanguage(val code: String) {
    ENGLISH("en"),
    URDU("ur")
}

data class CaseData(
    val id: String = System.currentTimeMillis().toString(),
    val createdAt: Long = System.currentTimeMillis(),
    // Customer & CNIC details
    val customerName: String = "",
    val cnicNumber: String = "",
    val dateOfBirth: String = "",
    val dateOfIssue: String = "",
    val dateOfExpiry: String = "",
    val mobileNumber: String = "",
    val accountNumber: String = "",
    // Branch & Plan details
    val branchName: String = "",
    val planName: String = "",
    val planTerm: String = "",
    val amount: String = "",
    val paymentMode: String = "Annual",
    // Nominee details
    val nomineeName: String = "",
    val nomineeRelation: String = "",
    val nomineeCnic: String = "",
    val nomineeAge: String = "",
    // Guardian details (required when nominee age < 18)
    val guardianName: String = "",
    val guardianRelation: String = "",
    val guardianCnic: String = "",
    val guardianMobile: String = ""
) {
    val parsedNomineeAge: Int?
        get() = nomineeAge.trim().toIntOrNull()

    val isNomineeMinor: Boolean
        get() {
            val age = parsedNomineeAge ?: return false
            return age in 0..17
        }

    val isGuardianComplete: Boolean
        get() = guardianName.isNotBlank() && guardianRelation.isNotBlank()

    val isCnicExpired: Boolean
        get() = DateUtils.isPastDate(dateOfExpiry)

    val formattedAmount: String
        get() {
            val clean = amount.replace(",", "").trim().toLongOrNull() ?: return amount.trim()
            return NumberFormat.getNumberInstance(Locale.US).format(clean)
        }
}

object FormatUtils {
    /**
     * Auto-formats Pakistani CNIC digits into XXXXX-XXXXXXX-X while typing.
     */
    fun formatCnicInput(raw: String): String {
        val digits = raw.filter { it.isDigit() }.take(13)
        return buildString {
            for (i in digits.indices) {
                if (i == 5 || i == 12) append('-')
                append(digits[i])
            }
        }
    }

    /**
     * Auto-formats Pakistani mobile digits into 03XX-XXXXXXX while typing.
     */
    fun formatMobileInput(raw: String): String {
        val digits = raw.filter { it.isDigit() }.take(11)
        return if (digits.length > 4) {
            "${digits.substring(0, 4)}-${digits.substring(4)}"
        } else {
            digits
        }
    }

    /**
     * Keeps only digits and formats date as DD/MM/YYYY while typing.
     */
    fun formatDateInput(raw: String): String {
        val digits = raw.filter { it.isDigit() }.take(8)
        return buildString {
            for (i in digits.indices) {
                if (i == 2 || i == 4) append('/')
                append(digits[i])
            }
        }
    }

    /**
     * Keeps digits only for numeric fields such as amount, age, or term.
     */
    fun digitsOnly(raw: String, maxLen: Int): String =
        raw.filter { it.isDigit() }.take(maxLen)

    /**
     * Returns a formatted PKR amount string if numeric.
     */
    fun formatAmountDisplay(raw: String): String {
        val clean = raw.replace(",", "").trim().toLongOrNull() ?: return ""
        return NumberFormat.getNumberInstance(Locale.US).format(clean)
    }
}

object DateUtils {
    private val displayFormat: SimpleDateFormat
        get() = SimpleDateFormat("dd/MM/yyyy", Locale.US).apply { isLenient = false }

    fun formatMillis(millis: Long): String {
        return displayFormat.format(Date(millis))
    }

    fun parseDate(value: String): Date? {
        val normalized = value.trim().replace('.', '/').replace('-', '/')
        if (normalized.length != 10) return null
        return runCatching { displayFormat.parse(normalized) }.getOrNull()
    }

    fun isPastDate(value: String): Boolean {
        val parsed = parseDate(value) ?: return false
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
        return parsed.before(today)
    }

    fun calculateAgeYears(dobMillis: Long): Int {
        val dob = Calendar.getInstance().apply { timeInMillis = dobMillis }
        val today = Calendar.getInstance()
        var age = today.get(Calendar.YEAR) - dob.get(Calendar.YEAR)
        val todayDay = today.get(Calendar.DAY_OF_YEAR)
        val dobDay = dob.get(Calendar.DAY_OF_YEAR)
        if (todayDay < dobDay) age--
        return age.coerceAtLeast(0)
    }
}
