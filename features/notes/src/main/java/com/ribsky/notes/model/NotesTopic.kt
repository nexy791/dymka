package com.ribsky.notes.model

import com.ribsky.domain.model.note.BaseNoteModel
import com.ribsky.domain.model.note.NoteGroup
import com.ribsky.domain.model.paragraph.BaseParagraphModel

/** The notes of one topic, a row of «Мій конспект». */
data class NotesTopic(
    val id: String,
    val name: String,
    /** Null for the notes that belong to no topic. */
    val image: String?,
    val notes: List<Note>,
) {

    data class Note(val id: Int, val text: String)

    /** A note that has the searched words. */
    data class Found(val note: Note, val topicId: String, val topicName: String)

    companion object {

        /** Topics go in the order of the course, the answers of the cat come last. */
        fun create(
            notes: List<BaseNoteModel>,
            topics: List<BaseParagraphModel>,
            toPlain: (String) -> String,
        ): List<NotesTopic> {
            val groups = notes.groupBy { it.paragraphId }
            fun build(id: String, name: String, image: String?) = groups[id]?.let { list ->
                NotesTopic(id, name, image, list.map { Note(it.id, toPlain(it.text).trim()) })
            }
            val known = topics.sortedBy { it.sort }.mapNotNull { build(it.id, it.name, it.image) }
            // The course may lose a topic, its notes stay with the user
            val lost = (groups.keys - topics.map { it.id }.toSet() - NoteGroup.BOT)
                .mapNotNull { build(it, "Інші записи", null) }
            return known + lost + listOfNotNull(build(NoteGroup.BOT, "Відповіді кота", null))
        }

        /** The notes with all the [words], also when they stand in the name of the topic. */
        fun List<NotesTopic>.search(words: String): List<Found> {
            val parts = words.simplify().split(" ").filter { it.isNotEmpty() }
            if (parts.isEmpty()) return emptyList()
            return flatMap { topic ->
                val name = topic.name.simplify()
                topic.notes
                    .filter { note -> note.text.simplify().let { text -> parts.all { it in text || it in name } } }
                    .map { Found(it, topic.id, topic.name) }
            }
        }

        fun List<NotesTopic>.toShareText(): String = joinToString("\n\n", prefix = "Мій конспект\n\n") { topic ->
            topic.name + topic.notes.joinToString("") { "\n• ${it.text}" }
        }

        // The stress marks and the kinds of the apostrophe do not matter for a search
        private fun String.simplify() = lowercase()
            .replace(STRESS, "")
            .replace(APOSTROPHES, "'")
            .replace(SPACES, " ")

        private val STRESS = Regex("\u0301")
        private val APOSTROPHES = Regex("[’ʼ‘`´]")
        private val SPACES = Regex("\\s+")
    }
}
