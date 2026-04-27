// ============================================================
// NOTE USE CASES
// Location: domain/usecase/note/NoteUseCases.kt
// ============================================================
package com.smartlife.manager.domain.usecase.note

import com.smartlife.manager.domain.model.Note
import com.smartlife.manager.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import java.util.Date
import javax.inject.Inject

class GetAllNotesUseCase @Inject constructor(private val repo: NoteRepository) {
    operator fun invoke(): Flow<List<Note>> = repo.getAllNotes()
}

class GetPinnedNotesUseCase @Inject constructor(private val repo: NoteRepository) {
    operator fun invoke(): Flow<List<Note>> = repo.getPinnedNotes()
}

class SearchNotesUseCase @Inject constructor(private val repo: NoteRepository) {
    operator fun invoke(query: String): Flow<List<Note>> = repo.searchNotes(query)
}

class AddNoteUseCase @Inject constructor(private val repo: NoteRepository) {
    suspend operator fun invoke(note: Note): Result<Long> {
        if (note.title.isBlank() && note.content.isBlank()) {
            return Result.failure(IllegalArgumentException("Note cannot be empty"))
        }
        return try { Result.success(repo.insertNote(note)) } catch (e: Exception) { Result.failure(e) }
    }
}

class UpdateNoteUseCase @Inject constructor(private val repo: NoteRepository) {
    suspend operator fun invoke(note: Note): Result<Unit> {
        return try {
            repo.updateNote(note.copy(updatedAt = Date()))
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }
}

class DeleteNoteUseCase @Inject constructor(private val repo: NoteRepository) {
    suspend operator fun invoke(note: Note) = repo.deleteNote(note)
    suspend operator fun invoke(id: Long) = repo.deleteNoteById(id)
}

class ToggleNotePinUseCase @Inject constructor(private val repo: NoteRepository) {
    suspend operator fun invoke(id: Long, isPinned: Boolean) = repo.toggleNotePin(id, isPinned)
}

/** Wrapper for all note use cases */
data class NoteUseCases(
    val getAllNotes: GetAllNotesUseCase,
    val getPinnedNotes: GetPinnedNotesUseCase,
    val searchNotes: SearchNotesUseCase,
    val addNote: AddNoteUseCase,
    val updateNote: UpdateNoteUseCase,
    val deleteNote: DeleteNoteUseCase,
    val togglePin: ToggleNotePinUseCase
)
