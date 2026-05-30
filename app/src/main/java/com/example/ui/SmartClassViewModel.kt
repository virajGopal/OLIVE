package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ClassSchedule
import com.example.data.ClassroomAnalysisResult
import com.example.data.ChatMessage
import com.example.data.HomeworkSubmission
import com.example.data.Notice
import com.example.data.SmartClassRepository
import com.example.data.Student
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AppNotification(
    val id: Long = System.currentTimeMillis() + (0..1000).random(),
    val title: String,
    val message: String,
    val type: String, // "info", "alert", "schedule", "grade"
    val timestamp: Long = System.currentTimeMillis()
)

class SmartClassViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SmartClassRepository(application)

    // Global states
    var isLoggedIn by mutableStateOf(false)
    var currentUserRole by mutableStateOf("Teacher") // "Teacher" or "Student"
    var currentUserName by mutableStateOf("")
    var currentUserRoll by mutableStateOf("")
    var isBlackTheme by mutableStateOf(true) // OLED Dark Mode by default for better user accessibility

    // Notification states
    var notificationsList by mutableStateOf<List<AppNotification>>(emptyList())
        private set

    // Selected Date in Calendar (formatted as YYYY-MM-DD, e.g., "2026-05-30")
    var selectedDate by mutableStateOf("2026-05-30")

    // Computer vision analysis states
    var selectedSceneName by mutableStateOf("Active Lecture")
    var isScanning by mutableStateOf(false)
    var scanResult by mutableStateOf<ClassroomAnalysisResult?>(null)

    // Flow integration observed in Jetpack Compose
    val students: StateFlow<List<Student>> = repository.students
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notices: StateFlow<List<Notice>> = repository.notices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val messages: StateFlow<List<ChatMessage>> = repository.messages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val submissions: StateFlow<List<HomeworkSubmission>> = repository.submissions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val schedules: StateFlow<List<ClassSchedule>> = repository.schedules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.initializeDefaultDataIfNeeded()
            // Pull initial simulated scan results to look populated
            runClassroomScan("Active Lecture", simulated = true)
            // Add a friendly welcome alert
            addInAppNotification(
                title = "SmartClass Connected",
                message = "Welcome to SmartClass Analyzer & Collaboration Suite. Database initialized successfully.",
                type = "info"
            )
        }
    }

    fun updateProfile(userName: String, rollNumber: String) {
        currentUserName = userName
        if (currentUserRole == "Student") {
            currentUserRoll = rollNumber
        }
        addInAppNotification(
            title = "Profile Updated",
            message = "Your profile has been successfully updated.",
            type = "success"
        )
    }

    fun login(role: String, userName: String, rollNumber: String = "") {
        currentUserRole = role
        currentUserName = userName
        currentUserRoll = if (role == "Student") rollNumber.ifEmpty { "CS-2026-012" } else ""
        isLoggedIn = true
        addInAppNotification(
            title = "Welcome, $userName!",
            message = "Successfully logged in as a $role. Enjoy your personalized dashboard.",
            type = "info"
        )
    }

    fun logout() {
        isLoggedIn = false
        scanResult = null
    }

    fun toggleTheme() {
        isBlackTheme = !isBlackTheme
    }

    fun addInAppNotification(title: String, message: String, type: String) {
        val newNotification = AppNotification(title = title, message = message, type = type)
        notificationsList = listOf(newNotification) + notificationsList
    }

    fun dismissNotification(id: Long) {
        notificationsList = notificationsList.filter { it.id != id }
    }

    // --- Action implementations ---

    fun sendChatMessage(text: String, attachedFile: String? = null, attachedType: String? = null) {
        if (text.isBlank() && attachedFile == null) return
        viewModelScope.launch {
            val message = ChatMessage(
                senderName = currentUserName,
                senderRole = currentUserRole,
                text = text,
                attachmentName = attachedFile,
                attachmentType = attachedType
            )
            repository.chatMessageDao.insertMessage(message)
            
            // Add notification trigger for matching role
            val recipientRole = if (currentUserRole == "Teacher") "Students" else "Teachers"
            addInAppNotification(
                title = "New Chat Sent",
                message = "Message dispatched to `#general-classroom` channel.",
                type = "info"
            )
        }
    }

    fun postNotice(title: String, content: String, isImportant: Boolean, attachedFileName: String? = null, attachedFileSize: String? = null) {
        if (title.isBlank() || content.isBlank()) return
        viewModelScope.launch {
            val notice = Notice(
                title = title,
                content = content,
                postedBy = currentUserName,
                role = currentUserRole,
                isImportant = isImportant,
                attachedFileName = attachedFileName,
                attachedFileSize = attachedFileSize
            )
            repository.noticeDao.insertNotice(notice)
            
            addInAppNotification(
                title = if (isImportant) "CRITICAL Notice Posted!" else "New Notice Board Alert",
                message = "\"$title\" was announced by $currentUserName.",
                type = "alert"
            )
        }
    }

    fun submitHomework(assignmentTitle: String, fileName: String, fileSize: String) {
        if (assignmentTitle.isBlank() || fileName.isBlank()) return
        viewModelScope.launch {
            val submission = HomeworkSubmission(
                title = assignmentTitle,
                studentName = currentUserName,
                studentRoll = currentUserRoll,
                fileName = fileName,
                fileSize = fileSize,
                gradingStatus = "Pending"
            )
            repository.homeworkSubmissionDao.insertSubmission(submission)
            
            addInAppNotification(
                title = "Homework Submitted Successfully",
                message = "File '$fileName' uploaded to sandbox storage. Awaiting grading.",
                type = "schedule"
            )
        }
    }

    fun gradeHomework(submissionId: Int, grade: String, feedback: String) {
        viewModelScope.launch {
            // Find current submission
            val allSub = repository.homeworkSubmissionDao.getAllSubmissions()
            // We get first item list
            repository.submissions.stateIn(viewModelScope).value.find { it.id == submissionId }?.let { original ->
                val updated = original.copy(
                    gradingStatus = "Graded",
                    grade = grade,
                    feedback = feedback
                )
                repository.homeworkSubmissionDao.updateSubmission(updated)
                
                // Triggers student grading alert
                addInAppNotification(
                    title = "Submission Graded",
                    message = "Marks ($grade) published for ${original.studentName}'s homework submission.",
                    type = "grade"
                )

                // Optional: Update matching student profile overall score
                viewModelScope.launch {
                    repository.students.stateIn(viewModelScope).value.find { it.rollNumber == original.studentRoll }?.let { student ->
                        val numericDelta = when(grade) {
                            "A+", "A" -> 5f
                            "B+", "B" -> 2f
                            "C" -> -2f
                            else -> 0f
                        }
                        val newEngagement = (student.engagementScore + numericDelta).coerceIn(40f, 100f)
                        val updatedStudent = student.copy(
                            engagementScore = newEngagement,
                            notes = "Homework graded: $grade. ${feedback.take(150)}"
                        )
                        repository.studentDao.updateStudent(updatedStudent)
                    }
                }
            }
        }
    }

    fun addOrUpdateStudent(student: Student) {
        viewModelScope.launch {
            if (student.id == 0) {
                repository.studentDao.insertStudent(student)
                addInAppNotification(
                    title = "Student Profile Fed",
                    message = "${student.name} was successfully registered on the class ledger.",
                    type = "info"
                )
            } else {
                repository.studentDao.updateStudent(student)
                addInAppNotification(
                    title = "Student Profile Edited",
                    message = "${student.name}'s profile data was updated dynamically.",
                    type = "info"
                )
            }
        }
    }

    fun deleteStudent(student: Student) {
        viewModelScope.launch {
            repository.studentDao.deleteStudent(student)
            addInAppNotification(
                title = "Student Removed",
                message = "${student.name} was deleted from database records.",
                type = "alert"
            )
        }
    }

    fun addClassSchedule(subject: String, topic: String, date: String, startTime: String, endTime: String, type: String = "Regular Class", roomNo: String = "Room 302") {
        viewModelScope.launch {
            val schedule = ClassSchedule(
                subject = subject,
                topic = topic,
                teacherName = currentUserName,
                date = date,
                startTime = startTime,
                endTime = endTime,
                type = type,
                roomNo = roomNo
            )
            repository.classScheduleDao.insertSchedule(schedule)
            addInAppNotification(
                title = "Schedule Alert",
                message = "$subject ($type) scheduled for $date at $startTime.",
                type = "schedule"
            )
        }
    }

    fun runClassroomScan(sceneName: String, simulated: Boolean = false, imageBytes: ByteArray? = null) {
        selectedSceneName = sceneName
        isScanning = true
        
        viewModelScope.launch {
            // Provide engaging scanner animation sweep
            delay(1800)
            
            // Call repository which conducts direct Gemini REST analysis or simulations
            val result = repository.analyzeClassroomImage(sceneName, if (simulated) null else imageBytes)
            scanResult = result
            isScanning = false
            
            // When finished, triggers real-time alert with analyzed data summary!
            addInAppNotification(
                title = "Smart CV Scan Complete",
                message = "Scene: $sceneName analyzed. Attendance: ${result.attendanceCount} students. Focus: ${result.focusIndex}%. Vibe: ${result.dominantEmotion}.",
                type = "alert"
            )
        }
    }
}
