package com.unikom.pekatoksin.ui.common.laporan.utils

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import com.itextpdf.text.Document
import com.itextpdf.text.Paragraph
import com.itextpdf.text.pdf.PdfPTable
import com.itextpdf.text.pdf.PdfWriter
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfGenerator {

    fun generatePdf(
        context: Context,
        title: String,
        headers: List<String>,
        data: List<List<String>>
    ) {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "Laporan_${title.replace(" ", "_")}_$timeStamp.pdf"

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // --- CARA MODERN UNTUK ANDROID 10 (API 29) KE ATAS ---
                val resolver = context.contentResolver
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "Download/PekaToksin")
                }

                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                if (uri != null) {
                    resolver.openOutputStream(uri).use { outputStream ->
                        if (outputStream == null) throw Exception("Gagal membuka output stream")
                        writePdfContent(outputStream, title, headers, data)
                    }
                } else {
                    throw Exception("Gagal mendapatkan URI MediaStore")
                }
            } else {
                // --- CARA LEGACY UNTUK ANDROID 9 (API 28) KE BAWAH ---
                @Suppress("DEPRECATION")
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val pekaToksinDir = File(downloadsDir, "PekaToksin")
                if (!pekaToksinDir.exists()) {
                    pekaToksinDir.mkdirs()
                }
                val file = File(pekaToksinDir, fileName)
                FileOutputStream(file).use { outputStream ->
                    writePdfContent(outputStream, title, headers, data)
                }
            }

            Toast.makeText(context, "PDF berhasil disimpan di folder Downloads/PekaToksin", Toast.LENGTH_LONG).show()

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Gagal membuat PDF: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Fungsi terpisah untuk menulis konten PDF, agar tidak ada duplikasi kode.
     */
    private fun writePdfContent(
        outputStream: OutputStream,
        title: String,
        headers: List<String>,
        data: List<List<String>>
    ) {
        val document = Document()
        PdfWriter.getInstance(document, outputStream)
        document.open()

        document.add(Paragraph(title))
        document.add(Paragraph(" ")) // Spasi

        val table = PdfPTable(headers.size.coerceAtLeast(1))
        table.widthPercentage = 100f

        headers.forEach { header -> table.addCell(header) }
        data.forEach { row ->
            row.forEach { cell -> table.addCell(cell) }
        }

        document.add(table)
        document.close()
    }
}