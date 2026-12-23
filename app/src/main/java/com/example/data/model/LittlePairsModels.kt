package com.example.data.model

enum class GridSize(val cardCount: Int, val subtitle: String) {
    FOUR(4, "2×2"),
    SIX(6, "2×3"),
    EIGHT(8, "2×4"),
    TWELVE(12, "3×4");

    companion object {
        fun fromCount(count: Int): GridSize = entries.firstOrNull { it.cardCount == count } ?: SIX
    }
}

enum class PlayMode {
    CLASSIC,
    OPEN;

    companion object {
        fun fromName(name: String?): PlayMode = entries.firstOrNull { it.name == name } ?: CLASSIC
    }
}

enum class SpeechLang(val code: String, val displayName: String) {
    EN_US("en-US", "English (US)"),
    TR_TR("tr-TR", "Türkçe (TR)"),
    ES_ES("es-ES", "Español (ES)"),
    FR_FR("fr-FR", "Français (FR)"),
    DE_DE("de-DE", "Deutsch (DE)");

    companion object {
        fun fromCode(code: String?): SpeechLang = entries.firstOrNull { it.code == code } ?: EN_US
    }
}

enum class DeckKind {
    BUILTIN,
    FAMILY,
    CUSTOM;

    companion object {
        fun fromName(name: String?): DeckKind = entries.firstOrNull { it.name == name } ?: CUSTOM
    }
}

enum class BuiltInArtKey(val id: String) {
    LION("lion"),
    ELEPHANT("elephant"),
    CAT("cat"),
    DOG("dog"),
    DUCK("duck"),
    FROG("frog"),
    MONKEY("monkey"),
    PANDA("panda"),
    OWL("owl"),
    RABBIT("rabbit"),
    HAPPY("happy"),
    SAD("sad"),
    ANGRY("angry"),
    SURPRISED("surprised"),
    SLEEPY("sleepy"),
    SCARED("scared"),
    SILLY("silly"),
    PROUD("proud");

    companion object {
        fun fromId(id: String?): BuiltInArtKey? = entries.firstOrNull { it.id == id }
    }
}

data class GameSettings(
    val activeDeckId: String = "deck-animals",
    val gridSize: GridSize = GridSize.SIX,
    val playMode: PlayMode = PlayMode.CLASSIC,
    val quickPeek: Boolean = true,
    val showLabels: Boolean = false,
    val soundEnabled: Boolean = true,
    val voiceEnabled: Boolean = false,
    val speechLang: SpeechLang = SpeechLang.EN_US
)

data class Deck(
    val id: String,
    val name: String,
    val accentColorArgb: Long,
    val kind: DeckKind,
    val isSystem: Boolean,
    val sortOrder: Int,
    val createdAt: Long
)

data class CardItem(
    val id: String,
    val deckId: String,
    val sortOrder: Int,
    val label: String,
    val isCustomLabel: Boolean,
    val bgColorArgb: Long,
    val artKey: BuiltInArtKey?,
    val photoPath: String?,
    val createdAt: Long
)

data class BoardTile(
    val uid: String,
    val pairId: String,
    val card: CardItem
)
