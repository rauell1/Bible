package com.scripturepath.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.scripturepath.app.data.db.BibleCharacterSeed
import com.scripturepath.app.data.learning.HeroLearningCatalog
import com.scripturepath.app.data.learning.QuizQuestion

private data class TaggedQuizQuestion(
    val heroName: String,
    val question: QuizQuestion
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FiveQuestionChallengeSheet(
    onDismiss: () -> Unit
) {
    val heroNameById = remember { BibleCharacterSeed.characters.associate { it.id to it.name } }
    val allQuestions = remember {
        HeroLearningCatalog.allPacks.flatMap { pack ->
            val name = heroNameById[pack.characterId] ?: "Bible Hero"
            pack.quiz.map { q -> TaggedQuizQuestion(heroName = name, question = q) }
        }
    }

    var roundSeed by remember { mutableIntStateOf(0) }
    val roundQuestions = remember(roundSeed) { allQuestions.shuffled().take(5) }
    val answers = remember(roundSeed) { mutableStateMapOf<Int, Int>() }

    val allDone = answers.size == roundQuestions.size && roundQuestions.isNotEmpty()
    val score = roundQuestions.indices.count { i -> answers[i] == roundQuestions[i].question.correctIndex }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(540.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item {
                Text(
                    text = "5-Question Bible Challenge",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Test your Bible knowledge across Genesis to Revelation.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (allDone) {
                item {
                    CelebrationBurstBanner(
                        visible = score >= 4,
                        message = "Great Job! Score: $score / ${roundQuestions.size}"
                    )
                }
            }

            roundQuestions.forEachIndexed { idx, item ->
                item(key = "q_${roundSeed}_$idx") {
                    val chosen = answers[idx]
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Q${idx + 1} • ${item.heroName}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = item.question.question,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            item.question.options.forEachIndexed { optIdx, optText ->
                                val isChosen = chosen == optIdx
                                val isCorrect = optIdx == item.question.correctIndex
                                val bg = when {
                                    chosen == null -> MaterialTheme.colorScheme.surface
                                    isCorrect -> MaterialTheme.colorScheme.primaryContainer
                                    isChosen -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
                                }
                                val border = when {
                                    chosen == null -> MaterialTheme.colorScheme.outlineVariant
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
                                        if (chosen == null) answers[idx] = optIdx
                                    }
                                ) {
                                    Text(
                                        text = optText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                    )
                                }
                            }
                            AnimatedVisibility(visible = chosen != null) {
                                if (chosen != null) {
                                    Text(
                                        text = if (chosen == item.question.correctIndex) {
                                            "Correct! ${item.question.explanation}"
                                        } else {
                                            "Not quite. ${item.question.explanation}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (chosen == item.question.correctIndex) {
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
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { roundSeed++ },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Shuffle, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("New 5 Questions")
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoryVerseFlashcardSheet(
    onDismiss: () -> Unit,
    onOpenHero: (Int) -> Unit
) {
    val heroNameById = remember { BibleCharacterSeed.characters.associate { it.id to it.name } }
    var deck by remember { mutableStateOf(HeroLearningCatalog.allPacks) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var hideWords by remember { mutableStateOf(false) }

    val currentPack = deck.getOrNull(currentIndex) ?: return
    val heroName = heroNameById[currentPack.characterId] ?: "Bible Hero"
    val displayedText = if (hideWords) {
        HeroLearningCatalog.maskMemoryVerse(currentPack.memoryVerseText)
    } else {
        currentPack.memoryVerseText
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Memory Verse Flashcards",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${currentIndex + 1} / ${deck.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.75f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${currentPack.memoryVerseRef} • $heroName",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Text(
                        text = "\"$displayedText\"",
                        style = MaterialTheme.typography.bodyLarge,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { hideWords = !hideWords },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (hideWords) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (hideWords) "Reveal" else "Practice")
                }
                FilledTonalButton(
                    onClick = {
                        deck = deck.shuffled()
                        currentIndex = 0
                        hideWords = false
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Shuffle, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Shuffle")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        currentIndex = if (currentIndex == 0) deck.lastIndex else currentIndex - 1
                        hideWords = false
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Previous")
                }
                Button(
                    onClick = {
                        currentIndex = (currentIndex + 1) % deck.size
                        hideWords = false
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Next Verse")
                }
            }

            FilledTonalButton(
                onClick = {
                    onDismiss()
                    onOpenHero(currentPack.characterId)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Open $heroName's Story")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
