package com.ribsky.bot.helper.bot

import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.FirebaseFunctionsException
import com.ribsky.billing.manager.SubManager
import com.ribsky.navigation.features.BotNavigation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

// The model, the prompt and the moderation are on the server: functions/cat.js
class BotHelperImpl(
    private val functions: FirebaseFunctions,
    private val subManager: SubManager,
) : BotHelper {

    // The last questions with their answers, so the cat remembers what the talk is about
    private val history = ArrayDeque<Map<String, String>>()

    override suspend fun getAnswer(
        question: String,
        isLesson: Boolean,
        callback: (answer: String) -> Unit,
        errorCallback: (error: String, ignoreError: Boolean) -> Unit,
    ) {
        val result = try {
            functions.getHttpsCallable("askCat")
                .call(
                    mapOf(
                        "question" to question,
                        "history" to history.toList(),
                        "isLesson" to isLesson,
                        "isPremium" to subManager.isSub(),
                    )
                )
                .await()
                .data as Map<*, *>
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            errorCallback(if (e.isLimit) limitMessage else "$errorMessage<br><br>Помилка: ${e.message}", false)
            return
        }

        val answer = result["answer"] as? String
        if (answer == null) {
            errorCallback(moderationMessage, true)
            return
        }

        remember(question, answer)
        callback(answer)
    }

    override suspend fun explainMistakes(review: BotNavigation.Review): Result<BotHelper.Explanation> = try {
        val result = functions.getHttpsCallable("explainMistakes")
            .withTimeout(REVIEW_TIMEOUT, TimeUnit.SECONDS)
            .call(
                mapOf(
                    "mistakes" to review.mistakes.map {
                        mapOf(
                            "task" to it.task,
                            "options" to it.options,
                            "picked" to it.picked,
                            "correct" to it.correct
                        )
                    },
                    "lesson" to review.lesson,
                    "isPremium" to subManager.isSub()
                )
            )
            .await()
            .data as Map<*, *>
        val explanation = BotHelper.Explanation(
            mistakes = (result["explanations"] as List<*>).map { it as? String },
            advice = result["advice"] as? String
        )
        remember(review.toQuestion(), explanation.toAnswer())
        Result.success(explanation)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(if (e.isLimit) BotHelper.LimitException() else e)
    }

    private val Exception.isLimit: Boolean
        get() = (this as? FirebaseFunctionsException)?.code == FirebaseFunctionsException.Code.RESOURCE_EXHAUSTED

    override fun remember(talk: BotNavigation.Talk) =
        remember(BotNavigation.Review(listOf(talk.mistake)).toQuestion(), talk.answer)

    private fun remember(question: String, answer: String) {
        history.addLast(mapOf("question" to question, "answer" to answer))
        if (history.size > MAX_HISTORY) history.removeFirst()
    }

    // The user may ask about the mistakes after the review
    private fun BotNavigation.Review.toQuestion() = mistakes.withIndex().joinToString("\n", "Поясни мої помилки:\n") {
        "${it.index + 1}. ${it.value.task} Моя відповідь: ${it.value.picked}. Правильна: ${it.value.correct}"
    }

    private fun BotHelper.Explanation.toAnswer() =
        (mistakes.mapIndexed { index, text -> "${index + 1}. ${text ?: "Без пояснення"}" } + listOfNotNull(advice))
            .joinToString("\n")

    private companion object {
        // 4 questions and 4 answers, the server takes as many: functions/index.js
        const val MAX_HISTORY = 4
        // The server itself gives up after two minutes: functions/index.js
        const val REVIEW_TIMEOUT = 125L
        const val errorMessage =
            "\uD83D\uDE05 Схоже, я не зможу відповісти на твоє запитання. Спробуй перефразувати його або звернися до вчителя"
        const val moderationMessage =
            "$errorMessage<br><br>Помилка: Запитання потенційно порушує правила спільноти"
        const val limitMessage =
            "Сьогодні я вже відповів на всі запитання, приходь завтра! \uD83D\uDE0A"
    }
}
