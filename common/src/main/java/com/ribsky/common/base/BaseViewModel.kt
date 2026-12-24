package com.ribsky.common.base

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.ribsky.billing.BillingState
import com.ribsky.billing.manager.SubManager
import com.ribsky.core.Resource
import com.ribsky.domain.usecase.config.GetDiscountUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.java.KoinJavaComponent.inject

abstract class BaseViewModel(
    private val subManager: SubManager,
    private val getDiscountUseCase: GetDiscountUseCase,
) : ViewModel() {

    private val firebaseAuth: FirebaseAuth by inject(FirebaseAuth::class.java)

    protected val _discountStatus = MutableLiveData<Resource<BillingState>>()
    val discountStatus: LiveData<Resource<BillingState>> get() = _discountStatus

    // The welcome discount can start or end while the screen is open
    val discount: BillingState?
        get() = when (val state = _discountStatus.value?.data) {
            null, is BillingState.Infinite, is BillingState.Discount -> state
            else -> getWelcomeDiscount()
        }

    private val wasSub = subManager.isSub()

    // Premium that has come from the store after the screen was drawn
    val newPremium: Flow<Unit> = subManager.observeSub().filter { it && !wasSub }.map { }

    init {
        getIsFreeDiscountAvailable()
    }

    private fun getIsFreeDiscountAvailable() {
        _discountStatus.value = Resource.loading()
        viewModelScope.launch {

            if (subManager.isDiscount()) {
                _discountStatus.value = Resource.success(BillingState.Infinite())
                return@launch
            }

            // The discount for everyone comes first: a timer would promise that it ends sooner
            val result = getDiscountUseCase.invoke()
            result.fold(
                onSuccess = { _discountStatus.value = Resource.success(BillingState.Discount(it)) },
                onFailure = { _discountStatus.value = Resource.success(getWelcomeDiscount()) }
            )
        }
    }

    // Returns the date of the discount, an empty one means the full price
    fun isNeedToShowPayWall(callback: (Result<String>) -> Unit) {
        viewModelScope.launch {
            callback.invoke(getPayWallDate()?.let { Result.success(it) }
                ?: Result.failure(Throwable("No paywall")))
        }
    }

    private fun getPayWallDate(): String? {
        val state = discount
        if (subManager.isSub() || state == null) return null

        // After the first finished lesson or test the paywall always comes with a discount
        val isFirst = subManager.takeFirstPayWall()
        if (isFirst && state is BillingState.NoDiscount) subManager.startWelcomeDiscount()

        if (discount is BillingState.NoDiscount) {
            if (!subManager.isPayWallAllowed()) return null
            subManager.savePayWallShown()
            subManager.saveFullPriceSeen(true)
            return ""
        }
        return getDiscountDate()?.takeIf { isFirst || (0..2).random() == 2 }
    }

    // Shown on the next launch if the full price was seen and nothing was bought
    protected fun takeReturnPayWallDate(): String? {
        if (subManager.isSub() || !subManager.isFullPriceSeen()) return null
        val state = discount ?: return null
        subManager.saveFullPriceSeen(false)
        if (state is BillingState.NoDiscount) subManager.startWelcomeDiscount()
        return getDiscountDate()
    }

    private fun getWelcomeDiscount(): BillingState {
        val registerTime = firebaseAuth.currentUser?.metadata?.creationTimestamp ?: 0
        return subManager.getWelcomeDiscountEnd(registerTime)
            ?.let { BillingState.WelcomeDiscount(it) }
            ?: BillingState.NoDiscount
    }

    private fun getDiscountDate(): String? = when (val state = discount) {
        is BillingState.Discount -> state.date
        is BillingState.Infinite -> state.date
        is BillingState.WelcomeDiscount -> state.endsAt.toString()
        is BillingState.NoDiscount, null -> null
    }

    val isSub get() = subManager.isSub()

}