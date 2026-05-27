package com.zerocode.studio.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val prompt: String,
    val appTsx: String,
    val packageJson: String,
    val appJson: String,
    val buildId: String? = null,
    val apkUrl: String? = null,
    val buildStatus: String = "IDLE",
    val createdAt: Long = System.currentTimeMillis()
)
