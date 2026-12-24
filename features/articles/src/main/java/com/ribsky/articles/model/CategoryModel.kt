package com.ribsky.articles.model

data class CategoryModel(
    val name: String,
    val type: Type,
    val selected: Boolean = false
) {
    enum class Type {
        ALL,
        SAVED,
        UNREAD,
        OTHER
    }

    companion object {
        fun default() = listOf(
            CategoryModel(
                name = "\uD83D\uDC08 Всі",
                type = Type.ALL,
                selected = true
            ),
            CategoryModel(
                name = "❤️ Збережені",
                type = Type.SAVED
            ),
            CategoryModel(
                name = "Непрочитані",
                type = Type.UNREAD
            )
        )
    }

}
