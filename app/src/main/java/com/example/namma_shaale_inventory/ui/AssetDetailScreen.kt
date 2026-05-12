package com.example.namma_shaale_inventory.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.namma_shaale_inventory.R
import com.example.namma_shaale_inventory.data.Asset
import com.example.namma_shaale_inventory.data.AssetStatus
import com.example.namma_shaale_inventory.data.AuditLog
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssetDetailScreen(
    assetId: Long,
    viewModel: InventoryViewModel,
    onBack: () -> Unit
) {
    val assetWithLogs by viewModel.getAssetWithLogs(assetId).collectAsState(initial = null)
    val asset = assetWithLogs?.asset
    val logs = assetWithLogs?.logs?.sortedByDescending { it.timestamp } ?: emptyList()
    
    var showLogDialog by remember { mutableStateOf(false) }
    var showDecommissionDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Asset Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showLogDialog = true }) {
                        Icon(Icons.Default.AddComment, contentDescription = "Add Log")
                    }
                    IconButton(onClick = { showDecommissionDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.decommission), tint = Color.Red)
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
        ) {
            if (asset != null) {
                AsyncImage(
                    model = asset.imagePath,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.LightGray),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(text = asset.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(text = "UID: ${asset.uid}", color = Color.Gray)
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Surface(
                    color = Color(0xFFE0E7FF),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = asset.category,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        color = Color(0xFF6366F1),
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.History, contentDescription = null, tint = Color.Gray)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.condition_history), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(logs) { log ->
                        LogItem(log)
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }
    }
    
    if (showLogDialog && asset != null) {
        AddLogDialog(
            onDismiss = { showLogDialog = false },
            onConfirm = { status, remark ->
                viewModel.commitBulkAudit(mapOf(asset.id to status), mapOf(asset.id to remark))
                showLogDialog = false
            },
            currentStatus = asset.currentStatus
        )
    }

    if (showDecommissionDialog && asset != null) {
        DecommissionDialog(
            onDismiss = { showDecommissionDialog = false },
            onConfirm = { reason ->
                viewModel.decommissionAsset(asset, reason)
                showDecommissionDialog = false
                onBack()
            }
        )
    }
}

@Composable
fun DecommissionDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var reason by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Disposed") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Decommission Asset") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Select decommissioning type and provide a reason.")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == "Disposed",
                        onClick = { type = "Disposed" },
                        label = { Text("Disposed") }
                    )
                    FilterChip(
                        selected = type == "Returned",
                        onClick = { type = "Returned" },
                        label = { Text("Returned") }
                    )
                }
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Required Reason") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm("$type: $reason") },
                enabled = reason.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                Text("Decommission")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AddLogDialog(
    onDismiss: () -> Unit,
    onConfirm: (AssetStatus, String) -> Unit,
    currentStatus: AssetStatus
) {
    var status by remember { mutableStateOf(currentStatus) }
    var remark by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Issue / Condition") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Update current status and add details.")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusButton(AssetStatus.GREEN, status == AssetStatus.GREEN, { status = AssetStatus.GREEN }, Modifier.weight(1f))
                    StatusButton(AssetStatus.YELLOW, status == AssetStatus.YELLOW, { status = AssetStatus.YELLOW }, Modifier.weight(1f))
                    StatusButton(AssetStatus.RED, status == AssetStatus.RED, { status = AssetStatus.RED }, Modifier.weight(1f))
                }
                OutlinedTextField(
                    value = remark,
                    onValueChange = { remark = it },
                    label = { Text("Issue Detail / Remark") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(status, remark) }) {
                Text("Save Log")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun LogItem(log: AuditLog) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    val dateString = dateFormat.format(Date(log.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusIndicator(status = log.status)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = "Status: ${log.status.name}", fontWeight = FontWeight.Bold)
                Text(text = dateString, color = Color.Gray, fontSize = 12.sp)
                if (!log.remarks.isNullOrBlank()) {
                    Text(text = "Remark: ${log.remarks}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
