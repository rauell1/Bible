package com.scripturepath.app.data.learning

object HeroLearningCatalog {
    val allPacks: List<HeroLearningPack> by lazy {
        OldTestamentLearningData.packs + NewTestamentLearningData.packs
    }

    val byCharacterId: Map<Int, HeroLearningPack> by lazy {
        allPacks.associateBy { it.characterId }
    }

    fun getPack(characterId: Int): HeroLearningPack? = byCharacterId[characterId]

    /**
     * Masks roughly every third meaningful word with underscores for active memory verse recall.
     */
    fun maskMemoryVerse(verseText: String): String {
        val words = verseText.split(" ")
        return words.mapIndexed { index, word ->
            val cleanLen = word.count { it.isLetter() }
            if (cleanLen >= 4 && index % 3 == 2) {
                val trailingPunct = word.takeLastWhile { !it.isLetterOrDigit() }
                val leadingPunct = word.takeWhile { !it.isLetterOrDigit() }
                "${leadingPunct}_____${trailingPunct}"
            } else {
                word
            }
        }.joinToString(" ")
    }
}
