package com.example.animalcaremalawi.reports

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.animalcaremalawi.data.models.Report
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportExporter {

    private val dateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())

    fun exportToCsv(context: Context, title: String, reports: List<Report>): File? {
        try {
            val fileName = "AnimalCare_${title.replace(" ", "_")}_${dateFormat.format(Date())}.csv"
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!downloadsDir.exists()) downloadsDir.mkdirs()

            val file = File(downloadsDir, fileName)
            val writer = FileOutputStream(file).bufferedWriter()

            // Write CSV Header
            writer.write("Report ID,Appointment ID,Report Type,Date Generated,Content & Clinical Notes\n")

            // Write Records
            for (report in reports) {
                val cleanContent = report.content.replace("\n", " | ").replace(",", ";")
                writer.write("${report.id},${report.appointmentId},\"${report.reportType}\",\"${report.generatedAt ?: ""}\",\"$cleanContent\"\n")
            }

            writer.flush()
            writer.close()

            Toast.makeText(context, "Exported CSV: ${file.name}", Toast.LENGTH_LONG).show()
            return file
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "CSV Export Failed: ${e.message}", Toast.LENGTH_SHORT).show()
            return null
        }
    }

    fun exportToExcel(context: Context, title: String, reports: List<Report>): File? {
        try {
            val fileName = "AnimalCare_${title.replace(" ", "_")}_${dateFormat.format(Date())}.xls"
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!downloadsDir.exists()) downloadsDir.mkdirs()

            val file = File(downloadsDir, fileName)
            val writer = FileOutputStream(file).bufferedWriter()

            // Write Excel-Compatible TSV Header
            writer.write("REPORT ID\tAPPOINTMENT ID\tREPORT TYPE\tDATE GENERATED\tCLINICAL DETAILS\n")

            for (report in reports) {
                val cleanContent = report.content.replace("\n", " - ")
                writer.write("${report.id}\t${report.appointmentId}\t${report.reportType}\t${report.generatedAt ?: ""}\t$cleanContent\n")
            }

            writer.flush()
            writer.close()

            Toast.makeText(context, "Exported Excel: ${file.name}", Toast.LENGTH_LONG).show()
            return file
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Excel Export Failed: ${e.message}", Toast.LENGTH_SHORT).show()
            return null
        }
    }

    fun exportToPdf(context: Context, title: String, reports: List<Report>): File? {
        try {
            val fileName = "AnimalCare_${title.replace(" ", "_")}_${dateFormat.format(Date())}.pdf"
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!downloadsDir.exists()) downloadsDir.mkdirs()

            val file = File(downloadsDir, fileName)

            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 page
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            val titlePaint = Paint().apply {
                color = Color.rgb(16, 185, 129) // Emerald primary
                textSize = 22f
                isFakeBoldText = true
            }

            val subtitlePaint = Paint().apply {
                color = Color.rgb(30, 41, 59)
                textSize = 14f
                isFakeBoldText = true
            }

            val bodyPaint = Paint().apply {
                color = Color.DKGRAY
                textSize = 11f
            }

            val linePaint = Paint().apply {
                color = Color.LTGRAY
                strokeWidth = 1f
            }

            var yPosition = 40f

            // Header Logo & Branding
            canvas.drawText("🐾 VET CONNECT MALAWI", 40f, yPosition, titlePaint)
            yPosition += 25f

            canvas.drawText("Veterinary Clinical & Operations Report", 40f, yPosition, subtitlePaint)
            yPosition += 20f

            val dateStr = SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault()).format(Date())
            canvas.drawText("Generated on: $dateStr | Total Records: ${reports.size}", 40f, yPosition, bodyPaint)
            yPosition += 15f

            canvas.drawLine(40f, yPosition, 555f, yPosition, linePaint)
            yPosition += 25f

            // Table / Content rendering
            for (report in reports) {
                if (yPosition > 780f) { // Page limit check
                    break
                }

                val headerText = "Report #${report.id} - Appointment #${report.appointmentId} (${report.reportType})"
                canvas.drawText(headerText, 40f, yPosition, subtitlePaint)
                yPosition += 15f

                val lines = report.content.split("\n")
                for (line in lines) {
                    if (yPosition > 800f) break
                    if (line.isNotBlank()) {
                        canvas.drawText("  • $line", 50f, yPosition, bodyPaint)
                        yPosition += 14f
                    }
                }

                yPosition += 10f
                canvas.drawLine(40f, yPosition, 555f, yPosition, linePaint)
                yPosition += 20f
            }

            // Footer
            canvas.drawText("Vet Connect Malawi - Confidential Veterinary Medical Document", 40f, 820f, bodyPaint)

            pdfDocument.finishPage(page)
            pdfDocument.writeTo(FileOutputStream(file))
            pdfDocument.close()

            Toast.makeText(context, "Exported PDF: ${file.name}", Toast.LENGTH_LONG).show()
            return file
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "PDF Export Failed: ${e.message}", Toast.LENGTH_SHORT).show()
            return null
        }
    }

    fun shareFile(context: Context, file: File, mimeType: String) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share Report File"))
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "File created at Downloads: ${file.name}", Toast.LENGTH_LONG).show()
        }
    }
}
