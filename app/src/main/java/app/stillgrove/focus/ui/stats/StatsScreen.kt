package app.stillgrove.focus.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.stillgrove.focus.data.local.FocusSessionEntity
import app.stillgrove.focus.data.local.PlantedTreeEntity
import app.stillgrove.focus.util.ShareManager
import app.stillgrove.focus.data.local.SessionStatus
import app.stillgrove.focus.domain.StatsCalculator
import app.stillgrove.focus.domain.TreeCatalog
import app.stillgrove.focus.ui.components.EmptyState
import app.stillgrove.focus.ui.components.GroveCard
import app.stillgrove.focus.ui.components.LabelValueRow
import app.stillgrove.focus.ui.components.ScreenHeader
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

private enum class StatsPeriod(val label: String) { WEEK("Week"), MONTH("Month"), YEAR("Year"), ALL("All time") }

@Composable
fun StatsScreen(sessions: List<FocusSessionEntity>, trees: List<PlantedTreeEntity>) {
    val context = LocalContext.current
    var period by remember { mutableStateOf(StatsPeriod.WEEK) }
    val zone = ZoneId.systemDefault()
    val now = java.time.ZonedDateTime.now(zone)
    val start = when (period) {
        StatsPeriod.WEEK -> now.toLocalDate().minusDays(6).atStartOfDay(zone)
        StatsPeriod.MONTH -> now.toLocalDate().withDayOfMonth(1).atStartOfDay(zone)
        StatsPeriod.YEAR -> now.toLocalDate().withDayOfYear(1).atStartOfDay(zone)
        StatsPeriod.ALL -> java.time.ZonedDateTime.ofInstant(Instant.EPOCH, zone)
    }
    val filtered = sessions.filter { it.startedAt >= start.toInstant().toEpochMilli() }
    val completed = StatsCalculator.completed(filtered)
    val focusHours = TimeUnit.SECONDS.toHours(StatsCalculator.totalFocusSeconds(filtered))
    val remainingMinutes = (StatsCalculator.totalFocusSeconds(filtered) % 3600) / 60
    LazyColumn(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { ScreenHeader("Your progress", "Honest patterns, not pressure.") }
                TextButton(onClick = { ShareManager.shareProgress(context, sessions, trees) }) { Text("Share") }
            }
        }
        item {
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatsPeriod.entries.forEach { item ->
                    FilterChip(selected = period == item, onClick = { period = item }, label = { Text(item.label) })
                }
            }
        }
        item {
            GroveCard {
                Column(Modifier.padding(16.dp)) {
                    LabelValueRow("Focused time", "${focusHours}h ${remainingMinutes}m")
                    LabelValueRow("Completed sessions", completed.size.toString())
                    LabelValueRow("Success rate", "${StatsCalculator.successRate(filtered)}%")
                    LabelValueRow("Current streak", "${StatsCalculator.currentStreak(sessions)} days")
                }
            }
        }
        item {
            GroveCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Focus rhythm", style = MaterialTheme.typography.titleMedium)
                    FocusChart(sessions = completed, period = period, start = start, zone = zone)
                }
            }
        }
        item {
            GroveCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Where your time went", style = MaterialTheme.typography.titleMedium)
                    val tags = completed.groupBy(FocusSessionEntity::tag).mapValues { (_, values) -> values.sumOf(FocusSessionEntity::durationSeconds) }
                    if (tags.isEmpty()) Text("No completed sessions in this period.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val maximum = tags.values.maxOrNull()?.coerceAtLeast(1) ?: 1
                    tags.entries.sortedByDescending { it.value }.forEach { (tag, seconds) ->
                        Text("$tag · ${seconds / 60} min", style = MaterialTheme.typography.bodyMedium)
                        LinearProgressIndicator(progress = { seconds.toFloat() / maximum }, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        }
        item { Text("Focus timeline", style = MaterialTheme.typography.headlineMedium) }
        if (filtered.isEmpty()) {
            item { EmptyState("No sessions here yet", "Your completed and withered trees will appear in this timeline.") }
        }
        items(filtered, key = FocusSessionEntity::id) { session ->
            val date = Instant.ofEpochMilli(session.startedAt).atZone(zone).toLocalDate()
            GroveCard {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(session.tag, style = MaterialTheme.typography.titleMedium)
                        Text("${date.format(DateTimeFormatter.ISO_LOCAL_DATE)} · ${TreeCatalog.get(session.speciesId).name}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${session.durationSeconds / 60} min", style = MaterialTheme.typography.titleMedium)
                        Text(when (session.status) { SessionStatus.COMPLETED -> "+${session.coinsAwarded} coins"; SessionStatus.WITHERED -> "Withered"; SessionStatus.ABANDONED -> "Ended"; SessionStatus.RUNNING -> "Growing" }, style = MaterialTheme.typography.bodySmall, color = if (session.status == SessionStatus.WITHERED) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun FocusChart(sessions: List<FocusSessionEntity>, period: StatsPeriod, start: java.time.ZonedDateTime, zone: ZoneId) {
    val bucketCount = when (period) { StatsPeriod.WEEK -> 7; StatsPeriod.MONTH -> 30; StatsPeriod.YEAR -> 12; StatsPeriod.ALL -> 7 }
    val values = LongArray(bucketCount)
    sessions.forEach { session ->
        val date = Instant.ofEpochMilli(session.startedAt).atZone(zone)
        val index = when (period) {
            StatsPeriod.WEEK -> java.time.temporal.ChronoUnit.DAYS.between(start.toLocalDate(), date.toLocalDate()).toInt()
            StatsPeriod.MONTH -> date.dayOfMonth - 1
            StatsPeriod.YEAR -> date.monthValue - 1
            StatsPeriod.ALL -> 6
        }
        if (index in values.indices) values[index] += session.durationSeconds / 60
    }
    val primary = MaterialTheme.colorScheme.primary
    Canvas(modifier = Modifier.fillMaxWidth().height(140.dp).semantics { contentDescription = "Focus minutes chart. ${values.sum()} total minutes." }) {
        val maximum = values.max().coerceAtLeast(1)
        val gap = size.width * 0.015f
        val barWidth = (size.width - gap * (bucketCount - 1)) / bucketCount
        values.forEachIndexed { index, value ->
            val height = if (value == 0L) 3f else size.height * value / maximum
            drawRoundRect(primary.copy(alpha = if (value == 0L) 0.2f else 1f), topLeft = Offset(index * (barWidth + gap), size.height - height), size = Size(barWidth, height), cornerRadius = CornerRadius(4f))
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        val labels = when (period) { StatsPeriod.WEEK -> listOf("6d ago", "Today"); StatsPeriod.MONTH -> listOf("1", "30"); StatsPeriod.YEAR -> listOf("Jan", "Dec"); StatsPeriod.ALL -> listOf("Earlier", "Recent") }
        labels.forEach { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}
