package com.example.taskpulse.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.taskpulse.data.HomeLayoutStyle
import com.example.taskpulse.data.QuickNote
import com.example.taskpulse.ui.theme.LocalAccentColor
import com.example.taskpulse.ui.theme.Palette
import com.example.taskpulse.ui.theme.accentSoftBg
import com.example.taskpulse.ui.theme.onAccentColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotesTabContent(
    notes: List<QuickNote>,
    layoutStyle: HomeLayoutStyle = HomeLayoutStyle.CLASSIC_HERO,
    isActive: Boolean = true,
    visitKey: Int = 0,
    onSaveNote: (id: String?, title: String, body: String, category: String) -> Unit,
    onTogglePin: (String) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    val accent = LocalAccentColor.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var editingNote by remember { mutableStateOf<QuickNote?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    val filtered = remember(notes, searchQuery, selectedCategory) {
        notes
            .filter { selectedCategory == "All" || it.category == selectedCategory }
            .filter {
                searchQuery.isBlank() ||
                    it.title.contains(searchQuery, ignoreCase = true) ||
                    it.body.contains(searchQuery, ignoreCase = true)
            }
            .sortedWith(compareByDescending<QuickNote> { it.isPinned }.thenByDescending { it.updatedAtMillis })
    }
    val pinnedCount = notes.count { it.isPinned }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        item(key = "notes_hdr") {
            PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Notes",
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 30.sp, lineHeight = 35.sp),
                            color = Palette.TextOnDark
                        )
                        Text(
                            text = "${notes.size} saved  •  $pinnedCount pinned",
                            style = MaterialTheme.typography.bodySmall,
                            color = Palette.TextMutedOnDark
                        )
                    }
                }
            }
        }

        if (layoutStyle == HomeLayoutStyle.TIMELINE_BOARD) {
            item(key = "notes_srank_deck") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Palette.SurfaceDark,
                    border = BorderStroke(1.5.dp, accent.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(shape = RoundedCornerShape(12.dp), color = Palette.SurfaceElevated, modifier = Modifier.weight(1f)) {
                            Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${notes.size}", style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary)
                                Text("Total", style = MaterialTheme.typography.labelSmall, color = Palette.TextSecondary)
                            }
                        }
                        Surface(shape = RoundedCornerShape(12.dp), color = accent.accentSoftBg(), modifier = Modifier.weight(1f)) {
                            Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$pinnedCount", style = MaterialTheme.typography.titleMedium, color = accent)
                                Text("Pinned", style = MaterialTheme.typography.labelSmall, color = accent)
                            }
                        }
                        Surface(shape = RoundedCornerShape(12.dp), color = Palette.SurfaceElevated, modifier = Modifier.weight(1f)) {
                            Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${notes.map { it.category }.distinct().size}", style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary)
                                Text("Folders", style = MaterialTheme.typography.labelSmall, color = Palette.TextSecondary)
                            }
                        }
                    }
                }
            }
        }

        item(key = "notes_search") {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search notes...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Palette.TextMuted) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    unfocusedBorderColor = Palette.BorderHairline,
                    focusedTextColor = Palette.TextPrimary,
                    unfocusedTextColor = Palette.TextPrimary,
                    cursorColor = accent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item(key = "notes_cats") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (listOf("All") + QuickNote.CATEGORIES).forEach { cat ->
                    val selected = cat == selectedCategory
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) accent else Palette.SurfaceDark,
                        border = BorderStroke(1.dp, if (selected) accent else Palette.BorderHairline),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .bounceClick { selectedCategory = cat }
                    ) {
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) accent.onAccentColor() else Palette.TextSecondary,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item(key = "notes_empty") {
                Surface(
                    shape = RoundedCornerShape(Palette.cardRadiusDp.dp),
                    color = Palette.SurfaceDark,
                    border = if (Palette.cardBorderDp > 0f) BorderStroke(Palette.cardBorderDp.dp, Palette.BorderHairline) else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.StickyNote2, contentDescription = null, tint = accent, modifier = Modifier.size(30.dp))
                        Text("No Notes Yet", style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary)
                        Text(
                            text = "Tap + to jot down quick ideas, reflections, or reminders.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Palette.TextSecondary
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { note ->
                val dateFmt = remember { SimpleDateFormat("d MMM • h:mm a", Locale.getDefault()) }
                Surface(
                    shape = RoundedCornerShape(Palette.cardRadiusDp.dp),
                    color = Palette.SurfaceDark,
                    border = if (note.isPinned) BorderStroke(1.5.dp, accent.copy(alpha = 0.55f))
                    else if (Palette.cardBorderDp > 0f) BorderStroke(Palette.cardBorderDp.dp, Palette.BorderHairline)
                    else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Palette.cardRadiusDp.dp))
                        .clickable {
                            editingNote = note
                            showEditor = true
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(shape = RoundedCornerShape(8.dp), color = accent.accentSoftBg()) {
                                    Text(
                                        text = note.category,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = accent,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = dateFmt.format(Date(note.updatedAtMillis)),
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                    color = Palette.TextMuted
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .bounceClick { onTogglePin(note.id) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.PushPin,
                                        contentDescription = "Pin",
                                        tint = if (note.isPinned) accent else Palette.TextMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .bounceClick { onDeleteNote(note.id) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete",
                                        tint = Palette.TextMuted,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = note.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Palette.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (note.body.isNotBlank()) {
                            Text(
                                text = note.body,
                                style = MaterialTheme.typography.bodySmall,
                                color = Palette.TextSecondary,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

        // Floating bottom-right + FAB right above the nav bar
        Surface(
            shape = CircleShape,
            color = accent,
            shadowElevation = 6.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 96.dp)
                .size(56.dp)
                .clip(CircleShape)
                .bounceClick {
                    editingNote = null
                    showEditor = true
                }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Add, contentDescription = "New note", tint = accent.onAccentColor(), modifier = Modifier.size(28.dp))
            }
        }
    }

    if (showEditor) {
        NoteEditorDialog(
            initial = editingNote,
            onDismiss = { showEditor = false },
            onSave = { title, body, cat ->
                onSaveNote(editingNote?.id, title, body, cat)
                showEditor = false
            }
        )
    }
}

@Composable
private fun NoteEditorDialog(
    initial: QuickNote?,
    onDismiss: () -> Unit,
    onSave: (title: String, body: String, category: String) -> Unit
) {
    val accent = LocalAccentColor.current
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var body by remember { mutableStateOf(initial?.body ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Personal") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Palette.BgBlack)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Back", color = Palette.TextSecondary, style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = if (initial == null) "New Note" else "Edit Note",
                        style = MaterialTheme.typography.titleMedium,
                        color = Palette.TextPrimary
                    )
                    Button(
                        onClick = { onSave(title.trim().ifBlank { "Untitled Note" }, body.trim(), category) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = accent.onAccentColor())
                    ) {
                        Text("Save", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickNote.CATEGORIES.forEach { cat ->
                        val sel = cat == category
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (sel) accent else Palette.SurfaceDark,
                            border = BorderStroke(1.dp, if (sel) accent else Palette.BorderHairline),
                            modifier = Modifier.clip(RoundedCornerShape(12.dp)).bounceClick { category = cat }
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (sel) accent.onAccentColor() else Palette.TextSecondary,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("Note title...") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleLarge.copy(color = Palette.TextPrimary),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accent,
                        unfocusedBorderColor = Palette.BorderHairline,
                        focusedTextColor = Palette.TextPrimary,
                        unfocusedTextColor = Palette.TextPrimary,
                        cursorColor = accent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    placeholder = { Text("Write as much as you want — ideas, journals, plans, reflections...") },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = Palette.TextPrimary, lineHeight = 26.sp),
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accent,
                        unfocusedBorderColor = Palette.BorderHairline,
                        focusedTextColor = Palette.TextPrimary,
                        unfocusedTextColor = Palette.TextPrimary,
                        cursorColor = accent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
