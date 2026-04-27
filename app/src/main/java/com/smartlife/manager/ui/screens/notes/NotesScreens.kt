// ============================================================
// NOTES SCREEN + NOTE DETAIL SCREEN
// Location: ui/screens/notes/NotesScreens.kt
// ============================================================
package com.smartlife.manager.ui.screens.notes

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smartlife.manager.domain.model.Note
import com.smartlife.manager.domain.model.NoteColor
import com.smartlife.manager.ui.components.EmptyState
import com.smartlife.manager.ui.components.LoadingScreen
import com.smartlife.manager.util.toDisplayDate

// ─── NOTES LIST SCREEN ─────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen(
    onNavigateBack: () -> Unit,
    onNoteClick: (Long) -> Unit,
    onAddNote: () -> Unit,
    viewModel: NotesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notes", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddNote) {
                Icon(Icons.Default.Add, "New Note")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search bar
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = viewModel::updateSearchQuery,
                placeholder = { Text("Search notes...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                            Icon(Icons.Default.Clear, "Clear")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(28.dp),
                singleLine = true
            )

            if (uiState.isLoading) {
                LoadingScreen()
            } else if (uiState.notes.isEmpty()) {
                EmptyState(
                    icon = Icons.Default.StickyNote2,
                    title = if (uiState.searchQuery.isBlank()) "No notes yet" else "No results",
                    subtitle = if (uiState.searchQuery.isBlank())
                        "Tap + to write your first note"
                    else "Try a different search term",
                    actionLabel = if (uiState.searchQuery.isBlank()) "Add Note" else null,
                    onAction = if (uiState.searchQuery.isBlank()) onAddNote else null
                )
            } else {
                // Staggered grid for note cards
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalItemSpacing = 12.dp,
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(uiState.notes, key = { it.id }) { note ->
                        NoteGridCard(
                            note = note,
                            onClick = { onNoteClick(note.id) },
                            onPin = { viewModel.togglePin(note) },
                            onDelete = { viewModel.deleteNote(note) }
                        )
                    }
                    item(span = StaggeredGridItemSpan.FullLine) {
                        Spacer(Modifier.height(80.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun NoteGridCard(
    note: Note,
    onClick: () -> Unit,
    onPin: () -> Unit,
    onDelete: () -> Unit
) {
    val bgColor = remember(note.color) {
        try { Color(android.graphics.Color.parseColor(note.color.hex)) }
        catch (e: Exception) { Color.White }
    }
    var showMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                if (note.title.isNotBlank()) {
                    Text(
                        text = note.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                        color = Color(0xFF1C1B1F)
                    )
                }
                Box {
                    IconButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            Icons.Default.MoreVert,
                            null,
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFF49454F)
                        )
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(if (note.isPinned) "Unpin" else "Pin") },
                            onClick = { showMenu = false; onPin() },
                            leadingIcon = {
                                Icon(
                                    if (note.isPinned) Icons.Default.PushPin else Icons.Default.PushPin,
                                    null
                                )
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                            onClick = { showMenu = false; onDelete() },
                            leadingIcon = {
                                Icon(Icons.Default.DeleteOutline, null, tint = MaterialTheme.colorScheme.error)
                            }
                        )
                    }
                }
            }

            if (note.content.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = note.content,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 8,
                    overflow = TextOverflow.Ellipsis,
                    color = Color(0xFF49454F)
                )
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = note.updatedAt.toDisplayDate(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF79747E)
                )
                if (note.isPinned) {
                    Icon(
                        Icons.Default.PushPin,
                        "Pinned",
                        modifier = Modifier.size(12.dp),
                        tint = Color(0xFF79747E)
                    )
                }
            }
        }
    }
}

// ─── NOTE DETAIL SCREEN ────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteDetailScreen(
    noteId: Long,
    onNavigateBack: () -> Unit,
    viewModel: NoteDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showColorPicker by remember { mutableStateOf(false) }

    val bgColor = remember(uiState.color) {
        try { Color(android.graphics.Color.parseColor(uiState.color.hex)) }
        catch (e: Exception) { Color.White }
    }

    LaunchedEffect(noteId) { viewModel.loadNote(noteId) }
    LaunchedEffect(uiState.isSaved) { if (uiState.isSaved) onNavigateBack() }

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = { viewModel.saveNote(noteId) }) {
                        Icon(Icons.Default.ArrowBack, "Save & Back")
                    }
                },
                actions = {
                    // Pin toggle
                    IconButton(onClick = viewModel::togglePin) {
                        Icon(
                            imageVector = Icons.Default.PushPin,
                            contentDescription = "Pin",
                            tint = if (uiState.isPinned)
                                MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        )
                    }
                    // Color picker
                    IconButton(onClick = { showColorPicker = !showColorPicker }) {
                        Icon(Icons.Default.Palette, "Color", tint = Color(0xFF49454F))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
        ) {
            // Color picker row
            AnimatedVisibility(visible = showColorPicker) {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NoteColor.values().forEach { noteColor ->
                        val c = remember(noteColor.hex) {
                            try { Color(android.graphics.Color.parseColor(noteColor.hex)) }
                            catch (e: Exception) { Color.White }
                        }
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(c)
                                .clickable { viewModel.updateColor(noteColor); showColorPicker = false },
                            contentAlignment = Alignment.Center
                        ) {
                            if (uiState.color == noteColor) {
                                Icon(Icons.Default.Check, null, Modifier.size(14.dp), tint = Color(0xFF49454F))
                            }
                        }
                    }
                }
            }

            // Title
            BasicTextField(
                value = uiState.title,
                onValueChange = viewModel::updateTitle,
                textStyle = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1B1F)
                ),
                decorationBox = { inner ->
                    if (uiState.title.isEmpty()) {
                        Text(
                            "Title",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = Color(0xFF79747E),
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                    inner()
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))
            Divider(color = Color(0xFF79747E).copy(alpha = 0.3f))
            Spacer(Modifier.height(12.dp))

            // Content
            BasicTextField(
                value = uiState.content,
                onValueChange = viewModel::updateContent,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color(0xFF1C1B1F)),
                decorationBox = { inner ->
                    if (uiState.content.isEmpty()) {
                        Text("Start writing...", style = MaterialTheme.typography.bodyLarge.copy(color = Color(0xFF79747E)))
                    }
                    inner()
                },
                modifier = Modifier.fillMaxWidth().weight(1f)
            )
        }
    }
}

// Workaround import for BasicTextField
@Composable
private fun BasicTextField(
    value: String,
    onValueChange: (String) -> Unit,
    textStyle: androidx.compose.ui.text.TextStyle,
    modifier: Modifier = Modifier,
    decorationBox: @Composable (innerTextField: @Composable () -> Unit) -> Unit = { it() }
) {
    androidx.compose.foundation.text.BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = textStyle,
        modifier = modifier,
        decorationBox = decorationBox
    )
}
