package com.ribsky.common.ui.recycler

import androidx.recyclerview.widget.DiffUtil

/**
 * Finds the changes of a list.
 *
 * @param id the same for two items when they are the same row, `{}` for a list that has only one
 * @param content the same for two items when the row looks the same
 * @param payload not null when the view of a changed row has to stay the same, so it does not blink
 */
fun <T : Any> itemCallback(
    id: (T) -> Any?,
    content: (T) -> Any? = { it },
    payload: (old: T, new: T) -> Any? = { _, _ -> null },
): DiffUtil.ItemCallback<T> = object : DiffUtil.ItemCallback<T>() {

    override fun areItemsTheSame(oldItem: T, newItem: T): Boolean = id(oldItem) == id(newItem)

    override fun areContentsTheSame(oldItem: T, newItem: T): Boolean =
        content(oldItem) == content(newItem)

    override fun getChangePayload(oldItem: T, newItem: T): Any? = payload(oldItem, newItem)
}
