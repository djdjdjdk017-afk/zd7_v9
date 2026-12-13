package com.example.zd7_v9.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "universities")
data class University(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val region: String,
    val webPage: String?
)

@Entity(
    tableName = "specialties",
    foreignKeys = [ForeignKey(entity = University::class, parentColumns = ["id"], childColumns = ["universityId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("universityId")]
)
data class Specialty(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val universityId: Long,
    val name: String,
    val budgetPlaces: Int = 50,
    val paidPlaces: Int = 100
)

@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val birthDate: Long,
    val certificateScore: Double,
    val isBudget: Boolean,
    val login: String,
    val password: String
)

@Entity(
    tableName = "student_specialty",
    primaryKeys = ["studentId", "specialtyId"],
    foreignKeys = [
        ForeignKey(entity = Student::class, parentColumns = ["id"], childColumns = ["studentId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Specialty::class, parentColumns = ["id"], childColumns = ["specialtyId"], onDelete = ForeignKey.CASCADE)
    ]
)
data class StudentSpecialty(
    val studentId: Long,
    val specialtyId: Long
)

@Entity(tableName = "teachers")
data class Teacher(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val workloadHours: Int = 0,
    val login: String,
    val password: String
)

@Entity(
    tableName = "teacher_specialty",
    primaryKeys = ["teacherId", "specialtyId"],
    foreignKeys = [
        ForeignKey(entity = Teacher::class, parentColumns = ["id"], childColumns = ["teacherId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Specialty::class, parentColumns = ["id"], childColumns = ["specialtyId"], onDelete = ForeignKey.CASCADE)
    ]
)
data class TeacherSpecialty(
    val teacherId: Long,
    val specialtyId: Long,
    val hours: Int
)

// --- Классы для JOIN-запросов ---
data class StudentWithDetails(
    @Embedded val student: Student,
    val specialtyName: String?,
    val universityName: String?
)

data class TeacherWithDetails(
    @Embedded val teacher: Teacher,
    val specialtyName: String?,
    val universityName: String?
)