package com.mahmoud.dailygoals.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

/** date: تاريخ بدء التكرار للهدف اليومي، أو يوم الهدف غير المتكرر (yyyy-MM-dd). */
@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val repeatDaily: Boolean,
    val date: String,
    val position: Int,
)

/** لقطة هدف في يوم محدد؛ هي سجل الإنجاز. */
@Entity(tableName = "day_entries", primaryKeys = ["date", "goalId"])
data class DayEntry(
    val date: String,
    val goalId: Long,
    val title: String,
    val position: Int,
    val done: Boolean,
)

@Entity(tableName = "meta")
data class Meta(@PrimaryKey val key: String, val value: String)

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals ORDER BY position, id")
    suspend fun goals(): List<Goal>

    @Query("SELECT * FROM goals ORDER BY position, id")
    fun observeGoals(): Flow<List<Goal>>

    @Query("SELECT * FROM goals WHERE id = :id")
    suspend fun goal(id: Long): Goal?

    @Insert
    suspend fun insert(goal: Goal): Long

    @Update
    suspend fun update(goal: Goal)

    @Query("DELETE FROM goals WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM goals WHERE repeatDaily = 0 AND date < :today")
    suspend fun deleteExpired(today: String)

    @Query("SELECT COALESCE(MAX(position), 0) FROM goals")
    suspend fun maxPosition(): Int

    @Query("SELECT * FROM day_entries WHERE date = :date ORDER BY position, goalId")
    suspend fun entries(date: String): List<DayEntry>

    @Query("SELECT * FROM day_entries ORDER BY date DESC, position, goalId")
    fun observeEntries(): Flow<List<DayEntry>>

    @Upsert
    suspend fun upsert(entry: DayEntry)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfMissing(entry: DayEntry)

    @Query("DELETE FROM day_entries WHERE date = :date AND goalId = :goalId")
    suspend fun deleteEntry(date: String, goalId: Long)

    @Query("UPDATE day_entries SET done = NOT done WHERE date = :date AND goalId = :goalId")
    suspend fun toggle(date: String, goalId: Long)

    @Query("SELECT value FROM meta WHERE `key` = :key")
    suspend fun meta(key: String): String?

    @Upsert
    suspend fun setMeta(meta: Meta)
}

@Database(entities = [Goal::class, DayEntry::class, Meta::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): GoalDao

    companion object {
        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "daily_goals.db").build()
    }
}
