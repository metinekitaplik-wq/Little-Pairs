package com.example.ui.studio

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.GridSize
import com.example.data.model.PlayMode
import com.example.data.model.SpeechLang
import com.example.ui.LittlePairsUiState
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamSubtleBorder
import com.example.ui.theme.CreamSurfaceVariant
import com.example.ui.theme.TangerinePrimary
import com.example.ui.theme.WarmBrownSecondary

private enum class StudioTab { DECKS, PLAY, SHARE }

@Composable
fun ParentStudioOverlay(
    uiState: LittlePairsUiState,
    onClose: () -> Unit,
    onSelectDeck: (String) -> Unit,
    onCreateDeck: (String) -> Unit,
    onRenameDeck: (String, String) -> Unit,
    onDeleteDeck: (String) -> Unit,
    onAddPhotos: (List<android.net.Uri>, String?) -> Unit,
    onUpdateCardLabel: (String, String) -> Unit,
    onDeleteCard: (String) -> Unit,
    onMoveCard: (String, Int) -> Unit,
    onSetGridSize: (GridSize) -> Unit,
    onSetPlayMode: (PlayMode) -> Unit,
    onToggleQuickPeek: () -> Unit,
    onToggleShowLabels: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleVoice: () -> Unit,
    onSetSpeechLang: (SpeechLang) -> Unit,
    onTogglePrintBacks: () -> Unit,
    onPrintDeck: () -> Unit,
    onExportDeck: (android.net.Uri) -> Unit,
    onImportDeck: (android.net.Uri) -> Unit,
    onClearBanner: () -> Unit
) {
    BackHandler(onBack = onClose)

    var activeTab by remember { mutableStateOf(StudioTab.DECKS) }

    Box(
        contentAlignment = Alignment.BottomCenter,
        modifier = Modifier
            .fillMaxSize()
            .background(CocoaInk.copy(alpha = 0.45f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(top = 20.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = CreamBackground,
            shadowElevation = 16.dp,
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxWidth()
                .fillMaxHeight()
                .border(
                    width = 3.dp,
                    color = Color.White,
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.88f))
                        .padding(start = 20.dp, end = 10.dp, top = 14.dp, bottom = 12.dp)
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.parent_studio_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = CocoaInk
                        )
                        Text(
                            text = stringResource(R.string.parent_studio_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmBrownSecondary
                        )
                    }

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(CreamSurfaceVariant)
                            .testTag("close_parent_studio_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close_parent_studio),
                            tint = CocoaInk,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Segmented Tab Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.65f))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    StudioTabPill(
                        label = stringResource(R.string.tab_decks),
                        selected = activeTab == StudioTab.DECKS,
                        onClick = {
                            activeTab = StudioTab.DECKS
                            onClearBanner()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_tab_decks")
                    )
                    StudioTabPill(
                        label = stringResource(R.string.tab_play),
                        selected = activeTab == StudioTab.PLAY,
                        onClick = {
                            activeTab = StudioTab.PLAY
                            onClearBanner()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_tab_play")
                    )
                    StudioTabPill(
                        label = stringResource(R.string.tab_share_print),
                        selected = activeTab == StudioTab.SHARE,
                        onClick = {
                            activeTab = StudioTab.SHARE
                            onClearBanner()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_tab_share")
                    )
                }

                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(CreamSubtleBorder)
                )

                // Active Tab Body
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (activeTab) {
                        StudioTab.DECKS -> DecksTab(
                            uiState = uiState,
                            onSelectDeck = onSelectDeck,
                            onCreateDeck = onCreateDeck,
                            onRenameDeck = onRenameDeck,
                            onDeleteDeck = onDeleteDeck,
                            onAddPhotos = onAddPhotos,
                            onUpdateCardLabel = onUpdateCardLabel,
                            onDeleteCard = onDeleteCard,
                            onMoveCard = onMoveCard
                        )

                        StudioTab.PLAY -> PlayTab(
                            settings = uiState.settings,
                            onSetGridSize = onSetGridSize,
                            onSetPlayMode = onSetPlayMode,
                            onToggleQuickPeek = onToggleQuickPeek,
                            onToggleShowLabels = onToggleShowLabels,
                            onToggleSound = onToggleSound,
                            onToggleVoice = onToggleVoice,
                            onSetSpeechLang = onSetSpeechLang
                        )

                        StudioTab.SHARE -> SharePrintTab(
                            uiState = uiState,
                            onTogglePrintBacks = onTogglePrintBacks,
                            onPrintDeck = onPrintDeck,
                            onExportDeck = onExportDeck,
                            onImportDeck = onImportDeck
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .background(if (selected) TangerinePrimary else Color.White)
            .border(
                width = 1.5.dp,
                color = if (selected) TangerinePrimary else CreamSubtleBorder,
                shape = shape
            )
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = if (selected) Color.White else WarmBrownSecondary,
            maxLines = 1
        )
    }
}
