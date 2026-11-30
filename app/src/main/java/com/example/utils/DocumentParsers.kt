package com.example.utils

import android.content.Context
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import com.example.data.DocumentType
import com.example.data.ParsedDocumentResult
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.util.zip.ZipInputStream

object DocumentParsers {

    fun parseDocument(context: Context, uri: Uri?, type: DocumentType, sampleText: String = ""): ParsedDocumentResult {
        if (sampleText.isNotEmpty()) {
            return ParsedDocumentResult(
                title = "Sample Document",
                type = type,
                textContent = sampleText,
                pagesCount = 1
            )
        }

        if (uri == null) {
            return ParsedDocumentResult(title = "Unknown", type = type, error = "Invalid file URI")
        }

        return try {
            val fileName = getFileName(context, uri) ?: "Document"
            when (type) {
                DocumentType.PDF -> parsePdf(context, uri, fileName)
                DocumentType.WORD -> parseWord(context, uri, fileName)
                DocumentType.EXCEL -> parseExcel(context, uri, fileName)
                DocumentType.POWERPOINT -> parsePowerPoint(context, uri, fileName)
                DocumentType.UNKNOWN -> parseGeneric(context, uri, fileName)
            }
        } catch (e: Exception) {
            ParsedDocumentResult(
                title = "Error",
                type = type,
                error = "Failed to parse document: ${e.localizedMessage ?: e.toString()}"
            )
        }
    }

    private fun getFileName(context: Context, uri: Uri): String? {
        var name: String? = null
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val index = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (index != -1) {
                    name = it.getString(index)
                }
            }
        }
        if (name == null) {
            name = uri.lastPathSegment
        }
        return name
    }

    private fun parsePdf(context: Context, uri: Uri, fileName: String): ParsedDocumentResult {
        val pfd: ParcelFileDescriptor = context.contentResolver.openFileDescriptor(uri, "r")
            ?: return ParsedDocumentResult(title = fileName, type = DocumentType.PDF, error = "Cannot open PDF file descriptor")

        val renderer = PdfRenderer(pfd)
        val pageCount = renderer.pageCount
        val sb = StringBuilder()
        sb.append("PDF Document: $fileName\nTotal Pages: $pageCount\n\n")
        sb.append("--- [PDF Content Overview] ---\n")
        sb.append("This PDF document contains $pageCount pages. Use the page navigation bar below to view individual rendered pages.\n")
        renderer.close()
        pfd.close()

        return ParsedDocumentResult(
            title = fileName,
            type = DocumentType.PDF,
            textContent = sb.toString(),
            pagesCount = pageCount
        )
    }

    private fun parseWord(context: Context, uri: Uri, fileName: String): ParsedDocumentResult {
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: return ParsedDocumentResult(title = fileName, type = DocumentType.WORD, error = "Cannot read Word file")

        val sb = StringBuilder()
        sb.append("Word Document: $fileName\n\n")

        try {
            val zipInputStream = ZipInputStream(inputStream)
            var entry = zipInputStream.nextEntry
            var foundText = false
            while (entry != null) {
                if (entry.name == "word/document.xml") {
                    val reader = BufferedReader(InputStreamReader(zipInputStream, Charsets.UTF_8))
                    val xmlContent = reader.readText()
                    // Extract text between <w:t>...</w:t> tags
                    val regex = "<w:t[^>]*>(.*?)</w:t>".toRegex()
                    val matches = regex.findAll(xmlContent)
                    val paragraphs = mutableListOf<String>()
                    var currentParagraph = StringBuilder()
                    for (match in matches) {
                        val text = match.groupValues[1]
                        currentParagraph.append(text)
                        if (currentParagraph.length > 80) {
                            paragraphs.add(currentParagraph.toString())
                            currentParagraph = StringBuilder()
                        }
                    }
                    if (currentParagraph.isNotEmpty()) {
                        paragraphs.add(currentParagraph.toString())
                    }
                    if (paragraphs.isNotEmpty()) {
                        foundText = true
                        for (p in paragraphs) {
                            sb.append(p).append("\n\n")
                        }
                    }
                }
                zipInputStream.closeEntry()
                entry = zipInputStream.nextEntry
            }
            inputStream.close()

            if (!foundText) {
                sb.append("No text extracted or file format unsupported. Showing raw content info.")
            }
        } catch (e: Exception) {
            sb.append("Error parsing Word XML: ${e.localizedMessage}")
        }

        return ParsedDocumentResult(
            title = fileName,
            type = DocumentType.WORD,
            textContent = sb.toString()
        )
    }

    private fun parseExcel(context: Context, uri: Uri, fileName: String): ParsedDocumentResult {
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: return ParsedDocumentResult(title = fileName, type = DocumentType.EXCEL, error = "Cannot read Excel file")

        val sharedStrings = mutableListOf<String>()
        val sheets = mutableListOf<List<List<String>>>()
        val summarySb = StringBuilder()
        summarySb.append("Excel Spreadsheet: $fileName\n\n")

        try {
            val zipInputStream = ZipInputStream(inputStream)
            var entry = zipInputStream.nextEntry
            val sheetEntries = mutableMapOf<String, String>()

            while (entry != null) {
                when {
                    entry.name == "xl/sharedStrings.xml" -> {
                        val reader = BufferedReader(InputStreamReader(zipInputStream, Charsets.UTF_8))
                        val xml = reader.readText()
                        val regex = "<t[^>]*>(.*?)</t>".toRegex()
                        for (match in regex.findAll(xml)) {
                            sharedStrings.add(match.groupValues[1])
                        }
                    }
                    entry.name.startsWith("xl/worksheets/sheet") -> {
                        val reader = BufferedReader(InputStreamReader(zipInputStream, Charsets.UTF_8))
                        val xml = reader.readText()
                        sheetEntries[entry.name] = xml
                    }
                }
                zipInputStream.closeEntry()
                entry = zipInputStream.nextEntry
            }
            inputStream.close()

            // Parse sheet cells
            var sheetIndex = 1
            for ((_, xml) in sheetEntries.entries.sortedBy { it.key }) {
                summarySb.append("=== Sheet $sheetIndex ===\n")
                val rowRegex = "<row[^>]*>(.*?)</row>".toRegex()
                val cellRegex = "<c[^>]*>(.*?)</c>".toRegex()
                val vRegex = "<v[^>]*>(.*?)</v>".toRegex()

                val sheetRows = mutableListOf<List<String>>()
                for (rowMatch in rowRegex.findAll(xml)) {
                    val rowContent = rowMatch.groupValues[1]
                    val rowCells = mutableListOf<String>()
                    for (cellMatch in cellRegex.findAll(rowContent)) {
                        val cellContent = cellMatch.groupValues[1]
                        val vMatch = vRegex.find(cellContent)
                        if (vMatch != null) {
                            val vVal = vMatch.groupValues[1]
                            // Check if it references shared strings
                            val resolvedText = if (cellContent.contains("t=\"s\"")) {
                                val sIndex = vVal.toIntOrNull()
                                if (sIndex != null && sIndex in sharedStrings.indices) sharedStrings[sIndex] else vVal
                            } else {
                                vVal
                            }
                            rowCells.add(resolvedText)
                        } else {
                            rowCells.add("")
                        }
                    }
                    if (rowCells.isNotEmpty()) {
                        sheetRows.add(rowCells)
                        summarySb.append(rowCells.joinToString(" | ")).append("\n")
                    }
                }
                sheets.add(sheetRows)
                summarySb.append("\n")
                sheetIndex++
            }

            if (sheets.isEmpty()) {
                summarySb.append("No worksheets found or unparsable format.")
            }
        } catch (e: Exception) {
            summarySb.append("Error parsing Excel file: ${e.localizedMessage}")
        }

        return ParsedDocumentResult(
            title = fileName,
            type = DocumentType.EXCEL,
            textContent = summarySb.toString(),
            sheetsData = sheets
        )
    }

    private fun parsePowerPoint(context: Context, uri: Uri, fileName: String): ParsedDocumentResult {
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: return ParsedDocumentResult(title = fileName, type = DocumentType.POWERPOINT, error = "Cannot read PowerPoint file")

        val sb = StringBuilder()
        sb.append("PowerPoint Presentation: $fileName\n\n")
        val slides = mutableListOf<String>()

        try {
            val zipInputStream = ZipInputStream(inputStream)
            var entry = zipInputStream.nextEntry
            val slideEntries = mutableMapOf<String, String>()

            while (entry != null) {
                if (entry.name.startsWith("ppt/slides/slide")) {
                    val reader = BufferedReader(InputStreamReader(zipInputStream, Charsets.UTF_8))
                    val xml = reader.readText()
                    slideEntries[entry.name] = xml
                }
                zipInputStream.closeEntry()
                entry = zipInputStream.nextEntry
            }
            inputStream.close()

            var slideNum = 1
            for ((_, xml) in slideEntries.entries.sortedBy { it.key }) {
                val slideSb = StringBuilder()
                val regex = "<a:t[^>]*>(.*?)</a:t>".toRegex()
                for (match in regex.findAll(xml)) {
                    slideSb.append(match.groupValues[1]).append(" ")
                }
                val slideText = slideSb.toString().trim()
                slides.add(slideText)
                sb.append("--- Slide $slideNum ---\n").append(if (slideText.isNotEmpty()) slideText else "(Empty slide)").append("\n\n")
                slideNum++
            }

            if (slides.isEmpty()) {
                sb.append("No slides found or unsupported presentation format.")
            }
        } catch (e: Exception) {
            sb.append("Error parsing presentation: ${e.localizedMessage}")
        }

        return ParsedDocumentResult(
            title = fileName,
            type = DocumentType.POWERPOINT,
            textContent = sb.toString(),
            slidesData = slides,
            pagesCount = if (slides.isNotEmpty()) slides.size else 1
        )
    }

    private fun parseGeneric(context: Context, uri: Uri, fileName: String): ParsedDocumentResult {
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: return ParsedDocumentResult(title = fileName, type = DocumentType.UNKNOWN, error = "Cannot read file")
        val text = BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8)).readText()
        inputStream.close()
        return ParsedDocumentResult(
            title = fileName,
            type = DocumentType.UNKNOWN,
            textContent = text
        )
    }
}
