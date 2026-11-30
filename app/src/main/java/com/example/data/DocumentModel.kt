package com.example.data

import android.net.Uri

enum class DocumentType {
    PDF, WORD, EXCEL, POWERPOINT, UNKNOWN
}

data class DocumentItem(
    val id: String,
    val name: String,
    val uri: Uri?,
    val type: DocumentType,
    val sizeBytes: Long = 0L,
    val lastOpened: Long = System.currentTimeMillis(),
    val isSample: Boolean = false,
    val sampleContentText: String = ""
)

data class ParsedDocumentResult(
    val title: String,
    val type: DocumentType,
    val textContent: String = "",
    val pagesCount: Int = 1,
    val sheetsData: List<List<List<String>>> = emptyList(), // For Excel: list of sheets -> rows -> cells
    val slidesData: List<String> = emptyList(), // For PowerPoint: list of slide texts
    val error: String? = null
)
