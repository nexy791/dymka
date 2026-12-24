package com.ribsky.data.repository

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.ribsky.core.storage.Storage
import com.ribsky.data.model.MistakeApiModel
import com.ribsky.data.model.MistakesApiModel
import com.ribsky.data.utils.moshi.Adapters
import com.ribsky.domain.model.mistake.MistakeModel
import com.ribsky.domain.model.mistake.MistakesModel
import com.ribsky.domain.model.mistake.MistakesModel.Source
import com.ribsky.domain.repository.MistakesRepository
import java.util.concurrent.TimeUnit

/** One record for a test and one for a lesson: a new one replaces the old one. */
class MistakesRepositoryImpl(
    private val storage: Storage,
) : MistakesRepository {

    override fun getLast(): MistakesModel? {
        val now = System.currentTimeMillis()
        return Source.entries
            .mapNotNull { source -> read(source)?.let { source to it } }
            // The clock of the phone may go back, such a record is not new for ever
            .filter { (_, record) -> record.mistakes.isNotEmpty() && now - record.time in 0..KEEP_TIME }
            .maxByOrNull { (_, record) -> record.time }
            ?.let { (source, record) ->
                MistakesModel(source, record.name, record.mistakes.map { MistakeModel(it.task, it.picked, it.correct) })
            }
    }

    override fun save(mistakes: MistakesModel) = write(
        mistakes.source,
        MistakesApiModel(
            name = mistakes.name,
            time = System.currentTimeMillis(),
            mistakes = mistakes.mistakes.takeLast(MAX_COUNT).map { MistakeApiModel(it.task, it.picked, it.correct) }
        )
    )

    override fun remove(tasks: Collection<String>) = Source.entries.forEach { source ->
        val record = read(source) ?: return@forEach
        val left = record.mistakes.filter { it.task !in tasks }
        if (left.size < record.mistakes.size) write(source, MistakesApiModel(record.name, record.time, left))
    }

    private fun read(source: Source): MistakesApiModel? = storage[source.key]
        ?.let { runCatching { Adapters.mistakes.fromJson(it) }.getOrNull() }

    private fun write(source: Source, record: MistakesApiModel) {
        storage[source.key] = Adapters.mistakes.toJson(record)
    }

    private val Source.key: Preferences.Key<String>
        get() = when (this) {
            Source.TEST -> KEY_TEST_MISTAKES
            Source.LESSON -> KEY_LESSON_MISTAKES
        }

    companion object {
        val KEY_TEST_MISTAKES = stringPreferencesKey("test_mistakes")
        val KEY_LESSON_MISTAKES = stringPreferencesKey("lesson_mistakes")

        const val MAX_COUNT = 10

        /** Later nobody remembers the test. */
        private val KEEP_TIME = TimeUnit.DAYS.toMillis(7)
    }
}
