// ============================================================
// HILT DI MODULES
// Location: di/AppModule.kt
// Hilt uses these @Module classes to know HOW to create
// each dependency when it's needed.
// ============================================================
package com.smartlife.manager.di

import android.content.Context
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.smartlife.manager.data.local.SmartLifeDatabase
import com.smartlife.manager.data.local.dao.HabitDao
import com.smartlife.manager.data.local.dao.NoteDao
import com.smartlife.manager.data.local.dao.TaskDao
import com.smartlife.manager.data.repository.*
import com.smartlife.manager.domain.repository.*
import com.smartlife.manager.domain.usecase.habit.*
import com.smartlife.manager.domain.usecase.note.*
import com.smartlife.manager.domain.usecase.task.*
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// ─── Database Module ──────────────────────────────────────
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SmartLifeDatabase {
        return Room.databaseBuilder(
            context,
            SmartLifeDatabase::class.java,
            SmartLifeDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()  // for dev; use migrations in prod
            .build()
    }

    @Provides
    fun provideTaskDao(db: SmartLifeDatabase): TaskDao = db.taskDao()

    @Provides
    fun provideHabitDao(db: SmartLifeDatabase): HabitDao = db.habitDao()

    @Provides
    fun provideNoteDao(db: SmartLifeDatabase): NoteDao = db.noteDao()
}

// ─── Firebase Module ──────────────────────────────────────
@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()
}

// ─── Repository Module ────────────────────────────────────
// @Binds tells Hilt: "when someone needs TaskRepository, give them TaskRepositoryImpl"
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTaskRepository(impl: TaskRepositoryImpl): TaskRepository

    @Binds
    @Singleton
    abstract fun bindHabitRepository(impl: HabitRepositoryImpl): HabitRepository

    @Binds
    @Singleton
    abstract fun bindNoteRepository(impl: NoteRepositoryImpl): NoteRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository
}

// ─── Use Case Module ──────────────────────────────────────
@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    @Singleton
    fun provideTaskUseCases(repo: TaskRepository) = TaskUseCases(
        getAllTasks = GetAllTasksUseCase(repo),
        getTasksByStatus = GetTasksByStatusUseCase(repo),
        getTasksByPriority = GetTasksByPriorityUseCase(repo),
        addTask = AddTaskUseCase(repo),
        updateTask = UpdateTaskUseCase(repo),
        deleteTask = DeleteTaskUseCase(repo),
        toggleCompletion = ToggleTaskCompletionUseCase(repo),
        getTasksDueBy = GetTasksDueByUseCase(repo)
    )

    @Provides
    @Singleton
    fun provideHabitUseCases(repo: HabitRepository) = HabitUseCases(
        getAllHabits = GetAllHabitsUseCase(repo),
        addHabit = AddHabitUseCase(repo),
        updateHabit = UpdateHabitUseCase(repo),
        deleteHabit = DeleteHabitUseCase(repo),
        markCompleted = MarkHabitCompletedUseCase(repo),
        unmarkCompleted = UnmarkHabitCompletedUseCase(repo),
        getCompletedToday = GetHabitsCompletedTodayUseCase(repo)
    )

    @Provides
    @Singleton
    fun provideNoteUseCases(repo: NoteRepository) = NoteUseCases(
        getAllNotes = GetAllNotesUseCase(repo),
        getPinnedNotes = GetPinnedNotesUseCase(repo),
        searchNotes = SearchNotesUseCase(repo),
        addNote = AddNoteUseCase(repo),
        updateNote = UpdateNoteUseCase(repo),
        deleteNote = DeleteNoteUseCase(repo),
        togglePin = ToggleNotePinUseCase(repo)
    )
}
