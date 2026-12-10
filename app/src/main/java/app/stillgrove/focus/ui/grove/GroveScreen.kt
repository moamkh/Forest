package app.stillgrove.focus.ui.grove

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import app.stillgrove.focus.data.local.OwnedSpeciesEntity
import app.stillgrove.focus.data.local.PlantedTreeEntity
import app.stillgrove.focus.domain.TreeCatalog
import app.stillgrove.focus.domain.TreeSpecies
import app.stillgrove.focus.ui.components.EmptyState
import app.stillgrove.focus.ui.components.GroveButton
import app.stillgrove.focus.ui.components.GroveCard
import app.stillgrove.focus.ui.components.GroveOutlinedButton
import app.stillgrove.focus.ui.components.ScreenHeader
import app.stillgrove.focus.ui.components.StatusChip
import app.stillgrove.focus.ui.components.TreeArtwork

@Composable
fun GroveScreen(
    planted: List<PlantedTreeEntity>,
    owned: List<OwnedSpeciesEntity>,
    selectedTree: String,
    balance: Int,
    onSelect: (String) -> Unit,
    onUnlock: (String) -> Unit,
    onOpenAchievements: () -> Unit,
    initialShowCollection: Boolean = true,
) {
    var showCollection by remember { mutableStateOf(initialShowCollection) }
    val ownedIds = owned.mapTo(mutableSetOf(), OwnedSpeciesEntity::speciesId)
    LazyVerticalGrid(
        modifier = Modifier.testTag(if (showCollection) "GroveCollectionGrid" else "GroveSpeciesGrid"),
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(2) }) { ScreenHeader("Your grove", "${planted.count { !it.withered }} thriving trees · ${planted.count { it.withered }} withered") }
        item(span = { GridItemSpan(2) }) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                FilterChip(selected = showCollection, onClick = { showCollection = true }, label = { Text("Planted") })
                FilterChip(selected = !showCollection, onClick = { showCollection = false }, label = { Text("Species") })
                StatusChip("$balance coins")
            }
        }
        if (showCollection) {
            item(span = { GridItemSpan(2) }) { GroveOutlinedButton("View achievements", onClick = onOpenAchievements) }
            if (planted.isEmpty()) {
                item(span = { GridItemSpan(2) }) { EmptyState("A quiet patch of earth", "Complete your first focus session to plant a tree here.") }
            }
            items(planted, key = PlantedTreeEntity::id) { tree ->
                GroveCard {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(8.dp)) {
                        TreeArtwork(TreeCatalog.get(tree.speciesId), 1f, withered = tree.withered, modifier = Modifier.fillMaxWidth().height(130.dp))
                        Text(TreeCatalog.get(tree.speciesId).name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                        Text(if (tree.withered) "Withered" else "Thriving", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            items(TreeCatalog.species, key = TreeSpecies::id) { species ->
                val isOwned = species.id in ownedIds
                GroveCard {
                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        TreeArtwork(species, 1f, modifier = Modifier.fillMaxWidth().height(110.dp))
                        Text(species.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                        when {
                            isOwned -> GroveOutlinedButton(if (selectedTree == species.id) "Selected" else "Plant this", onClick = { onSelect(species.id) })
                            else -> GroveButton("${species.price} coins", enabled = balance >= species.price, onClick = { onUnlock(species.id) })
                        }
                        Text(
                            when {
                                isOwned -> "In your collection"
                                species.unlockMinutes > 0 -> "Milestone: ${species.unlockMinutes / 60} focused hours"
                                species.specialEdition -> "Included free · unlock with coins"
                                species.seasonal -> "Seasonal species"
                                else -> "Unlock with coins"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
