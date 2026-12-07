package com.scripturepath.app.ui.screens

import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.scripturepath.app.data.learning.HeroLearningCatalog
import com.scripturepath.app.data.learning.QuizQuestion
import com.scripturepath.app.ui.components.CelebrationBurstBanner
import com.scripturepath.app.ui.components.HeroEraIllustration
import com.scripturepath.app.ui.components.LiveReadingTimerPill
import com.scripturepath.app.ui.components.VerseCard
import com.scripturepath.app.viewmodel.StoryViewModel
import java.util.Locale

private fun sharePlainText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share from ScripturePath"))
}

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
    val learningPack = state.learningPack
    val learningProgress = state.learningProgress
    val snackbarHostState = remember { SnackbarHostState() }

    // Local journal draft synced with Room
    var reflectionDraft by remember(characterId) { mutableStateOf("") }
    LaunchedEffect(characterId, learningProgress.reflectionNote) {
        if (reflectionDraft.isEmpty() && learningProgress.reflectionNote.isNotEmpty()) {
            reflectionDraft = learningProgress.reflectionNote
        }
    }

    // Memory verse practice toggle
    var practiceHideWords by remember(characterId) { mutableStateOf(false) }

    // Interactive quiz selections (questionIndex -> selectedOptionIndex)
    val selectedAnswers = remember(characterId) { mutableStateMapOf<Int, Int>() }
    var quizRecorded by remember(characterId) { mutableStateOf(false) }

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
                                    tts.setSpeechRate(state.ttsSpeechRate)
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
                val listState = rememberLazyListState()
                val rawScrollProgress by remember {
                    derivedStateOf {
                        val total = listState.layoutInfo.totalItemsCount
                        if (total <= 1) {
                            0f
                        } else {
                            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                            ((lastVisible + 1).toFloat() / total.toFloat()).coerceIn(0f, 1f)
                        }
                    }
                }
                val smoothScrollProgress by animateFloatAsState(
                    targetValue = rawScrollProgress,
                    animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
                    label = "story_read_progress"
                )
                LinearProgressIndicator(
                    progress = { smoothScrollProgress },
                    modifier = Modifier.fillMaxWidth().height(3.dp)
                )

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        HeroEraIllustration(era = hero.era)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = hero.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val statusBadge = buildString {
                            append("${hero.testament} • ${hero.era} • ${hero.estimatedMinutes} min read")
                            if (learningProgress.isQuizMastered) append(" • Mastered")
                        }
                        Text(
                            text = statusBadge,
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

                    // Life Lesson Card with Share
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Life Lesson",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    IconButton(
                                        onClick = {
                                            sharePlainText(
                                                context,
                                                "Life Lesson from ${hero.name} (${hero.bookAndChapter}):\n\"${hero.lifeLesson}\"\n\nShared via ScripturePath"
                                            )
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = "Share life lesson",
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                                Text(
                                    text = hero.lifeLesson,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    // Key Memory Verse Card with Tap-to-Hide Practice Mode
                    if (learningPack != null) {
                        item {
                            val displayedVerse = if (practiceHideWords) {
                                HeroLearningCatalog.maskMemoryVerse(learningPack.memoryVerseText)
                            } else {
                                learningPack.memoryVerseText
                            }
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Key Memory Verse (${learningPack.memoryVerseRef})",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = {
                                                sharePlainText(
                                                    context,
                                                    "\"${learningPack.memoryVerseText}\" (${learningPack.memoryVerseRef})\n\nShared via ScripturePath"
                                                )
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Share,
                                                contentDescription = "Share memory verse",
                                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "\"$displayedVerse\"",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontStyle = FontStyle.Italic,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { practiceHideWords = !practiceHideWords },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = if (practiceHideWords) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                contentDescription = null
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(if (practiceHideWords) "Reveal" else "Practice")
                                        }
                                        FilledTonalButton(
                                            onClick = viewModel::toggleVerseMemorized,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = if (learningProgress.isVerseMemorized) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                                contentDescription = null
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(if (learningProgress.isVerseMemorized) "Memorized" else "Mark Learned")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Think About It + Personal Reflection Journal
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
                                    text = "Think About It & My Reflection",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = hero.reflectionQuestion,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = reflectionDraft,
                                    onValueChange = { reflectionDraft = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text("Write what you learned or how you can apply this today...") },
                                    minLines = 2,
                                    maxLines = 5,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = { viewModel.saveReflection(reflectionDraft) },
                                    enabled = reflectionDraft.isNotBlank()
                                ) {
                                    Text("Save Reflection")
                                }
                            }
                        }
                    }

                    // Interactive 3-Question Learning Quiz
                    if (learningPack != null && learningPack.quiz.isNotEmpty()) {
                        item {
                            HeroQuizCard(
                                questions = learningPack.quiz,
                                selectedAnswers = selectedAnswers,
                                bestScore = learningProgress.quizBestScore,
                                isMastered = learningProgress.isQuizMastered,
                                onSelectAnswer = { qIndex, optIndex ->
                                    if (!selectedAnswers.containsKey(qIndex)) {
                                        selectedAnswers[qIndex] = optIndex
                                        if (selectedAnswers.size == learningPack.quiz.size && !quizRecorded) {
                                            quizRecorded = true
                                            val score = learningPack.quiz.indices.count { i ->
                                                selectedAnswers[i] == learningPack.quiz[i].correctIndex
                                            }
                                            viewModel.recordQuizScore(score, learningPack.quiz.size)
                                        }
                                    }
                                },
                                onRetry = {
                                    selectedAnswers.clear()
                                    quizRecorded = false
                                }
                            )
                        }
                    }

                    // Connected People in Bible History
                    if (state.connectedHeroes.isNotEmpty()) {
                        item {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.People,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Connected People in Bible History",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(state.connectedHeroes, key = { it.id }) { conn ->
                                        AssistChip(
                                            onClick = { onOpenNextCharacter(conn.id) },
                                            label = { Text(conn.name) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Completion & Next Hero Controls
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
                                    highlightColorName = state.highlights[verseRef],
                                    onBookmark = {
                                        viewModel.bookmarkVerse(verseRef, verse.text)
                                    },
                                    onCycleHighlight = {
                                        viewModel.cycleHighlight(verseRef)
                                    },
                                    onShare = {
                                        sharePlainText(
                                            context,
                                            "\"${verse.text}\" ($verseRef, ${state.translationName})\n\nShared via ScripturePath"
                                        )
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

@Composable
private fun HeroQuizCard(
    questions: List<QuizQuestion>,
    selectedAnswers: Map<Int, Int>,
    bestScore: Int,
    isMastered: Boolean,
    onSelectAnswer: (questionIndex: Int, optionIndex: Int) -> Unit,
    onRetry: () -> Unit
) {
    val allAnswered = selectedAnswers.size == questions.size
    val currentScore = questions.indices.count { i -> selectedAnswers[i] == questions[i].correctIndex }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Quiz,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Check What You Learned",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                if (isMastered || bestScore > 0) {
                    Text(
                        text = if (isMastered) "Mastered ($bestScore/${questions.size})" else "Best: $bestScore/${questions.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            questions.forEachIndexed { qIndex, q ->
                val chosen = selectedAnswers[qIndex]
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${qIndex + 1}. ${q.question}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    q.options.forEachIndexed { optIndex, optionText ->
                        val isChosen = chosen == optIndex
                        val isCorrectOption = optIndex == q.correctIndex
                        val containerColor = when {
                            chosen == null -> MaterialTheme.colorScheme.surface
                            isCorrectOption -> MaterialTheme.colorScheme.primaryContainer
                            isChosen -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                        }
                        val borderColor = when {
                            chosen == null -> MaterialTheme.colorScheme.outlineVariant
                            isCorrectOption -> MaterialTheme.colorScheme.primary
                            isChosen -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = containerColor,
                            border = BorderStroke(1.dp, borderColor),
                            onClick = { onSelectAnswer(qIndex, optIndex) }
                        ) {
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                    AnimatedVisibility(visible = chosen != null) {
                        if (chosen != null) {
                            Text(
                                text = if (chosen == q.correctIndex) {
                                    "Correct! ${q.explanation}"
                                } else {
                                    "Not quite. ${q.explanation}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (chosen == q.correctIndex) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.error
                                }
                            )
                        }
                    }
                }
            }

            if (allAnswered) {
                CelebrationBurstBanner(
                    visible = currentScore >= questions.size - 1 && currentScore >= 2,
                    message = "Hero Mastered! $currentScore / ${questions.size}"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Score: $currentScore / ${questions.size}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedButton(onClick = onRetry) {
                        Text("Try Again")
                    }
                }
            }
        }
    }
}
