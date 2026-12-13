package com.example.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class BackupData(
    val notebooks: List<Notebook>,
    val students: List<Student>,
    val assessments: List<Assessment>,
    val marks: List<Mark>,
    val dropdownItems: List<DropdownItem>
)

data class ParsedStudentPreview(
    val name: String,
    val rollNo: String,
    val isWarning: Boolean,
    val warningMessage: String?
)

data class NotebookStats(
    val notebook: Notebook,
    val studentCount: Int,
    val classAverage: Double,
    val lastModified: Long
)
