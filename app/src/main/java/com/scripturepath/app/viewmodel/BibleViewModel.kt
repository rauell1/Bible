package com.scripturepath.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.scripturepath.app.ScripturePathApp
import com.scripturepath.app.data.db.BibleCharacterSeed
import com.scripturepath.app.data.learning.HeroLearningCatalog
import com.scripturepath.app.data.remote.VerseItem
import com.scripturepath.app.ui.components.VerseHighlightPalette
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BibleBookInfo(val name: String, val chapters: Int, val testament: String)

data class GlobalSearchResult(
    val title: String,
    val subtitle: String,
    val category: String,
    val heroId: Int? = null
)

data class BibleUiState(
    val selectedBook: BibleBookInfo = BibleCatalog.books.first(),
    val selectedChapter: Int = 1,
    val translationCode: String = "web",
    val ttsSpeechRate: Float = 1.0f,
    val verses: List<VerseItem> = emptyList(),
    val translationName: String = "World English Bible",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isFromCache: Boolean = false,
    val elapsedSeconds: Int = 0,
    val isTimerRunning: Boolean = false,
    val bookmarkedRefs: Set<String> = emptySet(),
    val highlights: Map<String, String> = emptyMap(),
    val searchResults: List<GlobalSearchResult> = emptyList(),
    val isSearching: Boolean = false,
    val snackbarMessage: String? = null
)

class BibleViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as ScripturePathApp
    private val repo = app.repository
    private val prefs = app.preferences

    private val _uiState = MutableStateFlow(BibleUiState())
    val uiState: StateFlow<BibleUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var unsavedSeconds: Int = 0
    private var initialized = false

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
                val prevTrans = _uiState.value.translationCode
                _uiState.update {
                    it.copy(
                        translationCode = settings.bibleTranslation,
                        ttsSpeechRate = settings.ttsSpeechRate
                    )
                }
                if (!initialized || prevTrans != settings.bibleTranslation) {
                    initialized = true
                    loadChapter(
                        _uiState.value.selectedBook,
                        _uiState.value.selectedChapter,
                        translationOverride = settings.bibleTranslation
                    )
                }
            }
        }
    }

    fun onScreenVisible(visible: Boolean) {
        if (visible) {
            if (!_uiState.value.isTimerRunning) {
                _uiState.update { it.copy(isTimerRunning = true) }
                startTimer()
            }
        } else {
            if (_uiState.value.isTimerRunning) {
                _uiState.update { it.copy(isTimerRunning = false) }
                pauseAndFlush()
            }
        }
    }

    fun toggleTimer() {
        val running = !_uiState.value.isTimerRunning
        _uiState.update { it.copy(isTimerRunning = running) }
        if (running) startTimer() else pauseAndFlush()
    }

    fun setTranslation(code: String) {
        viewModelScope.launch {
            prefs.setBibleTranslation(code)
        }
    }

    fun loadChapter(
        book: BibleBookInfo,
        chapter: Int,
        forceRefresh: Boolean = false,
        translationOverride: String? = null
    ) {
        val safeChapter = chapter.coerceIn(1, book.chapters)
        val trans = translationOverride ?: _uiState.value.translationCode
        _uiState.update {
            it.copy(
                selectedBook = book,
                selectedChapter = safeChapter,
                isLoading = true,
                error = null
            )
        }
        viewModelScope.launch {
            val ref = "${book.name} $safeChapter"
            repo.getChapter(ref, translationCode = trans, forceRefresh = forceRefresh)
                .onSuccess { res ->
                    _uiState.update {
                        it.copy(
                            verses = res.verses,
                            translationName = res.translationName,
                            isFromCache = res.isFromCache,
                            isLoading = false,
                            snackbarMessage = if (forceRefresh) "Updated $ref offline copy" else it.snackbarMessage
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = err.localizedMessage ?: "Failed to load $ref"
                        )
                    }
                }
        }
    }

    fun refreshCurrentChapter() {
        val state = _uiState.value
        loadChapter(state.selectedBook, state.selectedChapter, forceRefresh = true)
    }

    fun bookmarkVerse(verse: VerseItem) {
        val state = _uiState.value
        val ref = "${state.selectedBook.name} ${state.selectedChapter}:${verse.verse}"
        viewModelScope.launch {
            val saved = repo.toggleBookmark(reference = ref, verseText = verse.text)
            _uiState.update {
                it.copy(
                    snackbarMessage = if (saved) "Saved $ref to bookmarks" else "Removed $ref from bookmarks"
                )
            }
        }
    }

    fun cycleHighlight(verse: VerseItem) {
        val state = _uiState.value
        val ref = "${state.selectedBook.name} ${state.selectedChapter}:${verse.verse}"
        val nextColor = VerseHighlightPalette.nextColor(state.highlights[ref])
        viewModelScope.launch {
            repo.setVerseHighlight(ref, nextColor)
        }
    }

    fun runGlobalSearch(query: String) {
        val q = query.trim()
        if (q.length < 2) {
            _uiState.update { it.copy(searchResults = emptyList(), isSearching = false) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true) }
            val results = mutableListOf<GlobalSearchResult>()

            // Search all 40 hero biographies
            BibleCharacterSeed.characters.forEach { hero ->
                if (
                    hero.name.contains(q, ignoreCase = true) ||
                    hero.title.contains(q, ignoreCase = true) ||
                    hero.simpleStory.contains(q, ignoreCase = true) ||
                    hero.lifeLesson.contains(q, ignoreCase = true)
                ) {
                    results.add(
                        GlobalSearchResult(
                            title = "${hero.name} (${hero.bookAndChapter})",
                            subtitle = hero.summary,
                            category = "Hero Story",
                            heroId = hero.id
                        )
                    )
                }
            }

            // Search all 40 memory verses
            HeroLearningCatalog.allPacks.forEach { pack ->
                if (
                    pack.memoryVerseText.contains(q, ignoreCase = true) ||
                    pack.memoryVerseRef.contains(q, ignoreCase = true)
                ) {
                    results.add(
                        GlobalSearchResult(
                            title = pack.memoryVerseRef,
                            subtitle = pack.memoryVerseText,
                            category = "Memory Verse",
                            heroId = pack.characterId
                        )
                    )
                }
            }

            // Search offline cached unedited Bible chapters
            repo.searchOfflineCachedVerses(q, limit = 15).forEach { (ref, text) ->
                results.add(
                    GlobalSearchResult(
                        title = ref,
                        subtitle = text,
                        category = "Offline Bible"
                    )
                )
            }

            _uiState.update { it.copy(searchResults = results.take(35), isSearching = false) }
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
            val state = _uiState.value
            repo.recordReadingSeconds(
                seconds = toSave,
                chapterRef = "${state.selectedBook.name} ${state.selectedChapter}"
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        if (unsavedSeconds > 0) {
            val toSave = unsavedSeconds
            unsavedSeconds = 0
            val state = _uiState.value
            app.applicationScope.launch {
                repo.recordReadingSeconds(
                    seconds = toSave,
                    chapterRef = "${state.selectedBook.name} ${state.selectedChapter}"
                )
            }
        }
    }
}

object BibleCatalog {
    val books: List<BibleBookInfo> = listOf(
        // Old Testament (39)
        BibleBookInfo("Genesis", 50, "OT"), BibleBookInfo("Exodus", 40, "OT"),
        BibleBookInfo("Leviticus", 27, "OT"), BibleBookInfo("Numbers", 36, "OT"),
        BibleBookInfo("Deuteronomy", 34, "OT"), BibleBookInfo("Joshua", 24, "OT"),
        BibleBookInfo("Judges", 21, "OT"), BibleBookInfo("Ruth", 4, "OT"),
        BibleBookInfo("1 Samuel", 31, "OT"), BibleBookInfo("2 Samuel", 24, "OT"),
        BibleBookInfo("1 Kings", 22, "OT"), BibleBookInfo("2 Kings", 25, "OT"),
        BibleBookInfo("1 Chronicles", 29, "OT"), BibleBookInfo("2 Chronicles", 36, "OT"),
        BibleBookInfo("Ezra", 10, "OT"), BibleBookInfo("Nehemiah", 13, "OT"),
        BibleBookInfo("Esther", 10, "OT"), BibleBookInfo("Job", 42, "OT"),
        BibleBookInfo("Psalms", 150, "OT"), BibleBookInfo("Proverbs", 31, "OT"),
        BibleBookInfo("Ecclesiastes", 12, "OT"), BibleBookInfo("Song of Solomon", 8, "OT"),
        BibleBookInfo("Isaiah", 66, "OT"), BibleBookInfo("Jeremiah", 52, "OT"),
        BibleBookInfo("Lamentations", 5, "OT"), BibleBookInfo("Ezekiel", 48, "OT"),
        BibleBookInfo("Daniel", 12, "OT"), BibleBookInfo("Hosea", 14, "OT"),
        BibleBookInfo("Joel", 3, "OT"), BibleBookInfo("Amos", 9, "OT"),
        BibleBookInfo("Obadiah", 1, "OT"), BibleBookInfo("Jonah", 4, "OT"),
        BibleBookInfo("Micah", 7, "OT"), BibleBookInfo("Nahum", 3, "OT"),
        BibleBookInfo("Habakkuk", 3, "OT"), BibleBookInfo("Zephaniah", 3, "OT"),
        BibleBookInfo("Haggai", 2, "OT"), BibleBookInfo("Zechariah", 14, "OT"),
        BibleBookInfo("Malachi", 4, "OT"),
        // New Testament (27)
        BibleBookInfo("Matthew", 28, "NT"), BibleBookInfo("Mark", 16, "NT"),
        BibleBookInfo("Luke", 24, "NT"), BibleBookInfo("John", 21, "NT"),
        BibleBookInfo("Acts", 28, "NT"), BibleBookInfo("Romans", 16, "NT"),
        BibleBookInfo("1 Corinthians", 16, "NT"), BibleBookInfo("2 Corinthians", 13, "NT"),
        BibleBookInfo("Galatians", 6, "NT"), BibleBookInfo("Ephesians", 6, "NT"),
        BibleBookInfo("Philippians", 4, "NT"), BibleBookInfo("Colossians", 4, "NT"),
        BibleBookInfo("1 Thessalonians", 5, "NT"), BibleBookInfo("2 Thessalonians", 3, "NT"),
        BibleBookInfo("1 Timothy", 6, "NT"), BibleBookInfo("2 Timothy", 4, "NT"),
        BibleBookInfo("Titus", 3, "NT"), BibleBookInfo("Philemon", 1, "NT"),
        BibleBookInfo("Hebrews", 13, "NT"), BibleBookInfo("James", 5, "NT"),
        BibleBookInfo("1 Peter", 5, "NT"), BibleBookInfo("2 Peter", 3, "NT"),
        BibleBookInfo("1 John", 5, "NT"), BibleBookInfo("2 John", 1, "NT"),
        BibleBookInfo("3 John", 1, "NT"), BibleBookInfo("Jude", 1, "NT"),
        BibleBookInfo("Revelation", 22, "NT")
    )
}
