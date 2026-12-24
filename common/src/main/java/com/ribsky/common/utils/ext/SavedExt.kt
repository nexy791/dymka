package com.ribsky.common.utils.ext

import android.widget.ImageView
import com.ribsky.common.R

/** The heart of a word: filled when the word is saved. */
fun ImageView.showSaved(isSaved: Boolean) {
    setImageResource(if (isSaved) R.drawable.ic_round_favorite_24 else R.drawable.ic_round_favorite_border_24)
    contentDescription = if (isSaved) "Прибрати з обраних" else "Додати до обраних"
}

/** For TalkBack: the word stays on the screen, only the heart changes. */
fun getSavedText(isSaved: Boolean) = if (isSaved) "Додано до обраних" else "Прибрано з обраних"
