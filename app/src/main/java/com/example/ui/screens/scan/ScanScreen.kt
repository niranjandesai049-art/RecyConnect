package com.example.ui.screens.scan

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.viewmodel.ScanState
import com.example.viewmodel.ScanViewModel

@Composable
fun ScanScreen(scanViewModel: ScanViewModel = viewModel()) {
    val context = LocalContext.current
    val scanState by scanViewModel.scanState.collectAsState()
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            selectedBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, it))
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(context.contentResolver, it)
            }
            selectedBitmap?.let { bitmap ->
                scanViewModel.analyzeImage(bitmap, context.cacheDir)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "AI Waste Scanner",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        when (val state = scanState) {
            is ScanState.Idle -> {
                Button(
                    onClick = { /* TODO: Launch Camera */ },
                    modifier = Modifier.fillMaxWidth().height(64.dp).padding(bottom = 16.dp)
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Take Photo")
                }
                
                OutlinedButton(
                    onClick = { galleryLauncher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Upload from Gallery")
                }
            }
            is ScanState.Analyzing -> {
                selectedBitmap?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = "Selected Image",
                        modifier = Modifier.size(200.dp).padding(bottom = 16.dp)
                    )
                }
                CircularProgressIndicator()
                Text("Analyzing recyclable material...", modifier = Modifier.padding(top = 16.dp))
            }
            is ScanState.Success -> {
                selectedBitmap?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = "Selected Image",
                        modifier = Modifier.size(200.dp).padding(bottom = 16.dp)
                    )
                }
                
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Category: ${state.result.category}", style = MaterialTheme.typography.titleMedium)
                        Text("Confidence: ${state.result.confidence}%", style = MaterialTheme.typography.bodyMedium)
                        Text("Recyclability: ${state.result.recyclability}", style = MaterialTheme.typography.bodyMedium)
                        Text("Estimated Quantity: ${state.result.quantity}", style = MaterialTheme.typography.bodyMedium)
                    }
                }

                if (state.result.confidence < 80.0) {
                    Text(
                        text = "We're not fully sure what this material is.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }
                
                Button(
                    onClick = { /* TODO: Request Pickup Flow */ },
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text("Request Pickup")
                }
                
                TextButton(
                    onClick = { 
                        selectedImageUri = null
                        selectedBitmap = null
                        scanViewModel.reset()
                    },
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text("Retake Photo")
                }
            }
            is ScanState.Error -> {
                Text(
                    text = "Something went wrong.",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = "We couldn't analyze the image right now.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
                )
                
                Button(
                    onClick = { 
                        selectedBitmap?.let { scanViewModel.analyzeImage(it, context.cacheDir) }
                    },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Text("Retry")
                }
                
                OutlinedButton(
                    onClick = { 
                        selectedImageUri = null
                        selectedBitmap = null
                        scanViewModel.reset()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Choose another photo")
                }
            }
        }
    }
}
