package com.ribsky.notes.adapter

import com.google.firebase.storage.FirebaseStorage
import com.ribsky.common.alias.commonDrawable
import com.ribsky.common.ui.recycler.BindingAdapter
import com.ribsky.common.ui.recycler.itemCallback
import com.ribsky.common.utils.ext.TapExt.Companion.onTap
import com.ribsky.common.utils.ext.ViewExt.Companion.formatNotes
import com.ribsky.common.utils.glide.ImageLoader.Companion.loadImage
import com.ribsky.notes.databinding.ItemNotesTopicBinding
import com.ribsky.notes.model.NotesTopic
import org.koin.java.KoinJavaComponent

class NotesTopicAdapter(private val onClick: (NotesTopic) -> Unit) :
    BindingAdapter<NotesTopic, ItemNotesTopicBinding>(
        ItemNotesTopicBinding::inflate,
        itemCallback({ it.id })
    ) {

    private val storage: FirebaseStorage by KoinJavaComponent.inject(FirebaseStorage::class.java)

    override fun ItemNotesTopicBinding.bind(item: NotesTopic) {
        root.onTap { onClick(item) }
        tvTitle.text = item.name
        tvDescription.text = "${item.notes.size.formatNotes()} · ${item.notes.last().text.replace(SPACES, " ")}"
        val image = item.image
        if (image == null) {
            ivTopic.loadImage(commonDrawable.cat)
        } else {
            ivTopic.loadImage(storage.getReferenceFromUrl(image)) { placeholder(commonDrawable.placeholder_content) }
        }
    }

    private companion object {
        val SPACES = Regex("\\s+")
    }
}
