package com.example.media

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.model.BuiltInArtKey

@DrawableRes
fun BuiltInArtKey.drawableRes(): Int = when (this) {
    BuiltInArtKey.LION -> R.drawable.art_animal_lion
    BuiltInArtKey.ELEPHANT -> R.drawable.art_animal_elephant
    BuiltInArtKey.CAT -> R.drawable.art_animal_cat
    BuiltInArtKey.DOG -> R.drawable.art_animal_dog
    BuiltInArtKey.DUCK -> R.drawable.art_animal_duck
    BuiltInArtKey.FROG -> R.drawable.art_animal_frog
    BuiltInArtKey.MONKEY -> R.drawable.art_animal_monkey
    BuiltInArtKey.PANDA -> R.drawable.art_animal_panda
    BuiltInArtKey.OWL -> R.drawable.art_animal_owl
    BuiltInArtKey.RABBIT -> R.drawable.art_animal_rabbit
    BuiltInArtKey.HAPPY -> R.drawable.art_emotion_happy
    BuiltInArtKey.SAD -> R.drawable.art_emotion_sad
    BuiltInArtKey.ANGRY -> R.drawable.art_emotion_angry
    BuiltInArtKey.SURPRISED -> R.drawable.art_emotion_surprised
    BuiltInArtKey.SLEEPY -> R.drawable.art_emotion_sleepy
    BuiltInArtKey.SCARED -> R.drawable.art_emotion_scared
    BuiltInArtKey.SILLY -> R.drawable.art_emotion_silly
    BuiltInArtKey.PROUD -> R.drawable.art_emotion_proud
}
