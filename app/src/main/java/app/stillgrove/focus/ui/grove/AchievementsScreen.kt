package app.stillgrove.focus.ui.grove

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.stillgrove.focus.data.local.FocusSessionEntity
import app.stillgrove.focus.data.local.MindfulSessionEntity
import app.stillgrove.focus.data.local.PlantedTreeEntity
import app.stillgrove.focus.domain.StatsCalculator
import app.stillgrove.focus.ui.components.GroveCard
import app.stillgrove.focus.ui.components.ScreenHeader
import app.stillgrove.focus.ui.components.StatusChip

private data class Achievement(val title: String, val description: String, val current: Long, val target: Long)

@Composable
fun AchievementsScreen(sessions: List<FocusSessionEntity>, trees: List<PlantedTreeEntity>, mindful: List<MindfulSessionEntity>, onBack: () -> Unit) {
    val completed = StatsCalculator.completed(sessions)
    val achievements = listOf(
        Achievement("First roots", "Complete your first focus session", completed.size.toLong(), 1),
        Achievement("A steady hour", "Accumulate 60 focused minutes", StatsCalculator.totalFocusSeconds(sessions) / 60, 60),
        Achievement("Deep roots", "Accumulate 10 focused hours", StatsCalculator.totalFocusSeconds(sessions) / 3600, 10),
        Achievement("Daily practice", "Reach a 7-day focus streak", StatsCalculator.currentStreak(sessions).toLong(), 7),
        Achievement("Growing canopy", "Plant 25 thriving trees", trees.count { !it.withered }.toLong(), 25),
        Achievement("Room to breathe", "Complete 5 mindful breaks", mindful.size.toLong(), 5),
        Achievement("Forest keeper", "Complete 100 focus sessions", completed.size.toLong(), 100),
    )
    LazyColumn(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { ScreenHeader("Achievements", "Small evidence of a lasting practice.", onBack) }
        items(achievements, key = Achievement::title) { item ->
            val progress = (item.current.toFloat() / item.target).coerceIn(0f, 1f)
            GroveCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(item.title, style = MaterialTheme.typography.titleLarge)
                    Text(item.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LinearProgressIndicator(progress = { progress })
                    StatusChip(if (progress == 1f) "Unlocked" else "${item.current.coerceAtMost(item.target)} / ${item.target}")
                }
            }
        }
    }
}
