package com.example.epark.utils

import android.content.ContentValues
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.OutputStream

object PdfHelper {

    /**
     * Genera un PDF con los datos proporcionados y lo guarda en la carpeta de Descargas.
     * @param context Contexto de la aplicación.
     * @param title Título del documento.
     * @param data Lista de strings con la información a mostrar.
     * @return Uri del archivo generado o null si falló.
     */
    fun generateAndSavePdf(context: Context, title: String, data: List<String>): Uri? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // Tamaño A4 aproximado
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas
        val paint = Paint()
        
        var yPosition = 50f

        // Dibujar Título
        paint.textSize = 20f
        paint.isFakeBoldText = true
        canvas.drawText(title, 50f, yPosition, paint)
        yPosition += 40f

        // Dibujar Datos
        paint.textSize = 14f
        paint.isFakeBoldText = false
        for (line in data) {
            canvas.drawText(line, 50f, yPosition, paint)
            yPosition += 25f
            
            // Verificación simple de límite de página (solo para una página en este ejemplo)
            if (yPosition > 800f) break
        }

        pdfDocument.finishPage(page)

        val fileName = "${title.replace(" ", "_")}_${System.currentTimeMillis()}.pdf"
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
        }

        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
        
        return try {
            uri?.let {
                val outputStream: OutputStream? = resolver.openOutputStream(it)
                outputStream?.use { os ->
                    pdfDocument.writeTo(os)
                }
                pdfDocument.close()
                it
            }
        } catch (e: Exception) {
            e.printStackTrace()
            pdfDocument.close()
            null
        }
    }
}
