package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "libraries")
data class LibraryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val version: String,
    val latestVersion: String,
    val category: String,
    val repoUrl: String,
    val description: String
)
