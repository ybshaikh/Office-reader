package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.DocumentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(viewModel: DocumentViewModel) {
    val state by viewModel.uiState.collectAsState()
    val doc = state.currentDocument
    val result = state.parsedResult
    val context = LocalContext.current

    var showSearch by remember { mutableStateOf(false) }
    var showFontMenu by remember { mutableStateOf(false) }
    var isEditingMode by remember { mutableStateOf(false) }
    var editableText by remember { mutableStateOf(result?.textContent ?: "") }

    // Update editableText when result changes
    LaunchedEffect(result?.textContent) {
        editableText = result?.textContent ?: ""
    }

    // 2-Finger Zoom & Pan state
    var scale by remember { mutableStateOf(1f) }
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = doc?.name ?: "Document Reader",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier.testTag("reader_document_title")
                        )
                        Text(
                            text = if (isEditingMode) (if (state.isMarathi) "एकाड मोड (Edit & Copy Mode)" else "Edit & Copy Mode") else (doc?.type?.name ?: ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.closeDocument() },
                        modifier = Modifier.testTag("reader_back_button")
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Toggle Edit / Select / Copy Mode
                    IconButton(
                        onClick = { isEditingMode = !isEditingMode },
                        modifier = Modifier.testTag("toggle_edit_mode_button")
                    ) {
                        Icon(
                            imageVector = if (isEditingMode) Icons.Default.Visibility else Icons.Default.Edit,
                            contentDescription = "Toggle Edit / Read Mode",
                            tint = if (isEditingMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Copy All text button
                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val textToCopy = if (isEditingMode) editableText else (result?.textContent ?: "")
                            val clip = ClipData.newPlainText("Document Text", textToCopy)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, if (state.isMarathi) "मजकूर कॉपी केला!" else "Copied to clipboard!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("copy_all_button")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy All Text")
                    }

                    // Reset zoom button
                    if (!isEditingMode && (scale != 1f || offsetX != 0f || offsetY != 0f)) {
                        IconButton(
                            onClick = { scale = 1f; offsetX = 0f; offsetY = 0f },
                            modifier = Modifier.testTag("reset_zoom_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reset Zoom")
                        }
                    }

                    IconButton(
                        onClick = { showSearch = !showSearch },
                        modifier = Modifier.testTag("search_toggle_button")
                    ) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }

                    Box {
                        IconButton(
                            onClick = { showFontMenu = true },
                            modifier = Modifier.testTag("font_size_menu_button")
                        ) {
                            Icon(Icons.Default.FormatSize, contentDescription = "Font Size")
                        }
                        DropdownMenu(
                            expanded = showFontMenu,
                            onDismissRequest = { showFontMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Small (12sp)") },
                                onClick = { viewModel.setFontSize(12); showFontMenu = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Normal (16sp)") },
                                onClick = { viewModel.setFontSize(16); showFontMenu = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Large (20sp)") },
                                onClick = { viewModel.setFontSize(20); showFontMenu = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Extra Large (24sp)") },
                                onClick = { viewModel.setFontSize(24); showFontMenu = false }
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (showSearch) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = { viewModel.setSearchQuery(it) },
                            placeholder = { Text(if (state.isMarathi) "दस्तऐवजात शोधा..." else "Search in document...") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("search_input_field"),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            trailingIcon = {
                                if (state.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${state.searchResultsCount} matches",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }

            when {
                state.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                result?.error != null -> {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Error, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = result.error ?: "Unknown error",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
                isEditingMode -> {
                    // Editing / Scratchpad Mode with Full Select, Copy, Cut, Paste support
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = if (state.isMarathi) "येथे मजकूर निवडा, कॉपी, कट किंवा पेस्ट करा:" else "Select, copy, cut, or paste text below:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        OutlinedTextField(
                            value = editableText,
                            onValueChange = { editableText = it },
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("editable_document_text_field"),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = state.fontSizeSp.sp),
                            label = { Text("Document Content Editor") }
                        )
                    }
                }
                else -> {
                    // Document content with SelectionContainer (Select & Copy) & 2-Finger Zoom/Pan
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    scale = (scale * zoom).coerceIn(0.8f, 5.0f)
                                    offsetX += pan.x
                                    offsetY += pan.y
                                }
                            }
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer(
                                    scaleX = scale,
                                    scaleY = scale,
                                    translationX = offsetX,
                                    translationY = offsetY
                                )
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("document_content_card"),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(16.dp),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(modifier = Modifier.padding(20.dp)) {
                                        Text(
                                            text = result?.title ?: "",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        HorizontalDivider()
                                        Spacer(modifier = Modifier.height(12.dp))
                                        
                                        // SelectionContainer allows selecting and copying text natively
                                        SelectionContainer {
                                            Text(
                                                text = result?.textContent ?: "",
                                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = state.fontSizeSp.sp),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.testTag("document_body_text")
                                            )
                                        }
                                    }
                                }
                            }

                            item {
                                Spacer(modifier = Modifier.height(32.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
