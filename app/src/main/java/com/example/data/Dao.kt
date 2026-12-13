package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // --- Notebooks ---
    @Query("SELECT * FROM notebooks ORDER BY createdAt DESC")
    fun getAllNotebooks(): Flow<List<Notebook>>

    @Query("SELECT * FROM notebooks WHERE id = :id")
    fun getNotebookById(id: Int): Flow<Notebook?>

    @Query("SELECT * FROM notebooks WHERE id = :id")
    suspend fun getNotebookByIdSync(id: Int): Notebook?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotebook(notebook: Notebook): Long

    @Update
    suspend fun updateNotebook(notebook: Notebook)

    @Delete
    suspend fun deleteNotebook(notebook: Notebook)

    @Query("DELETE FROM notebooks WHERE id = :id")
    suspend fun deleteNotebookById(id: Int)

    // --- Students ---
    @Query("SELECT * FROM students WHERE notebookId = :notebookId ORDER BY rollNo ASC, name ASC")
    fun getStudentsForNotebook(notebookId: Int): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE notebookId = :notebookId ORDER BY rollNo ASC, name ASC")
    suspend fun getStudentsForNotebookSync(notebookId: Int): List<Student>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudents(students: List<Student>)

    @Update
    suspend fun updateStudent(student: Student)

    @Delete
    suspend fun deleteStudent(student: Student)

    // --- Assessments ---
    @Query("SELECT * FROM assessments WHERE notebookId = :notebookId ORDER BY id ASC")
    fun getAssessmentsForNotebook(notebookId: Int): Flow<List<Assessment>>

    @Query("SELECT * FROM assessments WHERE notebookId = :notebookId ORDER BY id ASC")
    suspend fun getAssessmentsForNotebookSync(notebookId: Int): List<Assessment>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssessment(assessment: Assessment): Long

    @Update
    suspend fun updateAssessment(assessment: Assessment)

    @Delete
    suspend fun deleteAssessment(assessment: Assessment)

    // --- Marks ---
    @Query("""
        SELECT m.* FROM marks m 
        INNER JOIN students s ON m.studentId = s.id 
        WHERE s.notebookId = :notebookId
    """)
    fun getMarksForNotebook(notebookId: Int): Flow<List<Mark>>

    @Query("""
        SELECT m.* FROM marks m 
        INNER JOIN students s ON m.studentId = s.id 
        WHERE s.notebookId = :notebookId
    """)
    suspend fun getMarksForNotebookSync(notebookId: Int): List<Mark>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMark(mark: Mark)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarks(marks: List<Mark>)

    @Update
    suspend fun updateMark(mark: Mark)

    // --- Dropdown Items ---
    @Query("SELECT * FROM dropdown_items WHERE type = :type ORDER BY value ASC")
    fun getDropdownItemsByType(type: String): Flow<List<DropdownItem>>

    @Query("SELECT * FROM dropdown_items WHERE type = :type ORDER BY value ASC")
    suspend fun getDropdownItemsByTypeSync(type: String): List<DropdownItem>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDropdownItem(item: DropdownItem): Long

    @Delete
    suspend fun deleteDropdownItem(item: DropdownItem)

    // --- General / Backup / Restore Helper ---
    @Query("SELECT * FROM notebooks")
    suspend fun getAllNotebooksSync(): List<Notebook>

    @Query("SELECT * FROM students")
    suspend fun getAllStudentsSync(): List<Student>

    @Query("SELECT * FROM assessments")
    suspend fun getAllAssessmentsSync(): List<Assessment>

    @Query("SELECT * FROM marks")
    suspend fun getAllMarksSync(): List<Mark>

    @Query("SELECT * FROM dropdown_items")
    suspend fun getAllDropdownItemsSync(): List<DropdownItem>

    @Query("SELECT * FROM students")
    fun getAllStudentsFlow(): Flow<List<Student>>

    @Query("SELECT * FROM marks")
    fun getAllMarksFlow(): Flow<List<Mark>>

    @Query("SELECT * FROM assessments")
    fun getAllAssessmentsFlow(): Flow<List<Assessment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotebooks(notebooks: List<Notebook>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssessments(assessments: List<Assessment>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDropdownItems(items: List<DropdownItem>)

    @Transaction
    suspend fun restoreDatabase(
        notebooks: List<Notebook>,
        students: List<Student>,
        assessments: List<Assessment>,
        marks: List<Mark>,
        dropdownItems: List<DropdownItem>
    ) {
        clearAllData()
        insertNotebooks(notebooks)
        insertStudents(students)
        insertAssessments(assessments)
        insertMarks(marks)
        insertDropdownItems(dropdownItems)
    }

    @Transaction
    suspend fun clearAllData() {
        clearNotebooks()
        clearDropdownItems()
    }

    @Query("DELETE FROM notebooks")
    suspend fun clearNotebooks()

    @Query("DELETE FROM dropdown_items")
    suspend fun clearDropdownItems()
}
