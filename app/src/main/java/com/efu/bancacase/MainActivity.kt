package com.efu.bancacase

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.efu.bancacase.model.AppLanguage
import com.efu.bancacase.ocr.CnicScannerScreen
import com.efu.bancacase.ocr.recognizeFromUri
import com.efu.bancacase.ui.CaseFormScreen
import com.efu.bancacase.ui.CaseViewModel
import com.efu.bancacase.ui.strings.stringsFor
import com.efu.bancacase.ui.theme.EfuBancaCaseTheme
import com.efu.bancacase.util.WhatsAppShare
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            EfuBancaCaseTheme {
                val context = LocalContext.current
                val viewModel: CaseViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val strings = remember(uiState.language) { stringsFor(uiState.language) }
                val layoutDirection = if (uiState.language == AppLanguage.URDU) {
                    LayoutDirection.Rtl
                } else {
                    LayoutDirection.Ltr
                }

                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()

                fun showSnack(msg: String) {
                    scope.launch { snackbarHostState.showSnackbar(msg) }
                }

                val galleryLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.PickVisualMedia()
                ) { uri ->
                    if (uri != null) {
                        viewModel.setScannerVisible(false)
                        viewModel.setScanningGallery(true)
                        recognizeFromUri(
                            context = context,
                            uri = uri,
                            onSuccess = { parsed ->
                                viewModel.applyOcrResult(parsed)
                                if (parsed.fieldsFoundCount > 0) {
                                    showSnack(strings.scanSuccess(parsed.fieldsFoundCount))
                                } else {
                                    showSnack(strings.scanNoFields)
                                }
                            },
                            onFailure = {
                                viewModel.setScanningGallery(false)
                                showSnack(strings.scanFailed)
                            }
                        )
                    }
                }

                val cameraPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { granted ->
                    if (granted) {
                        viewModel.setScannerVisible(true)
                    } else {
                        showSnack(strings.cameraPermissionDenied)
                    }
                }

                fun openCameraScanner() {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        viewModel.setScannerVisible(true)
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }

                fun sendCaseToWhatsApp() {
                    val saved = viewModel.persistCurrentCase()
                    val message = WhatsAppShare.buildMessage(saved, uiState.language)
                    WhatsAppShare.shareToWhatsApp(
                        context = context,
                        message = message,
                        chooserTitle = strings.whatsappChooser
                    )
                }

                CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                    if (uiState.showScanner) {
                        CnicScannerScreen(
                            strings = strings,
                            onResult = { parsed ->
                                viewModel.applyOcrResult(parsed)
                                if (parsed.fieldsFoundCount > 0) {
                                    showSnack(strings.scanSuccess(parsed.fieldsFoundCount))
                                } else {
                                    showSnack(strings.scanNoFields)
                                }
                            },
                            onPickGallery = {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onError = { errMsg ->
                                viewModel.setScannerVisible(false)
                                showSnack(errMsg)
                            },
                            onClose = { viewModel.setScannerVisible(false) }
                        )
                    } else {
                        CaseFormScreen(
                            uiState = uiState,
                            strings = strings,
                            snackbarHostState = snackbarHostState,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onScanCamera = ::openCameraScanner,
                            onPickGallery = {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onSendWhatsApp = ::sendCaseToWhatsApp,
                            onCopyMessage = { message ->
                                WhatsAppShare.copyToClipboard(context, strings.appTitle, message)
                                showSnack(strings.copiedToast)
                            },
                            buildPreviewMessage = {
                                WhatsAppShare.buildMessage(uiState.form, uiState.language)
                            },
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }
}
