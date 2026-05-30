package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val rollNumber: String,
    val email: String,
    val engagementScore: Float = 75f, // default percentage
    val attendancePercent: Float = 80f, // percentage
    val notes: String = "",
    val avatarColor: Int = -0xff3334 // custom styling accent
) : Serializable

@Entity(tableName = "notices")
data class Notice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val postedBy: String,
    val role: String, // "Teacher"
    val timestamp: Long = System.currentTimeMillis(),
    val isImportant: Boolean = false,
    val attachedFileName: String? = null,
    val attachedFileSize: String? = null
) : Serializable

@Entity(tableName = "messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderName: String,
    val senderRole: String, // "Teacher" or "Student"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val attachmentName: String? = null,
    val attachmentType: String? = null // "pdf", "image", "document"
) : Serializable

@Entity(tableName = "homework_submissions")
data class HomeworkSubmission(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val studentName: String,
    val studentRoll: String,
    val fileName: String,
    val fileSize: String,
    val timestamp: Long = System.currentTimeMillis(),
    val gradingStatus: String = "Pending", // "Pending" or "Graded"
    val grade: String? = null,
    val feedback: String? = null
) : Serializable

@Entity(tableName = "schedules")
data class ClassSchedule(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subject: String,
    val topic: String,
    val teacherName: String,
    val date: String, // "YYYY-MM-DD" style
    val startTime: String, // "10:00 AM"
    val endTime: String, // "11:30 AM"
    val type: String = "Regular Class", // "Regular Class", "Exam", "Lab", "Assignment Deadline"
    val roomNo: String = "Room 302"
) : Serializable
