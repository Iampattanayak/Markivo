package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "notebooks")
data class Notebook(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val className: String,
    val department: String,
    val academicYear: String,
    val subjectName: String,
    val subjectCode: String,
    val program: String = "",
    val semester: Int = 1,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "students",
    foreignKeys = [
        ForeignKey(
            entity = Notebook::class,
            parentColumns = ["id"],
            childColumns = ["notebookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["notebookId"])]
)
data class Student(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val notebookId: Int,
    val name: String,
    val rollNo: String,
    val email: String? = null
)

@Entity(
    tableName = "assessments",
    foreignKeys = [
        ForeignKey(
            entity = Notebook::class,
            parentColumns = ["id"],
            childColumns = ["notebookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["notebookId"])]
)
data class Assessment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val notebookId: Int,
    val name: String,
    val maxMarks: Int,
    val date: Long? = null
)

@Entity(
    tableName = "marks",
    foreignKeys = [
        ForeignKey(
            entity = Student::class,
            parentColumns = ["id"],
            childColumns = ["studentId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Assessment::class,
            parentColumns = ["id"],
            childColumns = ["assessmentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["studentId"]),
        Index(value = ["assessmentId"]),
        Index(value = ["studentId", "assessmentId"], unique = true)
    ]
)
data class Mark(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val assessmentId: Int,
    val score: Double? = null,
    val isAbsent: Boolean = false
)

@Entity(tableName = "dropdown_items")
data class DropdownItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "DEPARTMENT" or "ACADEMIC_YEAR"
    val value: String
)
