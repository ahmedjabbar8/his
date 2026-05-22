package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberDao {
    @Query("SELECT * FROM members ORDER BY id DESC")
    fun getAllMembers(): Flow<List<Member>>

    @Query("SELECT * FROM members ORDER BY id DESC")
    suspend fun getAllMembersSync(): List<Member>

    @Query("SELECT * FROM members WHERE id = :id")
    suspend fun getMemberById(id: Int): Member?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: Member): Long

    @Query("SELECT COUNT(*) FROM members")
    suspend fun getMemberCount(): Int

    @Delete
    suspend fun deleteMember(member: Member)
}

@Dao
interface EventDao {
    @Query("SELECT * FROM events ORDER BY id DESC")
    fun getAllEvents(): Flow<List<Event>>

    @Query("SELECT * FROM events ORDER BY id DESC")
    suspend fun getAllEventsSync(): List<Event>

    @Query("SELECT * FROM events WHERE id = :id")
    suspend fun getEventById(id: Int): Event?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: Event): Long

    @Query("SELECT COUNT(*) FROM events")
    suspend fun getEventCount(): Int

    @Delete
    suspend fun deleteEvent(event: Event)
}

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance_logs ORDER BY checkInTime DESC")
    fun getAllAttendance(): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance_logs ORDER BY checkInTime DESC")
    suspend fun getAllAttendanceSync(): List<Attendance>

    @Query("SELECT * FROM attendance_logs WHERE eventId = :eventId ORDER BY checkInTime DESC")
    fun getAttendanceForEvent(eventId: Int): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance_logs WHERE eventId = :eventId ORDER BY checkInTime DESC")
    suspend fun getAttendanceForEventSync(eventId: Int): List<Attendance>

    @Query("SELECT * FROM attendance_logs WHERE eventId = :eventId AND memberId = :memberId LIMIT 1")
    suspend fun getAttendee(eventId: Int, memberId: Int): Attendance?

    @Query("SELECT * FROM attendance_logs WHERE synced = 0")
    suspend fun getUnsyncedAttendance(): List<Attendance>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: Attendance): Long

    @Query("UPDATE attendance_logs SET synced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: Int)

    @Delete
    suspend fun deleteAttendance(attendance: Attendance)
}

@Dao
interface AppLogDao {
    @Query("SELECT * FROM app_logs ORDER BY timestamp DESC LIMIT 200")
    fun getAllLogs(): Flow<List<AppLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AppLog): Long

    @Query("DELETE FROM app_logs")
    suspend fun clearAllLogs()
}

@Database(entities = [Member::class, Event::class, Attendance::class, AppLog::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun memberDao(): MemberDao
    abstract fun eventDao(): EventDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun appLogDao(): AppLogDao
}
