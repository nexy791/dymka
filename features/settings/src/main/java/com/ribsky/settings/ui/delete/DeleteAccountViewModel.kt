package com.ribsky.settings.ui.delete

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ribsky.billing.manager.SubManager
import com.ribsky.core.Resource
import com.ribsky.core.mapper.ResultMapper.Companion.asResource
import com.ribsky.domain.usecase.auth.DeleteAccountUseCase
import com.ribsky.domain.usecase.auth.IsGuestUseCase
import kotlinx.coroutines.launch

class DeleteAccountViewModel(
    private val deleteAccountUseCase: DeleteAccountUseCase,
    isGuestUseCase: IsGuestUseCase,
    subManager: SubManager,
) : ViewModel() {

    private val _status = MutableLiveData<Resource<Unit>>()
    val status: LiveData<Resource<Unit>> get() = _status

    val isGuest: Boolean = isGuestUseCase.invoke()
    val isSub: Boolean = subManager.isSub()

    fun deleteAccount(idToken: String?) {
        viewModelScope.launch {
            _status.value = Resource.loading()
            _status.value = deleteAccountUseCase.invoke(idToken).asResource()
        }
    }
}
