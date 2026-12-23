package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.BuiltInArtKey
import com.example.data.model.CardItem
import com.example.data.model.Deck
import com.example.data.model.DeckKind

@Entity(tableName = "decks")
data class DeckEntity(
    @PrimaryKey val id: String,
    val name: String,
    val accentColorArgb: Long,
    val kind: String,
    val isSystem: Boolean,
    val sortOrder: Int,
    val createdAt: Long
) {
    fun toModel(): Deck = Deck(
        id = id,
        name = name,
        accentColorArgb = accentColorArgb,
        kind = DeckKind.fromName(kind),
        isSystem = isSystem,
        sortOrder = sortOrder,
        createdAt = createdAt
    )

    companion object {
        fun fromModel(deck: Deck): DeckEntity = DeckEntity(
            id = deck.id,
            name = deck.name,
            accentColorArgb = deck.accentColorArgb,
            kind = deck.kind.name,
            isSystem = deck.isSystem,
            sortOrder = deck.sortOrder,
            createdAt = deck.createdAt
        )
    }
}

@Entity(
    tableName = "cards",
    foreignKeys = [
        ForeignKey(
            entity = DeckEntity::class,
            parentColumns = ["id"],
            childColumns = ["deckId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["deckId"])]
)
data class CardEntity(
    @PrimaryKey val id: String,
    val deckId: String,
    val sortOrder: Int,
    val label: String,
    val isCustomLabel: Boolean,
    val bgColorArgb: Long,
    val artKey: String?,
    val photoPath: String?,
    val createdAt: Long
) {
    fun toModel(): CardItem = CardItem(
        id = id,
        deckId = deckId,
        sortOrder = sortOrder,
        label = label,
        isCustomLabel = isCustomLabel,
        bgColorArgb = bgColorArgb,
        artKey = BuiltInArtKey.fromId(artKey),
        photoPath = photoPath,
        createdAt = createdAt
    )

    companion object {
        fun fromModel(card: CardItem): CardEntity = CardEntity(
            id = card.id,
            deckId = card.deckId,
            sortOrder = card.sortOrder,
            label = card.label,
            isCustomLabel = card.isCustomLabel,
            bgColorArgb = card.bgColorArgb,
            artKey = card.artKey?.id,
            photoPath = card.photoPath,
            createdAt = card.createdAt
        )
    }
}
