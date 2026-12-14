package com.glasslauncher.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.glasslauncher.data.model.FavoriteAppEntity
import com.glasslauncher.data.model.HiddenAppEntity
import com.glasslauncher.data.model.RecentAppEntity
import com.glasslauncher.data.model.WidgetStackItemEntity
import com.glasslauncher.data.model.WidgetType
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteAppDao {
    @Query("SELECT * FROM favorite_apps ORDER BY position ASC")
    fun observeAll(): Flow<List<FavoriteAppEntity>>

    @Query("SELECT * FROM favorite_apps ORDER BY position ASC")
    suspend fun getAll(): List<FavoriteAppEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: FavoriteAppEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<FavoriteAppEntity>)

    @Query("DELETE FROM favorite_apps WHERE componentKey = :componentKey")
    suspend fun delete(componentKey: String)

    @Query("SELECT COUNT(*) FROM favorite_apps")
    suspend fun count(): Int
}

@Dao
interface HiddenAppDao {
    @Query("SELECT * FROM hidden_apps")
    fun observeAll(): Flow<List<HiddenAppEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: HiddenAppEntity)

    @Query("DELETE FROM hidden_apps WHERE componentKey = :componentKey")
    suspend fun delete(componentKey: String)

    @Query("DELETE FROM hidden_apps")
    suspend fun deleteAll()
}

@Dao
interface RecentAppDao {
    @Query("SELECT * FROM recent_apps ORDER BY lastLaunchedAt DESC LIMIT :limit")
    fun observeRecent(limit: Int = 6): Flow<List<RecentAppEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: RecentAppEntity)
}

@Dao
interface WidgetStackDao {
    @Query("SELECT * FROM widget_stack ORDER BY position ASC")
    fun observeAll(): Flow<List<WidgetStackItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<WidgetStackItemEntity>)

    @Query("DELETE FROM widget_stack WHERE id = :id")
    suspend fun delete(id: Long)
}

class LauncherTypeConverters {
    @TypeConverter
    fun fromWidgetType(value: WidgetType): String = value.name

    @TypeConverter
    fun toWidgetType(value: String): WidgetType = runCatching {
        WidgetType.valueOf(value)
    }.getOrDefault(WidgetType.BUILT_IN_MEDIA)
}

@Database(
    entities = [
        FavoriteAppEntity::class,
        HiddenAppEntity::class,
        RecentAppEntity::class,
        WidgetStackItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(LauncherTypeConverters::class)
abstract class LauncherDatabase : RoomDatabase() {
    abstract fun favoriteAppDao(): FavoriteAppDao
    abstract fun hiddenAppDao(): HiddenAppDao
    abstract fun recentAppDao(): RecentAppDao
    abstract fun widgetStackDao(): WidgetStackDao
}
