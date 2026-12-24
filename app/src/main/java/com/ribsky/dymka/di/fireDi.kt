package com.ribsky.dymka.di

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.crashlytics.crashlytics
import com.google.firebase.database.database
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.firestore
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.persistentCacheSettings
import com.google.firebase.functions.functions
import com.google.firebase.messaging.messaging
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.storage.storage
import org.koin.dsl.module

val fireDi = module {

    single { Firebase.auth.apply {
        setLanguageCode("uk")
    } }

    single {
        Firebase.firestore.apply {
            firestoreSettings = firestoreSettings {
                setLocalCacheSettings(
                    persistentCacheSettings {
                        setSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                    }
                )
            }
        }
    }

    single {
        Firebase.storage
    }

    single {
        Firebase.remoteConfig.apply {
            setConfigSettingsAsync(
                FirebaseRemoteConfigSettings.Builder()
                    .setMinimumFetchIntervalInSeconds(14400)
                    .setFetchTimeoutInSeconds(10)
                    .build()
            )
        }
    }

    single {
        Firebase.crashlytics
    }

    single { Firebase.functions("europe-west1") }

    single { Firebase.messaging }

    single { Firebase.database("https://dymka-ua-default-rtdb.europe-west1.firebasedatabase.app/") }
}
