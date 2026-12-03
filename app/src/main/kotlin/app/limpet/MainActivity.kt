package app.limpet

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.limpet.service.TerminalService
import app.limpet.ui.terminal.TerminalScreen
import app.limpet.ui.theme.LimpetTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The terminal is dark, so the system bars use light icons in both themes.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        TerminalService.start(this)
        val sessions = (application as LimpetApplication).sessions
        setContent {
            LimpetTheme {
                TerminalScreen(sessions)
            }
        }
    }
}
