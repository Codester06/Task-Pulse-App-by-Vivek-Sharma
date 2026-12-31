package com.example.taskpulse.ui

import android.graphics.Bitmap
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.taskpulse.data.BookItem
import com.example.taskpulse.data.BookSearchSuggestion
import com.example.taskpulse.data.HomeLayoutStyle
import com.example.taskpulse.data.OpenLibraryHelper
import com.example.taskpulse.ui.theme.LocalAccentColor
import com.example.taskpulse.ui.theme.Palette
import com.example.taskpulse.ui.theme.accentSoftBg
import com.example.taskpulse.ui.theme.onAccentColor
import kotlinx.coroutines.delay

private val READABLE_TYPES = listOf("Book", "Novel", "Manga", "Article", "Other")

@Composable
fun BooksTabContent(
    books: List<BookItem>,
    layoutStyle: HomeLayoutStyle = HomeLayoutStyle.CLASSIC_HERO,
    isActive: Boolean = true,
    visitKey: Int = 0,
    onAddBook: (
        title: String,
        author: String,
        itemType: String,
        coverUrl: String?,
        totalPages: Int,
        pagesRead: Int,
        dailyGoal: Int?
    ) -> Unit,
    onUpdatePages: (bookId: String, newPagesRead: Int) -> Unit,
    onToggleBookTimer: (bookId: String) -> Unit = {},
    onDeleteBook: (String) -> Unit
) {
    val accent = LocalAccentColor.current
    var showAddDialog by remember { mutableStateOf(false) }
    var editingBook by remember { mutableStateOf<BookItem?>(null) }
    var selectedBookId by remember { mutableStateOf<String?>(null) }
    var summaryTapKey by remember { mutableIntStateOf(0) }

    val totalPagesAll = books.sumOf { it.safeTotal }
    val totalReadAll = books.sumOf { it.safeRead }
    val overallPct = if (totalPagesAll > 0) ((totalReadAll * 100f) / totalPagesAll).toInt().coerceIn(0, 100) else 0
    val finishedCount = books.count { it.isFinished }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
        item(key = "library_header") {
            PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Library",
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 30.sp, lineHeight = 35.sp),
                            color = Palette.TextOnDark
                        )
                        Text(
                            text = "Books, novels, manga & more  •  $finishedCount finished",
                            style = MaterialTheme.typography.bodySmall,
                            color = Palette.TextMutedOnDark
                        )
                    }
                }
            }
        }

        // Overall Reading Progress Hero Card (speedometer sweep 0 -> 100% -> actual on open, tab switch, or tap!)
        item(key = "library_summary") {
            val actualFraction = if (totalPagesAll > 0) (totalReadAll.toFloat() / totalPagesAll.toFloat()).coerceIn(0f, 1f) else 0f
            val gaugeFraction = rememberSpeedometerFraction(
                actualFraction = actualFraction,
                triggerKey = Pair(visitKey, summaryTapKey),
                isActive = isActive
            )
            val displayPct = (gaugeFraction * 100f).toInt().coerceIn(0, 100)

            PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 60) {
                Surface(
                    shape = RoundedCornerShape(if (layoutStyle == HomeLayoutStyle.TIMELINE_BOARD) 24.dp else Palette.cardRadiusDp.dp),
                    color = Palette.SurfaceDark,
                    border = if (layoutStyle == HomeLayoutStyle.TIMELINE_BOARD) {
                        BorderStroke(1.5.dp, accent.copy(alpha = 0.55f))
                    } else if (Palette.cardBorderDp > 0f) {
                        BorderStroke(Palette.cardBorderDp.dp, Palette.BorderHairline)
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (layoutStyle) {
                        HomeLayoutStyle.TIMELINE_BOARD -> {
                            val pagesLeft = (totalPagesAll - totalReadAll).coerceAtLeast(0)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "S-RANK READING DECK",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                                    color = accent
                                )
                                Text("$displayPct%", style = MaterialTheme.typography.titleLarge, color = accent)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(shape = RoundedCornerShape(12.dp), color = Palette.SurfaceElevated, modifier = Modifier.weight(1f)) {
                                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("${books.size}", style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary)
                                        Text("Items", style = MaterialTheme.typography.labelSmall, color = Palette.TextSecondary)
                                    }
                                }
                                Surface(shape = RoundedCornerShape(12.dp), color = accent.accentSoftBg(), modifier = Modifier.weight(1f)) {
                                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("$totalReadAll", style = MaterialTheme.typography.titleMedium, color = accent)
                                        Text("Read", style = MaterialTheme.typography.labelSmall, color = accent)
                                    }
                                }
                                Surface(shape = RoundedCornerShape(12.dp), color = Palette.SurfaceElevated, modifier = Modifier.weight(1f)) {
                                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("$pagesLeft", style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary)
                                        Text("Left", style = MaterialTheme.typography.labelSmall, color = Palette.TextSecondary)
                                    }
                                }
                            }
                        }
                        HomeLayoutStyle.SPOTLIGHT_FOCUS -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "A-RANK QUANTUM READING",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                                    color = accent
                                )
                                Text("$displayPct%", style = MaterialTheme.typography.titleMedium, color = accent)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(shape = RoundedCornerShape(12.dp), color = accent.accentSoftBg(), modifier = Modifier.weight(1f)) {
                                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("$totalReadAll", style = MaterialTheme.typography.titleMedium, color = accent)
                                        Text("Pages Read", style = MaterialTheme.typography.labelSmall, color = accent)
                                    }
                                }
                                Surface(shape = RoundedCornerShape(12.dp), color = Palette.SurfaceElevated, modifier = Modifier.weight(1f)) {
                                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("${books.size}", style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary)
                                        Text("Titles", style = MaterialTheme.typography.labelSmall, color = Palette.TextSecondary)
                                    }
                                }
                            }
                        }
                        HomeLayoutStyle.COMPACT_CHECKLIST -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "B-RANK CYBER READING",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                                    color = accent
                                )
                                Text("$displayPct%", style = MaterialTheme.typography.labelLarge, color = accent)
                            }
                        }
                        HomeLayoutStyle.BENTO_GRID -> {
                            Surface(shape = RoundedCornerShape(10.dp), color = accent.accentSoftBg()) {
                                Text(
                                    text = "C-RANK NEON • $displayPct%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        else -> Unit
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Reading Progress",
                                style = MaterialTheme.typography.labelLarge,
                                color = Palette.TextSecondary
                            )
                            Text(
                                text = "$totalReadAll / $totalPagesAll pages",
                                style = MaterialTheme.typography.titleLarge,
                                color = Palette.TextPrimary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = accent.accentSoftBg()
                        ) {
                            Text(
                                text = "$displayPct%",
                                style = MaterialTheme.typography.titleMedium,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { gaugeFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = accent,
                        trackColor = Palette.BorderHairline
                    )
                }
            }
            }
        }

        if (books.isEmpty()) {
            item(key = "library_empty") {
                PageEnterMotion(isActive = isActive, visitKey = visitKey, delayMs = 110) {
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
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "Your Library is Empty",
                                style = MaterialTheme.typography.titleMedium,
                                color = Palette.TextPrimary
                            )
                            Text(
                                text = "Tap + to add any book, novel, or manga and track your pages and reading time.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Palette.TextSecondary
                            )
                        }
                    }
                }
            }
        } else {
            items(books, key = { it.id }) { book ->
                BookProgressCard(
                    book = book,
                    accent = accent,
                    onOpenDetails = { selectedBookId = book.id },
                    onAddPages = { delta ->
                        onUpdatePages(book.id, (book.safeRead + delta).coerceIn(0, book.safeTotal))
                    },
                    onEditPages = { editingBook = book },
                    onDelete = { onDeleteBook(book.id) }
                )
            }
        }
    }

    selectedBookId?.let { id ->
        val selectedBook = books.firstOrNull { it.id == id }
        if (selectedBook != null) {
            BookDetailAnalyticsDialog(
                book = selectedBook,
                accent = accent,
                onDismiss = { selectedBookId = null },
                onAddPages = { delta ->
                    onUpdatePages(selectedBook.id, (selectedBook.safeRead + delta).coerceIn(0, selectedBook.safeTotal))
                },
                onEditPages = { editingBook = selectedBook },
                onToggleTimer = { onToggleBookTimer(selectedBook.id) },
                onMarkFinished = { onUpdatePages(selectedBook.id, selectedBook.safeTotal) }
            )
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
                .bounceClick { showAddDialog = true }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Add, contentDescription = "Add read", tint = accent.onAccentColor(), modifier = Modifier.size(28.dp))
            }
        }
    }

    if (showAddDialog) {
        AddBookDialog(
            accent = accent,
            onDismiss = { showAddDialog = false },
            onSave = { title, author, itemType, coverUrl, total, read, dailyGoal ->
                onAddBook(title, author, itemType, coverUrl, total, read, dailyGoal)
                showAddDialog = false
            }
        )
    }

    editingBook?.let { book ->
        UpdatePagesDialog(
            book = book,
            accent = accent,
            onDismiss = { editingBook = null },
            onUpdate = { newRead ->
                onUpdatePages(book.id, newRead)
                editingBook = null
            }
        )
    }
}

@Composable
private fun CoverThumbnail(
    coverUrl: String?,
    title: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var bitmap by remember(coverUrl) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(coverUrl) {
        if (!coverUrl.isNullOrBlank()) {
            bitmap = OpenLibraryHelper.loadCover(context, coverUrl)
        } else {
            bitmap = null
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(accent.accentSoftBg()),
        contentAlignment = Alignment.Center
    ) {
        val loaded = bitmap
        if (loaded != null) {
            Image(
                bitmap = loaded.asImageBitmap(),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                Icons.AutoMirrored.Rounded.MenuBook,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun BookProgressCard(
    book: BookItem,
    accent: Color,
    onOpenDetails: () -> Unit,
    onAddPages: (Int) -> Unit,
    onEditPages: () -> Unit,
    onDelete: () -> Unit
) {
    val animProgress by animateFloatAsState(
        targetValue = book.progressFraction,
        animationSpec = tween(300),
        label = "book_bar_${book.id}"
    )

    Surface(
        shape = RoundedCornerShape(Palette.cardRadiusDp.dp),
        color = Palette.SurfaceDark,
        border = if (book.isSessionRunning || book.isFinished) {
            BorderStroke(1.5.dp, accent.copy(alpha = 0.7f))
        } else if (Palette.cardBorderDp > 0f) {
            BorderStroke(Palette.cardBorderDp.dp, if (Palette.useAccentCardBorder) accent.copy(alpha = 0.45f) else Palette.BorderHairline)
        } else null,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Palette.cardRadiusDp.dp))
            .bounceClick { onOpenDetails() }
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Online Cover Art Thumbnail
                CoverThumbnail(
                    coverUrl = book.coverUrl,
                    title = book.title,
                    accent = accent,
                    modifier = Modifier.size(width = 56.dp, height = 80.dp)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = accent.accentSoftBg()
                        ) {
                            Text(
                                text = book.itemType.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = accent,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = if (book.isFinished) accent else Palette.SurfaceElevated
                            ) {
                                Text(
                                    text = if (book.isFinished) "DONE" else "${book.progressPercent}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (book.isFinished) accent.onAccentColor() else accent,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .bounceClick { onDelete() },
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
                        text = BookItem.toSmartTitleCase(book.title),
                        style = MaterialTheme.typography.titleMedium,
                        color = Palette.TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (book.author.isNotBlank()) {
                        Text(
                            text = "by ${book.author}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Palette.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = if (book.isFinished) {
                            "Finished • ${book.safeTotal} pages"
                        } else {
                            "${book.safeRead} / ${book.safeTotal} • ${book.remainingPages} left"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Palette.TextMuted
                    )
                }
            }

            book.dailyGoalPages?.let { goal ->
                Text(
                    text = "Daily target: $goal pages / day",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
            }

            LinearProgressIndicator(
                progress = { animProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = accent,
                trackColor = Palette.BorderHairline
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(5, 10, 25).forEach { step ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Palette.SurfaceElevated,
                        border = BorderStroke(1.dp, Palette.BorderHairline),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .bounceClick(enabled = !book.isFinished) { onAddPages(step) }
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+$step",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (book.isFinished) Palette.TextMuted else Palette.TextPrimary
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Palette.Ink,
                    modifier = Modifier
                        .weight(1.3f)
                        .clip(RoundedCornerShape(12.dp))
                        .bounceClick { onEditPages() }
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = Palette.OnWhitePill,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(
                            text = "Set Page",
                            style = MaterialTheme.typography.labelSmall,
                            color = Palette.OnWhitePill
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddBookDialog(
    accent: Color,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        author: String,
        itemType: String,
        coverUrl: String?,
        totalPages: Int,
        pagesRead: Int,
        dailyGoal: Int?
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var itemType by remember { mutableStateOf("Book") }
    var totalText by remember { mutableStateOf("") }
    var readText by remember { mutableStateOf("0") }
    var goalText by remember { mutableStateOf("") }

    val total = totalText.toIntOrNull()?.takeIf { it > 0 }
    val read = readText.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val goal = goalText.toIntOrNull()?.takeIf { it > 0 }
    val canSave = title.isNotBlank() && total != null

    val colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = accent,
        unfocusedBorderColor = Palette.BorderHairline,
        focusedTextColor = Palette.TextPrimary,
        unfocusedTextColor = Palette.TextPrimary,
        cursorColor = accent
    )

    val saveBook: () -> Unit = {
        val validTotal = total
        if (title.isNotBlank() && validTotal != null) {
            onSave(
                BookItem.toSmartTitleCase(title),
                BookItem.toSmartTitleCase(author),
                itemType,
                null,
                validTotal,
                read.coerceAtMost(validTotal),
                goal
            )
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Palette.BgBlack)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
            ) {
                // Spacious top bar matching Add New Task sheet
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Palette.SurfaceDark,
                        border = BorderStroke(1.dp, Palette.BorderHairline),
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .bounceClick { onDismiss() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Palette.TextPrimary)
                        }
                    }
                    Text(
                        text = "Add to Library",
                        style = MaterialTheme.typography.titleLarge,
                        color = Palette.TextPrimary
                    )
                    Surface(
                        shape = CircleShape,
                        color = if (canSave) accent else Palette.SurfaceDark,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .bounceClick(enabled = canSave) { saveBook() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = "Save",
                                tint = if (canSave) accent.onAccentColor() else Palette.TextMuted
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Book title input (auto Title Case)
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Book, novel, or manga title") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        colors = colors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Category selector
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Category", style = MaterialTheme.typography.labelLarge, color = Palette.TextSecondary)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            READABLE_TYPES.forEach { t ->
                                val selected = itemType == t
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (selected) accent else Palette.SurfaceDark,
                                    border = BorderStroke(1.dp, if (selected) accent else Palette.BorderHairline),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(18.dp))
                                        .bounceClick { itemType = t }
                                ) {
                                    Text(
                                        text = t,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) accent.onAccentColor() else Palette.TextPrimary,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = author,
                        onValueChange = { author = it },
                        label = { Text("Author (optional)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        colors = colors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = totalText,
                        onValueChange = { totalText = it.filter { c -> c.isDigit() }.take(5) },
                        label = { Text("Total pages") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = colors,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = readText,
                            onValueChange = { readText = it.filter { c -> c.isDigit() }.take(5) },
                            label = { Text("Current page") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = colors,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = goalText,
                            onValueChange = { goalText = it.filter { c -> c.isDigit() }.take(4) },
                            label = { Text("Goal pages/day") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = colors,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Palette.BgBlack)
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Button(
                        onClick = saveBook,
                        enabled = canSave,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = accent.onAccentColor()
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                    ) {
                        Text("Add to Library", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdatePagesDialog(
    book: BookItem,
    accent: Color,
    onDismiss: () -> Unit,
    onUpdate: (Int) -> Unit
) {
    var pageText by remember { mutableStateOf(book.safeRead.toString()) }
    val parsed = pageText.toIntOrNull()?.coerceIn(0, book.safeTotal)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Palette.SurfaceDark,
        title = {
            Text("Update Page", style = MaterialTheme.typography.titleLarge, color = Palette.TextPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${book.title} (of ${book.safeTotal} pages)",
                    style = MaterialTheme.typography.bodySmall,
                    color = Palette.TextSecondary
                )
                OutlinedTextField(
                    value = pageText,
                    onValueChange = { pageText = it.filter { c -> c.isDigit() }.take(5) },
                    label = { Text("Page reached") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accent,
                        unfocusedBorderColor = Palette.BorderHairline,
                        focusedTextColor = Palette.TextPrimary,
                        unfocusedTextColor = Palette.TextPrimary,
                        cursorColor = accent
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                if (parsed != null) {
                    val pct = ((parsed * 100f) / book.safeTotal).toInt()
                    Text(
                        text = "$pct% complete  •  ${book.safeTotal - parsed} pages remaining",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (parsed != null) onUpdate(parsed) },
                enabled = parsed != null,
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = accent.onAccentColor()),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Palette.TextSecondary)
            }
        }
    )
}

@Composable
private fun BookDetailAnalyticsDialog(
    book: BookItem,
    accent: Color,
    onDismiss: () -> Unit,
    onAddPages: (Int) -> Unit,
    onEditPages: () -> Unit,
    onToggleTimer: () -> Unit,
    onMarkFinished: () -> Unit
) {
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var chartTapKey by remember { mutableIntStateOf(0) }

    // Live stopwatch tick only while this book's session timer is running
    LaunchedEffect(book.isSessionRunning) {
        if (!book.isSessionRunning) {
            nowMillis = System.currentTimeMillis()
            return@LaunchedEffect
        }
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val sweepRise = remember { Animatable(0f) }
    val sweepSettle = remember { Animatable(0f) }
    LaunchedEffect(book.id, chartTapKey) {
        sweepRise.snapTo(0f)
        sweepSettle.snapTo(0f)
        sweepRise.animateTo(1f, tween(400, easing = FastOutSlowInEasing))
        delay(45L)
        sweepSettle.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
    }

    val rise = sweepRise.value
    val settle = sweepSettle.value
    val gaugeFraction = rememberSpeedometerFraction(
        actualFraction = book.progressFraction,
        triggerKey = Pair(book.id, chartTapKey),
        isActive = true
    )
    val gaugePct = (gaugeFraction * 100f).toInt().coerceIn(0, 100)

    val days7 = book.last7DaysPoints(nowMillis)
    val maxPages = days7.maxOfOrNull { it.pages }?.coerceAtLeast(10) ?: 20
    val maxMin = days7.maxOfOrNull { it.minutes }?.coerceAtLeast(15) ?: 30
    val zigzagPeaks = floatArrayOf(0.30f, 0.94f, 0.42f, 1.00f, 0.28f, 0.88f, 0.52f)
    val pageFractions = days7.mapIndexed { i, pt ->
        val raw = (pt.pages.toFloat() / maxPages.toFloat()).coerceIn(0f, 1f)
        val peak = zigzagPeaks[i % zigzagPeaks.size]
        (if (settle <= 0f) peak * rise else peak + (raw - peak) * settle).coerceIn(0f, 1f)
    }
    val timeFractions = days7.mapIndexed { i, pt ->
        val raw = (pt.minutes.toFloat() / maxMin.toFloat()).coerceIn(0f, 1f)
        val peak = zigzagPeaks[(i + 2) % zigzagPeaks.size]
        (if (settle <= 0f) peak * rise else peak + (raw - peak) * settle).coerceIn(0.03f, 1f)
    }

    val totalTime = book.currentTotalReadingMillis(nowMillis)
    val todayTime = book.todayReadingMillis(nowMillis)
    val speedPph = book.pagesPerHour(nowMillis)
    val estDays = book.estimatedDaysLeft()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Palette.BgBlack)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Palette.SurfaceDark,
                        border = BorderStroke(1.dp, Palette.BorderHairline),
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .bounceClick { onDismiss() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Palette.TextPrimary)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = BookItem.toSmartTitleCase(book.title),
                            style = MaterialTheme.typography.titleLarge,
                            color = Palette.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = listOfNotNull(
                                book.author.takeIf { it.isNotBlank() }?.let { BookItem.toSmartTitleCase(it) },
                                book.itemType
                            ).joinToString("  •  "),
                            style = MaterialTheme.typography.bodySmall,
                            color = Palette.TextSecondary,
                            maxLines = 1
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Cover + Speedometer Progress Banner
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Palette.SurfaceDark,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CoverThumbnail(
                                coverUrl = book.coverUrl,
                                title = book.title,
                                accent = accent,
                                modifier = Modifier.size(width = 72.dp, height = 104.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "$gaugePct% complete",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = accent
                                    )
                                    Surface(shape = RoundedCornerShape(10.dp), color = accent.accentSoftBg()) {
                                        Text(
                                            text = if (book.isFinished) "DONE" else estDays?.let { "~${it}d left" } ?: "ACTIVE",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { gaugeFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = accent,
                                    trackColor = Palette.BorderHairline
                                )
                                Text(
                                    text = "${book.safeRead} read  •  ${book.remainingPages} left  •  ${book.safeTotal} total",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Palette.TextSecondary
                                )
                            }
                        }
                    }

                    // Live Reading Session Stopwatch Card
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = if (book.isSessionRunning) accent.accentSoftBg() else Palette.SurfaceDark,
                        border = BorderStroke(1.dp, if (book.isSessionRunning) accent else Palette.BorderHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(accent.accentSoftBg(), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Timer, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = BookItem.formatReadingTime(totalTime),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Palette.TextPrimary
                                )
                                Text(
                                    text = if (book.isSessionRunning) {
                                        "Session live • Today ${BookItem.formatReadingTime(todayTime)}"
                                    } else {
                                        "Total logged • Today ${BookItem.formatReadingTime(todayTime)}"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Palette.TextSecondary
                                )
                            }
                            Button(
                                onClick = onToggleTimer,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accent,
                                    contentColor = accent.onAccentColor()
                                )
                            ) {
                                Icon(
                                    if (book.isSessionRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (book.isSessionRunning) "Pause" else "Read", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }

                    // 2x2 Per-Book Reading KPIs
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BookMetricTile("Today Pages", "${book.todayPagesRead()}", "Logged today", accent, Modifier.weight(1f))
                        BookMetricTile("Remaining", "${book.remainingPages}", "Pages to go", accent, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BookMetricTile("Speed", speedPph?.let { "$it pg/h" } ?: "—", "Avg reading pace", accent, Modifier.weight(1f))
                        BookMetricTile("Daily Goal", book.dailyGoalPages?.let { "$it pg" } ?: "None", estDays?.let { "Est. $it days left" } ?: "Set in Add", accent, Modifier.weight(1f))
                    }

                    // Pages Read (Last 7 Days) — Sharp Zigzag Area Line Chart
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Palette.SurfaceDark,
                        border = BorderStroke(1.dp, Palette.BorderHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Pages Read • 7 Days", style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary)
                                Text("${days7.sumOf { it.pages }} pg", style = MaterialTheme.typography.labelLarge, color = accent)
                            }
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(165.dp)
                            ) {
                                val w = size.width
                                val h = size.height
                                val pad = 8.dp.toPx()
                                val ch = h - pad * 2f
                                val stepX = if (pageFractions.size > 1) w / (pageFractions.size - 1) else w / 2f
                                val pts = pageFractions.mapIndexed { i, f -> Offset(i * stepX, pad + ch * (1f - f)) }

                                listOf(0f, 0.5f, 1f).forEach { lvl ->
                                    val y = pad + ch * (1f - lvl)
                                    drawLine(Color.White.copy(alpha = 0.09f), Offset(0f, y), Offset(w, y), 1.dp.toPx())
                                }
                                if (pts.size > 1) {
                                    val fill = Path().apply {
                                        moveTo(pts.first().x, h - pad)
                                        pts.forEach { lineTo(it.x, it.y) }
                                        lineTo(pts.last().x, h - pad)
                                        close()
                                    }
                                    drawPath(
                                        fill,
                                        Brush.verticalGradient(listOf(accent.copy(alpha = 0.34f), Color.Transparent), pad, h)
                                    )
                                    val line = Path().apply {
                                        moveTo(pts.first().x, pts.first().y)
                                        for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
                                    }
                                    drawPath(line, accent, style = Stroke(2.6.dp.toPx(), cap = StrokeCap.Round))
                                }
                                pts.forEachIndexed { idx, p ->
                                    drawCircle(
                                        color = if (idx == pts.lastIndex) Color.White else accent,
                                        radius = if (idx == pts.lastIndex) 5.dp.toPx() else 3.5.dp.toPx(),
                                        center = p
                                    )
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                days7.forEachIndexed { idx, pt ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("${pt.pages}", style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp), color = if (idx == days7.lastIndex) accent else Palette.TextMuted)
                                        Text(pt.label, style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = Palette.TextSecondary)
                                    }
                                }
                            }
                        }
                    }

                    // Time Spent Reading (Last 7 Days) — Glow Gradient Bars
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Palette.SurfaceDark,
                        border = BorderStroke(1.dp, Palette.BorderHairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Time Reading • 7 Days", style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary)
                                Text("${days7.sumOf { it.minutes }}m", style = MaterialTheme.typography.labelLarge, color = accent)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                days7.forEachIndexed { idx, pt ->
                                    val isToday = idx == days7.lastIndex
                                    val barF = timeFractions[idx]
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Bottom
                                    ) {
                                        Text(
                                            text = "${pt.minutes}m",
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                                            color = if (isToday) accent else Palette.TextMuted
                                        )
                                        Box(
                                            modifier = Modifier
                                                .padding(vertical = 4.dp)
                                                .size(width = 24.dp, height = (108f * barF).dp)
                                                .clip(RoundedCornerShape(7.dp))
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(
                                                            if (isToday) accent else accent.copy(alpha = 0.65f),
                                                            accent.copy(alpha = 0.1f)
                                                        )
                                                    )
                                                )
                                        )
                                        Text(
                                            text = pt.label,
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                            color = if (isToday) Palette.TextPrimary else Palette.TextMuted
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Quick Page Logging Row
                    Text("Log Progress", style = MaterialTheme.typography.labelLarge, color = Palette.TextSecondary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 10, 25).forEach { inc ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Palette.SurfaceElevated,
                                border = BorderStroke(1.dp, Palette.BorderHairline),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .bounceClick { onAddPages(inc) }
                            ) {
                                Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                                    Text("+$inc pg", style = MaterialTheme.typography.labelLarge, color = Palette.TextPrimary)
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = accent.accentSoftBg(),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .bounceClick { onEditPages() }
                        ) {
                            Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                                Text("Set", style = MaterialTheme.typography.labelLarge, color = accent)
                            }
                        }
                    }
                    if (!book.isFinished) {
                        Button(
                            onClick = onMarkFinished,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = accent.onAccentColor()),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Mark Book Finished", style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookMetricTile(
    label: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Palette.SurfaceDark,
        border = BorderStroke(1.dp, Palette.BorderHairline),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Palette.TextSecondary)
            Text(value, style = MaterialTheme.typography.titleLarge, color = accent)
            Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = Palette.TextMuted)
        }
    }
}
