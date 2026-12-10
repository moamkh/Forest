package app.stillgrove.focus.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.stillgrove.focus.data.local.RedemptionEntity
import app.stillgrove.focus.ui.components.EmptyState
import app.stillgrove.focus.ui.components.GroveButton
import app.stillgrove.focus.ui.components.GroveCard
import app.stillgrove.focus.ui.components.ScreenHeader
import app.stillgrove.focus.ui.components.StatusChip
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun ImpactScreen(balance: Int, redemptions: List<RedemptionEntity>, onPledge: () -> Unit, onBack: () -> Unit) {
    LazyColumn(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { ScreenHeader("Real-world impact", "Turn focus into a planting pledge you can share.", onBack) }
        item {
            GroveCard {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("1 tree pledge · 2,500 coins", style = MaterialTheme.typography.titleLarge)
                    Text("You have $balance coins. A pledge records your intent and reserves the coins. It does not claim that a tree has been planted.")
                    GroveButton("Request tree pledge", enabled = balance >= 2500, onClick = onPledge)
                }
            }
        }
        item {
            Text("Partner verification required", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
            Text("Still Grove is offline and does not send your pledge anywhere. Export your data to share the pledge with an environmental organization you trust. Only that organization can confirm a real planting.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item { Text("Your pledges", style = MaterialTheme.typography.headlineMedium) }
        if (redemptions.isEmpty()) item { EmptyState("No pledges yet", "Your private planting pledges will appear here.") }
        items(redemptions, key = RedemptionEntity::id) { pledge ->
            GroveCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${pledge.treesRequested} tree pledge", style = MaterialTheme.typography.titleLarge)
                    Text(Instant.ofEpochMilli(pledge.createdAt).atZone(ZoneId.systemDefault()).toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE))
                    StatusChip(if (pledge.status == "AWAITING_PARTNER") "Awaiting partner — not planted" else pledge.status)
                    Text("Coins reserved: ${pledge.coinsSpent}")
                    pledge.partnerReference?.let { Text("Partner reference: $it") }
                }
            }
        }
    }
}
