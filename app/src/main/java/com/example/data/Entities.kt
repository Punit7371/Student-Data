package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val rollNo: String,
    val totalClasses: Int = 0,
    val attendedClasses: Int = 0,
    val totalCredits: Float = 0f,
    val totalGradePoints: Float = 0f
) {
    val attendancePercentage: Float
        get() = if (totalClasses > 0) (attendedClasses.toFloat() / totalClasses) * 100 else 0f
        
    val cgpa: Float
        get() = if (totalCredits > 0) totalGradePoints / totalCredits else 0f
}

@Entity(tableName = "teachers")
data class Teacher(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val employeeId: String,
    val department: String
)

@Entity(tableName = "staff")
data class Staff(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val employeeId: String,
    val role: String
)

@Entity(tableName = "courses")
data class Course(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val code: String,
    val credits: Int,
    val teacherId: Int? = null 
)

@Entity(tableName = "enrollments")
data class Enrollment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val courseId: Int
)

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val passwordHash: String,
    val role: String // "ADMIN", "TEACHER", "STUDENT"
)
