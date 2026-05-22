package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.UUID

class Repository(
    private val context: Context,
    private val db: AppDatabase
) {
    private val memberDao = db.memberDao()
    private val eventDao = db.eventDao()
    private val attendanceDao = db.attendanceDao()
    private val appLogDao = db.appLogDao()

    // Members
    val allMembers: Flow<List<Member>> = memberDao.getAllMembers()
    suspend fun getAllMembersSync(): List<Member> = withContext(Dispatchers.IO) {
        memberDao.getAllMembersSync()
    }
    suspend fun getMemberById(id: Int): Member? = withContext(Dispatchers.IO) {
        memberDao.getMemberById(id)
    }
    suspend fun insertMember(member: Member): Long = withContext(Dispatchers.IO) {
        val id = memberDao.insertMember(member)
        logInfo("Member Registered", "Successfully registered member: ${member.fullName} with ID: $id")
        id
    }
    suspend fun getMemberCount(): Int = withContext(Dispatchers.IO) {
        memberDao.getMemberCount()
    }
    suspend fun deleteMember(member: Member) = withContext(Dispatchers.IO) {
        memberDao.deleteMember(member)
        logInfo("Member Deleted", "Deleted member: ${member.fullName}")
    }

    // Events
    val allEvents: Flow<List<Event>> = eventDao.getAllEvents()
    suspend fun getAllEventsSync(): List<Event> = withContext(Dispatchers.IO) {
        eventDao.getAllEventsSync()
    }
    suspend fun getEventById(id: Int): Event? = withContext(Dispatchers.IO) {
        eventDao.getEventById(id)
    }
    suspend fun insertEvent(event: Event): Long = withContext(Dispatchers.IO) {
        val id = eventDao.insertEvent(event)
        logInfo("Event Created", "Created new event: ${event.title} in ${event.location}")
        id
    }
    suspend fun getEventCount(): Int = withContext(Dispatchers.IO) {
        eventDao.getEventCount()
    }
    suspend fun deleteEvent(event: Event) = withContext(Dispatchers.IO) {
        eventDao.deleteEvent(event)
        logInfo("Event Deleted", "Deleted event: ${event.title}")
    }

    // Attendance Logs
    val allAttendance: Flow<List<Attendance>> = attendanceDao.getAllAttendance()
    suspend fun getAllAttendanceSync(): List<Attendance> = withContext(Dispatchers.IO) {
        attendanceDao.getAllAttendanceSync()
    }
    fun getAttendanceForEvent(eventId: Int): Flow<List<Attendance>> = attendanceDao.getAttendanceForEvent(eventId)
    suspend fun getAttendanceForEventSync(eventId: Int): List<Attendance> = withContext(Dispatchers.IO) {
        attendanceDao.getAttendanceForEventSync(eventId)
    }
    suspend fun getAttendee(eventId: Int, memberId: Int): Attendance? = withContext(Dispatchers.IO) {
        attendanceDao.getAttendee(eventId, memberId)
    }
    suspend fun getUnsyncedAttendance(): List<Attendance> = withContext(Dispatchers.IO) {
        attendanceDao.getUnsyncedAttendance()
    }
    suspend fun insertAttendance(attendance: Attendance): Long = withContext(Dispatchers.IO) {
        val id = attendanceDao.insertAttendance(attendance)
        logInfo("Attendance Recorded", "Member ID ${attendance.memberId} checked in to Event ID ${attendance.eventId}")
        id
    }
    suspend fun markAttendanceAsSynced(id: Int) = withContext(Dispatchers.IO) {
        attendanceDao.markAsSynced(id)
    }

    // System Logs
    val allLogs: Flow<List<AppLog>> = appLogDao.getAllLogs()
    suspend fun logInfo(msg: String, details: String = "") {
        withContext(Dispatchers.IO) {
            appLogDao.insertLog(AppLog(type = "INFO", message = msg, details = details))
        }
    }
    suspend fun logError(msg: String, details: String = "") {
        withContext(Dispatchers.IO) {
            appLogDao.insertLog(AppLog(type = "ERROR", message = msg, details = details))
        }
    }
    suspend fun logSync(msg: String, details: String = "") {
        withContext(Dispatchers.IO) {
            appLogDao.insertLog(AppLog(type = "SYNC", message = msg, details = details))
        }
    }
    suspend fun logFaceId(msg: String, details: String = "") {
        withContext(Dispatchers.IO) {
            appLogDao.insertLog(AppLog(type = "FACE_ID", message = msg, details = details))
        }
    }
    suspend fun clearLogs() = withContext(Dispatchers.IO) {
        appLogDao.clearAllLogs()
    }

    // Capture and Storeexactly 5 high-quality profile pictures locally with memory-safe downsampling and compression
    suspend fun saveProfileImageLocally(sourceUri: Uri): String = withContext(Dispatchers.IO) {
        try {
            val parentDir = File(context.filesDir, "member_faces")
            if (!parentDir.exists()) {
                parentDir.mkdirs()
            }
            val fileName = "face_${UUID.randomUUID()}.jpg"
            val destFile = File(parentDir, fileName)
            
            val resolver = context.contentResolver
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            resolver.openInputStream(sourceUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, options)
            }
            
            // Limit template image size to max 720px for reliable & extremely fast offline biometric matching
            val reqSize = 720
            var inSampleSize = 1
            if (options.outHeight > reqSize || options.outWidth > reqSize) {
                val halfHeight = options.outHeight / 2
                val halfWidth = options.outWidth / 2
                while ((halfHeight / inSampleSize) >= reqSize && (halfWidth / inSampleSize) >= reqSize) {
                    inSampleSize *= 2
                }
            }
            
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = inSampleSize
            }
            
            val bitmap = resolver.openInputStream(sourceUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            }
            
            if (bitmap != null) {
                val scaledBitmap = if (bitmap.width > reqSize || bitmap.height > reqSize) {
                    val ratio = bitmap.width.toFloat() / bitmap.height.toFloat()
                    val (newW, newH) = if (bitmap.width > bitmap.height) {
                        Pair(reqSize, (reqSize / ratio).toInt())
                    } else {
                        Pair((reqSize * ratio).toInt(), reqSize)
                    }
                    Bitmap.createScaledBitmap(bitmap, newW, newH, true)
                } else {
                    bitmap
                }
                
                FileOutputStream(destFile).use { out ->
                    scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
                }
                
                if (scaledBitmap != bitmap) {
                    scaledBitmap.recycle()
                }
                bitmap.recycle()
                
                destFile.absolutePath
            } else {
                ""
            }
        } catch (e: Exception) {
            logError("Image Save Error", e.localizedMessage ?: "Unknown error while saving face photo")
            ""
        }
    }
}
