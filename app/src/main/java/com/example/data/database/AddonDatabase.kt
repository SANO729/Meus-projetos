package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "addons")
data class AddonEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val targetVersion: String,
    val createdAt: Long = System.currentTimeMillis(),
    val iconName: String = "cube"
)

@Entity(
    tableName = "addon_files",
    foreignKeys = [
        ForeignKey(
            entity = AddonEntity::class,
            parentColumns = ["id"],
            childColumns = ["addonId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["addonId"])]
)
data class AddonFileEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val addonId: Int,
    val filePath: String,
    val fileContent: String
)

@Dao
interface AddonDao {
    @Query("SELECT * FROM addons ORDER BY createdAt DESC")
    fun getAllAddons(): Flow<List<AddonEntity>>

    @Query("SELECT * FROM addons WHERE id = :id")
    suspend fun getAddonById(id: Int): AddonEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAddon(addon: AddonEntity): Long

    @Update
    suspend fun updateAddon(addon: AddonEntity)

    @Query("DELETE FROM addons WHERE id = :id")
    suspend fun deleteAddonById(id: Int)

    @Query("SELECT * FROM addon_files WHERE addonId = :addonId")
    fun getFilesForAddon(addonId: Int): Flow<List<AddonFileEntity>>

    @Query("SELECT * FROM addon_files WHERE addonId = :addonId AND filePath = :filePath LIMIT 1")
    suspend fun getFileByPath(addonId: Int, filePath: String): AddonFileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFile(file: AddonFileEntity): Long

    @Query("DELETE FROM addon_files WHERE id = :id")
    suspend fun deleteFileById(id: Int)

    @Query("DELETE FROM addon_files WHERE addonId = :addonId AND filePath = :filePath")
    suspend fun deleteFileByPath(addonId: Int, filePath: String)
}

@Database(entities = [AddonEntity::class, AddonFileEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun addonDao(): AddonDao
}
