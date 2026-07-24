package com.example.ui.screens

import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.ui.MainViewModel
import com.example.ui.components.MangaButton
import com.example.ui.components.MangaPanel
import com.example.ui.theme.InkBlack
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MangaTokens
import com.example.ui.theme.PaperSurface
import com.example.ui.theme.SpotRed
import com.example.util.QrCodeUtils
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun QrScanImportScreen(
    viewModel: MainViewModel,
    onImportSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var uriInputText by remember { mutableStateOf("") }
    val cameraPermissionState = rememberPermissionState(android.Manifest.permission.CAMERA)

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
                val qrText = QrCodeUtils.decodeQrCodeFromBitmap(bitmap)
                if (!qrText.isNullOrEmpty()) {
                    if (viewModel.addServerFromUri(qrText)) {
                        onImportSuccess()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(MangaTokens.GutterMedium)
            .testTag("qr_scan_import_screen")
    ) {
        Text(
            text = "IMPORT V2RAY CONFIG [構成読込]",
            color = InkBlack,
            fontSize = 16.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "Scan QR code or paste V2Ray URI string directly into the terminal",
            color = InkMuted,
            fontSize = 11.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Live Camera Scanner Box
        MangaPanel(
            screentoneDensity = MangaTokens.ScreentoneLight,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (cameraPermissionState.status.isGranted) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .background(PaperSurface)
                            .border(MangaTokens.ContourThick, InkBlack, RoundedCornerShape(0.dp))
                    ) {
                        var isScanningHandled by remember { mutableStateOf(false) }

                        AndroidView(
                            factory = { ctx ->
                                PreviewView(ctx).apply {
                                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                                    cameraProviderFuture.addListener({
                                        val cameraProvider = cameraProviderFuture.get()
                                        val preview = Preview.Builder().build().also {
                                            it.surfaceProvider = surfaceProvider
                                        }
                                        val imageAnalysis = ImageAnalysis.Builder()
                                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                            .build()

                                        imageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(ctx)) { imageProxy ->
                                            if (!isScanningHandled) {
                                                val plane = imageProxy.planes[0]
                                                val buffer = plane.buffer
                                                val data = ByteArray(buffer.remaining())
                                                buffer.get(data)
                                                val width = imageProxy.width
                                                val height = imageProxy.height

                                                try {
                                                    val source = PlanarYUVLuminanceSource(
                                                        data, width, height, 0, 0, width, height, false
                                                    )
                                                    val binaryBitmap = BinaryBitmap(HybridBinarizer(source))
                                                    val result = MultiFormatReader().decode(binaryBitmap)
                                                    val qrText = result.text
                                                    if (!qrText.isNullOrEmpty()) {
                                                        isScanningHandled = true
                                                        ContextCompat.getMainExecutor(ctx).execute {
                                                            if (viewModel.addServerFromUri(qrText)) {
                                                                onImportSuccess()
                                                            } else {
                                                                isScanningHandled = false
                                                            }
                                                        }
                                                    }
                                                } catch (e: Exception) {
                                                    // Frame doesn't contain a valid QR code
                                                }
                                            }
                                            imageProxy.close()
                                        }

                                        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                                        try {
                                            cameraProvider.unbindAll()
                                            cameraProvider.bindToLifecycle(
                                                lifecycleOwner,
                                                cameraSelector,
                                                preview,
                                                imageAnalysis
                                            )
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                        }
                                    }, ContextCompat.getMainExecutor(ctx))
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )

                        // Target Overlay Frame
                        Box(
                            modifier = Modifier
                                .size(150.dp)
                                .border(MangaTokens.ContourThick, SpotRed, RoundedCornerShape(0.dp))
                        )
                    }
                } else {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .background(PaperSurface)
                            .border(MangaTokens.ContourMedium, InkBlack, RoundedCornerShape(0.dp))
                            .padding(14.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = "Camera", tint = InkBlack, modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Camera Permission Required", color = InkBlack, fontSize = 12.sp, fontWeight = FontWeight.Black)
                            Spacer(modifier = Modifier.height(8.dp))
                            MangaButton(
                                text = "GRANT PERMISSION [許可]",
                                onClick = { cameraPermissionState.launchPermissionRequest() }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                MangaButton(
                    text = "GALLERY QR PHOTO [画像選択]",
                    onClick = { photoPickerLauncher.launch("image/*") },
                    isSecondary = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Direct Text URI Import
        MangaPanel(
            screentoneDensity = 0f,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AddLink, contentDescription = "URI", tint = InkBlack, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("PASTE V2RAY URI [手動入力]", color = InkBlack, fontSize = 13.sp, fontWeight = FontWeight.Black)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = uriInputText,
                    onValueChange = { uriInputText = it },
                    placeholder = { Text("vmess://, vless://, trojan://, ss://...", color = InkMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PaperSurface,
                        unfocusedContainerColor = PaperSurface,
                        focusedBorderColor = SpotRed,
                        unfocusedBorderColor = InkBlack,
                        focusedTextColor = InkBlack,
                        unfocusedTextColor = InkBlack
                    ),
                    shape = RoundedCornerShape(0.dp),
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(MangaTokens.ContourMedium, InkBlack, RoundedCornerShape(0.dp))
                        .testTag("paste_uri_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MangaButton(
                        text = "PASTE [貼り付け]",
                        onClick = {
                            val text = clipboardManager.getText()?.text ?: ""
                            if (text.isNotEmpty()) {
                                uriInputText = text
                            }
                        },
                        isSecondary = true,
                        modifier = Modifier.weight(1f)
                    )

                    MangaButton(
                        text = "IMPORT [追加]",
                        onClick = {
                            if (uriInputText.isNotEmpty()) {
                                if (viewModel.addServerFromUri(uriInputText)) {
                                    uriInputText = ""
                                    onImportSuccess()
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
