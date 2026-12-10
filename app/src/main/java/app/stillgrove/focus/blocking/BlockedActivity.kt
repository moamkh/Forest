package app.stillgrove.focus.blocking

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import app.stillgrove.focus.MainActivity
import app.stillgrove.focus.StillGroveApp
import app.stillgrove.focus.domain.TreeCatalog
import app.stillgrove.focus.focus.FocusService
import app.stillgrove.focus.ui.components.GroveButton
import app.stillgrove.focus.ui.components.GroveCard
import app.stillgrove.focus.ui.components.GroveOutlinedButton
import app.stillgrove.focus.ui.components.TreeArtwork
import app.stillgrove.focus.ui.theme.StillGroveTheme
import kotlinx.coroutines.launch

class BlockedActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sessionId = intent.getStringExtra(EXTRA_SESSION_ID)
        val schedule = intent.getStringExtra(EXTRA_SCHEDULE)
        val blockedPackage = intent.getStringExtra(EXTRA_PACKAGE).orEmpty()
        val appLabel = try {
            packageManager.getApplicationLabel(packageManager.getApplicationInfo(blockedPackage, 0)).toString()
        } catch (_: PackageManager.NameNotFoundException) {
            blockedPackage
        }
        onBackPressedDispatcher.addCallback(this) { returnToFocus() }
        setContent {
            var confirmGiveUp by remember { mutableStateOf(false) }
            StillGroveTheme {
                Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    Text(if (sessionId != null) "Your tree is still growing" else "This is quiet time", style = MaterialTheme.typography.headlineLarge)
                    Text(if (sessionId != null) "$appLabel is outside your focus choices." else "$appLabel is blocked by ${schedule ?: "Time Guard"}.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TreeArtwork(TreeCatalog.get("oak"), 0.7f, modifier = Modifier.fillMaxWidth().height(260.dp))
                    GroveCard {
                        Text(
                            if (sessionId != null) "Return to Still Grove to keep your tree. You can also end the session honestly and let it wither." else "Take a breath. You can change or pause this schedule from Still Grove when you need to.",
                            modifier = Modifier.padding(20.dp),
                            textAlign = TextAlign.Center,
                        )
                    }
                    GroveButton(if (sessionId != null) "Return to my tree" else "Open Still Grove", onClick = ::returnToFocus)
                    if (sessionId != null) GroveOutlinedButton("End session and wither", onClick = { confirmGiveUp = true })
                }
                if (confirmGiveUp) {
                    AlertDialog(
                        onDismissRequest = { confirmGiveUp = false },
                        title = { Text("End this focus session?") },
                        text = { Text("The tree will wither and no coins will be awarded.") },
                        confirmButton = {
                            TextButton(onClick = {
                                val app = application as StillGroveApp
                                lifecycleScope.launch {
                                    sessionId?.let { app.container.repository.abandonSession(it) }
                                    FocusService.stop(this@BlockedActivity)
                                    returnToFocus()
                                }
                            }) { Text("End and wither", color = MaterialTheme.colorScheme.error) }
                        },
                        dismissButton = { TextButton(onClick = { confirmGiveUp = false }) { Text("Keep growing") } },
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        isShowing = true
        BlockedNotifier.dismiss(this)
    }

    override fun onPause() {
        isShowing = false
        super.onPause()
    }

    private fun returnToFocus() {
        BlockedNotifier.dismiss(this)
        startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
        finish()
    }

    companion object {
        @Volatile internal var isShowing: Boolean = false
            private set
        const val EXTRA_PACKAGE = "blocked_package"
        const val EXTRA_SESSION_ID = "session_id"
        const val EXTRA_SCHEDULE = "schedule_label"
    }
}
