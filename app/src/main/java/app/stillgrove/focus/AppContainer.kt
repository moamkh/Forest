package app.stillgrove.focus

import android.content.Context
import androidx.room.Room
import app.stillgrove.focus.data.FocusRepository
import app.stillgrove.focus.data.SettingsRepository
import app.stillgrove.focus.data.local.StillGroveDatabase
import app.stillgrove.focus.data.GitHubUpdateRepository
import app.stillgrove.focus.data.UpdateDownloadManager

class AppContainer(context: Context) {
    val settings = SettingsRepository(context)
    val database = Room.databaseBuilder(
        context,
        StillGroveDatabase::class.java,
        "still_grove.db",
    ).build()
    val repository = FocusRepository(database, settings)
    val exporter = app.stillgrove.focus.data.DataExporter(database, settings)
    val updateRepository = GitHubUpdateRepository()
    val updateDownloads = UpdateDownloadManager(context)
}
