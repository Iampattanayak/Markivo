package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportExporter {

    fun shareCsvReport(
        context: Context,
        fileName: String,
        title: String,
        headers: List<String>,
        rows: List<List<String>>
    ) {
        try {
            val cacheFile = File(context.cacheDir, "$fileName.csv")
            FileOutputStream(cacheFile).use { fos ->
                fos.write("\uFEFF".toByteArray()) // Add UTF-8 BOM for Excel compatibility in India
                fos.write("$title\n\n".toByteArray())
                fos.write((headers.joinToString(",") { escapeCsv(it) } + "\n").toByteArray())
                for (row in rows) {
                    fos.write((row.joinToString(",") { escapeCsv(it) } + "\n").toByteArray())
                }
            }
            shareFile(context, cacheFile, "text/csv", "Share CSV Report")
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to export CSV: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    fun sharePdfReport(
        context: Context,
        fileName: String,
        title: String,
        subtitle: String,
        headers: List<String>,
        rows: List<List<String>>,
        summaryStats: List<Pair<String, String>> = emptyList()
    ) {
        try {
            val pdfDocument = PdfDocument()
            val paint = Paint()
            val textPaint = Paint().apply {
                isAntiAlias = true
                textSize = 10f
                color = Color.BLACK
            }

            // A4 Dimensions: 595 x 842 points
            val pageWidth = 595
            val pageHeight = 842
            val margin = 36f

            val rowHeight = 22f
            val headerHeight = 160f
            val footerHeight = 40f
            val usableHeight = pageHeight - headerHeight - footerHeight
            val rowsPerPage = (usableHeight / rowHeight).toInt()

            val totalPages = if (rows.isEmpty()) 1 else (rows.size + rowsPerPage - 1) / rowsPerPage

            var currentRowIndex = 0

            for (pageNumber in 1..totalPages) {
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                val page = pdfDocument.startPage(pageInfo)
                val canvas = page.canvas

                // --- Draw Page Border / Background ---
                paint.color = 0xFFF8FAFC.toInt() // Slate Off-White for header card
                canvas.drawRect(margin, margin, pageWidth - margin, margin + 90f, paint)

                paint.color = 0xFF1E293B.toInt() // Slate Dark border line
                paint.strokeWidth = 1f
                paint.style = Paint.Style.STROKE
                canvas.drawRect(margin, margin, pageWidth - margin, pageHeight - margin, paint)

                // --- Draw Header ---
                paint.style = Paint.Style.FILL
                textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textPaint.textSize = 16f
                textPaint.color = 0xFF1B3B6F.toInt() // Deep Academic Blue
                canvas.drawText(title, margin + 15f, margin + 25f, textPaint)

                textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                textPaint.textSize = 10f
                textPaint.color = 0xFF475569.toInt() // Slate Grey
                canvas.drawText(subtitle, margin + 15f, margin + 42f, textPaint)

                // Draw Summary Stats (e.g. Topper, Pass %, Student count) in the header
                if (summaryStats.isNotEmpty()) {
                    var statX = margin + 15f
                    textPaint.textSize = 9f
                    textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    
                    for (stat in summaryStats) {
                        textPaint.color = 0xFFD97706.toInt() // Amber Gold
                        canvas.drawText("${stat.first}: ", statX, margin + 65f, textPaint)
                        
                        val labelWidth = textPaint.measureText("${stat.first}: ")
                        textPaint.color = Color.BLACK
                        canvas.drawText(stat.second, statX + labelWidth, margin + 65f, textPaint)
                        
                        statX += labelWidth + textPaint.measureText(stat.second) + 30f
                    }
                }

                // --- Draw Table Header ---
                val tableYStart = margin + 110f
                paint.color = 0xFF1B3B6F.toInt() // Academic Blue
                canvas.drawRect(margin + 10f, tableYStart, pageWidth - margin - 10f, tableYStart + 24f, paint)

                textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textPaint.textSize = 9f
                textPaint.color = Color.WHITE

                // Calculate column widths based on size
                val colCount = headers.size
                val tableWidth = pageWidth - 2 * margin - 20f
                val colWidth = tableWidth / colCount

                for (i in headers.indices) {
                    val colX = margin + 15f + (i * colWidth)
                    canvas.drawText(headers[i], colX, tableYStart + 16f, textPaint)
                }

                // --- Draw Rows ---
                textPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                textPaint.color = Color.BLACK
                
                val limit = minOf(currentRowIndex + rowsPerPage, rows.size)
                var currentY = tableYStart + 24f

                for (r in currentRowIndex until limit) {
                    val rowData = rows[r]
                    // Alternate row colors
                    if (r % 2 == 0) {
                        paint.color = 0xFFF1F5F9.toInt() // Light row background
                        canvas.drawRect(margin + 10f, currentY, pageWidth - margin - 10f, currentY + rowHeight, paint)
                    }

                    // Draw thin cell borders
                    paint.color = 0xFFCBD5E1.toInt()
                    paint.strokeWidth = 0.5f
                    paint.style = Paint.Style.STROKE
                    canvas.drawRect(margin + 10f, currentY, pageWidth - margin - 10f, currentY + rowHeight, paint)
                    paint.style = Paint.Style.FILL

                    for (c in rowData.indices) {
                        val cellX = margin + 15f + (c * colWidth)
                        val text = if (c < rowData.size) rowData[c] else ""
                        // Cap text width to prevent overlap
                        val cellText = textPaint.run {
                            val maxWidth = colWidth - 8f
                            var temp = text
                            var measured = measureText(temp)
                            while (measured > maxWidth && temp.isNotEmpty()) {
                                temp = temp.dropLast(1)
                                measured = measureText("$temp...")
                            }
                            if (temp.length < text.length) "$temp..." else text
                        }
                        canvas.drawText(cellText, cellX, currentY + 14f, textPaint)
                    }
                    currentY += rowHeight
                }
                currentRowIndex = limit

                // --- Draw Footer ---
                textPaint.textSize = 8f
                textPaint.color = 0xFF64748B.toInt()
                val dateStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())
                canvas.drawText("Generated on $dateStr", margin + 15f, pageHeight - margin - 15f, textPaint)

                val pageStr = "Page $pageNumber of $totalPages"
                canvas.drawText(pageStr, pageWidth - margin - 15f - textPaint.measureText(pageStr), pageHeight - margin - 15f, textPaint)

                pdfDocument.finishPage(page)
            }

            val cacheFile = File(context.cacheDir, "$fileName.pdf")
            FileOutputStream(cacheFile).use { fos ->
                pdfDocument.writeTo(fos)
            }
            pdfDocument.close()

            shareFile(context, cacheFile, "application/pdf", "Share PDF Report")
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to export PDF: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        try {
            val authority = "${context.packageName}.fileprovider"
            val uri: Uri = FileProvider.getUriForFile(context, authority, file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, chooserTitle))
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to share report: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun escapeCsv(value: String): String {
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\""
        }
        return value
    }
}
