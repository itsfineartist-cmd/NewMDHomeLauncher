package com.example.data.reports

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.ui.home.TaskCategory
import com.example.ui.home.TaskStatus
import com.example.ui.home.WorkspaceTask
import org.w3c.dom.Element
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.io.OutputStream
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory

data class ImportedTaskRow(
    val title: String,
    val category: TaskCategory,
    val status: TaskStatus,
    val dueLabel: String,
)

object WorkspaceReportManager {

    /**
     * Generates a real Office Open XML (.xlsx) workbook with two sheets:
     * 1. "Tasks" — ID, Title, Category, Status, Due
     * 2. "Summary" — Pending, Waiting, Done, Completion %, Home Category Sums
     */
    fun writeExcelWorkbook(
        tasks: List<WorkspaceTask>,
        pendingCount: Int,
        waitingCount: Int,
        doneCount: Int,
        workCount: Int,
        homeCount: Int,
        focusCount: Int,
        output: OutputStream,
        reportScopeLabel: String = "All Tasks",
    ) {
        val total = pendingCount + waitingCount + doneCount
        val rate = if (total > 0) (doneCount * 100) / total else 0
        val exportedAt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())

        val tasksSheetXml = buildTasksWorksheetXml(tasks)
        val summarySheetXml = buildSummaryWorksheetXml(
            reportScopeLabel = reportScopeLabel,
            pendingCount = pendingCount,
            waitingCount = waitingCount,
            doneCount = doneCount,
            totalCount = total,
            completionRate = rate,
            workCount = workCount,
            homeCount = homeCount,
            focusCount = focusCount,
            exportedAt = exportedAt,
        )

        ZipOutputStream(output).use { zip ->
            writeZipTextEntry(zip, "[Content_Types].xml", CONTENT_TYPES_XML)
            writeZipTextEntry(zip, "_rels/.rels", ROOT_RELS_XML)
            writeZipTextEntry(zip, "xl/workbook.xml", WORKBOOK_XML)
            writeZipTextEntry(zip, "xl/_rels/workbook.xml.rels", WORKBOOK_RELS_XML)
            writeZipTextEntry(zip, "xl/styles.xml", STYLES_XML)
            writeZipTextEntry(zip, "xl/worksheets/sheet1.xml", tasksSheetXml)
            writeZipTextEntry(zip, "xl/worksheets/sheet2.xml", summarySheetXml)
        }
    }

    /**
     * Generates a multi-page A4 PDF report using Android's native PdfDocument API.
     */
    fun writePdfReport(
        tasks: List<WorkspaceTask>,
        pendingCount: Int,
        waitingCount: Int,
        doneCount: Int,
        workCount: Int,
        homeCount: Int,
        focusCount: Int,
        output: OutputStream,
        reportScopeLabel: String = "All Tasks",
    ) {
        val total = pendingCount + waitingCount + doneCount
        val rate = if (total > 0) (doneCount * 100) / total else 0
        val generatedAt = SimpleDateFormat("EEE, dd MMM yyyy HH:mm", Locale.getDefault()).format(Date())

        val pageWidth = 595
        val pageHeight = 842
        val margin = 36f
        val contentWidth = pageWidth - margin * 2f

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(18, 22, 20)
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(90, 98, 94)
            textSize = 10.5f
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(20, 24, 22)
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val cardFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(240, 246, 242)
            style = Paint.Style.FILL
        }
        val headerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(24, 34, 28)
            style = Paint.Style.FILL
        }
        val headerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(163, 255, 71)
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(28, 32, 30)
            textSize = 10.5f
        }
        val boldBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(20, 24, 22)
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(212, 220, 215)
            strokeWidth = 1f
        }

        val pdf = PdfDocument()
        try {
            var pageNumber = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
            var canvas: Canvas = page.canvas
            var y = 48f

            // Title & Timestamp
            canvas.drawText("MD Home \u2014 Workspace Report ($reportScopeLabel)", margin, y, titlePaint)
            y += 18f
            canvas.drawText("Generated: $generatedAt", margin, y, subtitlePaint)
            y += 18f

            // Summary Card
            canvas.drawRoundRect(margin, y, margin + contentWidth, y + 58f, 8f, 8f, cardFillPaint)
            canvas.drawText(
                "Pending: $pendingCount    Waiting: $waitingCount    Done: $doneCount    Total: $total    Completion: $rate%",
                margin + 12f,
                y + 23f,
                boldBodyPaint,
            )
            canvas.drawText(
                "Home Status Panel (Pending + Waiting):   Work: $workCount   |   Personal: $homeCount   |   Focus: $focusCount",
                margin + 12f,
                y + 44f,
                bodyPaint,
            )
            y += 78f

            // Tasks Table Section
            canvas.drawText("Tasks (${tasks.size})", margin, y, sectionPaint)
            y += 14f

            val colIdX = margin + 8f
            val colTitleX = margin + 42f
            val colCategoryX = margin + 305f
            val colStatusX = margin + 382f
            val colDueX = margin + 448f

            fun drawTableHeader(c: Canvas, topY: Float): Float {
                c.drawRect(margin, topY, margin + contentWidth, topY + 24f, headerBgPaint)
                val textY = topY + 16f
                c.drawText("#", colIdX, textY, headerTextPaint)
                c.drawText("Task Title", colTitleX, textY, headerTextPaint)
                c.drawText("Category", colCategoryX, textY, headerTextPaint)
                c.drawText("Status", colStatusX, textY, headerTextPaint)
                c.drawText("Due", colDueX, textY, headerTextPaint)
                return topY + 28f
            }

            y = drawTableHeader(canvas, y)

            if (tasks.isEmpty()) {
                canvas.drawText("No tasks available in Workspace.", margin + 8f, y + 16f, subtitlePaint)
            } else {
                tasks.forEachIndexed { index, task ->
                    if (y > pageHeight - 56f) {
                        pdf.finishPage(page)
                        pageNumber += 1
                        page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                        canvas = page.canvas
                        y = 44f
                        canvas.drawText("MD Home \u2014 Workspace Report (cont.)", margin, y, subtitlePaint)
                        y += 12f
                        y = drawTableHeader(canvas, y)
                    }

                    val rowTextY = y + 14f
                    canvas.drawText((index + 1).toString(), colIdX, rowTextY, bodyPaint)
                    canvas.drawText(ellipsizeText(task.title, 44), colTitleX, rowTextY, boldBodyPaint)
                    canvas.drawText(task.category.label, colCategoryX, rowTextY, bodyPaint)
                    canvas.drawText(task.status.label, colStatusX, rowTextY, bodyPaint)
                    canvas.drawText(ellipsizeText(task.dueLabel, 13), colDueX, rowTextY, bodyPaint)

                    y += 22f
                    canvas.drawLine(margin, y, margin + contentWidth, y, dividerPaint)
                    y += 4f
                }
            }

            pdf.finishPage(page)
            pdf.writeTo(output)
        } finally {
            pdf.close()
        }
    }

    /**
     * Parses tasks from an Excel (.xlsx) workbook or CSV/TSV file.
     * Supports header-based column detection ("Title"/"Task", "Category", "Status", "Due")
     * as well as positional columns ([ID], Title, Category, Status, Due).
     */
    fun parseTasksFromExcelOrCsv(
        input: InputStream,
        fileNameHint: String? = null,
    ): List<ImportedTaskRow> {
        val bytes = input.readBytes()
        if (bytes.isEmpty()) {
            throw IllegalArgumentException("Selected file is empty.")
        }

        // Legacy binary .xls header (OLE2 D0 CF 11 E0)
        if (bytes.size >= 4 &&
            bytes[0] == 0xD0.toByte() &&
            bytes[1] == 0xCF.toByte() &&
            bytes[2] == 0x11.toByte() &&
            bytes[3] == 0xE0.toByte()
        ) {
            throw IllegalArgumentException("Legacy .xls format is not supported. Please save as .xlsx or .csv.")
        }

        val isZipPackage = bytes.size >= 2 && bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte()
        val rows = if (isZipPackage) {
            parseXlsxRows(bytes)
        } else if (fileNameHint?.endsWith(".xlsx", ignoreCase = true) == true && !isZipPackage) {
            parseCsvRows(bytes.toString(StandardCharsets.UTF_8))
        } else {
            parseCsvRows(bytes.toString(StandardCharsets.UTF_8))
        }

        return mapRowsToImportedTasks(rows)
    }

    private fun parseXlsxRows(bytes: ByteArray): List<List<String>> {
        val entries = mutableMapOf<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    entries[entry.name] = zis.readBytes()
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        val sharedStrings = entries["xl/sharedStrings.xml"]?.let { parseSharedStrings(it) }.orEmpty()

        val sheetBytes = entries["xl/worksheets/sheet1.xml"]
            ?: entries.entries
                .filter { it.key.startsWith("xl/worksheets/sheet") && it.key.endsWith(".xml") }
                .minByOrNull { it.key }
                ?.value
            ?: throw IllegalArgumentException("No worksheet found inside Excel file.")

        return parseWorksheetXml(sheetBytes, sharedStrings)
    }

    private fun parseSharedStrings(xmlBytes: ByteArray): List<String> {
        val doc = newSecureDocumentBuilder().parse(ByteArrayInputStream(xmlBytes))
        val siNodes = doc.getElementsByTagName("si")
        val result = ArrayList<String>(siNodes.length)
        for (i in 0 until siNodes.length) {
            val siElement = siNodes.item(i) as? Element ?: continue
            val tNodes = siElement.getElementsByTagName("t")
            val sb = StringBuilder()
            for (j in 0 until tNodes.length) {
                sb.append(tNodes.item(j).textContent.orEmpty())
            }
            result.add(sb.toString())
        }
        return result
    }

    private fun parseWorksheetXml(
        xmlBytes: ByteArray,
        sharedStrings: List<String>,
    ): List<List<String>> {
        val doc = newSecureDocumentBuilder().parse(ByteArrayInputStream(xmlBytes))
        val rowNodes = doc.getElementsByTagName("row")
        val rows = ArrayList<List<String>>(rowNodes.length)

        for (i in 0 until rowNodes.length) {
            val rowElement = rowNodes.item(i) as? Element ?: continue
            val cellNodes = rowElement.getElementsByTagName("c")
            val cellMap = mutableMapOf<Int, String>()
            var fallbackCol = 0

            for (j in 0 until cellNodes.length) {
                val cell = cellNodes.item(j) as? Element ?: continue
                val ref = cell.getAttribute("r")
                val colIndex = if (ref.isNotBlank()) columnIndexFromRef(ref) else fallbackCol
                fallbackCol = colIndex + 1

                val type = cell.getAttribute("t")
                val value = when (type) {
                    "s" -> {
                        val idxText = firstChildTagText(cell, "v")?.trim().orEmpty()
                        val idx = idxText.toIntOrNull()
                        if (idx != null && idx in sharedStrings.indices) sharedStrings[idx] else ""
                    }
                    "inlineStr" -> {
                        val isNodes = cell.getElementsByTagName("t")
                        buildString {
                            for (k in 0 until isNodes.length) {
                                append(isNodes.item(k).textContent.orEmpty())
                            }
                        }
                    }
                    "str", "b", "e", "" -> firstChildTagText(cell, "v").orEmpty()
                    else -> firstChildTagText(cell, "v").orEmpty()
                }
                cellMap[colIndex] = value.trim()
            }

            if (cellMap.isNotEmpty()) {
                val maxCol = cellMap.keys.maxOrNull() ?: 0
                val rowList = MutableList(maxCol + 1) { col -> cellMap[col].orEmpty() }
                if (rowList.any { it.isNotBlank() }) {
                    rows.add(rowList)
                }
            }
        }
        return rows
    }

    private fun parseCsvRows(rawText: String): List<List<String>> {
        val cleaned = rawText.removePrefix("\uFEFF")
        val firstLine = cleaned.lineSequence().firstOrNull { it.isNotBlank() }.orEmpty()
        val delimiter = when {
            firstLine.count { it == '\t' } > firstLine.count { it == ',' } -> '\t'
            firstLine.count { it == ';' } > firstLine.count { it == ',' } -> ';'
            else -> ','
        }

        val rows = mutableListOf<List<String>>()
        val currentRow = mutableListOf<String>()
        val currentCell = StringBuilder()
        var inQuotes = false
        var i = 0

        while (i < cleaned.length) {
            val ch = cleaned[i]
            when {
                inQuotes -> {
                    if (ch == '"') {
                        if (i + 1 < cleaned.length && cleaned[i + 1] == '"') {
                            currentCell.append('"')
                            i++
                        } else {
                            inQuotes = false
                        }
                    } else {
                        currentCell.append(ch)
                    }
                }
                ch == '"' -> inQuotes = true
                ch == delimiter -> {
                    currentRow.add(currentCell.toString().trim())
                    currentCell.clear()
                }
                ch == '\r' -> {
                    if (i + 1 < cleaned.length && cleaned[i + 1] == '\n') {
                        i++
                    }
                    currentRow.add(currentCell.toString().trim())
                    currentCell.clear()
                    if (currentRow.any { it.isNotBlank() }) rows.add(currentRow.toList())
                    currentRow.clear()
                }
                ch == '\n' -> {
                    currentRow.add(currentCell.toString().trim())
                    currentCell.clear()
                    if (currentRow.any { it.isNotBlank() }) rows.add(currentRow.toList())
                    currentRow.clear()
                }
                else -> currentCell.append(ch)
            }
            i++
        }

        if (currentCell.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(currentCell.toString().trim())
            if (currentRow.any { it.isNotBlank() }) rows.add(currentRow.toList())
        }
        return rows
    }

    private fun mapRowsToImportedTasks(rows: List<List<String>>): List<ImportedTaskRow> {
        if (rows.isEmpty()) return emptyList()

        val firstRow = rows.first().map { it.trim().lowercase(Locale.getDefault()) }
        val hasHeader = firstRow.any { cell ->
            cell in setOf("title", "task", "task title", "name", "category", "status", "due", "due date", "id", "#")
        }

        var idCol = -1
        var titleCol = 0
        var categoryCol = 1
        var statusCol = 2
        var dueCol = 3
        val dataRows: List<List<String>>

        if (hasHeader) {
            idCol = firstRow.indexOfFirst { it == "id" || it == "#" }
            titleCol = firstRow.indexOfFirst {
                it.contains("title") || it.contains("task") || it == "name"
            }.takeIf { it >= 0 } ?: if (idCol == 0) 1 else 0
            categoryCol = firstRow.indexOfFirst { it.contains("category") || it.contains("group") }
            statusCol = firstRow.indexOfFirst { it.contains("status") || it.contains("state") }
            dueCol = firstRow.indexOfFirst { it.contains("due") || it.contains("date") || it.contains("when") }
            dataRows = rows.drop(1)
        } else {
            dataRows = rows
        }

        return dataRows.mapNotNull { row ->
            // If no header and row starts with an integer ID, shift positional columns by 1
            val shiftForNumericId = !hasHeader &&
                row.size >= 3 &&
                row[0].toIntOrNull() != null &&
                row[1].toIntOrNull() == null
            val effTitleIdx = if (shiftForNumericId) 1 else titleCol
            val effCatIdx = if (shiftForNumericId) 2 else categoryCol
            val effStatusIdx = if (shiftForNumericId) 3 else statusCol
            val effDueIdx = if (shiftForNumericId) 4 else dueCol

            val title = row.getOrNull(effTitleIdx)?.trim().orEmpty()
            if (title.isBlank()) return@mapNotNull null

            val rawCategory = if (effCatIdx >= 0) row.getOrNull(effCatIdx).orEmpty() else ""
            val rawStatus = if (effStatusIdx >= 0) row.getOrNull(effStatusIdx).orEmpty() else ""
            val rawDue = if (effDueIdx >= 0) row.getOrNull(effDueIdx)?.trim().orEmpty() else ""

            ImportedTaskRow(
                title = title,
                category = parseCategory(rawCategory),
                status = parseStatus(rawStatus),
                dueLabel = rawDue.ifBlank { "Today" },
            )
        }
    }

    private fun parseCategory(raw: String): TaskCategory {
        val norm = raw.trim().lowercase(Locale.getDefault())
        return when {
            norm.contains("personal") || norm.contains("home") -> TaskCategory.PERSONAL
            norm.contains("goal") || norm.contains("focus") -> TaskCategory.GOALS
            else -> TaskCategory.WORK
        }
    }

    private fun parseStatus(raw: String): TaskStatus {
        val norm = raw.trim().lowercase(Locale.getDefault())
        return when {
            norm.contains("wait") -> TaskStatus.WAITING
            norm.contains("done") || norm.contains("complete") || norm == "yes" || norm == "true" -> TaskStatus.DONE
            else -> TaskStatus.PENDING
        }
    }

    private fun buildTasksWorksheetXml(tasks: List<WorkspaceTask>): String {
        val sb = StringBuilder()
        sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        sb.append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">""")
        sb.append("<cols>")
        sb.append("""<col min="1" max="1" width="8" customWidth="1"/>""")
        sb.append("""<col min="2" max="2" width="38" customWidth="1"/>""")
        sb.append("""<col min="3" max="3" width="16" customWidth="1"/>""")
        sb.append("""<col min="4" max="4" width="14" customWidth="1"/>""")
        sb.append("""<col min="5" max="5" width="16" customWidth="1"/>""")
        sb.append("</cols>")
        sb.append("<sheetData>")

        // Header Row (Row 1, style 1 = Bold)
        sb.append("""<row r="1">""")
        sb.append(inlineStringCell("A1", "ID", style = 1))
        sb.append(inlineStringCell("B1", "Title", style = 1))
        sb.append(inlineStringCell("C1", "Category", style = 1))
        sb.append(inlineStringCell("D1", "Status", style = 1))
        sb.append(inlineStringCell("E1", "Due", style = 1))
        sb.append("</row>")

        tasks.forEachIndexed { idx, task ->
            val r = idx + 2
            sb.append("""<row r="$r">""")
            sb.append("""<c r="A$r"><v>${idx + 1}</v></c>""")
            sb.append(inlineStringCell("B$r", task.title))
            sb.append(inlineStringCell("C$r", task.category.label))
            sb.append(inlineStringCell("D$r", task.status.label))
            sb.append(inlineStringCell("E$r", task.dueLabel))
            sb.append("</row>")
        }

        sb.append("</sheetData></worksheet>")
        return sb.toString()
    }

    private fun buildSummaryWorksheetXml(
        reportScopeLabel: String,
        pendingCount: Int,
        waitingCount: Int,
        doneCount: Int,
        totalCount: Int,
        completionRate: Int,
        workCount: Int,
        homeCount: Int,
        focusCount: Int,
        exportedAt: String,
    ): String {
        val rows = listOf(
            "Metric" to "Value",
            "Report Scope" to reportScopeLabel,
            "Pending Tasks" to pendingCount.toString(),
            "Waiting Tasks" to waitingCount.toString(),
            "Done Tasks" to doneCount.toString(),
            "Total Tasks" to totalCount.toString(),
            "Completion Rate" to "$completionRate%",
            "Home Panel - Work (Pending + Waiting)" to workCount.toString(),
            "Home Panel - Personal (Pending + Waiting)" to homeCount.toString(),
            "Home Panel - Focus (Pending + Waiting)" to focusCount.toString(),
            "Exported At" to exportedAt,
        )
        val sb = StringBuilder()
        sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        sb.append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">""")
        sb.append("<cols>")
        sb.append("""<col min="1" max="1" width="40" customWidth="1"/>""")
        sb.append("""<col min="2" max="2" width="22" customWidth="1"/>""")
        sb.append("</cols>")
        sb.append("<sheetData>")
        rows.forEachIndexed { idx, (label, value) ->
            val r = idx + 1
            val style = if (idx == 0) 1 else 0
            sb.append("""<row r="$r">""")
            sb.append(inlineStringCell("A$r", label, style = style))
            sb.append(inlineStringCell("B$r", value, style = style))
            sb.append("</row>")
        }
        sb.append("</sheetData></worksheet>")
        return sb.toString()
    }

    private fun inlineStringCell(ref: String, text: String, style: Int = 0): String {
        val sAttr = if (style > 0) """ s="$style"""" else ""
        return """<c r="$ref"$sAttr t="inlineStr"><is><t>${escapeXml(text)}</t></is></c>"""
    }

    private fun escapeXml(input: String): String = buildString(input.length) {
        for (ch in input) {
            when (ch) {
                '&' -> append("&amp;")
                '<' -> append("&lt;")
                '>' -> append("&gt;")
                '"' -> append("&quot;")
                '\'' -> append("&apos;")
                else -> if (ch.code >= 0x20 || ch == '\t' || ch == '\n' || ch == '\r') append(ch)
            }
        }
    }

    private fun columnIndexFromRef(ref: String): Int {
        var result = 0
        for (ch in ref) {
            if (ch in 'A'..'Z') {
                result = result * 26 + (ch - 'A' + 1)
            } else if (ch in 'a'..'z') {
                result = result * 26 + (ch - 'a' + 1)
            } else {
                break
            }
        }
        return (result - 1).coerceAtLeast(0)
    }

    private fun firstChildTagText(parent: Element, tagName: String): String? {
        val nodes = parent.getElementsByTagName(tagName)
        return if (nodes.length > 0) nodes.item(0).textContent else null
    }

    private fun newSecureDocumentBuilder() = DocumentBuilderFactory.newInstance().apply {
        runCatching { setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true) }
        runCatching { setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
        runCatching { setFeature("http://xml.org/sax/features/external-general-entities", false) }
        runCatching { setFeature("http://xml.org/sax/features/external-parameter-entities", false) }
        isExpandEntityReferences = false
    }.newDocumentBuilder()

    private fun writeZipTextEntry(zip: ZipOutputStream, path: String, content: String) {
        zip.putNextEntry(ZipEntry(path))
        zip.write(content.toByteArray(StandardCharsets.UTF_8))
        zip.closeEntry()
    }

    private fun ellipsizeText(text: String, maxChars: Int): String =
        if (text.length <= maxChars) text else text.take(maxChars - 1) + "\u2026"

    private const val CONTENT_TYPES_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/worksheets/sheet2.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
</Types>"""

    private const val ROOT_RELS_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""

    private const val WORKBOOK_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets>
    <sheet name="Tasks" sheetId="1" r:id="rId1"/>
    <sheet name="Summary" sheetId="2" r:id="rId2"/>
  </sheets>
</workbook>"""

    private const val WORKBOOK_RELS_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet2.xml"/>
  <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>"""

    private const val STYLES_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="2">
    <font><sz val="11"/><name val="Calibri"/></font>
    <font><b/><sz val="11"/><name val="Calibri"/></font>
  </fonts>
  <fills count="2">
    <fill><patternFill patternType="none"/></fill>
    <fill><patternFill patternType="gray125"/></fill>
  </fills>
  <borders count="1">
    <border><left/><right/><top/><bottom/><diagonal/></border>
  </borders>
  <cellStyleXfs count="1">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0"/>
  </cellStyleXfs>
  <cellXfs count="2">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
    <xf numFmtId="0" fontId="1" fillId="0" borderId="0" xfId="0" applyFont="1"/>
  </cellXfs>
</styleSheet>"""
}
