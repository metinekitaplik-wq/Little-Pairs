package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface LittlePairsDao {
    @Query("SELECT * FROM decks ORDER BY sortOrder ASC, createdAt ASC")
    fun observeDecks(): Flow<List<DeckEntity>>

    @Query("SELECT * FROM cards ORDER BY sortOrder ASC, createdAt ASC")
    fun observeAllCards(): Flow<List<CardEntity>>

    @Query("SELECT COUNT(*) FROM decks")
    suspend fun getDeckCount(): Int

    @Query("SELECT * FROM cards WHERE deckId = :deckId")
    suspend fun getCardsForDeck(deckId: String): List<CardEntity>

    @Query("SELECT * FROM cards WHERE id = :cardId LIMIT 1")
    suspend fun getCardById(cardId: String): CardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDeck(deck: DeckEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDecks(decks: List<DeckEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCard(card: CardEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCards(cards: List<CardEntity>)

    @Query("UPDATE decks SET name = :name WHERE id = :deckId")
    suspend fun renameDeck(deckId: String, name: String)

    @Query("UPDATE cards SET label = :label, isCustomLabel = 1 WHERE id = :cardId")
    suspend fun updateCardLabel(cardId: String, label: String)

    @Query("DELETE FROM cards WHERE id = :cardId")
    suspend fun deleteCardById(cardId: String)

    @Query("DELETE FROM decks WHERE id = :deckId")
    suspend fun deleteDeckById(deckId: String)

    @Transaction
    suspend fun insertDeckWithCards(deck: DeckEntity, cards: List<CardEntity>) {
        upsertDeck(deck)
        if (cards.isNotEmpty()) {
            upsertCards(cards)
        }
    }
}
