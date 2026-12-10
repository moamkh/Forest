package app.stillgrove.focus.data

import android.os.SystemClock
import androidx.room.withTransaction
import app.stillgrove.focus.data.local.BlockEventEntity
import app.stillgrove.focus.data.local.FocusSessionEntity
import app.stillgrove.focus.data.local.MindfulSessionEntity
import app.stillgrove.focus.data.local.OwnedSpeciesEntity
import app.stillgrove.focus.data.local.PlantedTreeEntity
import app.stillgrove.focus.data.local.RedemptionEntity
import app.stillgrove.focus.data.local.SessionStatus
import app.stillgrove.focus.data.local.StillGroveDatabase
import app.stillgrove.focus.data.local.WalletEntryEntity
import app.stillgrove.focus.domain.SessionClock
import app.stillgrove.focus.domain.TreeCatalog
import java.util.UUID
import kotlin.math.ceil
import kotlinx.coroutines.flow.first

class FocusRepository(
    val db: StillGroveDatabase,
    private val settings: SettingsRepository,
) {
    val activeSession = db.sessions().observeActive()
    val allSessions = db.sessions().observeAll()
    val plantedTrees = db.trees().observePlanted()
    val ownedSpecies = db.trees().observeOwned()
    val balance = db.wallet().observeBalance()
    val walletEntries = db.wallet().observeEntries()
    val schedules = db.schedules().observeAll()
    val mindfulSessions = db.mindful().observeAll()
    val redemptions = db.redemptions().observeAll()

    suspend fun initialize() {
        TreeCatalog.defaults().forEach { id ->
            db.trees().insertOwned(OwnedSpeciesEntity(id, System.currentTimeMillis()))
        }
        refreshMilestoneUnlocks()
        reconcileExpiredSessions()
    }

    suspend fun startSession(durationSeconds: Long, tag: String, speciesId: String): String {
        require(durationSeconds > 0) { "Duration must be positive" }
        check(db.sessions().running().isEmpty()) { "A focus session is already active" }
        require(db.trees().isOwned(speciesId)) { "Tree is locked" }
        val now = System.currentTimeMillis()
        val elapsed = SystemClock.elapsedRealtime()
        val id = UUID.randomUUID().toString()
        db.sessions().insert(
            FocusSessionEntity(
                id = id,
                startedAt = now,
                endAt = now + durationSeconds * 1000,
                startElapsedRealtime = elapsed,
                endElapsedRealtime = elapsed + durationSeconds * 1000,
                durationSeconds = durationSeconds,
                tag = tag,
                speciesId = speciesId,
                status = SessionStatus.RUNNING,
            ),
        )
        return id
    }

    suspend fun completeSession(id: String) {
        val current = db.sessions().get(id) ?: return
        if (current.status != SessionStatus.RUNNING) return
        val multiplier = 3
        val baseCoins = ceil(current.durationSeconds / 30.0).toInt().coerceAtLeast(1)
        val coins = baseCoins * multiplier
        db.withTransaction {
            val session = db.sessions().get(id) ?: return@withTransaction
            if (session.status != SessionStatus.RUNNING) return@withTransaction
            db.sessions().update(
                session.copy(status = SessionStatus.COMPLETED, coinsAwarded = coins),
            )
            db.trees().insertPlanted(
                PlantedTreeEntity(
                    id = UUID.randomUUID().toString(),
                    sessionId = id,
                    speciesId = session.speciesId,
                    plantedAt = System.currentTimeMillis(),
                    withered = false,
                ),
            )
            db.wallet().insert(
                WalletEntryEntity(
                    id = "session:$id",
                    amount = coins,
                    reason = "Focused for ${session.durationSeconds / 60} min · ${session.tag}",
                    createdAt = System.currentTimeMillis(),
                ),
            )
        }
        refreshMilestoneUnlocks()
    }

    suspend fun abandonSession(id: String) {
        val current = db.sessions().get(id) ?: return
        if (current.status != SessionStatus.RUNNING) return
        db.withTransaction {
            val session = db.sessions().get(id) ?: return@withTransaction
            if (session.status != SessionStatus.RUNNING) return@withTransaction
            db.sessions().update(session.copy(status = SessionStatus.WITHERED))
            db.trees().insertPlanted(
                PlantedTreeEntity(
                    id = UUID.randomUUID().toString(),
                    sessionId = id,
                    speciesId = session.speciesId,
                    plantedAt = System.currentTimeMillis(),
                    withered = true,
                ),
            )
        }
    }

    suspend fun reconcileExpiredSessions() {
        db.sessions().running().forEach { session ->
            if (SessionClock.remainingMillis(session) == 0L) completeSession(session.id)
        }
    }

    suspend fun refreshMilestoneUnlocks() {
        val focusedMinutes = db.sessions().all()
            .filter { it.status == SessionStatus.COMPLETED }
            .sumOf { it.durationSeconds } / 60
        TreeCatalog.species
            .filter { it.unlockMinutes > 0 && focusedMinutes >= it.unlockMinutes }
            .forEach { species ->
                db.trees().insertOwned(OwnedSpeciesEntity(species.id, System.currentTimeMillis()))
            }
    }

    suspend fun unlockSpecies(speciesId: String) {
        val species = TreeCatalog.get(speciesId)
        require(!db.trees().isOwned(speciesId)) { "Tree already unlocked" }
        require(species.price > 0) { "This tree is already available" }
        db.withTransaction {
            check(db.wallet().balance() >= species.price) { "Not enough coins" }
            val changed = db.wallet().insert(
                WalletEntryEntity(
                    id = "tree:$speciesId",
                    amount = -species.price,
                    reason = "Unlocked ${species.name}",
                    createdAt = System.currentTimeMillis(),
                ),
            )
            check(changed != -1L) { "Tree already unlocked" }
            db.trees().insertOwned(OwnedSpeciesEntity(speciesId, System.currentTimeMillis()))
        }
    }

    suspend fun addTag(name: String) {
        val clean = name.trim().take(24)
        require(clean.isNotEmpty())
        val tags = settings.settings.first().customTags
        settings.setCustomTags(tags + clean)
    }

    suspend fun recordMindful(durationSeconds: Long, pattern: String, soundscape: String) {
        db.mindful().insert(
            MindfulSessionEntity(
                id = UUID.randomUUID().toString(),
                startedAt = System.currentTimeMillis(),
                durationSeconds = durationSeconds,
                pattern = pattern,
                soundscape = soundscape,
            ),
        )
    }

    suspend fun requestRealTreePledge(): RedemptionEntity {
        val cost = 2500
        val id = UUID.randomUUID().toString()
        val pledge = RedemptionEntity(
            id = id,
            createdAt = System.currentTimeMillis(),
            coinsSpent = cost,
            treesRequested = 1,
            status = "AWAITING_PARTNER",
            partnerReference = null,
        )
        db.withTransaction {
            check(db.wallet().balance() >= cost) { "2,500 coins are required" }
            db.wallet().insert(
                WalletEntryEntity(
                    id = "pledge:$id",
                    amount = -cost,
                    reason = "Real-tree planting pledge",
                    createdAt = System.currentTimeMillis(),
                ),
            )
            db.redemptions().insert(pledge)
        }
        return pledge
    }

    suspend fun recordBlockedApp(packageName: String, sessionId: String?, scheduleId: String?) {
        db.blockEvents().insert(
            BlockEventEntity(
                packageName = packageName,
                occurredAt = System.currentTimeMillis(),
                sessionId = sessionId,
                scheduleId = scheduleId,
            ),
        )
    }
}
