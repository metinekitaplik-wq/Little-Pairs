package com.example.ui.studio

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.GameSettings
import com.example.data.model.GridSize
import com.example.data.model.PlayMode
import com.example.data.model.SpeechLang
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamOutline
import com.example.ui.theme.CreamSubtleBorder
import com.example.ui.theme.CreamSurfaceVariant
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.MintSoft
import com.example.ui.theme.TangerinePrimary
import com.example.ui.theme.WarmBrownSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayTab(
    settings: GameSettings,
    onSetGridSize: (GridSize) -> Unit,
    onSetPlayMode: (PlayMode) -> Unit,
    onToggleQuickPeek: () -> Unit,
    onToggleShowLabels: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleVoice: () -> Unit,
    onSetSpeechLang: (SpeechLang) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Grid Size Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, CreamSubtleBorder, RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.section_grid_size).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmBrownSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        GridSize.entries.forEach { size ->
                            val selected = settings.gridSize == size
                            val shape = RoundedCornerShape(16.dp)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(68.dp)
                                    .clip(shape)
                                    .background(if (selected) CreamSurfaceVariant else CreamBackground)
                                    .border(
                                        width = 2.dp,
                                        color = if (selected) TangerinePrimary else CreamSubtleBorder,
                                        shape = shape
                                    )
                                    .clickable { onSetGridSize(size) }
                                    .testTag("grid_size_${size.cardCount}")
                            ) {
                                Text(
                                    text = "${size.cardCount}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontSize = 22.sp,
                                    color = if (selected) CocoaInk else WarmBrownSecondary
                                )
                                Text(
                                    text = size.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WarmBrownSecondary
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.grid_size_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmBrownSecondary
                    )
                }
            }
        }

        // Play Mode Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, CreamSubtleBorder, RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.section_play_mode).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmBrownSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ModeOptionTile(
                            title = stringResource(R.string.mode_classic_title),
                            description = stringResource(R.string.mode_classic_desc),
                            selected = settings.playMode == PlayMode.CLASSIC,
                            onClick = { onSetPlayMode(PlayMode.CLASSIC) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("play_mode_classic")
                        )
                        ModeOptionTile(
                            title = stringResource(R.string.mode_open_title),
                            description = stringResource(R.string.mode_open_desc),
                            selected = settings.playMode == PlayMode.OPEN,
                            onClick = { onSetPlayMode(PlayMode.OPEN) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("play_mode_open")
                        )
                    }
                }
            }
        }

        // Toggles
        if (settings.playMode == PlayMode.CLASSIC) {
            item {
                SettingToggleCard(
                    title = stringResource(R.string.toggle_quick_peek_title),
                    description = stringResource(R.string.toggle_quick_peek_desc),
                    checked = settings.quickPeek,
                    onCheckedChange = { onToggleQuickPeek() },
                    tag = "toggle_quick_peek"
                )
            }
        }

        item {
            SettingToggleCard(
                title = stringResource(R.string.toggle_show_labels_title),
                description = stringResource(R.string.toggle_show_labels_desc),
                checked = settings.showLabels,
                onCheckedChange = { onToggleShowLabels() },
                tag = "toggle_show_labels"
            )
        }

        item {
            SettingToggleCard(
                title = stringResource(R.string.toggle_sound_title),
                description = stringResource(R.string.toggle_sound_desc),
                checked = settings.soundEnabled,
                onCheckedChange = { onToggleSound() },
                tag = "toggle_sound"
            )
        }

        item {
            SettingToggleCard(
                title = stringResource(R.string.toggle_voice_title),
                description = stringResource(R.string.toggle_voice_desc),
                checked = settings.voiceEnabled,
                onCheckedChange = { onToggleVoice() },
                tag = "toggle_voice"
            )
        }

        if (settings.voiceEnabled) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, CreamSubtleBorder, RoundedCornerShape(22.dp))
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.voice_language_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = CocoaInk
                        )
                        Text(
                            text = stringResource(R.string.voice_language_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmBrownSecondary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SpeechLang.entries.forEach { lang ->
                                val selected = settings.speechLang == lang
                                val shape = RoundedCornerShape(14.dp)
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(shape)
                                        .background(if (selected) CreamSurfaceVariant else CreamBackground)
                                        .border(
                                            width = 1.5.dp,
                                            color = if (selected) TangerinePrimary else CreamOutline,
                                            shape = shape
                                        )
                                        .clickable { onSetSpeechLang(lang) }
                                        .padding(horizontal = 14.dp)
                                        .testTag("speech_lang_${lang.code}")
                                ) {
                                    Text(
                                        text = lang.displayName,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                                        color = if (selected) CocoaInk else WarmBrownSecondary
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

@Composable
private fun ModeOptionTile(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(if (selected) MintSoft else CreamBackground)
            .border(
                width = 2.dp,
                color = if (selected) MintSecondary else CreamSubtleBorder,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = CocoaInk
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = WarmBrownSecondary
        )
    }
}

@Composable
private fun SettingToggleCard(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        onClick = { onCheckedChange(!checked) },
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, CreamSubtleBorder, RoundedCornerShape(20.dp))
            .testTag(tag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = CocoaInk
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = WarmBrownSecondary
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = MintSecondary,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = CreamOutline,
                    uncheckedBorderColor = Color.Transparent
                )
            )
        }
    }
}
