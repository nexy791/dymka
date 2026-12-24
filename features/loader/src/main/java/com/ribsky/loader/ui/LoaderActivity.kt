package com.ribsky.loader.ui

import android.os.Bundle
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.logInWith
import com.ribsky.analytics.Analytics
import com.ribsky.billing.wrapper.BillingClientWrapper
import com.ribsky.common.base.BaseActivity
import com.ribsky.common.utils.ext.AlertsExt.Companion.showAlert
import com.ribsky.common.utils.ext.AlertsExt.Companion.showGuestExitAlert
import com.ribsky.common.utils.ext.AlertsExt.Companion.showGuestExitError
import com.ribsky.common.utils.ext.observeResource
import com.ribsky.dialogs.consent.ConsentSheet.Companion.askConsent
import com.ribsky.domain.exceptions.Exceptions
import com.ribsky.domain.model.user.BaseUserModel
import com.ribsky.loader.databinding.ActivityLoaderBinding
import com.ribsky.navigation.features.AuthNavigation
import com.ribsky.navigation.features.MainNavigation
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class LoaderActivity :
    BaseActivity<LoaderViewModel, ActivityLoaderBinding>(ActivityLoaderBinding::inflate) {

    override val viewModel: LoaderViewModel by viewModel()

    private val mainNavigation: MainNavigation by inject()
    private val authNavigation: AuthNavigation by inject()

    private val billingClientWrapper: BillingClientWrapper by inject()

    private class Quote(val text: String, val author: String)

    private val quotes = listOf(
        Quote("Нації вмирають не від інфаркту. Спочатку їм відбирає мову", "Ліна Костенко"),
        Quote("Мова росте елементарно разом з душею народу", "Іван Франко"),
        Quote("Рідна мова на чужині ще милішою стає", "Павло Грабовський"),
        Quote("Чужу мову можна вивчити за шість років, а свою треба вчити все життя", "Франсуа Вольтер"),
        Quote("Мова — душа кожної національності, її святості, її найцінніший скарб", "Іван Огієнко"),
        Quote("Щоб мова тобі повністю відкрилася, маєш бути залюбленим в неї", "Олесь Гончар"),
        Quote("Мова вмирає, коли наступне покоління втрачає розуміння значення слів", "Василь Голобородько"),
        Quote("Мова — це наша національна ознака, в мові — наша культура, сутність нашої свідомості", "Іван Огієнко"),
        Quote("І возвеличимо на диво і розум наш, і наш язик", "Тарас Шевченко"),
        Quote("Нове життя нового прагне слова", "Максим Рильський"),
        Quote("Мова — духовне багатство народу", "Василь Сухомлинський"),
        Quote("Мова вдосконалює серце і розум народу, розвиває їх", "Олесь Гончар"),
        Quote("Здається — кращого немає нічого в Бога, як Дніпро та наша славная країна", "Тарас Шевченко"),
        Quote("Мова зникає не тому, що її не вчать інші, а тому, що нею не говорять ті, хто її знає", "Хосе-Марія Арце"),
        Quote("Яке прекрасне рідне слово! Воно — не світ, а всі світи", "Володимир Сосюра"),
        Quote("Без усякої іншої науки ще можна обійтися, без знання рідної мови обійтися не можна", "Олександр Олесь"),
        Quote("Кожен із нас має гордитися своєю чудовою мовою, адже вона того варта", "Олесь Гончар"),
        Quote("Бринить-співає наша мова, чарує, тішить і п’янить", "Олександр Олесь"),
        Quote("Коли забудеш рідну мову, забудеш душу ти свою", "Володимир Сосюра"),
        Quote("А мова — це душа народу, народ без мови — не народ", "Володимир Сосюра"),
        Quote("Слова — це кольорові камінці. Мало їх назбирати — треба ще з них навчитися узори викладати", "Ірина Вільде")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        initBilling()
        if (savedInstanceState == null) logNotification()
    }

    private fun logNotification() {
        if (intent.hasExtra(Analytics.Event.REMINDER_OPEN.param)) Analytics.logEvent(Analytics.Event.REMINDER_OPEN)
        if (intent.hasExtra(KEY_MESSAGE)) {
            val topic = MainNavigation.getParams(intent.extras)?.type?.topic
            Analytics.logEvent(Analytics.Event.newsOpened(topic?.key))
        }
    }

    private fun initBilling() {
        billingClientWrapper.setup(this)
    }

    private fun getSubInfo(user: BaseUserModel) {
        val id = Firebase.auth.currentUser?.uid
        if (id != null) {
            Purchases.sharedInstance.logInWith(id,
                onSuccess = { _, _ ->
                    billingClientWrapper.getInventory { r ->
                        r.fold(
                            onSuccess = {
                                Purchases.sharedInstance.apply {
                                    setEmail(user.email)
                                    // Older versions sent the name too, null deletes it there
                                    setDisplayName(null)
                                    setCampaign(user.bioFrom.toString())
                                }
                                viewModel.loadData()
                            },
                            onFailure = {
                                showError(it.message.orEmpty().ifEmpty { "Помилка!" }) {
                                    getSubInfo(user)
                                }
                            }
                        )
                    }
                },
                onError = {
                    showError(it.message.ifEmpty { "Помилка!" }) {
                        viewModel.loadUser()
                    }
                }
            )
        } else {
            showError("Помилка!") {
                authNavigation.navigate(this@LoaderActivity)
            }
        }
    }

    override fun initView() {
        val quote = quotes.random()
        binding.tvQuote.text = quote.text
        binding.tvAuthor.text = "— ${quote.author}"
    }

    override fun initObs() = with(viewModel) {
        loadUser()
        statusUser.observeResource(
            this@LoaderActivity,
            onError = {
                when (val ex = it) {
                    is Exceptions.AuthException -> authNavigation.navigate(this@LoaderActivity)
                    else -> showError(ex?.localizedMessage.orEmpty()) {
                        viewModel.loadUser()
                    }
                }
            }
        ) {
            getSubInfo(it)
        }
        statusData.observeResource(
            this@LoaderActivity,
            onError = {
                showError(it?.localizedMessage.orEmpty()) {
                    viewModel.loadUser()
                }
            }
        ) {
            askConsent { navigateToMain() }
        }
        guestExit.observe(this@LoaderActivity) { result ->
            result
                .onSuccess { authNavigation.navigate(this@LoaderActivity) }
                .onFailure { showGuestExitError(onRetry = ::signOutGuest, onCancel = ::loadUser) }
        }
    }

    private fun navigateToMain() {
        lifecycleScope.launch {
            // The main screen would not open while the app is in the background
            lifecycle.currentStateFlow.first { it.isAtLeast(Lifecycle.State.RESUMED) }
            mainNavigation.navigate(this@LoaderActivity, MainNavigation.getParams(intent.extras))
        }
    }

    private fun showError(error: String, callback: () -> Unit) {
        // RevenueCat may answer when the screen is already closed
        if (isFinishing || isDestroyed) return
        showAlert(
            title = "Помилка",
            message = error.ifBlank { "Невідома помилка" },
            positiveButton = "Повторити",
            positiveAction = callback,
            negativeButton = "Вихід",
            negativeAction = { showExitConfirm { showError(error, callback) } },
            cancelable = false,
        )
    }

    // The sign-in screen clears the local progress
    private fun showExitConfirm(onCancel: () -> Unit) {
        if (Firebase.auth.currentUser?.isAnonymous == true) {
            showGuestExitAlert(
                onExit = viewModel::signOutGuest,
                onStay = onCancel
            )
            return
        }
        showAlert(
            title = "Вийти з акаунта?",
            message = "Прогрес, який ще не збережено онлайн, буде втрачено",
            positiveButton = "Назад",
            positiveAction = onCancel,
            negativeButton = "Вийти",
            negativeAction = { authNavigation.navigate(this) },
            cancelable = false,
        )
    }

    override fun clear() {
        billingClientWrapper.destroy()
    }

    private companion object {
        // Firebase adds it to every message that it shows
        const val KEY_MESSAGE = "google.message_id"
    }
}
