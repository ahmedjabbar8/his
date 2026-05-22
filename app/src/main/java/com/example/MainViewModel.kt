package com.example

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Navigation tab routes representation
enum class AppScreen {
    HOME,
    REGISTER_MEMBER,
    CREATE_EVENT,
    ATTENDANCE_SCANNER,
    DASHBOARD
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java, "dhi_qar_engineers.db"
    )
    .fallbackToDestructiveMigration()
    .build()

    val repository = Repository(application, db)
    val syncService = NetworkSyncService(application, repository)
    val faceHelper = FaceRecognitionHelper(application, repository)
    val excelGenerator = ExcelGenerator(application, repository)

    // Navigation state
    private val _currentScreen = MutableStateFlow(AppScreen.HOME)
    val currentScreen: StateFlow<AppScreen> = _currentScreen

    // Members list flow
    val members: StateFlow<List<Member>> = repository.allMembers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Events list flow
    val events: StateFlow<List<Event>> = repository.allEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All attendance records
    val allAttendance: StateFlow<List<Attendance>> = repository.allAttendance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Diagnostic system logs list flow
    val logs: StateFlow<List<AppLog>> = repository.allLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Moderator Settings
    private val _googleSheetUrl = MutableStateFlow("")
    val googleSheetUrl: StateFlow<String> = _googleSheetUrl

    // Input States for Member Registration
    val regName = MutableStateFlow("")
    val regSpecialization = MutableStateFlow("")
    val regGradYear = MutableStateFlow("")
    val regCapturedImages = MutableStateFlow<List<String>>(emptyList()) // Exactly 5 file paths stored

    // State for Event Creation
    val eventTitle = MutableStateFlow("")
    val eventDate = MutableStateFlow("")
    val eventTime = MutableStateFlow("")
    val eventLocation = MutableStateFlow("")

    // Security Encryption Active State Dashboard
    val isEncryptionEnabled = MutableStateFlow(true)

    // Theme Preference State (Light / Dark Mode)
    private val prefs = application.getSharedPreferences("app_settings", android.content.Context.MODE_PRIVATE)
    private val _isDarkMode = MutableStateFlow(prefs.getBoolean("is_dark_mode", true))
    val isDarkMode: StateFlow<Boolean> = _isDarkMode

    fun toggleDarkMode() {
        val newVal = !_isDarkMode.value
        _isDarkMode.value = newVal
        prefs.edit().putBoolean("is_dark_mode", newVal).apply()
    }

    // States for Manual Attendance
    val selectedMemberIdForManual = MutableStateFlow<Int?>(null)
    val manualCapturedPhotoPath = MutableStateFlow<String?>(null)
    val manualAttendanceMessage = MutableStateFlow("بانتظار تسجيل الحضور يدوي...")
    val manualAttendanceRole = MutableStateFlow("حاضر")
    val manualProofDetails = MutableStateFlow("")

    // States for Bulk/Group Attendance (Multiple Selection)
    val selectedBulkMemberIds = MutableStateFlow<Set<Int>>(emptySet())
    val bulkAttendanceRole = MutableStateFlow("حاضر")
    val bulkProofDetails = MutableStateFlow("")

    // Current selected Event ID for taking attendance or viewing attendance reports
    val selectedEventIdForAttendance = MutableStateFlow<Int?>(null)

    // FaceID Attendance Scanning HUD Feedback state
    private val _faceIdStatusMessage = MutableStateFlow("بانتظار مسح الوجه...")
    val faceIdStatusMessage: StateFlow<String> = _faceIdStatusMessage

    private val _faceIdMatchDetected = MutableStateFlow<Pair<Boolean, String>?>(null) // Pair(isSuccess, MemberName)
    val faceIdMatchDetected: StateFlow<Pair<Boolean, String>?> = _faceIdMatchDetected

    private val _faceConfidence = MutableStateFlow(0f)
    val faceConfidence: StateFlow<Float> = _faceConfidence

    init {
        // Hydrate default config settings or write a diagnostic launch log
        viewModelScope.launch {
            repository.logInfo(
                "App Started",
                "Dhi Qar Engineers biometric system version 1.0 initialized successfully."
            )
            // Clean up any old mock "وقفة احتجاجية" events to keep data clean and real-world as requested
            try {
                val existingEvents = repository.getAllEventsSync()
                existingEvents.forEach { ev ->
                    if (ev.title.contains("وقفة") || ev.title.contains("وقفه") || ev.title.contains("احتجاج")) {
                        repository.deleteEvent(ev)
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("MainViewModel", "Failed to clean old protest events", e)
            }

            // Register a real-world default event if the database is initially blank or we cleared the mock one
            val eventCount = repository.getEventCount()
            if (eventCount == 0) {
                repository.insertEvent(
                    Event(
                        title = "اجتماع الهيئة العامة السنوي لنقابة المهندسين - ذي قار",
                        date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()),
                        time = "10:00 ص",
                        location = "مقر نقابة المهندسين في ذي قار"
                    )
                )
            }
        }
    }

    // Set active screen
    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    // Capture and process one of 5 registration pictures
    fun addCapturedImageForEnrollment(uri: Uri) {
        viewModelScope.launch {
            if (regCapturedImages.value.size >= 5) return@launch
            
            // First run offline face detection to check if a valid face is present in physical photograph!
            val detectedFace = faceHelper.detectFaceInImage(uri)
            if (detectedFace == null) {
                repository.logError("Enrollment Face Match Failed", "Image discarded because no face was detected.")
                _faceIdStatusMessage.value = "فشل في تسجيل الصورة: لم يتم الكشف عن وجه واضح!"
                return@launch
            }

            // Save the image locally in files directory
            val savedPath = repository.saveProfileImageLocally(uri)
            if (savedPath.isNotEmpty()) {
                val updatedList = regCapturedImages.value.toMutableList()
                updatedList.add(savedPath)
                regCapturedImages.value = updatedList
                repository.logFaceId("Face Captured", "Offline face template successfully processed and stored at step ${updatedList.size}/5.")
                _faceIdStatusMessage.value = "تم حفظ الصورة ${updatedList.size} من 5 بنجاح."
            }
        }
    }

    // Clear registration fields
    fun clearRegistration() {
        regName.value = ""
        regSpecialization.value = ""
        regGradYear.value = ""
        regCapturedImages.value = emptyList()
        _faceIdStatusMessage.value = "بانتظار مسح الوجه..."
    }

    // Save final member registration after verifying 5 images
    fun saveMemberProfile(onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val name = regName.value.trim()
            val spec = regSpecialization.value.trim()
            val grad = regGradYear.value.trim()
            val images = regCapturedImages.value

            if (name.isEmpty() || spec.isEmpty() || grad.isEmpty()) {
                onError("يرجى ملء جميع الحقول المطلوبة.")
                return@launch
            }
            if (images.size < 5) {
                onError("يرجى التقاط 5 صور شخصية داهلة للمصادقة البيومترية.")
                return@launch
            }

            // Encrypt sensitive user data locally simulation check
            val pathsSep = images.joinToString(";")
            val newMember = Member(
                fullName = name,
                specialization = spec,
                graduationYear = grad,
                profilePicturesPathList = pathsSep
            )

            val memberId = repository.insertMember(newMember)
            if (memberId > 0) {
                repository.logInfo("Sovereign Enrollment", "Secure biometric record for '$name' was saved successfully.")
                clearRegistration()
                onSuccess()
            } else {
                onError("حدث خطأ أثناء حفظ الملف الشخصي.")
            }
        }
    }

    // Save newly created event/protest
    fun saveEvent(onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val title = eventTitle.value.trim()
            val date = eventDate.value.trim()
            val time = eventTime.value.trim()
            val loc = eventLocation.value.trim()

            if (title.isEmpty() || date.isEmpty() || time.isEmpty() || loc.isEmpty()) {
                onError("يرجى تعبئة كافة تفاصيل الفعالية.")
                return@launch
            }

            val newEvent = Event(
                title = title,
                date = date,
                time = time,
                location = loc
            )

            val id = repository.insertEvent(newEvent)
            if (id > 0) {
                eventTitle.value = ""
                eventDate.value = ""
                eventTime.value = ""
                eventLocation.value = ""
                onSuccess()
            } else {
                onError("فشل في إنشاء تفاصيل الفعالية.")
            }
        }
    }

    // Capture Face and Check attendance for selected event
    fun scanFaceForAttendance(liveBitmap: Bitmap) {
        val eventId = selectedEventIdForAttendance.value
        if (eventId == null) {
            _faceIdStatusMessage.value = "يرجى تحديد الفعالية أولاً لتسجيل الحضور."
            try {
                if (!liveBitmap.isRecycled) liveBitmap.recycle()
            } catch (e: Exception) {}
            return
        }

        viewModelScope.launch {
            try {
                _faceIdStatusMessage.value = "يتم تحليل الوجه وبنية الملامح..."
                
                // Retrieve all enrolled members
                val allEnrolledMembers = repository.getAllMembersSync()
                if (allEnrolledMembers.isEmpty()) {
                    _faceIdStatusMessage.value = "لا يوجد أي مهندسين مسجلين في قاعدة البيانات."
                    repository.logError("Scan Denied", "No registered facial profiles available to compare.")
                    return@launch
                }

                var matchedMember: Member? = null
                var bestConfidence = 0.0f

                // Iterate and match facial profiles offline
                for (member in allEnrolledMembers) {
                    if (member.profilePicturesPathList.isBlank()) continue
                    val savedPaths = member.getPicturePaths()
                    
                    val result = faceHelper.verifyBitmapFaceMatch(liveBitmap, savedPaths)
                    if (result.first && result.second > bestConfidence) {
                        bestConfidence = result.second
                        matchedMember = member
                    }
                }

                if (matchedMember != null && bestConfidence >= 0.70f) {
                    val memberName = matchedMember.fullName
                    _faceConfidence.value = bestConfidence
                    _faceIdStatusMessage.value = "تمت المطابقة بنسبة ${"%.1f".format(bestConfidence * 100)}%!"
                    _faceIdMatchDetected.value = Pair(true, memberName)

                    // Check if already registered attendance for this event
                    val alreadyAttendee = repository.getAttendee(eventId, matchedMember.id)
                    if (alreadyAttendee != null) {
                        _faceIdStatusMessage.value = "المهندس $memberName مسجل مسبقاً في هذه الفعالية."
                        repository.logInfo("Attendance Duplicate", "$memberName already checked in to Event ID: $eventId")
                    } else {
                        // Record attendance logs offline
                        val checkInLog = Attendance(
                            memberId = matchedMember.id,
                            eventId = eventId,
                            verifiedMethod = "Verified by Face ID (Match ${"%.0f".format(bestConfidence * 100)}%)"
                        )
                        repository.insertAttendance(checkInLog)
                        repository.logFaceId(
                            "Attendance Logged Successfully",
                            "Offline Face check-in matched and logged for '$memberName' at Event $eventId."
                        )
                    }

                    // Automatic background trigger sheets upload if online!
                    if (syncService.isNetworkAvailable()) {
                        triggerSheetsSync()
                    }

                } else {
                    _faceIdStatusMessage.value = "عذراً.. لم يتم مصادقة الوجه لمطابقة سجلات المهندسين!"
                    _faceIdMatchDetected.value = Pair(false, "بصمة مجهولة")
                    _faceConfidence.value = bestConfidence
                    repository.logError("Face Authentication Denied", "Live biometric feed did not match any enrolled profiles.")
                }
            } catch (e: Exception) {
                repository.logError("Scan Process Error", e.localizedMessage ?: "Unknown scanning error")
            } finally {
                try {
                    if (!liveBitmap.isRecycled) {
                        liveBitmap.recycle()
                    }
                } catch (ex: Exception) {
                    android.util.Log.e("MainViewModel", "Error recycling scanning bitmap", ex)
                }
            }
        }
    }

    // Reset biometric scanner preview state
    fun resetScannerState() {
        _faceIdMatchDetected.value = null
        _faceConfidence.value = 0f
        _faceIdStatusMessage.value = "بانتظار مسح الوجه..."
    }

    // Sync Settings Webhook URL modifier
    fun updateGoogleSheetUrl(url: String) {
        _googleSheetUrl.value = url
        viewModelScope.launch {
            repository.logInfo("Webhook Configured", "Moderator updated Google sheet target syncing endpoint.")
        }
    }

    // Trigger explicit Sheets Sync with progress tracking UI
    fun triggerSheetsSync() {
        viewModelScope.launch {
            syncService.synchronizeData(_googleSheetUrl.value.ifBlank { null })
        }
    }

    // Manual Attendance check-in implementation
    fun addCapturedImageForManualVerification(uri: Uri) {
        viewModelScope.launch {
            val savedPath = repository.saveProfileImageLocally(uri)
            if (savedPath.isNotEmpty()) {
                manualCapturedPhotoPath.value = savedPath
                manualAttendanceMessage.value = "تم التقاط صورة التوثيق الفوري بنجاح."
                repository.logInfo("Manual Verification Image", "Backup document image saved at $savedPath")
            }
        }
    }

    fun recordManualAttendance(onSuccess: () -> Unit) {
        val eventId = selectedEventIdForAttendance.value
        val memberId = selectedMemberIdForManual.value
        val photoPath = manualCapturedPhotoPath.value
        val role = manualAttendanceRole.value
        val proof = manualProofDetails.value

        if (eventId == null) {
            manualAttendanceMessage.value = "يرجى اختيار الفعالية أولاً لتسجيل الحضور."
            return
        }
        if (memberId == null) {
            manualAttendanceMessage.value = "يرجى تحديد المهندس لتسجيل الحضور يدوياً."
            return
        }

        viewModelScope.launch {
            val member = repository.getMemberById(memberId)
            if (member == null) {
                manualAttendanceMessage.value = "المهندس المختار غير موجود بالنظام."
                return@launch
            }

            val hasBiometrics = member.profilePicturesPathList.isNotBlank()
            
            // Critical user requirement: If no facial biometrics exist AND they didn't capture a manual photo during check-in:
            // Block validation and show 'مطلوب توثيق' (Verification required)
            if (!hasBiometrics && photoPath.isNullOrEmpty()) {
                manualAttendanceMessage.value = "مطلوب توثيق"
                repository.logError("Manual Attendance Blocked", "Attempted manual check-in for '${member.fullName}' but they have no biometric templates or a captured verification photo.")
                return@launch
            }

            // Check if already checked-in to this event
            val alreadyAttendee = repository.getAttendee(eventId, memberId)
            if (alreadyAttendee != null) {
                manualAttendanceMessage.value = "المهندس ${member.fullName} مسجل مسبقاً في هذه الفعالية."
                return@launch
            }

            // Save manual attendee database log
            val methodStr = if (hasBiometrics) "تسجيل يدوي (معتمد بيومترياً)" else "تسجيل يدوي (توثيق صورة فوري)"
            val checkInLog = Attendance(
                memberId = memberId,
                eventId = eventId,
                verifiedMethod = methodStr,
                manualPhotoPath = photoPath,
                attendanceRole = role,
                proofDetails = proof
            )
            repository.insertAttendance(checkInLog)
            repository.logInfo(
                "Manual Attendance Registered",
                "Successfully checked in '${member.fullName}' manually. Role: $role, Proof: $proof, Verification Image: ${photoPath ?: "Profile Template"}"
            )

            // Reset manual registration state
            selectedMemberIdForManual.value = null
            manualCapturedPhotoPath.value = null
            manualProofDetails.value = ""
            manualAttendanceMessage.value = "تم تسجيل حضور ${member.fullName} بنجاح!"
            
            onSuccess()

            // Trigger sync
            if (syncService.isNetworkAvailable()) {
                triggerSheetsSync()
            }
        }
    }

    fun recordBulkAttendance(onSuccess: () -> Unit) {
        val eventId = selectedEventIdForAttendance.value
        val memberIds = selectedBulkMemberIds.value
        val role = bulkAttendanceRole.value
        val proof = bulkProofDetails.value

        if (eventId == null) {
            manualAttendanceMessage.value = "يرجى اختيار الفعالية أولاً لتسجيل الحضور."
            return
        }
        if (memberIds.isEmpty()) {
            manualAttendanceMessage.value = "يرجى تحديد مهندس واحد على الأقل لتسجيل الحضور جماعياً."
            return
        }

        viewModelScope.launch {
            var count = 0
            for (memberId in memberIds) {
                val member = repository.getMemberById(memberId) ?: continue
                val alreadyAttendee = repository.getAttendee(eventId, memberId)
                if (alreadyAttendee == null) {
                    val checkInLog = Attendance(
                        memberId = memberId,
                        eventId = eventId,
                        verifiedMethod = "تسجيل جماعي (تحديد متعدد)",
                        manualPhotoPath = null,
                        attendanceRole = role,
                        proofDetails = proof
                    )
                    repository.insertAttendance(checkInLog)
                    count++
                }
            }
            
            repository.logInfo("Bulk Attendance Registered", "Successfully checked in $count members in bulk. Role: $role")
            selectedBulkMemberIds.value = emptySet()
            bulkProofDetails.value = ""
            manualAttendanceMessage.value = "تم تسجيل حضور $count مهندس بنجاح!"
            
            onSuccess()

            // Trigger sync
            if (syncService.isNetworkAvailable()) {
                triggerSheetsSync()
            }
        }
    }

    fun importMembersFromCsv(
        uri: Uri, 
        context: android.content.Context, 
        onSuccess: (Int) -> Unit, 
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val contentResolver = context.contentResolver
                val inputStream = contentResolver.openInputStream(uri)
                if (inputStream == null) {
                    onError("تعذر فتح الملف المختار.")
                    return@launch
                }
                
                val reader = java.io.BufferedReader(java.io.InputStreamReader(inputStream, "UTF-8"))
                val lines = reader.readLines()
                if (lines.isEmpty()) {
                    onError("الملف المختار لا يحتوي على أي بيانات.")
                    return@launch
                }
                
                var importedCount = 0
                for (line in lines) {
                    val trimmed = line.trim()
                    if (trimmed.isEmpty()) continue
                    
                    // Skip header row if matches common terms
                    if (trimmed.contains("الاسم الثلاثي") || trimmed.contains("الاسم") || trimmed.contains("Full Name") || trimmed.contains("التخصص") || trimmed.contains("الاسم الكامل")) {
                        continue
                    }
                    
                    // Split the line with commas, semicolons or tabs
                    val parts = when {
                        trimmed.contains(",") -> csvSplit(trimmed, ',')
                        trimmed.contains(";") -> csvSplit(trimmed, ';')
                        trimmed.contains("\t") -> trimmed.split("\t")
                        else -> trimmed.split(",")
                    }
                    
                    if (parts.size >= 3) {
                        val name = parts[0].trim().removeSurrounding("\"").trim()
                        val spec = parts[1].trim().removeSurrounding("\"").trim()
                        val gradYear = parts[2].trim().removeSurrounding("\"").trim()
                        
                        if (name.isNotEmpty() && spec.isNotEmpty() && gradYear.isNotEmpty()) {
                            val newMember = Member(
                                fullName = name,
                                specialization = spec,
                                graduationYear = gradYear,
                                profilePicturesPathList = "" // Initially offline no-face biometrics
                            )
                            repository.insertMember(newMember)
                            importedCount++
                        }
                    }
                }
                
                if (importedCount > 0) {
                    repository.logInfo("Excel Import Success", "Successfully imported $importedCount members from document spreadsheet.")
                    onSuccess(importedCount)
                } else {
                    onError("لم يتم العثور على أي صفوف مهندسين مطابقة للهيكل المطلوب (الاسم الثلاثي، التخصص، سنة التخرج)")
                }
            } catch (e: Exception) {
                repository.logError("CSV Import Failure", "Failed to parse: ${e.localizedMessage}")
                onError("فشل في معالجة الملف: ${e.localizedMessage}")
            }
        }
    }

    private fun csvSplit(line: String, delimiter: Char): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        for (ch in line) {
            if (ch == '\"') {
                inQuotes = !inQuotes
            } else if (ch == delimiter && !inQuotes) {
                result.add(current.toString())
                current.setLength(0)
            } else {
                current.append(ch)
            }
        }
        result.add(current.toString())
        return result
    }

    fun shareDatabaseFile(context: android.content.Context) {
        viewModelScope.launch {
            try {
                val dbFile = context.getDatabasePath("dhi_qar_engineers.db")
                if (dbFile.exists()) {
                    val exportDir = java.io.File(context.cacheDir, "exports")
                    if (!exportDir.exists()) {
                        exportDir.mkdirs()
                    }
                    val backupFile = java.io.File(exportDir, "dhi_qar_engineers_backup.db")
                    dbFile.inputStream().use { input ->
                        backupFile.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                    
                    val uri = androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", backupFile)
                    val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                        type = "application/octet-stream"
                        putExtra(android.content.Intent.EXTRA_STREAM, uri)
                        addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    val chooserIntent = android.content.Intent.createChooser(intent, "تصدير نسخة قاعدة البيانات والمشاركة").apply {
                        if (context !is android.app.Activity) {
                            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                    }
                    context.startActivity(chooserIntent)
                } else {
                    android.widget.Toast.makeText(context, "لم يتم العثور على ملف قاعدة البيانات.", android.widget.Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                android.widget.Toast.makeText(context, "فشل تصدير قاعدة البيانات: ${e.localizedMessage}", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }

    fun restoreDatabaseFile(context: android.content.Context, sourceUri: android.net.Uri, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                db.close()
                val dbFile = context.getDatabasePath("dhi_qar_engineers.db")
                val walFile = context.getDatabasePath("dhi_qar_engineers.db-wal")
                val shmFile = context.getDatabasePath("dhi_qar_engineers.db-shm")
                
                if (walFile.exists()) {
                    walFile.delete()
                }
                if (shmFile.exists()) {
                    shmFile.delete()
                }
                
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    dbFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                onComplete(true)
            } catch (e: Exception) {
                android.util.Log.e("MainViewModel", "Database restore failed", e)
                onComplete(false)
            }
        }
    }

    // Debug clean system
    fun clearLogs() {
        viewModelScope.launch {
            repository.clearLogs()
        }
    }

    fun clearDatabaseFull() {
        viewModelScope.launch {
            // Destruction loop
            for (m in repository.allMembers.stateIn(viewModelScope).value) {
                repository.deleteMember(m)
            }
            for (e in repository.allEvents.stateIn(viewModelScope).value) {
                repository.deleteEvent(e)
            }
            repository.clearLogs()
            repository.logInfo("System Reset", "All local members, events, attendance, and audit logs wiped out.")
        }
    }
}
