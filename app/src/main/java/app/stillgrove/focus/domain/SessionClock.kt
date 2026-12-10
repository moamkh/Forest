package app.stillgrove.focus.domain

import android.os.SystemClock
import app.stillgrove.focus.data.local.FocusSessionEntity

object SessionClock {
    fun remainingMillis(
        session: FocusSessionEntity,
        wallNow: Long = System.currentTimeMillis(),
        elapsedNow: Long = SystemClock.elapsedRealtime(),
    ): Long {
        val remaining = if (elapsedNow >= session.startElapsedRealtime) {
            session.endElapsedRealtime - elapsedNow
        } else {
            session.endAt - wallNow
        }
        return remaining.coerceAtLeast(0)
    }

    fun progress(session: FocusSessionEntity, remainingMillis: Long): Float {
        val total = session.durationSeconds * 1000
        if (total <= 0) return 1f
        return (1f - remainingMillis.toFloat() / total).coerceIn(0f, 1f)
    }

    fun formatRemaining(remainingMillis: Long): String {
        val totalSeconds = (remainingMillis + 999) / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return if (hours > 0) {
            "%d:%02d:%02d".format(hours, minutes, seconds)
        } else {
            "%02d:%02d".format(minutes, seconds)
        }
    }
}
