package app.stillgrove.focus.focus

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import app.stillgrove.focus.StillGroveApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val app = context.applicationContext as StillGroveApp
        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.container.repository.reconcileExpiredSessions()
                if (intent.action == Intent.ACTION_BOOT_COMPLETED &&
                    app.container.repository.activeSession.first() != null
                ) {
                    FocusService.start(context)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
