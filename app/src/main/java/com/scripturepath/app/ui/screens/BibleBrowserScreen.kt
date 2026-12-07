package com.scripturepath.app.ui.screens

import android.content.Intent
import android.speech.tts.TextToSpeech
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.scripturepath.app.data.learning.BibleBookOverviewCatalog
import com.scripturepath.app.data.learning.ReadingPlansCatalog
import com.scripturepath.app.ui.components.LiveReadingTimerPill
import com.scripturepath.app.ui.components.VerseCard
import com.scripturepath.app.viewmodel.BibleCatalog
import com.scripturepath.app.viewmodel.BibleViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleBrowserScreen(
    viewModel: BibleViewModel,
    onOpenCharacter: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    var showBookSheet by remember { mutableStateOf(false) }
    var showChapterSheet by remember { mutableStateOf(false) }
    var showGlobalSearchSheet by remember { mutableStateOf(false) }
    var bookSearch by remember { mutableStateOf("") }
    var globalQuery by remember { mutableStateOf("") }
    var testamentFilter by remember { mutableStateOf("All") }
    val snackbarHostState = remember { SnackbarHostState() }

    val context = LocalContext.current
    var isSpeaking by remember { mutableStateOf(false) }
    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = Locale.US
                ttsReady = true
            }
        }
        instance
    }

    DisposableEffect(Unit) {
        viewModel.onScreenVisible(true)
        onDispose {
            viewModel.onScreenVisible(false)
            tts.stop()
            tts.shutdown()
        }
    }

    LaunchedEffect(state.selectedBook.name, state.selectedChapter, state.translationCode) {
        if (isSpeaking) {
            tts.stop()
            isSpeaking = false
        }
    }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val filteredBooks = remember(bookSearch, testamentFilter) {
        BibleCatalog.books.filter { book ->
            val matchesTestament = when (testamentFilter) {
                "Old Testament" -> book.testament == "OT"
                "New Testament" -> book.testament == "NT"
                else -> true
            }
            val matchesQuery = bookSearch.isBlank() ||
                book.name.contains(bookSearch.trim(), ignoreCase = true)
            matchesTestament && matchesQuery
        }
    }

    if (showBookSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBookSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "All 66 Bible Books (Genesis to Revelation)",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = bookSearch,
                    onValueChange = { bookSearch = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search Genesis, Psalms, John, Revelation...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("All", "Old Testament", "New Testament")) { filter ->
                        FilterChip(
                            selected = testamentFilter == filter,
                            onClick = { testamentFilter = filter },
                            label = { Text(filter) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(filteredBooks, key = { it.name }) { book ->
                        val isCurrent = book.name == state.selectedBook.name
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                showBookSheet = false
                                viewModel.loadChapter(book, 1)
                            },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCurrent) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                }
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = book.name,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${book.testament} • ${book.chapters} ch.",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showChapterSheet) {
        val chapters = remember(state.selectedBook) { (1..state.selectedBook.chapters).toList() }
        ModalBottomSheet(
            onDismissRequest = { showChapterSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "${state.selectedBook.name} Chapters (1 to ${state.selectedBook.chapters})",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 62.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(chapters, key = { it }) { ch ->
                        if (ch == state.selectedChapter) {
                            Button(
                                onClick = {
                                    showChapterSheet = false
                                    viewModel.loadChapter(state.selectedBook, ch)
                                },
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("$ch")
                            }
                        } else {
                            FilledTonalButton(
                                onClick = {
                                    showChapterSheet = false
                                    viewModel.loadChapter(state.selectedBook, ch)
                                },
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("$ch")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGlobalSearchSheet) {
        ModalBottomSheet(
            onDismissRequest = { showGlobalSearchSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Search Stories, Verses & Offline Bible",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = globalQuery,
                    onValueChange = {
                        globalQuery = it
                        viewModel.runGlobalSearch(it)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search courage, shepherd, forgiveness, David...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (state.isSearching) {
                    Box(modifier = Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(420.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(state.searchResults) { res ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    if (res.heroId != null) {
                                        showGlobalSearchSheet = false
                                        onOpenCharacter(res.heroId)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                )
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "${res.category} • ${res.title}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = res.subtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        maxLines = 3
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Book & Chapter Navigation Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(onClick = { showBookSheet = true }) {
                    Icon(Icons.Default.MenuBook, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${state.selectedBook.name} ${state.selectedChapter}")
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { viewModel.loadChapter(state.selectedBook, state.selectedChapter - 1) },
                        enabled = state.selectedChapter > 1
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous chapter")
                    }
                    TextButton(onClick = { showChapterSheet = true }) {
                        Text(
                            text = "Ch ${state.selectedChapter}/${state.selectedBook.chapters}",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    IconButton(
                        onClick = { viewModel.loadChapter(state.selectedBook, state.selectedChapter + 1) },
                        enabled = state.selectedChapter < state.selectedBook.chapters
                    ) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next chapter")
                    }
                }
            }

            // Translation Switcher, Live Reading Timer, & Global Search Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ReadingPlansCatalog.translations.forEach { trans ->
                        FilterChip(
                            selected = state.translationCode.equals(trans.code, ignoreCase = true),
                            onClick = { viewModel.setTranslation(trans.code) },
                            label = { Text(trans.shortLabel) }
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { showGlobalSearchSheet = true }) {
                        Icon(Icons.Default.Search, contentDescription = "Search Bible and stories")
                    }
                    LiveReadingTimerPill(
                        elapsedSeconds = state.elapsedSeconds,
                        isRunning = state.isTimerRunning,
                        onToggle = viewModel::toggleTimer
                    )
                }
            }

            when {
                state.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                state.error != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(state.error ?: "Error", style = MaterialTheme.typography.bodyLarge)
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(onClick = { viewModel.loadChapter(state.selectedBook, state.selectedChapter) }) {
                                Text("Retry")
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val overview = BibleBookOverviewCatalog.forBook(state.selectedBook.name)
                        if (overview != null) {
                            item(key = "overview_${overview.bookName}") {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = "About ${overview.bookName} • ${overview.category} • Key Verse: ${overview.keyVerseRef}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = overview.bigIdea,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = state.translationName + if (state.isFromCache) " • Saved Offline" else " • Updated",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (ttsReady && state.verses.isNotEmpty()) {
                                        IconButton(
                                            onClick = {
                                                if (isSpeaking) {
                                                    tts.stop()
                                                    isSpeaking = false
                                                } else {
                                                    tts.setSpeechRate(state.ttsSpeechRate)
                                                    val header = "${state.selectedBook.name}, chapter ${state.selectedChapter}."
                                                    tts.speak(header, TextToSpeech.QUEUE_FLUSH, null, "bible_header")
                                                    state.verses.forEachIndexed { idx, v ->
                                                        tts.speak(
                                                            v.text,
                                                            TextToSpeech.QUEUE_ADD,
                                                            null,
                                                            "bible_v_$idx"
                                                        )
                                                    }
                                                    isSpeaking = true
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (isSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = if (isSpeaking) "Stop reading aloud" else "Read chapter aloud"
                                            )
                                        }
                                    }
                                    IconButton(onClick = viewModel::refreshCurrentChapter) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = "Update chapter from server"
                                        )
                                    }
                                }
                            }
                        }
                        items(state.verses, key = { it.verse }) { verse ->
                            val verseRef = "${state.selectedBook.name} ${state.selectedChapter}:${verse.verse}"
                            VerseCard(
                                verseNumber = verse.verse,
                                text = verse.text,
                                isBookmarked = state.bookmarkedRefs.contains(verseRef),
                                highlightColorName = state.highlights[verseRef],
                                onBookmark = { viewModel.bookmarkVerse(verse) },
                                onCycleHighlight = { viewModel.cycleHighlight(verse) },
                                onShare = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "\"${verse.text}\" ($verseRef, ${state.translationName})\n\nShared via ScripturePath"
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share Verse"))
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
