package app.stillgrove.focus.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.IntOffset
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
import app.stillgrove.focus.ui.components.TreeArtwork
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

private enum class StatsPeriod(val label: String) { DAY("Day"), WEEK("Week"), MONTH("Month"), YEAR("Year"), ALL("All time") }

@Composable
fun StatsScreen(sessions: List<FocusSessionEntity>, trees: List<PlantedTreeEntity>, reducedMotion: Boolean = false) {
    val context = LocalContext.current
    var period by remember { mutableStateOf(StatsPeriod.DAY) }
    var showSample by remember { mutableStateOf(true) }
    var forestDate by remember { mutableStateOf(java.time.LocalDate.now()) }
    val zone = ZoneId.systemDefault()
    val now = java.time.ZonedDateTime.now(zone)
    val sampleSessions = remember(now.toLocalDate()) { sampleFocusSessions(now.toLocalDate(), zone) }
    val shownSessions = if (showSample) sampleSessions else sessions
    val shownTrees = if (showSample) sampleSessions.map { session ->
        PlantedTreeEntity(session.id, session.id, session.speciesId, session.startedAt, session.status == SessionStatus.WITHERED)
    } else trees
    val start = when (period) {
        StatsPeriod.DAY -> forestDate.atStartOfDay(zone)
        StatsPeriod.WEEK -> forestDate.minusDays(6).atStartOfDay(zone)
        StatsPeriod.MONTH -> forestDate.withDayOfMonth(1).atStartOfDay(zone)
        StatsPeriod.YEAR -> forestDate.withDayOfYear(1).atStartOfDay(zone)
        StatsPeriod.ALL -> java.time.ZonedDateTime.ofInstant(Instant.EPOCH, zone)
    }
    val end = when (period) {
        StatsPeriod.DAY, StatsPeriod.WEEK -> forestDate.plusDays(1)
        StatsPeriod.MONTH -> forestDate.withDayOfMonth(1).plusMonths(1)
        StatsPeriod.YEAR -> forestDate.withDayOfYear(1).plusYears(1)
        StatsPeriod.ALL -> now.toLocalDate().plusDays(1)
    }.atStartOfDay(zone).toInstant().toEpochMilli()
    val filtered = shownSessions.filter { it.startedAt >= start.toInstant().toEpochMilli() && it.startedAt < end }
    val forestTrees = shownTrees.filter { it.plantedAt >= start.toInstant().toEpochMilli() && it.plantedAt < end }.sortedBy { it.plantedAt }
    val completed = StatsCalculator.completed(filtered)
    val focusHours = TimeUnit.SECONDS.toHours(StatsCalculator.totalFocusSeconds(filtered))
    val remainingMinutes = (StatsCalculator.totalFocusSeconds(filtered) % 3600) / 60
    LazyColumn(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { ScreenHeader("Your progress", "Honest patterns, not pressure.") }
                TextButton(onClick = { ShareManager.shareProgress(context, sessions, trees) }, enabled = !showSample) { Text("Share") }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = showSample, onClick = { showSample = true }, label = { Text("Sample preview") })
                FilterChip(selected = !showSample, onClick = { showSample = false }, label = { Text("My history") })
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
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = { forestDate = when (period) { StatsPeriod.DAY -> forestDate.minusDays(1); StatsPeriod.WEEK -> forestDate.minusWeeks(1); StatsPeriod.MONTH -> forestDate.minusMonths(1); StatsPeriod.YEAR -> forestDate.minusYears(1); StatsPeriod.ALL -> forestDate } }, enabled = period != StatsPeriod.ALL) { Text("Previous") }
                    Text(when (period) {
                        StatsPeriod.DAY -> if (forestDate == now.toLocalDate()) "Today" else forestDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
                        StatsPeriod.WEEK -> "${start.toLocalDate().format(DateTimeFormatter.ofPattern("MMM d"))} - ${forestDate.format(DateTimeFormatter.ofPattern("MMM d"))}"
                        StatsPeriod.MONTH -> forestDate.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
                        StatsPeriod.YEAR -> forestDate.year.toString()
                        StatsPeriod.ALL -> "All time"
                    }, style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = { forestDate = when (period) { StatsPeriod.DAY -> forestDate.plusDays(1); StatsPeriod.WEEK -> forestDate.plusWeeks(1); StatsPeriod.MONTH -> forestDate.plusMonths(1); StatsPeriod.YEAR -> forestDate.plusYears(1); StatsPeriod.ALL -> forestDate }.coerceAtMost(now.toLocalDate()) }, enabled = forestDate < now.toLocalDate() && period != StatsPeriod.ALL) { Text("Next") }
                }
                key(period, forestDate, showSample) {
                    ForestField(forestTrees, reducedMotion)
                }
                Text("${forestTrees.count { !it.withered }} thriving · ${forestTrees.count { it.withered }} withered", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (forestTrees.isEmpty()) Text("Trees planted in this period will appear here.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            GroveCard {
                Column(Modifier.padding(16.dp)) {
                    LabelValueRow("Focused time", "${focusHours}h ${remainingMinutes}m")
                    LabelValueRow("Completed sessions", completed.size.toString())
                    LabelValueRow("Success rate", "${StatsCalculator.successRate(filtered)}%")
                    val streak = StatsCalculator.currentStreak(shownSessions)
                    LabelValueRow("Current streak", "$streak ${if (streak == 1) "day" else "days"}")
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
    val bucketCount = when (period) { StatsPeriod.DAY -> 6; StatsPeriod.WEEK -> 7; StatsPeriod.MONTH -> start.toLocalDate().lengthOfMonth(); StatsPeriod.YEAR -> 12; StatsPeriod.ALL -> 7 }
    val values = LongArray(bucketCount)
    val earliest = sessions.minOfOrNull { it.startedAt } ?: 0L
    val latest = sessions.maxOfOrNull { it.startedAt } ?: earliest
    sessions.forEach { session ->
        val date = Instant.ofEpochMilli(session.startedAt).atZone(zone)
        val index = when (period) {
            StatsPeriod.DAY -> date.hour / 4
            StatsPeriod.WEEK -> java.time.temporal.ChronoUnit.DAYS.between(start.toLocalDate(), date.toLocalDate()).toInt()
            StatsPeriod.MONTH -> date.dayOfMonth - 1
            StatsPeriod.YEAR -> date.monthValue - 1
            StatsPeriod.ALL -> if (latest == earliest) 0 else (((session.startedAt - earliest) * (bucketCount - 1)) / (latest - earliest)).toInt()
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
        val labels = when (period) { StatsPeriod.DAY -> listOf("00:00", "23:59"); StatsPeriod.WEEK -> listOf(start.format(DateTimeFormatter.ofPattern("MMM d")), start.plusDays(6).format(DateTimeFormatter.ofPattern("MMM d"))); StatsPeriod.MONTH -> listOf("1", start.toLocalDate().lengthOfMonth().toString()); StatsPeriod.YEAR -> listOf("Jan", "Dec"); StatsPeriod.ALL -> listOf("Earlier", "Recent") }
        labels.forEach { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}


@Composable
private fun ForestField(trees: List<PlantedTreeEntity>, reducedMotion: Boolean) {
    // Each page remains legible even for unusually busy days.
    var page by remember { mutableStateOf(0) }
    val columns = when {
        trees.size <= 16 -> 4
        trees.size <= 36 -> 6
        else -> 7
    }
    val capacity = columns * columns
    val pages = ((trees.size + capacity - 1) / capacity).coerceAtLeast(1)
    val currentPage = page.coerceIn(0, pages - 1)
    Column {
        BoxWithConstraints(Modifier.fillMaxWidth().height(260.dp).semantics {
            contentDescription = "Forest field, ${trees.size} planted trees"
        }) {
            Canvas(Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFF214C3D), Color(0xFF173B32), Color(0xFF285A43))),
                    cornerRadius = CornerRadius(18.dp.toPx()),
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFF90C66A).copy(alpha = .2f), Color.Transparent), center = Offset(w * .5f, h * .33f), radius = minOf(w * .4f, h * .25f)),
                    radius = minOf(w * .4f, h * .25f), center = Offset(w * .5f, h * .33f),
                )
                repeat(9) { index ->
                    val x = w * (.12f + (index * 37 % 77) / 100f)
                    val y = h * (.09f + (index * 19 % 35) / 100f)
                    drawCircle(Color(0xFFE6F4A8).copy(alpha = .20f + (index % 3) * .10f), 1.2.dp.toPx(), Offset(x, y))
                }
                val top = Offset(w * .5f, h * .22f)
                val left = Offset(w * .03f, h * .55f)
                val right = Offset(w * .97f, h * .55f)
                val bottom = Offset(w * .5f, h * .88f)
                val soil = Path().apply { moveTo(left.x, left.y); lineTo(bottom.x, bottom.y); lineTo(right.x, right.y); lineTo(right.x, right.y + h * .07f); lineTo(bottom.x, bottom.y + h * .07f); lineTo(left.x, left.y + h * .07f); close() }
                drawPath(soil, Brush.verticalGradient(listOf(Color(0xFF805A31), Color(0xFF54391F)), startY = h * .55f, endY = h * .96f))
                clipPath(soil) {
                    repeat(68) { index ->
                        val x = w * ((index * 37 % 97) / 97f)
                        val y = h * (.55f + (index * 23 % 40) / 100f)
                        val radius = w * (.007f + (index % 4) * .002f)
                        drawCircle(if (index % 3 == 0) Color(0xFFAA7D43) else Color(0xFF654527), radius, Offset(x, y), alpha = .7f)
                    }
                }
                val grass = Path().apply { moveTo(top.x, top.y); lineTo(right.x, right.y); lineTo(bottom.x, bottom.y); lineTo(left.x, left.y); close() }
                drawPath(grass, Brush.linearGradient(listOf(Color(0xFFB8DB70), Color(0xFF86BD4E), Color(0xFFA9D45D)), start = top, end = bottom))
                clipPath(grass) {
                    for (row in 0 until columns) {
                        for (column in 0 until columns) {
                            val u = row.toFloat() / columns
                            val v = column.toFloat() / columns
                            val a = top + (left - top) * u + (right - top) * v
                            val b = a + (left - top) / columns.toFloat()
                            val c = b + (right - top) / columns.toFloat()
                            val d = a + (right - top) / columns.toFloat()
                            val tile = Path().apply { moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close() }
                            val tint = if ((row + column) % 2 == 0) Color(0xFFE2F29D) else Color(0xFF5F982F)
                            drawPath(tile, tint.copy(alpha = .09f))
                        }
                    }
                    repeat(90) { index ->
                        val u = ((index * 37 + 13) % 97) / 97f
                        val v = ((index * index * 17 + index * 23 + 7) % 97) / 97f
                        val base = top + (left - top) * u + (right - top) * v
                        val blade = h * (.008f + (index % 3) * .002f)
                        val ink = Color(0xFF568C37).copy(alpha = .46f)
                        drawLine(ink, base, base + Offset(-blade * .45f, -blade), 1.dp.toPx(), StrokeCap.Round)
                        drawLine(ink, base, base + Offset(blade * .35f, -blade * .75f), 1.dp.toPx(), StrokeCap.Round)
                        if (index % 7 == 0) drawCircle(Color(0xFFE7E6A2), 1.5.dp.toPx(), base + Offset(blade * .6f, -blade * .6f))
                    }
                }
                val edge = Path().apply {
                    moveTo(left.x, left.y)
                    lineTo(bottom.x, bottom.y)
                    lineTo(right.x, right.y)
                }
                drawPath(edge, Color(0xFF6D9F3C), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
                for (i in 1 until columns) {
                    val t = i.toFloat() / columns
                    drawLine(Color(0xFF79AA48).copy(alpha = .45f), top + (left - top) * t, right + (bottom - right) * t, 1.dp.toPx())
                    drawLine(Color(0xFF79AA48).copy(alpha = .45f), top + (right - top) * t, left + (bottom - left) * t, 1.dp.toPx())
                }
            }
            val cellWidth = maxWidth * (.92f / columns)
            val treeHeight = 85.dp * (4f / columns)
            val visibleTrees = trees.drop(currentPage * capacity).take(capacity)
            visibleTrees.withIndex().sortedBy { it.index / columns + it.index % columns }.forEach { (index, tree) ->
                val row = index / columns
                val col = index % columns
                val x = maxWidth * (.5f + (col - row) * .47f / columns) - cellWidth / 2
                val y = 260.dp * (.22f + (col + row + 1) * .33f / columns) - treeHeight * .855f
                TreeArtwork(TreeCatalog.get(tree.speciesId), 1f, Modifier.offset { IntOffset(x.roundToPx(), y.roundToPx()) }.size(cellWidth, treeHeight), withered = tree.withered, reducedMotion = reducedMotion || visibleTrees.size > 16, showGround = false)
            }
        }
        if (pages > 1) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { page = (currentPage - 1).coerceAtLeast(0) }, enabled = currentPage > 0) { Text("Previous field") }
                Text("${currentPage + 1} / $pages", style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = { page = (currentPage + 1).coerceAtMost(pages - 1) }, enabled = currentPage < pages - 1) { Text("Next field") }
            }
        }
    }
}


private fun sampleFocusSessions(today: java.time.LocalDate, zone: ZoneId): List<FocusSessionEntity> {
    val sampleSpecies = listOf(
        "cherry", "pine", "maple", "willow", "oak", "botanical_coconut_palm", "botanical_bamboo", "jacaranda", "golden_ginkgo", "baobab",
        "birch", "botanical_apple", "curated_korean_fir", "olive", "curated_saucer_magnolia", "redwood", "botanical_persimmon", "cedar",
        "botanical_dragon_tree", "botanical_mangrove", "botanical_banyan", "curated_persian_silk_tree", "curated_dove_tree", "botanical_ginkgo",
    )
    return (0 until 96).map { index ->
        val daysAgo = when {
            index < 10 -> 0L
            index < 70 -> 1L + (index - 10) / 3
            else -> 21L + (index - 70) * 12L
        }
        val timestamp = today.minusDays(daysAgo).atTime(8 + index % 12, (index * 7) % 60).atZone(zone).toInstant().toEpochMilli()
        val durationSeconds = (25 + (index % 4) * 10) * 60L
        FocusSessionEntity(
            id = "sample-$index", startedAt = timestamp, endAt = timestamp + durationSeconds * 1_000L,
            startElapsedRealtime = 0, endElapsedRealtime = 0, durationSeconds = durationSeconds,
            tag = listOf("Study", "Work", "Reading")[index % 3], speciesId = sampleSpecies[index % sampleSpecies.size],
            status = if (index % 19 == 18) SessionStatus.WITHERED else SessionStatus.COMPLETED,
        )
    }
}
