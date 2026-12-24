package com.ribsky.common.base

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.ViewModel
import androidx.viewbinding.ViewBinding
import com.ribsky.common.alias.InflateActivity

abstract class BaseActivity<VM : ViewModel, VB : ViewBinding>(
    private val inflate: InflateActivity<VB>,
) : AppCompatActivity() {

    protected abstract val viewModel: VM
    protected lateinit var binding: VB

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = inflate.invoke(layoutInflater)
        setContentView(binding.root)
        initCutout()
        initView()
        initObs()
    }

    /** A camera on the long side of the screen covers the left or the right edge in landscape. */
    private fun initCutout() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { view, insets ->
            val cutout = insets.getInsets(WindowInsetsCompat.Type.displayCutout())
            view.updatePadding(left = cutout.left, right = cutout.right)
            if (cutout.left == 0 && cutout.right == 0) return@setOnApplyWindowInsetsListener insets
            WindowInsetsCompat.Builder(insets)
                .setInsets(WindowInsetsCompat.Type.displayCutout(), Insets.of(0, cutout.top, 0, cutout.bottom))
                .build()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        clear()
    }

    abstract fun initView()
    abstract fun initObs()
    abstract fun clear()
}
