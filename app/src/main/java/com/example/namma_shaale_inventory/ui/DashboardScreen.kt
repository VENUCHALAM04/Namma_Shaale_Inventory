package com.example.namma_shaale_inventory.ui

import android.content.Intent
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.os.LocaleListCompat
import com.example.namma_shaale_inventory.R
import com.example.namma_shaale_inventory.data.AssetStatus

@Composable
fun DashboardScreen(
    viewModel: InventoryViewModel,
    onStartAudit: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val assets by viewModel.assets.collectAsState()
    val overdueCount by viewModel.overdueAuditCount.collectAsState()
    val context = LocalContext.current
    
    val totalAssets = assets.size
    val workingAssets = assets.count { it.currentStatus == AssetStatus.GREEN }
    val needsRepairAssets = assets.count { it.currentStatus != AssetStatus.GREEN }
    val brokenAssets = assets.count { it.currentStatus == AssetStatus.RED }
    
    val healthScore = if (totalAssets > 0) {
        (workingAssets.toFloat() / totalAssets.toFloat() * 100).toInt()
    } else 0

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
                    text = stringResource(R.string.dashboard),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.dashboard_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
            
            Row {
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings")
                }
                IconButton(onClick = {
                    val pdfUri = PdfReportGenerator.generateInventoryReport(
                        context = context,
                        assets = assets,
                        healthScore = healthScore,
                        totalAssets = totalAssets,
                        workingAssets = workingAssets,
                        brokenAssets = brokenAssets,
                        needsRepairAssets = needsRepairAssets,
                        overdueCount = overdueCount
                    )
                    
                    if (pdfUri != null) {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/pdf"
                            putExtra(Intent.EXTRA_STREAM, pdfUri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Inventory Report"))
                    }
                }) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = "Generate PDF Report", tint = Color(0xFFEF4444))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // FR-3.2: Alerting System
        AnimatedVisibility(visible = overdueCount > 0) {
            Surface(
                color = Color(0xFFFFEBEE),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color.Red)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.overdue_alert, overdueCount),
                        color = Color.Red,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 5.1 Dashboard UI: Top Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF6366F1))
        ) {
            Column(
                modifier = Modifier.padding(24.dp).fillMaxSize(),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Health Score",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$healthScore%",
                        color = Color.White,
                        fontSize = 72.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = Color.Green,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 5.1 Dashboard UI: Stats Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatBoxSmall(label = "Total", value = totalAssets.toString(), modifier = Modifier.weight(1f))
            StatBoxSmall(label = "Working", value = workingAssets.toString(), modifier = Modifier.weight(1f))
            StatBoxSmall(label = "Broken", value = brokenAssets.toString(), modifier = Modifier.weight(1f), color = Color(0xFFEF4444))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // FR-2.1: Start Monthly Audit CTA
        Button(
            onClick = onStartAudit,
            modifier = Modifier.fillMaxWidth().height(64.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.Assignment, contentDescription = null)
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = stringResource(R.string.start_audit), fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Language Toggle (as specified in 6.3 and screenshot)
        OutlinedButton(
            onClick = {
                val currentLocale = AppCompatDelegate.getApplicationLocales().toLanguageTags()
                val newLocale = if (currentLocale.contains("kn")) "en" else "kn"
                val appLocale: LocaleListCompat = LocaleListCompat.forLanguageTags(newLocale)
                AppCompatDelegate.setApplicationLocales(appLocale)
            },
            modifier = Modifier.width(120.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Language, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = if (AppCompatDelegate.getApplicationLocales().toLanguageTags().contains("kn")) "English" else "ಕನ್ನಡ")
        }
    }
}

@Composable
fun StatBoxSmall(label: String, value: String, modifier: Modifier = Modifier, color: Color = Color(0xFF6366F1)) {
    Surface(
        modifier = modifier,
        color = Color(0xFFF3F4F6),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = value, color = color, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(text = label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        }
    }
}
