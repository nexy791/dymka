package com.ribsky.settings.ui.settings

import android.content.Intent
import android.widget.Toast
import androidx.core.app.NotificationManagerCompat
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.ribsky.analytics.Analytics
import com.ribsky.auth.save.SaveProgressAdapter
import com.ribsky.auth.save.SaveProgressSheet
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.base.BaseActivity
import com.ribsky.common.utils.Const
import com.ribsky.common.utils.ext.ActionExt.Companion.openAppPage
import com.ribsky.common.utils.ext.ActionExt.Companion.openLink
import com.ribsky.common.utils.ext.ActionExt.Companion.sendEmail
import com.ribsky.common.utils.ext.ActionExt.Companion.shareApp
import com.ribsky.common.utils.ext.AlertsExt.Companion.showAlert
import com.ribsky.common.utils.ext.AlertsExt.Companion.showChoiceAlert
import com.ribsky.common.utils.ext.AlertsExt.Companion.showGuestExitAlert
import com.ribsky.common.utils.ext.TapExt.Companion.onBackTap
import com.ribsky.common.utils.ext.TapExt.Companion.tapFeedback
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.common.utils.ext.WidthExt.Companion.limitContentWidth
import com.ribsky.common.utils.feedback.Feedback
import com.ribsky.common.utils.sound.SoundHelper.playSound
import com.ribsky.common.utils.theme.AppTheme
import com.ribsky.dialogs.consent.PrivacySheet
import com.ribsky.domain.repository.TextSizeRepository
import com.ribsky.dialogs.factory.notification.ReminderOffer.Companion.allowNotifications
import com.ribsky.navigation.features.LibraryNavigation
import com.ribsky.navigation.features.LoaderNavigation
import com.ribsky.navigation.features.ShopNavigation
import com.ribsky.navigation.features.ShopSource
import com.ribsky.navigation.features.open
import com.ribsky.navigation.features.show
import com.ribsky.settings.adapter.collaboration.CollaborationAdapter
import com.ribsky.settings.adapter.settings.SettingsAdapter
import com.ribsky.settings.adapter.settings.SettingsGroupDecoration
import com.ribsky.settings.databinding.ActivitySettingsBinding
import com.ribsky.settings.model.Settings
import com.ribsky.settings.ui.blocked.BlockedUsersActivity
import com.ribsky.settings.ui.collaboration.CollaborationActivity
import com.ribsky.settings.ui.delete.DeleteAccountActivity
import com.ribsky.settings.ui.reminder.ReminderSheet
import com.ribsky.settings.ui.review.ReviewCodeSheet
import com.ribsky.settings.ui.text.TextSizeSheet
import com.ribsky.settings.utils.Settings as SettingsList
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class SettingsActivity :
    BaseActivity<SettingsViewModel, ActivitySettingsBinding>(
        ActivitySettingsBinding::inflate
    ) {

    override val viewModel: SettingsViewModel by viewModel()

    private val shopNavigation: ShopNavigation by inject()
    private val libraryNavigation: LibraryNavigation by inject()
    private val loaderNavigation: LoaderNavigation by inject()
    private val textSizeRepository: TextSizeRepository by inject()

    private var mAdapter: SettingsAdapter? = null
    private var versionTaps = 0

    override fun initView() {
        initToolbar()
        initAdapter()
        initRecycler()
        supportFragmentManager.setFragmentResultListener(TextSizeSheet.RESULT, this) { _, _ -> updateList() }
    }

    private fun initToolbar() = with(binding) {
        toolBar.onBackTap {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun initAdapter() {
        mAdapter = SettingsAdapter(onVersionClick = ::countVersionTap) {
            processClick(it)
        }
    }

    // The entry for the reviewers of the store: five taps on the version
    private fun countVersionTap() {
        versionTaps++
        if (versionTaps % REVIEW_TAPS == 0) showBottomSheetDialog(ReviewCodeSheet())
    }

    private fun initRecycler() = with(binding.recyclerView) {
        layoutManager = LinearLayoutManager(this@SettingsActivity)
        val saveProgress = SaveProgressAdapter {
            Analytics.logEvent(Analytics.Event.GUEST_SAVE_CLICK)
            showBottomSheetDialog(SaveProgressSheet())
        }
        saveProgress.isShown = viewModel.isGuest
        val collaboration = CollaborationAdapter {
            startActivity(Intent(this@SettingsActivity, CollaborationActivity::class.java))
        }
        adapter = ConcatAdapter(saveProgress, collaboration, mAdapter)
        addItemDecoration(SettingsGroupDecoration(this@SettingsActivity))
        limitContentWidth()
    }

    private fun updateList() {
        val notifications = viewModel.notifications.value!!
        val isAllowed = NotificationManagerCompat.from(this).areNotificationsEnabled()
        mAdapter?.submitList(
            SettingsList.getList(
                theme = AppTheme.get(this),
                textSize = textSizeRepository.textSize,
                isSoundOn = Feedback.SOUND.isOn(this),
                isVibrationOn = Feedback.VIBRATION.isOn(this),
                reminder = notifications.getReminderText(isAllowed),
                isNewsOn = notifications.isNewsOn && isAllowed,
                version = packageManager.getPackageInfo(packageName, 0).versionName.orEmpty()
            )
        )
    }

    // If the colors change, the system creates the screen again
    private fun pickTheme() = showChoiceAlert(
        title = "Тема",
        items = AppTheme.entries.map { it.title },
        selectedIndex = AppTheme.get(this).ordinal
    ) { index ->
        Analytics.logEvent(Analytics.Event.THEME_CHANGE)
        AppTheme.set(this, AppTheme.entries[index])
        updateList()
    }

    // The tap that switches it on comes before the change, so the user hears or feels the answer only now
    private fun switchSound() {
        Analytics.logEvent(Analytics.Event.SOUND_CHANGE)
        Feedback.SOUND.toggle(this)
        playSound(commonRaw.sound_tap)
        updateList()
    }

    private fun switchVibration() {
        Analytics.logEvent(Analytics.Event.VIBRATION_CHANGE)
        Feedback.VIBRATION.toggle(this)
        if (Feedback.VIBRATION.isOn(this)) binding.root.tapFeedback(sound = null)
        updateList()
    }

    private fun switchNews() {
        Analytics.logEvent(Analytics.Event.NEWS_CHANGE)
        val isAllowed = NotificationManagerCompat.from(this).areNotificationsEnabled()
        viewModel.setNewsOn(!(viewModel.notifications.value!!.isNewsOn && isAllowed))
        if (viewModel.notifications.value!!.isNewsOn) allowNotifications(viewModel::updateNotifications)
    }

    private fun processClick(type: Settings.Type) {
        when (type) {
            Settings.Type.SHARE -> shareApp()
            Settings.Type.SUPPORT -> {
                shopNavigation.open(this@SettingsActivity, ShopSource.SETTINGS)
            }

            Settings.Type.CONTACT -> contact()
            Settings.Type.THEME -> pickTheme()
            Settings.Type.TEXT_SIZE -> showBottomSheetDialog(TextSizeSheet())
            Settings.Type.SOUND -> switchSound()
            Settings.Type.VIBRATION -> switchVibration()
            Settings.Type.RULES -> openLink(Const.RULES_LINK)
            Settings.Type.PRIVACY -> showBottomSheetDialog(PrivacySheet())
            Settings.Type.BLOCKED -> startActivity(Intent(this, BlockedUsersActivity::class.java))
            Settings.Type.REMINDER -> showBottomSheetDialog(ReminderSheet())
            Settings.Type.NEWS -> switchNews()
            Settings.Type.RATE -> openAppPage()
            Settings.Type.EXIT -> if (viewModel.isGuest) signOutGuest() else signOut()
            Settings.Type.DELETE -> startActivity(Intent(this, DeleteAccountActivity::class.java))
            Settings.Type.LIBRARY -> libraryNavigation.navigate(this@SettingsActivity)
        }
    }

    private fun contact() {
        sendEmail(
            subject = "Підтримка",
            text = ""
        )
    }

    private fun signOut() {
        Toast.makeText(this, "Зберігаємо прогрес…", Toast.LENGTH_SHORT).show()
        viewModel.signOut()
    }

    private fun showSignOutError() {
        showAlert(
            title = "Прогрес не збережено",
            message = "Не вдалося зберегти прогрес, перевір підключення до інтернету. " +
                "Якщо вийти зараз, останні результати буде втрачено",
            positiveButton = "Скасувати",
            positiveAction = {},
            negativeButton = "Все одно вийти",
            negativeAction = { viewModel.signOut(isWithoutSaving = true) }
        )
    }

    private fun signOutGuest() = showGuestExitAlert(
        onExit = { viewModel.signOut(isWithoutSaving = true) }
    )

    override fun initObs() = with(viewModel) {
        status.observe(this@SettingsActivity) {
            if (it) loaderNavigation.navigate(this@SettingsActivity)
        }
        notifications.observe(this@SettingsActivity) { updateList() }
        signOutError.observe(this@SettingsActivity) { showSignOutError() }
    }

    override fun onResume() {
        super.onResume()
        viewModel.updateNotifications()
    }

    override fun clear() {
        mAdapter = null
    }

    private companion object {
        private const val REVIEW_TAPS = 5
    }
}
