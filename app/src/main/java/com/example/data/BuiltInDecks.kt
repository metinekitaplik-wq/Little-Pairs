package com.example.data

import com.example.data.model.BuiltInArtKey
import com.example.data.model.CardItem
import com.example.data.model.Deck
import com.example.data.model.DeckKind
import com.example.data.model.SpeechLang

object BuiltInDecks {
    const val ANIMALS_DECK_ID = "deck-animals"
    const val EMOTIONS_DECK_ID = "deck-emotions"
    const val FAMILY_DECK_ID = "deck-family"

    val FAMILY_QUICK_LABELS = listOf(
        "Mom", "Dad", "Baby", "Grandma", "Grandpa", "Sister", "Brother", "Pet"
    )

    val DECK_ACCENT_COLORS = listOf(
        0xFF2EC4B6L,
        0xFFFF6B8AL,
        0xFF9B72CFL,
        0xFFFF9F43L,
        0xFF5CA4EAL
    )

    private val localizedLabels: Map<BuiltInArtKey, Map<SpeechLang, String>> = mapOf(
        BuiltInArtKey.LION to mapOf(
            SpeechLang.EN_US to "Lion",
            SpeechLang.TR_TR to "Aslan",
            SpeechLang.ES_ES to "León",
            SpeechLang.FR_FR to "Lion",
            SpeechLang.DE_DE to "Löwe"
        ),
        BuiltInArtKey.ELEPHANT to mapOf(
            SpeechLang.EN_US to "Elephant",
            SpeechLang.TR_TR to "Fil",
            SpeechLang.ES_ES to "Elefante",
            SpeechLang.FR_FR to "Éléphant",
            SpeechLang.DE_DE to "Elefant"
        ),
        BuiltInArtKey.CAT to mapOf(
            SpeechLang.EN_US to "Cat",
            SpeechLang.TR_TR to "Kedi",
            SpeechLang.ES_ES to "Gato",
            SpeechLang.FR_FR to "Chat",
            SpeechLang.DE_DE to "Katze"
        ),
        BuiltInArtKey.DOG to mapOf(
            SpeechLang.EN_US to "Dog",
            SpeechLang.TR_TR to "Köpek",
            SpeechLang.ES_ES to "Perro",
            SpeechLang.FR_FR to "Chien",
            SpeechLang.DE_DE to "Hund"
        ),
        BuiltInArtKey.DUCK to mapOf(
            SpeechLang.EN_US to "Duck",
            SpeechLang.TR_TR to "Ördek",
            SpeechLang.ES_ES to "Pato",
            SpeechLang.FR_FR to "Canard",
            SpeechLang.DE_DE to "Ente"
        ),
        BuiltInArtKey.FROG to mapOf(
            SpeechLang.EN_US to "Frog",
            SpeechLang.TR_TR to "Kurbağa",
            SpeechLang.ES_ES to "Rana",
            SpeechLang.FR_FR to "Grenouille",
            SpeechLang.DE_DE to "Frosch"
        ),
        BuiltInArtKey.MONKEY to mapOf(
            SpeechLang.EN_US to "Monkey",
            SpeechLang.TR_TR to "Maymun",
            SpeechLang.ES_ES to "Mono",
            SpeechLang.FR_FR to "Singe",
            SpeechLang.DE_DE to "Affe"
        ),
        BuiltInArtKey.PANDA to mapOf(
            SpeechLang.EN_US to "Panda",
            SpeechLang.TR_TR to "Panda",
            SpeechLang.ES_ES to "Panda",
            SpeechLang.FR_FR to "Panda",
            SpeechLang.DE_DE to "Panda"
        ),
        BuiltInArtKey.OWL to mapOf(
            SpeechLang.EN_US to "Owl",
            SpeechLang.TR_TR to "Baykuş",
            SpeechLang.ES_ES to "Búho",
            SpeechLang.FR_FR to "Hibou",
            SpeechLang.DE_DE to "Eule"
        ),
        BuiltInArtKey.RABBIT to mapOf(
            SpeechLang.EN_US to "Rabbit",
            SpeechLang.TR_TR to "Tavşan",
            SpeechLang.ES_ES to "Conejo",
            SpeechLang.FR_FR to "Lapin",
            SpeechLang.DE_DE to "Hase"
        ),
        BuiltInArtKey.HAPPY to mapOf(
            SpeechLang.EN_US to "Happy",
            SpeechLang.TR_TR to "Mutlu",
            SpeechLang.ES_ES to "Feliz",
            SpeechLang.FR_FR to "Content",
            SpeechLang.DE_DE to "Froh"
        ),
        BuiltInArtKey.SAD to mapOf(
            SpeechLang.EN_US to "Sad",
            SpeechLang.TR_TR to "Üzgün",
            SpeechLang.ES_ES to "Triste",
            SpeechLang.FR_FR to "Triste",
            SpeechLang.DE_DE to "Traurig"
        ),
        BuiltInArtKey.ANGRY to mapOf(
            SpeechLang.EN_US to "Angry",
            SpeechLang.TR_TR to "Kızgın",
            SpeechLang.ES_ES to "Enojado",
            SpeechLang.FR_FR to "Fâché",
            SpeechLang.DE_DE to "Wütend"
        ),
        BuiltInArtKey.SURPRISED to mapOf(
            SpeechLang.EN_US to "Surprised",
            SpeechLang.TR_TR to "Şaşkın",
            SpeechLang.ES_ES to "Sorprendido",
            SpeechLang.FR_FR to "Surpris",
            SpeechLang.DE_DE to "Erstaunt"
        ),
        BuiltInArtKey.SLEEPY to mapOf(
            SpeechLang.EN_US to "Sleepy",
            SpeechLang.TR_TR to "Uykulu",
            SpeechLang.ES_ES to "Dormilón",
            SpeechLang.FR_FR to "Fatigué",
            SpeechLang.DE_DE to "Müde"
        ),
        BuiltInArtKey.SCARED to mapOf(
            SpeechLang.EN_US to "Scared",
            SpeechLang.TR_TR to "Korkmuş",
            SpeechLang.ES_ES to "Asustado",
            SpeechLang.FR_FR to "Effrayé",
            SpeechLang.DE_DE to "Ängstlich"
        ),
        BuiltInArtKey.SILLY to mapOf(
            SpeechLang.EN_US to "Silly",
            SpeechLang.TR_TR to "Şakacı",
            SpeechLang.ES_ES to "Tonto",
            SpeechLang.FR_FR to "Rigolo",
            SpeechLang.DE_DE to "Albern"
        ),
        BuiltInArtKey.PROUD to mapOf(
            SpeechLang.EN_US to "Proud",
            SpeechLang.TR_TR to "Gururlu",
            SpeechLang.ES_ES to "Orgulloso",
            SpeechLang.FR_FR to "Fier",
            SpeechLang.DE_DE to "Stolz"
        )
    )

    fun displayLabel(card: CardItem, lang: SpeechLang): String {
        if (card.artKey != null && !card.isCustomLabel) {
            return localizedLabels[card.artKey]?.get(lang) ?: card.label
        }
        return card.label
    }

    fun createSeedData(): Pair<List<Deck>, List<CardItem>> {
        val now = System.currentTimeMillis()
        val decks = listOf(
            Deck(
                id = ANIMALS_DECK_ID,
                name = "Animals",
                accentColorArgb = 0xFFFF9F43L,
                kind = DeckKind.BUILTIN,
                isSystem = true,
                sortOrder = 0,
                createdAt = now
            ),
            Deck(
                id = EMOTIONS_DECK_ID,
                name = "Emotions",
                accentColorArgb = 0xFFFFD166L,
                kind = DeckKind.BUILTIN,
                isSystem = true,
                sortOrder = 1,
                createdAt = now + 1
            ),
            Deck(
                id = FAMILY_DECK_ID,
                name = "Family",
                accentColorArgb = 0xFFFF6B8AL,
                kind = DeckKind.FAMILY,
                isSystem = true,
                sortOrder = 2,
                createdAt = now + 2
            )
        )

        val animalDefs = listOf(
            Triple(BuiltInArtKey.LION, "Lion", 0xFFFFF0C9L),
            Triple(BuiltInArtKey.ELEPHANT, "Elephant", 0xFFE1EEFFL),
            Triple(BuiltInArtKey.CAT, "Cat", 0xFFFFE5ECL),
            Triple(BuiltInArtKey.DOG, "Dog", 0xFFFDE8D4L),
            Triple(BuiltInArtKey.DUCK, "Duck", 0xFFDDF6F2L),
            Triple(BuiltInArtKey.FROG, "Frog", 0xFFE3F8D6L),
            Triple(BuiltInArtKey.MONKEY, "Monkey", 0xFFFBE6CEL),
            Triple(BuiltInArtKey.PANDA, "Panda", 0xFFEAEAF8L),
            Triple(BuiltInArtKey.OWL, "Owl", 0xFFF1E3FFL),
            Triple(BuiltInArtKey.RABBIT, "Rabbit", 0xFFFFE4F0L)
        )

        val emotionDefs = listOf(
            Triple(BuiltInArtKey.HAPPY, "Happy", 0xFFFFF3BDL),
            Triple(BuiltInArtKey.SAD, "Sad", 0xFFDCEEFFL),
            Triple(BuiltInArtKey.ANGRY, "Angry", 0xFFFFDCD8L),
            Triple(BuiltInArtKey.SURPRISED, "Surprised", 0xFFFFE6C4L),
            Triple(BuiltInArtKey.SLEEPY, "Sleepy", 0xFFE8E0FFL),
            Triple(BuiltInArtKey.SCARED, "Scared", 0xFFE2F2F4L),
            Triple(BuiltInArtKey.SILLY, "Silly", 0xFFFFE0EFL),
            Triple(BuiltInArtKey.PROUD, "Proud", 0xFFDEF7D8L)
        )

        val cards = buildList {
            animalDefs.forEachIndexed { idx, (key, label, bg) ->
                add(
                    CardItem(
                        id = "card-animal-${key.id}",
                        deckId = ANIMALS_DECK_ID,
                        sortOrder = idx,
                        label = label,
                        isCustomLabel = false,
                        bgColorArgb = bg,
                        artKey = key,
                        photoPath = null,
                        createdAt = now + idx
                    )
                )
            }
            emotionDefs.forEachIndexed { idx, (key, label, bg) ->
                add(
                    CardItem(
                        id = "card-emotion-${key.id}",
                        deckId = EMOTIONS_DECK_ID,
                        sortOrder = idx,
                        label = label,
                        isCustomLabel = false,
                        bgColorArgb = bg,
                        artKey = key,
                        photoPath = null,
                        createdAt = now + 100 + idx
                    )
                )
            }
        }

        return decks to cards
    }
}
