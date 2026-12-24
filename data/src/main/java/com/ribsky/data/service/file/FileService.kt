package com.ribsky.data.service.file

import java.io.File

interface FileService {

    suspend fun downloadAndGetFile(content: String): Result<File>

    suspend fun delete()

    fun isFileExists(content: String): Boolean

    /** Downloads the file into a folder that the system does not clean. It is updated there like in the cache. */
    suspend fun keep(content: String): Result<File>

    fun isKept(content: String): Boolean

    /** The file goes back to the cache, if it is there. */
    fun release(content: String)
}
