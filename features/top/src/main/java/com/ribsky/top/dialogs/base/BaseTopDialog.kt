package com.ribsky.top.dialogs.base

import android.content.DialogInterface
import android.view.View
import androidx.annotation.RawRes
import androidx.core.view.isGone
import androidx.viewbinding.ViewBinding
import com.ribsky.analytics.Analytics
import com.ribsky.common.alias.Inflate
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.base.BaseSheet
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatPoints
import com.ribsky.common.utils.ext.ViewExt.Companion.formatStarsCount
import com.ribsky.common.utils.ext.ViewExt.Companion.formatUserName
import com.ribsky.common.utils.ext.ViewExt.Companion.vibrate
import com.ribsky.common.utils.sound.SoundHelper.playSound
import com.ribsky.navigation.features.TopDialogsNavigation
import com.ribsky.top.view.BaseTopView

/** Compares the user with the closest ones in the ranking. */
abstract class BaseTopDialog<VB : ViewBinding>(
    inflate: Inflate<VB>,
    private val type: TopDialogsNavigation.Type?,
    private val users: List<TopDialogsNavigation.UserModel>,
    private val onDismiss: () -> Unit,
) : BaseSheet<VB>(inflate) {

    final override fun initViews() {
        if (type == null) dismiss() else initViews(type)
    }

    protected abstract fun initViews(type: TopDialogsNavigation.Type)

    /** @param rows the places of the users in the order of the list, the first one is the user of the app */
    protected fun show(
        btnNext: View,
        rows: List<BaseTopView>,
        event: Analytics.Event,
        @RawRes sound: Int,
        animate: () -> Unit,
    ) {
        btnNext.onTap { dismiss() }
        if (users.isEmpty()) {
            dismiss()
        } else {
            if (users.size < rows.size) rows.last().isGone = true
            rows.zip(users).forEach { (row, user) ->
                row.showUser(user.name.formatUserName(user.hasPrem), user.avatar, user.score, getIcon())
            }
            binding.root.postDelayed({
                animate()
                vibrate()
                playSound(sound)
            }, 1000)
        }
        Analytics.logEvent(event)
    }

    /** What is missing to overtake the user in this place of the list, null when there is nobody. */
    protected fun getMissing(place: Int): String? {
        val rival = users.getOrNull(place) ?: return null
        // The same number is not enough
        val missing = rival.score - users.first().score + 1
        return if (type == TopDialogsNavigation.Type.TESTS) missing.formatPoints() else missing.formatStarsCount()
    }

    private fun getIcon() = when (type) {
        TopDialogsNavigation.Type.TESTS -> commonDrawable.ic_outline_collections_bookmark_24
        else -> commonDrawable.ic_round_star_border_24
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        onDismiss()
    }
}
