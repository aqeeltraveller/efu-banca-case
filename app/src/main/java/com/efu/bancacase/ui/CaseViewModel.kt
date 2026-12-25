package com.efu.bancacase.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.efu.bancacase.model.AppLanguage
import com.efu.bancacase.model.CaseData
import com.efu.bancacase.model.DateUtils
import com.efu.bancacase.model.FormatUtils
import com.efu.bancacase.ocr.ParsedCnicData
import com.efu.bancacase.storage.CaseHistoryStore
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FieldErrors(
    val customerName: Boolean = false,
    val cnicNumber: Boolean = false,
    val dateOfBirth: Boolean = false,
    val mobileNumber: Boolean = false,
    val accountNumber: Boolean = false,
    val branchName: Boolean = false,
    val amount: Boolean = false,
    val nomineeName: Boolean = false,
    val nomineeAge: Boolean = false
) {
    val hasAny: Boolean
        get() = customerName || cnicNumber || dateOfBirth || mobileNumber ||
            accountNumber || branchName || amount || nomineeName || nomineeAge
}

data class MainUiState(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val form: CaseData = CaseData(),
    val errors: FieldErrors = FieldErrors(),
    val history: List<CaseData> = emptyList(),
    val lastRawOcrText: String = "",
    val showScanner: Boolean = false,
    val showGuardianDialog: Boolean = false,
    val showPreviewDialog: Boolean = false,
    val showHistoryDialog: Boolean = false,
    val showClearDialog: Boolean = false,
    val showRawOcrDialog: Boolean = false,
    val isScanningGallery: Boolean = false,
    val pendingSendAfterGuardian: Boolean = false
)

class CaseViewModel(application: Application) : AndroidViewModel(application) {

    private val store = CaseHistoryStore(application)
    private var guardianTriggerJob: Job? = null
    private var dismissedMinorAge: Int? = null

    private val _uiState = MutableStateFlow(
        MainUiState(
            language = store.loadLanguage(),
            history = store.loadCases()
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun toggleLanguage() {
        val next = if (_uiState.value.language == AppLanguage.ENGLISH) {
            AppLanguage.URDU
        } else {
            AppLanguage.ENGLISH
        }
        store.saveLanguage(next)
        _uiState.update { it.copy(language = next) }
    }

    fun updateCustomerName(value: String) {
        _uiState.update {
            it.copy(
                form = it.form.copy(customerName = value),
                errors = it.errors.copy(customerName = false)
            )
        }
    }

    fun updateCnic(raw: String) {
        _uiState.update {
            it.copy(
                form = it.form.copy(cnicNumber = FormatUtils.formatCnicInput(raw)),
                errors = it.errors.copy(cnicNumber = false)
            )
        }
    }

    fun updateDob(raw: String) {
        _uiState.update {
            it.copy(
                form = it.form.copy(dateOfBirth = FormatUtils.formatDateInput(raw)),
                errors = it.errors.copy(dateOfBirth = false)
            )
        }
    }

    fun updateDobFromPicker(millis: Long) {
        _uiState.update {
            it.copy(
                form = it.form.copy(dateOfBirth = DateUtils.formatMillis(millis)),
                errors = it.errors.copy(dateOfBirth = false)
            )
        }
    }

    fun updateDateOfIssue(raw: String) {
        _uiState.update { it.copy(form = it.form.copy(dateOfIssue = FormatUtils.formatDateInput(raw))) }
    }

    fun updateDateOfIssueFromPicker(millis: Long) {
        _uiState.update { it.copy(form = it.form.copy(dateOfIssue = DateUtils.formatMillis(millis))) }
    }

    fun updateDateOfExpiry(raw: String) {
        val value = if (raw.equals("Lifetime", ignoreCase = true)) raw else FormatUtils.formatDateInput(raw)
        _uiState.update { it.copy(form = it.form.copy(dateOfExpiry = value)) }
    }

    fun updateDateOfExpiryFromPicker(millis: Long) {
        _uiState.update { it.copy(form = it.form.copy(dateOfExpiry = DateUtils.formatMillis(millis))) }
    }

    fun updateMobile(raw: String) {
        _uiState.update {
            it.copy(
                form = it.form.copy(mobileNumber = FormatUtils.formatMobileInput(raw)),
                errors = it.errors.copy(mobileNumber = false)
            )
        }
    }

    fun updateAccountNumber(value: String) {
        _uiState.update {
            it.copy(
                form = it.form.copy(accountNumber = value.uppercase()),
                errors = it.errors.copy(accountNumber = false)
            )
        }
    }

    fun updateBranchName(value: String) {
        _uiState.update {
            it.copy(
                form = it.form.copy(branchName = value),
                errors = it.errors.copy(branchName = false)
            )
        }
    }

    fun updatePlanName(value: String) {
        _uiState.update { it.copy(form = it.form.copy(planName = value)) }
    }

    fun updatePlanTerm(raw: String) {
        _uiState.update { it.copy(form = it.form.copy(planTerm = FormatUtils.digitsOnly(raw, 2))) }
    }

    fun updateAmount(raw: String) {
        _uiState.update {
            it.copy(
                form = it.form.copy(amount = FormatUtils.digitsOnly(raw, 10)),
                errors = it.errors.copy(amount = false)
            )
        }
    }

    fun updatePaymentMode(mode: String) {
        _uiState.update { it.copy(form = it.form.copy(paymentMode = mode)) }
    }

    fun updateNomineeName(value: String) {
        _uiState.update {
            it.copy(
                form = it.form.copy(nomineeName = value),
                errors = it.errors.copy(nomineeName = false)
            )
        }
    }

    fun updateNomineeRelation(value: String) {
        _uiState.update { it.copy(form = it.form.copy(nomineeRelation = value)) }
    }

    fun updateNomineeCnic(raw: String) {
        _uiState.update { it.copy(form = it.form.copy(nomineeCnic = FormatUtils.formatCnicInput(raw))) }
    }

    /**
     * Updates nominee age and automatically opens the Guardian modal shortly
     * after entering an age below 18 (debounced so typing "19" doesn't flash on "1").
     */
    fun updateNomineeAge(raw: String) {
        val cleaned = FormatUtils.digitsOnly(raw, 3)
        val parsedAge = cleaned.toIntOrNull()

        if (parsedAge == null || parsedAge >= 18) {
            dismissedMinorAge = null
        }

        _uiState.update {
            it.copy(
                form = it.form.copy(nomineeAge = cleaned),
                errors = it.errors.copy(nomineeAge = false)
            )
        }

        guardianTriggerJob?.cancel()
        if (parsedAge != null && parsedAge in 0..17) {
            guardianTriggerJob = viewModelScope.launch {
                delay(650L)
                val current = _uiState.value
                if (current.form.parsedNomineeAge == parsedAge &&
                    !current.form.isGuardianComplete &&
                    dismissedMinorAge != parsedAge &&
                    !current.showGuardianDialog
                ) {
                    _uiState.update { it.copy(showGuardianDialog = true) }
                }
            }
        }
    }

    /**
     * Calculates nominee age from date picker and immediately opens Guardian modal if < 18.
     */
    fun updateNomineeAgeFromDob(dobMillis: Long) {
        val age = DateUtils.calculateAgeYears(dobMillis)
        guardianTriggerJob?.cancel()
        dismissedMinorAge = null

        _uiState.update {
            val form = it.form.copy(nomineeAge = age.toString())
            val openGuardian = age in 0..17 && !form.isGuardianComplete
            it.copy(
                form = form,
                errors = it.errors.copy(nomineeAge = false),
                showGuardianDialog = openGuardian
            )
        }
    }

    fun openGuardianDialog() {
        _uiState.update { it.copy(showGuardianDialog = true) }
    }

    fun dismissGuardianDialog() {
        val currentAge = _uiState.value.form.parsedNomineeAge
        if (currentAge != null && currentAge in 0..17) {
            dismissedMinorAge = currentAge
        }
        _uiState.update {
            it.copy(
                showGuardianDialog = false,
                pendingSendAfterGuardian = false
            )
        }
    }

    fun saveGuardian(
        name: String,
        relation: String,
        cnic: String,
        mobile: String,
        onContinueSend: () -> Unit
    ) {
        val shouldContinueSend = _uiState.value.pendingSendAfterGuardian
        dismissedMinorAge = null
        _uiState.update {
            it.copy(
                form = it.form.copy(
                    guardianName = name.trim(),
                    guardianRelation = relation.trim(),
                    guardianCnic = FormatUtils.formatCnicInput(cnic),
                    guardianMobile = FormatUtils.formatMobileInput(mobile)
                ),
                showGuardianDialog = false,
                pendingSendAfterGuardian = false
            )
        }
        if (shouldContinueSend) {
            onContinueSend()
        }
    }

    fun applyOcrResult(parsed: ParsedCnicData) {
        _uiState.update { state ->
            val current = state.form
            val updated = current.copy(
                customerName = parsed.name.ifBlank { current.customerName },
                cnicNumber = parsed.cnicNumber.ifBlank { current.cnicNumber },
                dateOfBirth = parsed.dateOfBirth.ifBlank { current.dateOfBirth },
                dateOfIssue = parsed.dateOfIssue.ifBlank { current.dateOfIssue },
                dateOfExpiry = parsed.dateOfExpiry.ifBlank { current.dateOfExpiry }
            )
            state.copy(
                form = updated,
                lastRawOcrText = parsed.rawText,
                showScanner = false,
                isScanningGallery = false,
                errors = state.errors.copy(
                    customerName = if (parsed.name.isNotBlank()) false else state.errors.customerName,
                    cnicNumber = if (parsed.cnicNumber.isNotBlank()) false else state.errors.cnicNumber,
                    dateOfBirth = if (parsed.dateOfBirth.isNotBlank()) false else state.errors.dateOfBirth
                )
            )
        }
    }

    fun setScannerVisible(visible: Boolean) {
        _uiState.update { it.copy(showScanner = visible) }
    }

    fun setScanningGallery(scanning: Boolean) {
        _uiState.update { it.copy(isScanningGallery = scanning) }
    }

    fun setPreviewVisible(visible: Boolean) {
        _uiState.update { it.copy(showPreviewDialog = visible) }
    }

    fun setHistoryVisible(visible: Boolean) {
        _uiState.update { it.copy(showHistoryDialog = visible) }
    }

    fun setClearDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showClearDialog = visible) }
    }

    fun setRawOcrDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showRawOcrDialog = visible) }
    }

    /**
     * Validates required fields. If nominee < 18 without guardian, opens Guardian modal.
     * Returns true when the case is ready to save and share via WhatsApp.
     */
    fun validateBeforeSend(): Boolean {
        val form = _uiState.value.form
        val age = form.parsedNomineeAge

        val errors = FieldErrors(
            customerName = form.customerName.isBlank(),
            cnicNumber = form.cnicNumber.filter { it.isDigit() }.length != 13,
            dateOfBirth = form.dateOfBirth.isBlank(),
            mobileNumber = form.mobileNumber.filter { it.isDigit() }.length < 10,
            accountNumber = form.accountNumber.isBlank(),
            branchName = form.branchName.isBlank(),
            amount = form.amount.isBlank() || (form.amount.toLongOrNull() ?: 0L) <= 0L,
            nomineeName = form.nomineeName.isBlank(),
            nomineeAge = age == null || age !in 0..120
        )

        _uiState.update { it.copy(errors = errors) }
        if (errors.hasAny) return false

        if (form.isNomineeMinor && !form.isGuardianComplete) {
            _uiState.update {
                it.copy(
                    showGuardianDialog = true,
                    pendingSendAfterGuardian = true
                )
            }
            return false
        }

        return true
    }

    fun persistCurrentCase(): CaseData {
        val saved = _uiState.value.form.copy(createdAt = System.currentTimeMillis())
        store.saveCase(saved)
        _uiState.update {
            it.copy(
                form = saved,
                history = store.loadCases()
            )
        }
        return saved
    }

    fun loadSavedCase(caseData: CaseData) {
        dismissedMinorAge = null
        _uiState.update {
            it.copy(
                form = caseData,
                errors = FieldErrors(),
                showHistoryDialog = false
            )
        }
    }

    fun deleteSavedCase(id: String) {
        store.deleteCase(id)
        _uiState.update { it.copy(history = store.loadCases()) }
    }

    fun clearForm() {
        guardianTriggerJob?.cancel()
        dismissedMinorAge = null
        _uiState.update {
            it.copy(
                form = CaseData(),
                errors = FieldErrors(),
                lastRawOcrText = "",
                showClearDialog = false,
                pendingSendAfterGuardian = false
            )
        }
    }
}
