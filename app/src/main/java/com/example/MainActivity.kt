package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.media.DeckPrintManager
import com.example.ui.LittlePairsViewModel
import com.example.ui.game.GameBoardScreen
import com.example.ui.studio.ParentStudioOverlay
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.LittlePairsTheme
import com.example.ui.theme.TangerineSoft

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                CreamBackground.toArgb(),
                CreamBackground.toArgb()
            ),
            navigationBarStyle = SystemBarStyle.light(
                CreamBackground.toArgb(),
                CreamBackground.toArgb()
            )
        )
        setContent {
            LittlePairsTheme {
                LittlePairsApp()
            }
        }
    }
}

@Composable
private fun LittlePairsApp(
    viewModel: LittlePairsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    if (!uiState.isReady) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(CreamBackground)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(TangerineSoft)
            )
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GameBoardScreen(
            uiState = uiState,
            onTileTap = viewModel::onTileTapped,
            onSelectDeck = viewModel::selectActiveDeck,
            onRestartRound = viewModel::startNewRound,
            onUnlockParentStudio = viewModel::openParentStudio
        )

        AnimatedVisibility(
            visible = uiState.studio.open,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 6 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 6 })
        ) {
            ParentStudioOverlay(
                uiState = uiState,
                onClose = viewModel::closeParentStudio,
                onSelectDeck = viewModel::selectActiveDeck,
                onCreateDeck = viewModel::createDeck,
                onRenameDeck = viewModel::renameDeck,
                onDeleteDeck = viewModel::deleteDeck,
                onAddPhotos = viewModel::addPhotoUris,
                onUpdateCardLabel = viewModel::updateCardLabel,
                onDeleteCard = viewModel::deleteCard,
                onMoveCard = viewModel::moveCard,
                onSetGridSize = viewModel::setGridSize,
                onSetPlayMode = viewModel::setPlayMode,
                onToggleQuickPeek = viewModel::toggleQuickPeek,
                onToggleShowLabels = viewModel::toggleShowLabels,
                onToggleSound = viewModel::toggleSoundEnabled,
                onToggleVoice = viewModel::toggleVoiceEnabled,
                onSetSpeechLang = viewModel::setSpeechLang,
                onTogglePrintBacks = viewModel::togglePrintBacks,
                onPrintDeck = {
                    val deck = uiState.activeDeck ?: return@ParentStudioOverlay
                    DeckPrintManager.printDeck(
                        context = context,
                        deck = deck,
                        cards = uiState.activeDeckCards,
                        showLabels = uiState.settings.showLabels,
                        includeBacks = uiState.studio.includePrintBacks,
                        speechLang = uiState.settings.speechLang
                    )
                },
                onExportDeck = viewModel::exportActiveDeck,
                onImportDeck = viewModel::importDeck,
                onClearBanner = viewModel::clearStudioBanner
            )
        }
    }
}
