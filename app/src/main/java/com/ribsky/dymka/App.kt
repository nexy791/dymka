package com.ribsky.dymka

import android.app.Application
import android.content.SharedPreferences
import android.content.pm.ApplicationInfo
import android.os.Build
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.Firebase
import com.google.firebase.initialize
import com.revenuecat.purchases.LogLevel
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration
import com.ribsky.bot.di.botDi
import com.ribsky.common.utils.sound.SoundHelper
import com.ribsky.common.utils.theme.AppTheme
import com.ribsky.data.utils.crypto.CryptoManager
import com.ribsky.dymka.di.billingDi
import com.ribsky.dymka.di.commonDi
import com.ribsky.dymka.di.dataDi
import com.ribsky.dymka.di.dbDi
import com.ribsky.dymka.di.domainUi
import com.ribsky.dymka.di.fireDi
import com.ribsky.dymka.di.mapperDi
import com.ribsky.dymka.di.navDi
import com.ribsky.dymka.di.prefsDi
import com.ribsky.dymka.di.uiDi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.core.Koin
import org.koin.core.context.GlobalContext.startKoin

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        initComponents()
    }

    private fun initComponents() {
        // Newer versions of Android keep the choice themselves
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) AppTheme.apply(this)
        initFirebase()
        initKoin()
        initMediaPlayers()
        initCat()
    }

    private fun initFirebase() {
        Firebase.initialize(this)
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(appCheckProvider)
    }

    private fun initKoin() {
        val koin = startKoin {
            androidContext(this@App)
            modules(
                listOf(
                    uiDi,
                    domainUi,
                    dataDi,
                    fireDi,
                    prefsDi,
                    dbDi,
                    navDi,
                    billingDi,
                    mapperDi,
                    commonDi,
                    botDi
                )
            )
        }.koin
        openStorage(koin)
    }

    // The first screen needs the encrypted storage at once, and the key of the phone is slow to get.
    // This thread gets it while the system prepares the screen
    private fun openStorage(koin: Koin) {
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                koin.get<SharedPreferences>()
                koin.get<CryptoManager>()
            }
        }
    }

    private fun initMediaPlayers() {
        SoundHelper.setContext(this)
    }

    private fun initCat() {
        val isDebuggable = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        Purchases.logLevel = if (isDebuggable) LogLevel.DEBUG else LogLevel.ERROR
        Purchases.configure(
            PurchasesConfiguration.Builder(this, "goog_zEmHIafiljJfZrJzzFuvKNsTloJ").build()
        )
    }
}
