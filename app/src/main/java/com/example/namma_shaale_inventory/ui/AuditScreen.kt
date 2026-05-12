package com.example.namma_shaale_inventory.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.namma_shaale_inventory.R
import com.example.namma_shaale_inventory.data.Asset
import com.example.namma_shaale_inventory.data.AssetStatus

@Composable
fun AuditScreen(
    viewModel: InventoryViewModel,
    onAuditCommitted: () -> Unit,
    onCancel: () -> Unit
) {
    val assets by viewModel.assets.collectAsState()
    val auditStates = remember { mutableStateMapOf<Long, AssetStatus>() }
    val remarks = remember { mutableStateMapOf<Long, String>() }
    val haptic = LocalHapticFeedback.current

    // Initialize audit states with current status
    LaunchedEffect(assets) {
        assets.forEach { asset ->
            if (!auditStates.containsKey(asset.id)) {
                auditStates[asset.id] = asset.currentStatus
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = stringResource(R.string.audit),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Perform the monthly condition health check",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TextButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            ) {
                Text(text = stringResource(R.string.cancel), color = Color.Gray, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = {
                    viewModel.commitBulkAudit(auditStates, remarks)
                    onAuditCommitted()
                },
                modifier = Modifier.weight(1.5f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.commit_audit))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LinearProgressIndicator(
            progress = { if (assets.isNotEmpty()) auditStates.size.toFloat() / assets.size else 0f },
            modifier = Modifier.fillMaxWidth().height(8.dp).background(Color(0xFFF3F4F6), RoundedCornerShape(4.dp)),
            color = Color(0xFF6366F1),
            trackColor = Color.Transparent
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(assets) { asset ->
                AuditItem(
                    asset = asset,
                    selectedStatus = auditStates[asset.id] ?: asset.currentStatus,
                    onStatusChange = { 
                        auditStates[asset.id] = it
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                    remark = remarks[asset.id] ?: "",
                    onRemarkChange = { remarks[asset.id] = it }
                )
            }
        }
    }
}

@Composable
fun AuditItem(
    asset: Asset,
    selectedStatus: AssetStatus,
    onStatusChange: (AssetStatus) -> Unit,
    remark: String,
    onRemarkChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = asset.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(text = "UID: ${asset.uid}", color = Color.Gray, fontSize = 14.sp)
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusButton(
                    status = AssetStatus.GREEN,
                    isSelected = selectedStatus == AssetStatus.GREEN,
                    onClick = { onStatusChange(AssetStatus.GREEN) },
                    modifier = Modifier.weight(1f)
                )
                StatusButton(
                    status = AssetStatus.YELLOW,
                    isSelected = selectedStatus == AssetStatus.YELLOW,
                    onClick = { onStatusChange(AssetStatus.YELLOW) },
                    modifier = Modifier.weight(1f)
                )
                StatusButton(
                    status = AssetStatus.RED,
                    isSelected = selectedStatus == AssetStatus.RED,
                    onClick = { onStatusChange(AssetStatus.RED) },
                    modifier = Modifier.weight(1f)
                )
            }

            if (selectedStatus != AssetStatus.GREEN) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = remark,
                    onValueChange = onRemarkChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Add a remark...") },
                    textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
                    shape = RoundedCornerShape(8.dp)
                )
            }
        }
    }
}

@Composable
fun StatusButton(
    status: AssetStatus,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = when (status) {
        AssetStatus.GREEN -> Color(0xFF22C55E)
        AssetStatus.YELLOW -> Color(0xFFEAB308)
        AssetStatus.RED -> Color(0xFFEF4444)
    }

    Button(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) color else color.copy(alpha = 0.1f),
            contentColor = if (isSelected) Color.White else color
        ),
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(text = status.name, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
