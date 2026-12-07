package com.scripturepath.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.scripturepath.app.ScripturePathApp
import com.scripturepath.app.data.db.BibleCharacterSeed
import com.scripturepath.app.data.db.CharacterEntity
import com.scripturepath.app.data.db.HeroLearningEntity
import com.scripturepath.app.data.learning.HeroLearningCatalog
import com.scripturepath.app.data.learning.HeroLearningPack
import com.scripturepath.app.data.remote.VerseItem
import com.scripturepath.app.ui.components.VerseHighlightPalette
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ConnectedHeroItem(
    val id: Int,
    val name: String
)

data class StoryUiState(
    val character: CharacterEntity? = null,
    val learningPack: HeroLearningPack? = null,
    val learningProgress: HeroLearningEntity = HeroLearningEntity(characterId = 0),
    val connectedHeroes: List<ConnectedHeroItem> = emptyList(),
    val nextCharacterId: Int? = null,
    val nextCharacterName: String? = null,
    val activeChapterRef: String = "",
    val verses: List<VerseItem> = emptyList(),
    val translationName: String = "World English Bible",
    val isLoadingChapter: Boolean = false,
    val chapterError: String? = null,
    val isFromCache: Boolean = false,
    val elapsedSeconds: Int = 0,
    val isTimerRunning: Boolean = true,
    val translationCode: String = "web",
    val ttsSpeechRate: Float = 1.0f,
    val bookmarkedRefs: Set<String> = emptySet(),
    val highlights: Map<String, String> = emptyMap(),
    val snackbarMessage: String? = null
)

class StoryViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as ScripturePathApp
    private val repo = app.repository
    private val prefs = app.preferences

    private val _uiState = MutableStateFlow(StoryUiState())
    val uiState: StateFlow<StoryUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var characterJob: Job? = null
    private var learningJob: Job? = null
    private var currentCharacterId: Int? = null
    private var unsavedSeconds: Int = 0

    private val heroNameById: Map<Int, String> by lazy {
        BibleCharacterSeed.characters.associate { it.id to it.name }
    }

    init {
        viewModelScope.launch {
            repo.observeBookmarkedReferences().collect { refs ->
                _uiState.update { it.copy(bookmarkedRefs = refs.toSet()) }
            }
        }
        viewModelScope.launch {
            repo.observeVerseHighlights().collect { list ->
                _uiState.update { it.copy(highlights = list.associate { h -> h.reference to h.colorName }) }
            }
        }
        viewModelScope.launch {
            prefs.settingsFlow.collect { settings ->
                _uiState.update {
                    it.copy(
                        translationCode = settings.bibleTranslation,
                        ttsSpeechRate = settings.ttsSpeechRate
                    )
                }
            }
        }
    }

    fun loadCharacter(characterId: Int) {
        if (currentCharacterId == characterId && _uiState.value.character != null) return
        currentCharacterId = characterId
        characterJob?.cancel()
        learningJob?.cancel()

        val pack = HeroLearningCatalog.getPack(characterId)
        val connected = pack?.connectedHeroIds.orEmpty().mapNotNull { id ->
            heroNameById[id]?.let { name -> ConnectedHeroItem(id = id, name = name) }
        }

        _uiState.update {
            it.copy(
                learningPack = pack,
                learningProgress = HeroLearningEntity(characterId = characterId),
                connectedHeroes = connected,
                verses = emptyList(),
                chapterError = null,
                activeChapterRef = "",
                nextCharacterId = null,
                nextCharacterName = null
            )
        }

        characterJob = viewModelScope.launch {
            repo.observeCharacter(characterId).collect { character ->
                if (character != null) {
                    val next = repo.getNextCharacterAfter(character.sortOrder)
                    _uiState.update {
                        it.copy(
                            character = character,
                            nextCharacterId = next?.id,
                            nextCharacterName = next?.name,
                            activeChapterRef = it.activeChapterRef.ifBlank { character.bookAndChapter }
                        )
                    }
                    if (_uiState.value.verses.isEmpty() && !_uiState.value.isLoadingChapter) {
                        fetchChapter(character.bookAndChapter)
                    }
                }
            }
        }

        learningJob = viewModelScope.launch {
            repo.observeHeroLearning(characterId).collect { saved ->
                _uiState.update {
                    it.copy(
                        learningProgress = saved ?: HeroLearningEntity(characterId = characterId)
                    )
                }
            }
        }

        startTimer()
    }

    fun fetchChapter(reference: String, forceRefresh: Boolean = false) {
        val cleanRef = reference.trim()
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    activeChapterRef = cleanRef,
                    isLoadingChapter = true,
                    chapterError = null
                )
            }
            repo.getChapter(
                reference = cleanRef,
                translationCode = _uiState.value.translationCode,
                forceRefresh = forceRefresh
            )
                .onSuccess { result ->
                    _uiState.update {
                        it.copy(
                            activeChapterRef = result.reference,
                            verses = result.verses,
                            translationName = result.translationName,
                            isFromCache = result.isFromCache,
                            isLoadingChapter = false,
                            snackbarMessage = if (forceRefresh) "Updated ${result.reference} offline copy" else it.snackbarMessage
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingChapter = false,
                            chapterError = err.localizedMessage ?: "Could not load Bible chapter."
                        )
                    }
                }
        }
    }

    fun saveReflection(note: String) {
        val charId = currentCharacterId ?: return
        viewModelScope.launch {
            repo.saveReflectionNote(charId, note)
            _uiState.update { it.copy(snackbarMessage = "Reflection saved to your journal") }
        }
    }

    fun recordQuizScore(score: Int, total: Int) {
        val charId = currentCharacterId ?: return
        viewModelScope.launch {
            repo.recordQuizResult(charId, score, total)
            val mastered = total > 0 && score >= total - 1 && score >= 2
            _uiState.update {
                it.copy(
                    snackbarMessage = if (mastered) {
                        "Hero mastered! You scored $score/$total."
                    } else {
                        "Quiz finished: $score/$total. Review and try again to master!"
                    }
                )
            }
        }
    }

    fun toggleVerseMemorized() {
        val charId = currentCharacterId ?: return
        viewModelScope.launch {
            val memorized = repo.toggleVerseMemorized(charId)
            _uiState.update {
                it.copy(
                    snackbarMessage = if (memorized) "Memory verse marked memorized!" else "Memory verse unmarked"
                )
            }
        }
    }

    fun toggleTimer() {
        val running = !_uiState.value.isTimerRunning
        _uiState.update { it.copy(isTimerRunning = running) }
        if (running) startTimer() else pauseAndFlush()
    }

    fun toggleCompleted() {
        val char = _uiState.value.character ?: return
        viewModelScope.launch {
            val newState = !char.isCompleted
            repo.setCharacterCompleted(char.id, newState)
            _uiState.update {
                it.copy(
                    snackbarMessage = if (newState) "Marked ${char.name} complete!" else "Marked ${char.name} unread"
                )
            }
        }
    }

    fun bookmarkVerse(reference: String, text: String) {
        viewModelScope.launch {
            val saved = repo.toggleBookmark(reference = reference, verseText = text)
            _uiState.update {
                it.copy(
                    snackbarMessage = if (saved) "Saved $reference to bookmarks" else "Removed $reference from bookmarks"
                )
            }
        }
    }

    fun cycleHighlight(reference: String) {
        val nextColor = VerseHighlightPalette.nextColor(_uiState.value.highlights[reference])
        viewModelScope.launch {
            repo.setVerseHighlight(reference, nextColor)
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun startTimer() {
        if (timerJob?.isActive == true) return
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                if (_uiState.value.isTimerRunning) {
                    unsavedSeconds++
                    _uiState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                    if (unsavedSeconds >= 15) {
                        flushSeconds()
                    }
                }
            }
        }
    }

    private fun pauseAndFlush() {
        timerJob?.cancel()
        timerJob = null
        viewModelScope.launch { flushSeconds() }
    }

    private suspend fun flushSeconds() {
        if (unsavedSeconds > 0) {
            val toSave = unsavedSeconds
            unsavedSeconds = 0
            repo.recordReadingSeconds(
                seconds = toSave,
                characterId = currentCharacterId,
                chapterRef = _uiState.value.activeChapterRef.ifBlank { _uiState.value.character?.bookAndChapter }
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        if (unsavedSeconds > 0) {
            val toSave = unsavedSeconds
            unsavedSeconds = 0
            app.applicationScope.launch {
                repo.recordReadingSeconds(
                    seconds = toSave,
                    characterId = currentCharacterId,
                    chapterRef = _uiState.value.activeChapterRef.ifBlank { _uiState.value.character?.bookAndChapter }
                )
            }
        }
    }
}
