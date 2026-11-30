package com.example.ui.screens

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
import com.example.data.DocumentType
import com.example.data.SampleDocuments
import com.example.ui.viewmodel.DocumentViewModel
import com.example.ui.viewmodel.ReaderScreenState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SampleDocsScreen(viewModel: DocumentViewModel) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isMarathi) "नमुना दस्तऐवज (Sample Documents)" else "Sample Documents") },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.navigateTo(ReaderScreenState.HOME) },
                        modifier = Modifier.testTag("back_button")
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = if (state.isMarathi)
                        "कोणतीही फाइल उघडून वाचण्यासाठी खालील नमुन्यांवर टॅप करा:"
                    else
                        "Tap any sample document below to instantly open and read:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            items(SampleDocuments.samples) { sample ->
                val icon = when (sample.type) {
                    DocumentType.PDF -> Icons.Default.PictureAsPdf
                    DocumentType.WORD -> Icons.Default.Description
                    DocumentType.EXCEL -> Icons.Default.TableChart
                    DocumentType.POWERPOINT -> Icons.Default.Slideshow
                    else -> Icons.Default.InsertDriveFile
                }
                val iconTint = when (sample.type) {
                    DocumentType.PDF -> Color(0xFFE53935)
                    DocumentType.WORD -> Color(0xFF1E88E5)
                    DocumentType.EXCEL -> Color(0xFF43A047)
                    DocumentType.POWERPOINT -> Color(0xFFFB8C00)
                    else -> Color.Gray
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.openSampleDocument(context, sample) }
                        .testTag("sample_item_${sample.id}"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = iconTint.copy(alpha = 0.15f),
                            modifier = Modifier.size(50.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(28.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = sample.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${sample.type.name} • ${sample.sizeBytes / 1024} KB",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = { viewModel.openSampleDocument(context, sample) },
                            modifier = Modifier.testTag("open_sample_${sample.id}")
                        ) {
                            Text(if (state.isMarathi) "वाचा" else "Read")
                        }
                    }
                }
            }
        }
    }
}
