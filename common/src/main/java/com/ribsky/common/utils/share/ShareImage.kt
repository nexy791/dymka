package com.ribsky.common.utils.share

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.activity.ComponentActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.*

@SuppressLint("StaticFieldLeak")
class ShareImage {

    companion object Builder {

        private var description: String? = null
        private var view: View? = null
        private var context: ComponentActivity? = null

        private var image: Bitmap? = null

        fun addDescription(description: String) = apply {
            Builder.description = description
        }

        fun addView(view: View) = apply {
            Builder.view = view
        }

        fun addContext(context: ComponentActivity) = apply {
            Builder.context = context
        }

        fun build(): ShareImage {
            if (view != null) buildImage()
            return ShareImage()
        }

        private fun buildImage() {
            if (view!!.width == 0 || view!!.height == 0) return

            image = Bitmap.createBitmap(view!!.width, view!!.height, Bitmap.Config.ARGB_8888)
                .also { view!!.draw(Canvas(it)) }
        }

        private fun saveImage(context: Context, image: Bitmap): File? = runCatching {
            File(context.cacheDir, UUID.randomUUID().toString() + ".png").apply {
                outputStream().use { out -> image.compress(Bitmap.CompressFormat.PNG, 100, out) }
            }
        }.getOrNull()

        private fun createShareIntent(context: Context, description: String?, file: File?) {

            val stickerAssetUri =
                file?.let { FileProvider.getUriForFile(context, context.packageName, it) }

            val shareIntent: Intent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, description)
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                putExtra(Intent.EXTRA_STREAM, stickerAssetUri)
                type = "image/*"
            }

            context.startActivity(Intent.createChooser(shareIntent, null))
        }
    }

    // Packing the picture into a file takes too long for the main thread
    fun share() {
        val context = context!!
        val description = description
        val image = image
        context.lifecycleScope.launch {
            val file = withContext(Dispatchers.IO) { image?.let { saveImage(context, it) } }
            createShareIntent(context, description, file)
        }
    }

    fun clear() {
        description = null
        view = null
        image = null
        context = null
    }
}
