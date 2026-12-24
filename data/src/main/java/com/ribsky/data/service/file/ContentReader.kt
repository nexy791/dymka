package com.ribsky.data.service.file

import com.squareup.moshi.JsonAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Downloads the file and parses it. A broken file is deleted, so the next time it is downloaded again.
 * It is too slow for the main thread.
 */
suspend fun <T : Any> FileService.readContent(
    content: String,
    adapter: JsonAdapter<T>,
): Result<T> = withContext(Dispatchers.IO) {
    downloadAndGetFile(content).mapCatching { file ->
        runCatching { adapter.fromJson(file.readText())!! }
            .onFailure { file.delete() }
            .getOrThrow()
    }
}
