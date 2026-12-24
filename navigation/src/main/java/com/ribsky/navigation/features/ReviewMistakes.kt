package com.ribsky.navigation.features

import com.ribsky.domain.model.mistake.MistakeModel
import com.ribsky.domain.model.mistake.MistakesModel

/** The same mistakes without the review itself: the cat offers to explain them later. */
fun BotNavigation.Review.toMistakes(source: MistakesModel.Source, name: String) =
    MistakesModel(source, name, mistakes.map { MistakeModel(it.task, it.picked, it.correct) })
