package app.stillgrove.focus.ui.blocking

import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class LauncherApp(val packageName: String, val label: String)

@Composable
fun rememberInstalledApps(): androidx.compose.runtime.State<List<LauncherApp>> {
    val context = LocalContext.current
    return produceState<List<LauncherApp>>(initialValue = emptyList()) {
        value = withContext(Dispatchers.IO) {
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            context.packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
                .mapNotNull { info ->
                    val packageName = info.activityInfo?.packageName ?: return@mapNotNull null
                    if (packageName == context.packageName) return@mapNotNull null
                    LauncherApp(packageName, info.loadLabel(context.packageManager).toString())
                }
                .distinctBy(LauncherApp::packageName)
                .sortedBy { it.label.lowercase() }
        }
    }
}
