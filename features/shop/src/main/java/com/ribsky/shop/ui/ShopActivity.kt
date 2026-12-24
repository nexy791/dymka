package com.ribsky.shop.ui

import android.text.method.LinkMovementMethod
import androidx.core.content.IntentCompat
import androidx.core.text.parseAsHtml
import androidx.core.view.isGone
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.redmadrobot.lib.sd.LoadingStateDelegate
import com.revenuecat.purchases.models.StoreProduct
import com.ribsky.analytics.Analytics
import com.ribsky.billing.BillingState
import com.ribsky.billing.client.PurchaseState
import com.ribsky.billing.wrapper.BillingClientWrapper
import com.ribsky.common.base.BaseActivity
import com.ribsky.common.utils.ext.ActionExt.Companion.openSubscriptions
import com.ribsky.common.utils.ext.ActionExt.Companion.sendEmail
import com.ribsky.common.utils.ext.AlertsExt.Companion.showAlert
import com.ribsky.common.utils.ext.TapExt.Companion.onBackTap
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.animateChanges
import com.ribsky.common.utils.ext.ViewExt.Companion.formatHours
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadImage
import com.ribsky.common.utils.party.Party
import com.ribsky.common.utils.party.celebrate
import com.ribsky.core.Resource
import com.ribsky.dialogs.factory.cats.CatsFactory
import com.ribsky.dialogs.factory.error.ErrorFactory.Companion.showErrorDialog
import com.ribsky.domain.model.top.BaseTopModel
import com.ribsky.navigation.features.LoaderNavigation
import com.ribsky.navigation.features.ShareStoryNavigation
import com.ribsky.navigation.features.ShopNavigation
import com.ribsky.shop.adapter.cats.CatsAdapter
import com.ribsky.shop.adapter.more.CatsMoreAdapter
import com.ribsky.shop.databinding.ActivityShopBinding
import com.ribsky.shop.dialogs.sub.SubDialog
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

    private var concatAdapter: ConcatAdapter? = null
    private var adapterCats: CatsAdapter? = null
    private var adapterMore: CatsMoreAdapter? = null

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
    }

    private fun initTop() {
        adapterCats = CatsAdapter {
            showBottomSheetDialog(CatsFactory().createDialog())
        }
        adapterMore = CatsMoreAdapter {
            showBottomSheetDialog(CatsFactory().createDialog())
        }
        concatAdapter = ConcatAdapter(adapterCats, adapterMore)
        binding.rvCats.apply {
            layoutManager =
                LinearLayoutManager(this@ShopActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = concatAdapter
        }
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
        btnSub23.onTap {
            showBottomSheetDialog(SubDialog.newInstance(viewModel.discount, itemList, callback))
        }
        btnWelcome.onTap {
            showBottomSheetDialog(SubDialog.newInstance(viewModel.discount, itemList, callback))
        }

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

    private fun initSubBtn() = with(binding.btnSub) {
        onTap {
            if (viewModel.isSub) {
                val weeklyList = listOf(
                    BillingClientWrapper.Product.WEEKLY,
                    BillingClientWrapper.Product.WEEKLY_LITE,
                    BillingClientWrapper.Product.WEEKLY_FULL
                )
                val monthlyList = listOf(
                    BillingClientWrapper.Product.MONTHLY,
                    BillingClientWrapper.Product.MONTHLY_LITE,
                    BillingClientWrapper.Product.MONTHLY_FULL
                )
                val yearList = listOf(
                    BillingClientWrapper.Product.YEARLY_LITE,
                    BillingClientWrapper.Product.YEARLY_FULL
                )
                val lifetimeList = listOf(
                    BillingClientWrapper.Product.LIFETIME,
                    BillingClientWrapper.Product.LIFETIME_LITE,
                    BillingClientWrapper.Product.LIFETIME_FULL
                )
                when (val sku = viewModel.sku) {
                    in weeklyList -> sku?.sku?.let { showCancelDialog(it) } ?: showCancelDialog("")
                    in monthlyList -> sku?.sku?.let { showCancelDialog(it) } ?: showCancelDialog("")
                    in yearList -> sku?.sku?.let { showCancelDialog(it) } ?: showCancelDialog("")
                    in lifetimeList -> showCancelDialogPermanent()
                    else -> showCancelDialog("")
                }
            } else {
                showBottomSheetDialog(
                    SubDialog.newInstance(viewModel.discount, itemList, callback)
                )
            }
        }
    }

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
        binding.textDescription.apply {
            movementMethod = LinkMovementMethod.getInstance()
            text = """
Підписка поновлюється автоматично, поки її не скасувати у налаштуваннях або в магазині.<br>
Скасування в будь-який момент<br>
«Назавжди» оплачується один раз і не поновлюється<br><br>
<a href="https://ribsky.com/dymka/privacy/?lang=uk">Політика конфіденційності</a><br><a href="https://ribsky.com/dymka/rules/?lang=uk">Правила користування</a>
            """.trimIndent().parseAsHtml()
        }
    }

    private fun showRestoreDialog() {
        showAlert(
            title = "Відновити покупки",
            message = "Переконайся, що ти використовуєш свій платіжний обліковий запис для відновлення покупок",
            positiveButton = "Відновити",
            negativeButton = "Підтримка",
            positiveAction = {
                billingClientWrapper.restorePurchases { r ->
                    r.fold(
                        onSuccess = {
                            if (it == PurchaseState.ACTIVE) {
                                loaderNavigation.navigate(this@ShopActivity)
                            } else {
                                showPurchaseAlert(
                                    title = "Покупок не знайдено",
                                    message = "У цьому платіжному обліковому записі немає активного Преміуму. Перевір, чи той обліковий запис вибрано в магазині, або напиши в підтримку"
                                )
                            }
                        },
                        onFailure = {
                            showErrorDialog(message = it.message ?: "Помилка відновлення покупок")
                        }
                    )
                }
            },
            negativeAction = {
                sendEmail(
                    subject = "Відновлення покупок dymka",
                    text = "Надіслано із застосунку dymka"
                )
            }
        )
    }

    private fun showPurchaseAlert(title: String, message: String) = showAlert(
        title = title,
        message = message,
        positiveButton = "Добре",
        negativeButton = "Підтримка",
        positiveAction = {},
        negativeAction = {
            sendEmail(
                subject = "Покупка dymka",
                text = "Надіслано із застосунку dymka"
            )
        }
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
        getUser()
        discountStatus.observe(this@ShopActivity) {
            when (it.status) {
                Resource.Status.LOADING -> {}
                Resource.Status.SUCCESS -> {
                    initBilling()
                    initDiscount()
                }

                Resource.Status.ERROR -> {
                    initBilling()
                    initDiscount()
                }
            }
        }
        userStatus.observe(this@ShopActivity) {
            when (it.status) {
                Resource.Status.LOADING -> {}
                Resource.Status.SUCCESS -> {
                    updateProfileImage(it.data?.image)
                    getTop()
                }

                Resource.Status.ERROR -> showErrorDialog(it.exception?.localizedMessage) { finish() }
            }
        }
        topStatus.observe(this@ShopActivity) {
            when (it.status) {
                Resource.Status.LOADING -> {}
                Resource.Status.SUCCESS -> updateTop(it.data!!)
                Resource.Status.ERROR -> {}
            }
        }
    }

    private fun updateTop(data: List<BaseTopModel>) {
        adapterCats?.submitList(data)
        adapterMore?.submitList(listOf(Unit))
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
                    showErrorDialog(it.localizedMessage) { finish() }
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
                        PurchaseState.ACTIVE -> loaderNavigation.navigate(this)
                        PurchaseState.PENDING -> showPurchaseAlert(
                            title = "Очікуємо на оплату",
                            message = "Преміум увімкнеться, щойно магазин підтвердить платіж. Купувати ще раз не потрібно"
                        )

                        PurchaseState.INACTIVE -> showPurchaseAlert(
                            title = "Преміум ще не увімкнувся",
                            message = "Магазин прийняв покупку, але Преміум поки не активний. Зачекай кілька хвилин і натисни «Відновити» або напиши в підтримку"
                        )
                    }
                },
                onFailure = {
                    showErrorDialog(it.localizedMessage) { finish() }
                }
            )
        }
    }

    override fun clear() {
        billingClientWrapper.destroy()
    }
}
