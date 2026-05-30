package com.example.ui

import com.example.data.HomeworkSubmission
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// --- 1. INTELLIGENT WEEKLY CALENDAR COMPONENT ---
@Composable
fun InteractiveCalendar(
    selectedDateStr: String,
    onDateSelected: (String) -> Unit,
    eventsByDate: Map<String, Int>, // YYYY-MM-DD -> Event Count
    accentColor: Color
) {
    val calendar = remember { Calendar.getInstance() }
    val sdf = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val dayFormat = remember { SimpleDateFormat("EEE", Locale.getDefault()) }
    val dateNumFormat = remember { SimpleDateFormat("dd", Locale.getDefault()) }
    val monthFormat = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()) }

    // Generate 14 days starting from today or 5 days ago to have some historic calendar contexts
    val calendarDays = remember {
        val days = mutableListOf<Date>()
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -4) // Go back 4 days
        for (i in 0..14) {
            days.add(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        days
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = monthFormat.format(calendar.time),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = "Calendar",
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Weekly Agenda",
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(calendarDays) { date ->
                val dateStr = sdf.format(date)
                val isSelected = dateStr == selectedDateStr
                val dayOfWeek = dayFormat.format(date)
                val dayNum = dateNumFormat.format(date)
                val hasAlerts = eventsByDate.getOrDefault(dateStr, 0) > 0

                val bgBrush = if (isSelected) {
                    Brush.linearGradient(
                        colors = listOf(accentColor, accentColor.copy(alpha = 0.8f))
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(Color.Transparent, Color.Transparent)
                    )
                }

                Box(
                    modifier = Modifier
                        .testTag("calendar_day_$dateStr")
                        .width(48.dp)
                        .height(72.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) accentColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .border(
                            width = 1.dp,
                            color = if (isSelected) accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onDateSelected(dateStr) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Text(
                            text = dayOfWeek.uppercase(Locale.getDefault()),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = dayNum,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface
                        )
                        
                        // Dots representing upcoming events
                        if (hasAlerts) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) Color.Black else accentColor)
                            )
                        } else {
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }
        }
    }
}


// --- 2. PREMIUM MOCK CLASSROOM CV SCANNER PANEL (THE HEAVY ARTWORK WORK) ---
@Composable
fun CVScannerDisplay(
    sceneName: String,
    isScanning: Boolean,
    onStartScan: () -> Unit,
    accentColor: Color
) {
    val infiniteTransition = rememberInfiniteTransition(label = "cv_scanner")
    
    // Pulsing laser sweep line
    val scannerSweepY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sweep_line"
    )

    // Animated ripple rings around bounding boxes
    val boxPulseScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Live CCTV Room Analyzer",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Source: $sceneName Feed",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(32.dp))
                    .background(if (isScanning) accentColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isScanning) accentColor else Color.Gray)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isScanning) "ANALYZING..." else "FEED LIVE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isScanning) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Visual Artboard Drawing of the classroom desks and students
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF07090C)) // Pure technical black layout
                .border(2.dp, if (isScanning) accentColor else Color.DarkGray, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // 1. Draw structured room grids / desks rows (Perspective geometry)
                val deskGridColor = Color.DarkGray.copy(alpha = 0.4f)
                val pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                
                // Perspective background lines converging to center high-back
                val originX = w / 2f
                val originY = -50f
                for (i in -4..4) {
                    drawLine(
                        color = deskGridColor,
                        start = Offset(originX, originY),
                        end = Offset(w / 2f + i * (w / 6f), h),
                        strokeWidth = 1.5f,
                        pathEffect = pathEffect
                    )
                }

                // Horizontal desk outlines
                val deskY = floatArrayOf(h * 0.4f, h * 0.65f, h * 0.88f)
                for (y in deskY) {
                    drawLine(
                        color = Color.Gray.copy(alpha = 0.6f),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 2f
                    )
                }

                // 2. Render student meshes/symbols sitting in desks
                val studentCoordinates = listOf(
                    // Row 1 (backrow - smaller)
                    Offset(w * 0.25f, h * 0.3f) to true, // focus status (true/false)
                    Offset(w * 0.5f, h * 0.3f) to true,
                    Offset(w * 0.75f, h * 0.3f) to false, // distracted
                    
                    // Row 2 (midrow - medium)
                    Offset(w * 0.15f, h * 0.52f) to true,
                    Offset(w * 0.4f, h * 0.52f) to true,
                    Offset(w * 0.62f, h * 0.52f) to true,
                    Offset(w * 0.85f, h * 0.52f) to false,

                    // Row 3 (frontrow - larger)
                    Offset(w * 0.28f, h * 0.76f) to true,
                    Offset(w * 0.55f, h * 0.76f) to true,
                    Offset(w * 0.78f, h * 0.76f) to true
                )

                studentCoordinates.forEach { (pos, isFocused) ->
                    val headRadius = if (pos.y < h * 0.4f) 6.dp.toPx() else if (pos.y < h * 0.7f) 10.dp.toPx() else 14.dp.toPx()
                    
                    // Body wedge
                    val outlineColor = if (isFocused) accentColor else Color.Red
                    
                    // Draw torso base
                    drawArc(
                        color = outlineColor.copy(alpha = 0.2f),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(pos.x - headRadius * 1.5f, pos.y),
                        size = Size(headRadius * 3f, headRadius * 2.5f)
                    )
                    
                    // Draw torso stroke matching focus
                    drawArc(
                        color = outlineColor,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(pos.x - headRadius * 1.5f, pos.y),
                        size = Size(headRadius * 3f, headRadius * 2.5f),
                        style = Stroke(width = 2f)
                    )

                    // Draw head circle
                    drawCircle(
                        color = if (isFocused) Color(0xFF1E1F22) else Color(0x35FF0000),
                        radius = headRadius,
                        center = Offset(pos.x, pos.y - headRadius * 0.7f)
                    )
                    drawCircle(
                        color = outlineColor,
                        radius = headRadius,
                        center = Offset(pos.x, pos.y - headRadius * 0.7f),
                        style = Stroke(width = 2f)
                    )

                    // Individual detection target box overlays (face recognition tracker)
                    val boxSize = headRadius * 3.4f
                    val boxOffset = Offset(pos.x - boxSize / 2f, pos.y - headRadius * 1.9f)
                    
                    if (isScanning) {
                        drawRect(
                            color = outlineColor.copy(alpha = 0.15f * boxPulseScale),
                            topLeft = boxOffset,
                            size = Size(boxSize, boxSize)
                        )
                    }

                    // Green/Red bracket corners on bounding boxes
                    val bLen = headRadius * 0.8f
                    // Top-Left corner bracket
                    drawLine(outlineColor, boxOffset, Offset(boxOffset.x + bLen, boxOffset.y), 2f)
                    drawLine(outlineColor, boxOffset, Offset(boxOffset.x, boxOffset.y + bLen), 2f)
                    // Top-Right
                    drawLine(outlineColor, Offset(boxOffset.x + boxSize, boxOffset.y), Offset(boxOffset.x + boxSize - bLen, boxOffset.y), 2f)
                    drawLine(outlineColor, Offset(boxOffset.x + boxSize, boxOffset.y), Offset(boxOffset.x + boxSize, boxOffset.y + bLen), 2f)
                    // Bottom-Left
                    drawLine(outlineColor, Offset(boxOffset.x, boxOffset.y + boxSize), Offset(boxOffset.x + bLen, boxOffset.y + boxSize), 2f)
                    drawLine(outlineColor, Offset(boxOffset.x, boxOffset.y + boxSize), Offset(boxOffset.x, boxOffset.y + boxSize - bLen), 2f)
                    // Bottom-Right
                    drawLine(outlineColor, Offset(boxOffset.x + boxSize, boxOffset.y + boxSize), Offset(boxOffset.x + boxSize - bLen, boxOffset.y + boxSize), 2f)
                    drawLine(outlineColor, Offset(boxOffset.x + boxSize, boxOffset.y + boxSize), Offset(boxOffset.x + boxSize, boxOffset.y + boxSize - bLen), 2f)
                }

                // 3. Draw scanning horizontal sweep line
                if (isScanning) {
                    val sweepY = h * scannerSweepY
                    
                    // Draw translucent neon glow gradient behind sweep line
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(accentColor.copy(alpha = 0.3f), Color.Transparent),
                            startY = sweepY,
                            endY = (sweepY - 30.dp.toPx()).coerceAtLeast(0f)
                        ),
                        topLeft = Offset(0f, (sweepY - 30.dp.toPx()).coerceAtLeast(0f)),
                        size = Size(w, (30.dp.toPx() + (sweepY - (sweepY - 30.dp.toPx()).coerceAtLeast(0f))).coerceAtMost(h))
                    )

                    // Bright sharp line
                    drawLine(
                        color = accentColor,
                        start = Offset(0f, sweepY),
                        end = Offset(w, sweepY),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )
                }
            }

            // Centralized "Scanning..." state label overlay
            if (isScanning) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.82f))
                        .border(1.dp, accentColor, RoundedCornerShape(8.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = accentColor,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Analyzing Room Mesh with Gemini AI...",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Large high-contrast touch action button
        Button(
            onClick = onStartScan,
            enabled = !isScanning,
            modifier = Modifier
                .testTag("run_scanner_button")
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = accentColor,
                contentColor = Color.Black
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Videocam,
                contentDescription = "Scan"
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "TRIGG CV ANALYSIS (GEMINI VISION)",
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }
}


// --- 3. FLOATING IN-APP NOTIFICATIONS TRAY ---
@Composable
fun NotificationToastTray(
    notifications: List<AppNotification>,
    onDismiss: (Long) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            AnimatedVisibility(
                visible = notifications.isNotEmpty(),
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut()
            ) {
                val latest = notifications.firstOrNull()
                if (latest != null) {
                    val cardBg = when (latest.type) {
                        "alert" -> Color(0xFFC62828) // deep alert red
                        "schedule" -> Color(0xFF1565C0) // deep blue
                        "grade" -> Color(0xFF2E7D32) // deep emerald green
                        else -> Color(0xFF212121) // clean dark charcoal
                    }
                    val textColor = Color.White

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("notification_bubble"),
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val icon = when (latest.type) {
                                    "alert" -> Icons.Default.Warning
                                    "schedule" -> Icons.Default.EventNote
                                    "grade" -> Icons.Default.Grade
                                    else -> Icons.Default.Info
                                }
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = "Alert",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = latest.title.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = textColor.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = latest.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = textColor,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(onClick = { onDismiss(latest.id) }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Dismiss",
                                    tint = textColor.copy(alpha = 0.7f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


// --- 4. RICH HW ASSESSMENT AND GRADING DIALOG ---
@Composable
fun GradeDialog(
    submission: HomeworkSubmission,
    onGradeSubmitted: (String, String) -> Unit,
    onDismissRequest: () -> Unit,
    accentColor: Color
) {
    var grade by remember { mutableStateOf("A") }
    var feedback by remember { mutableStateOf("") }
    val grades = listOf("A+", "A", "B+", "B", "C", "D")

    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Grade Assignment",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismissRequest) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 12.dp))

                Text(
                    text = "STUDENT DETAILS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = submission.studentName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Roll: ${submission.studentRoll} | Submitted: ${
                        SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(submission.timestamp))
                    }",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "ATTACHED FILE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.InsertDriveFile,
                            contentDescription = "PDF",
                            tint = accentColor
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = submission.fileName,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = submission.fileSize,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "SELECT ASSESSED GRADE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(grades) { item ->
                        val isSelected = item == grade
                        Box(
                            modifier = Modifier
                                .testTag("grade_btn_$item")
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) accentColor else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { grade = item },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = item,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "FEEDBACK / EXPLANATORY NOTES",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = feedback,
                    onValueChange = { feedback = it },
                    placeholder = { Text("E.g., Great layer breakdown and pooling calculations...") },
                    modifier = Modifier
                        .testTag("grade_feedback_input")
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        onGradeSubmitted(grade, feedback)
                        onDismissRequest()
                    },
                    modifier = Modifier
                        .testTag("submit_grade_btn")
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(text = "SUBMIT & SYNC TO STUDENT", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
