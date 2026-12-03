package app.limpet

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.graphics.Color
import android.os.Bundle
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import app.limpet.service.TerminalService
import app.limpet.session.SessionHolder
import app.limpet.ui.terminal.TerminalScreen
import app.limpet.ui.theme.LimpetTheme
import androidx.compose.ui.graphics.Color as ComposeColor

class MainActivity : ComponentActivity() {

    /** Sessions of the bound [TerminalService]; null until the binding is up. */
    private var sessions by mutableStateOf<SessionHolder?>(null)

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            sessions = (binder as TerminalService.LocalBinder).service.sessions
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            sessions = null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The terminal is dark, so the system bars use light icons in both themes.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        // Started, not only bound, so that the service outlives this activity.
        TerminalService.start(this)
        bindService(Intent(this, TerminalService::class.java), connection, Context.BIND_AUTO_CREATE)

        setContent {
            LimpetTheme {
                val current = sessions
                if (current == null) {
                    Box(Modifier.fillMaxSize().background(ComposeColor.Black))
                } else {
                    key(current) { TerminalScreen(current) }
                }
            }
        }
    }

    override fun onDestroy() {
        unbindService(connection)
        super.onDestroy()
    }
}
