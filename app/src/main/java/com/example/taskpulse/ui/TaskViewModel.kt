package com.example.taskpulse.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskpulse.data.ActiveWorkSession
import com.example.taskpulse.data.AppSettings
import com.example.taskpulse.data.BookItem
import com.example.taskpulse.data.DailySnapshot
import com.example.taskpulse.data.PerformanceCalculator
import com.example.taskpulse.data.PerformanceSummary
import com.example.taskpulse.data.QuickNote
import com.example.taskpulse.data.StatsRange
import com.example.taskpulse.data.TaskItem
import com.example.taskpulse.data.TaskPriority
import com.example.taskpulse.data.TaskRepository
import com.example.taskpulse.data.WorkSessionEntry
import com.example.taskpulse.ui.theme.AccentPresets
import com.example.taskpulse.ui.theme.TaskFontStyle
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class TaskFilter(val label: String) {
    REMAINING("Left"),
    DAILY("Daily"),
    COMPLETED("Done"),
    ALL("All")
}

data class TaskUiState(
    val allTasks: List<TaskItem> = emptyList(),
    val dailyTasks: List<TaskItem> = emptyList(),
    val oneTimeTasks: List<TaskItem> = emptyList(),
    val books: List<BookItem> = emptyList(),
    val activeWorkSession: ActiveWorkSession? = null,
    val workSessions: List<WorkSessionEntry> = emptyList(),
    val notes: List<QuickNote> = emptyList(),
    val historyByDate: Map<String, DailySnapshot> = emptyMap(),
    val dailyTotalCount: Int = 0,
    val dailyDoneCount: Int = 0,
    val remainingCount: Int = 0,
    val completedCount: Int = 0,
    val completedOneTimeCount: Int = 0,
    val filter: TaskFilter = TaskFilter.REMAINING,
    val fontStyle: TaskFontStyle = TaskFontStyle.MODERN_SANS,
    val accentArgb: Long = AccentPresets.DEFAULT_EMERALD,
    val settings: AppSettings = AppSettings(),
    val statsRange: StatsRange = StatsRange.WEEK,
    val performance: PerformanceSummary = PerformanceSummary(emptyList(), 0, 0, 0, 0)
)

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TaskRepository.get(application)
    private val selectedFilter = MutableStateFlow(TaskFilter.REMAINING)
    private val selectedRange = MutableStateFlow(StatsRange.WEEK)

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val baseState = combine(
        repository.tasks,
        selectedFilter,
        repository.fontStyle,
        repository.history,
        selectedRange
    ) { tasks, filter, fontStyle, history, range ->
        val sorter = compareByDescending<TaskItem> { it.isTimerRunning }
            .thenBy { it.isDone }
            .thenBy { it.priority.sortOrder }
            .thenBy { it.windowStartMinutes ?: Int.MAX_VALUE }
            .thenBy { it.dueAtMillis ?: Long.MAX_VALUE }
            .thenByDescending { it.createdAtMillis }

        val todayIso = LocalDate.now().toString()
        val allDaily = tasks.filter { it.isDaily }.sortedWith(sorter)
        val allOneTime = tasks.filterNot { it.isDaily }.sortedWith(sorter)
        val todayOneTime = allOneTime.filter { it.scheduledDateIso == null || it.scheduledDateIso <= todayIso }

        val visibleDaily = when (filter) {
            TaskFilter.REMAINING -> allDaily.filterNot { it.isDone }
            TaskFilter.DAILY -> allDaily
            TaskFilter.COMPLETED -> allDaily.filter { it.isDone }
            TaskFilter.ALL -> allDaily
        }

        val visibleOneTime = when (filter) {
            TaskFilter.REMAINING -> todayOneTime.filterNot { it.isDone }
            TaskFilter.DAILY -> emptyList()
            TaskFilter.COMPLETED -> todayOneTime.filter { it.isDone }
            TaskFilter.ALL -> allOneTime
        }

        val performance = PerformanceCalculator.compute(history, range)

        TaskUiState(
            allTasks = tasks.sortedWith(sorter),
            dailyTasks = visibleDaily,
            oneTimeTasks = visibleOneTime,
            historyByDate = history.associateBy { it.dateIso },
            dailyTotalCount = allDaily.size,
            dailyDoneCount = allDaily.count { it.isDone },
            remainingCount = allDaily.count { !it.isDone } + todayOneTime.count { !it.isDone },
            completedCount = tasks.count { it.isDone },
            completedOneTimeCount = allOneTime.count { it.isDone },
            filter = filter,
            fontStyle = fontStyle,
            statsRange = range,
            performance = performance
        )
    }

    val uiState: StateFlow<TaskUiState> = combine(
        baseState,
        repository.accentArgb,
        repository.books,
        repository.settings,
        combine(repository.activeWorkSession, repository.workSessions, repository.notes) { a, s, n -> Triple(a, s, n) }
    ) { state, accent, books, settings, extra ->
        state.copy(
            accentArgb = accent,
            books = books,
            settings = settings,
            activeWorkSession = extra.first,
            workSessions = extra.second,
            notes = extra.third
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TaskUiState(
            fontStyle = repository.getFontStyle(),
            accentArgb = repository.getAccentArgb(),
            settings = repository.getSettings()
        )
    )

    fun refreshDailyReset() {
        repository.refreshDailyResetIfNeeded()
    }

    fun setFilter(filter: TaskFilter) {
        selectedFilter.value = filter
    }

    fun setStatsRange(range: StatsRange) {
        selectedRange.value = range
    }

    fun setFontStyle(style: TaskFontStyle) {
        viewModelScope.launch {
            repository.setFontStyle(style)
        }
    }

    fun exportBackupJson(): String = repository.exportBackupJson()

    fun importBackupJson(rawJson: String): Boolean = repository.importBackupJson(rawJson)

    fun clearAllData() {
        repository.clearAllData()
    }

    fun logOnWork(title: String, category: String) {
        repository.logOnWork(title, category)
    }

    fun logOffWork() {
        repository.logOffWork()
    }

    fun deleteWorkSession(sessionId: String) {
        repository.deleteWorkSession(sessionId)
    }

    fun setAccentArgb(argb: Long) {
        viewModelScope.launch {
            repository.setAccentArgb(argb)
        }
    }

    fun addBook(
        title: String,
        author: String,
        itemType: String,
        coverUrl: String?,
        totalPages: Int,
        pagesRead: Int,
        dailyGoalPages: Int?
    ) {
        if (title.isBlank() || totalPages <= 0) return
        viewModelScope.launch {
            repository.addBook(title, author, itemType, coverUrl, totalPages, pagesRead, dailyGoalPages)
        }
    }

    fun updateBookPages(bookId: String, newPagesRead: Int) {
        viewModelScope.launch {
            repository.updateBookPages(bookId, newPagesRead)
        }
    }

    fun toggleBookTimer(bookId: String) {
        viewModelScope.launch {
            repository.toggleBookTimer(bookId)
        }
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch {
            repository.updateSettings(transform)
        }
    }

    fun deleteBook(bookId: String) {
        viewModelScope.launch {
            repository.deleteBook(bookId)
        }
    }

    fun addTask(
        title: String,
        note: String,
        priority: TaskPriority,
        dueAtMillis: Long?,
        isDaily: Boolean,
        scheduledDateIso: String?,
        targetDurationMinutes: Int?,
        windowStartMinutes: Int?,
        windowEndMinutes: Int?
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addTask(
                title = title,
                note = note,
                priority = priority,
                dueAtMillis = dueAtMillis,
                isDaily = isDaily,
                scheduledDateIso = scheduledDateIso,
                targetDurationMinutes = targetDurationMinutes,
                windowStartMinutes = windowStartMinutes,
                windowEndMinutes = windowEndMinutes
            )
        }
    }

    fun toggleTimer(task: TaskItem) {
        viewModelScope.launch {
            val allowed = repository.toggleTimer(task.id)
            if (!allowed) {
                val window = TaskItem.formatWindow(task.windowStartMinutes, task.windowEndMinutes) ?: "scheduled"
                _messages.tryEmit("Late start blocked — $window window already passed")
            }
        }
    }

    fun toggleTask(taskId: String) {
        viewModelScope.launch {
            repository.toggleTask(taskId)
        }
    }

    fun toggleDailyRepeat(taskId: String) {
        viewModelScope.launch {
            repository.toggleDailyRepeat(taskId)
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
        }
    }

    fun clearCompletedOneTime() {
        viewModelScope.launch {
            repository.clearCompletedOneTime()
        }
    }

    fun saveNote(id: String?, title: String, body: String, category: String) {
        repository.saveNote(id, title, body, category)
    }

    fun togglePinNote(noteId: String) {
        repository.togglePinNote(noteId)
    }

    fun deleteNote(noteId: String) {
        repository.deleteNote(noteId)
    }

    fun setTaskMissedReason(taskId: String, reason: String) {
        viewModelScope.launch {
            repository.setTaskMissedReason(taskId, reason)
            _messages.tryEmit("Reason logged")
        }
    }
}
