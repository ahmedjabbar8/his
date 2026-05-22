package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "members")
data class Member(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val specialization: String,
    val graduationYear: String,
    val profilePicturesPathList: String, // Semicolon-separated file paths for exactly 5 pictures
    val registeredAt: Long = System.currentTimeMillis()
) {
    // Helper to get image paths as actual list
    fun getPicturePaths(): List<String> {
        if (profilePicturesPathList.isBlank()) return emptyList()
        return profilePicturesPathList.split(";").filter { it.isNotBlank() }
    }
}
