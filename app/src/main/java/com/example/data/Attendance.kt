package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attendance_logs")
data class Attendance(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val memberId: Int,
    val eventId: Int,
    val checkInTime: Long = System.currentTimeMillis(),
    val verifiedMethod: String = "Verified by Face ID",
    val synced: Boolean = false,
    val manualPhotoPath: String? = null,
    val attendanceRole: String? = null,
    val proofDetails: String? = null
)
