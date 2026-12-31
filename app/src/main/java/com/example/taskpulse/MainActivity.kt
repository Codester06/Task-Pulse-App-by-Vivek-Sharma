package com.example.taskpulse

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskpulse.ui.AddTaskSheet
import com.example.taskpulse.ui.SettingsDialog
import com.example.taskpulse.ui.TaskFilter
import com.example.taskpulse.ui.TaskListScreen
import com.example.taskpulse.ui.TaskViewModel
import com.example.taskpulse.ui.MandatoryMissedReasonDialog
import com.example.taskpulse.ui.WelcomeNameDialog
import androidx.compose.ui.graphics.Color
import com.example.taskpulse.ui.theme.TaskPulseTheme

class MainActivity : ComponentActivity() {

    private val viewModel: TaskViewModel by viewModels()

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Permission result handled gracefully by ReminderScheduler */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(0x00000000),
            navigationBarStyle = SystemBarStyle.dark(0xFF040508.toInt())
        )

        val openAddOnLaunch = intent?.getBooleanExtra(EXTRA_OPEN_ADD, false) == true
        requestNotificationPermissionIfNeeded()
        val initialSettings = com.example.taskpulse.data.TaskRepository.get(this).getSettings()
        com.example.taskpulse.reminder.ReminderScheduler.scheduleDailyCheck(
            context = this,
            enabled = initialSettings.dailyReminderEnabled,
            intervalMinutes = initialSettings.dailyReminderIntervalMinutes,
            ringtoneUri = initialSettings.reminderRingtoneUri
        )
        runCatching { com.example.taskpulse.reminder.ReminderReceiver.updatePermanentSilent(this) }

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val snackbarHostState = remember { SnackbarHostState() }
            var showAddSheet by rememberSaveable { mutableStateOf(openAddOnLaunch) }
            var showStyleSheet by rememberSaveable { mutableStateOf(false) }
            var addSheetDateIso by rememberSaveable { mutableStateOf(java.time.LocalDate.now().toString()) }

            LaunchedEffect(Unit) {
                viewModel.messages.collect { message ->
                    snackbarHostState.showSnackbar(message)
                }
            }

            TaskPulseTheme(
                fontStyle = state.fontStyle,
                accentColor = Color(state.accentArgb.toInt()),
                layoutPreset = state.settings.layoutPreset
            ) {
                if (state.settings.userName.isBlank()) {
                    WelcomeNameDialog(
                        logoStyle = state.settings.appLogoStyle,
                        onSubmit = { enteredName, enteredFlex ->
                            viewModel.updateSettings { it.copy(userName = enteredName, flexName = enteredFlex) }
                        }
                    )
                } else {
                    val todayIso = java.time.LocalDate.now().toString()
                    val missedTask = state.allTasks.firstOrNull { task ->
                        !task.isDone &&
                            !task.isDaily &&
                            task.scheduledDateIso != null &&
                            task.scheduledDateIso < todayIso &&
                            task.missedReason.isNullOrBlank()
                    }
                    if (missedTask != null) {
                        MandatoryMissedReasonDialog(
                            task = missedTask,
                            onSaveReason = { reason ->
                                viewModel.setTaskMissedReason(missedTask.id, reason)
                            }
                        )
                    }
                }

                TaskListScreen(
                    state = state,
                    snackbarHostState = snackbarHostState,
                    onFilterSelected = viewModel::setFilter,
                    onStatsRangeSelected = viewModel::setStatsRange,
                    onToggleTask = viewModel::toggleTask,
                    onToggleTimer = viewModel::toggleTimer,
                    onToggleDaily = viewModel::toggleDailyRepeat,
                    onDeleteTask = viewModel::deleteTask,
                    onClearCompleted = viewModel::clearCompletedOneTime,
                    onOpenAddSheet = { dateIso ->
                        addSheetDateIso = dateIso ?: java.time.LocalDate.now().toString()
                        showAddSheet = true
                    },
                    onOpenStyleSheet = { showStyleSheet = true },
                    onUpdateSettings = viewModel::updateSettings,
                    onAddBook = viewModel::addBook,
                    onUpdateBookPages = viewModel::updateBookPages,
                    onToggleBookTimer = viewModel::toggleBookTimer,
                    onDeleteBook = viewModel::deleteBook,
                    onLogOnWork = viewModel::logOnWork,
                    onLogOffWork = viewModel::logOffWork,
                    onDeleteWorkSession = viewModel::deleteWorkSession,
                    onSaveNote = viewModel::saveNote,
                    onTogglePinNote = viewModel::togglePinNote,
                    onDeleteNote = viewModel::deleteNote
                )

                if (showAddSheet) {
                    AddTaskSheet(
                        defaultDaily = state.filter == TaskFilter.DAILY,
                        defaultDateIso = addSheetDateIso,
                        onDismiss = { showAddSheet = false },
                        onAdd = { title, note, priority, dueAtMillis, isDaily, dateIso, targetMin, startMin, endMin ->
                            if (dueAtMillis != null) requestNotificationPermissionIfNeeded()
                            viewModel.addTask(
                                title = title,
                                note = note,
                                priority = priority,
                                dueAtMillis = dueAtMillis,
                                isDaily = isDaily,
                                scheduledDateIso = dateIso,
                                targetDurationMinutes = targetMin,
                                windowStartMinutes = startMin,
                                windowEndMinutes = endMin
                            )
                            showAddSheet = false
                        }
                    )
                }

                if (showStyleSheet) {
                    SettingsDialog(
                        settings = state.settings,
                        currentStyle = state.fontStyle,
                        currentAccentArgb = state.accentArgb,
                        onUpdateSettings = viewModel::updateSettings,
                        onSelectFont = { viewModel.setFontStyle(it) },
                        onSelectAccent = { viewModel.setAccentArgb(it) },
                        onExportBackup = { viewModel.exportBackupJson() },
                        onImportBackup = { viewModel.importBackupJson(it) },
                        onClearAllData = { viewModel.clearAllData() },
                        onDismiss = { showStyleSheet = false }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshDailyReset()
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    companion object {
        const val EXTRA_OPEN_ADD = "extra_open_add"
    }
}
