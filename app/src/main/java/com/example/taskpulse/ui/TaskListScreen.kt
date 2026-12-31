package com.example.taskpulse.ui

import android.app.DatePickerDialog
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.LocalLibrary
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material.icons.rounded.SpaceDashboard
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskpulse.data.HomeLayoutStyle
import com.example.taskpulse.data.LayoutDensity
import com.example.taskpulse.data.NavBarStyle
import com.example.taskpulse.data.NavIconPack
import com.example.taskpulse.data.NavLabelMode
import com.example.taskpulse.data.StatsRange
import com.example.taskpulse.data.TaskItem
import com.example.taskpulse.data.TaskPriority
import com.example.taskpulse.data.TaskWindowStatus
import com.example.taskpulse.ui.theme.LocalAccentColor
import com.example.taskpulse.ui.theme.Palette
import com.example.taskpulse.ui.theme.accentSoftBg
import com.example.taskpulse.ui.theme.onAccentColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.TextStyle
import java.util.Locale

private enum class AppTab(val label: String) {
    HOME("Home"),
    DAILY("Daily"),
    WORKLOG("Log"),
    BOOKS("Library"),
    NOTES("Notes"),
    SCHEDULE("Schedule"),
    STATS("Stats");

    fun iconFor(@Suppress("UNUSED_PARAMETER") pack: NavIconPack): ImageVector = when (this) {
        HOME -> Icons.Rounded.SpaceDashboard
        DAILY -> Icons.Rounded.Bolt
        WORKLOG -> Icons.Rounded.Timer
        BOOKS -> Icons.Rounded.AutoStories
        NOTES -> Icons.Rounded.StickyNote2
        SCHEDULE -> Icons.Rounded.Event
        STATS -> Icons.Rounded.Insights
    }
}

@Composable
private fun AnimatedNavIcon(
    tab: AppTab,
    pack: NavIconPack,
    selected: Boolean,
    tint: Color,
    sizeDp: androidx.compose.ui.unit.Dp = 21.dp
) {
    val rot = remember { androidx.compose.animation.core.Animatable(0f) }
    val scale = remember { androidx.compose.animation.core.Animatable(1f) }
    val shiftY = remember { androidx.compose.animation.core.Animatable(0f) }

    LaunchedEffect(selected) {
        if (!selected) return@LaunchedEffect
        when (tab) {
            // Daily spins a full crisp 360° refresh loop!
            AppTab.DAILY -> {
                rot.snapTo(0f)
                rot.animateTo(360f, tween(420, easing = androidx.compose.animation.core.FastOutSlowInEasing))
            }
            // Library tilts gently like opening a book cover!
            AppTab.BOOKS -> {
                rot.snapTo(-14f)
                rot.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
                scale.snapTo(1.24f)
                scale.animateTo(1.14f, tween(180))
            }
            // Schedule bounces upward like flipping a calendar sheet!
            AppTab.SCHEDULE -> {
                shiftY.snapTo(-8f)
                shiftY.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
            }
            // Stats surges upward with a crisp spring pop!
            AppTab.STATS -> {
                shiftY.snapTo(6f)
                shiftY.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
                scale.snapTo(1.28f)
                scale.animateTo(1.14f, tween(200))
            }
            // Home, Work Log & Notes bounce softly!
            AppTab.HOME, AppTab.WORKLOG, AppTab.NOTES -> {
                scale.snapTo(0.84f)
                scale.animateTo(1.16f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
            }
        }
    }

    Icon(
        imageVector = tab.iconFor(pack),
        contentDescription = tab.label,
        tint = tint,
        modifier = Modifier
            .size(sizeDp)
            .graphicsLayer {
                rotationZ = rot.value
                scaleX = if (selected) scale.value.coerceAtLeast(1.1f) else 1f
                scaleY = if (selected) scale.value.coerceAtLeast(1.1f) else 1f
                translationY = shiftY.value
            }
    )
}

@Composable
fun TaskListScreen(
    state: TaskUiState,
    snackbarHostState: SnackbarHostState,
    onFilterSelected: (TaskFilter) -> Unit,
    onStatsRangeSelected: (StatsRange) -> Unit,
    onToggleTask: (String) -> Unit,
    onToggleTimer: (TaskItem) -> Unit,
    onToggleDaily: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onClearCompleted: () -> Unit,
    onOpenAddSheet: (String?) -> Unit,
    onOpenStyleSheet: () -> Unit,
    onUpdateSettings: ((com.example.taskpulse.data.AppSettings) -> com.example.taskpulse.data.AppSettings) -> Unit,
    onAddBook: (String, String, String, String?, Int, Int, Int?) -> Unit,
    onUpdateBookPages: (String, Int) -> Unit,
    onToggleBookTimer: (String) -> Unit,
    onDeleteBook: (String) -> Unit,
    onLogOnWork: (String, String) -> Unit = { _, _ -> },
    onLogOffWork: () -> Unit = {},
    onDeleteWorkSession: (String) -> Unit = {},
    onSaveNote: (String?, String, String, String) -> Unit = { _, _, _, _ -> },
    onTogglePinNote: (String) -> Unit = {},
    onDeleteNote: (String) -> Unit = {}
) {
    val settings = state.settings
    val visibleTabs = remember(settings) {
        buildList {
            add(AppTab.HOME)
            if (settings.showDailyTab) add(AppTab.DAILY)
            if (settings.showLibraryTab) add(AppTab.BOOKS)
            if (settings.showScheduleTab) add(AppTab.SCHEDULE)
            if (settings.showStatsTab) add(AppTab.STATS)
        }
    }
    var showWorkLogOverlay by remember { mutableStateOf(false) }
    var openNotesInLibrary by remember { mutableStateOf(false) }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { visibleTabs.size })
    val coroutineScope = rememberCoroutineScope()
    val hasRunningTimer = state.allTasks.any { it.isTimerRunning }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var tabVisitCount by remember { mutableIntStateOf(0) }
    val accent = LocalAccentColor.current

    LaunchedEffect(hasRunningTimer) {
        if (!hasRunningTimer) {
            nowMillis = System.currentTimeMillis()
            return@LaunchedEffect
        }
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    LaunchedEffect(pagerState.currentPage, visibleTabs) {
        tabVisitCount++
        val current = visibleTabs.getOrNull(pagerState.currentPage) ?: return@LaunchedEffect
        when (current) {
            AppTab.HOME -> if (state.filter == TaskFilter.DAILY) onFilterSelected(TaskFilter.REMAINING)
            AppTab.DAILY -> onFilterSelected(TaskFilter.DAILY)
            else -> Unit
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Palette.BackdropBrush)
    ) {
        // Welcome accent glow that softly lights up on every page switch!
        PageWelcomeGlow(
            triggerKey = tabVisitCount,
            accent = accent,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = 94.dp)
                )
            }
        ) { padding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .statusBarsPadding()
            ) {
                val isWide = maxWidth >= 600.dp

                val pagerBlock: @Composable (Modifier) -> Unit = { mod ->
                    HorizontalPager(
                        state = pagerState,
                        beyondViewportPageCount = 1,
                        modifier = mod
                    ) { pageIndex ->
                        val tab = visibleTabs.getOrNull(pageIndex) ?: AppTab.HOME
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = if (isWide) 1080.dp else 640.dp)
                            ) {
                                val isActivePage = pagerState.currentPage == pageIndex
                                when (tab) {
                                    AppTab.HOME -> HomeTabContent(
                                        state = state,
                                        isWide = isWide,
                                        isActive = isActivePage,
                                        visitKey = tabVisitCount,
                                        nowMillis = nowMillis,
                                        onFilterSelected = onFilterSelected,
                                        onToggleTask = onToggleTask,
                                        onToggleTimer = onToggleTimer,
                                        onToggleDaily = onToggleDaily,
                                        onDeleteTask = onDeleteTask,
                                        onClearCompleted = onClearCompleted,
                                        onOpenAddSheet = {
                                            showWorkLogOverlay = true
                                        },
                                        onNavigateToTab = { tab ->
                                            when (tab) {
                                                AppTab.WORKLOG -> showWorkLogOverlay = true
                                                AppTab.NOTES -> {
                                                    openNotesInLibrary = true
                                                    val idx = visibleTabs.indexOf(AppTab.BOOKS)
                                                    if (idx >= 0) coroutineScope.launch { pagerState.scrollToPage(idx) }
                                                }
                                                AppTab.BOOKS -> {
                                                    openNotesInLibrary = false
                                                    val idx = visibleTabs.indexOf(AppTab.BOOKS)
                                                    if (idx >= 0) coroutineScope.launch { pagerState.scrollToPage(idx) }
                                                }
                                                else -> {
                                                    val idx = visibleTabs.indexOf(tab)
                                                    if (idx >= 0) coroutineScope.launch { pagerState.scrollToPage(idx) }
                                                }
                                            }
                                        },
                                        onOpenStyleSheet = onOpenStyleSheet
                                    )

                                    AppTab.DAILY -> DailyTabContent(
                                        state = state,
                                        isWide = isWide,
                                        isActive = isActivePage,
                                        visitKey = tabVisitCount,
                                        nowMillis = nowMillis,
                                        onToggleTask = onToggleTask,
                                        onToggleTimer = onToggleTimer,
                                        onToggleDaily = onToggleDaily,
                                        onDeleteTask = onDeleteTask,
                                        onOpenAddSheet = {
                                            onFilterSelected(TaskFilter.DAILY)
                                            onOpenAddSheet(null)
                                        },
                                        onOpenStyleSheet = onOpenStyleSheet
                                    )

                                    AppTab.WORKLOG -> WorkLogTabContent(
                                        activeSession = state.activeWorkSession,
                                        sessions = state.workSessions,
                                        layoutStyle = state.settings.homeLayoutStyle,
                                        isActive = isActivePage,
                                        visitKey = tabVisitCount,
                                        onLogOn = onLogOnWork,
                                        onLogOff = onLogOffWork,
                                        onDeleteSession = onDeleteWorkSession
                                    )

                                    AppTab.BOOKS -> {
                                        var showNotesPane by remember { mutableStateOf(openNotesInLibrary) }
                                        LaunchedEffect(openNotesInLibrary) {
                                            showNotesPane = openNotesInLibrary
                                        }
                                        Column(modifier = Modifier.fillMaxSize()) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 4.dp),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                listOf(false to "Library", true to "Notes").forEach { (isNotes, lbl) ->
                                                    val sel = showNotesPane == isNotes
                                                    Surface(
                                                        shape = RoundedCornerShape(14.dp),
                                                        color = if (sel) accent else Palette.SurfaceDark,
                                                        border = BorderStroke(1.dp, if (sel) accent else Palette.BorderHairline),
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(14.dp))
                                                            .bounceClick { showNotesPane = isNotes }
                                                    ) {
                                                        Box(
                                                            modifier = Modifier.padding(vertical = 9.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = lbl,
                                                                style = MaterialTheme.typography.labelLarge,
                                                                color = if (sel) accent.onAccentColor() else Palette.TextSecondary
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            if (showNotesPane) {
                                                NotesTabContent(
                                                    notes = state.notes,
                                                    layoutStyle = state.settings.homeLayoutStyle,
                                                    isActive = isActivePage,
                                                    visitKey = tabVisitCount,
                                                    onSaveNote = onSaveNote,
                                                    onTogglePin = onTogglePinNote,
                                                    onDeleteNote = onDeleteNote
                                                )
                                            } else {
                                                BooksTabContent(
                                                    books = state.books,
                                                    layoutStyle = state.settings.homeLayoutStyle,
                                                    isActive = isActivePage,
                                                    visitKey = tabVisitCount,
                                                    onAddBook = onAddBook,
                                                    onUpdatePages = onUpdateBookPages,
                                                    onToggleBookTimer = onToggleBookTimer,
                                                    onDeleteBook = onDeleteBook
                                                )
                                            }
                                        }
                                    }

                                    AppTab.NOTES -> Unit

                                    AppTab.SCHEDULE -> ScheduleTabContent(
                                        state = state,
                                        isWide = isWide,
                                        isActive = isActivePage,
                                        visitKey = tabVisitCount,
                                        nowMillis = nowMillis,
                                        onToggleTask = onToggleTask,
                                        onToggleTimer = onToggleTimer,
                                        onOpenAddSheetForDate = { dateIso -> onOpenAddSheet(dateIso) }
                                    )

                                    AppTab.STATS -> PerformanceTabContent(
                                        summary = state.performance,
                                        selectedRange = state.statsRange,
                                        graphStyle = state.settings.graphStyle,
                                        layoutStyle = state.settings.homeLayoutStyle,
                                        workSessions = state.workSessions,
                                        activeWorkSession = state.activeWorkSession,
                                        books = state.books,
                                        isActive = isActivePage,
                                        visitKey = tabVisitCount,
                                        onRangeSelected = onStatsRangeSelected,
                                        onGraphStyleSelected = { gStyle ->
                                            onUpdateSettings { it.copy(graphStyle = gStyle) }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                pagerBlock(Modifier.fillMaxSize())

                // Floating Add Task FAB pinned at bottom-right right above the nav bar
                val currentTab = visibleTabs.getOrNull(pagerState.currentPage)
                if (currentTab == AppTab.HOME || currentTab == AppTab.DAILY || currentTab == AppTab.SCHEDULE) {
                    Surface(
                        shape = CircleShape,
                        color = accent,
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 20.dp, bottom = 96.dp)
                            .size(56.dp)
                            .clip(CircleShape)
                            .bounceClick { onOpenAddSheet(null) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.Add,
                                contentDescription = "Add task",
                                tint = accent.onAccentColor(),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                FloatingBottomNavBar(
                    tabs = visibleTabs,
                    navStyle = NavBarStyle.FLOATING_PILL,
                    labelMode = settings.navLabelMode,
                    iconPack = settings.navIconPack,
                    activeIndex = pagerState.currentPage,
                    pageOffsetFraction = pagerState.currentPageOffsetFraction,
                    onQuickAdd = { onOpenAddSheet(null) },
                    onTabSelected = { idx ->
                        coroutineScope.launch {
                            if (kotlin.math.abs(idx - pagerState.currentPage) > 1) {
                                pagerState.scrollToPage(idx)
                            } else {
                                pagerState.animateScrollToPage(
                                    page = idx,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 14.dp, start = 16.dp, end = 16.dp)
                        .widthIn(max = 520.dp)
                )

                if (showWorkLogOverlay) {
                    androidx.compose.ui.window.Dialog(
                        onDismissRequest = { showWorkLogOverlay = false },
                        properties = androidx.compose.ui.window.DialogProperties(
                            usePlatformDefaultWidth = false,
                            decorFitsSystemWindows = false
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Palette.BgBlack)
                                .statusBarsPadding()
                                .navigationBarsPadding()
                        ) {
                            WorkLogTabContent(
                                activeSession = state.activeWorkSession,
                                sessions = state.workSessions,
                                layoutStyle = state.settings.homeLayoutStyle,
                                isActive = true,
                                visitKey = tabVisitCount,
                                onLogOn = onLogOnWork,
                                onLogOff = onLogOffWork,
                                onDeleteSession = onDeleteWorkSession
                            )
                            Surface(
                                shape = CircleShape,
                                color = Palette.SurfaceDark.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, Palette.BorderHairline),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 12.dp, end = 16.dp)
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .bounceClick { showWorkLogOverlay = false }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "Close Work Log",
                                        tint = Palette.TextPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTabContent(
    state: TaskUiState,
    isWide: Boolean,
    isActive: Boolean,
    visitKey: Int,
    nowMillis: Long,
    onFilterSelected: (TaskFilter) -> Unit,
    onToggleTask: (String) -> Unit,
    onToggleTimer: (TaskItem) -> Unit,
    onToggleDaily: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onClearCompleted: () -> Unit,
    onOpenAddSheet: () -> Unit,
    onOpenStyleSheet: () -> Unit,
    onNavigateToTab: (AppTab) -> Unit = {}
) {
    val greeting = when (LocalTime.now().hour) {
        in 5..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        else -> "Good Evening"
    }
    val allVisible = state.dailyTasks + state.oneTimeTasks
    val homeLayout = state.settings.homeLayoutStyle
    val accent = LocalAccentColor.current
    val totalAll = (state.remainingCount + state.completedCount).coerceAtLeast(0)
    val actualRatio = if (totalAll > 0) state.completedCount.toFloat() / totalAll.toFloat() else 0f

    if (isWide) {
        // Responsive 2-column split for rotated phones & tablets!
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(0.45f)
                    .fillMaxHeight()
                    .padding(bottom = 94.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                HomeHeaderBar(
                    greeting = greeting,
                    remainingCount = state.remainingCount,
                    logoStyle = state.settings.appLogoStyle,
                    userName = state.settings.userName,
                    onOpenAddSheet = onOpenAddSheet,
                    onOpenStyleSheet = onOpenStyleSheet
                )
                TodayProgressHeroCard(state = state, isActive = isActive, visitKey = visitKey)
                HomeFilterRow(
                    state = state,
                    onFilterSelected = onFilterSelected,
                    onClearCompleted = onClearCompleted
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(0.55f)
                    .fillMaxHeight(),
                contentPadding = PaddingValues(top = 4.dp, bottom = 108.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (allVisible.isEmpty()) {
                    item(key = "empty_home_wide") {
                        EmptyStateCard(
                            title = "All Clear",
                            subtitle = "Tap + to add a task or daily compulsory habit."
                        )
                    }
                } else {
                    items(allVisible, key = { it.id }) { task ->
                        ModernTaskCard(
                            task = task,
                            density = state.settings.layoutDensity,
                            nowMillis = nowMillis,
                            onToggle = { onToggleTask(task.id) },
                            onToggleTimer = { onToggleTimer(task) },
                            onToggleDaily = { onToggleDaily(task.id) },
                            onDelete = { onDeleteTask(task.id) }
                        )
                    }
                }
            }
        }
        return
    }

    when (homeLayout) {
        // LAYOUT 2: BENTO GRID — 2x2 KPI dashboard + 2-column compact task card grid
        HomeLayoutStyle.BENTO_GRID -> {
            val pct = (rememberSpeedometerFraction(actualRatio, visitKey, isActive) * 100f).toInt().coerceIn(0, 100)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "bento_hdr") {
                    PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 0) {
                        HomeHeaderBar(greeting, state.remainingCount, onOpenAddSheet, onOpenStyleSheet, state.settings.appLogoStyle, state.settings.userName)
                    }
                }
                item(key = "bento_kpis_1") {
                    PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 50) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BentoMetricTile("$pct%", "Progress", accent, accent.accentSoftBg(), Modifier.weight(1f))
                            BentoMetricTile("${state.remainingCount}", "Pending", Palette.TextPrimary, Palette.SurfaceDark, Modifier.weight(1f))
                        }
                    }
                }
                item(key = "bento_kpis_2") {
                    PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 80) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BentoMetricTile("${state.dailyDoneCount}/${state.dailyTotalCount}", "Daily Habits", Palette.TextPrimary, Palette.SurfaceDark, Modifier.weight(1f))
                            BentoMetricTile("${state.completedCount}", "Completed", Palette.LowText, Palette.LowBg, Modifier.weight(1f))
                        }
                    }
                }
                item(key = "bento_filters") {
                    PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 110) {
                        HomeFilterRow(state, onFilterSelected, onClearCompleted)
                    }
                }
                if (allVisible.isEmpty()) {
                    item(key = "bento_empty") {
                        EmptyStateCard("All Clear", "Tap + to add a task or daily habit.")
                    }
                } else {
                    items(allVisible.chunked(2), key = { it.joinToString("_") { t -> t.id } }) { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            rowItems.forEach { task ->
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = Palette.SurfaceDark,
                                    border = BorderStroke(1.dp, if (task.isDone) accent.copy(alpha = 0.55f) else Palette.BorderHairline),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(20.dp))
                                        .bounceClick { onToggleTask(task.id) }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (task.isDaily) "DAILY" else task.priority.label.uppercase(),
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                color = if (task.isDaily) accent else Palette.TextSecondary
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(if (task.isDone) accent else Palette.SurfaceElevated),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (task.isDone) Icon(Icons.Rounded.Check, null, tint = accent.onAccentColor(), modifier = Modifier.size(13.dp))
                                            }
                                        }
                                        Text(
                                            text = task.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (task.isDone) Palette.TextMuted else Palette.TextPrimary,
                                            textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = task.effectiveTargetMinutes?.let { "${it}m goal" } ?: TaskItem.formatWindow(task.windowStartMinutes, task.windowEndMinutes) ?: "Anytime",
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                            color = Palette.TextMuted
                                        )
                                    }
                                }
                            }
                            if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // LAYOUT 3: FOCUS LIST — Ultra-clean minimalist checklist with hairline dividers
        HomeLayoutStyle.COMPACT_CHECKLIST -> {
            val gauge = rememberSpeedometerFraction(actualRatio, visitKey, isActive)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "list_hdr") {
                    PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 0) {
                        HomeHeaderBar(greeting, state.remainingCount, onOpenAddSheet, onOpenStyleSheet, state.settings.appLogoStyle, state.settings.userName)
                    }
                }
                item(key = "list_bar") {
                    PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 45) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Today's Checklist", style = MaterialTheme.typography.headlineMedium, color = Palette.TextOnDark)
                                Text("${(gauge * 100).toInt()}%", style = MaterialTheme.typography.titleLarge, color = accent)
                            }
                            LinearProgressIndicator(
                                progress = { gauge },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = accent,
                                trackColor = Palette.BorderHairline
                            )
                        }
                    }
                }
                item(key = "list_filters") {
                    HomeFilterRow(state, onFilterSelected, onClearCompleted)
                }
                if (allVisible.isEmpty()) {
                    item(key = "list_empty") { EmptyStateCard("All Clear", "Nothing left on your checklist.") }
                } else {
                    item(key = "list_container") {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Palette.SurfaceDark,
                            border = BorderStroke(1.dp, Palette.BorderHairline)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                allVisible.forEachIndexed { idx, task ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .bounceClick { onToggleTask(task.id) }
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(RoundedCornerShape(7.dp))
                                                .background(if (task.isDone) accent else Color.Transparent)
                                                .border(1.5.dp, if (task.isDone) accent else Palette.TextMuted, RoundedCornerShape(7.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (task.isDone) Icon(Icons.Rounded.Check, null, tint = accent.onAccentColor(), modifier = Modifier.size(14.dp))
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = task.title,
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = if (task.isDone) Palette.TextMuted else Palette.TextPrimary,
                                                textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (task.isDaily || task.effectiveTargetMinutes != null) {
                                                Text(
                                                    text = listOfNotNull(
                                                        if (task.isDaily) "Daily" else null,
                                                        task.effectiveTargetMinutes?.let { "${it}m" }
                                                    ).joinToString(" • "),
                                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                                    color = accent
                                                )
                                            }
                                        }
                                        if (task.hasTimerFeature && !task.isDone) {
                                            Icon(
                                                if (task.isTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                contentDescription = "Timer",
                                                tint = accent,
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .bounceClick { onToggleTimer(task) }
                                                    .padding(4.dp)
                                            )
                                        }
                                    }
                                    if (idx < allVisible.lastIndex) {
                                        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(1.dp).background(Palette.BorderHairline))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // LAYOUT 4: SPOTLIGHT DECK — Big next-task focus card + horizontal daily chip rail
        HomeLayoutStyle.SPOTLIGHT_FOCUS -> {
            val spotlight = allVisible.firstOrNull { !it.isDone } ?: allVisible.firstOrNull()
            val rest = allVisible.filterNot { it.id == spotlight?.id }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "spot_hdr") {
                    PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 0) {
                        HomeHeaderBar(greeting, state.remainingCount, onOpenAddSheet, onOpenStyleSheet, state.settings.appLogoStyle, state.settings.userName)
                    }
                }
                if (spotlight != null) {
                    item(key = "spot_hero") {
                        PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 55) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(26.dp))
                                    .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.28f), Palette.SurfaceDark)))
                                    .border(1.5.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(26.dp))
                                    .padding(20.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("UP NEXT • FOCUS", style = MaterialTheme.typography.labelSmall, color = accent)
                                    Text(spotlight.title, style = MaterialTheme.typography.headlineMedium, color = Palette.TextPrimary)
                                    if (spotlight.note.isNotBlank()) {
                                        Text(spotlight.note, style = MaterialTheme.typography.bodySmall, color = Palette.TextSecondary)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = accent,
                                            modifier = Modifier.clip(RoundedCornerShape(14.dp)).bounceClick {
                                                if (spotlight.hasTimerFeature) onToggleTimer(spotlight) else onToggleTask(spotlight.id)
                                            }
                                        ) {
                                            Text(
                                                text = when {
                                                    spotlight.isTimerRunning -> "Pause • ${TaskItem.formatDuration(spotlight.currentElapsedMillis(nowMillis))}"
                                                    spotlight.hasTimerFeature -> "Start Focus"
                                                    spotlight.isDone -> "Completed"
                                                    else -> "Mark Done"
                                                },
                                                style = MaterialTheme.typography.labelLarge,
                                                color = accent.onAccentColor(),
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                            )
                                        }
                                        if (spotlight.hasTimerFeature && !spotlight.isDone) {
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = Palette.SurfaceElevated,
                                                modifier = Modifier.clip(RoundedCornerShape(14.dp)).bounceClick { onToggleTask(spotlight.id) }
                                            ) {
                                                Text(
                                                    text = "Done",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = Palette.TextPrimary,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (state.dailyTasks.isNotEmpty()) {
                    item(key = "spot_daily_rail") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Daily Habits", style = MaterialTheme.typography.labelLarge, color = Palette.TextSecondary)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(state.dailyTasks, key = { "spot_d_${it.id}" }) { dt ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (dt.isDone) accent else Palette.SurfaceDark,
                                        border = BorderStroke(1.dp, if (dt.isDone) accent else Palette.BorderHairline),
                                        modifier = Modifier.clip(RoundedCornerShape(16.dp)).bounceClick { onToggleTask(dt.id) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (dt.isDone) Icon(Icons.Rounded.Check, null, tint = accent.onAccentColor(), modifier = Modifier.size(14.dp))
                                            Text(dt.title, style = MaterialTheme.typography.labelLarge, color = if (dt.isDone) accent.onAccentColor() else Palette.TextPrimary, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                items(rest, key = { it.id }) { task ->
                    // Distinct sleek horizontal Deck Strip Card unique to Spotlight Deck layout
                    Surface(
                        shape = RoundedCornerShape(Palette.cardRadiusDp.dp),
                        color = Palette.SurfaceDark,
                        border = if (Palette.cardBorderDp > 0f) BorderStroke(Palette.cardBorderDp.dp, Palette.BorderHairline) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Palette.cardRadiusDp.dp))
                            .bounceClick { onToggleTask(task.id) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(5.dp)
                                    .height(58.dp)
                                    .background(if (task.isDone) accent else Palette.BorderHairline)
                            )
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (task.isDone) Palette.TextMuted else Palette.TextPrimary,
                                        textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = listOfNotNull(
                                            if (task.isDaily) "Daily" else task.priority.label,
                                            task.effectiveTargetMinutes?.let { "${it}m" }
                                        ).joinToString(" • "),
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                        color = Palette.TextSecondary
                                    )
                                }
                                if (task.hasTimerFeature && !task.isDone) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = accent.accentSoftBg(),
                                        modifier = Modifier.clip(RoundedCornerShape(10.dp)).bounceClick { onToggleTimer(task) }
                                    ) {
                                        Text(
                                            text = if (task.isTimerRunning) "Live" else "Start",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(if (Palette.squareCheckboxes) RoundedCornerShape(6.dp) else CircleShape)
                                        .background(if (task.isDone) accent else Color.Transparent)
                                        .border(1.5.dp, if (task.isDone) accent else Palette.TextMuted, if (Palette.squareCheckboxes) RoundedCornerShape(6.dp) else CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (task.isDone) Icon(Icons.Rounded.Check, null, tint = accent.onAccentColor(), modifier = Modifier.size(13.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // LAYOUT 5: FLASHY FLARE · S-RANK — Executive Command Center (zero timeline rails!)
        HomeLayoutStyle.TIMELINE_BOARD -> {
            val gauge = rememberSpeedometerFraction(actualRatio, visitKey, isActive)
            val pct = (gauge * 100f).toInt().coerceIn(0, 100)
            val highCount = allVisible.count { !it.isDone && it.priority == TaskPriority.HIGH }
            val spotlight = allVisible.firstOrNull { !it.isDone } ?: allVisible.firstOrNull()
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "ff_hdr") {
                    PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 0) {
                        HomeHeaderBar(greeting, state.remainingCount, onOpenAddSheet, onOpenStyleSheet, state.settings.appLogoStyle, state.settings.userName)
                    }
                }
                item(key = "ff_command_banner") {
                    PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 35) {
                        QuickShortcutsGrid(
                            enabledKeys = state.settings.dashboardShortcuts,
                            onNavigateToTab = onNavigateToTab,
                            onOpenSettings = onOpenStyleSheet
                        )
                    }
                }
                item(key = "ff_command_banner_card") {
                    PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 45) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Palette.SurfaceDark,
                            border = BorderStroke(1.5.dp, accent.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "S-RANK COMMAND CENTER",
                                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                                            color = accent
                                        )
                                        Text(
                                            text = "${state.completedCount} of $totalAll missions cleared",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Palette.TextSecondary
                                        )
                                    }
                                    Text(
                                        text = "$pct%",
                                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 32.sp),
                                        color = accent
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(Palette.SurfaceElevated)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(gauge.coerceIn(0f, 1f))
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(accent)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    BentoMetricTile("${state.remainingCount}", "Left", Palette.TextPrimary, Palette.SurfaceElevated, Modifier.weight(1f))
                                    BentoMetricTile("${state.dailyDoneCount}/${state.dailyTotalCount}", "Daily", accent, accent.accentSoftBg(), Modifier.weight(1f))
                                    BentoMetricTile("$highCount", "Urgent", Palette.HighText, Palette.HighBg, Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
                if (spotlight != null) {
                    item(key = "ff_spotlight") {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = accent.accentSoftBg(),
                            border = BorderStroke(1.5.dp, accent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .bounceClick { onToggleTask(spotlight.id) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("NEXT MISSION", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.3.sp), color = accent)
                                    Text(spotlight.title, style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(if (spotlight.isDone) "Completed ✓" else "Tap to mark done", style = MaterialTheme.typography.bodySmall, color = Palette.TextSecondary)
                                }
                                Surface(shape = RoundedCornerShape(10.dp), color = accent) {
                                    Text(
                                        text = if (spotlight.isDone) "DONE" else "ACTIVE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent.onAccentColor(),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                if (allVisible.isEmpty()) {
                    item(key = "ff_empty") { EmptyStateCard("All Clear", "Zero active missions in queue.") }
                } else {
                    items(allVisible, key = { "hff_${it.id}" }) { task ->
                        ModernTaskCard(
                            task = task,
                            density = LayoutDensity.ADVANCED,
                            nowMillis = nowMillis,
                            onToggle = { onToggleTask(task.id) },
                            onToggleTimer = { onToggleTimer(task) },
                            onToggleDaily = { onToggleDaily(task.id) },
                            onDelete = { onDeleteTask(task.id) }
                        )
                    }
                }
            }
        }

        // LAYOUT 1 (Default): CLASSIC HERO — Donut hero card + stacked task cards
        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 108.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "top_bar") {
                    PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 0) {
                        HomeHeaderBar(
                            greeting = greeting,
                            remainingCount = state.remainingCount,
                            onOpenAddSheet = onOpenAddSheet,
                            onOpenStyleSheet = onOpenStyleSheet,
                            logoStyle = state.settings.appLogoStyle,
                            userName = state.settings.userName
                        )
                    }
                }
                item(key = "headline") {
                    PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 45) {
                        Text(
                            text = "Let's Make\nToday Productive",
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 30.sp, lineHeight = 36.sp),
                            color = Palette.TextOnDark,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
                item(key = "home_shortcuts_grid") {
                    PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 60) {
                        QuickShortcutsGrid(
                            enabledKeys = state.settings.dashboardShortcuts,
                            onNavigateToTab = onNavigateToTab,
                            onOpenSettings = onOpenStyleSheet
                        )
                    }
                }
                item(key = "hero_progress") {
                    PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 85) {
                        TodayProgressHeroCard(state = state, isActive = isActive, visitKey = visitKey)
                    }
                }
                item(key = "filter_strip") {
                    PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 125) {
                        HomeFilterRow(
                            state = state,
                            onFilterSelected = onFilterSelected,
                            onClearCompleted = onClearCompleted
                        )
                    }
                }
                if (allVisible.isEmpty()) {
                    item(key = "empty_home") {
                        PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 155) {
                            EmptyStateCard(
                                title = "All Clear",
                                subtitle = "Tap + to add a task or daily compulsory habit."
                            )
                        }
                    }
                } else {
                    items(allVisible, key = { it.id }) { task ->
                        ModernTaskCard(
                            task = task,
                            density = state.settings.layoutDensity,
                            nowMillis = nowMillis,
                            onToggle = { onToggleTask(task.id) },
                            onToggleTimer = { onToggleTimer(task) },
                            onToggleDaily = { onToggleDaily(task.id) },
                            onDelete = { onDeleteTask(task.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickShortcutsGrid(
    enabledKeys: String = "DAILY,BOOKS,NOTES,SCHEDULE,STATS,COMPLETION",
    onNavigateToTab: (AppTab) -> Unit,
    onOpenSettings: () -> Unit
) {
    val accent = LocalAccentColor.current
    val enabledSet = enabledKeys.split(",").map { it.trim() }.filter { it.isNotEmpty() && it != "WORKLOG" && it != "SETTINGS" }.toSet()
    val allItems = listOf(
        Triple("DAILY", "Daily", Icons.Rounded.Bolt),
        Triple("BOOKS", "Library", Icons.Rounded.AutoStories),
        Triple("NOTES", "Notes", Icons.Rounded.StickyNote2),
        Triple("SCHEDULE", "Schedule", Icons.Rounded.Event),
        Triple("STATS", "Stats", Icons.Rounded.Insights),
        Triple("COMPLETION", "Completion", Icons.Rounded.ShowChart)
    )
    val items = allItems.filter { it.first in enabledSet }
    if (items.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { (key, label, icon) ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Palette.SurfaceDark,
                        border = BorderStroke(1.dp, Palette.BorderHairline),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .bounceClick {
                                when (key) {
                                    "DAILY" -> onNavigateToTab(AppTab.DAILY)
                                    "BOOKS" -> onNavigateToTab(AppTab.BOOKS)
                                    "NOTES" -> onNavigateToTab(AppTab.NOTES)
                                    "SCHEDULE" -> onNavigateToTab(AppTab.SCHEDULE)
                                    "STATS", "COMPLETION" -> onNavigateToTab(AppTab.STATS)
                                }
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(accent.accentSoftBg()),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(17.dp))
                            }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = Palette.TextPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
                repeat(3 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun HomeHeaderBar(
    greeting: String,
    remainingCount: Int,
    onOpenAddSheet: () -> Unit,
    onOpenStyleSheet: () -> Unit,
    logoStyle: com.example.taskpulse.data.AppLogoStyle = com.example.taskpulse.data.AppLogoStyle.QUAD_91,
    userName: String = ""
) {
    val accent = LocalAccentColor.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Logo ONLY — no app name text beside it
            MetaballLogo(
                style = logoStyle,
                color = accent,
                modifier = Modifier.size(30.dp)
            )
            Column {
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.titleMedium,
                    color = Palette.TextOnDark
                )
                if (userName.isNotBlank()) {
                    Text(
                        text = userName,
                        style = MaterialTheme.typography.labelLarge,
                        color = accent
                    )
                } else {
                    Text(
                        text = "$remainingCount tasks remaining",
                        style = MaterialTheme.typography.bodySmall,
                        color = Palette.TextMutedOnDark
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Work Log quick-launch icon right on Dashboard header!
            Surface(
                shape = CircleShape,
                color = accent.accentSoftBg(),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .bounceClick { onOpenAddSheet() }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Rounded.Timer,
                        contentDescription = "Open Work Log",
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = Palette.SurfaceDark,
                border = BorderStroke(1.dp, Palette.BorderHairline),
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .bounceClick { onOpenStyleSheet() }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeFilterRow(
    state: TaskUiState,
    onFilterSelected: (TaskFilter) -> Unit,
    onClearCompleted: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Today's Tasks",
                style = MaterialTheme.typography.titleMedium,
                color = Palette.TextOnDark
            )
            if (state.completedOneTimeCount > 0) {
                Text(
                    text = "Clear done",
                    style = MaterialTheme.typography.labelLarge,
                    color = Palette.HighStroke,
                    modifier = Modifier.bounceClick { onClearCompleted() }
                )
            } else {
                Text(
                    text = "View All",
                    style = MaterialTheme.typography.labelLarge,
                    color = Palette.TextMutedOnDark,
                    modifier = Modifier.bounceClick { onFilterSelected(TaskFilter.ALL) }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TaskFilter.entries.forEach { filter ->
                val count = when (filter) {
                    TaskFilter.REMAINING -> state.remainingCount
                    TaskFilter.DAILY -> state.dailyTotalCount
                    TaskFilter.COMPLETED -> state.completedCount
                    TaskFilter.ALL -> state.remainingCount + state.completedCount
                }
                val label = when (filter) {
                    TaskFilter.REMAINING -> "To Do"
                    TaskFilter.DAILY -> "Daily"
                    TaskFilter.COMPLETED -> "Done"
                    TaskFilter.ALL -> "All"
                }
                val selected = state.filter == filter
                val pillBg by animateColorAsState(
                    targetValue = if (selected) Palette.Ink else Palette.SurfaceDark,
                    animationSpec = tween(150),
                    label = "filter_pill_bg"
                )

                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = pillBg,
                    border = if (selected) null else BorderStroke(1.dp, Palette.BorderHairline),
                    modifier = Modifier
                        .clip(RoundedCornerShape(28.dp))
                        .bounceClick { onFilterSelected(filter) }
                ) {
                    Row(
                        modifier = Modifier.padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(
                                    color = if (selected) Palette.OnWhitePill.copy(alpha = 0.12f) else Palette.SurfaceElevated,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) Palette.OnWhitePill else Palette.TextPrimary
                            )
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Palette.OnWhitePill else Palette.TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyTabContent(
    state: TaskUiState,
    isWide: Boolean,
    isActive: Boolean,
    visitKey: Int,
    nowMillis: Long,
    onToggleTask: (String) -> Unit,
    onToggleTimer: (TaskItem) -> Unit,
    onToggleDaily: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onOpenAddSheet: () -> Unit,
    onOpenStyleSheet: () -> Unit,
    onNavigateToTab: (AppTab) -> Unit = {}
) {
    val accent = LocalAccentColor.current
    val header: @Composable () -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Daily\nCompulsory",
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp, lineHeight = 33.sp),
                    color = Palette.TextOnDark
                )
                Text(
                    text = "${state.dailyDoneCount}/${state.dailyTotalCount} today  •  Auto-resets daily",
                    style = MaterialTheme.typography.bodySmall,
                    color = Palette.TextMutedOnDark
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = CircleShape,
                    color = Palette.Ink,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .bounceClick { onOpenAddSheet() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add daily task", tint = Palette.OnWhitePill)
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = Palette.SurfaceDark,
                    border = BorderStroke(1.dp, Palette.BorderHairline),
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .bounceClick { onOpenStyleSheet() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = accent)
                    }
                }
            }
        }
    }

    if (isWide) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(
                modifier = Modifier.weight(0.45f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                header()
                TodayProgressHeroCard(state = state, focusDaily = true, isActive = isActive, visitKey = visitKey)
            }
            LazyColumn(
                modifier = Modifier.weight(0.55f),
                contentPadding = PaddingValues(top = 4.dp, bottom = 108.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (state.dailyTasks.isEmpty()) {
                    item(key = "empty_daily_w") {
                        EmptyStateCard(
                            title = "No Daily Tasks Yet",
                            subtitle = "Tap + to add habits like Book Reading (45m) or a 4–5 PM slot."
                        )
                    }
                } else {
                    items(state.dailyTasks, key = { it.id }) { task ->
                        ModernTaskCard(
                            task = task,
                            density = state.settings.layoutDensity,
                            nowMillis = nowMillis,
                            onToggle = { onToggleTask(task.id) },
                            onToggleTimer = { onToggleTimer(task) },
                            onToggleDaily = { onToggleDaily(task.id) },
                            onDelete = { onDeleteTask(task.id) }
                        )
                    }
                }
            }
        }
    } else {
        val dailyLayout = state.settings.homeLayoutStyle
        val dailyRatio = if (state.dailyTotalCount > 0) state.dailyDoneCount.toFloat() / state.dailyTotalCount else 0f
        val dailyPct = (dailyRatio * 100f).toInt().coerceIn(0, 100)

        when (dailyLayout) {
            HomeLayoutStyle.BENTO_GRID -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 108.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "daily_bento_hdr") {
                        PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 0) { header() }
                    }
                    item(key = "daily_bento_kpis") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BentoMetricTile("$dailyPct%", "Daily Done", accent, accent.accentSoftBg(), Modifier.weight(1f))
                            BentoMetricTile("${state.dailyDoneCount}/${state.dailyTotalCount}", "Habits", Palette.TextPrimary, Palette.SurfaceDark, Modifier.weight(1f))
                        }
                    }
                    if (state.dailyTasks.isEmpty()) {
                        item(key = "empty_daily_bento") {
                            EmptyStateCard("No Daily Tasks Yet", "Tap + to add daily habits.")
                        }
                    } else {
                        items(state.dailyTasks.chunked(2).size) { rowIdx ->
                            val pair = state.dailyTasks.chunked(2)[rowIdx]
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                pair.forEach { task ->
                                    Surface(
                                        shape = RoundedCornerShape(Palette.cardRadiusDp.dp),
                                        color = if (task.isDone) accent.accentSoftBg() else Palette.SurfaceDark,
                                        border = BorderStroke(1.dp, if (task.isDone) accent else Palette.BorderHairline),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(Palette.cardRadiusDp.dp))
                                            .bounceClick { onToggleTask(task.id) }
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = if (task.isDone) "DONE" else "PENDING",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                color = if (task.isDone) accent else Palette.TextMuted
                                            )
                                            Text(
                                                text = task.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = Palette.TextPrimary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            HomeLayoutStyle.COMPACT_CHECKLIST -> {
                val pendingCount = state.dailyTasks.count { !it.isDone }
                val highCount = state.dailyTasks.count { !it.isDone && it.priority == TaskPriority.HIGH }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 108.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "daily_elev_hdr") {
                        PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 0) { header() }
                    }
                    item(key = "daily_elev_deck") {
                        Surface(
                            shape = RoundedCornerShape(Palette.heroRadiusDp.dp),
                            color = Palette.SurfaceDark,
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("ELEVATED DAILY DECK", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp), color = accent)
                                    Text("$dailyPct% DONE", style = MaterialTheme.typography.labelLarge, color = accent)
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(Palette.SurfaceElevated)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(dailyRatio.coerceIn(0f, 1f))
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                            .background(accent)
                                    )
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    BentoMetricTile("$pendingCount", "Remaining", Palette.TextPrimary, Palette.SurfaceElevated, Modifier.weight(1f))
                                    BentoMetricTile("$highCount", "High Priority", Palette.HighText, Palette.HighBg, Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    items(state.dailyTasks, key = { it.id }) { task ->
                        ModernTaskCard(
                            task = task,
                            density = LayoutDensity.ADVANCED,
                            nowMillis = nowMillis,
                            onToggle = { onToggleTask(task.id) },
                            onToggleTimer = { onToggleTimer(task) },
                            onToggleDaily = { onToggleDaily(task.id) },
                            onDelete = { onDeleteTask(task.id) }
                        )
                    }
                }
            }

            HomeLayoutStyle.SPOTLIGHT_FOCUS -> {
                val nextHabit = state.dailyTasks.firstOrNull { !it.isDone } ?: state.dailyTasks.firstOrNull()
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 108.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "daily_spot_hdr") {
                        PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 0) { header() }
                    }
                    if (nextHabit != null) {
                        item(key = "daily_spot_hero") {
                            Surface(
                                shape = RoundedCornerShape(Palette.heroRadiusDp.dp),
                                color = accent.accentSoftBg(),
                                border = BorderStroke(1.5.dp, accent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(Palette.heroRadiusDp.dp))
                                    .bounceClick { onToggleTask(nextHabit.id) }
                            ) {
                                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("NEXT DAILY HABIT", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp), color = accent)
                                    Text(nextHabit.title, style = MaterialTheme.typography.headlineMedium, color = Palette.TextPrimary)
                                    Text(
                                        text = if (nextHabit.isDone) "Completed today ✓" else "Tap card to mark complete",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Palette.TextSecondary
                                    )
                                }
                            }
                        }
                    }
                    items(state.dailyTasks.filter { it.id != nextHabit?.id }, key = { it.id }) { task ->
                        ModernTaskCard(
                            task = task,
                            density = state.settings.layoutDensity,
                            nowMillis = nowMillis,
                            onToggle = { onToggleTask(task.id) },
                            onToggleTimer = { onToggleTimer(task) },
                            onToggleDaily = { onToggleDaily(task.id) },
                            onDelete = { onDeleteTask(task.id) }
                        )
                    }
                }
            }

            HomeLayoutStyle.TIMELINE_BOARD -> {
                val dailyPending = state.dailyTasks.count { !it.isDone }
                val dailyUrgent = state.dailyTasks.count { !it.isDone && it.priority == TaskPriority.HIGH }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 108.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "daily_ff_hdr") {
                        PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 0) { header() }
                    }
                    item(key = "daily_ff_deck") {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Palette.SurfaceDark,
                            border = BorderStroke(1.5.dp, accent.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Text("S-RANK DAILY DECK", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp), color = accent)
                                        Text("${state.dailyDoneCount} of ${state.dailyTotalCount} completed", style = MaterialTheme.typography.bodySmall, color = Palette.TextSecondary)
                                    }
                                    Text("$dailyPct%", style = MaterialTheme.typography.headlineMedium.copy(fontSize = 30.sp), color = accent)
                                }
                                Box(
                                    modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(Palette.SurfaceElevated)
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth(dailyRatio.coerceIn(0f, 1f)).height(10.dp).clip(RoundedCornerShape(5.dp)).background(accent)
                                    )
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    BentoMetricTile("$dailyPending", "Left", Palette.TextPrimary, Palette.SurfaceElevated, Modifier.weight(1f))
                                    BentoMetricTile("$dailyUrgent", "Urgent", Palette.HighText, Palette.HighBg, Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    items(state.dailyTasks, key = { it.id }) { task ->
                        ModernTaskCard(
                            task = task,
                            density = LayoutDensity.ADVANCED,
                            nowMillis = nowMillis,
                            onToggle = { onToggleTask(task.id) },
                            onToggleTimer = { onToggleTimer(task) },
                            onToggleDaily = { onToggleDaily(task.id) },
                            onDelete = { onDeleteTask(task.id) }
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 108.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "daily_header") {
                        PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 0) {
                            header()
                        }
                    }
                    item(key = "daily_progress_card") {
                        PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 65) {
                            TodayProgressHeroCard(state = state, focusDaily = true, isActive = isActive, visitKey = visitKey)
                        }
                    }
                    if (state.dailyTasks.isEmpty()) {
                        item(key = "empty_daily") {
                            PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 115) {
                                EmptyStateCard(
                                    title = "No Daily Tasks Yet",
                                    subtitle = "Tap + to add habits like Book Reading (45m) or a 4–5 PM slot."
                                )
                            }
                        }
                    } else {
                        items(state.dailyTasks, key = { it.id }) { task ->
                            ModernTaskCard(
                                task = task,
                                density = state.settings.layoutDensity,
                                nowMillis = nowMillis,
                                onToggle = { onToggleTask(task.id) },
                                onToggleTimer = { onToggleTimer(task) },
                                onToggleDaily = { onToggleDaily(task.id) },
                                onDelete = { onDeleteTask(task.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScheduleTabContent(
    state: TaskUiState,
    isWide: Boolean,
    isActive: Boolean,
    visitKey: Int,
    nowMillis: Long,
    onToggleTask: (String) -> Unit,
    onToggleTimer: (TaskItem) -> Unit,
    onOpenAddSheetForDate: (String) -> Unit
) {
    val context = LocalContext.current
    val accent = LocalAccentColor.current
    val today = remember { LocalDate.now() }
    val todayIso = today.toString()
    var selectedDateIso by rememberSaveable { mutableStateOf(todayIso) }
    val selectedDate = remember(selectedDateIso) {
        runCatching { LocalDate.parse(selectedDateIso) }.getOrDefault(today)
    }

    val stripDays = remember { (-14..30).map { today.plusDays(it.toLong()) } }
    val stripState = rememberLazyListState(initialFirstVisibleItemIndex = 12)

    val isPast = selectedDate.isBefore(today)
    val isFuture = selectedDate.isAfter(today)
    val isToday = selectedDate == today
    val daySnapshot = state.historyByDate[selectedDateIso]

    val dayTasks = remember(state.allTasks, selectedDateIso) {
        state.allTasks.filter { task ->
            when {
                task.isDaily -> true
                isToday -> task.scheduledDateIso == null || task.scheduledDateIso == todayIso
                else -> task.scheduledDateIso == selectedDateIso
            }
        }.sortedWith(
            compareByDescending<TaskItem> { it.isDaily }
                .thenBy { it.windowStartMinutes ?: Int.MAX_VALUE }
                .thenBy { it.priority.sortOrder }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "sched_header") {
            PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = if (isWide) "Task Schedule" else "Task\nSchedule",
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp, lineHeight = 33.sp),
                            color = Palette.TextOnDark
                        )
                        Text(
                            text = TaskItem.formatShortDate(selectedDateIso) +
                                if (isPast) "  •  History" else if (isFuture) "  •  Planned" else "  •  Today",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isFuture) accent else Palette.TextMutedOnDark
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = Palette.SurfaceDark,
                            border = BorderStroke(1.dp, Palette.BorderHairline),
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .bounceClick {
                                    DatePickerDialog(
                                        context,
                                        { _, year, month, dayOfMonth ->
                                            selectedDateIso = LocalDate.of(year, month + 1, dayOfMonth).toString()
                                        },
                                        selectedDate.year,
                                        selectedDate.monthValue - 1,
                                        selectedDate.dayOfMonth
                                    ).show()
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Rounded.CalendarMonth,
                                    contentDescription = "Pick any date",
                                    tint = Palette.TextPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = Palette.Ink,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .bounceClick { onOpenAddSheetForDate(selectedDateIso) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Add, contentDescription = "Schedule task", tint = Palette.OnWhitePill)
                            }
                        }
                    }
                }
            }
        }

        item(key = "week_strip") {
            PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 60) {
                LazyRow(
                state = stripState,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(stripDays, key = { it.toString() }) { day ->
                    val iso = day.toString()
                    val selected = iso == selectedDateIso
                    val dayIsToday = day == today
                    val hasScheduled = state.allTasks.any { !it.isDaily && it.scheduledDateIso == iso }
                    val hasHistory = state.historyByDate.containsKey(iso)

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = if (selected) Palette.Ink else Palette.SurfaceDark,
                        border = when {
                            selected -> null
                            dayIsToday -> BorderStroke(1.dp, accent)
                            else -> BorderStroke(1.dp, Palette.BorderHairline)
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(22.dp))
                            .bounceClick { selectedDateIso = iso }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = day.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(3),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (selected) Palette.OnWhitePill.copy(alpha = 0.7f) else Palette.TextMuted
                            )
                            Text(
                                text = day.dayOfMonth.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Palette.OnWhitePill else Palette.TextPrimary
                            )
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .background(
                                        color = when {
                                            hasScheduled -> accent
                                            hasHistory && !selected -> Palette.TextMuted
                                            else -> Color.Transparent
                                        },
                                        shape = CircleShape
                                    )
                            )
                        }
                    }
                }
            }
            }
        }

        if (state.settings.homeLayoutStyle != HomeLayoutStyle.CLASSIC_HERO) {
            item(key = "ff_schedule_deck") {
                val schedTotal = dayTasks.size
                val schedDone = dayTasks.count { it.isDone }
                val schedLeft = (schedTotal - schedDone).coerceAtLeast(0)
                val schedPct = if (schedTotal > 0) (schedDone * 100) / schedTotal else 0
                val rankStyle = state.settings.homeLayoutStyle
                val borderW = if (rankStyle == HomeLayoutStyle.TIMELINE_BOARD) 1.5.dp else 1.dp
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Palette.SurfaceDark,
                    border = BorderStroke(borderW, accent.copy(alpha = if (rankStyle == HomeLayoutStyle.TIMELINE_BOARD) 0.55f else 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val rankTitle = when (rankStyle) {
                            HomeLayoutStyle.TIMELINE_BOARD -> "S-RANK SCHEDULE DECK"
                            HomeLayoutStyle.SPOTLIGHT_FOCUS -> "A-RANK QUANTUM SCHEDULE"
                            HomeLayoutStyle.COMPACT_CHECKLIST -> "B-RANK CYBER SCHEDULE"
                            HomeLayoutStyle.BENTO_GRID -> "C-RANK NEON • $schedPct%"
                            else -> ""
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = rankTitle,
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                                color = accent
                            )
                            if (rankStyle != HomeLayoutStyle.BENTO_GRID) {
                                Text("$schedPct%", style = MaterialTheme.typography.titleMedium, color = accent)
                            }
                        }
                        when (rankStyle) {
                            HomeLayoutStyle.TIMELINE_BOARD -> {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    BentoMetricTile("$schedTotal", "Total", Palette.TextPrimary, Palette.SurfaceElevated, Modifier.weight(1f))
                                    BentoMetricTile("$schedDone", "Done", accent, accent.accentSoftBg(), Modifier.weight(1f))
                                    BentoMetricTile("$schedLeft", "Pending", Palette.HighText, Palette.HighBg, Modifier.weight(1f))
                                }
                            }
                            HomeLayoutStyle.SPOTLIGHT_FOCUS -> {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    BentoMetricTile("$schedDone", "Done", accent, accent.accentSoftBg(), Modifier.weight(1f))
                                    BentoMetricTile("$schedLeft", "Pending", Palette.TextPrimary, Palette.SurfaceElevated, Modifier.weight(1f))
                                }
                            }
                            HomeLayoutStyle.COMPACT_CHECKLIST -> {
                                Box(modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(Palette.SurfaceElevated)) {
                                    Box(modifier = Modifier.fillMaxWidth((schedPct / 100f).coerceIn(0f, 1f)).height(6.dp).clip(RoundedCornerShape(3.dp)).background(accent))
                                }
                            }
                            else -> Unit
                        }
                    }
                }
            }
        }

        item(key = "date_label") {
            PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 105) {
                Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    Text(
                        text = when {
                            isPast -> "${TaskItem.formatShortDate(selectedDateIso)} History"
                            isFuture -> "Planned for ${TaskItem.formatShortDate(selectedDateIso)}"
                            else -> "Today's Timeline"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = Palette.TextOnDark
                    )
                }
                if (!isToday) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = accent.accentSoftBg(),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .bounceClick { selectedDateIso = todayIso }
                    ) {
                        Text(
                            text = "Back to Today",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
            }
        }

        if (isPast && daySnapshot != null) {
            item(key = "past_summary") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Palette.SurfaceDark,
                    border = BorderStroke(1.dp, Palette.BorderHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${daySnapshot.completionPercent}% completed",
                                style = MaterialTheme.typography.titleMedium,
                                color = accent
                            )
                            Text(
                                text = "${daySnapshot.completedCount}/${daySnapshot.totalCount} total  •  ${daySnapshot.dailyDoneCount}/${daySnapshot.dailyTotalCount} daily",
                                style = MaterialTheme.typography.bodySmall,
                                color = Palette.TextSecondary
                            )
                        }
                        Text(
                            text = "${daySnapshot.focusMinutes}m focus",
                            style = MaterialTheme.typography.labelLarge,
                            color = Palette.TextPrimary
                        )
                    }
                }
            }
        }

        if (dayTasks.isEmpty()) {
            item(key = "empty_sched") {
                EmptyStateCard(
                    title = when {
                        isPast -> "No Tasks Recorded"
                        isFuture -> "Nothing Scheduled Yet"
                        else -> "No Scheduled Tasks"
                    },
                    subtitle = when {
                        isPast -> "Past days log automatically as you complete tasks."
                        isFuture -> "Tap + to schedule a task for ${TaskItem.formatShortDate(selectedDateIso)}."
                        else -> "Add a Time Slot (like 4:00–5:00 PM) or a flexible duration task."
                    }
                )
            }
        } else {
            items(dayTasks, key = { "sched_${selectedDateIso}_${it.id}" }) { task ->
                TimelineTaskRow(
                    task = task,
                    nowMillis = nowMillis,
                    isFuture = isFuture,
                    onToggle = { if (!isFuture) onToggleTask(task.id) },
                    onToggleTimer = { if (isToday) onToggleTimer(task) }
                )
            }
        }
    }
}

@Composable
private fun TodayProgressHeroCard(
    state: TaskUiState,
    focusDaily: Boolean = false,
    isActive: Boolean = true,
    visitKey: Int = 0
) {
    val accent = LocalAccentColor.current
    var cardTapKey by remember { mutableIntStateOf(0) }
    val totalAll = state.remainingCount + state.completedCount
    val targetRatio = if (focusDaily && state.dailyTotalCount > 0) {
        state.dailyDoneCount.toFloat() / state.dailyTotalCount.toFloat()
    } else if (totalAll > 0) {
        state.completedCount.toFloat() / totalAll.toFloat()
    } else {
        0f
    }
    val animatedRatio = rememberSpeedometerFraction(
        actualFraction = targetRatio,
        triggerKey = visitKey,
        isActive = isActive
    )
    val pct = (animatedRatio * 100f).toInt().coerceIn(0, 100)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Palette.heroRadiusDp.dp))
            .background(Palette.HeroBrush)
            .border(
                width = if (Palette.useAccentCardBorder) 1.5.dp else Palette.cardBorderDp.dp,
                color = if (Palette.useAccentCardBorder) accent.copy(alpha = 0.5f) else Palette.BorderHairline,
                shape = RoundedCornerShape(Palette.heroRadiusDp.dp)
            )
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (focusDaily) "Daily Progress" else "Today's Progress",
                    style = MaterialTheme.typography.labelLarge,
                    color = Palette.TextOnDark
                )

                Box(
                    modifier = Modifier.size(106.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 13.dp.toPx()
                        drawArc(
                            color = Palette.LimeTrack,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth)
                        )
                        drawArc(
                            color = accent,
                            startAngle = -90f,
                            sweepAngle = animatedRatio * 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = Palette.SurfaceElevated,
                        modifier = Modifier.size(62.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Palette.TextPrimary
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroStatRow(count = totalAll.toString(), label = "Total Tasks", accent = accent)
                HeroStatRow(count = "${state.dailyDoneCount}/${state.dailyTotalCount}", label = "Daily Compulsory", accent = accent)
                HeroStatRow(count = state.completedCount.toString(), label = "Completed", accent = accent)
                HeroStatRow(count = state.remainingCount.toString(), label = "Pending Tasks", accent = accent)
            }
        }
    }
}

@Composable
private fun HeroStatRow(count: String, label: String, accent: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(accent.accentSoftBg(), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Check,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(14.dp)
            )
        }
        Column {
            Text(
                text = count,
                style = MaterialTheme.typography.labelLarge,
                color = Palette.TextOnDark
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = Palette.TextMutedOnDark
            )
        }
    }
}

@Composable
private fun ModernTaskCard(
    task: TaskItem,
    density: LayoutDensity = LayoutDensity.ADVANCED,
    nowMillis: Long,
    onToggle: () -> Unit,
    onToggleTimer: () -> Unit,
    onToggleDaily: () -> Unit,
    onDelete: () -> Unit
) {
    val accent = LocalAccentColor.current
    val isMinimal = density == LayoutDensity.MINIMAL
    val isAdvanced = density == LayoutDensity.ADVANCED
    val (pBg, pStroke, pText) = when (task.priority) {
        TaskPriority.HIGH -> Triple(Palette.HighBg, Palette.HighStroke, Palette.HighText)
        TaskPriority.MEDIUM -> Triple(Palette.MediumBg, Palette.MediumStroke, Palette.MediumText)
        TaskPriority.LOW -> Triple(accent.accentSoftBg(), accent, accent)
    }

    val elapsed = task.currentElapsedMillis(nowMillis)
    val isOvertime = task.isOvertime(nowMillis)
    val targetMin = task.effectiveTargetMinutes
    val windowStatus = task.windowStatus()
    val windowLabel = TaskItem.formatWindow(task.windowStartMinutes, task.windowEndMinutes)
    val isLocked = windowStatus == TaskWindowStatus.LATE_LOCKED && !task.isDone

    val checkBg by animateColorAsState(
        targetValue = if (task.isDone) accent else Palette.SurfaceSoft,
        animationSpec = tween(160),
        label = "check_bg"
    )

    val cardShape = RoundedCornerShape(Palette.cardRadiusDp.dp)
    val checkShape = if (Palette.squareCheckboxes) RoundedCornerShape(7.dp) else CircleShape
    val borderStroke = when {
        task.isTimerRunning && isOvertime -> BorderStroke(1.5.dp, Palette.MediumStroke)
        task.isTimerRunning -> BorderStroke(1.5.dp, accent)
        isLocked -> BorderStroke(1.5.dp, Palette.HighStroke)
        Palette.cardBorderDp <= 0f -> null
        Palette.useAccentCardBorder -> BorderStroke(Palette.cardBorderDp.dp, accent.copy(alpha = 0.42f))
        else -> BorderStroke(Palette.cardBorderDp.dp, Palette.BorderHairline)
    }

    Surface(
        shape = cardShape,
        color = Palette.SurfaceDark,
        border = borderStroke,
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .bounceClick { onToggle() }
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            if (Palette.accentLeftStripe) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(if (isMinimal) 52.dp else 94.dp)
                        .background(if (task.isDone) accent else pStroke)
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(if (isMinimal) 13.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(if (isMinimal) 6.dp else 10.dp)
            ) {
            if (!isMinimal) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(shape = RoundedCornerShape(16.dp), color = pBg) {
                            Text(
                                text = "●  ${task.priority.label} Priority",
                                style = MaterialTheme.typography.labelSmall,
                                color = pText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        if (task.isDaily && isAdvanced) {
                            Surface(shape = RoundedCornerShape(16.dp), color = accent.accentSoftBg()) {
                                Text(
                                    text = "DAILY",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(checkShape)
                            .background(checkBg)
                            .border(
                                width = 1.5.dp,
                                color = if (task.isDone) accent else pStroke,
                                shape = checkShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (task.isDone) {
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = "Done",
                                tint = accent.onAccentColor(),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium,
                        textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
                        color = if (task.isDone) Palette.TextMuted else Palette.TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!isMinimal && task.note.isNotBlank()) {
                        Text(
                            text = task.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = Palette.TextSecondary,
                            maxLines = if (isAdvanced) 2 else 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (!task.missedReason.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Palette.HighBg,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Text(
                                text = "Missed reason: ${task.missedReason}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Palette.HighText,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
                if (isMinimal) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(checkShape)
                            .background(checkBg)
                            .border(
                                width = 1.5.dp,
                                color = if (task.isDone) accent else pStroke,
                                shape = checkShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (task.isDone) {
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = "Done",
                                tint = accent.onAccentColor(),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }

            if (!isMinimal && task.hasTimerFeature && !task.isDone) {
                val targetMillis = (targetMin ?: 0) * 60_000L
                val overtimeMillis = if (isOvertime) elapsed - targetMillis else 0L
                val rawRatio = if (targetMillis > 0) (elapsed.toFloat() / targetMillis.toFloat()).coerceIn(0f, 1f) else 0f
                val animRatio by animateFloatAsState(
                    targetValue = rawRatio,
                    animationSpec = tween(300),
                    label = "task_timer_bar"
                )
                val timerBtnBg by animateColorAsState(
                    targetValue = when {
                        isLocked -> Palette.HighBg
                        task.isTimerRunning -> accent
                        else -> Palette.Ink
                    },
                    animationSpec = tween(160),
                    label = "timer_btn_bg"
                )
                val timerTextColor = when {
                    isLocked -> Palette.HighText
                    task.isTimerRunning -> accent.onAccentColor()
                    else -> Palette.OnWhitePill
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Palette.SurfaceSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when {
                                        isLocked -> "Missed start window"
                                        isOvertime -> "${TaskItem.formatDuration(elapsed)} • OT +${TaskItem.formatDuration(overtimeMillis)}"
                                        targetMin != null -> "${TaskItem.formatDuration(elapsed)} / ${targetMin}m"
                                        else -> TaskItem.formatDuration(elapsed)
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = when {
                                        isLocked -> Palette.HighText
                                        isOvertime -> Palette.MediumText
                                        task.isTimerRunning -> accent
                                        else -> Palette.TextPrimary
                                    }
                                )
                                Text(
                                    text = when {
                                        isLocked -> "No late start allowed"
                                        windowStatus == TaskWindowStatus.ON_TIME_GRACE -> "Start now • 5m grace active"
                                        task.isTimerRunning && isOvertime -> "Goal reached — overtime running"
                                        task.isTimerRunning -> "In progress…"
                                        elapsed > 0L -> "Paused • resume anytime"
                                        else -> "Ready • overtime allowed"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Palette.TextSecondary
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = timerBtnBg,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .bounceClick { onToggleTimer() }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = when {
                                            isLocked -> Icons.Rounded.Lock
                                            task.isTimerRunning -> Icons.Rounded.Pause
                                            else -> Icons.Rounded.PlayArrow
                                        },
                                        contentDescription = null,
                                        tint = timerTextColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = when {
                                            isLocked -> "Locked"
                                            task.isTimerRunning -> "Pause"
                                            elapsed > 0L -> "Resume"
                                            else -> "Start"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = timerTextColor
                                    )
                                }
                            }
                        }

                        if (targetMillis > 0 && !isLocked) {
                            LinearProgressIndicator(
                                progress = { animRatio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = if (isOvertime) Palette.MediumStroke else accent,
                                trackColor = Palette.BorderHairline
                            )
                        }
                    }
                }
            }

            if (isAdvanced) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (windowLabel != null) Icons.Rounded.Schedule else Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = Palette.TextSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = windowLabel ?: targetMin?.let { "$it min • flexible" } ?: if (task.isDaily) "Daily task" else "Anytime",
                            style = MaterialTheme.typography.bodySmall,
                            color = Palette.TextSecondary
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .bounceClick { onToggleDaily() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Repeat,
                                contentDescription = "Toggle daily repeat",
                                tint = if (task.isDaily) accent else Palette.TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .bounceClick { onDelete() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete",
                                tint = Palette.TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun TimelineTaskRow(
    task: TaskItem,
    nowMillis: Long,
    isFuture: Boolean = false,
    onToggle: () -> Unit,
    onToggleTimer: () -> Unit
) {
    val accent = LocalAccentColor.current
    val timeLabel = task.windowStartMinutes?.let { TaskItem.formatMinutesOfDay(it) } ?: "Any"
    val isLocked = !isFuture && task.windowStatus() == TaskWindowStatus.LATE_LOCKED && !task.isDone
    val showDone = if (isFuture && task.isDaily) false else task.isDone

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier.width(56.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = timeLabel.replace(" ", "\n"),
                style = MaterialTheme.typography.labelSmall,
                color = Palette.TextOnDark
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(42.dp)
                    .background(Palette.BorderHairline)
            )
        }

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Palette.SurfaceDark,
            border = BorderStroke(1.dp, Palette.BorderHairline),
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(22.dp))
                .bounceClick { onToggle() }
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (showDone) Palette.TextMuted else Palette.TextPrimary,
                    textDecoration = if (showDone) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    text = TaskItem.formatWindow(task.windowStartMinutes, task.windowEndMinutes)
                        ?: task.effectiveTargetMinutes?.let { "$it min flexible" }
                        ?: if (task.isDaily) "Daily compulsory" else "Scheduled task",
                    style = MaterialTheme.typography.bodySmall,
                    color = Palette.TextSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (task.isDaily) {
                        Surface(shape = RoundedCornerShape(14.dp), color = accent.accentSoftBg()) {
                            Text(
                                text = "DAILY",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    if (task.hasTimerFeature && !showDone && !isFuture) {
                        val btnBg = when {
                            isLocked -> Palette.HighBg
                            task.isTimerRunning -> accent
                            else -> Palette.Ink
                        }
                        val btnInk = when {
                            isLocked -> Palette.HighText
                            task.isTimerRunning -> accent.onAccentColor()
                            else -> Palette.OnWhitePill
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = btnBg,
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .bounceClick { onToggleTimer() }
                        ) {
                            Text(
                                text = when {
                                    isLocked -> "Locked"
                                    task.isTimerRunning -> "Running • ${TaskItem.formatDuration(task.currentElapsedMillis(nowMillis))}"
                                    else -> "Start"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = btnInk,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyStateCard(title: String, subtitle: String) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Palette.SurfaceDark,
        border = BorderStroke(1.dp, Palette.BorderHairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = Palette.TextSecondary)
        }
    }
}

@Composable
private fun BentoMetricTile(
    value: String,
    label: String,
    valueColor: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bg,
        border = BorderStroke(1.dp, Palette.BorderHairline),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = valueColor)
            Text(label, style = MaterialTheme.typography.bodySmall, color = Palette.TextSecondary)
        }
    }
}

@Composable
private fun FloatingBottomNavBar(
    tabs: List<AppTab>,
    navStyle: NavBarStyle,
    labelMode: NavLabelMode,
    iconPack: NavIconPack,
    activeIndex: Int,
    pageOffsetFraction: Float,
    onQuickAdd: () -> Unit,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalAccentColor.current

    when (navStyle) {
        // UNIQUE 2: ORBIT BUBBLES — separate floating circular icons; active expands into pill!
        NavBarStyle.ORBIT_BUBBLES -> {
            Row(
                modifier = modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEachIndexed { idx, tab ->
                    val selected = idx == activeIndex
                    val bg by animateColorAsState(if (selected) accent else Color(0xFF16161B), tween(200), label = "orbit_bg")
                    val fg by animateColorAsState(if (selected) accent.onAccentColor() else Palette.TextSecondary, tween(180), label = "orbit_fg")
                    Surface(
                        shape = CircleShape,
                        color = bg,
                        border = BorderStroke(1.dp, if (selected) accent else Palette.BorderHairline),
                        modifier = Modifier
                            .height(50.dp)
                            .clip(CircleShape)
                            .bounceClick { onTabSelected(idx) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = if (selected) 18.dp else 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AnimatedNavIcon(tab = tab, pack = iconPack, selected = selected, tint = fg, sizeDp = 20.dp)
                            if (selected && labelMode != NavLabelMode.ICONS_ONLY) {
                                Text(tab.label, style = MaterialTheme.typography.labelLarge, color = fg, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // UNIQUE 3: SPLIT ACTION + — floating bar split cleanly around raised center + button!
        NavBarStyle.CENTER_FAB_NOTCH -> {
            val mid = (tabs.size + 1) / 2
            val leftTabs = tabs.take(mid)
            val rightTabs = tabs.drop(mid)
            Row(
                modifier = modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = Color(0xFF16161B),
                    border = BorderStroke(1.dp, Palette.BorderHairline),
                    modifier = Modifier.weight(1f).height(58.dp)
                ) {
                    Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                        leftTabs.forEachIndexed { localIdx, tab ->
                            val selected = localIdx == activeIndex
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(28.dp))
                                    .bounceClick { onTabSelected(localIdx) },
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedNavIcon(tab = tab, pack = iconPack, selected = selected, tint = if (selected) accent else Palette.TextSecondary, sizeDp = if (selected) 23.dp else 20.dp)
                            }
                        }
                    }
                }

                // Raised glowing center quick-add button!
                Surface(
                    shape = CircleShape,
                    color = accent,
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .bounceClick { onQuickAdd() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add", tint = accent.onAccentColor(), modifier = Modifier.size(28.dp))
                    }
                }

                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = Color(0xFF16161B),
                    border = BorderStroke(1.dp, Palette.BorderHairline),
                    modifier = Modifier.weight(1f).height(58.dp)
                ) {
                    Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                        rightTabs.forEachIndexed { offsetIdx, tab ->
                            val idx = mid + offsetIdx
                            val selected = idx == activeIndex
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(28.dp))
                                    .bounceClick { onTabSelected(idx) },
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedNavIcon(tab = tab, pack = iconPack, selected = selected, tint = if (selected) accent else Palette.TextSecondary, sizeDp = if (selected) 23.dp else 20.dp)
                            }
                        }
                    }
                }
            }
        }

        // UNIQUE 4: NEON BEAM — sleek borderless strip with glowing light cone rising from bottom!
        NavBarStyle.NEON_UNDERGLOW -> {
            Surface(
                modifier = modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = Color(0xE60C0C10)
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .padding(horizontal = 6.dp)
                ) {
                    val tabCount = tabs.size.coerceAtLeast(1)
                    val slotWidth = maxWidth / tabCount
                    val xOff = (slotWidth * (activeIndex + pageOffsetFraction)).coerceIn(0.dp, slotWidth * (tabCount - 1))
                    // Upward soft glowing beam
                    Box(
                        modifier = Modifier
                            .offset(x = xOff + slotWidth * 0.1f)
                            .width(slotWidth * 0.8f)
                            .fillMaxHeight()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, accent.copy(alpha = 0.28f))
                                )
                            )
                    )
                    // Sharp glowing beam edge at bottom
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .offset(x = xOff + slotWidth * 0.22f)
                            .width(slotWidth * 0.56f)
                            .height(3.dp)
                            .background(accent, RoundedCornerShape(2.dp))
                    )
                    Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                        tabs.forEachIndexed { idx, tab ->
                            val selected = idx == activeIndex
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .bounceClick { onTabSelected(idx) },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                AnimatedNavIcon(tab = tab, pack = iconPack, selected = selected, tint = if (selected) accent else Palette.TextMuted, sizeDp = 21.dp)
                                if (labelMode == NavLabelMode.ICONS_AND_LABELS || (labelMode == NavLabelMode.ACTIVE_LABEL_ONLY && selected)) {
                                    Text(tab.label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = if (selected) accent else Palette.TextMuted, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        // UNIQUE 5: POP BADGE — active tab pops physically upward as an elevated glowing circle!
        NavBarStyle.MAGNETIC_CARD -> {
            Box(modifier = modifier.fillMaxWidth().height(72.dp), contentAlignment = Alignment.BottomCenter) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color(0xFF16161B),
                    border = BorderStroke(1.dp, Palette.BorderHairline),
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                        tabs.forEachIndexed { idx, tab ->
                            val selected = idx == activeIndex
                            val lift by animateFloatAsState(
                                targetValue = if (selected) -18f else 0f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                                label = "pop_lift"
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .bounceClick { onTabSelected(idx) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (!selected) {
                                    AnimatedNavIcon(tab = tab, pack = iconPack, selected = false, tint = Palette.TextSecondary, sizeDp = 21.dp)
                                } else {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Bottom,
                                        modifier = Modifier.fillMaxHeight().padding(bottom = 5.dp)
                                    ) {
                                        Text(tab.label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = accent, maxLines = 1)
                                    }
                                }
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .graphicsLayer { translationY = lift }
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(accent)
                                            .border(3.dp, Palette.BgBlack, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AnimatedNavIcon(tab = tab, pack = iconPack, selected = true, tint = accent.onAccentColor(), sizeDp = 21.dp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // DEFAULT 1: FLOATING PILL — the clean capsule the user loves!
        else -> {
            Surface(
                modifier = modifier.fillMaxWidth(),
                shape = RoundedCornerShape(36.dp),
                color = Color(0xFF16161B),
                border = BorderStroke(1.dp, Palette.BorderHairline)
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .height(if (labelMode == NavLabelMode.ICONS_ONLY) 46.dp else 54.dp)
                ) {
                    val tabCount = tabs.size.coerceAtLeast(1)
                    val slotWidth = maxWidth / tabCount
                    val indicatorOffset = (slotWidth * (activeIndex + pageOffsetFraction))
                        .coerceIn(0.dp, slotWidth * (tabCount - 1))

                    Box(
                        modifier = Modifier
                            .offset(x = indicatorOffset)
                            .width(slotWidth)
                            .fillMaxHeight()
                            .background(Palette.Ink, RoundedCornerShape(28.dp))
                    )

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        tabs.forEachIndexed { idx, tab ->
                            val selected = idx == activeIndex
                            val contentTint by animateColorAsState(
                                targetValue = if (selected) Palette.OnWhitePill else Palette.TextSecondary,
                                animationSpec = tween(140),
                                label = "nav_icon_tint"
                            )
                            val showLabel = labelMode == NavLabelMode.ICONS_AND_LABELS ||
                                (labelMode == NavLabelMode.ACTIVE_LABEL_ONLY && selected)

                            val iconScale by animateFloatAsState(
                                targetValue = if (selected) 1.18f else 1.0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "nav_icon_pop"
                            )

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(28.dp))
                                    .bounceClick { onTabSelected(idx) },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                AnimatedNavIcon(tab = tab, pack = iconPack, selected = selected, tint = contentTint, sizeDp = 20.dp)
                                if (showLabel) {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = contentTint,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
