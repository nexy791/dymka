package com.ribsky.common.utils.ext

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import com.ribsky.core.Resource

/** Calls one of the blocks for every new state. */
fun <T> LiveData<Resource<T>>.observeResource(
    owner: LifecycleOwner,
    onLoading: () -> Unit = {},
    onError: (Throwable?) -> Unit,
    onSuccess: (T) -> Unit,
) = observe(owner) {
    when (it.status) {
        Resource.Status.LOADING -> onLoading()
        Resource.Status.SUCCESS -> onSuccess(it.data!!)
        Resource.Status.ERROR -> onError(it.exception)
    }
}
