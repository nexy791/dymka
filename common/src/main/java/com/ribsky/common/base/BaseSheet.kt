package com.ribsky.common.base

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewbinding.ViewBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.ribsky.common.R
import com.ribsky.common.alias.Inflate

abstract class BaseSheet<VB : ViewBinding>(
    private val inflate: Inflate<VB>,
) : BottomSheetDialogFragment() {

    /** A sheet of the full height is a screen of its own, small sheets may stand above it. */
    protected open val isFullScreen: Boolean get() = false

    // Two sheets never stand one above the other: the lower one is hidden and comes back when this one is closed
    private var lower: BaseSheet<*>? = null
    private var isCovered = false

    private var _binding: VB? = null
    protected val binding get() = _binding!!

    override fun getTheme(): Int = R.style.AppBottomSheetDialogTheme

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = inflate.invoke(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews()
        initObserves()
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = BottomSheetDialog(requireContext(), theme)
        dialog.behavior.apply {
            state = BottomSheetBehavior.STATE_EXPANDED
            skipCollapsed = true
        }
        return dialog
    }

    override fun onStart() {
        super.onStart()
        // The system shows every sheet again when the user returns to the app
        if (isCovered) dialog?.hide() else hideLower()
    }

    private fun hideLower() {
        if (lower != null) return
        lower = findVisible()
        lower?.isCovered = true
        lower?.dialog?.hide()
    }

    private fun showLower() {
        val sheet = lower ?: return
        lower = null
        // A tap here has already opened the next sheet: it stands above the same one
        val next = findVisible()
        if (next != null && (next.lower == null || next.lower === this)) {
            next.lower = sheet
            return
        }
        sheet.isCovered = false
        // A stopped one is shown by the system
        if (sheet.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) sheet.dialog?.show()
    }

    private fun findVisible(): BaseSheet<*>? = requireActivity().supportFragmentManager.findSheets().lastOrNull {
        it !== this && !it.isFullScreen && !it.isCovered && it.dialog?.isShowing == true
    }

    private fun FragmentManager.findSheets(): List<BaseSheet<*>> = fragments.flatMap {
        listOfNotNull(it as? BaseSheet<*>) + if (it.isAdded) it.childFragmentManager.findSheets() else emptyList()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        showLower()
        _binding = null
        clear()
    }

    abstract fun initViews()
    open fun initObserves() {}
    open fun clear() {}
}
