package com.journey1095.leadership.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface JourneyDao {
    @Query("SELECT * FROM modules ORDER BY number ASC")
    fun observeAllModules(): Flow<List<ModuleEntity>>

    @Query("SELECT * FROM modules WHERE title LIKE '%' || :query || '%' OR coreConcepts LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%'")
    fun searchModules(query: String): Flow<List<ModuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertModules(modules: List<ModuleEntity>)

    @Update
    suspend fun updateModule(module: ModuleEntity)

    @Query("SELECT * FROM daily_tasks WHERE workloadTier = :tier ORDER BY id ASC")
    fun observeTasksByTier(tier: String): Flow<List<DailyTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<DailyTaskEntity>)

    @Update
    suspend fun updateTask(task: DailyTaskEntity)

    @Query("SELECT * FROM journal_entries ORDER BY timestamp DESC")
    fun observeJournal(): Flow<List<JournalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournal(entry: JournalEntity)

    @Query("SELECT COUNT(*) FROM modules")
    suspend fun moduleCount(): Int
}

@Database(entities = [ModuleEntity::class, DailyTaskEntity::class, JournalEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun journeyDao(): JourneyDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "com_journey1095_leadership.db"
                ).build().also { INSTANCE = it }
            }
    }
}
