package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class Screen {
    object Dashboard : Screen()
    object Home : Screen()
    object Settings : Screen()
    object CreateNotebook : Screen()
    object ReportIssue : Screen()
    data class InsideNotebook(val notebookId: Int, val initialTab: Int = 0) : Screen()
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class MarksViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = Repository(database.appDao())

    private val prefs = application.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
    val themeMode = MutableStateFlow(prefs.getString("theme_mode", "System") ?: "System")

    fun setThemeMode(mode: String) {
        themeMode.value = mode
        prefs.edit().putString("theme_mode", mode).apply()
    }

    val currentScreen = MutableStateFlow<Screen>(Screen.Dashboard)

    val notebooks = repository.notebooks

    // Dropdowns
    val departments = repository.getDropdownItems("DEPARTMENT")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        
    val academicYears = repository.getDropdownItems("ACADEMIC_YEAR")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val programs = repository.getDropdownItems("PROGRAM")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All notebooks and details combined reactively
    val notebookStats = combine(
        repository.notebooks,
        repository.allStudents,
        repository.allMarks
    ) { notebooks, students, marks ->
        notebooks.map { notebook ->
            val classStudents = students.filter { it.notebookId == notebook.id }
            val classStudentIds = classStudents.map { it.id }.toSet()
            val classMarks = marks.filter { it.studentId in classStudentIds }
            val classAverage = if (classMarks.isNotEmpty()) {
                val validScores = classMarks.mapNotNull { it.score }
                if (validScores.isNotEmpty()) validScores.average() else 0.0
            } else {
                0.0
            }
            NotebookStats(
                notebook = notebook,
                studentCount = classStudents.size,
                classAverage = classAverage,
                lastModified = notebook.createdAt // or can use a proper last-update tracking
            )
        }
    }.flowOn(Dispatchers.Default)
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Aggregate Stats for Dashboard
    val totalStudents = repository.allStudents.map { it.map { s -> s.rollNo to s.name }.distinct().size }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
        
    val totalClasses = repository.notebooks.map { it.size }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val selectedNotebookId = MutableStateFlow<Int?>(null)

    val selectedNotebook = selectedNotebookId.flatMapLatest { id ->
        if (id == null) flowOf(null) else repository.getNotebook(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val selectedStudents = selectedNotebookId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repository.getStudents(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedAssessments = selectedNotebookId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repository.getAssessments(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedMarks = selectedNotebookId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else repository.getMarks(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()
    private val backupAdapter = moshi.adapter(BackupData::class.java)

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.populateDefaultsIfEmpty()
        }
    }

    fun navigateTo(screen: Screen) {
        currentScreen.value = screen
        if (screen is Screen.InsideNotebook) {
            selectedNotebookId.value = screen.notebookId
        } else {
            selectedNotebookId.value = null
        }
    }

    // --- Dropdowns ---
    fun addDepartment(value: String) {
        viewModelScope.launch {
            repository.insertDropdownItem("DEPARTMENT", value)
        }
    }

    fun addAcademicYear(value: String) {
        viewModelScope.launch {
            repository.insertDropdownItem("ACADEMIC_YEAR", value)
        }
    }

    fun addProgram(value: String) {
        viewModelScope.launch {
            repository.insertDropdownItem("PROGRAM", value)
        }
    }

    fun deleteDeptItem(item: DropdownItem) {
        viewModelScope.launch {
            repository.deleteDropdownItem(item)
        }
    }

    fun deleteDropdownItem(item: DropdownItem) {
        viewModelScope.launch {
            repository.deleteDropdownItem(item)
        }
    }

    // --- Notebooks ---
    fun createNotebook(
        className: String,
        department: String,
        academicYear: String,
        subjectName: String,
        subjectCode: String,
        program: String,
        semester: Int,
        onCreated: (Int) -> Unit
    ) {
        viewModelScope.launch {
            val notebook = Notebook(
                className = className,
                department = department,
                academicYear = academicYear,
                subjectName = subjectName,
                subjectCode = subjectCode,
                program = program,
                semester = semester
            )
            val newId = repository.createNotebook(notebook)
            onCreated(newId)
        }
    }

    fun deleteNotebook(notebook: Notebook) {
        viewModelScope.launch {
            repository.deleteNotebook(notebook)
            if (selectedNotebookId.value == notebook.id) {
                navigateTo(Screen.Home)
            }
        }
    }

    // --- Students ---
    fun addStudent(name: String, rollNo: String, email: String?) {
        val notebookId = selectedNotebookId.value ?: return
        viewModelScope.launch {
            val student = Student(
                notebookId = notebookId,
                name = name,
                rollNo = rollNo,
                email = email?.ifBlank { null }
            )
            repository.insertStudent(student)
        }
    }

    fun updateStudent(student: Student) {
        viewModelScope.launch {
            repository.updateStudent(student)
        }
    }

    fun deleteStudent(student: Student) {
        viewModelScope.launch {
            repository.deleteStudent(student)
        }
    }

    // --- Assessments ---
    fun addAssessment(name: String, maxMarks: Int, date: Long? = null) {
        val notebookId = selectedNotebookId.value ?: return
        viewModelScope.launch {
            val assessment = Assessment(
                notebookId = notebookId,
                name = name,
                maxMarks = maxMarks,
                date = date
            )
            repository.insertAssessment(assessment)
        }
    }

    fun updateAssessment(assessment: Assessment) {
        viewModelScope.launch {
            repository.updateAssessment(assessment)
        }
    }

    fun deleteAssessment(assessment: Assessment) {
        viewModelScope.launch {
            repository.deleteAssessment(assessment)
        }
    }

    // --- Marks ---
    fun saveMark(studentId: Int, assessmentId: Int, score: Double?, isAbsent: Boolean = false) {
        viewModelScope.launch {
            val mark = Mark(
                studentId = studentId,
                assessmentId = assessmentId,
                score = score,
                isAbsent = isAbsent
            )
            repository.insertMark(mark)
        }
    }

    fun saveMarksBulk(marksToSave: List<Mark>) {
        viewModelScope.launch {
            repository.insertMarks(marksToSave)
        }
    }

    // --- Copy Students From Another Notebook ---
    fun copyStudentsFromNotebook(sourceNotebookId: Int) {
        val destNotebookId = selectedNotebookId.value ?: return
        viewModelScope.launch {
            val sourceStudents = repository.getStudentsSync(sourceNotebookId)
            val newStudents = sourceStudents.map { student ->
                Student(
                    notebookId = destNotebookId,
                    name = student.name,
                    rollNo = student.rollNo,
                    email = student.email
                )
            }
            repository.insertStudents(newStudents)
        }
    }

    // --- Bulk-Paste Student Parsing ---
    fun parseStudentsText(text: String): List<ParsedStudentPreview> {
        val existing = selectedStudents.value
        return parseBulkStudentText(text, existing)
    }

    fun commitParsedStudents(parsedPreviews: List<ParsedStudentPreview>) {
        val notebookId = selectedNotebookId.value ?: return
        viewModelScope.launch {
            val validStudents = parsedPreviews.map { preview ->
                Student(
                    notebookId = notebookId,
                    name = preview.name,
                    rollNo = preview.rollNo,
                    email = null
                )
            }
            repository.insertStudents(validStudents)
        }
    }

    private fun parseBulkStudentText(text: String, existingStudents: List<Student>): List<ParsedStudentPreview> {
        val lines = text.lines()
        val parsedList = mutableListOf<ParsedStudentPreview>()
        val headerKeywords = setOf("sr no", "sr.no", "s.no", "s.no.", "roll no", "rollno", "roll_no", "name", "email", "serial", "sl.no", "sl no")
        val rollNoRegex = Regex("^[A-Za-z0-9\\-\\/]{3,15}$")
        val leadingListRegex = Regex("^\\s*\\d+\\s*[.)\\-\\]]?\\s*")

        var tempRollNoCounter = 1

        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue

            val lowerTrimmed = trimmed.lowercase()
            if (headerKeywords.any { lowerTrimmed.startsWith(it) || lowerTrimmed.contains(",$it") || lowerTrimmed.contains("\t$it") }) {
                continue
            }

            val cleanLine = trimmed.replace(leadingListRegex, "").trim()
            if (cleanLine.isEmpty()) continue

            val parts = cleanLine.split(Regex("[,\\t;]")).map { it.trim() }.filter { it.isNotEmpty() }
            
            var name = ""
            var rollNo = ""
            var isWarning = false
            var warningMsg = ""

            if (parts.size >= 2) {
                val first = parts[0]
                val second = parts[1]

                val isFirstRoll = rollNoRegex.matches(first) && !rollNoRegex.matches(second)
                val isSecondRoll = rollNoRegex.matches(second) && !rollNoRegex.matches(first)

                if (isFirstRoll) {
                    rollNo = first
                    name = parts.drop(1).joinToString(" ")
                } else if (isSecondRoll) {
                    rollNo = second
                    name = (listOf(first) + parts.drop(2)).joinToString(" ")
                } else {
                    val hasDigitsFirst = first.any { it.isDigit() }
                    val hasDigitsSecond = second.any { it.isDigit() }
                    if (hasDigitsFirst && !hasDigitsSecond) {
                        rollNo = first
                        name = parts.drop(1).joinToString(" ")
                    } else {
                        name = first
                        rollNo = second
                    }
                }
            } else if (parts.size == 1) {
                name = parts[0]
            }

            if (rollNo.isEmpty()) {
                var generatedRoll = ""
                do {
                    val formattedNum = String.format("%03d", tempRollNoCounter++)
                    generatedRoll = "REG-$formattedNum"
                    val existsInDb = existingStudents.any { it.rollNo.equals(generatedRoll, ignoreCase = true) }
                    val existsInCurrent = parsedList.any { it.rollNo.equals(generatedRoll, ignoreCase = true) }
                } while (existsInDb || existsInCurrent)
                rollNo = generatedRoll
                warningMsg = "Roll No auto-generated"
            }

            val duplicateInDb = existingStudents.any { it.rollNo.equals(rollNo, ignoreCase = true) }
            val duplicateInCurrent = parsedList.any { it.rollNo.equals(rollNo, ignoreCase = true) }

            if (duplicateInDb) {
                isWarning = true
                warningMsg = "Roll No $rollNo already in class"
            } else if (duplicateInCurrent) {
                isWarning = true
                warningMsg = "Duplicate Roll No $rollNo in list"
            }

            if (name.length < 2) {
                isWarning = true
                warningMsg = "Name is too short"
            }

            parsedList.add(
                ParsedStudentPreview(
                    name = name,
                    rollNo = rollNo,
                    isWarning = isWarning,
                    warningMessage = warningMsg.ifEmpty { null }
                )
            )
        }

        return parsedList
    }

    // --- Backup & Restore JSON ---
    fun exportBackup(onComplete: (String) -> Unit) {
        viewModelScope.launch {
            val notebooks = repository.getAllNotebooksSync()
            val students = repository.getAllStudentsSync()
            val assessments = repository.getAllAssessmentsSync()
            val marks = repository.getAllMarksSync()
            val dropdowns = repository.getAllDropdownItemsSync()
            val backupData = BackupData(notebooks, students, assessments, marks, dropdowns)
            val json = backupAdapter.indent("  ").toJson(backupData)
            onComplete(json)
        }
    }

    fun importBackup(jsonString: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val backupData = backupAdapter.fromJson(jsonString)
                if (backupData != null) {
                    repository.restoreAllData(
                        backupData.notebooks,
                        backupData.students,
                        backupData.assessments,
                        backupData.marks,
                        backupData.dropdownItems
                    )
                    onSuccess()
                } else {
                    onError("Invalid backup file content.")
                }
            } catch (e: Exception) {
                onError("Failed to parse backup: ${e.message}")
            }
        }
    }

    fun resetAllData(onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.resetDatabase()
            onSuccess()
        }
    }
}
