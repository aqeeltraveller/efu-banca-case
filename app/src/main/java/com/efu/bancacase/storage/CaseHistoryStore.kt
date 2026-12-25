package com.efu.bancacase.storage

import android.content.Context
import com.efu.bancacase.model.AppLanguage
import com.efu.bancacase.model.CaseData
import org.json.JSONArray
import org.json.JSONObject

/**
 * Lightweight local storage for saved/sent cases and language preference.
 */
class CaseHistoryStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadLanguage(): AppLanguage {
        val code = prefs.getString(KEY_LANGUAGE, AppLanguage.ENGLISH.code)
        return if (code == AppLanguage.URDU.code) AppLanguage.URDU else AppLanguage.ENGLISH
    }

    fun saveLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }

    fun loadCases(): List<CaseData> {
        val raw = prefs.getString(KEY_CASES, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(obj.toCaseData())
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveCase(caseData: CaseData) {
        val current = loadCases().toMutableList()
        current.removeAll { it.id == caseData.id }
        current.add(0, caseData)
        // Keep latest 50 cases
        val trimmed = current.take(50)
        val array = JSONArray()
        trimmed.forEach { array.put(it.toJsonObject()) }
        prefs.edit().putString(KEY_CASES, array.toString()).apply()
    }

    fun deleteCase(id: String) {
        val current = loadCases().filterNot { it.id == id }
        val array = JSONArray()
        current.forEach { array.put(it.toJsonObject()) }
        prefs.edit().putString(KEY_CASES, array.toString()).apply()
    }

    private fun CaseData.toJsonObject(): JSONObject = JSONObject().apply {
        put("id", id)
        put("createdAt", createdAt)
        put("customerName", customerName)
        put("cnicNumber", cnicNumber)
        put("dateOfBirth", dateOfBirth)
        put("dateOfIssue", dateOfIssue)
        put("dateOfExpiry", dateOfExpiry)
        put("mobileNumber", mobileNumber)
        put("accountNumber", accountNumber)
        put("branchName", branchName)
        put("planName", planName)
        put("planTerm", planTerm)
        put("amount", amount)
        put("paymentMode", paymentMode)
        put("nomineeName", nomineeName)
        put("nomineeRelation", nomineeRelation)
        put("nomineeCnic", nomineeCnic)
        put("nomineeAge", nomineeAge)
        put("guardianName", guardianName)
        put("guardianRelation", guardianRelation)
        put("guardianCnic", guardianCnic)
        put("guardianMobile", guardianMobile)
    }

    private fun JSONObject.toCaseData(): CaseData = CaseData(
        id = optString("id", System.currentTimeMillis().toString()),
        createdAt = optLong("createdAt", System.currentTimeMillis()),
        customerName = optString("customerName"),
        cnicNumber = optString("cnicNumber"),
        dateOfBirth = optString("dateOfBirth"),
        dateOfIssue = optString("dateOfIssue"),
        dateOfExpiry = optString("dateOfExpiry"),
        mobileNumber = optString("mobileNumber"),
        accountNumber = optString("accountNumber"),
        branchName = optString("branchName"),
        planName = optString("planName"),
        planTerm = optString("planTerm"),
        amount = optString("amount"),
        paymentMode = optString("paymentMode", "Annual"),
        nomineeName = optString("nomineeName"),
        nomineeRelation = optString("nomineeRelation"),
        nomineeCnic = optString("nomineeCnic"),
        nomineeAge = optString("nomineeAge"),
        guardianName = optString("guardianName"),
        guardianRelation = optString("guardianRelation"),
        guardianCnic = optString("guardianCnic"),
        guardianMobile = optString("guardianMobile")
    )

    companion object {
        private const val PREFS_NAME = "efu_banca_case_prefs"
        private const val KEY_CASES = "saved_cases_json"
        private const val KEY_LANGUAGE = "app_language"
    }
}
