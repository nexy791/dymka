package com.ribsky.test.ui.blitz.settings

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.ribsky.analytics.Analytics
import com.ribsky.billing.manager.SubManager
import com.ribsky.common.base.BaseViewModel
import com.ribsky.domain.model.blitz.BlitzSettings
import com.ribsky.domain.model.test.BaseTestModel
import com.ribsky.domain.usecase.blitz.BlitzInteractor
import com.ribsky.domain.usecase.config.GetDiscountUseCase
import com.ribsky.domain.usecase.test.TestInteractor
import com.ribsky.test.model.BlitzTime
import com.ribsky.test.model.CheckItem
import kotlinx.coroutines.launch

/** Nothing is saved until the user presses the button. */
class BlitzSettingsViewModel(
    private val testInteractor: TestInteractor,
    private val blitzInteractor: BlitzInteractor,
    private val subManager: SubManager,
    private val getDiscountUseCase: GetDiscountUseCase,
) : BaseViewModel(subManager, getDiscountUseCase) {

    private val _tests: MutableLiveData<List<CheckItem>> = MutableLiveData()
    val tests: LiveData<List<CheckItem>> get() = _tests

    private val settings = blitzInteractor.getSettings()

    private var allTests = emptyList<BaseTestModel>()

    // Null for all the open tests, so the ones that Premium opens are chosen at once
    private var chosen: Set<String>? = settings.tests

    var time = BlitzTime.of(settings.time)
    var goal: Int? = settings.goal

    val isAllChosen: Boolean get() = _tests.value.orEmpty().all { it.isChecked || it.isClosed }
    val isAnyChosen: Boolean get() = _tests.value.orEmpty().any { it.isChecked }

    /** Also after a purchase. */
    fun load() {
        viewModelScope.launch {
            allTests = testInteractor.getTests()
                .filter { !it.isInProgress() && !it.isCollection }
                .sortedWith(compareBy({ isClosed(it) }, { it.sort }))
            // The chosen tests may be closed again or leave the list
            if (allTests.none { isChosen(it) }) chosen = null
            show()
        }
    }

    private fun isClosed(test: BaseTestModel): Boolean = test.hasPrem && !isSub

    private fun isChosen(test: BaseTestModel): Boolean =
        !isClosed(test) && chosen?.contains(test.id) != false

    private fun show() {
        _tests.value = allTests.map {
            CheckItem(
                id = it.id,
                title = it.title,
                picture = CheckItem.Picture.Test(it),
                isChecked = isChosen(it),
                isClosed = isClosed(it)
            )
        }
    }

    fun toggle(id: String) {
        val current = allTests.filter(::isChosen).map { it.id }.toSet()
        choose(if (id in current) current - id else current + id)
    }

    fun toggleAll() = if (isAllChosen) choose(emptySet()) else choose(getOpenIds())

    private fun choose(ids: Set<String>) {
        chosen = ids.takeIf { it != getOpenIds() }
        show()
    }

    private fun getOpenIds(): Set<String> = allTests.filterNot(::isClosed).map { it.id }.toSet()

    fun save() {
        Analytics.logEvent(Analytics.Event.BLITZ_SETTINGS_SAVE)
        Analytics.logEvent(Analytics.Event.blitzTime(time.seconds))
        Analytics.logEvent(Analytics.Event.blitzGoal(goal))
        blitzInteractor.setSettings(BlitzSettings(time.seconds, goal, chosen))
    }
}
