package com.ribsky.domain.usecase.notes

import com.ribsky.domain.model.note.BaseNoteModel
import com.ribsky.domain.repository.NotesRepository

interface GetAllNotesUseCase {

    suspend fun invoke(): List<BaseNoteModel>
}

class GetAllNotesUseCaseImpl(
    private val notesRepository: NotesRepository,
) : GetAllNotesUseCase {

    override suspend fun invoke() = notesRepository.getNotes()
}
