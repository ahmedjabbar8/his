package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import coil.compose.AsyncImage
import com.example.AppScreen
import com.example.MainViewModel
import com.example.data.Attendance
import com.example.data.Event
import com.example.data.Member
import com.example.ui.theme.BiometricGreenTertiary
import com.example.ui.theme.SyndicateAmberSecondary
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AppNavigation(
    currentScreen: AppScreen,
    onTabSelected: (AppScreen) -> Unit
) {
    NavigationBar(
        tonalElevation = 8.dp,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        NavigationBarItem(
            selected = currentScreen == AppScreen.HOME,
            onClick = { onTabSelected(AppScreen.HOME) },
            label = { Text("الرئيسية", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
            icon = { Icon(Icons.Default.Home, contentDescription = null) }
        )
        NavigationBarItem(
            selected = currentScreen == AppScreen.REGISTER_MEMBER,
            onClick = { onTabSelected(AppScreen.REGISTER_MEMBER) },
            label = { Text("إضافة عضو", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
            icon = { Icon(Icons.Default.PersonAdd, contentDescription = null) }
        )
        NavigationBarItem(
            selected = currentScreen == AppScreen.ATTENDANCE_SCANNER,
            onClick = { onTabSelected(AppScreen.ATTENDANCE_SCANNER) },
            label = { Text("بصمة الوجه", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
            icon = { Icon(Icons.Default.Face, contentDescription = null, tint = if (currentScreen == AppScreen.ATTENDANCE_SCANNER) MaterialTheme.colorScheme.primary else LocalContentColor.current) }
        )
        NavigationBarItem(
            selected = currentScreen == AppScreen.CREATE_EVENT,
            onClick = { onTabSelected(AppScreen.CREATE_EVENT) },
            label = { Text("إنشاء فعالية", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
            icon = { Icon(Icons.Default.AddAlert, contentDescription = null) }
        )
        NavigationBarItem(
            selected = currentScreen == AppScreen.DASHBOARD,
            onClick = { onTabSelected(AppScreen.DASHBOARD) },
            label = { Text("لوحة التحكم", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
            icon = { Icon(Icons.Default.Settings, contentDescription = null) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val members by viewModel.members.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val attendanceLogs by viewModel.allAttendance.collectAsStateWithLifecycle()

    var selectedEventForReport by remember { mutableStateOf<Event?>(null) }
    var showDropDown by remember { mutableStateOf(false) }

    // Auto-update default event
    LaunchedEffect(events) {
        if (selectedEventForReport == null && events.isNotEmpty()) {
            selectedEventForReport = events.first()
        }
    }

    val currentAttendees = selectedEventForReport?.let { ev ->
        attendanceLogs.filter { it.eventId == ev.id }
    } ?: emptyList()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.End
    ) {
        // Welcome and Header banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Soft logo circle representing the 750 syndicate brand from Design HTML
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "750",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "نقابة مهندسي ذي قار",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Black
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF4CAF50))
                                )
                                Text(
                                    "مزامن مع Google Sheets",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "النظام الذكي والمؤمن لإثبات ومتابعة حضور الاجتماعات الرسمية، الندوات، والورش الفنية ببصمة الوجه.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Right
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Minimal Encryption badge aligned to layout
                    Row(
                        modifier = Modifier
                            .align(Alignment.Start)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "تشفير محلي مؤمن AES-256",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // Stats Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Total Registered Members Badge
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.People, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("المهندسين المسجلين", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${members.size}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                }

                // Total Events Created Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Assignment, contentDescription = null, tint = SyndicateAmberSecondary, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("مجموع الفعاليات", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${events.size}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Attendance list & Export Selection Header
        item {
            Text(
                text = "سجل ومصادقة الحضور وتوليد التقارير",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // Event Selector Dropdown Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text("اختر الفعالية لعرض تقرير الحضور الخاص بها:", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { showDropDown = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = selectedEventForReport?.title ?: "لم يتم اختيار فعالية",
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Right
                            )
                        }

                        DropdownMenu(
                            expanded = showDropDown,
                            onDismissRequest = { showDropDown = false },
                            modifier = Modifier.fillMaxWidth(0.9f)
                        ) {
                            events.forEach { ev ->
                                DropdownMenuItem(
                                    text = { Text(ev.title, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth()) },
                                    onClick = {
                                        selectedEventForReport = ev
                                        showDropDown = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Export to XLSX Standalone Spreadsheet button
                    selectedEventForReport?.let { activeEvent ->
                        Button(
                            onClick = {
                                scope.launch {
                                    val uri = viewModel.excelGenerator.generateAttendanceSheet(activeEvent)
                                    if (uri != null) {
                                        viewModel.excelGenerator.shareExcelSheet(context, uri)
                                    } else {
                                        Toast.makeText(context, "فشل تصدير مستند الحضور.", Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = BiometricGreenTertiary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("تصدير تقرير الحضور بصيغة Excel ومشاركته", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Active attendees items list titles
        item {
            Text(
                text = "قائمة المهندسين الحاضرين (${currentAttendees.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (currentAttendees.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.FindInPage, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("لم يقم أحد بتسجيل حضوره في هذه الفعالية بعد.", color = Color.Gray, fontSize = 13.sp)
                    }
                }
            }
        } else {
            itemsIndexed(currentAttendees) { index, attendee ->
                val associatedMember = members.find { it.id == attendee.memberId }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Sequential serial number badge on the left index side
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${index + 1}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // Check status synchronicity to Sheets badge icon
                        if (attendee.synced) {
                            Icon(Icons.Default.CloudDone, contentDescription = "Synced", tint = BiometricGreenTertiary, modifier = Modifier.size(18.dp))
                        } else {
                            Icon(Icons.Default.CloudQueue, contentDescription = "Local Only", tint = SyndicateAmberSecondary, modifier = Modifier.size(18.dp))
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        Column(horizontalAlignment = Alignment.End) {
                            Text(associatedMember?.fullName ?: "مهندس مسجل", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("القسم: ${associatedMember?.specialization ?: "غير ملحق"} - دفعة ${associatedMember?.graduationYear ?: "غير ملحق"}", fontSize = 12.sp, color = Color.Gray)
                            
                            val roleLabel = attendee.attendanceRole ?: "حاضر"
                            val proofLabel = attendee.proofDetails ?: ""
                            
                            Row(
                                modifier = Modifier.padding(top = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (proofLabel.isNotEmpty()) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        modifier = Modifier.padding(end = 4.dp)
                                    ) {
                                        Text(
                                            text = "الإثبات: $proofLabel",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = when(roleLabel) {
                                        "منظم" -> SyndicateAmberSecondary.copy(alpha = 0.2f)
                                        "محاضر" -> BiometricGreenTertiary.copy(alpha = 0.2f)
                                        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                    }
                                ) {
                                    Text(
                                        text = "الدور: $roleLabel",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            
                            Text(
                                text = "تسجيل: ${SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(attendee.checkInTime))} | ${attendee.verifiedMethod}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        // Display thumbnail avatar if available
                        val picPaths = associatedMember?.getPicturePaths() ?: emptyList()
                        if (picPaths.isNotEmpty()) {
                            Image(
                                painter = painterResource(id = android.R.drawable.ic_menu_gallery), // Gallery icon as stable fallback
                                contentDescription = null,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color.Gray),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MemberRegistrationScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val name by viewModel.regName.collectAsStateWithLifecycle()
    val spec by viewModel.regSpecialization.collectAsStateWithLifecycle()
    val gradYear by viewModel.regGradYear.collectAsStateWithLifecycle()
    val capturedImages by viewModel.regCapturedImages.collectAsStateWithLifecycle()
    val uiStatusMsg by viewModel.faceIdStatusMessage.collectAsStateWithLifecycle()

    val maxPhotos = 5

    // Multi-member Batch Importer from Excel/CSV launcher
    val fileImportLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel.importMembersFromCsv(
                uri = uri,
                context = context,
                onSuccess = { count ->
                    Toast.makeText(context, "تم استيراد عدد ($count) مهندس بنجاح من جدول البيانات!", Toast.LENGTH_LONG).show()
                },
                onError = { err ->
                    Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                }
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.End
    ) {
        Text(
            text = "تسجيل مهندس جديد بالنظام البيومتري",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Bulk Excel/CSV batch importer card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.End
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.FileUpload,
                        contentDescription = null,
                        tint = SyndicateAmberSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "استيراد المهندسين دفعة واحدة من ملف Excel/CSV",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "ارفع ملف Excel المحفوظ بصيغة CSV يحتوي على الأعضاء بالتنسيق التالي: الاسم الثلاثي، التخصص، سنة التخرج.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    textAlign = TextAlign.Right
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { fileImportLauncher.launch("*/*") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = SyndicateAmberSecondary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("اختر ملف Excel / CSV للاستيراد", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "أو التسجيل اليدوي الفردي:",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        OutlinedTextField(
            value = name,
            onValueChange = { viewModel.regName.value = it },
            label = { Text("الاسم الثلاثي الكامل") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedTextField(
            value = spec,
            onValueChange = { viewModel.regSpecialization.value = it },
            label = { Text("التخصص الهندسي") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedTextField(
            value = gradYear,
            onValueChange = { viewModel.regGradYear.value = it },
            label = { Text("سنة التخرج") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        // Capture Camera block section
        Text(
            text = "التقاط البصمة البيومترية للوجه (عدد $maxPhotos صور)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp)
        )

        // Pictures progression bar
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
            LinearProgressIndicator(
                progress = { capturedImages.size / maxPhotos.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = BiometricGreenTertiary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "تم التقاط ${capturedImages.size} من أصل $maxPhotos صور",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (capturedImages.size == maxPhotos) BiometricGreenTertiary else MaterialTheme.colorScheme.primary
            )
        }

        // Biometrics Camera
        if (capturedImages.size < maxPhotos) {
            FaceCaptureCamera(
                title = "التقط الصورة رقم ${capturedImages.size + 1} لإتمام الملف البيومتري:",
                onImageCaptured = { fileUri ->
                    viewModel.addCapturedImageForEnrollment(fileUri)
                }
            )
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = BiometricGreenTertiary.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BiometricGreenTertiary, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.weight(1f))
                    Column(horizontalAlignment = Alignment.End) {
                        Text("اكتملت البنية البيومترية للوجه", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        Text("تم تسجيل وتشفير ٥ مخرجات للوجه بنجاح.", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        }

        Text(
            text = uiStatusMsg,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Button(
            onClick = {
                viewModel.saveMemberProfile(
                    onSuccess = {
                        Toast.makeText(context, "تم تسجيل المهندس وإدراج بصمة وجهه بنجاح!", Toast.LENGTH_LONG).show()
                        viewModel.navigateTo(AppScreen.HOME)
                    },
                    onError = { err ->
                        Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                    }
                )
            },
            enabled = capturedImages.size == maxPhotos,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("حفظ الملف التعريفي والبيومتري", fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = { viewModel.clearRegistration() },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("إعادة البصمة والمسح من جديد", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun EventCreationScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val title by viewModel.eventTitle.collectAsStateWithLifecycle()
    val date by viewModel.eventDate.collectAsStateWithLifecycle()
    val time by viewModel.eventTime.collectAsStateWithLifecycle()
    val location by viewModel.eventLocation.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.End
    ) {
        Text(
            text = "إنشاء فعالية / اجتماع جديد",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        OutlinedTextField(
            value = title,
            onValueChange = { viewModel.eventTitle.value = it },
            label = { Text("عنوان الاجتماع / الفعالية") },
            placeholder = { Text("مثال: الملتقى الهندسي السنوي لنقابة المهندسين") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedTextField(
            value = date,
            onValueChange = { viewModel.eventDate.value = it },
            label = { Text("تاريخ الفعالية") },
            placeholder = { Text("مثال: ٢٠٢٦-٠٥-٢٤") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedTextField(
            value = time,
            onValueChange = { viewModel.eventTime.value = it },
            label = { Text("وقت وموعد الحضور") },
            placeholder = { Text("مثال: ٠٩:٠٠ ص") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedTextField(
            value = location,
            onValueChange = { viewModel.eventLocation.value = it },
            label = { Text("موقع التجمع أو الانعقاد") },
            placeholder = { Text("مثال: مبنى ديوان محافظة ذي قار") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Button(
            onClick = {
                viewModel.saveEvent(
                    onSuccess = {
                        Toast.makeText(context, "تم إدراج وحفظ الفعالية بنجاح!", Toast.LENGTH_LONG).show()
                        viewModel.navigateTo(AppScreen.HOME)
                    },
                    onError = { err ->
                        Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                    }
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("نشر وتثبيت الفعالية", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun BiometricAttendanceScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val events by viewModel.events.collectAsStateWithLifecycle()
    val activeEventId by viewModel.selectedEventIdForAttendance.collectAsStateWithLifecycle()
    val uiStatusMsg by viewModel.faceIdStatusMessage.collectAsStateWithLifecycle()
    val scanMatchResult by viewModel.faceIdMatchDetected.collectAsStateWithLifecycle()
    val scannedConfidence by viewModel.faceConfidence.collectAsStateWithLifecycle()

    val members by viewModel.members.collectAsStateWithLifecycle()
    val selectedManualMemberId by viewModel.selectedMemberIdForManual.collectAsStateWithLifecycle()
    val manualPhotoPath by viewModel.manualCapturedPhotoPath.collectAsStateWithLifecycle()
    val manualStatusMsg by viewModel.manualAttendanceMessage.collectAsStateWithLifecycle()

    var isManualMode by remember { mutableStateOf(false) }
    var showEventDropDown by remember { mutableStateOf(false) }
    val currentSelectedEvent = events.find { it.id == activeEventId }

    // Manual Mode filtering states
    var searchQuery by remember { mutableStateOf("") }
    var showMemberDropDown by remember { mutableStateOf(false) }

    // Set default event if none is selected
    LaunchedEffect(events) {
        if (activeEventId == null && events.isNotEmpty()) {
            viewModel.selectedEventIdForAttendance.value = events.first().id
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.End
    ) {
        // Toggle Switch Buttons for attendance modes
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Button(
                onClick = { isManualMode = true },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isManualMode) MaterialTheme.colorScheme.primary else Color.Transparent,
                    contentColor = if (isManualMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("تسجيل يدوي مؤمن", fontSize = 11.sp, fontWeight = FontWeight.Black)
            }
            Button(
                onClick = { isManualMode = false },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!isManualMode) MaterialTheme.colorScheme.primary else Color.Transparent,
                    contentColor = if (!isManualMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                Icon(Icons.Default.Face, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("بصمة وجه بيومترية", fontSize = 11.sp, fontWeight = FontWeight.Black)
            }
        }

        Text(
            text = if (isManualMode) "تسجيل الحضور اليدوي الكلي مع التوثيق" else "تسجيل الحضور ببصمة الوجه الرقمية (أوفلاين)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Select Event for scan
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text("حدد الفعالية/الاجتماع النشط حالياً لتلقي البصمات:", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { showEventDropDown = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = currentSelectedEvent?.title ?: "لم يتم تحديد فعالية",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    DropdownMenu(
                        expanded = showEventDropDown,
                        onDismissRequest = { showEventDropDown = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        events.forEach { ev ->
                            DropdownMenuItem(
                                text = { Text(ev.title, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth()) },
                                onClick = {
                                    viewModel.selectedEventIdForAttendance.value = ev.id
                                    showEventDropDown = false
                                }
                            )
                        }
                    }
                }
            }
        }

        if (!isManualMode) {
            // ================== BIOMETRIC FACE SCANNER MODE ==================
            FaceCaptureCamera(
                title = "أظهر وجهك أمام كاميرا فحص الحضور للتحقق البيومتري أوفلاين:",
                onImageCaptured = {},
                onBitmapProcessed = { liveBitmap ->
                    viewModel.scanFaceForAttendance(liveBitmap)
                }
            )

            // Scan Feedback status Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        scanMatchResult == null -> MaterialTheme.colorScheme.surface
                        scanMatchResult?.first == true -> BiometricGreenTertiary.copy(alpha = 0.15f)
                        else -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f)
                    }
                ),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = uiStatusMsg,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = when {
                            scanMatchResult == null -> MaterialTheme.colorScheme.onSurface
                            scanMatchResult?.first == true -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.error
                        },
                        textAlign = TextAlign.Center
                    )

                    if (scanMatchResult != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "الاسم المطابق: ${scanMatchResult?.second}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "نسبة المطابقة: ${"%.1f".format(scannedConfidence * 100)}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.resetScannerState() },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("إعادة الفحص ومسح الوجه التالي")
                        }
                    }
                }
            }
        } else {
            // ================== MANUAL CHECK-IN MODE ==================
            var manualSubTab by remember { mutableStateOf("فردي") } // "فردي" or "جماعي"
            
            // Dynamic department list from all available members
            val departments = remember(members) {
                listOf("الكل") + members.map { it.specialization }.distinct().filter { it.isNotBlank() }
            }
            var selectedDepartmentFilter by remember { mutableStateOf("الكل") }
            var showDeptDropDown by remember { mutableStateOf(false) }

            // Filtered members list
            val filteredMembers = remember(members, selectedDepartmentFilter, searchQuery) {
                members.filter { m ->
                    val matchesDept = selectedDepartmentFilter == "الكل" || m.specialization == selectedDepartmentFilter
                    val matchesSearch = searchQuery.isBlank() || m.fullName.contains(searchQuery, ignoreCase = true)
                    matchesDept && matchesSearch
                }
            }

            // Tabs for Single/Bulk Mode
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Button(
                    onClick = { manualSubTab = "جماعي" },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (manualSubTab == "جماعي") MaterialTheme.colorScheme.primary else Color.Transparent,
                        contentColor = if (manualSubTab == "جماعي") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    Icon(Icons.Default.List, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("تسجيل جماعي دفعة واحدة", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { manualSubTab = "فردي" },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (manualSubTab == "فردي") MaterialTheme.colorScheme.primary else Color.Transparent,
                        contentColor = if (manualSubTab == "فردي") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("تسجيل فردي مخصص", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Department Filtering Selector card (Solves displaying departments)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "تصنيف وعرض حسب القسم الهندسي:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { showDeptDropDown = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = if (selectedDepartmentFilter == "الكل") "جميع الأقسام الهندسية" else "قسم: $selectedDepartmentFilter",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        DropdownMenu(
                            expanded = showDeptDropDown,
                            onDismissRequest = { showDeptDropDown = false },
                            modifier = Modifier.fillMaxWidth(0.9f)
                        ) {
                            departments.forEach { dept ->
                                DropdownMenuItem(
                                    text = { 
                                        Text(
                                            text = if (dept == "الكل") "عرض الكل (جميع الأقسام)" else dept, 
                                            textAlign = TextAlign.Right, 
                                            modifier = Modifier.fillMaxWidth()
                                        ) 
                                    },
                                    onClick = {
                                        selectedDepartmentFilter = dept
                                        showDeptDropDown = false
                                        // Reset selections
                                        viewModel.selectedMemberIdForManual.value = null
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Search TextField for both tabs
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("ابحث عن اسم المهندس هنا...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                }
            )

            if (manualSubTab == "فردي") {
                // ================== SINGLE MANUAL CHECK-IN ==================
                val currentRole by viewModel.manualAttendanceRole.collectAsStateWithLifecycle()
                val currentProof by viewModel.manualProofDetails.collectAsStateWithLifecycle()

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "اختر المهندس لتسجيل حضوره يدوياً:",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // Filtered members Dropdown Spinner
                        Box(modifier = Modifier.fillMaxWidth()) {
                            val activeMember = members.find { it.id == selectedManualMemberId }
                            
                            OutlinedButton(
                                onClick = { showMemberDropDown = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = activeMember?.fullName ?: "اضغط لاختيار مهندس من القائمة المصفاة",
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            DropdownMenu(
                                expanded = showMemberDropDown,
                                onDismissRequest = { showMemberDropDown = false },
                                modifier = Modifier.fillMaxWidth(0.9f)
                            ) {
                                if (filteredMembers.isEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text("لا يوجد نتائج مطابقة للقسم المختار", textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth()) },
                                        onClick = { showMemberDropDown = false }
                                    )
                                } else {
                                    filteredMembers.forEachIndexed { idx, member ->
                                        DropdownMenuItem(
                                            text = { 
                                                Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
                                                    Text("${idx + 1}# - ${member.fullName}", fontWeight = FontWeight.Bold)
                                                    Text("التخصص (القسم): ${member.specialization} - دفعة ${member.graduationYear}", fontSize = 11.sp, color = Color.Gray)
                                                }
                                            },
                                            onClick = {
                                                viewModel.selectedMemberIdForManual.value = member.id
                                                showMemberDropDown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Display details of currently selected member
                        val selectedMember = members.find { it.id == selectedManualMemberId }
                        if (selectedMember != null) {
                            Spacer(modifier = Modifier.height(14.dp))
                            
                            val isEnrolledBiometric = selectedMember.profilePicturesPathList.isNotBlank()
                            
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isEnrolledBiometric) BiometricGreenTertiary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.08f)
                                ),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, if (isEnrolledBiometric) BiometricGreenTertiary.copy(alpha = 0.3f) else MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text(
                                        text = "بيانات المهندس المحدد:",
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontSize = 12.sp
                                    )
                                    Text("الاسم: ${selectedMember.fullName}", fontWeight = FontWeight.Bold)
                                    Text("التخصص (القسم): ${selectedMember.specialization} | التخرج: ${selectedMember.graduationYear}", fontSize = 12.sp)
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    // Biometric template registration status representation
                                    if (isEnrolledBiometric) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Spacer(modifier = Modifier.weight(1f))
                                            Text("الحساب موثق بيومترياً (يملك نموذج بصمة داتابيز)", color = BiometricGreenTertiary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            Icon(Icons.Default.Verified, contentDescription = null, tint = BiometricGreenTertiary, modifier = Modifier.size(16.dp))
                                        }
                                    } else {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Spacer(modifier = Modifier.weight(1f))
                                            Text("تنبيه: لا يوجد بصمة وجه مسجلة لهذا المهندس", color = MaterialTheme.colorScheme.error, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                        }
                                        Text(
                                            "مطلوب توثيق: يرجى التقاط هوية أو صورة حالية لإثبات الحضور والمطابقة!",
                                            color = MaterialTheme.colorScheme.error,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Black,
                                            textAlign = TextAlign.Right,
                                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                        )
                                    }
                                }
                            }

                            // ---------------- ROLE PICKER & CHIPS ----------------
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("حدد دور أو وظيفة الحضور الحالية لهذا المهندس:", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            OutlinedTextField(
                                value = currentRole,
                                onValueChange = { viewModel.manualAttendanceRole.value = it },
                                label = { Text("دور الحاضر (مثال: منظم، حاضر، متحدث)") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf("حاضر", "منظم الفعالية", "محاضر", "ضيف شرف").forEach { r ->
                                    val isSel = currentRole == r
                                    AssistChip(
                                        onClick = { viewModel.manualAttendanceRole.value = r },
                                        label = { Text(r, fontSize = 10.sp) },
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = if (isSel) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                                        )
                                    )
                                }
                            }

                            // ---------------- PROOF DETAILS ----------------
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("أثبات الحضور والمستمسك المعتمد (دليل إضافي):", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            OutlinedTextField(
                                value = currentProof,
                                onValueChange = { viewModel.manualProofDetails.value = it },
                                label = { Text("تفاصيل الإثبات (مثال: توقيع يدوي، كارت الهوية رقم 123)") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf("توقيع كشف حضور", "هوية النقابة", "معاينة بصرية", "هوية رسمية ثانية").forEach { pr ->
                                    val isSel = currentProof == pr
                                    AssistChip(
                                        onClick = { viewModel.manualProofDetails.value = pr },
                                        label = { Text(pr, fontSize = 10.sp) },
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = if (isSel) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                                        )
                                    )
                                }
                            }

                            // Camera verification snapshot
                            Spacer(modifier = Modifier.height(14.dp))
                            if (manualPhotoPath.isNullOrEmpty()) {
                                FaceCaptureCamera(
                                    title = "التقط صورة لإثبات وتوثيق الحضور اليدوي الفوري (اختياري/دليل يدوي):",
                                    onImageCaptured = { fileUri ->
                                        viewModel.addCapturedImageForManualVerification(fileUri)
                                    }
                                )
                            } else {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = BiometricGreenTertiary.copy(alpha = 0.15f)),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, BiometricGreenTertiary)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BiometricGreenTertiary, modifier = Modifier.size(28.dp))
                                        Spacer(modifier = Modifier.weight(1f))
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("تم التقاط صورة إثبات الحضور", fontWeight = FontWeight.Bold)
                                            Text("تم حفظ الصورة ومزامنتها محلياً.", fontSize = 11.sp, color = Color.Gray)
                                        }
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                
                                OutlinedButton(
                                    onClick = { viewModel.manualCapturedPhotoPath.value = null },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("إعادة التقاط صورة التوثيق", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }

                // High visibility banner alert specifically for "مطلوب توثيق"
                if (manualStatusMsg == "مطلوب توثيق") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.error)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "مطلوب توثيق",
                                fontWeight = FontWeight.Black,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "تنبيه هام جداً: المهندس المختار لا يملك نموذج بصمة داتابيز مسجل. يجب عليك لزاماً التقاط صورة فورية بكاميرا هاتفك أو ملء تفاصيل الإثبات اليدوي وبدقة لإتمام التوثيق!",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else if (manualStatusMsg.isNotEmpty() && manualStatusMsg != "بانتظار تسجيل الحضور يدوي...") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Text(
                            text = manualStatusMsg,
                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        viewModel.recordManualAttendance {
                            Toast.makeText(context, "تم تسجيل الحضور الفردي بنجاح!", Toast.LENGTH_LONG).show()
                        }
                    },
                    enabled = selectedManualMemberId != null,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Send, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تأكيد تسجيل إثبات الحضور الفردي", fontWeight = FontWeight.Black)
                }

            } else {
                // ================== BULK/GROUP CHECK-IN (تحديد واضافة حضور جماعي) ==================
                val selectedBulkIds by viewModel.selectedBulkMemberIds.collectAsStateWithLifecycle()
                val bulkRole by viewModel.bulkAttendanceRole.collectAsStateWithLifecycle()
                val bulkProof by viewModel.bulkProofDetails.collectAsStateWithLifecycle()

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val allFilteredIds = filteredMembers.map { it.id }.toSet()
                            val isAllSelected = allFilteredIds.isNotEmpty() && selectedBulkIds.containsAll(allFilteredIds)

                            IconButton(
                                onClick = {
                                    if (isAllSelected) {
                                        viewModel.selectedBulkMemberIds.value = selectedBulkIds - allFilteredIds
                                    } else {
                                        viewModel.selectedBulkMemberIds.value = selectedBulkIds + allFilteredIds
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (isAllSelected) Icons.Default.CheckCircle else Icons.Default.Check,
                                    contentDescription = "Select All",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = if (isAllSelected) "إلغاء تحديد الكل" else "تحديد المصفى كلياً",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Left
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "تسجيل حضور جماعي ومطابقة:",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleSmall
                            )
                        }

                        Text(
                            text = "المهندسين المحددين حالياً: ${selectedBulkIds.size} من أصل ${filteredMembers.size}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        // Scrollable List container for members selection with series sequentially numbers!
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 280.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        ) {
                            if (filteredMembers.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxSize().padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("لا يوجد مهندسين للمطابقة مع التصفية والبحث الحالي.", fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize().padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    itemsIndexed(filteredMembers) { index, member ->
                                        val isChecked = selectedBulkIds.contains(member.id)
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    if (isChecked) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else Color.Transparent,
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .clickable {
                                                    viewModel.selectedBulkMemberIds.value = if (isChecked) {
                                                        selectedBulkIds - member.id
                                                    } else {
                                                        selectedBulkIds + member.id
                                                    }
                                                }
                                                .padding(6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Checkbox(
                                                checked = isChecked,
                                                onCheckedChange = { checked ->
                                                    viewModel.selectedBulkMemberIds.value = if (checked == true) {
                                                        selectedBulkIds + member.id
                                                    } else {
                                                        selectedBulkIds - member.id
                                                    }
                                                }
                                            )
                                            
                                            Column(horizontalAlignment = Alignment.End) {
                                                // Serial sequential tracking number (الترتيب بالتسلسل)
                                                Text(
                                                    text = "${index + 1}# - ${member.fullName}",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    textAlign = TextAlign.Right
                                                )
                                                Text(
                                                    text = "القسم: ${member.specialization} | دفعة: ${member.graduationYear}",
                                                    fontSize = 11.sp,
                                                    color = Color.Gray,
                                                    textAlign = TextAlign.Right
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // ---------------- BULK ROLE PICKER ----------------
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("وظيفة أو دور الحضور لهذه المجموعة:", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        OutlinedTextField(
                            value = bulkRole,
                            onValueChange = { viewModel.bulkAttendanceRole.value = it },
                            label = { Text("مثال: منظم، حاضرين، وفد زائر") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("حاضر", "منظم الفعالية", "محاضر", "وفد نقابي").forEach { r ->
                                val isSel = bulkRole == r
                                AssistChip(
                                    onClick = { viewModel.bulkAttendanceRole.value = r },
                                    label = { Text(r, fontSize = 10.sp) },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = if (isSel) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                                    )
                                )
                            }
                        }

                        // ---------------- BULK PROOF DETAILS ----------------
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("إثبات الحضور للمجموعة (دليل يدوي بدون بصمة):", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        OutlinedTextField(
                            value = bulkProof,
                            onValueChange = { viewModel.bulkProofDetails.value = it },
                            label = { Text("مثال: توقيع كشف جماعي، كارت عضوية في الاجتماع") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("توقيع جماعي", "معاينة بصرية", "هويات نقابية").forEach { pr ->
                                val isSel = bulkProof == pr
                                AssistChip(
                                    onClick = { viewModel.bulkProofDetails.value = pr },
                                    label = { Text(pr, fontSize = 10.sp) },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = if (isSel) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                                    )
                                )
                            }
                        }
                    }
                }

                if (manualStatusMsg.isNotEmpty() && manualStatusMsg != "بانتظار تسجيل الحضور يدوي...") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Text(
                            text = manualStatusMsg,
                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        viewModel.recordBulkAttendance {
                            Toast.makeText(context, "تم تسجيل الحضور الجماعي للمهندسين بنجاح!", Toast.LENGTH_LONG).show()
                        }
                    },
                    enabled = selectedBulkIds.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.List, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تسجيل حضور المجموعة جماعياً (${selectedBulkIds.size} مهندساً)", fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
fun ModeratorDashboardScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val sheetsUrl by viewModel.googleSheetUrl.collectAsStateWithLifecycle()
    val systemLogs by viewModel.logs.collectAsStateWithLifecycle()
    val isEncryptionOn by viewModel.isEncryptionEnabled.collectAsStateWithLifecycle()
    
    // Sheets syncing progress flow variables
    val isSyncingState by viewModel.syncService.isSyncing.collectAsStateWithLifecycle()
    val syncProgressRate by viewModel.syncService.syncProgress.collectAsStateWithLifecycle()
    val syncServerMessage by viewModel.syncService.syncMessage.collectAsStateWithLifecycle()

    val dbFileImportLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel.restoreDatabaseFile(context, uri) { success ->
                if (success) {
                    Toast.makeText(context, "تم استيراد قاعدة البيانات بنجاح! سيتم إعادة تشغيل التطبيق لتطبيق التغييرات.", Toast.LENGTH_LONG).show()
                    try {
                        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
                        intent?.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP or android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        context.startActivity(intent)
                        (context as? android.app.Activity)?.finish()
                    } catch (e: Exception) {}
                } else {
                    Toast.makeText(context, "فشل استيراد قاعدة البيانات. يرجى التأكد من اختيار ملف قاعدة بيانات صحيح.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.End
    ) {
        Text(
            text = "لوحة تحكم المشرف والمزامنة الذكية",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Sheet Webhook settings Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "مزامنة Google Sheets الذكية",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "أدرج رابط سيرفس الويب المطور لـ Google Sheet Apps Script لمزامنة بيانات المهندسين كلياً أوتوماتيكياً والحفظ الاحتياطي المؤمن:",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Right
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = sheetsUrl,
                    onValueChange = { viewModel.updateGoogleSheetUrl(it) },
                    label = { Text("رابط مزامنة Google Apps Script Web App") },
                    placeholder = { Text("https://script.google.com/macros/s/.../exec") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Upload Progress Bar
                if (isSyncingState) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        LinearProgressIndicator(
                            progress = { syncProgressRate },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = SyndicateAmberSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = syncServerMessage,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = SyndicateAmberSecondary
                        )
                    }
                }

                Button(
                    onClick = { viewModel.triggerSheetsSync() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isSyncingState,
                    colors = ButtonDefaults.buttonColors(containerColor = SyndicateAmberSecondary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.CloudUpload, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("رفع ومزامنة سجلات الحضور الآن", fontWeight = FontWeight.Bold, color = Color.Black)
                }
            }
        }

        // Encryption parameters settings card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Switch(
                    checked = isEncryptionOn,
                    onCheckedChange = { viewModel.isEncryptionEnabled.value = it }
                )
                Spacer(modifier = Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text("التشفير التام للبيانات البيومترية", fontWeight = FontWeight.Bold)
                    Text("حماية AES-256 للملفات على الذاكرة المحلية.", fontSize = 11.sp, color = Color.Gray)
                }
            }
        }

        // System Diagnostic logs panel
        Text(
            text = "مراقبة التشخيص والأخطاء الذاتية (${systemLogs.size} سجلات)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            if (systemLogs.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("لا توجد سجلات تشخيصية حالياً.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(systemLogs) { log ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    when (log.type) {
                                        "ERROR" -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)
                                        "SYNC" -> SyndicateAmberSecondary.copy(alpha = 0.15f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                    },
                                    RoundedCornerShape(6.dp)
                                )
                                .padding(8.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(log.timestamp)),
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = "[${log.type}] ${log.message}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = when (log.type) {
                                        "ERROR" -> MaterialTheme.colorScheme.error
                                        "SYNC" -> SyndicateAmberSecondary
                                        else -> MaterialTheme.colorScheme.primary
                                    }
                                )
                            }
                            if (log.details.isNotEmpty()) {
                                Text(
                                    text = log.details,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }

        // Local SQLite Database Export / Share Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.End
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "ملف قاعدة بيانات البرنامج الأساسية أوفلاين (.db)",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "قم بتصدير ومشاركة النسخة الاحتياطية الرسمية من قاعدة بيانات التطبيق المحلية SQLite لتخزينها أو مشاركتها مع أجهزة أخرى.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    textAlign = TextAlign.Right
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.shareDatabaseFile(context) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("مشاركة وتنزيل ملف قاعدة البيانات الـ SQLite", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { dbFileImportLauncher.launch("*/*") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.CloudUpload, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("رفع واستيراد ملف قاعدة البيانات الـ SQLite", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Administrative Wipers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    viewModel.clearLogs()
                    Toast.makeText(context, "تم مسح سجلات المراقبة.", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("مسح سجلات التشخيص", color = MaterialTheme.colorScheme.onErrorContainer)
            }

            Button(
                onClick = {
                    viewModel.clearDatabaseFull()
                    Toast.makeText(context, "تم تهيئة قاعدة البيانات المحلية أوفلاين كلياً.", Toast.LENGTH_SHORT).show()
                    viewModel.navigateTo(AppScreen.HOME)
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("تهيئة النظام كاملاً ديلت", color = Color.White)
            }
        }
    }
}
