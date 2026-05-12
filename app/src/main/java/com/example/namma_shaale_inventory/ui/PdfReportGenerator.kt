package com.example.namma_shaale_inventory.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.namma_shaale_inventory.data.Asset
import com.example.namma_shaale_inventory.data.AssetStatus
import java.io.File
import java.io.FileOutputStream
import java.text.DateFormat
import java.util.Date

object PdfReportGenerator {
    fun generateInventoryReport(
        context: Context,
        assets: List<Asset>,
        healthScore: Int,
        totalAssets: Int,
        workingAssets: Int,
        brokenAssets: Int,
        needsRepairAssets: Int,
        overdueCount: Int
    ): Uri? {
        val pdfDocument = PdfDocument()
        val paint = Paint()
        val titlePaint = Paint()

        // Page info: A4 size (approx 595 x 842 points)
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        var y = 40f

        // Header
        titlePaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        titlePaint.textSize = 20f
        canvas.drawText("Namma-Shaale Inventory Summary", 40f, y, titlePaint)
        y += 30f

        paint.textSize = 12f
        canvas.drawText("Date: ${DateFormat.getDateInstance().format(Date())}", 40f, y, paint)
        y += 25f

        // Dashboard Stats
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Overall School Health: $healthScore%", 40f, y, paint)
        y += 20f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Total Assets: $totalAssets", 40f, y, paint)
        y += 15f
        canvas.drawText("Working: $workingAssets", 40f, y, paint)
        y += 15f
        canvas.drawText("Broken: $brokenAssets", 40f, y, paint)
        y += 15f
        canvas.drawText("Needs Attention: $needsRepairAssets", 40f, y, paint)
        y += 15f
        canvas.drawText("Overdue Audits: $overdueCount", 40f, y, paint)
        y += 40f

        // Table Header
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Asset Name", 40f, y, paint)
        canvas.drawText("UID", 200f, y, paint)
        canvas.drawText("Category", 320f, y, paint)
        canvas.drawText("Status", 450f, y, paint)
        y += 10f
        canvas.drawLine(40f, y, 550f, y, paint)
        y += 20f

        // Table Content
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        assets.take(20).forEach { asset -> // Limit to 20 for one page sample
            if (y > 800) return@forEach // Basic overflow check
            
            canvas.drawText(asset.name, 40f, y, paint)
            canvas.drawText(asset.uid, 200f, y, paint)
            canvas.drawText(asset.category, 320f, y, paint)
            
            val statusColor = when (asset.currentStatus) {
                AssetStatus.GREEN -> Color.GREEN
                AssetStatus.YELLOW -> Color.YELLOW
                AssetStatus.RED -> Color.RED
            }
            val statusPaint = Paint(paint)
            statusPaint.color = statusColor
            canvas.drawCircle(440f, y - 4f, 4f, statusPaint)
            canvas.drawText(asset.currentStatus.name, 455f, y, paint)
            
            y += 20f
        }

        pdfDocument.finishPage(page)

        val file = File(context.cacheDir, "inventory_report.pdf")
        return try {
            pdfDocument.writeTo(FileOutputStream(file))
            pdfDocument.close()
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
