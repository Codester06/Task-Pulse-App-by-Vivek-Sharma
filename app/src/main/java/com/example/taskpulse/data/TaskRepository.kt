package com.example.taskpulse.data

import android.content.Context
import com.example.taskpulse.reminder.ReminderScheduler
import com.example.taskpulse.ui.theme.AccentPresets
import com.example.taskpulse.ui.theme.TaskFontStyle
import com.example.taskpulse.widget.TaskWidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

class TaskRepository private constructor(private val appContext: Context) {

    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val widgetScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var widgetRefreshJob: Job? = null

    private fun scheduleWidgetRefresh(delayMs: Long = 350L) {
        widgetRefreshJob?.cancel()
        widgetRefreshJob = widgetScope.launch {
            if (delayMs > 0L) delay(delayMs)
            runCatching { TaskWidgetUpdater.refreshAll(appContext) }
        }
    }

    private val _tasks = MutableStateFlow(loadTasksAndResetDaily())
    val tasks: StateFlow<List<TaskItem>> = _tasks.asStateFlow()

    private val _fontStyle = MutableStateFlow(loadFontStyle())
    val fontStyle: StateFlow<TaskFontStyle> = _fontStyle.asStateFlow()

    private val _accentArgb = MutableStateFlow(loadAccentArgb())
    val accentArgb: StateFlow<Long> = _accentArgb.asStateFlow()

    private val _books = MutableStateFlow(loadBooks())
    val books: StateFlow<List<BookItem>> = _books.asStateFlow()

    private val _activeWorkSession = MutableStateFlow(loadActiveWorkSession())
    val activeWorkSession: StateFlow<ActiveWorkSession?> = _activeWorkSession.asStateFlow()

    private val _workSessions = MutableStateFlow(loadWorkSessions())
    val workSessions: StateFlow<List<WorkSessionEntry>> = _workSessions.asStateFlow()

    private val _notes = MutableStateFlow(loadNotes())
    val notes: StateFlow<List<QuickNote>> = _notes.asStateFlow()

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    fun getSettings(): AppSettings = loadSettings()

    suspend fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val prev = loadSettings()
        val next = transform(prev)
        saveSettings(next)
        _settings.value = next
        if (prev.widgetStyle != next.widgetStyle || prev.layoutPreset != next.layoutPreset) {
            scheduleWidgetRefresh(delayMs = 300L)
        }
        if (prev.dailyReminderEnabled != next.dailyReminderEnabled ||
            prev.dailyReminderIntervalMinutes != next.dailyReminderIntervalMinutes ||
            prev.reminderRingtoneUri != next.reminderRingtoneUri
        ) {
            ReminderScheduler.scheduleDailyCheck(
                appContext,
                next.dailyReminderEnabled,
                next.dailyReminderIntervalMinutes,
                next.reminderRingtoneUri
            )
            runCatching { com.example.taskpulse.reminder.ReminderReceiver.updatePermanentSilent(appContext) }
        }
    }

    private fun loadSettings(): AppSettings = AppSettings(
        userName = prefs.getString(KEY_USER_NAME, "") ?: "",
        flexName = prefs.getString(KEY_FLEX_NAME, "") ?: "",
        navStyle = NavBarStyle.fromName(prefs.getString(KEY_NAV_STYLE, NavBarStyle.FLOATING_PILL.name)),
        navLabelMode = NavLabelMode.fromName(prefs.getString(KEY_NAV_LABELS, NavLabelMode.ACTIVE_LABEL_ONLY.name)),
        navIconPack = NavIconPack.fromName(prefs.getString(KEY_NAV_ICONS, NavIconPack.CLASSIC.name)),
        appLogoStyle = AppLogoStyle.fromName(prefs.getString(KEY_APP_LOGO, AppLogoStyle.QUAD_91.name)),
        layoutDensity = LayoutDensity.fromName(prefs.getString(KEY_LAYOUT_DENSITY, LayoutDensity.ADVANCED.name)),
        homeLayoutStyle = HomeLayoutStyle.fromName(prefs.getString(KEY_HOME_LAYOUT, HomeLayoutStyle.CLASSIC_HERO.name)),
        layoutPreset = LayoutPreset.fromName(prefs.getString(KEY_LAYOUT_PRESET, LayoutPreset.OBSIDIAN_MINIMAL.name)),
        widgetStyle = WidgetStyle.fromName(prefs.getString(KEY_WIDGET_STYLE, WidgetStyle.FROSTED_DARK.name)),
        graphStyle = GraphStyle.fromName(prefs.getString(KEY_GRAPH_STYLE, GraphStyle.SMOOTH_LINE.name)),
        showDailyTab = prefs.getBoolean(KEY_TAB_DAILY, true),
        showWorkLogTab = prefs.getBoolean(KEY_TAB_WORKLOG, false),
        showLibraryTab = prefs.getBoolean(KEY_TAB_LIBRARY, true),
        showNotesTab = prefs.getBoolean(KEY_TAB_NOTES, true),
        showScheduleTab = prefs.getBoolean(KEY_TAB_SCHEDULE, true),
        showStatsTab = prefs.getBoolean(KEY_TAB_STATS, true),
        dashboardShortcuts = prefs.getString(KEY_DASH_SHORTCUTS, "DAILY,BOOKS,NOTES,SCHEDULE,STATS,COMPLETION") ?: "DAILY,BOOKS,NOTES,SCHEDULE,STATS,COMPLETION",
        dailyReminderEnabled = prefs.getBoolean(KEY_DAILY_REM_ENABLED, true),
        dailyReminderIntervalMinutes = prefs.getInt(KEY_DAILY_REM_INTERVAL, 120),
        reminderRingtoneUri = prefs.getString(KEY_DAILY_REM_RINGTONE, "") ?: ""
    )

    private fun saveSettings(s: AppSettings) {
        prefs.edit()
            .putString(KEY_USER_NAME, s.userName.trim())
            .putString(KEY_FLEX_NAME, s.flexName.trim())
            .putString(KEY_NAV_STYLE, s.navStyle.name)
            .putString(KEY_NAV_LABELS, s.navLabelMode.name)
            .putString(KEY_NAV_ICONS, s.navIconPack.name)
            .putString(KEY_APP_LOGO, s.appLogoStyle.name)
            .putString(KEY_LAYOUT_DENSITY, s.layoutDensity.name)
            .putString(KEY_HOME_LAYOUT, s.homeLayoutStyle.name)
            .putString(KEY_LAYOUT_PRESET, s.layoutPreset.name)
            .putString(KEY_WIDGET_STYLE, s.widgetStyle.name)
            .putString(KEY_GRAPH_STYLE, s.graphStyle.name)
            .putBoolean(KEY_TAB_DAILY, s.showDailyTab)
            .putBoolean(KEY_TAB_WORKLOG, s.showWorkLogTab)
            .putBoolean(KEY_TAB_LIBRARY, s.showLibraryTab)
            .putBoolean(KEY_TAB_NOTES, s.showNotesTab)
            .putBoolean(KEY_TAB_SCHEDULE, s.showScheduleTab)
            .putBoolean(KEY_TAB_STATS, s.showStatsTab)
            .putString(KEY_DASH_SHORTCUTS, s.dashboardShortcuts)
            .putBoolean(KEY_DAILY_REM_ENABLED, s.dailyReminderEnabled)
            .putInt(KEY_DAILY_REM_INTERVAL, s.dailyReminderIntervalMinutes)
            .putString(KEY_DAILY_REM_RINGTONE, s.reminderRingtoneUri)
            .apply()
    }

    private val _history = MutableStateFlow(loadHistory())
    val history: StateFlow<List<DailySnapshot>> = _history.asStateFlow()

    suspend fun addBook(
        title: String,
        author: String,
        itemType: String,
        coverUrl: String?,
        totalPages: Int,
        pagesRead: Int,
        dailyGoalPages: Int?
    ) {
        val item = BookItem(
            title = BookItem.toSmartTitleCase(title),
            author = BookItem.toSmartTitleCase(author),
            itemType = itemType.ifBlank { "Book" },
            coverUrl = coverUrl?.takeIf { it.isNotBlank() },
            totalPages = totalPages.coerceAtLeast(1),
            pagesRead = pagesRead.coerceIn(0, totalPages.coerceAtLeast(1)),
            dailyGoalPages = dailyGoalPages
        )
        val updated = listOf(item) + loadBooks()
        saveBooks(updated)
        _books.value = updated
    }

    suspend fun updateBookPages(bookId: String, newPagesRead: Int) {
        val today = todayIso()
        val updated = loadBooks().map { book ->
            if (book.id == bookId) {
                val clamped = newPagesRead.coerceIn(0, book.safeTotal)
                val delta = (clamped - book.safeRead).coerceAtLeast(0)
                val updatedLogs = if (delta > 0) {
                    val existing = book.readingLogs.firstOrNull { it.dateIso == today }
                    val merged = BookReadingLog(
                        dateIso = today,
                        pagesRead = (existing?.pagesRead ?: 0) + delta,
                        readingMillis = existing?.readingMillis ?: 0L
                    )
                    (book.readingLogs.filterNot { it.dateIso == today } + merged)
                        .sortedBy { it.dateIso }
                        .takeLast(90)
                } else {
                    book.readingLogs
                }
                book.copy(pagesRead = clamped, readingLogs = updatedLogs)
            } else {
                book
            }
        }
        saveBooks(updated)
        _books.value = updated
    }

    suspend fun toggleBookTimer(bookId: String) {
        val now = System.currentTimeMillis()
        val today = todayIso()
        val updated = loadBooks().map { book ->
            if (book.id == bookId) {
                val startedAt = book.sessionStartedAtMillis
                if (startedAt != null) {
                    val elapsed = (now - startedAt).coerceAtLeast(0L)
                    val existing = book.readingLogs.firstOrNull { it.dateIso == today }
                    val merged = BookReadingLog(
                        dateIso = today,
                        pagesRead = existing?.pagesRead ?: 0,
                        readingMillis = (existing?.readingMillis ?: 0L) + elapsed
                    )
                    val newLogs = (book.readingLogs.filterNot { it.dateIso == today } + merged)
                        .sortedBy { it.dateIso }
                        .takeLast(90)
                    book.copy(
                        totalReadingMillis = book.totalReadingMillis + elapsed,
                        sessionStartedAtMillis = null,
                        readingLogs = newLogs
                    )
                } else {
                    book.copy(sessionStartedAtMillis = now)
                }
            } else {
                book
            }
        }
        saveBooks(updated)
        _books.value = updated
    }

    suspend fun deleteBook(bookId: String) {
        val updated = loadBooks().filterNot { it.id == bookId }
        saveBooks(updated)
        _books.value = updated
    }

    private fun loadBooks(): List<BookItem> {
        val raw = prefs.getString(KEY_BOOKS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                        val logsArr = obj.optJSONArray("readingLogs")
                        val logs = if (logsArr != null) {
                            buildList {
                                for (j in 0 until logsArr.length()) {
                                    val lo = logsArr.getJSONObject(j)
                                    add(
                                        BookReadingLog(
                                            dateIso = lo.getString("dateIso"),
                                            pagesRead = lo.optInt("pagesRead", 0),
                                            readingMillis = lo.optLong("readingMillis", 0L)
                                        )
                                    )
                                }
                            }
                        } else emptyList()
                        add(
                            BookItem(
                                id = obj.getString("id"),
                                title = obj.getString("title"),
                                author = obj.optString("author", ""),
                                itemType = obj.optString("itemType", "Book"),
                                coverUrl = obj.optNullableString("coverUrl"),
                                totalPages = obj.optInt("totalPages", 1),
                                pagesRead = obj.optInt("pagesRead", 0),
                                dailyGoalPages = obj.optNullableInt("dailyGoalPages"),
                                totalReadingMillis = obj.optLong("totalReadingMillis", 0L),
                                sessionStartedAtMillis = obj.optNullableLong("sessionStartedAtMillis"),
                                readingLogs = logs,
                                createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis())
                            )
                        )
                }
            }
        }.getOrElse { emptyList() }
    }

    private fun saveBooks(list: List<BookItem>) {
        val array = JSONArray()
        list.forEach { book ->
            val obj = JSONObject()
                .put("id", book.id)
                .put("title", book.title)
                .put("author", book.author)
                .put("itemType", book.itemType)
                .put("totalPages", book.totalPages)
                .put("pagesRead", book.pagesRead)
                .put("createdAtMillis", book.createdAtMillis)
            book.coverUrl?.let { obj.put("coverUrl", it) }
            book.dailyGoalPages?.let { obj.put("dailyGoalPages", it) }
            obj.put("totalReadingMillis", book.totalReadingMillis)
            book.sessionStartedAtMillis?.let { obj.put("sessionStartedAtMillis", it) }
            if (book.readingLogs.isNotEmpty()) {
                val logsArr = JSONArray()
                book.readingLogs.forEach { log ->
                    logsArr.put(
                        JSONObject()
                            .put("dateIso", log.dateIso)
                            .put("pagesRead", log.pagesRead)
                            .put("readingMillis", log.readingMillis)
                    )
                }
                obj.put("readingLogs", logsArr)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_BOOKS, array.toString()).apply()
    }

    fun getFontStyle(): TaskFontStyle = loadFontStyle()

    fun saveNote(id: String?, title: String, body: String, category: String) {
        val cleanTitle = BookItem.toSmartTitleCase(title).ifBlank { "Untitled Note" }
        val current = loadNotes()
        val now = System.currentTimeMillis()
        val updated = if (id != null && current.any { it.id == id }) {
            current.map { n ->
                if (n.id == id) n.copy(title = cleanTitle, body = body.trim(), category = category, updatedAtMillis = now)
                else n
            }
        } else {
            listOf(QuickNote(title = cleanTitle, body = body.trim(), category = category, updatedAtMillis = now)) + current
        }
        saveNotes(updated)
        _notes.value = updated
    }

    fun togglePinNote(noteId: String) {
        val updated = loadNotes().map { if (it.id == noteId) it.copy(isPinned = !it.isPinned) else it }
        saveNotes(updated)
        _notes.value = updated
    }

    fun deleteNote(noteId: String) {
        val updated = loadNotes().filterNot { it.id == noteId }
        saveNotes(updated)
        _notes.value = updated
    }

    suspend fun setTaskMissedReason(taskId: String, reason: String) {
        val cleaned = reason.trim().ifBlank { return }
        val updated = loadTasksAndResetDaily().map { t ->
            if (t.id == taskId) t.copy(missedReason = cleaned) else t
        }
        persistAndNotify(updated)
    }

    private fun loadNotes(): List<QuickNote> {
        val raw = prefs.getString(KEY_NOTES, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        QuickNote(
                            id = o.optString("id"),
                            title = o.optString("title", "Untitled Note"),
                            body = o.optString("body", ""),
                            category = o.optString("category", "Personal"),
                            isPinned = o.optBoolean("isPinned", false),
                            updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis())
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveNotes(list: List<QuickNote>) {
        val arr = JSONArray()
        list.forEach { n ->
            arr.put(
                JSONObject()
                    .put("id", n.id)
                    .put("title", n.title)
                    .put("body", n.body)
                    .put("category", n.category)
                    .put("isPinned", n.isPinned)
                    .put("updatedAtMillis", n.updatedAtMillis)
            )
        }
        prefs.edit().putString(KEY_NOTES, arr.toString()).apply()
    }

    fun clearAllData() {
        prefs.edit()
            .remove(KEY_TASKS)
            .remove(KEY_BOOKS)
            .remove(KEY_HISTORY)
            .remove(KEY_ACTIVE_WORK_SESSION)
            .remove(KEY_WORK_SESSIONS)
            .remove(KEY_NOTES)
            .putBoolean(KEY_SEEDED, true)
            .apply()
        _tasks.value = emptyList()
        _books.value = emptyList()
        _history.value = emptyList()
        _activeWorkSession.value = null
        _workSessions.value = emptyList()
        _notes.value = emptyList()
        scheduleWidgetRefresh(delayMs = 150L)
    }

    fun logOnWork(title: String, category: String) {
        val cleanTitle = BookItem.toSmartTitleCase(title).ifBlank { "Focus Session" }
        val active = ActiveWorkSession(
            title = cleanTitle,
            category = category.ifBlank { "Work" },
            startedAtMillis = System.currentTimeMillis()
        )
        val obj = JSONObject()
            .put("title", active.title)
            .put("category", active.category)
            .put("startedAtMillis", active.startedAtMillis)
        prefs.edit().putString(KEY_ACTIVE_WORK_SESSION, obj.toString()).apply()
        _activeWorkSession.value = active
    }

    fun logOffWork(): WorkSessionEntry? {
        val active = loadActiveWorkSession() ?: return null
        val entry = WorkSessionEntry(
            title = active.title,
            category = active.category,
            startedAtMillis = active.startedAtMillis,
            endedAtMillis = System.currentTimeMillis().coerceAtLeast(active.startedAtMillis + 1000L)
        )
        val updated = (listOf(entry) + loadWorkSessions()).take(500)
        saveWorkSessions(updated)
        prefs.edit().remove(KEY_ACTIVE_WORK_SESSION).apply()
        _activeWorkSession.value = null
        _workSessions.value = updated
        return entry
    }

    fun deleteWorkSession(sessionId: String) {
        val updated = loadWorkSessions().filterNot { it.id == sessionId }
        saveWorkSessions(updated)
        _workSessions.value = updated
    }

    private fun loadActiveWorkSession(): ActiveWorkSession? {
        val raw = prefs.getString(KEY_ACTIVE_WORK_SESSION, null) ?: return null
        return runCatching {
            val obj = JSONObject(raw)
            ActiveWorkSession(
                title = obj.getString("title"),
                category = obj.optString("category", "Work"),
                startedAtMillis = obj.getLong("startedAtMillis")
            )
        }.getOrNull()
    }

    private fun loadWorkSessions(): List<WorkSessionEntry> {
        val raw = prefs.getString(KEY_WORK_SESSIONS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        WorkSessionEntry(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            category = obj.optString("category", "Work"),
                            startedAtMillis = obj.getLong("startedAtMillis"),
                            endedAtMillis = obj.getLong("endedAtMillis")
                        )
                    )
                }
            }
        }.getOrElse { emptyList() }
    }

    private fun saveWorkSessions(list: List<WorkSessionEntry>) {
        val arr = JSONArray()
        list.forEach { s ->
            arr.put(
                JSONObject()
                    .put("id", s.id)
                    .put("title", s.title)
                    .put("category", s.category)
                    .put("startedAtMillis", s.startedAtMillis)
                    .put("endedAtMillis", s.endedAtMillis)
            )
        }
        prefs.edit().putString(KEY_WORK_SESSIONS, arr.toString()).apply()
    }

    fun exportBackupJson(): String {
        val root = JSONObject()
        root.put("app", "TaskPulse")
        root.put("version", 1)
        root.put("exportedAtMillis", System.currentTimeMillis())
        root.put("tasksJson", prefs.getString(KEY_TASKS, "[]") ?: "[]")
        root.put("booksJson", prefs.getString(KEY_BOOKS, "[]") ?: "[]")
        root.put("historyJson", prefs.getString(KEY_HISTORY, "[]") ?: "[]")
        root.put("workSessionsJson", prefs.getString(KEY_WORK_SESSIONS, "[]") ?: "[]")
        root.put("notesJson", prefs.getString(KEY_NOTES, "[]") ?: "[]")
        root.put("fontStyle", loadFontStyle().name)
        root.put("accentArgb", loadAccentArgb())
        val s = loadSettings()
        root.put(
            "settings",
            JSONObject()
                .put("userName", s.userName)
                .put("flexName", s.flexName)
                .put("navStyle", s.navStyle.name)
                .put("navLabelMode", s.navLabelMode.name)
                .put("navIconPack", s.navIconPack.name)
                .put("appLogoStyle", s.appLogoStyle.name)
                .put("layoutDensity", s.layoutDensity.name)
                .put("homeLayoutStyle", s.homeLayoutStyle.name)
                .put("layoutPreset", s.layoutPreset.name)
                .put("widgetStyle", s.widgetStyle.name)
                .put("graphStyle", s.graphStyle.name)
                .put("showDailyTab", s.showDailyTab)
                .put("showWorkLogTab", s.showWorkLogTab)
                .put("showLibraryTab", s.showLibraryTab)
                .put("showNotesTab", s.showNotesTab)
                .put("showScheduleTab", s.showScheduleTab)
                .put("showStatsTab", s.showStatsTab)
                .put("dashboardShortcuts", s.dashboardShortcuts)
                .put("dailyReminderEnabled", s.dailyReminderEnabled)
                .put("dailyReminderIntervalMinutes", s.dailyReminderIntervalMinutes)
                .put("reminderRingtoneUri", s.reminderRingtoneUri)
        )
        return root.toString(2)
    }

    fun importBackupJson(rawJson: String): Boolean = runCatching {
        val root = JSONObject(rawJson)
        val editor = prefs.edit()
        root.optString("tasksJson").takeIf { it.isNotBlank() }?.let {
            JSONArray(it) // validate
            editor.putString(KEY_TASKS, it)
            editor.putBoolean(KEY_SEEDED, true)
        }
        root.optString("booksJson").takeIf { it.isNotBlank() }?.let {
            JSONArray(it)
            editor.putString(KEY_BOOKS, it)
        }
        root.optString("historyJson").takeIf { it.isNotBlank() }?.let {
            JSONArray(it)
            editor.putString(KEY_HISTORY, it)
        }
        root.optString("workSessionsJson").takeIf { it.isNotBlank() }?.let {
            JSONArray(it)
            editor.putString(KEY_WORK_SESSIONS, it)
        }
        root.optString("notesJson").takeIf { it.isNotBlank() }?.let {
            JSONArray(it)
            editor.putString(KEY_NOTES, it)
        }
        root.optString("fontStyle").takeIf { it.isNotBlank() }?.let {
            editor.putString(KEY_FONT_STYLE, TaskFontStyle.fromName(it).name)
        }
        if (root.has("accentArgb")) {
            editor.putLong(KEY_ACCENT_COLOR, root.getLong("accentArgb"))
        }
        root.optJSONObject("settings")?.let { sObj ->
            val restored = AppSettings(
                userName = sObj.optString("userName", ""),
                flexName = sObj.optString("flexName", ""),
                navStyle = NavBarStyle.fromName(sObj.optString("navStyle")),
                navLabelMode = NavLabelMode.fromName(sObj.optString("navLabelMode")),
                navIconPack = NavIconPack.fromName(sObj.optString("navIconPack")),
                appLogoStyle = AppLogoStyle.fromName(sObj.optString("appLogoStyle")),
                layoutDensity = LayoutDensity.fromName(sObj.optString("layoutDensity")),
                homeLayoutStyle = HomeLayoutStyle.fromName(sObj.optString("homeLayoutStyle")),
                layoutPreset = LayoutPreset.fromName(sObj.optString("layoutPreset")),
                widgetStyle = WidgetStyle.fromName(sObj.optString("widgetStyle")),
                graphStyle = GraphStyle.fromName(sObj.optString("graphStyle")),
                showDailyTab = sObj.optBoolean("showDailyTab", true),
                showWorkLogTab = sObj.optBoolean("showWorkLogTab", true),
                showLibraryTab = sObj.optBoolean("showLibraryTab", true),
                showNotesTab = sObj.optBoolean("showNotesTab", true),
                showScheduleTab = sObj.optBoolean("showScheduleTab", true),
                showStatsTab = sObj.optBoolean("showStatsTab", true),
                dashboardShortcuts = sObj.optString("dashboardShortcuts", "DAILY,BOOKS,NOTES,SCHEDULE,STATS,COMPLETION"),
                dailyReminderEnabled = sObj.optBoolean("dailyReminderEnabled", true),
                dailyReminderIntervalMinutes = sObj.optInt("dailyReminderIntervalMinutes", 120),
                reminderRingtoneUri = sObj.optString("reminderRingtoneUri", "")
            )
            saveSettings(restored)
        }
        editor.apply()

        _tasks.value = loadTasksAndResetDaily()
        _books.value = loadBooks()
        _history.value = loadHistory()
        _workSessions.value = loadWorkSessions()
        _notes.value = loadNotes()
        _fontStyle.value = loadFontStyle()
        _accentArgb.value = loadAccentArgb()
        _settings.value = loadSettings()
        scheduleWidgetRefresh(delayMs = 150L)
        true
    }.getOrDefault(false)

    fun getAccentArgb(): Long = loadAccentArgb()

    suspend fun setAccentArgb(argb: Long) {
        prefs.edit().putLong(KEY_ACCENT_COLOR, argb).apply()
        _accentArgb.value = argb
        scheduleWidgetRefresh(delayMs = 400L)
    }

    private fun loadAccentArgb(): Long =
        prefs.getLong(KEY_ACCENT_COLOR, AccentPresets.DEFAULT_EMERALD)

    suspend fun setFontStyle(style: TaskFontStyle) {
        if (_fontStyle.value == style) return
        prefs.edit().putString(KEY_FONT_STYLE, style.name).apply()
        _fontStyle.value = style
        // Debounce off main thread so rapid font switching never freezes or restarts UI
        scheduleWidgetRefresh(delayMs = 500L)
    }

    private fun loadFontStyle(): TaskFontStyle =
        TaskFontStyle.fromName(prefs.getString(KEY_FONT_STYLE, TaskFontStyle.MODERN_SANS.name))

    fun getSnapshot(): List<TaskItem> = loadTasksAndResetDaily()

    fun refreshDailyResetIfNeeded() {
        val updated = loadTasksAndResetDaily()
        _tasks.value = updated
    }

    fun getRemainingSorted(): List<TaskItem> = loadTasksAndResetDaily()
        .filterNot { it.isDone }
        .sortedWith(
            compareByDescending<TaskItem> { it.isTimerRunning }
                .thenByDescending { it.isDaily }
                .thenBy { it.priority.sortOrder }
                .thenBy { it.dueAtMillis ?: Long.MAX_VALUE }
                .thenByDescending { it.createdAtMillis }
        )

    fun getWidgetDailyTasks(): List<TaskItem> = loadTasksAndResetDaily()
        .filter { it.isDaily }
        .sortedWith(
            compareByDescending<TaskItem> { it.isTimerRunning }
                .thenBy { it.isDone }
                .thenBy { it.priority.sortOrder }
                .thenByDescending { it.createdAtMillis }
        )

    fun getWidgetOneTimeRemaining(): List<TaskItem> = loadTasksAndResetDaily()
        .filter { !it.isDaily && !it.isDone }
        .sortedWith(
            compareByDescending<TaskItem> { it.isTimerRunning }
                .thenBy { it.priority.sortOrder }
                .thenBy { it.dueAtMillis ?: Long.MAX_VALUE }
                .thenByDescending { it.createdAtMillis }
        )

    suspend fun addTask(
        title: String,
        note: String = "",
        priority: TaskPriority = TaskPriority.MEDIUM,
        dueAtMillis: Long? = null,
        isDaily: Boolean = false,
        scheduledDateIso: String? = todayIso(),
        targetDurationMinutes: Int? = null,
        windowStartMinutes: Int? = null,
        windowEndMinutes: Int? = null
    ): TaskItem {
        val item = TaskItem(
            title = title.trim(),
            note = note.trim(),
            priority = priority,
            dueAtMillis = dueAtMillis,
            isDaily = isDaily,
            scheduledDateIso = if (isDaily) null else (scheduledDateIso ?: todayIso()),
            targetDurationMinutes = targetDurationMinutes,
            windowStartMinutes = windowStartMinutes,
            windowEndMinutes = windowEndMinutes
        )
        val updated = listOf(item) + loadTasksAndResetDaily()
        persistAndNotify(updated)
        if (dueAtMillis != null && dueAtMillis > System.currentTimeMillis()) {
            ReminderScheduler.schedule(appContext, item)
        }
        return item
    }

    /**
     * Starts or pauses the task timer.
     * Returns false if starting was blocked because a fixed time-window start was missed (no late start).
     */
    suspend fun toggleTimer(taskId: String): Boolean {
        val now = System.currentTimeMillis()
        val today = todayIso()
        val list = loadTasksAndResetDaily()
        val target = list.firstOrNull { it.id == taskId } ?: return false

        if (target.isTimerRunning) {
            // Pause timer and accumulate elapsed millis
            val added = (now - (target.timerStartedAtMillis ?: now)).coerceAtLeast(0L)
            val updated = list.map { task ->
                if (task.id == taskId) {
                    task.copy(
                        elapsedMillisToday = task.elapsedMillisToday + added,
                        timerStartedAtMillis = null
                    )
                } else {
                    task
                }
            }
            persistAndNotify(updated)
            return true
        }

        // Enforce "no late start" for fixed time-window tasks
        if (target.windowStatus(todayIso = today) == TaskWindowStatus.LATE_LOCKED) {
            return false
        }

        // Start timer (allows overtime even past window end or target duration)
        val updated = list.map { task ->
            if (task.id == taskId) {
                task.copy(
                    isDone = false,
                    timerStartedAtMillis = now,
                    startedOnTimeDate = today
                )
            } else {
                task
            }
        }
        persistAndNotify(updated)
        return true
    }

    suspend fun toggleTask(taskId: String) {
        val today = todayIso()
        val now = System.currentTimeMillis()
        var toggled: TaskItem? = null
        val updated = loadTasksAndResetDaily().map { task ->
            if (task.id == taskId) {
                val nowDone = !task.isDone
                val finalElapsed = if (nowDone && task.timerStartedAtMillis != null) {
                    task.elapsedMillisToday + (now - task.timerStartedAtMillis).coerceAtLeast(0L)
                } else {
                    task.elapsedMillisToday
                }
                task.copy(
                    isDone = nowDone,
                    lastCompletedDate = if (nowDone) today else null,
                    elapsedMillisToday = finalElapsed,
                    timerStartedAtMillis = if (nowDone) null else task.timerStartedAtMillis
                ).also { toggled = it }
            } else {
                task
            }
        }
        persistAndNotify(updated)
        toggled?.let { task ->
            if (task.isDone) {
                ReminderScheduler.cancel(appContext, task.id)
            } else if (task.dueAtMillis != null && task.dueAtMillis > System.currentTimeMillis()) {
                ReminderScheduler.schedule(appContext, task)
            }
        }
    }

    suspend fun toggleDailyRepeat(taskId: String) {
        val updated = loadTasksAndResetDaily().map { task ->
            if (task.id == taskId) {
                task.copy(isDaily = !task.isDaily)
            } else {
                task
            }
        }
        persistAndNotify(updated)
    }

    suspend fun deleteTask(taskId: String) {
        val updated = loadTasksAndResetDaily().filterNot { it.id == taskId }
        ReminderScheduler.cancel(appContext, taskId)
        persistAndNotify(updated)
    }

    suspend fun clearCompletedOneTime() {
        val current = loadTasksAndResetDaily()
        current.filter { it.isDone && !it.isDaily }.forEach {
            ReminderScheduler.cancel(appContext, it.id)
        }
        persistAndNotify(current.filterNot { it.isDone && !it.isDaily })
    }

    private suspend fun persistAndNotify(list: List<TaskItem>) {
        saveTasks(list)
        _tasks.value = list
        recordTodaySnapshot(list)
        runCatching { com.example.taskpulse.reminder.ReminderReceiver.updatePermanentSilent(appContext) }
        TaskWidgetUpdater.refreshAll(appContext)
    }

    private fun recordTodaySnapshot(tasks: List<TaskItem>) {
        val today = todayIso()
        val now = System.currentTimeMillis()
        val dailyTasks = tasks.filter { it.isDaily }
        val focusMinutes = (tasks.sumOf { it.currentElapsedMillis(now) } / 60_000L).toInt()
        val snapshot = DailySnapshot(
            dateIso = today,
            completedCount = tasks.count { it.isDone },
            totalCount = tasks.size,
            dailyDoneCount = dailyTasks.count { it.isDone },
            dailyTotalCount = dailyTasks.size,
            focusMinutes = focusMinutes
        )
        val updated = loadHistory()
            .filterNot { it.dateIso == today }
            .plus(snapshot)
            .sortedBy { it.dateIso }
            .takeLast(1500) // ~4 years of daily history
        saveHistory(updated)
        _history.value = updated
    }

    private fun loadHistory(): List<DailySnapshot> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        DailySnapshot(
                            dateIso = obj.getString("dateIso"),
                            completedCount = obj.optInt("completedCount", 0),
                            totalCount = obj.optInt("totalCount", 0),
                            dailyDoneCount = obj.optInt("dailyDoneCount", 0),
                            dailyTotalCount = obj.optInt("dailyTotalCount", 0),
                            focusMinutes = obj.optInt("focusMinutes", 0)
                        )
                    )
                }
            }
        }.getOrElse { emptyList() }
    }

    private fun saveHistory(list: List<DailySnapshot>) {
        val array = JSONArray()
        list.forEach { snap ->
            array.put(
                JSONObject()
                    .put("dateIso", snap.dateIso)
                    .put("completedCount", snap.completedCount)
                    .put("totalCount", snap.totalCount)
                    .put("dailyDoneCount", snap.dailyDoneCount)
                    .put("dailyTotalCount", snap.dailyTotalCount)
                    .put("focusMinutes", snap.focusMinutes)
            )
        }
        prefs.edit().putString(KEY_HISTORY, array.toString()).apply()
    }

    private fun loadTasksAndResetDaily(): List<TaskItem> {
        val loaded = loadRawTasks()
        val today = todayIso()
        var changed = false

        val reset = loaded.map { task ->
            val staleCompleted = task.isDaily && task.isDone && task.lastCompletedDate != today
            val staleTimerDay = task.isDaily &&
                task.startedOnTimeDate != null &&
                task.startedOnTimeDate != today &&
                !task.isTimerRunning
            if (staleCompleted || staleTimerDay) {
                changed = true
                task.copy(
                    isDone = false,
                    lastCompletedDate = null,
                    elapsedMillisToday = 0L,
                    timerStartedAtMillis = null,
                    startedOnTimeDate = null
                )
            } else {
                task
            }
        }

        if (changed) {
            saveTasks(reset)
        }
        return reset
    }

    private fun loadRawTasks(): List<TaskItem> {
        val raw = prefs.getString(KEY_TASKS, null)
        if (raw.isNullOrBlank()) {
            return if (!prefs.getBoolean(KEY_SEEDED, false)) {
                val starter = defaultTasks()
                prefs.edit().putBoolean(KEY_SEEDED, true).apply()
                saveTasks(starter)
                starter
            } else {
                emptyList()
            }
        }

        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        TaskItem(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            note = obj.optString("note", ""),
                            isDone = obj.optBoolean("isDone", false),
                            priority = TaskPriority.fromName(obj.optString("priority")),
                            dueAtMillis = obj.optNullableLong("dueAtMillis"),
                            isDaily = obj.optBoolean("isDaily", false),
                            lastCompletedDate = obj.optNullableString("lastCompletedDate"),
                            scheduledDateIso = obj.optNullableString("scheduledDateIso"),
                            targetDurationMinutes = obj.optNullableInt("targetDurationMinutes"),
                            windowStartMinutes = obj.optNullableInt("windowStartMinutes"),
                            windowEndMinutes = obj.optNullableInt("windowEndMinutes"),
                            elapsedMillisToday = obj.optLong("elapsedMillisToday", 0L),
                            timerStartedAtMillis = obj.optNullableLong("timerStartedAtMillis"),
                            startedOnTimeDate = obj.optNullableString("startedOnTimeDate"),
                            missedReason = obj.optNullableString("missedReason"),
                            createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis())
                        )
                    )
                }
            }
        }.getOrElse { emptyList() }
    }

    private fun saveTasks(list: List<TaskItem>) {
        val array = JSONArray()
        list.forEach { task ->
            val obj = JSONObject()
                .put("id", task.id)
                .put("title", task.title)
                .put("note", task.note)
                .put("isDone", task.isDone)
                .put("priority", task.priority.name)
                .put("isDaily", task.isDaily)
                .put("elapsedMillisToday", task.elapsedMillisToday)
                .put("createdAtMillis", task.createdAtMillis)
            task.dueAtMillis?.let { obj.put("dueAtMillis", it) }
            task.lastCompletedDate?.let { obj.put("lastCompletedDate", it) }
            task.scheduledDateIso?.let { obj.put("scheduledDateIso", it) }
            task.targetDurationMinutes?.let { obj.put("targetDurationMinutes", it) }
            task.windowStartMinutes?.let { obj.put("windowStartMinutes", it) }
            task.windowEndMinutes?.let { obj.put("windowEndMinutes", it) }
            task.timerStartedAtMillis?.let { obj.put("timerStartedAtMillis", it) }
            task.startedOnTimeDate?.let { obj.put("startedOnTimeDate", it) }
            task.missedReason?.let { obj.put("missedReason", it) }
            array.put(obj)
        }
        prefs.edit().putString(KEY_TASKS, array.toString()).apply()
    }

    private fun JSONObject.optNullableLong(key: String): Long? =
        if (has(key) && !isNull(key)) getLong(key) else null

    private fun JSONObject.optNullableInt(key: String): Int? =
        if (has(key) && !isNull(key)) getInt(key) else null

    private fun JSONObject.optNullableString(key: String): String? =
        if (has(key) && !isNull(key)) getString(key) else null

    private fun todayIso(): String = LocalDate.now().toString()

    private fun defaultTasks(): List<TaskItem> = listOf(
        TaskItem(
            title = "Add the TaskPulse widget to your home screen",
            note = "Long-press home screen → Widgets → Remaining Tasks",
            priority = TaskPriority.HIGH
        ),
        TaskItem(
            title = "Book reading",
            note = "Flexible daily duration — start anytime, overtime allowed",
            priority = TaskPriority.MEDIUM,
            isDaily = true,
            targetDurationMinutes = 45
        )
    )

    companion object {
        private const val PREFS_NAME = "taskpulse_prefs"
        private const val KEY_TASKS = "tasks_json"
        private const val KEY_HISTORY = "history_json"
        private const val KEY_SEEDED = "tasks_seeded"
        private const val KEY_FONT_STYLE = "font_style"
        private const val KEY_ACCENT_COLOR = "accent_color_argb"
        private const val KEY_BOOKS = "books_json"
        private const val KEY_ACTIVE_WORK_SESSION = "active_work_session_json"
        private const val KEY_WORK_SESSIONS = "work_sessions_json"
        private const val KEY_NOTES = "notes_json"
        private const val KEY_TAB_NOTES = "settings_tab_notes"
        private const val KEY_DASH_SHORTCUTS = "settings_dashboard_shortcuts"
        private const val KEY_NAV_STYLE = "settings_nav_style"
        private const val KEY_NAV_LABELS = "settings_nav_labels"
        private const val KEY_NAV_ICONS = "settings_nav_icons"
        private const val KEY_USER_NAME = "settings_user_name"
        private const val KEY_FLEX_NAME = "settings_flex_name"
        private const val KEY_APP_LOGO = "settings_app_logo"
        private const val KEY_LAYOUT_DENSITY = "settings_layout_density"
        private const val KEY_HOME_LAYOUT = "settings_home_layout"
        private const val KEY_LAYOUT_PRESET = "settings_layout_preset"
        private const val KEY_WIDGET_STYLE = "settings_widget_style"
        private const val KEY_GRAPH_STYLE = "settings_graph_style"
        private const val KEY_TAB_DAILY = "settings_tab_daily"
        private const val KEY_TAB_WORKLOG = "settings_tab_worklog"
        private const val KEY_TAB_LIBRARY = "settings_tab_library"
        private const val KEY_TAB_SCHEDULE = "settings_tab_schedule"
        private const val KEY_TAB_STATS = "settings_tab_stats"
        private const val KEY_DAILY_REM_ENABLED = "settings_daily_rem_enabled"
        private const val KEY_DAILY_REM_INTERVAL = "settings_daily_rem_interval"
        private const val KEY_DAILY_REM_RINGTONE = "settings_daily_rem_ringtone"

        @Volatile
        private var instance: TaskRepository? = null

        fun get(context: Context): TaskRepository {
            return instance ?: synchronized(this) {
                instance ?: TaskRepository(context.applicationContext).also { instance = it }
            }
        }
    }
}
