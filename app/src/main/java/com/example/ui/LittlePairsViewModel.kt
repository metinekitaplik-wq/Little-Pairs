package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundSynthesizer
import com.example.audio.VoiceSpeaker
import com.example.data.BuiltInDecks
import com.example.data.LittlePairsRepository
import com.example.data.local.LittlePairsDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.model.BoardTile
import com.example.data.model.CardItem
import com.example.data.model.Deck
import com.example.data.model.DeckKind
import com.example.data.model.GameSettings
import com.example.data.model.GridSize
import com.example.data.model.PlayMode
import com.example.data.model.SpeechLang
import com.example.media.DeckTransferManager
import com.example.media.PhotoProcessor
import com.example.ui.theme.CardPastelPalette
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class RoundState(
    val tiles: List<BoardTile> = emptyList(),
    val selectedUids: Set<String> = emptySet(),
    val matchedPairIds: Set<String> = emptySet(),
    val justMatchedPairId: String? = null,
    val isPeeking: Boolean = false,
    val isLocked: Boolean = false,
    val roundComplete: Boolean = false,
    val peekCycle: Int = 0
)

data class StudioUiState(
    val open: Boolean = false,
    val includePrintBacks: Boolean = true,
    val isProcessing: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

data class LittlePairsUiState(
    val isReady: Boolean = false,
    val decks: List<Deck> = emptyList(),
    val allCards: List<CardItem> = emptyList(),
    val settings: GameSettings = GameSettings(),
    val round: RoundState = RoundState(),
    val studio: StudioUiState = StudioUiState()
) {
    val activeDeck: Deck?
        get() = decks.firstOrNull { it.id == settings.activeDeckId } ?: decks.firstOrNull()

    val activeDeckCards: List<CardItem>
        get() {
            val deckId = activeDeck?.id ?: return emptyList()
            return allCards.filter { it.deckId == deckId }.sortedBy { it.sortOrder }
        }

    val cardCounts: Map<String, Int>
        get() = allCards.groupingBy { it.deckId }.eachCount()
}

class LittlePairsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LittlePairsRepository(
        dao = LittlePairsDatabase.getInstance(application).dao(),
        settingsDataStore = SettingsDataStore(application)
    )
    private val sound = SoundSynthesizer()
    private val voice = VoiceSpeaker(application)

    private val isReadyFlow = MutableStateFlow(false)
    private val roundFlow = MutableStateFlow(RoundState())
    private val studioFlow = MutableStateFlow(StudioUiState())

    private var peekJob: Job? = null
    private var mismatchJob: Job? = null
    private var sparkleJob: Job? = null
    private var completeJob: Job? = null

    private data class CoreData(
        val ready: Boolean,
        val decks: List<Deck>,
        val cards: List<CardItem>,
        val settings: GameSettings
    )

    private val coreDataFlow = combine(
        isReadyFlow,
        repository.decks,
        repository.cards,
        repository.settings
    ) { ready, decks, cards, settings ->
        CoreData(ready, decks, cards, settings)
    }

    val uiState: StateFlow<LittlePairsUiState> = combine(
        coreDataFlow,
        roundFlow,
        studioFlow
    ) { core, round, studio ->
        LittlePairsUiState(
            isReady = core.ready,
            decks = core.decks,
            allCards = core.cards,
            settings = core.settings,
            round = round,
            studio = studio
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LittlePairsUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            isReadyFlow.value = true
        }

        // Automatically start a fresh round whenever active deck composition, grid size, mode, or peek preference changes
        viewModelScope.launch {
            coreDataFlow
                .distinctUntilChanged { old, new ->
                    val oldDeckId = old.decks.firstOrNull { it.id == old.settings.activeDeckId }?.id
                        ?: old.decks.firstOrNull()?.id
                    val newDeckId = new.decks.firstOrNull { it.id == new.settings.activeDeckId }?.id
                        ?: new.decks.firstOrNull()?.id
                    val oldCardIds = old.cards.filter { it.deckId == oldDeckId }.map { it.id }
                    val newCardIds = new.cards.filter { it.deckId == newDeckId }.map { it.id }

                    old.ready == new.ready &&
                        oldDeckId == newDeckId &&
                        oldCardIds == newCardIds &&
                        old.settings.gridSize == new.settings.gridSize &&
                        old.settings.playMode == new.settings.playMode &&
                        old.settings.quickPeek == new.settings.quickPeek
                }
                .collect { core ->
                    if (!core.ready) return@collect
                    val activeDeckId = core.decks.firstOrNull { it.id == core.settings.activeDeckId }?.id
                        ?: core.decks.firstOrNull()?.id
                    val deckCards = core.cards.filter { it.deckId == activeDeckId }.sortedBy { it.sortOrder }
                    startNewRoundInternal(deckCards, core.settings)
                }
        }
    }

    fun startNewRound() {
        val state = uiState.value
        startNewRoundInternal(state.activeDeckCards, state.settings)
    }

    private fun startNewRoundInternal(deckCards: List<CardItem>, settings: GameSettings) {
        cancelRoundTimers()
        voice.stop()

        val tiles = buildRoundTiles(deckCards, settings.gridSize.cardCount)
        val shouldPeek = tiles.isNotEmpty() && settings.playMode == PlayMode.CLASSIC && settings.quickPeek

        roundFlow.update { current ->
            RoundState(
                tiles = tiles,
                selectedUids = emptySet(),
                matchedPairIds = emptySet(),
                justMatchedPairId = null,
                isPeeking = shouldPeek,
                isLocked = shouldPeek,
                roundComplete = false,
                peekCycle = current.peekCycle + 1
            )
        }

        if (shouldPeek) {
            peekJob = viewModelScope.launch {
                delay(QUICK_PEEK_MS)
                roundFlow.update { it.copy(isPeeking = false, isLocked = false) }
            }
        }
    }

    fun onTileTapped(tile: BoardTile) {
        val state = uiState.value
        val round = state.round
        if (state.studio.open || round.isLocked || round.isPeeking || round.roundComplete) return
        if (tile.pairId in round.matchedPairIds || tile.uid in round.selectedUids) return

        val spokenLabel = BuiltInDecks.displayLabel(tile.card, state.settings.speechLang)
        sound.playFlip(state.settings.soundEnabled)
        voice.speak(spokenLabel, state.settings.speechLang, state.settings.voiceEnabled)

        if (round.selectedUids.isEmpty()) {
            roundFlow.update { it.copy(selectedUids = setOf(tile.uid)) }
            return
        }

        val firstUid = round.selectedUids.first()
        val firstTile = round.tiles.firstOrNull { it.uid == firstUid }
        if (firstTile == null) {
            roundFlow.update { it.copy(selectedUids = setOf(tile.uid)) }
            return
        }

        if (firstTile.pairId == tile.pairId) {
            // Warm match feedback!
            val updatedMatched = round.matchedPairIds + tile.pairId
            val totalPairs = round.tiles.size / 2

            roundFlow.update {
                it.copy(
                    matchedPairIds = updatedMatched,
                    selectedUids = emptySet(),
                    justMatchedPairId = tile.pairId
                )
            }
            sound.playMatch(state.settings.soundEnabled)

            sparkleJob?.cancel()
            sparkleJob = viewModelScope.launch {
                delay(SPARKLE_DURATION_MS)
                roundFlow.update { it.copy(justMatchedPairId = null) }
            }

            if (updatedMatched.size >= totalPairs && totalPairs > 0) {
                roundFlow.update { it.copy(isLocked = true) }
                completeJob?.cancel()
                completeJob = viewModelScope.launch {
                    delay(680L)
                    roundFlow.update { it.copy(roundComplete = true, isLocked = false) }
                    sound.playCelebration(uiState.value.settings.soundEnabled)
                }
            }
        } else {
            // Non-match: hold gently for 1100ms while locking taps, then smoothly flip back (no buzzers!)
            roundFlow.update {
                it.copy(
                    selectedUids = setOf(firstTile.uid, tile.uid),
                    isLocked = true
                )
            }
            mismatchJob?.cancel()
            mismatchJob = viewModelScope.launch {
                delay(MISMATCH_HOLD_MS)
                roundFlow.update { it.copy(selectedUids = emptySet(), isLocked = false) }
            }
        }
    }

    fun openParentStudio() {
        sound.playUnlock(uiState.value.settings.soundEnabled)
        studioFlow.update { it.copy(open = true, statusMessage = null, errorMessage = null) }
    }

    fun closeParentStudio() {
        studioFlow.update { it.copy(open = false, statusMessage = null, errorMessage = null) }
    }

    fun clearStudioBanner() {
        studioFlow.update { it.copy(statusMessage = null, errorMessage = null) }
    }

    fun togglePrintBacks() {
        studioFlow.update { it.copy(includePrintBacks = !it.includePrintBacks) }
    }

    fun selectActiveDeck(deckId: String) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(activeDeckId = deckId) }
        }
    }

    fun setGridSize(size: GridSize) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(gridSize = size) }
        }
    }

    fun setPlayMode(mode: PlayMode) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(playMode = mode) }
        }
    }

    fun toggleQuickPeek() {
        viewModelScope.launch {
            repository.updateSettings { it.copy(quickPeek = !it.quickPeek) }
        }
    }

    fun toggleShowLabels() {
        viewModelScope.launch {
            repository.updateSettings { it.copy(showLabels = !it.showLabels) }
        }
    }

    fun toggleSoundEnabled() {
        viewModelScope.launch {
            repository.updateSettings { it.copy(soundEnabled = !it.soundEnabled) }
        }
    }

    fun toggleVoiceEnabled() {
        viewModelScope.launch {
            repository.updateSettings { it.copy(voiceEnabled = !it.voiceEnabled) }
        }
    }

    fun setSpeechLang(lang: SpeechLang) {
        viewModelScope.launch {
            repository.updateSettings { it.copy(speechLang = lang) }
        }
    }

    fun createDeck(name: String) {
        val trimmed = name.trim().take(32)
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            val currentDecks = uiState.value.decks
            val nextOrder = (currentDecks.maxOfOrNull { it.sortOrder } ?: -1) + 1
            val accent = BuiltInDecks.DECK_ACCENT_COLORS[currentDecks.size % BuiltInDecks.DECK_ACCENT_COLORS.size]
            val newDeck = Deck(
                id = "deck-custom-${UUID.randomUUID()}",
                name = trimmed,
                accentColorArgb = accent,
                kind = DeckKind.CUSTOM,
                isSystem = false,
                sortOrder = nextOrder,
                createdAt = System.currentTimeMillis()
            )
            repository.createDeck(newDeck)
            repository.updateSettings { it.copy(activeDeckId = newDeck.id) }
            studioFlow.update {
                it.copy(statusMessage = "Created \"${newDeck.name}\" deck.", errorMessage = null)
            }
        }
    }

    fun renameDeck(deckId: String, newName: String) {
        val trimmed = newName.trim().take(32)
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            repository.renameDeck(deckId, trimmed)
            studioFlow.update { it.copy(statusMessage = "Renamed deck to \"$trimmed\".", errorMessage = null) }
        }
    }

    fun deleteDeck(deckId: String) {
        viewModelScope.launch {
            val remaining = uiState.value.decks.filterNot { it.id == deckId }
            repository.deleteDeck(deckId)
            if (uiState.value.settings.activeDeckId == deckId) {
                val fallbackId = remaining.firstOrNull()?.id ?: BuiltInDecks.ANIMALS_DECK_ID
                repository.updateSettings { it.copy(activeDeckId = fallbackId) }
            }
            studioFlow.update { it.copy(statusMessage = "Deck deleted.", errorMessage = null) }
        }
    }

    fun addPhotoUris(uris: List<Uri>, presetLabel: String? = null) {
        val activeDeck = uiState.value.activeDeck ?: return
        if (uris.isEmpty()) return

        viewModelScope.launch {
            studioFlow.update { it.copy(isProcessing = true, statusMessage = null, errorMessage = null) }
            val appContext = getApplication<Application>()
            val existingCards = uiState.value.activeDeckCards
            val baseOrder = (existingCards.maxOfOrNull { it.sortOrder } ?: -1) + 1
            val created = mutableListOf<CardItem>()
            var failedCount = 0

            uris.forEachIndexed { idx, uri ->
                runCatching {
                    val savedPath = PhotoProcessor.processUriToPrivateSquareFile(appContext, uri)
                    val label = if (!presetLabel.isNullOrBlank() && uris.size == 1) {
                        presetLabel
                    } else {
                        PhotoProcessor.deriveLabelFromUri(appContext, uri, baseOrder + idx + 1)
                    }
                    CardItem(
                        id = "card-photo-${UUID.randomUUID()}",
                        deckId = activeDeck.id,
                        sortOrder = baseOrder + idx,
                        label = label,
                        isCustomLabel = true,
                        bgColorArgb = CardPastelPalette[(baseOrder + idx) % CardPastelPalette.size],
                        artKey = null,
                        photoPath = savedPath,
                        createdAt = System.currentTimeMillis() + idx
                    )
                }.onSuccess { card ->
                    created.add(card)
                }.onFailure {
                    failedCount++
                }
            }

            if (created.isNotEmpty()) {
                repository.addCards(created)
            }

            studioFlow.update {
                it.copy(
                    isProcessing = false,
                    statusMessage = if (created.isNotEmpty()) {
                        "Added ${created.size} photo card${if (created.size == 1) "" else "s"} privately on-device."
                    } else null,
                    errorMessage = if (failedCount > 0) {
                        "Could not process $failedCount image(s). Please choose a JPG or PNG photo."
                    } else null
                )
            }
        }
    }

    fun updateCardLabel(cardId: String, newLabel: String) {
        viewModelScope.launch {
            repository.updateCardLabel(cardId, newLabel.take(28))
        }
    }

    fun deleteCard(cardId: String) {
        viewModelScope.launch {
            repository.deleteCard(cardId)
        }
    }

    fun moveCard(cardId: String, delta: Int) {
        val current = uiState.value.activeDeckCards
        val idx = current.indexOfFirst { it.id == cardId }
        val target = idx + delta
        if (idx < 0 || target !in current.indices) return
        val mutable = current.toMutableList()
        val item = mutable.removeAt(idx)
        mutable.add(target, item)
        val reindexed = mutable.mapIndexed { i, card -> card.copy(sortOrder = i) }
        viewModelScope.launch {
            repository.reorderCards(reindexed)
        }
    }

    fun exportActiveDeck(uri: Uri) {
        val deck = uiState.value.activeDeck ?: return
        val cards = uiState.value.activeDeckCards
        viewModelScope.launch {
            studioFlow.update { it.copy(isProcessing = true, statusMessage = null, errorMessage = null) }
            runCatching {
                DeckTransferManager.exportDeckToUri(getApplication(), uri, deck, cards)
            }.onSuccess {
                studioFlow.update {
                    it.copy(
                        isProcessing = false,
                        statusMessage = "Exported \"${deck.name}\" (${cards.size} cards) as JSON."
                    )
                }
            }.onFailure { err ->
                studioFlow.update {
                    it.copy(
                        isProcessing = false,
                        errorMessage = err.message ?: "Could not export deck."
                    )
                }
            }
        }
    }

    fun importDeck(uri: Uri) {
        viewModelScope.launch {
            studioFlow.update { it.copy(isProcessing = true, statusMessage = null, errorMessage = null) }
            val nextOrder = (uiState.value.decks.maxOfOrNull { it.sortOrder } ?: -1) + 1
            runCatching {
                DeckTransferManager.importDeckFromUri(getApplication(), uri, nextOrder)
            }.onSuccess { (deck, cards) ->
                repository.importDeck(deck, cards)
                repository.updateSettings { it.copy(activeDeckId = deck.id) }
                studioFlow.update {
                    it.copy(
                        isProcessing = false,
                        statusMessage = "Imported \"${deck.name}\" with ${cards.size} cards!"
                    )
                }
            }.onFailure { err ->
                studioFlow.update {
                    it.copy(
                        isProcessing = false,
                        errorMessage = err.message ?: "Invalid Little Pairs backup file."
                    )
                }
            }
        }
    }

    private fun buildRoundTiles(deckCards: List<CardItem>, gridSize: Int): List<BoardTile> {
        if (deckCards.isEmpty()) return emptyList()
        val requestedPairs = (gridSize / 2).coerceAtLeast(1)
        val actualPairs = minOf(requestedPairs, deckCards.size)
        val chosen = deckCards.shuffled().take(actualPairs)
        return buildList {
            chosen.forEach { card ->
                add(BoardTile(uid = "${card.id}-a-${UUID.randomUUID()}", pairId = card.id, card = card))
                add(BoardTile(uid = "${card.id}-b-${UUID.randomUUID()}", pairId = card.id, card = card))
            }
        }.shuffled()
    }

    private fun cancelRoundTimers() {
        peekJob?.cancel()
        mismatchJob?.cancel()
        sparkleJob?.cancel()
        completeJob?.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        cancelRoundTimers()
        voice.shutdown()
    }

    companion object {
        const val QUICK_PEEK_MS = 3000L
        const val MISMATCH_HOLD_MS = 1100L
        const val SPARKLE_DURATION_MS = 780L
    }
}
