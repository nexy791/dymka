package com.ribsky.notes.ui.all

import androidx.core.text.parseAsHtml
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ribsky.core.Resource
import com.ribsky.domain.usecase.notes.GetAllNotesUseCase
import com.ribsky.domain.usecase.paragraph.ParagraphInteractor
import com.ribsky.notes.model.NotesTopic
import kotlinx.coroutines.launch

class MyNotesViewModel(
    private val getAllNotesUseCase: GetAllNotesUseCase,
    private val paragraphInteractor: ParagraphInteractor,
) : ViewModel() {

    private val _status = MutableLiveData<Resource<List<NotesTopic>>>()
    val status: LiveData<Resource<List<NotesTopic>>> get() = _status

    val topics: List<NotesTopic> get() = _status.value?.data.orEmpty()

    fun getNotes() {
        if (_status.value == null) _status.value = Resource.loading()
        viewModelScope.launch {
            _status.value = runCatching {
                NotesTopic.create(
                    getAllNotesUseCase.invoke(),
                    paragraphInteractor.getParagraphs()
                ) { it.parseAsHtml().toString() }
            }.fold({ Resource.success(it) }, { Resource.error(it) })
        }
    }
}
