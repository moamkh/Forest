package app.stillgrove.focus.data

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.File

data class UpdateDownloadStatus(
    val completed: Boolean,
    val failed: Boolean,
    val progress: Int?,
    val file: File?,
)

class UpdateDownloadManager(private val context: Context) {
    private val manager = context.getSystemService(DownloadManager::class.java)

    fun enqueue(update: AppUpdate): Long {
        val file = targetFile(update)
        if (file.exists()) file.delete()
        val request = DownloadManager.Request(Uri.parse(update.apkUrl))
            .setTitle("Still Grove ${update.versionName}")
            .setDescription("Downloading the latest tree and focus features")
            .setMimeType("application/vnd.android.package-archive")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, file.name)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(true)
        return manager.enqueue(request)
    }

    fun status(id: Long, update: AppUpdate): UpdateDownloadStatus {
        val cursor = manager.query(DownloadManager.Query().setFilterById(id))
        cursor.use {
            if (!it.moveToFirst()) return UpdateDownloadStatus(false, true, null, null)
            val state = it.getInt(it.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
            val downloaded = it.getLong(it.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
            val total = it.getLong(it.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
            val progress = if (total > 0) ((downloaded * 100) / total).toInt() else null
            val file = targetFile(update).takeIf { file -> file.exists() }
            return UpdateDownloadStatus(
                completed = state == DownloadManager.STATUS_SUCCESSFUL,
                failed = state == DownloadManager.STATUS_FAILED,
                progress = progress,
                file = file,
            )
        }
    }

    fun needsInstallPermission(): Boolean = !context.packageManager.canRequestPackageInstalls()

    fun openInstallSettings() {
        context.startActivity(
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}"),
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    fun install(file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        context.startActivity(
            Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
            },
        )
    }

    private fun targetFile(update: AppUpdate): File =
        File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "StillGrove-${update.versionName}.apk")
}
