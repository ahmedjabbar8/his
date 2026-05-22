package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ExcelGenerator(private val context: Context, private val repository: Repository) {

    // Compile daily attendance sheets into a standalone local spreadsheet (.csv / .xls compatible format)
    suspend fun generateAttendanceSheet(event: Event): Uri? = withContext(Dispatchers.IO) {
        try {
            val attendees = repository.getAttendanceForEventSync(event.id)
            val dateStr = SimpleDateFormat("yyyy_MM_dd_HH_mm", Locale.US).format(Date())
            val sanitizer = event.title.replace(" ", "_").trim()
            val fileName = "حضور_${sanitizer}_${dateStr}.csv"
            
            // Create target file in cache directory so it can be easily shared via FileProvider
            val exportDir = File(context.cacheDir, "exports")
            if (!exportDir.exists()) {
                exportDir.mkdirs()
            }
            val file = File(exportDir, fileName)
            
            val fos = FileOutputStream(file)
            // CRITICAL: Write UTF-8 BOM (Byte Order Mark) so Excel/Google Sheets open Arabic fonts natively without corruption.
            fos.write(0xEF)
            fos.write(0xBB)
            fos.write(0xBF)
            
            val writer = OutputStreamWriter(fos, "UTF-8")
            writer.use { w ->
                // Title Blocks & Metadata
                w.write("تقرير حضور الفعالية / الاجتماع\n")
                w.write("عنوان الفعالية: ${event.title}\n")
                w.write("تاريخ الفعالية: ${event.date}\n")
                w.write("الموقع: ${event.location}\n")
                w.write("تاريخ تصدير التقرير: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())}\n")
                w.write("\n")
                
                // Headers
                w.write("الرقم,الاسم الثلاثي,التخصص (القسم),سنة التخرج,الدور/الوظيفة,تاريخ ووقت تسجيل الحضور,حالة المصادقة,تفاصيل الإثبات\n")
                
                // Rows
                attendees.forEachIndexed { index, attendance ->
                    val memberObj = repository.getMemberById(attendance.memberId)
                    val name = memberObj?.fullName ?: "غير معروف"
                    val spec = memberObj?.specialization ?: "غير معروف"
                    val gradYear = memberObj?.graduationYear ?: "غير معروف"
                    val checkIn = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(attendance.checkInTime))
                    val roleStr = attendance.attendanceRole ?: "حاضر"
                    val status = attendance.verifiedMethod
                    val proofStr = attendance.proofDetails ?: "لا يوجد"
                    
                    w.write("${index + 1},$name,$spec,$gradYear,$roleStr,$checkIn,$status,$proofStr\n")
                }
            }
            
            repository.logInfo("Report Exported", "Generated standalone Excel document for event ${event.title} with ${attendees.size} rows.")
            
            // Get Uri from FileProvider
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        } catch (e: Exception) {
            repository.logError("Export Failure", "Failed to generate attendance sheet spreadsheet: ${e.localizedMessage}")
            null
        }
    }

    // Share generated Excel sheet with other applications
    fun shareExcelSheet(sharingContext: Context, fileUri: Uri) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/comma-separated-values"
            putExtra(Intent.EXTRA_STREAM, fileUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooserIntent = Intent.createChooser(intent, "مشاركة تقرير الحضور").apply {
            if (sharingContext !is android.app.Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        sharingContext.startActivity(chooserIntent)
    }
}
