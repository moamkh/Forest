package app.stillgrove.focus.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class SessionStatus { RUNNING, COMPLETED, WITHERED, ABANDONED }

@Entity(tableName = "focus_sessions", indices = [Index("status"), Index("startedAt")])
data class FocusSessionEntity(
    @PrimaryKey val id: String,
    val startedAt: Long,
    val endAt: Long,
    val startElapsedRealtime: Long,
    val endElapsedRealtime: Long,
    val durationSeconds: Long,
    val tag: String,
    val speciesId: String,
    val status: SessionStatus,
    val coinsAwarded: Int = 0,
    val roomId: String? = null,
)

@Entity(tableName = "planted_trees", indices = [Index("plantedAt")])
data class PlantedTreeEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val speciesId: String,
    val plantedAt: Long,
    val withered: Boolean,
)

@Entity(tableName = "wallet_entries")
data class WalletEntryEntity(
    @PrimaryKey val id: String,
    val amount: Int,
    val reason: String,
    val createdAt: Long,
)

@Entity(tableName = "owned_species")
data class OwnedSpeciesEntity(
    @PrimaryKey val speciesId: String,
    val unlockedAt: Long,
)

@Entity(tableName = "time_guard_schedules")
data class ScheduleEntity(
    @PrimaryKey val id: String,
    val label: String,
    val startMinute: Int,
    val endMinute: Int,
    val daysMask: Int,
    val blockedPackages: Set<String>,
    val enabled: Boolean = true,
)

@Entity(tableName = "block_events", indices = [Index("occurredAt")])
data class BlockEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageName: String,
    val occurredAt: Long,
    val sessionId: String?,
    val scheduleId: String?,
)

@Entity(tableName = "mindful_sessions")
data class MindfulSessionEntity(
    @PrimaryKey val id: String,
    val startedAt: Long,
    val durationSeconds: Long,
    val pattern: String,
    val soundscape: String,
)

@Entity(tableName = "redemptions")
data class RedemptionEntity(
    @PrimaryKey val id: String,
    val createdAt: Long,
    val coinsSpent: Int,
    val treesRequested: Int,
    val status: String,
    val partnerReference: String?,
)
