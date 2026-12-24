package com.ribsky.auth.save

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ribsky.core.Event
import com.ribsky.core.Resource
import com.ribsky.core.mapper.ResultMapper.Companion.asResource
import com.ribsky.domain.usecase.auth.SaveGuestUseCase
import kotlinx.coroutines.launch

class SaveProgressViewModel(
    private val saveGuestUseCase: SaveGuestUseCase,
) : ViewModel() {

    private val _status: Event<Resource<Unit>> = Event()
    val status: LiveData<Resource<Unit>> get() = _status

    fun save(idToken: String) {
        viewModelScope.launch {
            _status.value = saveGuestUseCase.invoke(idToken).asResource()
        }
    }
}
