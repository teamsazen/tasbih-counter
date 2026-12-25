package app.khafi.data

import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.RoomDatabase
import androidx.room3.Upsert

@Entity(tableName = "dhikr")
data class DhikrRow(
    @PrimaryKey val id: Long,
    val name: String,
    val phases: String,
    val lap: Int,
    /** Unused since beads became one setting. Kept so old databases still open. */
    val material: Int = 0,
    val builtIn: Boolean,
    val position: Int,
    val archived: Boolean = false,
    val total: Int = 0,
    val lastUsed: Long = 0,
)

@Entity(tableName = "day", primaryKeys = ["day", "dhikrId"])
data class DayRow(
    val day: Long,
    val dhikrId: Long,
    val count: Int,
)

@Dao
interface KhafiDao {
    @Query("SELECT * FROM dhikr ORDER BY position, id")
    suspend fun dhikr(): List<DhikrRow>

    @Query("SELECT * FROM day")
    suspend fun days(): List<DayRow>

    @Upsert
    suspend fun save(row: DhikrRow)

    @Upsert
    suspend fun save(row: DayRow)

    @Query("DELETE FROM day")
    suspend fun clearDays()
}

@Database(entities = [DhikrRow::class, DayRow::class], version = 1)
abstract class KhafiDb : RoomDatabase() {
    abstract fun dao(): KhafiDao
}
