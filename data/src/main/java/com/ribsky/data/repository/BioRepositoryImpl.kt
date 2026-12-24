package com.ribsky.data.repository

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import com.ribsky.core.storage.Storage
import com.ribsky.data.mapper.from.FromMapper
import com.ribsky.data.mapper.goal.GoalMapper
import com.ribsky.data.mapper.level.LevelMapper
import com.ribsky.data.model.FromApiModel
import com.ribsky.data.model.GoalApiModel
import com.ribsky.data.model.LevelApiModel
import com.ribsky.domain.model.bio.BaseFromModel
import com.ribsky.domain.model.bio.BaseGoalModel
import com.ribsky.domain.model.bio.BaseLevelModel
import com.ribsky.domain.repository.BioRepository

class BioRepositoryImpl(
    private val storage: Storage,
    private val levelMapper: LevelMapper,
    private val goalMapper: GoalMapper,
    private val fromMapper: FromMapper,
) : BioRepository {


    override fun getGoalsList(): List<BaseGoalModel> =
        goalsList.map { goalMapper.map(it) }

    override fun getLevelsList(): List<BaseLevelModel> =
        levelsList.map { levelMapper.map(it) }

    override fun getFromsList(): List<BaseFromModel> =
        fromsList.map { fromMapper.map(it) }

    override fun saveGoal(id: Int) {
        storage[PREF_GOAL] = id
    }

    override fun saveLevel(id: Int) {
        storage[PREF_LEVEL] = id
    }

    override fun saveFrom(id: Int) {
        storage[PREF_FROM] = id
    }

    override fun saveSkipped() {
        storage[PREF_SKIPPED] = true
    }

    override fun isSkipped(): Boolean = storage[PREF_SKIPPED] ?: false

    override fun getGoal(): Int? = getPicked(PREF_GOAL)

    override fun getLevel(): Int? = getPicked(PREF_LEVEL)

    override fun getFrom(): Int? = getPicked(PREF_FROM)

    private fun getPicked(key: Preferences.Key<Int>): Int? = storage[key].takeIf { it != -1 }

    override fun getGoalById(id: Int): BaseGoalModel? =
        goalsList.firstOrNull { it.id == id }?.let { goalMapper.map(it) }

    override fun getLevelById(id: Int): BaseLevelModel? =
        levelsList.firstOrNull { it.id == id }?.let { levelMapper.map(it) }

    override fun getFromById(id: Int): BaseFromModel? =
        fromsList.firstOrNull { it.id == id }?.let { fromMapper.map(it) }

    private val goalsList: List<GoalApiModel> = listOf(
        GoalApiModel(0, "\uD83C\uDDFA\uD83C\uDDE6 Перейти на українську"),
        GoalApiModel(1, "\uD83D\uDCDD Скласти ЗНО/НМТ"),
        GoalApiModel(2, "\uD83D\uDCDA Підготуватись до школи"),
        GoalApiModel(3, "\uD83C\uDF89 Підняти рівень знань"),
        GoalApiModel(4, "\uD83D\uDCC8 Для розвитку кар'єри"),
    )

    private val levelsList: List<LevelApiModel> = listOf(
        LevelApiModel(0, "\uD83D\uDE38 Не знаю української"),
        LevelApiModel(1, "\uD83D\uDE40 Знаю трохи"),
        LevelApiModel(2, "\uD83D\uDE3C Знаю добре"),
        LevelApiModel(3, "\uD83D\uDE3B Знаю дуже добре"),
        LevelApiModel(4, "\uD83D\uDE3D Знаю відмінно"),
    )

    private val fromsList: List<FromApiModel> = listOf(
        // 0 and 1 were two separate social networks, the numbers stay in the old profiles and in the statistics
        FromApiModel(5, "\uD83D\uDCF1 Із соціальних мереж"),
        FromApiModel(2, "\uD83D\uDD0D З пошуку"),
        FromApiModel(3, "\uD83D\uDC08 Рекомендація друга"),
        FromApiModel(4, "\uD83C\uDF81 Інше")
    )


    companion object {
        private val PREF_GOAL = intPreferencesKey("goal")
        private val PREF_LEVEL = intPreferencesKey("level")
        private val PREF_FROM = intPreferencesKey("from")
        private val PREF_SKIPPED = booleanPreferencesKey("bio_skipped")
    }
}