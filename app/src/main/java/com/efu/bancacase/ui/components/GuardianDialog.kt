package com.efu.bancacase.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.efu.bancacase.model.FormatUtils
import com.efu.bancacase.ui.strings.AppStrings
import com.efu.bancacase.ui.theme.EfuColors

/**
 * Prominent modal window that automatically opens whenever nominee age < 18.
 */
@Composable
fun GuardianDialog(
    strings: AppStrings,
    initialName: String,
    initialRelation: String,
    initialCnic: String,
    initialMobile: String,
    nomineeAge: String,
    onSave: (name: String, relation: String, cnic: String, mobile: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var relation by remember(initialRelation) { mutableStateOf(initialRelation) }
    var cnic by remember(initialCnic) { mutableStateOf(initialCnic) }
    var mobile by remember(initialMobile) { mutableStateOf(initialMobile) }
    var showError by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(20.dp),
            color = EfuColors.CardBg,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Surface(
                    color = EfuColors.WarningBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = null,
                            tint = EfuColors.WarningText,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = strings.guardianDialogTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = EfuColors.WarningText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${strings.guardianDialogSubtitle} (${nomineeAge} ${strings.yearsSuffix})",
                                fontSize = 12.sp,
                                color = EfuColors.WarningText.copy(alpha = 0.9f),
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                CaseTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        showError = false
                    },
                    label = strings.guardianName,
                    isError = showError && name.isBlank()
                )

                Spacer(modifier = Modifier.height(12.dp))

                DropdownTextField(
                    value = relation,
                    onValueChange = {
                        relation = it
                        showError = false
                    },
                    label = strings.guardianRelation,
                    options = strings.guardianRelations,
                    isError = showError && relation.isBlank(),
                    readOnly = false
                )

                Spacer(modifier = Modifier.height(12.dp))

                CaseTextField(
                    value = cnic,
                    onValueChange = { cnic = FormatUtils.formatCnicInput(it) },
                    label = strings.guardianCnic,
                    keyboardType = KeyboardType.Number
                )

                Spacer(modifier = Modifier.height(12.dp))

                CaseTextField(
                    value = mobile,
                    onValueChange = { mobile = FormatUtils.formatMobileInput(it) },
                    label = strings.guardianMobile,
                    keyboardType = KeyboardType.Phone
                )

                if (showError) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = strings.guardianRequiredError,
                        color = EfuColors.ErrorRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(strings.cancelBtn, color = EfuColors.TextSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isBlank() || relation.isBlank()) {
                                showError = true
                            } else {
                                onSave(name, relation, cnic, mobile)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EfuColors.Primary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.saveGuardianBtn, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
