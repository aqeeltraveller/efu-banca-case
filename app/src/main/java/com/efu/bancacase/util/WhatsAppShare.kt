package com.efu.bancacase.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import com.efu.bancacase.model.AppLanguage
import com.efu.bancacase.model.CaseData
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object WhatsAppShare {

    /**
     * Builds a clean, WhatsApp-formatted text summary of the Bancassurance case.
     */
    fun buildMessage(caseData: CaseData, language: AppLanguage): String {
        val dateStamp = SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.US)
            .format(Date(caseData.createdAt))

        return if (language == AppLanguage.URDU) {
            buildUrduMessage(caseData, dateStamp)
        } else {
            buildEnglishMessage(caseData, dateStamp)
        }
    }

    private fun buildEnglishMessage(c: CaseData, dateStamp: String): String = buildString {
        appendLine("*EFU Bancassurance - New Case*")
        appendLine("Date: $dateStamp")
        appendLine("----------------------------")
        appendLine("*Customer Details*")
        appendLine("• Name: ${c.customerName.trim()}")
        if (c.cnicNumber.isNotBlank()) appendLine("• CNIC: ${c.cnicNumber.trim()}")
        if (c.dateOfBirth.isNotBlank()) appendLine("• DOB: ${c.dateOfBirth.trim()}")
        if (c.dateOfIssue.isNotBlank()) appendLine("• Issue Date: ${c.dateOfIssue.trim()}")
        if (c.dateOfExpiry.isNotBlank()) appendLine("• Expiry Date: ${c.dateOfExpiry.trim()}")
        if (c.mobileNumber.isNotBlank()) appendLine("• Mobile: ${c.mobileNumber.trim()}")
        if (c.accountNumber.isNotBlank()) appendLine("• Account No: ${c.accountNumber.trim()}")

        appendLine()
        appendLine("*Branch & Plan Details*")
        if (c.branchName.isNotBlank()) appendLine("• Branch: ${c.branchName.trim()}")
        if (c.planName.isNotBlank()) appendLine("• Plan: ${c.planName.trim()}")
        if (c.planTerm.isNotBlank()) appendLine("• Term: ${c.planTerm.trim()} Years")
        if (c.amount.isNotBlank()) appendLine("• Amount: PKR ${c.formattedAmount}")
        if (c.paymentMode.isNotBlank()) appendLine("• Mode: ${c.paymentMode}")

        appendLine()
        appendLine("*Nominee Details*")
        appendLine("• Name: ${c.nomineeName.trim()}")
        if (c.nomineeRelation.isNotBlank()) appendLine("• Relation: ${c.nomineeRelation.trim()}")
        if (c.nomineeAge.isNotBlank()) appendLine("• Age: ${c.nomineeAge.trim()} Years")
        if (c.nomineeCnic.isNotBlank()) appendLine("• CNIC / B-Form: ${c.nomineeCnic.trim()}")

        if (c.isNomineeMinor) {
            appendLine()
            appendLine("*Guardian Details (Minor Nominee)*")
            if (c.guardianName.isNotBlank()) appendLine("• Guardian Name: ${c.guardianName.trim()}")
            if (c.guardianRelation.isNotBlank()) appendLine("• Relation: ${c.guardianRelation.trim()}")
            if (c.guardianCnic.isNotBlank()) appendLine("• Guardian CNIC: ${c.guardianCnic.trim()}")
            if (c.guardianMobile.isNotBlank()) appendLine("• Guardian Mobile: ${c.guardianMobile.trim()}")
        }
    }.trimEnd()

    private fun buildUrduMessage(c: CaseData, dateStamp: String): String = buildString {
        appendLine("*ای ایف یو بینک انشورنس - نیا کیس*")
        appendLine("تاریخ: $dateStamp")
        appendLine("----------------------------")
        appendLine("*کسٹمر کی تفصیلات*")
        appendLine("• نام: ${c.customerName.trim()}")
        if (c.cnicNumber.isNotBlank()) appendLine("• شناختی کارڈ نمبر: ${c.cnicNumber.trim()}")
        if (c.dateOfBirth.isNotBlank()) appendLine("• تاریخ پیدائش: ${c.dateOfBirth.trim()}")
        if (c.dateOfIssue.isNotBlank()) appendLine("• تاریخ اجراء: ${c.dateOfIssue.trim()}")
        if (c.dateOfExpiry.isNotBlank()) appendLine("• تاریخ تنسیخ: ${c.dateOfExpiry.trim()}")
        if (c.mobileNumber.isNotBlank()) appendLine("• موبائل نمبر: ${c.mobileNumber.trim()}")
        if (c.accountNumber.isNotBlank()) appendLine("• اکاؤنٹ نمبر: ${c.accountNumber.trim()}")

        appendLine()
        appendLine("*برانچ اور پلان کی تفصیلات*")
        if (c.branchName.isNotBlank()) appendLine("• برانچ: ${c.branchName.trim()}")
        if (c.planName.isNotBlank()) appendLine("• پلان: ${c.planName.trim()}")
        if (c.planTerm.isNotBlank()) appendLine("• مدت: ${c.planTerm.trim()} سال")
        if (c.amount.isNotBlank()) appendLine("• رقم (PKR): ${c.formattedAmount}")
        if (c.paymentMode.isNotBlank()) appendLine("• ادائیگی کا طریقہ: ${c.paymentMode}")

        appendLine()
        appendLine("*نومینی کی تفصیلات*")
        appendLine("• نام: ${c.nomineeName.trim()}")
        if (c.nomineeRelation.isNotBlank()) appendLine("• رشتہ: ${c.nomineeRelation.trim()}")
        if (c.nomineeAge.isNotBlank()) appendLine("• عمر: ${c.nomineeAge.trim()} سال")
        if (c.nomineeCnic.isNotBlank()) appendLine("• شناختی کارڈ / ب فارم: ${c.nomineeCnic.trim()}")

        if (c.isNomineeMinor) {
            appendLine()
            appendLine("*گارڈین کی تفصیلات (کم عمر نومینی)*")
            if (c.guardianName.isNotBlank()) appendLine("• گارڈین کا نام: ${c.guardianName.trim()}")
            if (c.guardianRelation.isNotBlank()) appendLine("• رشتہ: ${c.guardianRelation.trim()}")
            if (c.guardianCnic.isNotBlank()) appendLine("• گارڈین شناختی کارڈ: ${c.guardianCnic.trim()}")
            if (c.guardianMobile.isNotBlank()) appendLine("• گارڈین موبائل: ${c.guardianMobile.trim()}")
        }
    }.trimEnd()

    /**
     * Opens WhatsApp (or WhatsApp Business) with the text ready so the user picks
     * any contact or group manually. Falls back to the system share sheet if needed.
     */
    fun shareToWhatsApp(context: Context, message: String, chooserTitle: String) {
        val packages = listOf("com.whatsapp", "com.whatsapp.w4b")
        val pm = context.packageManager

        for (pkg in packages) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
                setPackage(pkg)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (intent.resolveActivity(pm) != null) {
                context.startActivity(intent)
                return
            }
        }

        // Fallback to standard share sheet
        val fallback = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        val chooser = Intent.createChooser(fallback, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}
