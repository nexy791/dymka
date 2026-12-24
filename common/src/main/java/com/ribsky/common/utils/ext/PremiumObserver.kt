package com.ribsky.common.utils.ext

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.ribsky.common.base.BaseViewModel
import kotlinx.coroutines.launch

/** The store can confirm a payment minutes or days later. A screen below another one waits until it is back in front. */
fun AppCompatActivity.observeNewPremium(viewModel: BaseViewModel, action: () -> Unit) {
    lifecycleScope.launch {
        repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.newPremium.collect { action() }
        }
    }
}
