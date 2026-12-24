package com.ribsky.data.repository

import com.ribsky.billing.manager.SubManager
import com.ribsky.data.mapper.note.NoteMapper
import com.ribsky.data.model.NoteApiModel
import com.ribsky.data.service.offline.notes.NotesDao
import com.ribsky.domain.model.note.BaseNoteModel
import com.ribsky.domain.repository.AuthRepository
import com.ribsky.domain.repository.NotesRepository

class NotesRepositoryImpl(
    private val notesDao: NotesDao,
    private val noteMapper: NoteMapper,
    private val subManager: SubManager,
    private val authRepository: AuthRepository,
) : NotesRepository {
    override suspend fun addNote(note: String, paragraphId: String): Boolean {
        val owner = getOwner()
        if (notesDao.get(owner, paragraphId).size >= LIMIT_FOR_NOTES && !subManager.isSub()) return false
        notesDao.insert(NoteApiModel(note, paragraphId, owner = owner))
        return true
    }

    override suspend fun getNotesForParagraph(paragraphId: String): List<BaseNoteModel> =
        notesDao.get(getOwner(), paragraphId).map { noteMapper.map(it) }

    override suspend fun getNotes(): List<BaseNoteModel> =
        notesDao.getAll(getOwner()).map { noteMapper.map(it) }

    override suspend fun deleteNote(id: Int) {
        notesDao.delete(id)
    }

    override suspend fun deleteAll(owner: String) {
        notesDao.deleteAll(owner)
    }

    private suspend fun getOwner(): String {
        val owner = authRepository.token.orEmpty()
        // The versions up to 3.0.4 had no guests, so their notes wait for a real account
        if (owner.isNotEmpty() && !authRepository.isGuest) notesDao.claim(owner)
        return owner
    }

    companion object {
        private const val LIMIT_FOR_NOTES = 20
    }
}