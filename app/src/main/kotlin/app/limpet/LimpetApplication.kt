package app.limpet

import android.app.Application
import app.limpet.session.SessionHolder

class LimpetApplication : Application() {

    /** Terminal sessions of the app process. */
    val sessions: SessionHolder by lazy { SessionHolder(this) }
}
