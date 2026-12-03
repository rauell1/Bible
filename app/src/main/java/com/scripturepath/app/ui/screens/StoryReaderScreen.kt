package com.scripturepath.app.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.scripturepath.app.ui.components.LiveReadingTimerPill
import com.scripturepath.app.ui.components.VerseCard
import com.scripturepath.app.viewmodel.StoryViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoryReaderScreen(
    characterId: Int,
    viewModel: StoryViewModel,
    onBack: () -> Unit,
    onOpenNextCharacter: (Int) -> Unit = {}
) {
    LaunchedEffect(characterId) {
        viewModel.loadCharacter(characterId)
    }

    val state by viewModel.uiState.collectAsState()
    var selectedTab by remember(characterId) { mutableIntStateOf(0) }
    val hero = state.character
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

    DisposableEffect(tts) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    LaunchedEffect(characterId, selectedTab) {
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

    val activeRef = state.activeChapterRef.ifBlank { hero?.bookAndChapter.orEmpty() }
    val relatedRefs = remember(hero?.bookAndChapter, hero?.additionalRefs) {
        if (hero == null) {
            emptyList()
        } else {
            val extras = hero.additionalRefs
                .split(";")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            (listOf(hero.bookAndChapter) + extras).distinct()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = hero?.name ?: "Loading...",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (ttsReady && hero != null) {
                        IconButton(
                            onClick = {
                                if (isSpeaking) {
                                    tts.stop()
                                    isSpeaking = false
                                } else {
                                    if (selectedTab == 0) {
                                        val paragraphs = buildList {
                                            add("${hero.name}. ${hero.title}.")
                                            addAll(
                                                hero.simpleStory
                                                    .split("\n\n")
                                                    .map { it.trim().removePrefix("##").trim() }
                                                    .filter { it.isNotEmpty() }
                                            )
                                            add("Life lesson: ${hero.lifeLesson}")
                                        }
                                        paragraphs.forEachIndexed { idx, chunk ->
                                            val mode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                                            tts.speak(chunk, mode, null, "story_tts_$idx")
                                        }
                                    } else {
                                        val versesToRead = state.verses
                                        if (versesToRead.isNotEmpty()) {
                                            tts.speak(activeRef, TextToSpeech.QUEUE_FLUSH, null, "story_bible_hdr")
                                            versesToRead.forEachIndexed { idx, v ->
                                                tts.speak(v.text, TextToSpeech.QUEUE_ADD, null, "story_bible_$idx")
                                            }
                                        } else {
                                            tts.speak(hero.simpleStory, TextToSpeech.QUEUE_FLUSH, null, "story_fallback")
                                        }
                                    }
                                    isSpeaking = true
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (isSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = if (isSpeaking) "Stop reading aloud" else "Read aloud"
                            )
                        }
                    }
                    LiveReadingTimerPill(
                        elapsedSeconds = state.elapsedSeconds,
                        isRunning = state.isTimerRunning,
                        onToggle = viewModel::toggleTimer,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                }
            )
        }
    ) { innerPadding ->
        if (hero == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Simple Story") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Unedited Bible ($activeRef)") }
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Text(
                            text = hero.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${hero.testament} • ${hero.era} • ${hero.estimatedMinutes} min read",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (relatedRefs.isNotEmpty()) {
                        item {
                            Text(
                                text = "Tap a chapter to read the unedited Bible text:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(relatedRefs, key = { it }) { ref ->
                                    AssistChip(
                                        onClick = {
                                            viewModel.fetchChapter(ref)
                                            selectedTab = 1
                                        },
                                        label = { Text(ref) }
                                    )
                                }
                            }
                        }
                    }

                    val storyBlocks = hero.simpleStory
                        .split("\n\n")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }

                    items(storyBlocks) { block ->
                        if (block.startsWith("## ")) {
                            Text(
                                text = block.removePrefix("## ").trim(),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        } else {
                            Text(
                                text = block,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Life Lesson",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = hero.lifeLesson,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Think About It",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = hero.reflectionQuestion,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = viewModel::toggleCompleted,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (hero.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (hero.isCompleted) "Completed" else "Mark Complete")
                            }
                            OutlinedButton(
                                onClick = { selectedTab = 1 },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Read Bible Text")
                            }
                        }
                    }

                    val nextId = state.nextCharacterId
                    val nextName = state.nextCharacterName
                    if (nextId != null && nextName != null) {
                        item {
                            FilledTonalButton(
                                onClick = { onOpenNextCharacter(nextId) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Next Hero: $nextName")
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                            }
                        }
                    }
                }
            } else {
                when {
                    state.isLoadingChapter -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    state.chapterError != null -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = state.chapterError ?: "Error",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(onClick = { viewModel.fetchChapter(activeRef) }) {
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
                            if (relatedRefs.size > 1) {
                                item {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(relatedRefs, key = { it }) { ref ->
                                            AssistChip(
                                                onClick = { viewModel.fetchChapter(ref) },
                                                label = { Text(ref) }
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
                                        text = "$activeRef (${state.translationName})" +
                                            if (state.isFromCache) " • Offline" else " • Updated",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    IconButton(onClick = { viewModel.fetchChapter(activeRef, forceRefresh = true) }) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = "Update chapter"
                                        )
                                    }
                                }
                            }
                            items(state.verses, key = { it.verse }) { verse ->
                                val verseRef = "$activeRef:${verse.verse}"
                                VerseCard(
                                    verseNumber = verse.verse,
                                    text = verse.text,
                                    isBookmarked = state.bookmarkedRefs.contains(verseRef),
                                    onBookmark = {
                                        viewModel.bookmarkVerse(verseRef, verse.text)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
