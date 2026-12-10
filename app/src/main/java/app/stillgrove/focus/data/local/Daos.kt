package app.stillgrove.focus.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusSessionDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(session: FocusSessionEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertImported(session: FocusSessionEntity): Long

    @Update
    suspend fun update(session: FocusSessionEntity)

    @Query("SELECT * FROM focus_sessions WHERE id = :id")
    suspend fun get(id: String): FocusSessionEntity?

    @Query("SELECT * FROM focus_sessions WHERE status = 'RUNNING' ORDER BY startedAt DESC LIMIT 1")
    fun observeActive(): Flow<FocusSessionEntity?>

    @Query("SELECT * FROM focus_sessions WHERE status = 'RUNNING'")
    suspend fun running(): List<FocusSessionEntity>

    @Query("SELECT * FROM focus_sessions ORDER BY startedAt DESC")
    fun observeAll(): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions ORDER BY startedAt DESC")
    suspend fun all(): List<FocusSessionEntity>
}

@Dao
interface TreeDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPlanted(tree: PlantedTreeEntity)

    @Query("SELECT * FROM planted_trees ORDER BY plantedAt DESC")
    fun observePlanted(): Flow<List<PlantedTreeEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertOwned(owned: OwnedSpeciesEntity): Long

    @Query("SELECT * FROM owned_species")
    fun observeOwned(): Flow<List<OwnedSpeciesEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM owned_species WHERE speciesId = :speciesId)")
    suspend fun isOwned(speciesId: String): Boolean
}

@Dao
interface WalletDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entry: WalletEntryEntity): Long

    @Query("SELECT COALESCE(SUM(amount), 0) FROM wallet_entries")
    fun observeBalance(): Flow<Int>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM wallet_entries")
    suspend fun balance(): Int

    @Query("SELECT * FROM wallet_entries ORDER BY createdAt DESC")
    fun observeEntries(): Flow<List<WalletEntryEntity>>
}

@Dao
interface ScheduleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(schedule: ScheduleEntity)

    @Query("SELECT * FROM time_guard_schedules ORDER BY startMinute")
    fun observeAll(): Flow<List<ScheduleEntity>>

    @Query("SELECT * FROM time_guard_schedules WHERE enabled = 1")
    fun observeEnabled(): Flow<List<ScheduleEntity>>

    @Query("DELETE FROM time_guard_schedules WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface BlockEventDao {
    @Insert
    suspend fun insert(event: BlockEventEntity)
}

@Dao
interface MindfulDao {
    @Insert
    suspend fun insert(session: MindfulSessionEntity)

    @Query("SELECT * FROM mindful_sessions ORDER BY startedAt DESC")
    fun observeAll(): Flow<List<MindfulSessionEntity>>
}

@Dao
interface RedemptionDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(redemption: RedemptionEntity)

    @Query("SELECT * FROM redemptions ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<RedemptionEntity>>
}
