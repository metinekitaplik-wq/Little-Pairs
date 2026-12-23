package com.example.data

import com.example.data.local.CardEntity
import com.example.data.local.DeckEntity
import com.example.data.local.LittlePairsDao
import com.example.data.local.SettingsDataStore
import com.example.data.model.CardItem
import com.example.data.model.Deck
import com.example.data.model.GameSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

class LittlePairsRepository(
    private val dao: LittlePairsDao,
    private val settingsDataStore: SettingsDataStore
) {
    val decks: Flow<List<Deck>> = dao.observeDecks().map { list -> list.map { it.toModel() } }
    val cards: Flow<List<CardItem>> = dao.observeAllCards().map { list -> list.map { it.toModel() } }
    val settings: Flow<GameSettings> = settingsDataStore.settingsFlow

    suspend fun ensureSeeded() {
        if (dao.getDeckCount() == 0) {
            val (seedDecks, seedCards) = BuiltInDecks.createSeedData()
            dao.upsertDecks(seedDecks.map { DeckEntity.fromModel(it) })
            dao.upsertCards(seedCards.map { CardEntity.fromModel(it) })
        }
    }

    suspend fun updateSettings(transform: (GameSettings) -> GameSettings) {
        settingsDataStore.update(transform)
    }

    suspend fun createDeck(deck: Deck) {
        dao.upsertDeck(DeckEntity.fromModel(deck))
    }

    suspend fun renameDeck(deckId: String, newName: String) {
        dao.renameDeck(deckId, newName)
    }

    suspend fun deleteDeck(deckId: String) {
        val deckCards = dao.getCardsForDeck(deckId)
        dao.deleteDeckById(deckId)
        withContext(Dispatchers.IO) {
            deckCards.forEach { card ->
                card.photoPath?.let { path ->
                    runCatching { File(path).delete() }
                }
            }
        }
    }

    suspend fun addCards(newCards: List<CardItem>) {
        if (newCards.isEmpty()) return
        dao.upsertCards(newCards.map { CardEntity.fromModel(it) })
    }

    suspend fun updateCardLabel(cardId: String, label: String) {
        dao.updateCardLabel(cardId, label)
    }

    suspend fun deleteCard(cardId: String) {
        val existing = dao.getCardById(cardId)
        dao.deleteCardById(cardId)
        existing?.photoPath?.let { path ->
            withContext(Dispatchers.IO) {
                runCatching { File(path).delete() }
            }
        }
    }

    suspend fun reorderCards(reordered: List<CardItem>) {
        dao.upsertCards(reordered.map { CardEntity.fromModel(it) })
    }

    suspend fun importDeck(deck: Deck, importedCards: List<CardItem>) {
        dao.insertDeckWithCards(
            deck = DeckEntity.fromModel(deck),
            cards = importedCards.map { CardEntity.fromModel(it) }
        )
    }
}
