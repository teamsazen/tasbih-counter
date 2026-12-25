package app.khafi

import android.app.Application
import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import app.khafi.data.KhafiDb
import app.khafi.data.SettingsStore
import app.khafi.data.TasbihStore
import app.khafi.data.Updates
import app.khafi.feel.Hand
import app.khafi.feel.Haptics
import app.khafi.feel.Sounds
import app.khafi.remind.Reminders
import app.khafi.widget.CountWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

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
    val updates by lazy { Updates(this) }
    val haptics by lazy { Haptics(this) }
    val sounds by lazy { Sounds(this) }
    val hand by lazy { Hand(store, haptics, sounds, settings, scope) }

    override fun onCreate() {
        super.onCreate()
        store
        hand
        scope.launch {
            settings.settings.filterNotNull()
                .distinctUntilChangedBy { it.reminder to it.reminderMinute }
                .collect { Reminders.schedule(this@KhafiApp, it) }
        }
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                scope.launch { if (settings.settings.filterNotNull().first().checkUpdates) updates.look() }
            }

            override fun onStop(owner: LifecycleOwner) {
                scope.launch { CountWidget().updateAll(this@KhafiApp) }
            }
        })
    }
}

val Context.khafi: KhafiApp get() = applicationContext as KhafiApp
