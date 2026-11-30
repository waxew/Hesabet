package com.waxew.hesabet.ui.reports

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ReportExportPayload(
    val title: String,
    val headers: List<String>,
    val rows: List<List<String>>
)

enum class ReportExportFormat {
    CSV,
    PDF
}

object FinancialReportExporter {

    suspend fun exportAndShare(
        context: Context,
        payload: ReportExportPayload,
        format: ReportExportFormat
    ) {
        val file = withContext(Dispatchers.IO) {
            val directory = File(context.cacheDir, "reports").apply { mkdirs() }
            val timestamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
            val extension = if (format == ReportExportFormat.CSV) "csv" else "pdf"
            val output = File(directory, "hesabet-report-" + timestamp + "." + extension)

            when (format) {
                ReportExportFormat.CSV -> writeCsv(output, payload)
                ReportExportFormat.PDF -> writePdf(output, payload)
            }
            output
        }

        withContext(Dispatchers.Main) {
            val uri = FileProvider.getUriForFile(
                context,
                context.packageName + ".fileprovider",
                file
            )
            val mimeType = if (format == ReportExportFormat.CSV) "text/csv" else "application/pdf"
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TITLE, payload.title)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "اشتراک گزارش حسابِت"))
        }
    }

    private fun writeCsv(file: File, payload: ReportExportPayload) {
        FileOutputStream(file).bufferedWriter(Charsets.UTF_8).use { writer ->
            // BOM باعث می‌شود بسیاری از نرم‌افزارهای صفحه‌گسترده، فارسی را درست تشخیص دهند.
            writer.write("\uFEFF")
            writer.appendLine(payload.title.toCsvCell())
            writer.appendLine()
            writer.appendLine(payload.headers.joinToString(",") { it.toCsvCell() })
            payload.rows.forEach { row ->
                writer.appendLine(row.joinToString(",") { it.toCsvCell() })
            }
        }
    }

    private fun String.toCsvCell(): String =
        "\"" + replace("\"", "\"\"") + "\""

    private fun writePdf(file: File, payload: ReportExportPayload) {
        val document = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 34f
        val maxWidth = pageWidth - margin * 2

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.BLACK
            textSize = 17f
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.DKGRAY
            textSize = 10.5f
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            textAlign = Paint.Align.RIGHT
        }
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.LTGRAY
            strokeWidth = 0.7f
        }

        var pageNumber = 1
        var page = document.startPage(
            PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        )
        var y = 52f

        fun drawRtlLine(canvas: android.graphics.Canvas, text: String, paint: Paint) {
            canvas.drawTextRun(
                text,
                0,
                text.length,
                0,
                text.length,
                true,
                pageWidth - margin,
                y,
                paint
            )
            y += paint.textSize * 1.8f
        }

        fun drawPageHeader() {
            drawRtlLine(page.canvas, payload.title, titlePaint)
            y += 8f
            page.canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
            y += 20f
            drawRtlLine(page.canvas, payload.headers.joinToString("   |   "), bodyPaint)
            y += 3f
            page.canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
            y += 17f
        }

        fun nextPage() {
            document.finishPage(page)
            pageNumber += 1
            page = document.startPage(
                PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            )
            y = 52f
            drawPageHeader()
        }

        try {
            drawPageHeader()
            payload.rows.forEach { row ->
                val text = row.joinToString("   |   ")
                val wrapped = wrapForPdf(text, bodyPaint, maxWidth)
                wrapped.forEach { line ->
                    if (y > pageHeight - 45f) nextPage()
                    drawRtlLine(page.canvas, line, bodyPaint)
                }
            }

            document.finishPage(page)
            FileOutputStream(file).use(document::writeTo)
        } finally {
            document.close()
        }
    }

    private fun wrapForPdf(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(Regex("\\s+"))
        val lines = mutableListOf<String>()
        var current = ""

        words.forEach { word ->
            val candidate = if (current.isEmpty()) word else current + " " + word
            if (current.isNotEmpty() && paint.measureText(candidate) > maxWidth) {
                lines += current
                current = word
            } else {
                current = candidate
            }
        }
        if (current.isNotEmpty()) lines += current
        return lines.ifEmpty { listOf("") }
    }
}
