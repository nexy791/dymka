package com.ribsky.dymka.storage

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.core.DataMigration
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.io.IOException
import javax.crypto.AEADBadTagException

/**
 * Takes the values over from the versions up to 3.0.4, which encrypted them. Nothing else needs androidx.security,
 * the library goes together with this class when nobody updates from these versions any more.
 */
class EncryptedStorageMigration(
    private val context: Context,
) : DataMigration<Preferences> {

    // The keys of the encryption lie in the same file, so it is never empty. A new user has no such file
    override suspend fun shouldMigrate(currentData: Preferences): Boolean =
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE).all.isNotEmpty()

    override suspend fun migrate(currentData: Preferences): Preferences = try {
        SharedPreferencesMigration({ openPreferences() }).migrate(currentData)
    } catch (e: AEADBadTagException) {
        // The file came from another phone and its key stayed there, so nothing can read it any more.
        // The user signs in again and the progress comes from the server
        currentData
    } catch (e: SecurityException) {
        // The values are broken
        currentData
    } catch (e: IOException) {
        // The keys are broken
        currentData
    }

    override suspend fun cleanUp() {
        // The lessons were encrypted too, they are downloaded again
        context.cacheDir.listFiles { file -> file.extension == "json" }?.forEach { it.delete() }
        context.deleteSharedPreferences(FILE_KEYS)
        context.deleteSharedPreferences(NAME)
    }

    private fun openPreferences(): SharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        return EncryptedSharedPreferences.create(
            context,
            NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    private companion object {
        const val NAME = "dymka"

        // The keys of the encrypted lessons, androidx.security keeps them in this file
        const val FILE_KEYS = "__androidx_security_crypto_encrypted_file_pref__"
    }
}
