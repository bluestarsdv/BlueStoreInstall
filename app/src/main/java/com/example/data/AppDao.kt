package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM apps ORDER BY stars DESC")
    fun getAllApps(): Flow<List<AppEntity>>

    @Query("SELECT * FROM apps WHERE id = :id")
    fun getAppById(id: String): Flow<AppEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApp(app: AppEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApps(apps: List<AppEntity>)

    @Query("UPDATE apps SET installedVersion = :version WHERE id = :id")
    suspend fun updateInstalledVersion(id: String, version: String?)

    @Query("UPDATE apps SET isAutoUpdateEnabled = :enabled WHERE id = :id")
    suspend fun updateAutoUpdateEnabled(id: String, enabled: Boolean)

    @Query("DELETE FROM apps WHERE id = :id")
    suspend fun deleteAppById(id: String)

    // Library DAO operations
    @Query("SELECT * FROM libraries ORDER BY id DESC")
    fun getAllLibraries(): Flow<List<LibraryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLibrary(library: LibraryEntity)

    @Query("DELETE FROM libraries WHERE id = :id")
    suspend fun deleteLibraryById(id: Int)
}
