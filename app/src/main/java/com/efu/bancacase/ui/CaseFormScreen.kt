package com.efu.bancacase.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efu.bancacase.model.FormatUtils
import com.efu.bancacase.ui.components.CaseDatePickerDialog
import com.efu.bancacase.ui.components.CaseTextField
import com.efu.bancacase.ui.components.CnicScanHeroCard
import com.efu.bancacase.ui.components.DateTextField
import com.efu.bancacase.ui.components.DropdownTextField
import com.efu.bancacase.ui.components.FormSectionCard
import com.efu.bancacase.ui.components.GuardianDialog
import com.efu.bancacase.ui.components.HistoryDialog
import com.efu.bancacase.ui.components.MessagePreviewDialog
import com.efu.bancacase.ui.components.PaymentModeSelector
import com.efu.bancacase.ui.components.RawOcrTextDialog
import com.efu.bancacase.ui.strings.AppStrings
import com.efu.bancacase.ui.theme.EfuColors
import kotlinx.coroutines.launch

private enum class ActiveDatePicker {
    CUSTOMER_DOB,
    ISSUE_DATE,
    EXPIRY_DATE,
    NOMINEE_DOB
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaseFormScreen(
    uiState: MainUiState,
    strings: AppStrings,
    snackbarHostState: SnackbarHostState,
    onToggleLanguage: () -> Unit,
    onScanCamera: () -> Unit,
    onPickGallery: () -> Unit,
    onSendWhatsApp: () -> Unit,
    onCopyMessage: (String) -> Unit,
    buildPreviewMessage: () -> String,
    viewModel: CaseViewModel
) {
    val form = uiState.form
    val errors = uiState.errors
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    var activeDatePicker by remember { mutableStateOf<ActiveDatePicker?>(null) }

    Scaffold(
        containerColor = EfuColors.SurfaceBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = strings.appTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            maxLines = 1
                        )
                        Text(
                            text = strings.appSubtitle,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = EfuColors.Primary,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    // Bilingual Urdu / English toggle pill
                    Surface(
                        onClick = onToggleLanguage,
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = strings.languageSwitchLabel,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    IconButton(onClick = { viewModel.setHistoryVisible(true) }) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = strings.historyTitle
                        )
                    }
                    IconButton(onClick = { viewModel.setClearDialogVisible(true) }) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = strings.clearTitle
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = Color.White,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, EfuColors.CardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { viewModel.setPreviewVisible(true) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EfuColors.Primary),
                        modifier = Modifier.height(50.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = null,
                            tint = EfuColors.Primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.previewBtn,
                            color = EfuColors.Primary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }

                    Button(
                        onClick = {
                            if (viewModel.validateBeforeSend()) {
                                onSendWhatsApp()
                            } else if (uiState.form.isNomineeMinor && !uiState.form.isGuardianComplete && !uiState.errors.hasAny) {
                                // Guardian modal opens automatically via ViewModel
                            } else {
                                scope.launch { scrollState.animateScrollTo(0) }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EfuColors.WhatsAppGreen,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.sendWhatsAppBtn,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Validation summary banner
            AnimatedVisibility(visible = errors.hasAny) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EfuColors.ErrorBg,
                    border = BorderStroke(1.dp, EfuColors.ErrorRed.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = null,
                            tint = EfuColors.ErrorRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.validationBanner,
                            color = EfuColors.ErrorRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // CNIC Scan Hero Card
            CnicScanHeroCard(
                strings = strings,
                isScanningGallery = uiState.isScanningGallery,
                hasRawOcrText = uiState.lastRawOcrText.isNotBlank(),
                onScanCamera = onScanCamera,
                onPickGallery = onPickGallery,
                onViewRawText = { viewModel.setRawOcrDialogVisible(true) }
            )

            // Section 1: Customer & CNIC Details
            FormSectionCard(
                title = strings.sectionCustomer,
                icon = Icons.Default.Person
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CaseTextField(
                        value = form.customerName,
                        onValueChange = viewModel::updateCustomerName,
                        label = strings.customerName,
                        isError = errors.customerName,
                        errorText = strings.errCustomerName
                    )

                    CaseTextField(
                        value = form.cnicNumber,
                        onValueChange = viewModel::updateCnic,
                        label = strings.cnicNumber,
                        isError = errors.cnicNumber,
                        errorText = strings.errCnic,
                        keyboardType = KeyboardType.Number
                    )

                    DateTextField(
                        value = form.dateOfBirth,
                        onValueChange = viewModel::updateDob,
                        label = strings.dateOfBirth,
                        onPickDate = { activeDatePicker = ActiveDatePicker.CUSTOMER_DOB },
                        isError = errors.dateOfBirth,
                        errorText = strings.errDob
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DateTextField(
                            value = form.dateOfIssue,
                            onValueChange = viewModel::updateDateOfIssue,
                            label = strings.dateOfIssue,
                            onPickDate = { activeDatePicker = ActiveDatePicker.ISSUE_DATE },
                            modifier = Modifier.weight(1f)
                        )
                        DateTextField(
                            value = form.dateOfExpiry,
                            onValueChange = viewModel::updateDateOfExpiry,
                            label = strings.dateOfExpiry,
                            onPickDate = { activeDatePicker = ActiveDatePicker.EXPIRY_DATE },
                            warningText = if (form.isCnicExpired) strings.cnicExpiredWarning else null,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    CaseTextField(
                        value = form.mobileNumber,
                        onValueChange = viewModel::updateMobile,
                        label = strings.mobileNumber,
                        isError = errors.mobileNumber,
                        errorText = strings.errMobile,
                        keyboardType = KeyboardType.Phone
                    )

                    CaseTextField(
                        value = form.accountNumber,
                        onValueChange = viewModel::updateAccountNumber,
                        label = strings.accountNumber,
                        isError = errors.accountNumber,
                        errorText = strings.errAccount
                    )
                }
            }

            // Section 2: Branch & Plan Details
            FormSectionCard(
                title = strings.sectionPlan,
                icon = Icons.Default.AccountBalance
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CaseTextField(
                        value = form.branchName,
                        onValueChange = viewModel::updateBranchName,
                        label = strings.branchName,
                        isError = errors.branchName,
                        errorText = strings.errBranch
                    )

                    DropdownTextField(
                        value = form.planName,
                        onValueChange = viewModel::updatePlanName,
                        label = strings.planName,
                        options = strings.planSuggestions,
                        readOnly = false
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CaseTextField(
                            value = form.amount,
                            onValueChange = viewModel::updateAmount,
                            label = strings.amount,
                            isError = errors.amount,
                            errorText = strings.errAmount,
                            helperText = FormatUtils.formatAmountDisplay(form.amount)
                                .takeIf { it.isNotBlank() }
                                ?.let { "PKR $it" },
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1.4f)
                        )
                        CaseTextField(
                            value = form.planTerm,
                            onValueChange = viewModel::updatePlanTerm,
                            label = strings.planTerm,
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    PaymentModeSelector(
                        label = strings.paymentMode,
                        modes = strings.paymentModes,
                        selectedMode = form.paymentMode,
                        onSelect = viewModel::updatePaymentMode
                    )
                }
            }

            // Section 3: Nominee Details + Auto Minor Guardian Trigger
            FormSectionCard(
                title = strings.sectionNominee,
                icon = Icons.Default.Group
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    CaseTextField(
                        value = form.nomineeName,
                        onValueChange = viewModel::updateNomineeName,
                        label = strings.nomineeName,
                        isError = errors.nomineeName,
                        errorText = strings.errNomineeName
                    )

                    DropdownTextField(
                        value = form.nomineeRelation,
                        onValueChange = viewModel::updateNomineeRelation,
                        label = strings.nomineeRelation,
                        options = strings.nomineeRelations,
                        readOnly = false
                    )

                    CaseTextField(
                        value = form.nomineeCnic,
                        onValueChange = viewModel::updateNomineeCnic,
                        label = strings.nomineeCnic,
                        keyboardType = KeyboardType.Number
                    )

                    CaseTextField(
                        value = form.nomineeAge,
                        onValueChange = viewModel::updateNomineeAge,
                        label = strings.nomineeAge,
                        isError = errors.nomineeAge,
                        errorText = strings.errNomineeAge,
                        helperText = strings.pickDateHint,
                        keyboardType = KeyboardType.Number,
                        trailingIcon = {
                            IconButton(onClick = { activeDatePicker = ActiveDatePicker.NOMINEE_DOB }) {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = strings.pickDateHint,
                                    tint = EfuColors.Primary
                                )
                            }
                        }
                    )

                    // Minor nominee warning OR saved guardian summary card
                    AnimatedVisibility(visible = form.isNomineeMinor) {
                        if (form.isGuardianComplete) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = EfuColors.PrimaryLight,
                                border = BorderStroke(1.dp, EfuColors.Primary.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = EfuColors.Primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = strings.guardianCardTitle,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = EfuColors.PrimaryDark
                                        )
                                        Text(
                                            text = "${form.guardianName} (${form.guardianRelation})",
                                            fontSize = 13.sp,
                                            color = EfuColors.TextPrimary
                                        )
                                        if (form.guardianCnic.isNotBlank() || form.guardianMobile.isNotBlank()) {
                                            Text(
                                                text = listOf(form.guardianCnic, form.guardianMobile)
                                                    .filter { it.isNotBlank() }
                                                    .joinToString(" • "),
                                                fontSize = 11.sp,
                                                color = EfuColors.TextSecondary
                                            )
                                        }
                                    }
                                    TextButton(onClick = { viewModel.openGuardianDialog() }) {
                                        Text(
                                            text = strings.editGuardianBtn,
                                            color = EfuColors.Primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = EfuColors.WarningBg,
                                border = BorderStroke(1.dp, EfuColors.WarningBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.WarningAmber,
                                            contentDescription = null,
                                            tint = EfuColors.WarningText,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = strings.minorWarningTitle,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = EfuColors.WarningText
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = strings.minorWarningDesc,
                                        fontSize = 12.sp,
                                        color = EfuColors.WarningText.copy(alpha = 0.9f)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = { viewModel.openGuardianDialog() },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = EfuColors.WarningText,
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Shield,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.addGuardianBtn, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    // Active DatePicker Dialog
    activeDatePicker?.let { picker ->
        CaseDatePickerDialog(
            onDateSelected = { millis ->
                when (picker) {
                    ActiveDatePicker.CUSTOMER_DOB -> viewModel.updateDobFromPicker(millis)
                    ActiveDatePicker.ISSUE_DATE -> viewModel.updateDateOfIssueFromPicker(millis)
                    ActiveDatePicker.EXPIRY_DATE -> viewModel.updateDateOfExpiryFromPicker(millis)
                    ActiveDatePicker.NOMINEE_DOB -> viewModel.updateNomineeAgeFromDob(millis)
                }
                activeDatePicker = null
            },
            onDismiss = { activeDatePicker = null }
        )
    }

    // Guardian Modal Dialog (opens automatically when nominee age < 18)
    if (uiState.showGuardianDialog) {
        GuardianDialog(
            strings = strings,
            initialName = form.guardianName,
            initialRelation = form.guardianRelation,
            initialCnic = form.guardianCnic,
            initialMobile = form.guardianMobile,
            nomineeAge = form.nomineeAge,
            onSave = { name, relation, cnic, mobile ->
                viewModel.saveGuardian(
                    name = name,
                    relation = relation,
                    cnic = cnic,
                    mobile = mobile,
                    onContinueSend = onSendWhatsApp
                )
            },
            onDismiss = { viewModel.dismissGuardianDialog() }
        )
    }

    // WhatsApp Message Preview Dialog
    if (uiState.showPreviewDialog) {
        val message = buildPreviewMessage()
        MessagePreviewDialog(
            strings = strings,
            message = message,
            onCopy = { onCopyMessage(message) },
            onSend = {
                viewModel.setPreviewVisible(false)
                if (viewModel.validateBeforeSend()) {
                    onSendWhatsApp()
                }
            },
            onDismiss = { viewModel.setPreviewVisible(false) }
        )
    }

    // Recent Cases History Dialog
    if (uiState.showHistoryDialog) {
        HistoryDialog(
            strings = strings,
            cases = uiState.history,
            onLoad = viewModel::loadSavedCase,
            onDelete = viewModel::deleteSavedCase,
            onDismiss = { viewModel.setHistoryVisible(false) }
        )
    }

    // Raw OCR Text Dialog
    if (uiState.showRawOcrDialog) {
        RawOcrTextDialog(
            strings = strings,
            rawText = uiState.lastRawOcrText,
            onDismiss = { viewModel.setRawOcrDialogVisible(false) }
        )
    }

    // Clear Form Confirmation
    if (uiState.showClearDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.setClearDialogVisible(false) },
            title = { Text(strings.clearTitle, fontWeight = FontWeight.Bold) },
            text = { Text(strings.clearMessage) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearForm() }) {
                    Text(strings.clearConfirm, color = EfuColors.ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.setClearDialogVisible(false) }) {
                    Text(strings.cancelBtn, color = EfuColors.TextSecondary)
                }
            }
        )
    }
}
