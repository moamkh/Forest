package app.stillgrove.focus.ui.journey

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.stillgrove.focus.data.local.FocusSessionEntity
import app.stillgrove.focus.data.local.OwnedSpeciesEntity
import app.stillgrove.focus.domain.JourneyReward
import app.stillgrove.focus.domain.TreeCatalog
import app.stillgrove.focus.domain.TreeJourney
import app.stillgrove.focus.ui.components.GroveCard
import app.stillgrove.focus.ui.components.GroveOutlinedButton
import app.stillgrove.focus.ui.components.ScreenHeader
import app.stillgrove.focus.ui.components.StatusChip
import app.stillgrove.focus.ui.components.TreeArtwork

@Composable
fun TreeJourneyScreen(
    sessions: List<FocusSessionEntity>,
    ownedSpecies: List<OwnedSpeciesEntity>,
    onOpenSpecies: () -> Unit,
) {
    val totalMinutes = TreeJourney.totalMinutes(sessions)
    val level = TreeJourney.currentLevel(totalMinutes)
    val next = TreeJourney.nextReward(totalMinutes)
    val ownedIds = ownedSpecies.mapTo(mutableSetOf(), OwnedSpeciesEntity::speciesId)
    val progress = TreeJourney.progress(totalMinutes, next)
    LazyColumn(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { ScreenHeader("Tree journey", "Every focused minute grows your next discovery.") }
                StatusChip("Level $level")
            }
        }
        item {
            GroveCard {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("${totalMinutes / 60}h ${totalMinutes % 60}m focused", style = MaterialTheme.typography.headlineMedium)
                    Text("Free reward path · no tiers or purchases", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (next != null) {
                        Text("Next: ${next.species.name}", style = MaterialTheme.typography.titleLarge)
                        Text("${TreeJourney.remainingMinutes(totalMinutes, next)} minutes until level ${next.level}")
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().semantics {
                                contentDescription = "${(progress * 100).toInt()} percent toward ${next.species.name}"
                            },
                        )
                    } else {
                        Text("Every milestone tree is unlocked. Your forest is complete—keep growing it at your own pace.", style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }
        if (next != null) {
            item {
                GroveCard {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(12.dp)) {
                        TreeArtwork(next.species, progress, modifier = Modifier.fillMaxWidth().height(180.dp))
                        Text("Level ${next.level} reward", style = MaterialTheme.typography.titleMedium)
                        Text(next.species.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        item { Text("Reward track", style = MaterialTheme.typography.headlineMedium) }
        items(TreeJourney.rewards(), key = { it.species.id }) { reward ->
            val unlocked = reward.species.id in ownedIds
            val current = next?.species?.id == reward.species.id
            JourneyRewardRow(reward, unlocked, current, totalMinutes)
        }
        item { GroveOutlinedButton("Discover more trees with coins", onClick = onOpenSpecies) }
    }
}

@Composable
private fun JourneyRewardRow(reward: JourneyReward, unlocked: Boolean, current: Boolean, totalMinutes: Int) {
    GroveCard {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = when {
                        unlocked -> Icons.Default.CheckCircle
                        current -> Icons.Default.RadioButtonUnchecked
                        else -> Icons.Default.Lock
                    },
                    contentDescription = when {
                        unlocked -> "Unlocked"
                        current -> "Current reward"
                        else -> "Locked"
                    },
                    tint = if (unlocked || current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp),
                )
                Text("${reward.level}", style = MaterialTheme.typography.labelMedium)
            }
            TreeArtwork(reward.species, if (unlocked) 1f else TreeJourney.progress(totalMinutes, reward), modifier = Modifier.size(72.dp))
            Column(Modifier.weight(1f)) {
                Text(reward.species.name, style = MaterialTheme.typography.titleMedium)
                Text("${reward.requiredMinutes} total minutes", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    when {
                        unlocked -> "Unlocked"
                        current -> "${TreeJourney.remainingMinutes(totalMinutes, reward)} min remaining"
                        else -> "Keep focusing"
                    },
                    color = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}
