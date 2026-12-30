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
    }

    private fun loadSettings(): AppSettings = AppSettings(
        navStyle = NavBarStyle.fromName(prefs.getString(KEY_NAV_STYLE, NavBarStyle.FLOATING_PILL.name)),
        navLabelMode = NavLabelMode.fromName(prefs.getString(KEY_NAV_LABELS, NavLabelMode.ACTIVE_LABEL_ONLY.name)),
        navIconPack = NavIconPack.fromName(prefs.getString(KEY_NAV_ICONS, NavIconPack.CLASSIC.name)),
        layoutDensity = LayoutDensity.fromName(prefs.getString(KEY_LAYOUT_DENSITY, LayoutDensity.ADVANCED.name)),
        homeLayoutStyle = HomeLayoutStyle.fromName(prefs.getString(KEY_HOME_LAYOUT, HomeLayoutStyle.CLASSIC_HERO.name)),
        layoutPreset = LayoutPreset.fromName(prefs.getString(KEY_LAYOUT_PRESET, LayoutPreset.OBSIDIAN_MINIMAL.name)),
        widgetStyle = WidgetStyle.fromName(prefs.getString(KEY_WIDGET_STYLE, WidgetStyle.FROSTED_DARK.name)),
        graphStyle = GraphStyle.fromName(prefs.getString(KEY_GRAPH_STYLE, GraphStyle.SMOOTH_LINE.name)),
        showDailyTab = prefs.getBoolean(KEY_TAB_DAILY, true),
        showLibraryTab = prefs.getBoolean(KEY_TAB_LIBRARY, true),
        showScheduleTab = prefs.getBoolean(KEY_TAB_SCHEDULE, true),
        showStatsTab = prefs.getBoolean(KEY_TAB_STATS, true)
    )

    private fun saveSettings(s: AppSettings) {
        prefs.edit()
            .putString(KEY_NAV_STYLE, s.navStyle.name)
            .putString(KEY_NAV_LABELS, s.navLabelMode.name)
            .putString(KEY_NAV_ICONS, s.navIconPack.name)
            .putString(KEY_LAYOUT_DENSITY, s.layoutDensity.name)
            .putString(KEY_HOME_LAYOUT, s.homeLayoutStyle.name)
            .putString(KEY_LAYOUT_PRESET, s.layoutPreset.name)
            .putString(KEY_WIDGET_STYLE, s.widgetStyle.name)
            .putString(KEY_GRAPH_STYLE, s.graphStyle.name)
            .putBoolean(KEY_TAB_DAILY, s.showDailyTab)
            .putBoolean(KEY_TAB_LIBRARY, s.showLibraryTab)
            .putBoolean(KEY_TAB_SCHEDULE, s.showScheduleTab)
            .putBoolean(KEY_TAB_STATS, s.showStatsTab)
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

    fun clearAllData() {
        prefs.edit()
            .remove(KEY_TASKS)
            .remove(KEY_BOOKS)
            .remove(KEY_HISTORY)
            .putBoolean(KEY_SEEDED, true)
            .apply()
        _tasks.value = emptyList()
        _books.value = emptyList()
        _history.value = emptyList()
        scheduleWidgetRefresh(delayMs = 150L)
    }

    fun exportBackupJson(): String {
        val root = JSONObject()
        root.put("app", "TaskPulse")
        root.put("version", 1)
        root.put("exportedAtMillis", System.currentTimeMillis())
        root.put("tasksJson", prefs.getString(KEY_TASKS, "[]") ?: "[]")
        root.put("booksJson", prefs.getString(KEY_BOOKS, "[]") ?: "[]")
        root.put("historyJson", prefs.getString(KEY_HISTORY, "[]") ?: "[]")
        root.put("fontStyle", loadFontStyle().name)
        root.put("accentArgb", loadAccentArgb())
        val s = loadSettings()
        root.put(
            "settings",
            JSONObject()
                .put("navStyle", s.navStyle.name)
                .put("navLabelMode", s.navLabelMode.name)
                .put("navIconPack", s.navIconPack.name)
                .put("layoutDensity", s.layoutDensity.name)
                .put("homeLayoutStyle", s.homeLayoutStyle.name)
                .put("layoutPreset", s.layoutPreset.name)
                .put("widgetStyle", s.widgetStyle.name)
                .put("graphStyle", s.graphStyle.name)
                .put("showDailyTab", s.showDailyTab)
                .put("showLibraryTab", s.showLibraryTab)
                .put("showScheduleTab", s.showScheduleTab)
                .put("showStatsTab", s.showStatsTab)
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
        root.optString("fontStyle").takeIf { it.isNotBlank() }?.let {
            editor.putString(KEY_FONT_STYLE, TaskFontStyle.fromName(it).name)
        }
        if (root.has("accentArgb")) {
            editor.putLong(KEY_ACCENT_COLOR, root.getLong("accentArgb"))
        }
        root.optJSONObject("settings")?.let { sObj ->
            val restored = AppSettings(
                navStyle = NavBarStyle.fromName(sObj.optString("navStyle")),
                navLabelMode = NavLabelMode.fromName(sObj.optString("navLabelMode")),
                navIconPack = NavIconPack.fromName(sObj.optString("navIconPack")),
                layoutDensity = LayoutDensity.fromName(sObj.optString("layoutDensity")),
                homeLayoutStyle = HomeLayoutStyle.fromName(sObj.optString("homeLayoutStyle")),
                layoutPreset = LayoutPreset.fromName(sObj.optString("layoutPreset")),
                widgetStyle = WidgetStyle.fromName(sObj.optString("widgetStyle")),
                graphStyle = GraphStyle.fromName(sObj.optString("graphStyle")),
                showDailyTab = sObj.optBoolean("showDailyTab", true),
                showLibraryTab = sObj.optBoolean("showLibraryTab", true),
                showScheduleTab = sObj.optBoolean("showScheduleTab", true),
                showStatsTab = sObj.optBoolean("showStatsTab", true)
            )
            saveSettings(restored)
        }
        editor.apply()

        _tasks.value = loadTasksAndResetDaily()
        _books.value = loadBooks()
        _history.value = loadHistory()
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
        private const val KEY_NAV_STYLE = "settings_nav_style"
        private const val KEY_NAV_LABELS = "settings_nav_labels"
        private const val KEY_NAV_ICONS = "settings_nav_icons"
        private const val KEY_LAYOUT_DENSITY = "settings_layout_density"
        private const val KEY_HOME_LAYOUT = "settings_home_layout"
        private const val KEY_LAYOUT_PRESET = "settings_layout_preset"
        private const val KEY_WIDGET_STYLE = "settings_widget_style"
        private const val KEY_GRAPH_STYLE = "settings_graph_style"
        private const val KEY_TAB_DAILY = "settings_tab_daily"
        private const val KEY_TAB_LIBRARY = "settings_tab_library"
        private const val KEY_TAB_SCHEDULE = "settings_tab_schedule"
        private const val KEY_TAB_STATS = "settings_tab_stats"

        @Volatile
        private var instance: TaskRepository? = null

        fun get(context: Context): TaskRepository {
            return instance ?: synchronized(this) {
                instance ?: TaskRepository(context.applicationContext).also { instance = it }
            }
        }
    }
}
