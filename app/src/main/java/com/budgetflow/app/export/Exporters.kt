package com.budgetflow.app.export

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.budgetflow.app.data.Expense
import com.budgetflow.app.i18n.tr
import com.budgetflow.app.util.formatMoney
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

enum class ExportFormat(val extension: String, val mime: String) {
    PDF("pdf", "application/pdf"),
    EXCEL("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
}

object Exporter {
    private val DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    /** Crée le fichier dans le cache et renvoie un Intent de partage. */
    fun export(context: Context, expenses: List<Expense>, format: ExportFormat): Intent {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "BudgetFlow_${LocalDate.now()}.${format.extension}")
        when (format) {
            ExportFormat.PDF -> writePdf(file, expenses)
            ExportFormat.EXCEL -> writeXlsx(file, expenses)
        }
        val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = format.mime
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Export BudgetFlow")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(send, tr("Exporter les dépenses", "Export expenses"))
    }

    // ---------- PDF (API Android native, aucune dépendance) ----------
    private fun writePdf(file: File, expenses: List<Expense>) {
        val doc = PdfDocument()
        val pageW = 595; val pageH = 842 // A4 en points
        val margin = 40f
        val title = Paint().apply { textSize = 20f; typeface = Typeface.DEFAULT_BOLD; color = 0xFF2563EB.toInt() }
        val header = Paint().apply { textSize = 10f; typeface = Typeface.DEFAULT_BOLD; color = 0xFF0F172A.toInt() }
        val body = Paint().apply { textSize = 10f; color = 0xFF334155.toInt() }
        val line = Paint().apply { color = 0xFFE2E8F0.toInt(); strokeWidth = 1f }
        val right = Paint(body).apply { textAlign = Paint.Align.RIGHT }
        val cols = floatArrayOf(margin, margin + 75, margin + 190) // date, catégorie, description
        val amountX = pageW - margin

        var pageNo = 0
        var page: PdfDocument.Page? = null
        var y = 0f

        fun newPage() {
            page?.let { doc.finishPage(it) }
            pageNo++
            page = doc.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNo).create())
            val c = page!!.canvas
            y = margin + 10
            if (pageNo == 1) {
                c.drawText(tr("BudgetFlow — Relevé des dépenses", "BudgetFlow — Expense statement"), margin, y + 10, title)
                y += 26
                c.drawText(tr("Généré le", "Generated on") + " ${LocalDate.now().format(DATE)} · ${expenses.size} transactions · Total ${formatMoney(expenses.sumOf { it.amountCents })}", margin, y + 6, body)
                y += 28
            }
            c.drawText("Date", cols[0], y, header)
            c.drawText(tr("Catégorie", "Category"), cols[1], y, header)
            c.drawText("Description", cols[2], y, header)
            c.drawText(tr("Montant", "Amount"), amountX, y, Paint(header).apply { textAlign = Paint.Align.RIGHT })
            y += 6
            c.drawLine(margin, y, amountX, y, line)
            y += 16
        }

        newPage()
        for (e in expenses) {
            if (y > pageH - margin) newPage()
            val c = page!!.canvas
            c.drawText(e.date.format(DATE), cols[0], y, body)
            c.drawText(e.category.label, cols[1], y, body)
            c.drawText(e.description.take(48), cols[2], y, body)
            c.drawText(formatMoney(e.amountCents), amountX, y, right)
            y += 18
        }
        page?.let { doc.finishPage(it) }
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
    }

    // ---------- Excel .xlsx (SpreadsheetML minimal, sans Apache POI) ----------
    private fun writeXlsx(file: File, expenses: List<Expense>) {
        fun esc(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
        fun col(i: Int) = ('A' + i).toString()
        fun strCell(r: Int, c: Int, v: String, style: Int = 0) =
            """<c r="${col(c)}$r" t="inlineStr" s="$style"><is><t>${esc(v)}</t></is></c>"""
        fun numCell(r: Int, c: Int, v: String, style: Int) = """<c r="${col(c)}$r" s="$style"><v>$v</v></c>"""

        val rows = StringBuilder()
        rows.append("""<row r="1">${strCell(1, 0, "Date", 1)}${strCell(1, 1, tr("Catégorie", "Category"), 1)}${strCell(1, 2, "Description", 1)}${strCell(1, 3, tr("Montant (€)", "Amount (€)"), 1)}</row>""")
        expenses.forEachIndexed { i, e ->
            val r = i + 2
            // Date Excel = nombre de jours depuis 1899-12-30
            val serial = e.date.toEpochDay() + 25569
            val amount = java.math.BigDecimal.valueOf(e.amountCents, 2).toPlainString()
            rows.append("""<row r="$r">${numCell(r, 0, serial.toString(), 2)}${strCell(r, 1, e.category.label)}${strCell(r, 2, e.description)}${numCell(r, 3, amount, 3)}</row>""")
        }
        val last = expenses.size + 1
        val totalRow = last + 1
        rows.append("""<row r="$totalRow">${strCell(totalRow, 2, "Total", 1)}<c r="D$totalRow" s="4"><f>SUM(D2:D$last)</f></c></row>""")

        val sheet = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
<sheetViews><sheetView workbookViewId="0"><pane ySplit="1" topLeftCell="A2" activePane="bottomLeft" state="frozen"/></sheetView></sheetViews>
<cols><col min="1" max="1" width="12" customWidth="1"/><col min="2" max="2" width="16" customWidth="1"/><col min="3" max="3" width="40" customWidth="1"/><col min="4" max="4" width="14" customWidth="1"/></cols>
<sheetData>$rows</sheetData>
</worksheet>"""

        val styles = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
<numFmts count="2"><numFmt numFmtId="164" formatCode="dd/mm/yyyy"/><numFmt numFmtId="165" formatCode="#,##0.00\ &quot;€&quot;"/></numFmts>
<fonts count="2"><font><sz val="11"/><name val="Calibri"/></font><font><b/><sz val="11"/><color rgb="FFFFFFFF"/><name val="Calibri"/></font></fonts>
<fills count="3"><fill><patternFill patternType="none"/></fill><fill><patternFill patternType="gray125"/></fill><fill><patternFill patternType="solid"><fgColor rgb="FF2563EB"/></patternFill></fill></fills>
<borders count="1"><border/></borders>
<cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
<cellXfs count="5">
<xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
<xf numFmtId="0" fontId="1" fillId="2" borderId="0" xfId="0" applyFont="1" applyFill="1"/>
<xf numFmtId="164" fontId="0" fillId="0" borderId="0" xfId="0" applyNumberFormat="1"/>
<xf numFmtId="165" fontId="0" fillId="0" borderId="0" xfId="0" applyNumberFormat="1"/>
<xf numFmtId="165" fontId="1" fillId="2" borderId="0" xfId="0" applyNumberFormat="1" applyFont="1" applyFill="1"/>
</cellXfs>
<cellStyles count="1"><cellStyle name="Normal" xfId="0" builtinId="0"/></cellStyles>
</styleSheet>"""

        val parts = linkedMapOf(
            "[Content_Types].xml" to """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
<Default Extension="xml" ContentType="application/xml"/>
<Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
<Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
<Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
</Types>""",
            "_rels/.rels" to """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>""",
            "xl/workbook.xml" to """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
<sheets><sheet name="${esc(tr("Dépenses", "Expenses"))}" sheetId="1" r:id="rId1"/></sheets>
</workbook>""",
            "xl/_rels/workbook.xml.rels" to """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
<Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>""",
            "xl/styles.xml" to styles,
            "xl/worksheets/sheet1.xml" to sheet,
        )

        ZipOutputStream(FileOutputStream(file)).use { zip ->
            parts.forEach { (name, content) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(content.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
        }
    }
}
