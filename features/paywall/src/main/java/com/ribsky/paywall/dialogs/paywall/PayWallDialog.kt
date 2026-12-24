package com.ribsky.paywall.dialogs.paywall

import android.annotation.SuppressLint
import android.content.DialogInterface
import androidx.core.view.isVisible
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.LinearLayoutManager
import com.ribsky.analytics.Analytics
import com.ribsky.common.R
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.alias.commonRaw
import com.ribsky.common.base.BaseSheetFullScreen
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.showBottomSheetDialog
import com.ribsky.common.utils.party.Party
import com.ribsky.common.utils.party.celebrate
import com.ribsky.common.utils.sound.SoundHelper.playSound
import com.ribsky.core.Resource
import com.ribsky.dialogs.factory.cats.CatsFactory
import com.ribsky.domain.model.top.BaseTopModel
import com.ribsky.navigation.features.PayWallNavigation
import com.ribsky.paywall.adapter.cats.CatsAdapter
import com.ribsky.paywall.adapter.more.CatsMoreAdapter
import com.ribsky.paywall.databinding.DialogPaywallBinding
import org.koin.androidx.viewmodel.ext.android.viewModel

class PayWallDialog(
    private val date: String = "",
    private val callback: PayWallNavigation.Callback? = null,
) : BaseSheetFullScreen<DialogPaywallBinding>(DialogPaywallBinding::inflate) {

    private val viewModel: PayWallViewModel by viewModel()

    override fun getTheme(): Int = R.style.AppPayWallBottomSheetDialogTheme

    private var concatAdapter: ConcatAdapter? = null
    private var adapterCats: CatsAdapter? = null
    private var adapterMore: CatsMoreAdapter? = null

    @SuppressLint("SetTextI18n")
    override fun initViews() = with(binding) {
        if (callback == null) dismiss()
        Analytics.logEvent(Analytics.Event.PAYWALL_OPEN)
        playSound(commonRaw.sound_ambient)
        konfettiView.celebrate(Party.rain)
        if (date.isNotEmpty()) chip2.text = "⏳ $date" else showFullPrice()
        btnGetDiscount.onTap {
            callback?.onDiscount()
            dismiss()
        }
        tvLater.onTap { showLater() }
        btnClose.onTap { showLater() }
        initTop()
    }

    @SuppressLint("SetTextI18n")
    private fun showFullPrice() = with(binding) {
        chip.isVisible = false
        chip2.isVisible = false
        imageView2.setImageResource(commonDrawable.cat_book)
        materialTextView2.text = "Більше можливостей із підпискою"
        materialTextView3.text = "Підписка dymka відкриває такі переваги:"
        btnGetDiscount.text = "Переглянути підписки"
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
                LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = concatAdapter
        }
    }

    override fun initObserves() = with(viewModel) {
        getTop()
        topStatus.observe(viewLifecycleOwner) {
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


    override fun clear() {
    }

    companion object {

        const val TAG = "PayWallDialog"

        fun newInstance(date: String, callback: PayWallNavigation.Callback) =
            PayWallDialog(date, callback)
    }


}
