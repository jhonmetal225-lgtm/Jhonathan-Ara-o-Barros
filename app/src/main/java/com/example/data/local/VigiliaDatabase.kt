package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "bible_progress")
data class BibleChapterProgressEntity(
    @PrimaryKey val id: String, // "$bookAbbr:$chapterNumber"
    val bookAbbr: String,
    val chapterNumber: Int,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "home_completions")
data class HomeCompletionEntity(
    @PrimaryKey val id: String, // "$dateIso:$itemId"
    val dateIso: String,
    val itemId: String,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_church")
data class FavoriteChurchEntity(
    @PrimaryKey val slotId: Int = 1,
    val churchId: String,
    val name: String,
    val address: String,
    val neighborhood: String,
    val city: String,
    val latitude: Double,
    val longitude: Double,
    val photoUrl: String?,
    val massScheduleText: String
)

@Dao
interface VigiliaDao {

    @Query("SELECT * FROM bible_progress")
    fun observeAllBibleProgress(): Flow<List<BibleChapterProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markChapterCompleted(entity: BibleChapterProgressEntity)

    @Query("DELETE FROM bible_progress WHERE id = :id")
    suspend fun unmarkChapterCompleted(id: String)

    @Query("SELECT * FROM home_completions WHERE dateIso IN (:dateIsos)")
    fun observeHomeCompletionsForDates(dateIsos: List<String>): Flow<List<HomeCompletionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markHomeItemCompleted(entity: HomeCompletionEntity)

    @Query("DELETE FROM home_completions WHERE id = :id")
    suspend fun unmarkHomeItemCompleted(id: String)

    @Query("SELECT * FROM favorite_church WHERE slotId = 1 LIMIT 1")
    fun observeFavoriteChurch(): Flow<FavoriteChurchEntity?>

    @Query("SELECT COUNT(*) FROM home_completions WHERE dateIso = :dateIso")
    suspend fun countHomeCompletionsForDate(dateIso: String): Int

    @Query("SELECT COUNT(*) FROM bible_progress WHERE completedAt >= :startMillis")
    suspend fun countBibleChaptersCompletedSince(startMillis: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveFavoriteChurch(entity: FavoriteChurchEntity)

    @Query("DELETE FROM favorite_church WHERE slotId = 1")
    suspend fun clearFavoriteChurch()
}

@Database(
    entities = [
        BibleChapterProgressEntity::class,
        HomeCompletionEntity::class,
        FavoriteChurchEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class VigiliaDatabase : RoomDatabase() {
    abstract fun vigiliaDao(): VigiliaDao

    companion object {
        @Volatile
        private var INSTANCE: VigiliaDatabase? = null

        fun getInstance(context: Context): VigiliaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VigiliaDatabase::class.java,
                    "vigilia_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
