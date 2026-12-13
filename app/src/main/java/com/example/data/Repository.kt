package com.example.data

import kotlinx.coroutines.flow.Flow

class Repository(private val dao: AppDao) {
    val notebooks: Flow<List<Notebook>> = dao.getAllNotebooks()

    fun getNotebook(id: Int): Flow<Notebook?> = dao.getNotebookById(id)

    suspend fun getNotebookSync(id: Int): Notebook? = dao.getNotebookByIdSync(id)

    suspend fun createNotebook(notebook: Notebook): Int {
        return dao.insertNotebook(notebook).toInt()
    }

    suspend fun updateNotebook(notebook: Notebook) = dao.updateNotebook(notebook)

    suspend fun deleteNotebook(notebook: Notebook) = dao.deleteNotebook(notebook)

    suspend fun deleteNotebookById(id: Int) = dao.deleteNotebookById(id)

    // Students
    fun getStudents(notebookId: Int): Flow<List<Student>> = dao.getStudentsForNotebook(notebookId)

    suspend fun getStudentsSync(notebookId: Int): List<Student> = dao.getStudentsForNotebookSync(notebookId)

    suspend fun insertStudent(student: Student): Int {
        return dao.insertStudent(student).toInt()
    }

    suspend fun insertStudents(students: List<Student>) = dao.insertStudents(students)

    suspend fun updateStudent(student: Student) = dao.updateStudent(student)

    suspend fun deleteStudent(student: Student) = dao.deleteStudent(student)

    // Assessments
    fun getAssessments(notebookId: Int): Flow<List<Assessment>> = dao.getAssessmentsForNotebook(notebookId)

    suspend fun getAssessmentsSync(notebookId: Int): List<Assessment> = dao.getAssessmentsForNotebookSync(notebookId)

    suspend fun insertAssessment(assessment: Assessment): Int {
        return dao.insertAssessment(assessment).toInt()
    }

    suspend fun updateAssessment(assessment: Assessment) = dao.updateAssessment(assessment)

    suspend fun deleteAssessment(assessment: Assessment) = dao.deleteAssessment(assessment)

    // Marks
    fun getMarks(notebookId: Int): Flow<List<Mark>> = dao.getMarksForNotebook(notebookId)

    suspend fun getMarksSync(notebookId: Int): List<Mark> = dao.getMarksForNotebookSync(notebookId)

    suspend fun insertMark(mark: Mark) = dao.insertMark(mark)

    suspend fun insertMarks(marks: List<Mark>) = dao.insertMarks(marks)

    // Dropdown Items
    fun getDropdownItems(type: String): Flow<List<DropdownItem>> = dao.getDropdownItemsByType(type)

    suspend fun insertDropdownItem(type: String, value: String) {
        dao.insertDropdownItem(DropdownItem(type = type, value = value))
    }

    suspend fun deleteDropdownItem(item: DropdownItem) = dao.deleteDropdownItem(item)

    // Global Flows
    val allStudents: Flow<List<Student>> = dao.getAllStudentsFlow()
    val allMarks: Flow<List<Mark>> = dao.getAllMarksFlow()
    val allAssessments: Flow<List<Assessment>> = dao.getAllAssessmentsFlow()

    // Pre-populate dropdown defaults
    suspend fun populateDefaultsIfEmpty() {
        val depts = dao.getDropdownItemsByTypeSync("DEPARTMENT")
        if (depts.isEmpty()) {
            val defaultDepts = listOf(
                "Computer Science & Engineering",
                "Information Technology",
                "Electronics & Communication Engineering",
                "Electrical & Electronics Engineering",
                "Mechanical Engineering",
                "Civil Engineering",
                "Chemical Engineering"
            )
            for (dept in defaultDepts) {
                dao.insertDropdownItem(DropdownItem(type = "DEPARTMENT", value = dept))
            }
        }

        val years = dao.getDropdownItemsByTypeSync("ACADEMIC_YEAR")
        if (years.isEmpty()) {
            val defaultYears = listOf(
                "2024-2025",
                "2025-2026",
                "2026-2027",
                "2027-2028"
            )
            for (year in defaultYears) {
                dao.insertDropdownItem(DropdownItem(type = "ACADEMIC_YEAR", value = year))
            }
        }

        val programs = dao.getDropdownItemsByTypeSync("PROGRAM")
        if (programs.isEmpty()) {
            val defaultPrograms = listOf(
                "B.Tech",
                "M.Tech",
                "Diploma",
                "Vocational"
            )
            for (prog in defaultPrograms) {
                dao.insertDropdownItem(DropdownItem(type = "PROGRAM", value = prog))
            }
        }
    }

    // Backup & Restore
    suspend fun clearAllData() = dao.clearAllData()
    suspend fun resetDatabase() {
        dao.clearAllData()
        populateDefaultsIfEmpty()
    }
    suspend fun getAllNotebooksSync() = dao.getAllNotebooksSync()
    suspend fun getAllStudentsSync() = dao.getAllStudentsSync()
    suspend fun getAllAssessmentsSync() = dao.getAllAssessmentsSync()
    suspend fun getAllMarksSync() = dao.getAllMarksSync()
    suspend fun getAllDropdownItemsSync() = dao.getAllDropdownItemsSync()

    suspend fun restoreAllData(
        notebooks: List<Notebook>,
        students: List<Student>,
        assessments: List<Assessment>,
        marks: List<Mark>,
        dropdownItems: List<DropdownItem>
    ) {
        dao.restoreDatabase(notebooks, students, assessments, marks, dropdownItems)
    }
}
