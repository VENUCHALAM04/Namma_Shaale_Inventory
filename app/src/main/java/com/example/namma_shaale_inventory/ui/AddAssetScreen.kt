package com.example.namma_shaale_inventory.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.namma_shaale_inventory.R
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAssetScreen(
    viewModel: InventoryViewModel,
    onBack: () -> Unit,
    onAssetAdded: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var uid by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Lab") }
    var value by remember { mutableStateOf("") }
    var finalImagePath by remember { mutableStateOf<String?>(null) }

    // Validation States
    var nameError by remember { mutableStateOf<String?>(null) }
    var uidError by remember { mutableStateOf<String?>(null) }
    var photoError by remember { mutableStateOf(false) }
    var valueError by remember { mutableStateOf<String?>(null) }
    
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    
    val tempFile = remember {
        File(context.cacheDir, "temp_capture.jpg")
    }
    val tempUri = remember {
        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            val savedPath = ImageUtils.saveAndResizeImage(context, tempUri)
            finalImagePath = savedPath
            photoError = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch(tempUri)
        } else {
            Toast.makeText(context, "Camera permission is required to take photos", Toast.LENGTH_SHORT).show()
        }
    }

    val categories = listOf("Lab", "Sports", "ICT", "Furniture")
    var expanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.add_asset)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Photo Section with Validation Feedback
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (photoError) Color(0xFFFFEBEE) else Color(0xFFF3F4F6))
                    .then(
                        if (photoError) Modifier.background(Color.Red.copy(alpha = 0.05f)) else Modifier
                    )
                    .clickable {
                        when (PackageManager.PERMISSION_GRANTED) {
                            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) -> {
                                cameraLauncher.launch(tempUri)
                            }
                            else -> {
                                permissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (finalImagePath != null) {
                    AsyncImage(
                        model = finalImagePath,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            if (photoError) Icons.Default.Error else Icons.Default.CameraAlt, 
                            contentDescription = null, 
                            modifier = Modifier.size(48.dp),
                            tint = if (photoError) Color.Red else Color.Gray
                        )
                        Text(
                            text = if (photoError) "Visual Proof (Photo) is Required!" else stringResource(R.string.capture_proof),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (photoError) Color.Red else Color.Gray,
                            fontWeight = if (photoError) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { 
                    name = it
                    nameError = null
                },
                label = { Text(stringResource(R.string.asset_name)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                isError = nameError != null,
                supportingText = {
                    if (nameError != null) {
                        Text(nameError!!, color = MaterialTheme.colorScheme.error)
                    }
                }
            )

            OutlinedTextField(
                value = uid,
                onValueChange = { 
                    uid = it
                    uidError = null
                },
                label = { Text(stringResource(R.string.serial_number)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                isError = uidError != null,
                supportingText = {
                    if (uidError != null) {
                        Text(uidError!!, color = MaterialTheme.colorScheme.error)
                    }
                }
            )

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.category)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    categories.forEach { selectionOption ->
                        DropdownMenuItem(
                            text = { Text(selectionOption) },
                            onClick = {
                                category = selectionOption
                                expanded = false
                                uidError = null
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = value,
                onValueChange = { 
                    value = it
                    valueError = null
                },
                label = { Text(stringResource(R.string.estimated_value)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                isError = valueError != null,
                supportingText = {
                    if (valueError != null) {
                        Text(valueError!!, color = MaterialTheme.colorScheme.error)
                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    scope.launch {
                        val isNameBlank = name.trim().isBlank()
                        val isUidBlank = uid.trim().isBlank()
                        val isPhotoMissing = finalImagePath == null
                        val parsedValue = value.toDoubleOrNull()
                        val isValueInvalid = value.isNotBlank() && parsedValue == null
                        
                        if (isNameBlank) nameError = "Asset name is required"
                        if (isPhotoMissing) photoError = true
                        if (isValueInvalid) valueError = "Enter a valid numeric amount (e.g. 1500.00)"
                        
                        if (isUidBlank) {
                            uidError = "Unique Serial Number / Govt Tag is required"
                        } else {
                            // FR-1.1: Serial Number + Category must be a unique pair.
                            val isUnique = viewModel.isUidUnique(uid.trim(), category)
                            if (!isUnique) {
                                uidError = "Asset with this UID already exists in $category"
                            }
                        }

                        if (!isNameBlank && uidError == null && !isPhotoMissing && !isValueInvalid) {
                            viewModel.addAsset(
                                name = name.trim(),
                                uid = uid.trim(),
                                category = category,
                                imagePath = finalImagePath,
                                value = parsedValue ?: 0.0
                            )
                            onAssetAdded()
                        } else {
                            Toast.makeText(context, "Please correct the errors above", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (nameError != null || uidError != null || photoError) Color.Gray else Color(0xFF6366F1)
                )
            ) {
                Text(stringResource(R.string.register_asset), fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
