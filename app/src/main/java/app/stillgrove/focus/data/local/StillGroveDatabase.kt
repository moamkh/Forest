package app.stillgrove.focus.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class Converters {
    @TypeConverter
    fun fromSessionStatus(value: SessionStatus): String = value.name

    @TypeConverter
    fun toSessionStatus(value: String): SessionStatus = SessionStatus.valueOf(value)

    @TypeConverter
    fun fromStringSet(value: Set<String>): String = value.joinToString("\n")

    @TypeConverter
    fun toStringSet(value: String): Set<String> =
        if (value.isBlank()) emptySet() else value.split('\n').toSet()
}

@Database(
    entities = [
        FocusSessionEntity::class,
        PlantedTreeEntity::class,
        WalletEntryEntity::class,
        OwnedSpeciesEntity::class,
        ScheduleEntity::class,
        BlockEventEntity::class,
        MindfulSessionEntity::class,
        RedemptionEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class StillGroveDatabase : RoomDatabase() {
    abstract fun sessions(): FocusSessionDao
    abstract fun trees(): TreeDao
    abstract fun wallet(): WalletDao
    abstract fun schedules(): ScheduleDao
    abstract fun blockEvents(): BlockEventDao
    abstract fun mindful(): MindfulDao
    abstract fun redemptions(): RedemptionDao
}
