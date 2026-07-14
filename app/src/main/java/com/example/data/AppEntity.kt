package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "apps")
data class AppEntity(
    @PrimaryKey val id: String, // format: "owner/repo"
    val name: String,
    val owner: String,
    val repoName: String,
    val description: String,
    val category: String,
    val stars: Int,
    val logoUrl: String,
    val latestVersion: String,
    val installedVersion: String?, // null if not installed
    val isAutoUpdateEnabled: Boolean,
    val rating: Float,
    val downloads: String,
    val size: String,
    val lastUpdated: String
)
