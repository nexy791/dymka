package com.ribsky.top.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import com.ribsky.top.databinding.LayoutTopBinding
import com.ribsky.top.utils.getMedal

class LayoutTopView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseTopView(context, attrs, defStyleAttr) {

    private val binding = LayoutTopBinding.inflate(LayoutInflater.from(context), this, true)

    override val tvName get() = binding.tvName
    override val ivAccount get() = binding.ivAccount
    override val btnPlace get() = binding.btnPlace

    fun setPlace(place: Int) = with(binding.tvPlace) {
        visibility = VISIBLE
        text = getMedal(place) ?: place.toString()
        contentDescription = "$place місце"
    }
}
