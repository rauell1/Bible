package com.scripturepath.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.scripturepath.app.ScripturePathApp
import com.scripturepath.app.data.remote.VerseItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BibleBookInfo(val name: String, val chapters: Int, val testament: String)

data class BibleUiState(
    val selectedBook: BibleBookInfo = BibleCatalog.books.first(),
    val selectedChapter: Int = 1,
    val verses: List<VerseItem> = emptyList(),
    val translationName: String = "World English Bible",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isFromCache: Boolean = false,
    val bookmarkedRefs: Set<String> = emptySet(),
    val snackbarMessage: String? = null
)

class BibleViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as ScripturePathApp
    private val repo = app.repository

    private val _uiState = MutableStateFlow(BibleUiState())
    val uiState: StateFlow<BibleUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repo.observeBookmarkedReferences().collect { refs ->
                _uiState.update { it.copy(bookmarkedRefs = refs.toSet()) }
            }
        }
        loadChapter(BibleCatalog.books.first(), 1)
    }

    fun loadChapter(book: BibleBookInfo, chapter: Int, forceRefresh: Boolean = false) {
        val safeChapter = chapter.coerceIn(1, book.chapters)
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
            repo.getChapter(ref, forceRefresh = forceRefresh)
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

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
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
