package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.scanner.BarcodePantryCatalog
import com.example.ui.theme.*
import com.example.ui.viewmodel.ShoppingListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarcodeScannerScreen(
    viewModel: ShoppingListViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    var manualUpc by remember { mutableStateOf("") }
    var scanSuccessMessage by remember { mutableStateOf<String?>(null) }

    // Scanline animation
    val infiniteTransition = rememberInfiniteTransition(label = "scanline")
    val scanlineOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanlineOffset"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Pantry Barcode Scanner",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = ListonicTextPrimary
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ListonicBackground)
            )
        },
        containerColor = ListonicBackground,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(bottom = 60.dp)
        ) {
            // CameraX Viewfinder / Reticle Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF0A0B0D))
                    .border(2.dp, BrandBlue.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    .testTag("camerax_viewfinder_container"),
                contentAlignment = Alignment.Center
            ) {
                if (!hasCameraPermission) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Camera",
                            tint = BrandBlueLight,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "Camera Access for Barcode Scanner",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = ListonicTextPrimary
                        )
                        Button(
                            onClick = { launcher.launch(Manifest.permission.CAMERA) },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text("Enable Camera", fontSize = 12.sp)
                        }
                    }
                } else {
                    // CameraX Preview Feed
                    CameraXPreview(modifier = Modifier.fillMaxSize())

                    // Scanning reticle and laser overlay
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Scan reticle corners
                        Box(
                            modifier = Modifier
                                .size(170.dp, 100.dp)
                                .align(Alignment.Center)
                                .border(2.dp, BrandMint, RoundedCornerShape(10.dp))
                        )

                        // Animated scanning laser line
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.65f)
                                .height(2.5.dp)
                                .align(Alignment.TopCenter)
                                .offset(y = (45 + scanlineOffset * 115).dp)
                                .background(BrandMint)
                        )

                        Text(
                            text = "Point camera at food packaging barcode",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 8.dp)
                        )
                    }
                }
            }

            // Success feedback toast banner
            if (scanSuccessMessage != null) {
                Surface(
                    color = Color(0xFF0F392B),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = BrandMint, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = scanSuccessMessage!!, fontSize = 12.sp, color = Color.White)
                    }
                }
            }

            // Manual UPC input field
            Surface(
                color = ListonicSurface,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = manualUpc,
                        onValueChange = { manualUpc = it },
                        label = { Text("Enter UPC Barcode (12 digits)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandBlue,
                            unfocusedBorderColor = ListonicBorder,
                            focusedTextColor = ListonicTextPrimary,
                            unfocusedTextColor = ListonicTextPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_manual_upc")
                    )

                    Button(
                        onClick = {
                            if (manualUpc.isNotBlank()) {
                                val success = viewModel.addFromBarcode(manualUpc)
                                scanSuccessMessage = if (success) "Added to shopping list!" else "Custom UPC added to list!"
                                manualUpc = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        enabled = manualUpc.isNotBlank(),
                        modifier = Modifier.testTag("btn_scan_upc")
                    ) {
                        Text("Add")
                    }
                }
            }

            // Quick-Scan Pantry Test Items
            Text(
                text = "Tap to Quickly Add Known Pantry Items:",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = ListonicTextSecondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            val pantryList = BarcodePantryCatalog.KNOWN_PRODUCTS.values.toList()

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(pantryList, key = { it.barcode }) { product ->
                    Surface(
                        color = ListonicSurfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pantry_item_${product.barcode}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = product.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ListonicTextPrimary
                                )
                                Text(
                                    text = "UPC: ${product.barcode} • ${product.packageOz} oz ($${String.format("%.2f", product.estimatedPrice)})",
                                    fontSize = 11.sp,
                                    color = ListonicTextMuted
                                )
                            }

                            Button(
                                onClick = {
                                    val success = viewModel.addFromBarcode(product.barcode)
                                    scanSuccessMessage = "Scanned ${product.name} into list!"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandMint, contentColor = Color.Black),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Scan", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CameraXPreview(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }

            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }
                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview
                    )
                } catch (e: Exception) {
                    // Graceful fallback on emulator or devices without camera sensor
                }
            }, ContextCompat.getMainExecutor(ctx))

            previewView
        },
        modifier = modifier
    )
}
