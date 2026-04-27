// ============================================================
// NOTES VIEWMODEL
// Location: ui/screens/notes/NotesViewModel.kt
// ============================================================
package com.smartlife.manager.ui.screens.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartlife.manager.domain.model.Note
import com.smartlife.manager.domain.model.NoteColor
import com.smartlife.manager.domain.usecase.note.NoteUseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotesUiState(
    val isLoading: Boolean = true,
    val notes: List<Note> = emptyList(),
    val searchQuery: String = "",
    val snackbarMessage: String? = null
)

data class NoteDetailUiState(
    val isLoading: Boolean = false,
    val title: String = "",
    val content: String = "",
    val color: NoteColor = NoteColor.DEFAULT,
    val isPinned: Boolean = false,
    val isSaved: Boolean = false,
    val isEditMode: Boolean = false,
    val errorMessage: String? = null
)

@OptIn(FlowPreview::class)
@HiltViewModel
class NotesViewModel @Inject constructor(
    private val noteUseCases: NoteUseCases
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotesUiState())
    val uiState: StateFlow<NotesUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")

    init {
        loadNotes()
    }

    private fun loadNotes() {
        viewModelScope.launch {
            _searchQuery
                .debounce(300L)
                .flatMapLatest { query ->
                    if (query.isBlank()) noteUseCases.getAllNotes()
                    else noteUseCases.searchNotes(query)
                }
                .catch { e -> _uiState.value = _uiState.value.copy(isLoading = false) }
                .collect { notes ->
                    _uiState.value = _uiState.value.copy(isLoading = false, notes = notes)
                }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            noteUseCases.deleteNote(note)
            _uiState.value = _uiState.value.copy(snackbarMessage = "Note deleted")
        }
    }

    fun togglePin(note: Note) {
        viewModelScope.launch {
            noteUseCases.togglePin(note.id, !note.isPinned)
        }
    }

    fun clearSnackbar() { _uiState.value = _uiState.value.copy(snackbarMessage = null) }
}

// ─── Note Detail ViewModel ────────────────────────────────
@HiltViewModel
class NoteDetailViewModel @Inject constructor(
    private val noteUseCases: NoteUseCases
) : ViewModel() {

    private val _uiState = MutableStateFlow(NoteDetailUiState())
    val uiState: StateFlow<NoteDetailUiState> = _uiState.asStateFlow()

    fun loadNote(noteId: Long) {
        if (noteId == -1L) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val note = noteUseCases.getAllNotes().first().find { it.id == noteId }
            note?.let {
                _uiState.value = NoteDetailUiState(
                    title = it.title,
                    content = it.content,
                    color = it.color,
                    isPinned = it.isPinned,
                    isEditMode = true,
                    isLoading = false
                )
            } ?: run { _uiState.value = _uiState.value.copy(isLoading = false) }
        }
    }

    fun updateTitle(t: String) { _uiState.value = _uiState.value.copy(title = t) }
    fun updateContent(c: String) { _uiState.value = _uiState.value.copy(content = c) }
    fun updateColor(c: NoteColor) { _uiState.value = _uiState.value.copy(color = c) }
    fun togglePin() { _uiState.value = _uiState.value.copy(isPinned = !_uiState.value.isPinned) }

    fun saveNote(noteId: Long) {
        viewModelScope.launch {
            val state = _uiState.value
            if (state.title.isBlank() && state.content.isBlank()) {
                _uiState.value = state.copy(errorMessage = "Note is empty")
                return@launch
            }
            _uiState.value = state.copy(isLoading = true)
            val note = Note(
                id = if (noteId != -1L) noteId else 0,
                title = state.title,
                content = state.content,
                color = state.color,
                isPinned = state.isPinned
            )
            val result = if (noteId != -1L) noteUseCases.updateNote(note)
            else noteUseCases.addNote(note).map { }
            result.fold(
                onSuccess = { _uiState.value = state.copy(isSaved = true, isLoading = false) },
                onFailure = { _uiState.value = state.copy(errorMessage = it.message, isLoading = false) }
            )
        }
    }
}
