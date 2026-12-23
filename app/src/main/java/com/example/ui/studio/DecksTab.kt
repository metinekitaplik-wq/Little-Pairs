package com.example.ui.studio

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.BuiltInDecks
import com.example.data.model.CardItem
import com.example.data.model.DeckKind
import com.example.media.PhotoProcessor
import com.example.media.drawableRes
import com.example.ui.LittlePairsUiState
import com.example.ui.theme.BerryAccent
import com.example.ui.theme.BerryDeep
import com.example.ui.theme.BerrySoft
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.CreamSubtleBorder
import com.example.ui.theme.CreamSurfaceVariant
import com.example.ui.theme.MintDeep
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.MintSoft
import com.example.ui.theme.TangerinePrimary
import com.example.ui.theme.WarmBrownSecondary
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DecksTab(
    uiState: LittlePairsUiState,
    onSelectDeck: (String) -> Unit,
    onCreateDeck: (String) -> Unit,
    onRenameDeck: (String, String) -> Unit,
    onDeleteDeck: (String) -> Unit,
    onAddPhotos: (List<Uri>, String?) -> Unit,
    onUpdateCardLabel: (String, String) -> Unit,
    onDeleteCard: (String) -> Unit,
    onMoveCard: (String, Int) -> Unit
) {
    val context = LocalContext.current
    val activeDeck = uiState.activeDeck
    val deckCards = uiState.activeDeckCards

    var showNewDeckInput by remember { mutableStateOf(false) }
    var newDeckName by remember { mutableStateOf("") }
    var showRenameDialog by remember { mutableStateOf(false) }
    var renameInput by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }

    var pendingPresetLabel by remember { mutableStateOf<String?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    // Zero-permission Android Photo Picker (multi-select)
    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 12)
    ) { uris ->
        if (uris.isNotEmpty()) {
            onAddPhotos(uris, pendingPresetLabel)
        }
        pendingPresetLabel = null
    }

    // Zero-permission camera intent using FileProvider
    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val capturedUri = pendingCameraUri
        if (success && capturedUri != null) {
            onAddPhotos(listOf(capturedUri), pendingPresetLabel)
        }
        pendingCameraUri = null
        pendingPresetLabel = null
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Section: Your Decks + New Deck button
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.section_your_decks).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmBrownSecondary
                    )
                    Button(
                        onClick = { showNewDeckInput = !showNewDeckInput },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = TangerinePrimary),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("new_deck_toggle_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.action_new_deck),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                if (showNewDeckInput) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = newDeckName,
                            onValueChange = { if (it.length <= 32) newDeckName = it },
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.placeholder_new_deck),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = TangerinePrimary,
                                unfocusedBorderColor = CreamOutline
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("new_deck_name_input")
                        )
                        Button(
                            onClick = {
                                if (newDeckName.isNotBlank()) {
                                    onCreateDeck(newDeckName)
                                    newDeckName = ""
                                    showNewDeckInput = false
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MintSecondary),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("create_deck_confirm_button")
                        ) {
                            Text(
                                text = stringResource(R.string.action_add),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                }

                // Deck selector chips
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiState.decks.forEach { deck ->
                        val isActive = deck.id == activeDeck?.id
                        val count = uiState.cardCounts[deck.id] ?: 0
                        val shape = RoundedCornerShape(16.dp)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(shape)
                                .background(if (isActive) CreamSurfaceVariant else Color.White)
                                .border(
                                    width = 2.dp,
                                    color = if (isActive) TangerinePrimary else CreamSubtleBorder,
                                    shape = shape
                                )
                                .clickable { onSelectDeck(deck.id) }
                                .padding(horizontal = 14.dp)
                                .testTag("studio_deck_chip_${deck.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(Color(deck.accentColorArgb))
                            )
                            Text(
                                text = deck.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isActive) CocoaInk else WarmBrownSecondary
                            )
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmBrownSecondary,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.85f))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // Active Deck Details + Photo Upload Actions
        if (activeDeck != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, CreamSubtleBorder, RoundedCornerShape(24.dp))
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeDeck.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CocoaInk
                                )
                                Text(
                                    text = when {
                                        activeDeck.kind == DeckKind.FAMILY -> stringResource(R.string.desc_family_deck)
                                        activeDeck.isSystem -> stringResource(R.string.desc_builtin_deck)
                                        else -> stringResource(R.string.desc_custom_deck)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarmBrownSecondary
                                )
                            }

                            if (!activeDeck.isSystem) {
                                Row {
                                    IconButton(
                                        onClick = {
                                            renameInput = activeDeck.name
                                            showRenameDialog = true
                                        },
                                        modifier = Modifier.testTag("rename_deck_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = stringResource(R.string.action_rename),
                                            tint = CocoaInk,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { showDeleteDialog = true },
                                        modifier = Modifier.testTag("delete_deck_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = stringResource(R.string.cd_delete_deck),
                                            tint = BerryDeep,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Add Photos + Take Photo buttons
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                enabled = !uiState.studio.isProcessing,
                                onClick = {
                                    pendingPresetLabel = null
                                    multiPhotoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = TangerinePrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("add_photos_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoLibrary,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (uiState.studio.isProcessing) {
                                        stringResource(R.string.processing_photos)
                                    } else {
                                        stringResource(R.string.action_add_photos)
                                    },
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            Button(
                                enabled = !uiState.studio.isProcessing,
                                onClick = {
                                    pendingPresetLabel = null
                                    val (uri, _) = PhotoProcessor.createTempCameraCaptureUri(context)
                                    pendingCameraUri = uri
                                    takePictureLauncher.launch(uri)
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MintSecondary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("take_photo_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CameraAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.action_take_photo),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        // Feedback banners
                        uiState.studio.statusMessage?.let { msg ->
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.labelMedium,
                                color = MintDeep,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MintSoft)
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                        uiState.studio.errorMessage?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.labelMedium,
                                color = BerryDeep,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BerrySoft)
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }

                        // Quick-add Family Member chips
                        if (activeDeck.kind == DeckKind.FAMILY) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = stringResource(R.string.quick_add_family_prompt),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = WarmBrownSecondary
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    BuiltInDecks.FAMILY_QUICK_LABELS.forEach { familyLabel ->
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .height(48.dp)
                                                .clip(CircleShape)
                                                .background(BerrySoft)
                                                .border(1.dp, Color(0xFFFFD1DC), CircleShape)
                                                .clickable {
                                                    pendingPresetLabel = familyLabel
                                                    multiPhotoPicker.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                }
                                                .padding(horizontal = 14.dp)
                                        ) {
                                            Text(
                                                text = "+ $familyLabel",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = BerryAccent
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Cards Count Header
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.section_cards_count, deckCards.size).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmBrownSecondary
                )
                if (deckCards.size == 1) {
                    Text(
                        text = stringResource(R.string.hint_add_at_least_two),
                        style = MaterialTheme.typography.labelMedium,
                        color = TangerinePrimary
                    )
                }
            }
        }

        if (deckCards.isEmpty()) {
            item {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color.White.copy(alpha = 0.7f))
                        .border(2.dp, CreamOutline, RoundedCornerShape(22.dp))
                        .padding(24.dp)
                ) {
                    Text(
                        text = stringResource(R.string.empty_cards_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmBrownSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            itemsIndexed(deckCards, key = { _, item -> item.id }) { index, card ->
                CardEditorRow(
                    card = card,
                    canMoveUp = index > 0,
                    canMoveDown = index < deckCards.lastIndex,
                    onLabelChange = { onUpdateCardLabel(card.id, it) },
                    onMoveUp = { onMoveCard(card.id, -1) },
                    onMoveDown = { onMoveCard(card.id, 1) },
                    onDelete = { onDeleteCard(card.id) }
                )
            }
        }
    }

    if (showRenameDialog && activeDeck != null) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            containerColor = Color.White,
            title = { Text(stringResource(R.string.dialog_rename_deck_title), style = MaterialTheme.typography.titleLarge) },
            text = {
                OutlinedTextField(
                    value = renameInput,
                    onValueChange = { if (it.length <= 32) renameInput = it },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (renameInput.isNotBlank()) {
                            onRenameDeck(activeDeck.id, renameInput)
                        }
                        showRenameDialog = false
                    }
                ) {
                    Text(stringResource(R.string.action_save), color = TangerinePrimary, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text(stringResource(R.string.action_cancel), color = WarmBrownSecondary)
                }
            }
        )
    }

    if (showDeleteDialog && activeDeck != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = Color.White,
            title = { Text(stringResource(R.string.dialog_delete_deck_title, activeDeck.name), style = MaterialTheme.typography.titleLarge) },
            text = { Text(stringResource(R.string.dialog_delete_deck_body), style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteDeck(activeDeck.id)
                        showDeleteDialog = false
                    }
                ) {
                    Text(stringResource(R.string.action_delete), color = BerryDeep, fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.action_cancel), color = WarmBrownSecondary)
                }
            }
        )
    }
}

@Composable
private fun CardEditorRow(
    card: CardItem,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onLabelChange: (String) -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit
) {
    var localLabel by remember(card.id, card.label) { mutableStateOf(card.label) }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, CreamSubtleBorder, RoundedCornerShape(20.dp))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            // Card thumbnail
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(card.bgColorArgb))
                    .border(2.dp, Color.White, RoundedCornerShape(14.dp))
            ) {
                val photoFile = card.photoPath?.let { File(it) }
                when {
                    photoFile != null && photoFile.exists() -> {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current).data(photoFile).build(),
                            contentDescription = card.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    card.artKey != null -> {
                        Image(
                            painter = painterResource(card.artKey.drawableRes()),
                            contentDescription = card.label,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                    else -> {
                        Text(
                            text = card.label.take(2),
                            style = MaterialTheme.typography.titleMedium,
                            color = CocoaInk
                        )
                    }
                }
            }

            // Editable label
            OutlinedTextField(
                value = localLabel,
                onValueChange = { updated ->
                    val trimmed = updated.take(28)
                    localLabel = trimmed
                    onLabelChange(trimmed)
                },
                singleLine = true,
                placeholder = { Text(stringResource(R.string.label_card_name)) },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CreamBackground,
                    unfocusedContainerColor = CreamBackground,
                    focusedBorderColor = TangerinePrimary,
                    unfocusedBorderColor = CreamOutline
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("card_label_input_${card.id}")
            )

            // Reorder & Delete buttons (all full 48dp IconButton targets)
            IconButton(
                enabled = canMoveUp,
                onClick = onMoveUp
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = stringResource(R.string.cd_move_up),
                    tint = if (canMoveUp) WarmBrownSecondary else CreamOutline,
                    modifier = Modifier.size(22.dp)
                )
            }

            IconButton(
                enabled = canMoveDown,
                onClick = onMoveDown
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.cd_move_down),
                    tint = if (canMoveDown) WarmBrownSecondary else CreamOutline,
                    modifier = Modifier.size(22.dp)
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_card_${card.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete_card, card.label),
                    tint = BerryDeep,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
