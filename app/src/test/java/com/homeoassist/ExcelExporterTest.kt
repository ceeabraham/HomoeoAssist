package com.homeoassist

import com.homeoassist.data.entity.PatientEntity
import com.homeoassist.data.entity.PaymentEntity
import com.homeoassist.data.entity.VisitEntity
import com.homeoassist.data.repository.ExcelExporter
import java.io.ByteArrayInputStream
import java.util.zip.ZipInputStream
import org.junit.Assert.assertTrue
import org.junit.Test

class ExcelExporterTest {
    @Test
    fun exportsValidWorkbookWithEscapedClinicalData() {
        val bytes = ExcelExporter.export(
            patients = listOf(
                PatientEntity(id = 1, patientNumber = "NH-1", name = "Test & <Patient>", gender = "Female")
            ),
            visits = listOf(
                VisitEntity(id = 1, patientId = 1, chiefComplaint = "Cough", diagnosis = "Acute")
            ),
            payments = listOf(
                PaymentEntity(id = 1, visitId = 1, amountPaid = 500.0, balanceDue = 100.0)
            )
        )
        val entries = mutableMapOf<String, String>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                entries[entry.name] = zip.readBytes().toString(Charsets.UTF_8)
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }

        assertTrue(entries.containsKey("xl/workbook.xml"))
        val sheet = entries.getValue("xl/worksheets/sheet1.xml")
        assertTrue(sheet.contains("Patients"))
        assertTrue(sheet.contains("Test &amp; &lt;Patient&gt;"))
        assertTrue(sheet.contains("Visits"))
        assertTrue(sheet.contains("Payments"))
        assertTrue(sheet.contains("500.0"))
    }
}
