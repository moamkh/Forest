package app.stillgrove.focus.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.core.content.FileProvider
import app.stillgrove.focus.data.local.FocusSessionEntity
import app.stillgrove.focus.data.local.PlantedTreeEntity
import app.stillgrove.focus.domain.StatsCalculator
import java.io.File

object ShareManager {
    fun shareProgress(context: Context, sessions: List<FocusSessionEntity>, trees: List<PlantedTreeEntity>) {
        val bitmap = Bitmap.createBitmap(1080, 1350, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(0xFFF7F5EE.toInt())
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF24483B.toInt()
            textAlign = Paint.Align.CENTER
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)
        }
        paint.textSize = 84f
        canvas.drawText("My Still Grove", 540f, 150f, paint)
        paint.textSize = 38f
        paint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.NORMAL)
        canvas.drawText("Focused time, growing one session at a time.", 540f, 215f, paint)
        canvas.drawOval(RectF(150f, 850f, 930f, 1020f), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFD7DFCE.toInt() })
        canvas.drawRect(RectF(515f, 470f, 565f, 930f), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF806348.toInt() })
        val foliage = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF416B50.toInt() }
        canvas.drawCircle(540f, 490f, 260f, foliage)
        canvas.drawCircle(330f, 600f, 180f, foliage)
        canvas.drawCircle(750f, 600f, 180f, foliage)
        val minutes = StatsCalculator.totalFocusSeconds(sessions) / 60
        paint.textSize = 58f
        canvas.drawText("$minutes focused minutes", 540f, 1100f, paint)
        paint.textSize = 40f
        canvas.drawText("${trees.count { !it.withered }} thriving trees · ${StatsCalculator.currentStreak(sessions)} day streak", 540f, 1175f, paint)
        paint.textSize = 28f
        canvas.drawText("Progress is personal. Tags and app activity are not included.", 540f, 1260f, paint)

        val directory = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(directory, "grove-progress.png")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "My focus is growing with Still Grove.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share your progress"))
    }
}
