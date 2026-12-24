package com.ribsky.paywall.dialogs.paywall

import android.content.DialogInterface
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding
import com.ribsky.analytics.Analytics
import com.ribsky.common.R
import com.ribsky.common.alias.Inflate
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.base.BaseSheetFullScreen
import com.ribsky.common.ui.cats.CatsRow
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.common.utils.ext.observeResource
import com.ribsky.common.utils.party.Party
import com.ribsky.common.utils.party.celebrate
import com.ribsky.common.utils.sound.SoundHelper.playSound
import com.ribsky.dialogs.factory.cats.CatsFactory
import com.ribsky.navigation.features.PayWallNavigation
import nl.dionsegijn.konfetti.xml.KonfettiView
import org.koin.androidx.viewmodel.ext.android.viewModel

abstract class BasePayWallDialog<VB : ViewBinding>(
    inflate: Inflate<VB>,
    private val callback: PayWallNavigation.Callback?,
) : BaseSheetFullScreen<VB>(inflate) {

    private val viewModel: PayWallViewModel by viewModel()

    private var cats: CatsRow? = null

    override fun getTheme(): Int = R.style.AppPayWallBottomSheetDialogTheme

    protected fun start(event: Analytics.Event, konfettiView: KonfettiView) {
        if (callback == null) dismiss()
        Analytics.logEvent(event)
        playSound(commonRaw.sound_ambient)
        konfettiView.celebrate(Party.rain)
    }

    protected fun initBtns(btnGetDiscount: View, tvLater: View, btnClose: View, onGetDiscount: () -> Unit) {
        btnGetDiscount.onTap {
            onGetDiscount()
            dismiss()
        }
        tvLater.onTap { showLater() }
        btnClose.onTap { showLater() }
    }

    protected fun initTop(rvCats: RecyclerView) {
        cats = CatsRow(rvCats) { showBottomSheetDialog(CatsFactory().createDialog()) }
    }

    private fun showLater() {
        callback?.onLater()
        dismiss()
    }

    // The back gesture means the same as the button
    override fun onCancel(dialog: DialogInterface) {
        super.onCancel(dialog)
        callback?.onLater()
    }

    override fun initObserves() = with(viewModel) {
        getTop()
        topStatus.observeResource(viewLifecycleOwner, onError = {}) { cats?.show(it) }
    }
}
