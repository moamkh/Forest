package app.stillgrove.focus.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.stillgrove.focus.data.local.WalletEntryEntity
import app.stillgrove.focus.ui.components.EmptyState
import app.stillgrove.focus.ui.components.GroveCard
import app.stillgrove.focus.ui.components.ScreenHeader

@Composable
fun WalletScreen(balance: Int, entries: List<WalletEntryEntity>, onBack: () -> Unit) {
    LazyColumn(modifier = Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { ScreenHeader("Coin history", "$balance coins available", onBack) }
        if (entries.isEmpty()) item { EmptyState("No coin activity", "Completed focus sessions and unlocks are recorded here.") }
        items(entries, key = WalletEntryEntity::id) { entry ->
            GroveCard {
                Row(Modifier.padding(16.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(entry.reason, style = MaterialTheme.typography.titleMedium)
                        Text(entry.id, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(if (entry.amount > 0) "+${entry.amount}" else entry.amount.toString(), color = if (entry.amount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error, style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}
