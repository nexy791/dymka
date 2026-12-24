package com.ribsky.domain.usecase.test

import com.ribsky.domain.model.word.BaseWordModel
import com.ribsky.domain.repository.TestRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

interface GetTestContentUseCase {

    suspend fun getContent(content: String): Result<List<BaseWordModel>>

    suspend fun getContentAll(): Result<List<BaseWordModel>>
}

class GetTestContentUseCaseImpl(
    private val testRepository: TestRepository,
) : GetTestContentUseCase {
    override suspend fun getContent(content: String): Result<List<BaseWordModel>> =
        testRepository.getContent(content)

    override suspend fun getContentAll(): Result<List<BaseWordModel>> {
        val tests = testRepository.getTests()
        // Every file may wait for its update, so they are read at the same time
        val contents = coroutineScope {
            tests.map { async { testRepository.getContent(it.content).getOrNull().orEmpty() } }.awaitAll()
        }
        return Result.success(contents.flatten())
    }
}
