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
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "app_meta")
data class AppMetaEntity(
  @PrimaryKey val packageName: String,
  val isPinned: Boolean = false,
  val pinnedOrder: Int = Int.MAX_VALUE,
  val customCategory: String? = null,
  val isHidden: Boolean = false,
  val launchCount: Int = 0,
  val lastLaunchedAt: Long = 0L,
)

@Entity(tableName = "tv_channels")
data class TvChannelEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val name: String,
  val channelNumber: String = "",
  val streamUrl: String = "",
  val targetPackage: String = "",
  val colorIndex: Int = 0,
  val sortOrder: Int = 0,
)

@Dao
interface AppMetaDao {
  @Query("SELECT * FROM app_meta")
  fun observeAll(): Flow<List<AppMetaEntity>>

  @Query("SELECT * FROM app_meta WHERE packageName = :packageName LIMIT 1")
  suspend fun getByPackage(packageName: String): AppMetaEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entity: AppMetaEntity)

  @Query("UPDATE app_meta SET isHidden = 0 WHERE isHidden = 1")
  suspend fun unhideAll()

  @Query("SELECT MAX(pinnedOrder) FROM app_meta WHERE isPinned = 1")
  suspend fun maxPinnedOrder(): Int?
}

@Dao
interface TvChannelDao {
  @Query("SELECT * FROM tv_channels ORDER BY sortOrder ASC, id ASC")
  fun observeAll(): Flow<List<TvChannelEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entity: TvChannelEntity): Long

  @Query("DELETE FROM tv_channels WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("SELECT MAX(sortOrder) FROM tv_channels")
  suspend fun maxSortOrder(): Int?
}

@Database(
  entities = [AppMetaEntity::class, TvChannelEntity::class],
  version = 2,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun appMetaDao(): AppMetaDao
  abstract fun tvChannelDao(): TvChannelDao

  companion object {
    @Volatile private var INSTANCE: AppDatabase? = null

    private val MIGRATION_1_2 =
      object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `tv_channels` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
              `name` TEXT NOT NULL,
              `channelNumber` TEXT NOT NULL,
              `streamUrl` TEXT NOT NULL,
              `targetPackage` TEXT NOT NULL,
              `colorIndex` INTEGER NOT NULL,
              `sortOrder` INTEGER NOT NULL
            )
            """.trimIndent()
          )
        }
      }

    fun getInstance(context: Context): AppDatabase =
      INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "lumia_tv_launcher.db",
              )
              .addMigrations(MIGRATION_1_2)
              .build()
              .also { INSTANCE = it }
        }
  }
}
