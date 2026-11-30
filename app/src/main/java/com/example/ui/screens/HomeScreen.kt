package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DocumentItem
import com.example.data.DocumentType
import com.example.ui.viewmodel.DocumentViewModel
import com.example.ui.viewmodel.ReaderScreenState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: DocumentViewModel) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val pdfLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { viewModel.openDocumentFromUri(context, it, DocumentType.PDF) }
    }
    val wordLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { viewModel.openDocumentFromUri(context, it, DocumentType.WORD) }
    }
    val excelLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { viewModel.openDocumentFromUri(context, it, DocumentType.EXCEL) }
    }
    val pptLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { viewModel.openDocumentFromUri(context, it, DocumentType.POWERPOINT) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (state.isMarathi) "डॉक्युमेंट रीडर" else "DocReader",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("app_title")
                        )
                        Text(
                            text = if (state.isMarathi) "वर्ड, एक्सेल, पीपीटी आणि पीडीएफ रीडर" else "Word, Excel, PPT & PDF Reader",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = { viewModel.setLanguage(!state.isMarathi) },
                        modifier = Modifier.testTag("language_toggle_button")
                    ) {
                        Icon(Icons.Default.Language, contentDescription = "Language", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (state.isMarathi) "English" else "मराठी")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hero_banner_card"),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = if (state.isMarathi) "सर्व दस्तऐवज एकाच ठिकाणी" else "All Your Documents in One Place",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (state.isMarathi)
                                "तुमच्या डिव्हाइसवरील किंवा नमुना फाइल्समधून Word, Excel, PowerPoint आणि PDF दस्तऐवज सहजपणे उघडा आणि वाचा."
                            else
                                "Easily open and read Word, Excel, PowerPoint, and PDF files from your device storage or samples.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.navigateTo(ReaderScreenState.SAMPLES) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("explore_samples_button")
                        ) {
                            Icon(Icons.Default.Explore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (state.isMarathi) "नमुना दस्तऐवज पहा (Samples)" else "Explore Sample Docs")
                        }
                    }
                }
            }

            item {
                Text(
                    text = if (state.isMarathi) "फॉरमॅटनुसार उघडा (Open by Format)" else "Open by Document Type",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DocumentTypeCard(
                            title = "PDF Reader",
                            subtitle = if (state.isMarathi) "पीडीएफ दस्तऐवज" else "PDF Files",
                            icon = Icons.Default.PictureAsPdf,
                            color = Color(0xFFE53935),
                            modifier = Modifier.weight(1f),
                            testTag = "open_pdf_card"
                        ) {
                            pdfLauncher.launch(arrayOf("application/pdf"))
                        }
                        DocumentTypeCard(
                            title = "Word (.docx)",
                            subtitle = if (state.isMarathi) "वर्ड डॉक्युमेंट्स" else "Word Files",
                            icon = Icons.Default.Description,
                            color = Color(0xFF1E88E5),
                            modifier = Modifier.weight(1f),
                            testTag = "open_word_card"
                        ) {
                            wordLauncher.launch(arrayOf(
                                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                "application/msword"
                            ))
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DocumentTypeCard(
                            title = "Excel (.xlsx)",
                            subtitle = if (state.isMarathi) "एक्सेल स्प्रेडशीट्स" else "Spreadsheets",
                            icon = Icons.Default.TableChart,
                            color = Color(0xFF43A047),
                            modifier = Modifier.weight(1f),
                            testTag = "open_excel_card"
                        ) {
                            excelLauncher.launch(arrayOf(
                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                "application/vnd.ms-excel"
                            ))
                        }
                        DocumentTypeCard(
                            title = "PowerPoint",
                            subtitle = if (state.isMarathi) "प्रेझेंटेशन्स" else "Presentations",
                            icon = Icons.Default.Slideshow,
                            color = Color(0xFFFB8C00),
                            modifier = Modifier.weight(1f),
                            testTag = "open_ppt_card"
                        ) {
                            pptLauncher.launch(arrayOf(
                                "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                                "application/vnd.ms-powerpoint"
                            ))
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (state.isMarathi) "अलीकडील फाइल्स (Recent Files)" else "Recent Documents",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(
                        onClick = { viewModel.navigateTo(ReaderScreenState.SAMPLES) },
                        modifier = Modifier.testTag("view_all_samples_button")
                    ) {
                        Text(if (state.isMarathi) "सर्व पहा" else "View All")
                    }
                }
            }

            items(state.recentDocuments) { doc ->
                DocumentRowItem(doc = doc, isMarathi = state.isMarathi) {
                    if (doc.isSample) {
                        viewModel.openSampleDocument(context, doc)
                    } else if (doc.uri != null) {
                        viewModel.openDocumentFromUri(context, doc.uri, doc.type)
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun DocumentTypeCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(110.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(28.dp)
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun DocumentRowItem(doc: DocumentItem, isMarathi: Boolean, onClick: () -> Unit) {
    val icon = when (doc.type) {
        DocumentType.PDF -> Icons.Default.PictureAsPdf
        DocumentType.WORD -> Icons.Default.Description
        DocumentType.EXCEL -> Icons.Default.TableChart
        DocumentType.POWERPOINT -> Icons.Default.Slideshow
        DocumentType.UNKNOWN -> Icons.Default.InsertDriveFile
    }
    val iconTint = when (doc.type) {
        DocumentType.PDF -> Color(0xFFE53935)
        DocumentType.WORD -> Color(0xFF1E88E5)
        DocumentType.EXCEL -> Color(0xFF43A047)
        DocumentType.POWERPOINT -> Color(0xFFFB8C00)
        DocumentType.UNKNOWN -> Color.Gray
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("document_row_item_${doc.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = iconTint.copy(alpha = 0.15f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = doc.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (doc.isSample) (if (isMarathi) "नमुना फाइल (Sample)" else "Sample File") else doc.type.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Default.ArrowForwardIos,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
