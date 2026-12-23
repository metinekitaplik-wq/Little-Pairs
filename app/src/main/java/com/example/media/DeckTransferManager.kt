package com.example.media

import android.content.Context
import android.net.Uri
import android.util.Base64
import com.example.data.model.BuiltInArtKey
import com.example.data.model.CardItem
import com.example.data.model.Deck
import com.example.data.model.DeckKind
import com.example.ui.theme.CardPastelPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

/**
 * Offline JSON backup & transfer for custom and family decks.
 * Embeds compressed card photos as base64 data URLs for cross-device compatibility.
 */
object DeckTransferManager {
    private const val FORMAT_ID = "little-pairs-deck"
    private const val FORMAT_VERSION = 1

    fun suggestedFilename(deckName: String): String {
        val safe = deckName.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifBlank { "deck" }
        return "little-pairs-$safe.json"
    }

    suspend fun exportDeckToUri(
        context: Context,
        uri: Uri,
        deck: Deck,
        cards: List<CardItem>
    ) = withContext(Dispatchers.IO) {
        val isoFormatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }

        val cardsJson = JSONArray()
        cards.sortedBy { it.sortOrder }.forEach { card ->
            val obj = JSONObject().apply {
                put("label", card.label)
                put("bgColor", argbToHex(card.bgColorArgb))
                card.artKey?.let { put("artKey", it.id) }
                card.photoPath?.let { path ->
                    val file = File(path)
                    if (file.exists()) {
                        val b64 = Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)
                        put("photoDataUrl", "data:image/jpeg;base64,$b64")
                    }
                }
            }
            cardsJson.put(obj)
        }

        val root = JSONObject().apply {
            put("format", FORMAT_ID)
            put("version", FORMAT_VERSION)
            put("exportedAt", isoFormatter.format(Date()))
            put(
                "deck",
                JSONObject().apply {
                    put("name", deck.name)
                    put("emojiColor", argbToHex(deck.accentColorArgb))
                }
            )
            put("cards", cardsJson)
        }

        context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(root.toString(2).toByteArray(Charsets.UTF_8))
            out.flush()
        } ?: throw IllegalStateException("Could not open export file for writing")
    }

    suspend fun importDeckFromUri(
        context: Context,
        uri: Uri,
        nextDeckOrder: Int
    ): Pair<Deck, List<CardItem>> = withContext(Dispatchers.IO) {
        val rawText = context.contentResolver.openInputStream(uri)?.use {
            it.bufferedReader(Charsets.UTF_8).readText()
        } ?: throw IllegalArgumentException("Could not read selected file")

        val root = JSONObject(rawText)
        if (root.optString("format") != FORMAT_ID || root.optInt("version") != FORMAT_VERSION) {
            throw IllegalArgumentException("This file is not a valid Little Pairs deck backup.")
        }

        val deckJson = root.optJSONObject("deck")
            ?: throw IllegalArgumentException("Backup file is missing deck details.")
        val cardsJson = root.optJSONArray("cards")
            ?: throw IllegalArgumentException("Backup file is missing card list.")

        val now = System.currentTimeMillis()
        val deckId = "deck-custom-${UUID.randomUUID()}"
        val deck = Deck(
            id = deckId,
            name = deckJson.optString("name", "Imported Deck").trim().ifBlank { "Imported Deck" }.take(32),
            accentColorArgb = hexToArgb(deckJson.optString("emojiColor", "#2EC4B6"), 0xFF2EC4B6L),
            kind = DeckKind.CUSTOM,
            isSystem = false,
            sortOrder = nextDeckOrder,
            createdAt = now
        )

        val photosDir = PhotoProcessor.photosDir(context)
        val importedCards = mutableListOf<CardItem>()

        for (i in 0 until cardsJson.length()) {
            val obj = cardsJson.optJSONObject(i) ?: continue
            val dataUrl = obj.optString("photoDataUrl", "")
            var savedPhotoPath: String? = null

            if (dataUrl.startsWith("data:image/") && dataUrl.contains(",")) {
                val base64Part = dataUrl.substringAfter(",")
                val bytes = Base64.decode(base64Part, Base64.DEFAULT)
                val outFile = File(photosDir, "card_${UUID.randomUUID()}.jpg")
                FileOutputStream(outFile).use { it.write(bytes) }
                savedPhotoPath = outFile.absolutePath
            }

            val fallbackBg = CardPastelPalette[i % CardPastelPalette.size]
            importedCards.add(
                CardItem(
                    id = "card-${UUID.randomUUID()}",
                    deckId = deckId,
                    sortOrder = i,
                    label = obj.optString("label", "Card ${i + 1}").trim().ifBlank { "Card ${i + 1}" }.take(28),
                    isCustomLabel = true,
                    bgColorArgb = hexToArgb(obj.optString("bgColor", ""), fallbackBg),
                    artKey = BuiltInArtKey.fromId(obj.optString("artKey", "").ifBlank { null }),
                    photoPath = savedPhotoPath,
                    createdAt = now + i
                )
            )
        }

        deck to importedCards
    }

    private fun argbToHex(argb: Long): String {
        val rgb = (argb and 0xFFFFFFL).toInt()
        return String.format(Locale.US, "#%06X", rgb)
    }

    private fun hexToArgb(hex: String, fallback: Long): Long {
        val clean = hex.trim().removePrefix("#")
        return when (clean.length) {
            6 -> runCatching { 0xFF000000L or clean.toLong(16) }.getOrDefault(fallback)
            8 -> runCatching { clean.toLong(16) }.getOrDefault(fallback)
            else -> fallback
        }
    }
}
