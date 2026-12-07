package com.scripturepath.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.scripturepath.app.data.db.CharacterEntity
import com.scripturepath.app.data.learning.ReadingPlansCatalog
import com.scripturepath.app.ui.components.BibleJourneyMapCard
import com.scripturepath.app.ui.components.FiveQuestionChallengeSheet
import com.scripturepath.app.ui.components.JourneyEraNode
import com.scripturepath.app.ui.components.MemoryVerseFlashcardSheet
import com.scripturepath.app.viewmodel.DailyRecallItem
import com.scripturepath.app.viewmodel.TodayViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    viewModel: TodayViewModel,
    onOpenCharacter: (Int) -> Unit,
    onOpenBible: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    var showPlansSheet by remember { mutableStateOf(false) }
    var showChallengeSheet by remember { mutableStateOf(false) }
    var showFlashcardsSheet by remember { mutableStateOf(false) }
    val goalSeconds = (state.dailyGoalMinutes * 60).coerceAtLeast(60)
    val rawProgress = (state.todaySeconds.toFloat() / goalSeconds.toFloat()).coerceIn(0f, 1f)
    val progress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "daily_goal_ring"
    )
    val streakTransition = rememberInfiniteTransition(label = "streak_flame")
    val flameScale by streakTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (state.streakDays >= 1) 1.2f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flame_scale"
    )
    val todayMinutes = state.todaySeconds / 60
    val journeyNodes = remember(state.allCharacters) {
        state.allCharacters
            .groupBy { it.era }
            .map { (era, list) ->
                val short = when {
                    era.startsWith("Begin", ignoreCase = true) -> "Gen"
                    era.startsWith("Patri", ignoreCase = true) -> "Patr"
                    era.startsWith("Exod", ignoreCase = true) -> "Exod"
                    era.startsWith("Judg", ignoreCase = true) -> "King"
                    era.startsWith("Proph", ignoreCase = true) -> "Proph"
                    era.startsWith("Gosp", ignoreCase = true) -> "Gosp"
                    era.startsWith("Early", ignoreCase = true) -> "Acts"
                    else -> "Rev"
                }
                JourneyEraNode(
                    eraName = era,
                    shortLabel = short,
                    completedCount = list.count { it.isCompleted },
                    totalCount = list.size
                )
            }
    }

    if (showPlansSheet) {
        var selectedCategory by remember { mutableStateOf("All") }
        val completedIds = remember(state.allCharacters) {
            state.allCharacters.filter { it.isCompleted }.map { it.id }.toSet()
        }
        val filteredPlans = remember(selectedCategory) {
            if (selectedCategory == "All") {
                ReadingPlansCatalog.plans
            } else {
                ReadingPlansCatalog.plans.filter { it.category == selectedCategory }
            }
        }

        ModalBottomSheet(
            onDismissRequest = { showPlansSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Guided Reading Plans (${ReadingPlansCatalog.plans.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ReadingPlansCatalog.planCategories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(440.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(filteredPlans, key = { it.id }) { plan ->
                        val isSelected = plan.id == state.activePlan.id
                        val doneCount = plan.heroIds.count { it in completedIds }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                viewModel.selectReadingPlan(plan.id)
                                showPlansSheet = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                }
                            )
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = plan.category,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "$doneCount/${plan.heroIds.size} done" + if (isSelected) " • Active" else "",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = plan.title,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = plan.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showChallengeSheet) {
        FiveQuestionChallengeSheet(onDismiss = { showChallengeSheet = false })
    }

    if (showFlashcardsSheet) {
        MemoryVerseFlashcardSheet(
            onDismiss = { showFlashcardsSheet = false },
            onOpenHero = onOpenCharacter
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "ScripturePath",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Simple stories. Real Bible chapters. Every day.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Daily Goal Ring + Streak Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.size(84.dp),
                            strokeWidth = 8.dp,
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f)
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${todayMinutes}m",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "of ${state.dailyGoalMinutes}m",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (progress >= 1f) "Daily Goal Reached!" else "Today's Reading Goal",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp).scale(flameScale)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${state.streakDays} day${if (state.streakDays == 1) "" else "s"} active",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${state.completedCount} of ${state.totalCount} heroes completed",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        // Genesis to Revelation Visual Journey Map
        if (journeyNodes.isNotEmpty()) {
            item {
                BibleJourneyMapCard(nodes = journeyNodes)
            }
        }

        // Guided Reading Plan Card
        item {
            val planRatio = (state.planCompletedCount.toFloat() / state.planTotalCount.toFloat()).coerceIn(0f, 1f)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Route,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = state.activePlan.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        TextButton(onClick = { showPlansSheet = true }) {
                            Text("Switch Plan")
                        }
                    }
                    Text(
                        text = state.activePlan.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LinearProgressIndicator(
                        progress = { planRatio },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${state.planCompletedCount} of ${state.planTotalCount} completed",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        state.nextPlanHero?.let { next ->
                            FilledTonalButton(onClick = { onOpenCharacter(next.id) }) {
                                Text("Continue: ${next.name}")
                            }
                        }
                    }
                }
            }
        }

        // Daily Recommended Character
        item {
            val hero = state.dailyCharacter
            if (hero != null) {
                Text(
                    text = "Today's Hero",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
                DailyHeroCard(hero = hero, onReadClick = { onOpenCharacter(hero.id) })
            }
        }

        // Daily Recall Spaced-Repetition Card
        state.dailyRecall?.let { recall ->
            item {
                DailyRecallCard(
                    recall = recall,
                    onReviewHero = { onOpenCharacter(recall.heroId) }
                )
            }
        }

        // Quick Study Tools Row (5-Question Challenge & Memory Verse Flashcards)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = { showChallengeSheet = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Quiz, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("5-Q Challenge")
                }
                FilledTonalButton(
                    onClick = { showFlashcardsSheet = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Style, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Flashcards")
                }
            }
        }

        // Quick Jump to Unedited Bible
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = onOpenBible,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoStories,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Read Unedited Bible",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Browse all 66 books from Genesis to Revelation",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Next Up in Timeline
        if (state.allCharacters.isNotEmpty()) {
            item {
                Text(
                    text = "Continue the Journey",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.allCharacters.take(8), key = { it.id }) { item ->
                        CompactHeroCard(
                            hero = item,
                            onClick = { onOpenCharacter(item.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyHeroCard(
    hero: CharacterEntity,
    onReadClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
            ) {
                Text(
                    text = "${hero.testament} • ${hero.bookAndChapter}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = hero.name,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                text = hero.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = hero.summary,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onReadClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Read Story (${hero.estimatedMinutes} min)")
            }
        }
    }
}

@Composable
private fun CompactHeroCard(
    hero: CharacterEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.width(170.dp),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = hero.era,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                if (hero.isCompleted) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Completed",
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = hero.name,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = hero.bookAndChapter,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DailyRecallCard(
    recall: DailyRecallItem,
    onReviewHero: () -> Unit
) {
    var selectedOption by remember(recall.heroId, recall.question.question) {
        mutableStateOf<Int?>(null)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Do You Remember? (${recall.heroName})",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                TextButton(onClick = onReviewHero) {
                    Text("Review")
                }
            }
            Text(
                text = recall.question.question,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            recall.question.options.forEachIndexed { idx, opt ->
                val isChosen = selectedOption == idx
                val isCorrect = idx == recall.question.correctIndex
                val bg = when {
                    selectedOption == null -> MaterialTheme.colorScheme.surface
                    isCorrect -> MaterialTheme.colorScheme.primaryContainer
                    isChosen -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                }
                val border = when {
                    selectedOption == null -> MaterialTheme.colorScheme.outlineVariant
                    isCorrect -> MaterialTheme.colorScheme.primary
                    isChosen -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = bg,
                    border = BorderStroke(1.dp, border),
                    onClick = {
                        if (selectedOption == null) selectedOption = idx
                    }
                ) {
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            }
            AnimatedVisibility(visible = selectedOption != null) {
                selectedOption?.let { chosen ->
                    Text(
                        text = if (chosen == recall.question.correctIndex) {
                            "Spot on! ${recall.question.explanation}"
                        } else {
                            "Good try! ${recall.question.explanation}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (chosen == recall.question.correctIndex) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )
                }
            }
        }
    }
}
