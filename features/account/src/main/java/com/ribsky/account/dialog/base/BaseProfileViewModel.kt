package com.ribsky.account.dialog.base

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.ribsky.account.model.UserModel
import com.ribsky.billing.manager.SubManager
import com.ribsky.common.base.BaseViewModel
import com.ribsky.core.Resource
import com.ribsky.domain.usecase.config.GetDiscountUseCase

abstract class BaseProfileViewModel(
    subManager: SubManager,
    getDiscountUseCase: GetDiscountUseCase,
) : BaseViewModel(subManager, getDiscountUseCase) {

    protected val _userStatus: MutableLiveData<Resource<UserModel>> = MutableLiveData()
    val userStatus: LiveData<Resource<UserModel>> get() = _userStatus

    val userModel get() = _userStatus.value?.data

}
