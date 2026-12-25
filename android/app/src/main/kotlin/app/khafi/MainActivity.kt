package app.khafi

import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import app.khafi.ui.Root
import app.khafi.ui.VolumeKeys

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= 29) window.isNavigationBarContrastEnforced = false
        splash.setKeepOnScreenCondition { khafi.settings.settings.value == null || khafi.store.all.value.isEmpty() }
        setContent { Root(khafi) }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        val listener = VolumeKeys.listener
        if (listener == null || !keyCode.isVolume()) return super.onKeyDown(keyCode, event)
        // Holding the key repeats it, and a pocket holds keys a lot.
        if (event.repeatCount == 0) listener(keyCode == KeyEvent.KEYCODE_VOLUME_UP)
        return true
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean =
        (VolumeKeys.listener != null && keyCode.isVolume()) || super.onKeyUp(keyCode, event)

    private fun Int.isVolume() = this == KeyEvent.KEYCODE_VOLUME_UP || this == KeyEvent.KEYCODE_VOLUME_DOWN
}
