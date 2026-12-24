package com.ribsky.data.repository

import androidx.datastore.preferences.core.stringPreferencesKey
import com.ribsky.core.storage.Storage
import com.ribsky.domain.model.text.TextSize
import com.ribsky.domain.repository.TextSizeRepository

class TextSizeRepositoryImpl(
    // The choice stays after a sign-out, which clears the main storage
    private val phoneStorage: Storage,
) : TextSizeRepository {

    override var textSize: TextSize
        get() = phoneStorage[PREF_TEXT_SIZE]
            ?.let { name -> TextSize.entries.firstOrNull { it.name == name } }
            ?: TextSize.NORMAL
        set(value) {
            phoneStorage[PREF_TEXT_SIZE] = value.name
        }

    private companion object {
        val PREF_TEXT_SIZE = stringPreferencesKey("text_size")
    }
}
