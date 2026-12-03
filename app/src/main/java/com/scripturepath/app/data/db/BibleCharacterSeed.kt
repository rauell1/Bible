package com.scripturepath.app.data.db

object BibleCharacterSeed {
    val characters: List<CharacterEntity> = (
        OldTestamentPart1Seed.characters +
            OldTestamentPart2Seed.characters +
            OldTestamentPart3Seed.characters +
            NewTestamentSeed.characters
        ).mapIndexed { index, character ->
        character.copy(sortOrder = index + 1)
    }
}
