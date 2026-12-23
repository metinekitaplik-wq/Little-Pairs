package com.example.ui.studio

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.media.DeckTransferManager
import com.example.ui.LittlePairsUiState
import com.example.ui.theme.BerryDeep
import com.example.ui.theme.BerrySoft
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamSubtleBorder
import com.example.ui.theme.CreamSurfaceVariant
import com.example.ui.theme.MintDeep
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.MintSoft
import com.example.ui.theme.TangerinePrimary
import com.example.ui.theme.WarmBrownSecondary

@Composable
fun SharePrintTab(
    uiState: LittlePairsUiState,
    onTogglePrintBacks: () -> Unit,
    onPrintDeck: () -> Unit,
    onExportDeck: (Uri) -> Unit,
    onImportDeck: (Uri) -> Unit
) {
    val activeDeck = uiState.activeDeck
    val activeCards = uiState.activeDeckCards

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) onExportDeck(uri)
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportDeck(uri)
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Print Physical Cards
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
                    Text(
                        text = stringResource(R.string.section_print_cards).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmBrownSecondary
                    )
                    Text(
                        text = stringResource(R.string.print_cards_desc, activeDeck?.name ?: "this deck"),
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmBrownSecondary
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CreamBackground,
                        onClick = onTogglePrintBacks,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CreamSubtleBorder, RoundedCornerShape(16.dp))
                            .testTag("toggle_print_backs")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.print_include_backs),
                                style = MaterialTheme.typography.titleSmall,
                                color = CocoaInk,
                                modifier = Modifier.weight(1f)
                            )
                            Checkbox(
                                checked = uiState.studio.includePrintBacks,
                                onCheckedChange = { onTogglePrintBacks() },
                                colors = CheckboxDefaults.colors(checkedColor = TangerinePrimary)
                            )
                        }
                    }

                    Button(
                        enabled = activeDeck != null && activeCards.isNotEmpty(),
                        onClick = onPrintDeck,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CocoaInk),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("print_deck_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Print,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_print_deck, activeCards.size * 2),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Backup & Transfer (JSON Export / Import)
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
                    Text(
                        text = stringResource(R.string.section_backup_transfer).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmBrownSecondary
                    )
                    Text(
                        text = stringResource(R.string.backup_transfer_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmBrownSecondary
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            enabled = !uiState.studio.isProcessing && activeDeck != null && activeCards.isNotEmpty(),
                            onClick = {
                                val name = DeckTransferManager.suggestedFilename(activeDeck?.name ?: "deck")
                                exportLauncher.launch(name)
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = CreamSurfaceVariant,
                                contentColor = CocoaInk
                            ),
                            border = androidx.compose.foundation.BorderStroke(2.dp, TangerinePrimary),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("export_json_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_export_json),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        OutlinedButton(
                            enabled = !uiState.studio.isProcessing,
                            onClick = {
                                importLauncher.launch(arrayOf("application/json", "*/*"))
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MintSoft,
                                contentColor = CocoaInk
                            ),
                            border = androidx.compose.foundation.BorderStroke(2.dp, MintSecondary),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("import_json_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Upload,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_import_json),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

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
                }
            }
        }

        // Privacy Footer
        item {
            Text(
                text = stringResource(R.string.privacy_footer),
                style = MaterialTheme.typography.bodySmall,
                color = WarmBrownSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}
