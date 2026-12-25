package app.khafi

import android.app.Application
import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import app.khafi.data.KhafiDb
import app.khafi.data.SettingsStore
import app.khafi.data.TasbihStore
import app.khafi.feel.Hand
import app.khafi.feel.Haptics
import app.khafi.feel.Sounds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class KhafiApp : Application() {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val db by lazy {
        Room.databaseBuilder<KhafiDb>(this, "khafi.db")
            .setDriver(AndroidSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }

    val settings by lazy { SettingsStore(this, scope) }
    val store by lazy { TasbihStore(db.dao(), scope) }
    val haptics by lazy { Haptics(this) }
    val sounds by lazy { Sounds(this) }
    val hand by lazy { Hand(store, haptics, sounds, settings, scope) }

    override fun onCreate() {
        super.onCreate()
        store
        hand
    }
}

val Context.khafi: KhafiApp get() = applicationContext as KhafiApp
