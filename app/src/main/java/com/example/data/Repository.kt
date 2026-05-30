package com.example.data

import android.content.Context
import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

// Model class representing a visual snapshot analysis response
data class ClassroomAnalysisResult(
    val attendanceCount: Int,
    val engagementLevel: Int, // percentage 0-100
    val focusIndex: Int,      // percentage 0-100
    val dominantEmotion: String,
    val highlights: List<String>,
    val timestamp: Long = System.currentTimeMillis()
)

class SmartClassRepository(private val context: Context) {
    
    private val database = AppDatabase.getDatabase(context)
    val studentDao = database.studentDao()
    val noticeDao = database.noticeDao()
    val chatMessageDao = database.chatMessageDao()
    val homeworkSubmissionDao = database.homeworkSubmissionDao()
    val classScheduleDao = database.classScheduleDao()

    // Expose DB flows
    val students: Flow<List<Student>> = studentDao.getAllStudents()
    val notices: Flow<List<Notice>> = noticeDao.getAllNotices()
    val messages: Flow<List<ChatMessage>> = chatMessageDao.getAllMessages()
    val submissions: Flow<List<HomeworkSubmission>> = homeworkSubmissionDao.getAllSubmissions()
    val schedules: Flow<List<ClassSchedule>> = classScheduleDao.getAllSchedules()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    // Populate default values if database is empty
    suspend fun initializeDefaultDataIfNeeded() = withContext(Dispatchers.IO) {
        if (studentDao.getStudentCount() == 0) {
            // Seed Students
            val defaultStudents = listOf(
                Student(name = "Liam Henderson", rollNumber = "CS-2026-004", email = "liam.h@university.edu", engagementScore = 88f, attendancePercent = 94f, notes = "Attentive in labs, excels at algorithmic challenges.", avatarColor = -0xff3334),
                Student(name = "Olivia Martinez", rollNumber = "CS-2026-012", email = "olivia.m@university.edu", engagementScore = 92f, attendancePercent = 90f, notes = "Active in class discussions. Frequently leads group brainstorms.", avatarColor = -0xff00d4),
                Student(name = "Amir Al-Zamil", rollNumber = "CS-2026-027", email = "amir.z@university.edu", engagementScore = 74f, attendancePercent = 85f, notes = "Performs well on homework assignments but struggles during live lectures.", avatarColor = -0x3f3d3d),
                Student(name = "Sophia Chen", rollNumber = "CS-2026-019", email = "sophia.c@university.edu", engagementScore = 96f, attendancePercent = 98f, notes = "Gold-standard consistency. Excellent engagement and attention details.", avatarColor = -0xff5),
                Student(name = "Marcus Vance", rollNumber = "CS-2026-033", email = "marcus.v@university.edu", engagementScore = 65f, attendancePercent = 75f, notes = "Often distracted by his phone. Needs encouragement during pair programming.", avatarColor = -0xe0ff)
            )
            for (student in defaultStudents) {
                studentDao.insertStudent(student)
            }
        }

        if (classScheduleDao.getScheduleCount() == 0) {
            val defaultSchedules = listOf(
                ClassSchedule(subject = "Advanced Computer Vision", topic = "Intro to CNNs & Object Profiles", teacherName = "Dr. Robert Vance", date = "2026-05-30", startTime = "09:00 AM", endTime = "10:30 AM", type = "Regular Class"),
                ClassSchedule(subject = "Machine Learning", topic = "Final Project Submissions", teacherName = "Prof. Helen Carter", date = "2026-05-30", startTime = "11:00 AM", endTime = "12:30 PM", type = "Assignment Deadline"),
                ClassSchedule(subject = "Android Jetpack Workshop", topic = "Dynamic Compose Architectures", teacherName = "Dr. Linda Ross", date = "2026-05-31", startTime = "01:00 PM", endTime = "03:00 PM", type = "Lab"),
                ClassSchedule(subject = "Human-Computer Interaction", topic = "Semester Review Exam", teacherName = "Dr. Robert Vance", date = "2026-06-02", startTime = "10:00 AM", endTime = "11:30 AM", type = "Exam")
            )
            for (schedule in defaultSchedules) {
                classScheduleDao.insertSchedule(schedule)
            }
        }

        // Initialize default notices
        val existingNotices = notices.first()
        if (existingNotices.isEmpty()) {
            val defaultNotices = listOf(
                Notice(title = "Midterm Computer Vision Projects Guidelines", content = "All student groups must upload their CNN architecture layer outline document to the homework sandbox by May 30th. Please refer to the rubric PDF attached below for layer scoring rubrics.", postedBy = "Dr. Robert Vance", role = "Teacher", isImportant = true, attachedFileName = "cv_midterm_rubric.pdf", attachedFileSize = "1.2 MB"),
                Notice(title = "Android Workshop Rescheduling Alert", content = "Due to the guest speaker's flight delay, the Jetpack Compose animations live-coding seminar originally scheduled for 1:00 PM on Sunday is rescheduled to Monday same venue. Attendance contributes to final workshop marks.", postedBy = "Dr. Linda Ross", role = "Teacher", isImportant = false, attachedFileName = "guest_speaker_bio.docx", attachedFileSize = "420 KB")
            )
            for (notice in defaultNotices) {
                noticeDao.insertNotice(notice)
            }
        }

        // Initialize default chat messages
        val existingMessages = messages.first()
        if (existingMessages.isEmpty()) {
            val defaultMessages = listOf(
                ChatMessage(senderName = "Marcus Vance", senderRole = "Student", text = "Professor Vance, is the CNN lecture slideshow uploaded on the system yet?"),
                ChatMessage(senderName = "Dr. Robert Vance", senderRole = "Teacher", text = "Yes Marcus, check the Notice Board! I have attached the full midterm guidelines and rubric there. You can download the PDF directly."),
                ChatMessage(senderName = "Sophia Chen", senderRole = "Student", text = "I've started reviewing the rubric. It's very clear, thank you!")
            )
            for (msg in defaultMessages) {
                chatMessageDao.insertMessage(msg)
            }
        }

        // Initialize default homework submissions
        val existingSubmissions = submissions.first()
        if (existingSubmissions.isEmpty()) {
            val defaultSubmissions = listOf(
                HomeworkSubmission(title = "Custom CNN Layer Outline", studentName = "Liam Henderson", studentRoll = "CS-2026-004", fileName = "liam_deep_network.pdf", fileSize = "2.4 MB", gradingStatus = "Graded", grade = "A", feedback = "Excellent work on handling the spatial pooling dimensions!"),
                HomeworkSubmission(title = "Visual Transfer Learning Rubric", studentName = "Olivia Martinez", studentRoll = "CS-2026-012", fileName = "olivia_resnet50_weights.pdf", fileSize = "3.1 MB", gradingStatus = "Pending")
            )
            for (sub in defaultSubmissions) {
                homeworkSubmissionDao.insertSubmission(sub)
            }
        }
    }

    // Direct REST API Call to Gemini API for Computer Vision Analyzing
    suspend fun analyzeClassroomImage(
        sceneName: String,
        imageBytes: ByteArray?
    ): ClassroomAnalysisResult = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || imageBytes == null) {
            Log.d("SmartClassRepository", "Mocking computer vision response due to missing API key or offline simulation.")
            return@withContext simulateAnalysis(sceneName)
        }

        try {
            val base64Image = Base64.encodeToString(imageBytes, Base64.NO_WRAP)
            
            val jsonRequest = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val partsArray = JSONArray().apply {
                            val textPart = JSONObject().apply {
                                put("text", "Perform a smart classroom computer vision analysis. Determine details: attendance count, engagement levels (0 to 100), attention index (0 to 100), dominant emotional vibe, and 3 specific highlights/anomalies (e.g. '2 students on their phones', 'all students facing board', 'front row highly interactive'). Respond ONLY in valid raw JSON with keys: 'attendance', 'engagement', 'focus', 'emotion', and 'highlights' (an array of strings). Ready? Do not wrap your response in markdown syntax.")
                            }
                            val imagePart = JSONObject().apply {
                                put("inlineData", JSONObject().apply {
                                    put("mimeType", "image/jpeg")
                                    put("data", base64Image)
                                })
                            }
                            put(textPart)
                            put(imagePart)
                        }
                        put("parts", partsArray)
                    }
                    put(contentObj)
                }
                put("contents", contentsArray)
                
                // Set system instruction for strict compliance
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", "You are an advanced deep learning model evaluating school or university classroom layouts via camera images. Strictly output JSON with keys: attendance (number), engagement (number), focus (number), emotion (string), highlights (string array).")
                        })
                    })
                })
            }

            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                .post(jsonRequest.toString().toRequestBody(jsonMediaType))
                .build()

            val response = okHttpClient.newCall(request).execute()
            if (response.isSuccessful) {
                val responseBody = response.body?.string() ?: ""
                Log.d("SmartClassRepository", "Gemini response: $responseBody")
                
                val parsedResult = parseGeminiJSONResponse(responseBody)
                if (parsedResult != null) {
                    return@withContext parsedResult
                }
            } else {
                Log.e("SmartClassRepository", "Gemini call failed with code: ${response.code}. Body: ${response.body?.string()}")
            }
        } catch (e: Exception) {
            Log.e("SmartClassRepository", "Gemini API error", e)
        }

        // Final fallback simulation if API fails/timeouts
        simulateAnalysis(sceneName)
    }

    private fun parseGeminiJSONResponse(responseBody: String): ClassroomAnalysisResult? {
        try {
            val root = JSONObject(responseBody)
            val candidates = root.optJSONArray("candidates") ?: return null
            if (candidates.length() == 0) return null
            val firstCand = candidates.getJSONObject(0)
            val content = firstCand.optJSONObject("content") ?: return null
            val parts = content.optJSONArray("parts") ?: return null
            if (parts.length() == 0) return null
            
            var text = parts.getJSONObject(0).optString("text") ?: ""
            
            // Extract raw json block if model outputs with markdown backticks
            if (text.contains("```json")) {
                text = text.substringAfter("```json").substringBefore("```")
            } else if (text.contains("```")) {
                text = text.substringAfter("```").substringBefore("```")
            }
            text = text.trim()

            val analysisObj = JSONObject(text)
            val attendance = analysisObj.optInt("attendance", 15)
            val engagement = analysisObj.optInt("engagement", 78)
            val focus = analysisObj.optInt("focus", 84)
            val emotion = analysisObj.optString("emotion", "Focused")
            
            val highlightsArr = analysisObj.optJSONArray("highlights")
            val highlights = mutableListOf<String>()
            if (highlightsArr != null) {
                for (i in 0 until highlightsArr.length()) {
                    highlights.add(highlightsArr.getString(i))
                }
            } else {
                highlights.add("All desks faced the presenter.")
                highlights.add("Good seating density.")
            }

            return ClassroomAnalysisResult(
                attendanceCount = attendance,
                engagementLevel = engagement,
                focusIndex = focus,
                dominantEmotion = emotion,
                highlights = highlights
            )
        } catch (e: Exception) {
            Log.e("SmartClassRepository", "Failed to parse JSON response: $responseBody", e)
        }
        return null
    }

    private fun simulateAnalysis(sceneName: String): ClassroomAnalysisResult {
        return when (sceneName) {
            "Active Lecture" -> ClassroomAnalysisResult(
                attendanceCount = 24,
                engagementLevel = 87,
                focusIndex = 91,
                dominantEmotion = "Highly Engaged & Inquisitive",
                highlights = listOf(
                    "Front two rows are actively taking digital notes.",
                    "Professor's interactive QA slides drove engagement metric high.",
                    "No anomalous distractions (e.g. phones or side chats) detected."
                )
            )
            "Exam Session" -> ClassroomAnalysisResult(
                attendanceCount = 18,
                engagementLevel = 45, // lower interactive engagement during individual exam
                focusIndex = 98,
                dominantEmotion = "Extremely Focused & Quiet",
                highlights = listOf(
                    "Excellent spacing between students (1.5m minimum physical layout).",
                    "Eye-gaze analyzer confirms zero visual crossovers (clean exams).",
                    "Perfect silence and structural room focus detected by environmental nodes."
                )
            )
            "Group Discussion" -> ClassroomAnalysisResult(
                attendanceCount = 30,
                engagementLevel = 96,
                focusIndex = 88,
                dominantEmotion = "Highly Collaborative Teamwork",
                highlights = listOf(
                    "Collaboration clusters active (Groups 1-6 show positive vocal dynamics).",
                    "Slightly louder room volume, but constructive task relevance.",
                    "28 out of 30 notebooks actively open to work scopes."
                )
            )
            "End of Day fatigue" -> ClassroomAnalysisResult(
                attendanceCount = 11,
                engagementLevel = 38,
                focusIndex = 52,
                dominantEmotion = "Tired / Lethargic Vibe",
                highlights = listOf(
                    "3 students detected with head-rests or looking down at phones.",
                    "Yawns detected by the microface-feature camera index.",
                    "Lighter attendance count indicates high afternoon/Friday skip rates."
                )
            )
            else -> ClassroomAnalysisResult(
                attendanceCount = 15,
                engagementLevel = 75,
                focusIndex = 80,
                dominantEmotion = "Steady State Lectures",
                highlights = listOf(
                    "Ordinary academic pacing verified.",
                    "Laptops open in standard layout config.",
                    "Engagement values sitting right around default semester values."
                )
            )
        }
    }
}
