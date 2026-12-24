package com.ribsky.data.repository

import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.ribsky.core.storage.Storage
import com.ribsky.domain.model.award.Award
import com.ribsky.domain.repository.AwardRepository

class AwardRepositoryImpl(
    private val storage: Storage,
) : AwardRepository {

    // A name that this version does not know is left out
    override fun getEarned(): Set<Award> {
        val names = storage[PREF_AWARDS].orEmpty()
        return Award.entries.filter { it.name in names }.toSet()
    }

    override fun setEarned(awards: Set<Award>) {
        storage[PREF_AWARDS] = awards.map { it.name }.toSet()
    }

    private companion object {
        val PREF_AWARDS = stringSetPreferencesKey("awards")
    }
}
