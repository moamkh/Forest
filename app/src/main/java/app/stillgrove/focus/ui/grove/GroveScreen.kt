package app.stillgrove.focus.ui.grove

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import kotlinx.coroutines.delay
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import app.stillgrove.focus.domain.treeOrigin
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
    reducedMotion: Boolean = false,
) {
    var previewSpecies by remember { mutableStateOf<TreeSpecies?>(null) }
    previewSpecies?.let { species ->
        TreeDetails(species, reducedMotion, onDismiss = { previewSpecies = null })
    }
    var showCollection by remember { mutableStateOf(initialShowCollection) }
    val ownedIds = owned.mapTo(mutableSetOf(), OwnedSpeciesEntity::speciesId)
    LazyVerticalGrid(
        modifier = Modifier.testTag(if (showCollection) "GroveCollectionGrid" else "GroveSpeciesGrid"),
        columns = GridCells.Fixed(if (showCollection) 2 else 3),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) { ScreenHeader("Your grove", "${planted.count { !it.withered }} thriving trees · ${planted.count { it.withered }} withered") }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                FilterChip(selected = showCollection, onClick = { showCollection = true }, label = { Text("Planted") })
                FilterChip(selected = !showCollection, onClick = { showCollection = false }, label = { Text("Species") })
                StatusChip("$balance coins")
            }
        }
        if (showCollection) {
            item(span = { GridItemSpan(maxLineSpan) }) { GroveOutlinedButton("View achievements", onClick = onOpenAchievements) }
            if (planted.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) { EmptyState("A quiet patch of earth", "Complete your first focus session to plant a tree here.") }
            }
            items(planted, key = PlantedTreeEntity::id) { tree ->
                GroveCard {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(8.dp)) {
                        TreeArtwork(TreeCatalog.get(tree.speciesId), 1f, withered = tree.withered, reducedMotion = reducedMotion, modifier = Modifier.fillMaxWidth().height(130.dp))
                        Text(TreeCatalog.get(tree.speciesId).name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                        Text(if (tree.withered) "Withered" else "Thriving", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text("Tap a tree to see its origin and watch it grow.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            val ownedTrees = TreeCatalog.species.filter { it.id in ownedIds }
            val discoverTrees = TreeCatalog.species.filterNot { it.id in ownedIds }
            if (ownedTrees.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) { Text("My trees", style = MaterialTheme.typography.titleLarge) }
                items(ownedTrees, key = TreeSpecies::id) { species ->
                    SpeciesTile(species, true, selectedTree, balance, reducedMotion, { previewSpecies = species }, onSelect, onUnlock)
                }
            }
            if (discoverTrees.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) { Text("Discover", style = MaterialTheme.typography.titleLarge) }
                items(discoverTrees, key = TreeSpecies::id) { species ->
                    SpeciesTile(species, false, selectedTree, balance, reducedMotion, { previewSpecies = species }, onSelect, onUnlock)
                }
            }
        }
    }
}


@Composable
private fun SpeciesTile(
    species: TreeSpecies,
    isOwned: Boolean,
    selectedTree: String,
    balance: Int,
    reducedMotion: Boolean,
    onDetails: () -> Unit,
    onSelect: (String) -> Unit,
    onUnlock: (String) -> Unit,
) {
    Column(modifier = Modifier.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        TreeArtwork(species, 1f, reducedMotion = reducedMotion, modifier = Modifier.fillMaxWidth().height(100.dp).clickable(onClick = onDetails))
        TextButton(onClick = onDetails) { Text(species.name, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center, minLines = 2, maxLines = 2) }
        if (isOwned) {
            TextButton(onClick = { onSelect(species.id) }) { Text(if (selectedTree == species.id) "Selected" else "Plant") }
        } else {
            TextButton(onClick = { onUnlock(species.id) }, enabled = balance >= species.price) { Text("${species.price} coins", maxLines = 1) }
        }
    }
}

@Composable
private fun TreeDetails(species: TreeSpecies, reducedMotion: Boolean, onDismiss: () -> Unit) {
    var replay by remember(species.id) { mutableStateOf(0) }
    var progress by remember(species.id, replay) { mutableFloatStateOf(if (reducedMotion) 1f else .04f) }
    LaunchedEffect(species.id, replay, reducedMotion) {
        if (reducedMotion) {
            progress = 1f
        } else {
            progress = .04f
            delay(180)
            repeat(60) {
                progress = .04f + .96f * (it + 1) / 60f
                delay(65)
            }
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(species.name) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                key(species.id, replay) {
                    TreeArtwork(species, progress, reducedMotion = reducedMotion, modifier = Modifier.fillMaxWidth().height(190.dp))
                }
                Text(treeOrigin(species), style = MaterialTheme.typography.bodyMedium)
                Text(species.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 8.dp))
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        dismissButton = { if (!reducedMotion) TextButton(onClick = { replay++ }) { Text("Replay growth") } },
    )
}
