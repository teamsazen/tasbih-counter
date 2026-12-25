package app.khafi.data

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.core.content.edit
import app.khafi.BuildConfig
import app.khafi.core.Version
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

/** A newer version, and where its APK is. */
@Immutable
data class Update(val version: String, val apk: String)

/**
 * Asks GitHub once a day whether there is a newer release. It sends nothing about the
 * person or their counts, and stays quiet when there is no connection.
 */
class Updates(context: Context) {
    private val prefs = context.getSharedPreferences("updates", Context.MODE_PRIVATE)
    private val _available = MutableStateFlow(saved())
    private val _offer = MutableStateFlow<Update?>(null)

    /** Settings shows this for as long as it is newer than the app. */
    val available: StateFlow<Update?> = _available.asStateFlow()

    /** What to offer on home now. Empty once someone starts to count, or said later. */
    val offer: StateFlow<Update?> = _offer.asStateFlow()

    private var counting = false

    /** The app came to the front. */
    suspend fun look() {
        counting = false
        val now = System.currentTimeMillis()
        // A clock that was set back must not stop it for good.
        if (now - prefs.getLong(CHECKED, 0) !in 0 until DAY) {
            val found = try {
                withContext(Dispatchers.IO) { latest() }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }
            if (found != null) {
                prefs.edit {
                    putLong(CHECKED, now)
                    putString(VERSION, found.version)
                    putString(APK, found.apk)
                }
                _available.value = saved()
            }
        }
        _offer.value = _available.value?.takeIf { !counting && it.version != prefs.getString(LATER, null) }
    }

    /** A count is never interrupted. The offer comes back the next time the app opens. */
    fun hold() {
        counting = true
        _offer.value = null
    }

    /** Not again for this version. */
    fun later() {
        prefs.edit { putString(LATER, _offer.value?.version) }
        _offer.value = null
    }

    private fun saved(): Update? {
        val update = Update(prefs.getString(VERSION, null) ?: return null, prefs.getString(APK, null) ?: return null)
        val current = Version.of(BuildConfig.VERSION_NAME) ?: return null
        return update.takeIf { Version.of(it.version)?.let { new -> new > current } == true }
    }

    private fun latest(): Update? {
        val connection = URL(LATEST).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 8_000
            connection.readTimeout = 8_000
            // Without this, Android would send the phone's model along.
            connection.setRequestProperty("User-Agent", "tasbih-counter")
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            if (connection.responseCode != HttpURLConnection.HTTP_OK) return null
            val release = json.decodeFromString<Release>(connection.inputStream.bufferedReader().use { it.readText() })
            val apk = release.assets.map { it.url }.firstOrNull { it.startsWith(DOWNLOADS) && it.endsWith(".apk") } ?: return null
            return Update(release.tag.removePrefix("v"), apk)
        } finally {
            connection.disconnect()
        }
    }

    @Serializable
    private class Release(@SerialName("tag_name") val tag: String, val assets: List<Asset>)

    @Serializable
    private class Asset(@SerialName("browser_download_url") val url: String)

    companion object {
        const val CHANGELOG = "https://github.com/teamsazen/tasbih-counter/blob/main/CHANGELOG.md"
        private const val LATEST = "https://api.github.com/repos/teamsazen/tasbih-counter/releases/latest"
        private const val DOWNLOADS = "https://github.com/teamsazen/tasbih-counter/releases/download/"
        private const val DAY = 24 * 60 * 60 * 1000L
        private const val CHECKED = "checked"
        private const val VERSION = "version"
        private const val APK = "apk"
        private const val LATER = "later"
        private val json = Json { ignoreUnknownKeys = true }
    }
}
