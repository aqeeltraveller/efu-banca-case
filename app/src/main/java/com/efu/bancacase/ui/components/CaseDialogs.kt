package com.efu.bancacase.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.efu.bancacase.model.CaseData
import com.efu.bancacase.ui.strings.AppStrings
import com.efu.bancacase.ui.theme.EfuColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MessagePreviewDialog(
    strings: AppStrings,
    message: String,
    onCopy: () -> Unit,
    onSend: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(20.dp),
            color = EfuColors.CardBg
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = strings.previewTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = EfuColors.TextPrimary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EfuColors.PrimaryLight,
                    border = BorderStroke(1.dp, EfuColors.CardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                ) {
                    Text(
                        text = message,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = EfuColors.TextPrimary,
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onCopy,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.copyText, maxLines = 1)
                    }

                    Button(
                        onClick = onSend,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EfuColors.WhatsAppGreen,
                            contentColor = androidx.compose.ui.graphics.Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.sendWhatsAppBtn, maxLines = 1, fontSize = 12.sp)
                    }
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(strings.closeBtn, color = EfuColors.TextSecondary)
                }
            }
        }
    }
}

@Composable
fun HistoryDialog(
    strings: AppStrings,
    cases: List<CaseData>,
    onLoad: (CaseData) -> Unit,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(20.dp),
            color = EfuColors.CardBg
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = strings.historyTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = EfuColors.TextPrimary
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (cases.isEmpty()) {
                    Text(
                        text = strings.historyEmpty,
                        color = EfuColors.TextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(cases, key = { it.id }) { item ->
                            val stamp = SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.US)
                                .format(Date(item.createdAt))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = EfuColors.SurfaceBg,
                                border = BorderStroke(1.dp, EfuColors.CardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.customerName.ifBlank { "Unnamed Case" },
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp,
                                            color = EfuColors.TextPrimary
                                        )
                                        Text(
                                            text = listOfNotNull(
                                                item.cnicNumber.takeIf { it.isNotBlank() },
                                                item.amount.takeIf { it.isNotBlank() }?.let { "PKR ${item.formattedAmount}" }
                                            ).joinToString(" • "),
                                            fontSize = 12.sp,
                                            color = EfuColors.TextSecondary
                                        )
                                        Text(
                                            text = stamp,
                                            fontSize = 11.sp,
                                            color = EfuColors.TextSecondary.copy(alpha = 0.8f)
                                        )
                                    }

                                    TextButton(onClick = { onLoad(item) }) {
                                        Text(strings.loadCase, color = EfuColors.Primary, fontWeight = FontWeight.SemiBold)
                                    }
                                    IconButton(onClick = { onDelete(item.id) }) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = strings.deleteCase,
                                            tint = EfuColors.ErrorRed,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(strings.closeBtn)
                }
            }
        }
    }
}

@Composable
fun RawOcrTextDialog(
    strings: AppStrings,
    rawText: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.rawTextTitle, fontWeight = FontWeight.Bold) },
        text = {
            Text(
                text = rawText,
                fontSize = 12.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
                    .background(EfuColors.SurfaceBg, RoundedCornerShape(10.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(10.dp)
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.closeBtn)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaseDatePickerDialog(
    onDateSelected: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val pickerState = rememberDatePickerState()
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = pickerState.selectedDateMillis
                    if (millis != null) onDateSelected(millis) else onDismiss()
                }
            ) {
                Text("OK", color = EfuColors.Primary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = EfuColors.TextSecondary)
            }
        }
    ) {
        DatePicker(state = pickerState)
    }
}
