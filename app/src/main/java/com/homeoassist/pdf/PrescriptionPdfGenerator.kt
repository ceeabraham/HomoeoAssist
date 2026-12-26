package com.homeoassist.pdf

import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.homeoassist.data.entity.PatientEntity
import com.homeoassist.data.entity.PrescriptionEntity
import com.homeoassist.data.entity.VisitEntity
import java.io.OutputStream

object PrescriptionPdfGenerator {
    fun generate(
        patient: PatientEntity,
        visit: VisitEntity,
        prescriptions: List<PrescriptionEntity>,
        outputStream: OutputStream
    ) {
        val document = PdfDocument()
        var pageNumber = 1
        fun startPage(): PdfDocument.Page {
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            pageNumber += 1
            return document.startPage(info)
        }

        var page = startPage()
        var canvas = page.canvas
        val paint = Paint().apply {
            textSize = 11f
            isAntiAlias = true
        }
        var y = 40f

        PrescriptionPdfText.buildLines(patient, visit, prescriptions).forEach { line ->
            line.chunked(90).forEach { chunk ->
                if (y > PAGE_HEIGHT - 40f) {
                    document.finishPage(page)
                    page = startPage()
                    canvas = page.canvas
                    y = 40f
                }
                canvas.drawText(chunk, 40f, y, paint)
                y += 16f
            }
        }

        document.finishPage(page)
        document.writeTo(outputStream)
        document.close()
    }

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
}
