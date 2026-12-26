package com.homeoassist.data.repository

import com.homeoassist.data.entity.PatientEntity
import com.homeoassist.data.entity.PaymentEntity
import com.homeoassist.data.entity.VisitEntity
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object ExcelExporter {
    fun export(
        patients: List<PatientEntity>,
        visits: List<VisitEntity>,
        payments: List<PaymentEntity>
    ): ByteArray {
        val rows = mutableListOf<List<String>>()
        rows += listOf("Patients")
        rows += listOf(
            "id", "patientNumber", "name", "gender", "phone", "allergies", "emergencyContact",
            "occupation", "maritalStatus", "bloodGroup", "habits", "householdName", "photoUri"
        )
        patients.forEach { patient ->
            rows += listOf(
                patient.id.toString(),
                patient.patientNumber,
                patient.name,
                patient.gender,
                patient.phone.orEmpty(),
                patient.allergies.orEmpty(),
                patient.emergencyContact.orEmpty(),
                patient.occupation.orEmpty(),
                patient.maritalStatus.orEmpty(),
                patient.bloodGroup.orEmpty(),
                patient.habits.orEmpty(),
                patient.householdName.orEmpty(),
                patient.photoUri.orEmpty()
            )
        }
        rows.add(emptyList<String>())
        rows += listOf("Visits")
        rows += listOf("id", "patientId", "visitDate", "chiefComplaint", "diagnosis", "nextReview")
        visits.forEach { visit ->
            rows += listOf(
                visit.id.toString(),
                visit.patientId.toString(),
                visit.visitDate.toString(),
                visit.chiefComplaint,
                visit.diagnosis.orEmpty(),
                visit.nextReview.orEmpty()
            )
        }
        rows.add(emptyList<String>())
        rows += listOf("Payments")
        rows += listOf("id", "visitId", "amountPaid", "balanceDue", "paymentMethod", "paymentDate")
        payments.forEach { payment ->
            rows += listOf(
                payment.id.toString(),
                payment.visitId.toString(),
                payment.amountPaid.toString(),
                payment.balanceDue.toString(),
                payment.paymentMethod,
                payment.paymentDate.toString()
            )
        }

        val output = ByteArrayOutputStream()
        ZipOutputStream(output).use { zip ->
            writeEntry(zip, "[Content_Types].xml", contentTypes)
            writeEntry(zip, "_rels/.rels", packageRelationships)
            writeEntry(zip, "xl/workbook.xml", workbook)
            writeEntry(zip, "xl/_rels/workbook.xml.rels", workbookRelationships)
            writeEntry(zip, "xl/worksheets/sheet1.xml", worksheet(rows))
        }
        return output.toByteArray()
    }

    private fun worksheet(rows: List<List<String>>): String = buildString {
        append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>")
        append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><sheetData>")
        rows.forEachIndexed { rowIndex, values ->
            val rowNumber = rowIndex + 1
            append("<row r=\"$rowNumber\">")
            values.forEachIndexed { columnIndex, value ->
                val column = ('A'.code + columnIndex).toChar()
                append(
                    "<c r=\"$column$rowNumber\" t=\"inlineStr\"><is><t>${xml(value)}</t></is></c>"
                )
            }
            append("</row>")
        }
        append("</sheetData></worksheet>")
    }

    private fun writeEntry(zip: ZipOutputStream, path: String, content: String) {
        zip.putNextEntry(ZipEntry(path))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }

    private fun xml(value: String): String = buildString {
        value.forEach { character ->
            when (character) {
                '&' -> append("&amp;")
                '<' -> append("&lt;")
                '>' -> append("&gt;")
                '"' -> append("&quot;")
                '\'' -> append("&apos;")
                else -> if (character == '\n' || character == '\r' || character == '\t' || character >= ' ') {
                    append(character)
                }
            }
        }
    }

    private const val contentTypes =
        "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
            "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">" +
            "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>" +
            "<Default Extension=\"xml\" ContentType=\"application/xml\"/>" +
            "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>" +
            "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>" +
            "</Types>"

    private const val packageRelationships =
        "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
            "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
            "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>" +
            "</Relationships>"

    private const val workbook =
        "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
            "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" " +
            "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">" +
            "<sheets><sheet name=\"Clinic data\" sheetId=\"1\" r:id=\"rId1\"/></sheets></workbook>"

    private const val workbookRelationships =
        "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>" +
            "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
            "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>" +
            "</Relationships>"
}
