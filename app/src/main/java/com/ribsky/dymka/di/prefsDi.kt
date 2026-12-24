package com.ribsky.dymka.di

import com.ribsky.core.storage.Storage
import com.ribsky.dymka.storage.EncryptedStorageMigration
import org.koin.dsl.module

val prefsDi = module {

    // The first screen needs the values at once, so the file is opened while the system prepares the screen
    single(createdAtStart = true) {
        Storage(get(), "dymka", EncryptedStorageMigration(get()))
    }
}
