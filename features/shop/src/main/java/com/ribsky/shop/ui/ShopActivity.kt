package com.ribsky.shop.ui

import androidx.core.content.IntentCompat
import androidx.core.view.isGone
import com.redmadrobot.lib.sd.LoadingStateDelegate
import com.revenuecat.purchases.models.StoreProduct
import com.ribsky.analytics.Analytics
import com.ribsky.billing.BillingState
import com.ribsky.billing.client.PurchaseState
import com.ribsky.billing.wrapper.BillingClientWrapper
import com.ribsky.common.base.BaseActivity
import com.ribsky.common.ui.cats.CatsRow
import com.ribsky.common.ui.snackbar.ActionSnackbar
import com.ribsky.common.utils.ext.ActionExt.Companion.openSubscriptions
import com.ribsky.common.utils.ext.ActionExt.Companion.sendEmail
import com.ribsky.common.utils.ext.AlertsExt.Companion.showAlert
import com.ribsky.common.utils.ext.TapExt.Companion.onBackTap
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.animateChanges
import com.ribsky.common.utils.ext.ViewExt.Companion.formatHours
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.common.utils.ext.WidthExt.Companion.limitContentWidth
import com.ribsky.common.utils.ext.observeNewPremium
import com.ribsky.common.utils.ext.observeResource
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadImage
import com.ribsky.common.utils.party.Party
import com.ribsky.common.utils.party.celebrate
import com.ribsky.dialogs.factory.cats.CatsFactory
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorAndFinish
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorDialog
import com.ribsky.navigation.features.LoaderNavigation
import com.ribsky.navigation.features.ShareStoryNavigation
import com.ribsky.navigation.features.ShopNavigation
import com.ribsky.shop.databinding.ActivityShopBinding
import com.ribsky.shop.dialogs.sub.SubDialog
import com.ribsky.shop.utils.showSubscriptionTerms
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class ShopActivity :
    BaseActivity<ShopViewModel, ActivityShopBinding>(ActivityShopBinding::inflate) {

    override val viewModel: ShopViewModel by viewModel()

    private val shareNavigation: ShareStoryNavigation by inject()
    private val loaderNavigation: LoaderNavigation by inject()

    private val analyticEventFrom: Analytics.Event by lazy {
        IntentCompat.getParcelableExtra(
            intent,
            ShopNavigation.PARAM,
            ShopNavigation.Params::class.java
        )?.param
            ?: Analytics.Event.PREMIUM_BUY_FROM_UNKNOWN
    }

    private val itemList = mutableListOf<StoreProduct>()
    private var state: LoadingStateDelegate? = null

    private val billingClientWrapper: BillingClientWrapper by inject()

    private var cats: CatsRow? = null

    private val callback: SubDialog.Callback = object : SubDialog.Callback {

        override fun onResult(product: StoreProduct) {
            buyItem(product)
        }

        override fun onDiscount() {
            shareNavigation.navigate(this@ShopActivity)
        }
    }

    override fun initView() {
        Analytics.logEvent(Analytics.Event.PREMIUM_OPEN)
        initState()
        initToolbar()
        initShare()
        initSubBtn()
        initRestoreBtn()
        initTexts()
        initTop()
        binding.container.limitContentWidth()
    }

    private fun initTop() {
        cats = CatsRow(binding.rvCats) { showBottomSheetDialog(CatsFactory().createDialog()) }
    }

    private fun initDiscount() = with(binding) {
        when (val state = viewModel.discount) {
            is BillingState.Discount -> {
                cardDiscount.isGone = false
                cardWelcome.isGone = true
                cardShare.isGone = true
                tvDescPrice2.text = "Вітаємо! Ти маєш знижку на підписку до ${state.date!!}"
            }

            is BillingState.Infinite -> {
                cardDiscount.isGone = true
                cardWelcome.isGone = false
                cardShare.isGone = true
                tvTitleWelcome.text = "\uD83D\uDE3B Знижка назавжди!"
                tvDescWelcome.text = "Вітаємо! Ти маєш знижку на підписку!"
                chipWelcome.text = "\uD83C\uDF81 ${state.date}"
            }

            is BillingState.WelcomeDiscount -> {
                cardDiscount.isGone = true
                cardWelcome.isGone = false
                cardShare.isGone = true
                tvDescWelcome.text = "Вітаємо! Ти маєш знижку на підписку!"
                chipWelcome.text = "⏳ Залишилось: ${state.date.formatHours()}"
            }

            is BillingState.NoDiscount, null -> {
                cardDiscount.isGone = true
                cardWelcome.isGone = true
                cardShare.isGone = false
            }
        }
        if (viewModel.isSub) {
            cardShare.isGone = true
            cardDiscount.isGone = true
            cardWelcome.isGone = true
        }

    }

    private fun initOffer() {
        initBilling()
        initDiscount()
    }

    private fun initBilling() {
        billingClientWrapper.setup(this)
        getPricesSubs()
    }

    private fun initState() = with(binding) {
        state = LoadingStateDelegate(container, circleCenter).apply {
            root.animateChanges()
            showLoading()
        }
    }

    private fun initToolbar() = with(binding) {
        toolBar.onBackTap {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun initShare() = with(binding) {
        cardShare.onTap {
            shareNavigation.navigate(this@ShopActivity)
        }
    }

    private fun initSubBtn() = with(binding) {
        btnSub.onTap {
            if (viewModel.isSub) {
                when (val sku = viewModel.sku) {
                    BillingClientWrapper.Product.LIFETIME,
                    BillingClientWrapper.Product.LIFETIME_LITE,
                    BillingClientWrapper.Product.LIFETIME_FULL,
                    -> showCancelDialogPermanent()

                    BillingClientWrapper.Product.PROMO, null -> showCancelDialog("")
                    else -> showCancelDialog(sku.sku)
                }
            } else {
                showSubDialog()
            }
        }
        btnSub23.onTap { showSubDialog() }
        btnWelcome.onTap { showSubDialog() }
    }

    private fun showSubDialog() =
        showBottomSheetDialog(SubDialog.newInstance(viewModel.discount, itemList, callback))

    private fun initRestoreBtn() = with(binding.btnRestore) {
        onTap {
            showRestoreDialog()
        }
        isGone = viewModel.isSub
    }

    private fun initTexts() = with(binding) {
        if (viewModel.isSub) {
            tvTitle.text = "Підписку оформлено"
            tvDescription.text = "У тебе є доступ до\nусього контенту"
            btnSub.text = "Скасувати підписку"
            konfettiView.celebrate(Party.rain)
        } else {
            tvTitle.text = "Оформити підписку"
            tvDescription.text = "Підтримай українське \uD83C\uDDFA\uD83C\uDDE6\nЧастина уроків доступна й без підписки"
            btnSub.text = "Оформити підписку"
            konfettiView.stop(Party.rain)
        }
        textDescription.showSubscriptionTerms()
    }

    private fun showRestoreDialog() {
        showAlert(
            title = "Відновити покупки",
            message = "Переконайся, що ти використовуєш свій платіжний обліковий запис для відновлення покупок",
            positiveButton = "Відновити",
            negativeButton = "Підтримка",
            positiveAction = ::restorePurchases,
            negativeAction = {
                sendEmail(
                    subject = "Відновлення покупок dymka",
                    text = "Надіслано із застосунку dymka"
                )
            }
        )
    }

    private fun restorePurchases() {
        billingClientWrapper.restorePurchases { r ->
            r.fold(
                onSuccess = {
                    if (it == PurchaseState.ACTIVE) {
                        openPremium()
                    } else {
                        showPurchaseAlert(
                            title = "Покупок не знайдено",
                            message = "У цьому платіжному обліковому записі немає активного Преміуму. Перевір, чи той обліковий запис вибрано в магазині, або напиши в підтримку"
                        )
                    }
                },
                onFailure = {
                    showErrorDialog(
                        message = "Не вдалося відновити покупки. Перевір підключення до інтернету та спробуй ще раз",
                        error = it,
                        onRetry = ::restorePurchases
                    )
                }
            )
        }
    }

    // The other screens have been drawn without Premium, so the app starts again
    private fun openPremium() {
        // The answer to the purchase and the news about Premium come together
        if (isFinishing) return
        loaderNavigation.navigate(this)
        finish()
    }

    private fun showPurchaseAlert(title: String, message: String) = showAlert(
        title = title,
        message = message,
        positiveButton = "Добре",
        negativeButton = "Підтримка",
        positiveAction = {},
        negativeAction = ::askAboutPurchase
    )

    private fun showCancelled() {
        Analytics.logEvent(Analytics.Event.PREMIUM_BUY_CANCEL)
        ActionSnackbar.create(
            view = binding.root,
            message = "Оплату скасовано, гроші не списано",
            action = "Допомога",
            onAction = ::askAboutPurchase
        ).show()
    }

    private fun askAboutPurchase() = sendEmail(
        subject = "Покупка dymka",
        text = "Надіслано із застосунку dymka"
    )

    private fun showCancelDialogPermanent() {
        showAlert(
            title = "Підписка",
            message = "У тебе оформлений одноразовий платіж, тож Преміум твій назавжди.\n\nТи не можеш скасувати підписку, тому що кошти не списуються",
            positiveButton = "Закрити",
            negativeButton = "Підтримка",
            positiveAction = {},
            negativeAction = {
                sendEmail(
                    subject = "Скасування підписки",
                    text = ""
                )
            }
        )
    }

    private fun showCancelDialog(sku: String) {
        showAlert(
            title = "Ти впевнений?",
            message = "Ти втратиш доступ до всього, що дає Преміум",
            positiveButton = "Скасувати",
            negativeButton = "Закрити",
            positiveAction = {
                openSubscriptions(sku)
            },
            negativeAction = {}
        )
    }

    override fun initObs() = with(viewModel) {
        observeNewPremium(this, ::openPremium)
        getUser()
        discountStatus.observeResource(this@ShopActivity, onError = { initOffer() }) { initOffer() }
        userStatus.observeResource(this@ShopActivity, onError = { showErrorAndFinish(it, ::getUser) }) {
            updateProfileImage(it.image)
            getTop()
        }
        topStatus.observeResource(this@ShopActivity, onError = {}) { cats?.show(it) }
    }

    private fun updateProfileImage(image: String?) {
        image?.let { binding.imageAvatar.loadImage(it) }
    }

    private fun getPricesSubs() {
        billingClientWrapper.getPurchasesList() { r ->
            r.fold(
                onSuccess = {
                    itemList.addAll(it)
                    viewModel.saveFullPriceSeen()
                    binding.root.animateChanges()
                    state?.showContent()
                },
                onFailure = {
                    showErrorDialog(
                        message = "Не вдалося завантажити ціни. Перевір підключення до інтернету та спробуй ще раз",
                        error = it,
                        onRetry = ::getPricesSubs,
                        onDismiss = ::finish
                    )
                }
            )
        }
    }

    private fun buyItem(product: StoreProduct) {
        Analytics.logEvent(analyticEventFrom)
        Analytics.logEvent(
            Analytics.Event.PREMIUM_BUY_WITH.param +
            when (viewModel.discount) {
                is BillingState.Discount -> "discount"
                is BillingState.Infinite -> "infinite"
                is BillingState.NoDiscount -> "no_discount"
                is BillingState.WelcomeDiscount -> "welcome_discount"
                null -> "unknown"
            }
        )
        billingClientWrapper.purchase(product) { r ->
            r.fold(
                onSuccess = {
                    when (it) {
                        PurchaseState.ACTIVE -> openPremium()
                        PurchaseState.CANCELLED -> showCancelled()
                        PurchaseState.PENDING -> showPurchaseAlert(
                            title = "Очікуємо на оплату",
                            message = "Преміум увімкнеться, щойно магазин підтвердить платіж. Купувати ще раз не потрібно"
                        )

                        PurchaseState.INACTIVE -> showPurchaseAlert(
                            title = "Преміум ще не увімкнувся",
                            message = "Магазин прийняв покупку, але Преміум поки не активний. Зачекай кілька хвилин і натисни «Відновити» або напиши в підтримку"
                        )

                        PurchaseState.OWNED -> showPurchaseAlert(
                            title = "Ця покупка вже є в магазині",
                            message = "Платити ще раз не потрібно. Якщо платіж уже пройшов, натисни «Відновити» або напиши в підтримку"
                        )
                    }
                },
                onFailure = {
                    showErrorDialog(
                        message = "Оплата не пройшла. Перевір картку або вибери інший спосіб оплати",
                        error = it,
                        onRetry = { buyItem(product) }
                    )
                }
            )
        }
    }

    override fun clear() {
        billingClientWrapper.destroy()
    }
}
