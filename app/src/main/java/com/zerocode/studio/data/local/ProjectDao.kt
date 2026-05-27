package com.zerocode.studio.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity): Long

    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun getProjectById(id: Long): ProjectEntity?

    @Query("SELECT * FROM projects ORDER BY createdAt DESC")
    fun getAllProjects(): Flow<List<ProjectEntity>>

    @Query("UPDATE projects SET buildId = :buildId, buildStatus = :status WHERE id = :projectId")
    suspend fun updateBuildStatus(projectId: Long, buildId: String, status: String)

    @Query("UPDATE projects SET apkUrl = :apkUrl, buildStatus = 'FINISHED' WHERE buildId = :buildId")
    suspend fun updateApkUrl(buildId: String, apkUrl: String)

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteProject(id: Long)

    @Query("SELECT COUNT(*) FROM projects")
    suspend fun getProjectCount(): Int
}
