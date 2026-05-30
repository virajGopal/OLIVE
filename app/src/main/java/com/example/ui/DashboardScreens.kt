package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import kotlinx.coroutines.delay
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.*
import java.text.SimpleDateFormat
import java.util.*

// --- 1. LOGIN SCREEN WITH REVOLUTIONARY STUDENT/TEACHER DOUBLE UI PORTAL AND THEMES ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: SmartClassViewModel,
    accentColor: Color
) {
    var selectedRole by remember { mutableStateOf("Teacher") } // "Teacher" or "Student"
    
    // Pin or identity text inputs
    var loginName by remember { mutableStateOf("") }
    var passwordPin by remember { mutableStateOf("") }
    var rollNumber by remember { mutableStateOf("") }

    // Synchronize default pre-fills when toggled for speed prototyping
    LaunchedEffect(selectedRole) {
        if (selectedRole == "Teacher") {
            loginName = "Dr. Robert Vance"
            passwordPin = "admin123"
        } else {
            loginName = "Sophia Chen"
            rollNumber = "CS-2026-019"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // App Branding Icon Symbol
            coil.compose.AsyncImage(
                model = com.example.R.drawable.olive_logo_1780153923758,
                contentDescription = "App Logo",
                contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(2.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "SMARTCLASS ANALYZER",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
            Text(
                text = "Next-Gen Computer Vision & Academic Collaboration",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ROLE SWITCHING CARDS (Student Portal or Teacher Admin Desk)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Teacher Selection
                Card(
                    modifier = Modifier
                        .testTag("role_teacher_btn")
                        .weight(1f)
                        .clickable { selectedRole = "Teacher" },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedRole == "Teacher") accentColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                    ),
                    border = BorderStroke(
                        width = if (selectedRole == "Teacher") 2.dp else 1.dp,
                        color = if (selectedRole == "Teacher") accentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = "Teacher",
                            tint = if (selectedRole == "Teacher") accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Teacher Console",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedRole == "Teacher") accentColor else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Student Selection
                Card(
                    modifier = Modifier
                        .testTag("role_student_btn")
                        .weight(1f)
                        .clickable { selectedRole = "Student" },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedRole == "Student") accentColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                    ),
                    border = BorderStroke(
                        width = if (selectedRole == "Student") 2.dp else 1.dp,
                        color = if (selectedRole == "Student") accentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Student",
                            tint = if (selectedRole == "Student") accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Student Portal",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedRole == "Student") accentColor else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // DYNAMIC INPUT FIELDS
            Card(
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f), RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (selectedRole == "Teacher") "FACULTY VERIFICATION" else "STUDENT CREDENTIAL CHECK",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )

                    // User Name Field
                    OutlinedTextField(
                        value = loginName,
                        onValueChange = { loginName = it },
                        label = { Text("Name") },
                        modifier = Modifier
                            .testTag("login_name_input")
                            .fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.AccountCircle, contentDescription = null) },
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (selectedRole == "Teacher") {
                        // Password/Pin security Field
                        OutlinedTextField(
                            value = passwordPin,
                            onValueChange = { passwordPin = it },
                            label = { Text("Access Security Pin") },
                            modifier = Modifier
                                .testTag("login_pin_input")
                                .fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.VpnKey, contentDescription = null) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            shape = RoundedCornerShape(12.dp)
                        )
                    } else {
                        // Student Roll Number Identification Field
                        OutlinedTextField(
                            value = rollNumber,
                            onValueChange = { rollNumber = it },
                            label = { Text("Official Roll Number") },
                            placeholder = { Text("E.g., CS-2026-019") },
                            modifier = Modifier
                                .testTag("login_roll_input")
                                .fillMaxWidth(),
                            leadingIcon = { Icon(Icons.Default.AssignmentInd, contentDescription = null) },
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // THEME PRE-SELECTOR INTEGRATION IN LOGIN PEG
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Portal Visual Mode",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                onClick = { if (viewModel.isBlackTheme) viewModel.toggleTheme() },
                                selected = !viewModel.isBlackTheme,
                                label = { Text("Light") }
                            )
                            FilterChip(
                                onClick = { if (!viewModel.isBlackTheme) viewModel.toggleTheme() },
                                selected = viewModel.isBlackTheme,
                                label = { Text("Black Pure") }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // CONFIRMED LOGIN EVENT BUTTON
                    Button(
                        onClick = {
                            viewModel.login(
                                role = selectedRole,
                                userName = loginName.ifEmpty { if (selectedRole == "Teacher") "Dr. Robert Vance" else "Sophia Chen" },
                                rollNumber = rollNumber
                            )
                        },
                        modifier = Modifier
                            .testTag("submit_login_btn")
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentColor,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = if (selectedRole == "Teacher") Icons.Default.AdminPanelSettings else Icons.Default.Login,
                            contentDescription = "Submit"
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AUTHORIZE & ENTER PORTAL",
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }
    }
}


// --- 2. DYNAMIC DASHBOARD OVERVIEW SCREEN WITH INTELLIGENT AGENDA & CALENDAR ---
@Composable
fun DashboardOverviewScreen(
    viewModel: SmartClassViewModel,
    modifier: Modifier = Modifier,
    accentColor: Color
) {
    val schedules by viewModel.schedules.collectAsState()
    val submissions by viewModel.submissions.collectAsState()
    
    // Select notices to highlight assignments
    val allSchedules = schedules
    
    // Quick Mapping of Events by dates:
    val eventsByDate = remember(allSchedules) {
        allSchedules.groupBy { it.date }.mapValues { it.value.size }
    }

    // Filter schedules for highlighted calendar date
    val activeSchedules = remember(allSchedules, viewModel.selectedDate) {
        allSchedules.filter { it.date == viewModel.selectedDate }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and Dynamic Status Chip Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Welcome back,",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = viewModel.currentUserName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor
                )
            }
            // Active Portal Mode tag
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (viewModel.currentUserRole == "Teacher") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Text(
                    text = viewModel.currentUserRole.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    color = if (viewModel.currentUserRole == "Teacher") MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        // Live CV scan screen container
        CVScannerDisplay(
            sceneName = viewModel.selectedSceneName,
            isScanning = viewModel.isScanning,
            onStartScan = { bytes -> 
                // Toggle classroom scan
                viewModel.runClassroomScan(viewModel.selectedSceneName, simulated = false, imageBytes = bytes)
            },
            accentColor = accentColor
        )

        // Render CV Scanner statistics outputs in high-contrast analytics dashboard
        viewModel.scanResult?.let { result ->
            Card(
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "CV ENGINE METRICS: ${viewModel.selectedSceneName.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accentColor
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Attendance Counter Metric
                        ScoreCircleIndicator(valueStr = "${result.attendanceCount}", title = "ATTENDANCE", color = accentColor)
                        // Engagement score metrics
                        ScoreCircleIndicator(valueStr = "${result.engagementLevel}%", title = "ENGAGEMENT", color = MaterialTheme.colorScheme.secondary)
                        // Attention index metrics
                        ScoreCircleIndicator(valueStr = "${result.focusIndex}%", title = "FOCUS", color = MaterialTheme.colorScheme.primary)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "ATMOSPHERE: ${result.dominantEmotion}",
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    
                    result.highlights.take(3).forEach { highlight ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = accentColor, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = highlight, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Calendar component displaying week nodes
        InteractiveCalendar(
            selectedDateStr = viewModel.selectedDate,
            onDateSelected = { viewModel.selectedDate = it },
            eventsByDate = eventsByDate,
            accentColor = accentColor
        )

        // Class schedules on highlighted date list
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Agenda on ${viewModel.selectedDate}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (viewModel.currentUserRole == "Teacher") {
                    var showAddScheduleModal by remember { mutableStateOf(false) }
                    Text(
                        text = "+ Add Task",
                        color = accentColor,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .testTag("add_schedule_click")
                            .clickable { showAddScheduleModal = true }
                    )

                    if (showAddScheduleModal) {
                        AddScheduleDialog(
                            selectedDate = viewModel.selectedDate,
                            onScheduleAdded = { subject, topic, start, end, type, room ->
                                viewModel.addClassSchedule(subject, topic, viewModel.selectedDate, start, end, type, room)
                                showAddScheduleModal = false
                            },
                            onDismissRequest = { showAddScheduleModal = false },
                            accentColor = accentColor
                        )
                    }
                }
            }

            if (activeSchedules.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No scheduled classes or deadlines for this date.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                activeSchedules.forEach { schedule ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = when(schedule.type) {
                                "Assignment Deadline" -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)
                                "Exam" -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.2f)
                                else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                            }
                        ),
                        border = BorderStroke(
                            width = 1.dp,
                            color = when(schedule.type) {
                                "Assignment Deadline" -> Color.Red.copy(alpha = 0.5f)
                                "Exam" -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
                                else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = schedule.type.uppercase(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when(schedule.type) {
                                        "Assignment Deadline" -> Color.Red
                                        "Exam" -> MaterialTheme.colorScheme.tertiary
                                        else -> accentColor
                                    }
                                )
                                Text(
                                    text = schedule.subject,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Topic: ${schedule.topic}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Instructor: ${schedule.teacherName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = schedule.startTime,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = schedule.endTime,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Box(
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text(text = schedule.roomNo, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ScoreCircleIndicator(
    valueStr: String,
    title: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(90.dp)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.1f))
                .border(2.dp, color, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = valueStr,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = color
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}


// --- 3. STUDENT PROFILE FEEDING AND EDITING SCREEN ---
@Composable
fun StudentProfileScreen(
    viewModel: SmartClassViewModel,
    modifier: Modifier = Modifier,
    accentColor: Color
) {
    val students by viewModel.students.collectAsState()
    
    var showEditStudentModal by remember { mutableStateOf(false) }
    var selectedStudentForEdit by remember { mutableStateOf<Student?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Student Analytics Ledger",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Total Registered: ${students.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                if (viewModel.currentUserRole == "Teacher") {
                    Button(
                        onClick = {
                            selectedStudentForEdit = null // Represents new enrollment
                            showEditStudentModal = true
                        },
                        modifier = Modifier.testTag("add_student_fab"),
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.Black)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Student")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Fed Student", fontWeight = FontWeight.Bold)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(students) { student ->
                    Card(
                        modifier = Modifier
                            .testTag("student_card_${student.rollNumber}")
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .clickable {
                                if (viewModel.currentUserRole == "Teacher") {
                                    selectedStudentForEdit = student
                                    showEditStudentModal = true
                                }
                            },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Avatar Icon circle
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Color(student.avatarColor)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = student.name.firstOrNull()?.uppercase() ?: "S",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = Color.White
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = student.name,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = student.rollNumber,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (student.notes.trim().isNotEmpty()) {
                                    Text(
                                        text = student.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Micro Metric Gauges on Profile
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${student.engagementScore.toInt()}% CV",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (student.engagementScore >= 80f) accentColor else Color.Gray
                                )
                                Text(
                                    text = "${student.attendancePercent.toInt()}% ATT",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Add/Edit student profiles modal
        if (showEditStudentModal) {
            EditStudentDialog(
                student = selectedStudentForEdit,
                onDismissRequest = { showEditStudentModal = false },
                onStudentSaved = { s ->
                    viewModel.addOrUpdateStudent(s)
                    showEditStudentModal = false
                },
                onStudentDeleted = { s ->
                    viewModel.deleteStudent(s)
                    showEditStudentModal = false
                },
                accentColor = accentColor
            )
        }
    }
}


// --- 4. VIRTUAL NOTICE BOARD & DIGITAL FILE SHARING BASE ---
@Composable
fun NoticeBoardScreen(
    viewModel: SmartClassViewModel,
    modifier: Modifier = Modifier,
    accentColor: Color
) {
    val notices by viewModel.notices.collectAsState()
    var showNoticeBuilder by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Virtual Notice Bulletin",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Broadcasting global alerts & classroom resources file shares",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (viewModel.currentUserRole == "Teacher") {
                    IconButton(
                        onClick = { showNoticeBuilder = true },
                        modifier = Modifier
                            .testTag("open_notice_builder_btn")
                            .background(accentColor, CircleShape)
                    ) {
                        Icon(imageVector = Icons.Default.Campaign, contentDescription = "Add alert", tint = Color.Black)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(notices) { notice ->
                    val isCritical = notice.isImportant
                    Card(
                        modifier = Modifier
                            .testTag("notice_card_${notice.id}")
                            .fillMaxWidth(),
                        border = if (isCritical) BorderStroke(1.5.dp, Color.Red) else null,
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCritical) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isCritical) {
                                        Box(
                                            modifier = Modifier
                                                .padding(end = 6.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color.Red)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(text = "CRITICAL", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Text(
                                        text = notice.postedBy,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (notice.role == "Teacher") accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(notice.timestamp)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = notice.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = notice.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            // Renders shared files attachment downloads row
                            notice.attachedFileName?.let { fileName ->
                                Spacer(modifier = Modifier.height(12.dp))
                                var downloadingCompleted by remember { mutableStateOf(false) }
                                var isDownloading by remember { mutableStateOf(false) }

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            if (!downloadingCompleted && !isDownloading) {
                                                isDownloading = true
                                            }
                                        },
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                        .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.CloudDownload,
                                                contentDescription = "File Share",
                                                tint = accentColor
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column {
                                                Text(
                                                    text = fileName,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = notice.attachedFileSize ?: "Unknown Size",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }

                                        // Animated loading download triggers
                                        Box(modifier = Modifier.size(24.dp)) {
                                            if (isDownloading) {
                                                CircularProgressIndicator(strokeWidth = 2.dp, color = accentColor)
                                                
                                                // Launch Simulated Progress Download
                                                LaunchedEffect(Unit) {
                                                    delay(1600)
                                                    isDownloading = false
                                                    downloadingCompleted = true
                                                    viewModel.addInAppNotification(
                                                        title = "Download finished",
                                                        message = "File '$fileName' saved to local device download folder.",
                                                        type = "info"
                                                    )
                                                }
                                            } else if (downloadingCompleted) {
                                                Icon(imageVector = Icons.Default.Check, contentDescription = "Done", tint = Color.Green)
                                            } else {
                                                Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Arrow")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showNoticeBuilder) {
            AddNoticeDialog(
                onDismissRequest = { showNoticeBuilder = false },
                onNoticePosted = { title, content, isImp, file, size ->
                    viewModel.postNotice(title, content, isImp, file, size)
                    showNoticeBuilder = false
                },
                accentColor = accentColor
            )
        }
    }
}


// --- 5. CHAT PLATFORM COMPONENT FOR STUDENTS AND FACULTY ---
@Composable
fun ChatPlatformScreen(
    viewModel: SmartClassViewModel,
    modifier: Modifier = Modifier,
    accentColor: Color
) {
    val messages by viewModel.messages.collectAsState()
    var inputMessageText by remember { mutableStateOf("") }
    
    // Choose simulation file attachments
    var selectedAttachedFile by remember { mutableStateOf<String?>(null) }
    var selectedAttachedType by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "#general-classroom",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Live collaborative channel for chats",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(imageVector = Icons.Default.Forum, contentDescription = "Chat icon", tint = accentColor)
        }

        // Messages timeline
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { msg ->
                val isSelf = msg.senderName == viewModel.currentUserName
                val colorPrimary = if (msg.senderRole == "Teacher") accentColor else MaterialTheme.colorScheme.primary
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isSelf) Arrangement.End else Arrangement.Start
                ) {
                    Card(
                        modifier = Modifier
                            .testTag("chat_bubble_${msg.id}")
                            .widthIn(max = 300.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelf) colorPrimary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(width = 1.dp, color = if (isSelf) colorPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = msg.senderName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colorPrimary
                                )
                                Box(
                                    modifier = Modifier
                                        .padding(start = 6.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(colorPrimary.copy(alpha = 0.12f))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = msg.senderRole.uppercase(),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colorPrimary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            // Attachment indicators in bubbles
                            msg.attachmentName?.let { filename ->
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Attachment,
                                            contentDescription = "Attachment",
                                            tint = colorPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = filename, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active attachments row picker simulation
        selectedAttachedFile?.let { filename ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Attachment, contentDescription = "Clip", tint = accentColor)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = filename, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = { 
                    selectedAttachedFile = null 
                    selectedAttachedType = null
                }) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Clear", tint = Color.Red)
                }
            }
        }

        // Bottom compose chat drawer keyboard input
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Attachment option simulations
            IconButton(
                onClick = {
                    // Pick random homework file to attach
                    selectedAttachedFile = listOf("project_draft.pdf", "graph_outline.xlsx", "resnet_weights.h5").random()
                    selectedAttachedType = "pdf"
                    viewModel.addInAppNotification(
                        title = "Simulated File Chosen",
                        message = "File attachment pre-composed to message structure.",
                        type = "info"
                    )
                },
                modifier = Modifier.background(MaterialTheme.colorScheme.surface, CircleShape)
            ) {
                Icon(imageVector = Icons.Default.AttachFile, contentDescription = "Pick attachment")
            }

            OutlinedTextField(
                value = inputMessageText,
                onValueChange = { inputMessageText = it },
                placeholder = { Text("Write message here...") },
                modifier = Modifier
                    .testTag("chat_input_text")
                    .weight(1f),
                shape = RoundedCornerShape(24.dp)
            )

            IconButton(
                onClick = {
                    if (inputMessageText.isNotBlank() || selectedAttachedFile != null) {
                        viewModel.sendChatMessage(inputMessageText, selectedAttachedFile, selectedAttachedType)
                        inputMessageText = ""
                        selectedAttachedFile = null
                        selectedAttachedType = null
                    }
                },
                modifier = Modifier
                    .testTag("send_chat_btn")
                    .background(accentColor, CircleShape)
            ) {
                Icon(imageVector = Icons.AutoMirrored.Default.Send, contentDescription = "Send", tint = Color.Black)
            }
        }
    }
}


// --- 6. SANDBOX STORAGE Homework SANDBOX SUBMISSIONS ---
@Composable
fun HomeworkSandboxScreen(
    viewModel: SmartClassViewModel,
    modifier: Modifier = Modifier,
    accentColor: Color
) {
    val submissions by viewModel.submissions.collectAsState()
    var showHomeworkPicker by remember { mutableStateOf(false) }
    var selectedSubForGrading by remember { mutableStateOf<HomeworkSubmission?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Sandbox Homework Cloud",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Secure local cloud simulation folder for uploads and evaluations",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (viewModel.currentUserRole == "Student") {
                    Button(
                        onClick = { showHomeworkPicker = true },
                        modifier = Modifier.testTag("upload_homework_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.Black)
                    ) {
                        Icon(imageVector = Icons.Default.CloudUpload, contentDescription = "Upload")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Upload file", fontWeight = FontWeight.Bold)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(submissions) { sub ->
                    val isGraded = sub.gradingStatus == "Graded"
                    
                    Card(
                        modifier = Modifier
                            .testTag("submission_card_${sub.id}")
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .clickable {
                                if (viewModel.currentUserRole == "Teacher" && !isGraded) {
                                    selectedSubForGrading = sub
                                }
                            },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = sub.title,
                                        fontWeight = FontWeight.ExtraBold,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = "Author: ${sub.studentName} (${sub.studentRoll})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isGraded) Color(0xFF2E7D32).copy(alpha = 0.15f) else Color.Red.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (isGraded) "GRADED: ${sub.grade}" else "PENDING GRADE",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = if (isGraded) Color(0xFF2E7D32) else Color.Red
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = Icons.Default.InsertDriveFile, contentDescription = "File icon", tint = accentColor)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "${sub.fileName} (${sub.fileSize})", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            }

                            if (isGraded && sub.feedback != null) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, Color(0xFF2E7D32).copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = "Feedback: ${sub.feedback}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f)
                                    )
                                }
                            } else if (viewModel.currentUserRole == "Teacher") {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "👉 TAP CARD TO ASSESS AND ENTER GRADE",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = accentColor
                                )
                            }
                        }
                    }
                }
            }
        }

        // Student Choose Assignment Modal
        if (showHomeworkPicker) {
            UploadHomeworkDialog(
                onDismissRequest = { showHomeworkPicker = false },
                onUploadConfirmed = { title, file, size ->
                    viewModel.submitHomework(title, file, size)
                    showHomeworkPicker = false
                },
                accentColor = accentColor
            )
        }

        // Teacher grading assignment dialog modal
        selectedSubForGrading?.let { selected ->
            GradeDialog(
                submission = selected,
                onGradeSubmitted = { grade, feedback ->
                    viewModel.gradeHomework(selected.id, grade, feedback)
                    selectedSubForGrading = null
                },
                onDismissRequest = { selectedSubForGrading = null },
                accentColor = accentColor
            )
        }
    }
}


// --- 7. UTILITY MODALS & POP-UPS ---

@Composable
fun AddScheduleDialog(
    selectedDate: String,
    onScheduleAdded: (String, String, String, String, String, String) -> Unit,
    onDismissRequest: () -> Unit,
    accentColor: Color
) {
    var subject by remember { mutableStateOf("Computer Vision Seminar") }
    var topic by remember { mutableStateOf("Bounding Box Geometries") }
    var start by remember { mutableStateOf("03:00 PM") }
    var end by remember { mutableStateOf("04:30 PM") }
    var selectedType by remember { mutableStateOf("Regular Class") }
    var room by remember { mutableStateOf("Room 302") }

    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp).border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f), RoundedCornerShape(16.dp)), 
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Schedule New Event ($selectedDate)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject") },
                    modifier = Modifier.testTag("sched_subject_field").fillMaxWidth()
                )
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text("Topic Description") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = start,
                    onValueChange = { start = it },
                    label = { Text("Starts At") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = end,
                    onValueChange = { end = it },
                    label = { Text("Ends At") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    FilterChip(selectedType == "Regular Class", onClick = { selectedType = "Regular Class" }, label = { Text("Class") })
                    FilterChip(selectedType == "Assignment Deadline", onClick = { selectedType = "Assignment Deadline" }, label = { Text("Deadline") })
                    FilterChip(selectedType == "Exam", onClick = { selectedType = "Exam" }, label = { Text("Exam") })
                }
                
                Button(
                    onClick = { onScheduleAdded(subject, topic, start, end, selectedType, room) }, 
                    modifier = Modifier.testTag("confirm_sched_btn").fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.Black)
                ) {
                    Text("SAVE TO CALENDAR", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun EditStudentDialog(
    student: Student?, // Null represents dynamic registering
    onDismissRequest: () -> Unit,
    onStudentSaved: (Student) -> Unit,
    onStudentDeleted: (Student) -> Unit,
    accentColor: Color
) {
    var name by remember { mutableStateOf(student?.name ?: "") }
    var email by remember { mutableStateOf(student?.email ?: "") }
    var roll by remember { mutableStateOf(student?.rollNumber ?: "") }
    var notes by remember { mutableStateOf(student?.notes ?: "") }
    var attPct by remember { mutableStateOf(student?.attendancePercent?.toString() ?: "85") }
    var engScore by remember { mutableStateOf(student?.engagementScore?.toString() ?: "75") }

    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp).border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f), RoundedCornerShape(16.dp)), 
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (student == null) "Feed Student Record" else "Edit Student Profile",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.testTag("stud_name_field").fillMaxWidth()
                )
                OutlinedTextField(
                    value = roll,
                    onValueChange = { roll = it },
                    label = { Text("Official Roll Number") },
                    modifier = Modifier.testTag("stud_roll_field").fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Student Email Address") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = attPct,
                    onValueChange = { attPct = it },
                    label = { Text("Attendance Percent (0-100)") },
                    modifier = Modifier.testTag("stud_att_field").fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = engScore,
                    onValueChange = { engScore = it },
                    label = { Text("CV Baseline Engagement (0-100)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Feedback / Academic Notes") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (student != null) {
                        Button(
                            onClick = { onStudentDeleted(student) },
                            modifier = Modifier.weight(1.0f).testTag("delete_stud_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                        ) {
                            Text("DELETE", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = { 
                            onStudentSaved(
                                Student(
                                    id = student?.id ?: 0,
                                    name = name,
                                    rollNumber = roll,
                                    email = email,
                                    attendancePercent = attPct.toFloatOrNull() ?: 85f,
                                    engagementScore = engScore.toFloatOrNull() ?: 75f,
                                    notes = notes,
                                    avatarColor = student?.avatarColor ?: listOf(-0xff3334, -0xff00d4, -0x3f3d3d, -0xff5, -0xe0ff).random()
                                )
                            )
                        },
                        modifier = Modifier.weight(1.5f).testTag("save_student_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.Black)
                    ) {
                        Text("SAVE PROFILE", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun AddNoticeDialog(
    onDismissRequest: () -> Unit,
    onNoticePosted: (String, String, Boolean, String?, String?) -> Unit,
    accentColor: Color
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var isImportant by remember { mutableStateOf(false) }
    
    // Choose simulation file attachments
    var selectedFile by remember { mutableStateOf<String?>(null) }
    val sizeString = "1.5 MB"

    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp).border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f), RoundedCornerShape(16.dp)), 
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Broadcast Notice Board Bulletin", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Notice Title Heading") },
                    modifier = Modifier.testTag("notice_title_field").fillMaxWidth()
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Detailed Description Memo") },
                    modifier = Modifier.testTag("notice_desc_field").fillMaxWidth()
                )

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Checkbox(checked = isImportant, onCheckedChange = { isImportant = it })
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Mark as CRITICAL High Priority", fontWeight = FontWeight.Bold, color = Color.Red, fontSize = 12.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Attach Academic Document", style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = { selectedFile = listOf("midterm_rubrics_final.pdf", "lab_task_list_2.pdf", "syllabus_reading.docx").random() },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Text("Simulate Attach", style = MaterialTheme.typography.labelSmall)
                    }
                }

                selectedFile?.let {
                    Text(text = "Attached: $it ($sizeString)", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { onNoticePosted(title, content, isImportant, selectedFile, if (selectedFile != null) sizeString else null) },
                    modifier = Modifier.testTag("confirm_notice_btn").fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.Black)
                ) {
                    Text("POST TO BULLETIN BOARD", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun UploadHomeworkDialog(
    onDismissRequest: () -> Unit,
    onUploadConfirmed: (String, String, String) -> Unit,
    accentColor: Color
) {
    var title by remember { mutableStateOf("CNN Layer Configurations") }
    var selectedFile by remember { mutableStateOf("sophia_cnn_midterm.pdf") }

    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp).border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f), RoundedCornerShape(16.dp)), 
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Homework Submission Sandbox", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Select Assignment Topic") },
                    modifier = Modifier.testTag("hw_title_input").fillMaxWidth()
                )

                Card(modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f), RoundedCornerShape(12.dp)), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)), shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Attachment, contentDescription = "attachment", tint = accentColor)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "$selectedFile (1.8 MB)")
                    }
                }

                Button(
                    onClick = { onUploadConfirmed(title, selectedFile, "1.8 MB") },
                    modifier = Modifier.testTag("submit_hw_btn").fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = Color.Black)
                ) {
                    Text("UPLOAD SECURE SUBMISSION", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
