package com.example.zd7_v9.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.zd7_v9.data.local.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ManagementViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val uniDao = db.universityDao()
    private val studentDao = db.studentDao()
    private val specialtyDao = db.specialtyDao()
    private val teacherDao = db.teacherDao()

    private val _universities = MutableStateFlow<List<University>>(emptyList())
    val universities: StateFlow<List<University>> = _universities.asStateFlow()

    private val _students = MutableStateFlow<List<StudentWithDetails>>(emptyList())
    val students: StateFlow<List<StudentWithDetails>> = _students.asStateFlow()

    private val _teachers = MutableStateFlow<List<TeacherWithDetails>>(emptyList())
    val teachers: StateFlow<List<TeacherWithDetails>> = _teachers.asStateFlow()

    private val _specialties = MutableStateFlow<List<Specialty>>(emptyList())
    val specialties: StateFlow<List<Specialty>> = _specialties.asStateFlow()

    private val _budgetCounts = MutableStateFlow<Map<Long, Int>>(emptyMap())
    val budgetCounts: StateFlow<Map<Long, Int>> = _budgetCounts.asStateFlow()

    init {
        observeData()
        viewModelScope.launch {
            delay(2000)
            seedSpecialtiesForAllUniversities()
        }
    }

    private fun observeData() {
        viewModelScope.launch {
            uniDao.getAllUniversities().collect { _universities.value = it }
        }
        viewModelScope.launch {
            studentDao.getAllStudentsWithDetails().collect {
                _students.value = it
                loadBudgetCounts()
            }
        }
        viewModelScope.launch {
            teacherDao.getAllTeachersWithDetails().collect { _teachers.value = it }
        }
        viewModelScope.launch {
            specialtyDao.getAllSpecialties().collect {
                _specialties.value = it
                loadBudgetCounts()
            }
        }
    }

    private fun loadBudgetCounts() {
        viewModelScope.launch {
            val counts = mutableMapOf<Long, Int>()
            _specialties.value.forEach { spec ->
                counts[spec.id] = studentDao.countBudgetStudents(spec.id)
            }
            _budgetCounts.value = counts
        }
    }

    private fun seedSpecialtiesForAllUniversities() {
        viewModelScope.launch {
            val currentUnis = _universities.value
            val existingCount = specialtyDao.getSpecialtyCount()

            if (currentUnis.isNotEmpty() && existingCount == 0) {
                currentUnis.forEach { uni ->
                    val testSpecialties = listOf(
                        Specialty(universityId = uni.id, name = "Информационные технологии", budgetPlaces = 50, paidPlaces = 100),
                        Specialty(universityId = uni.id, name = "Экономика и управление", budgetPlaces = 50, paidPlaces = 100),
                        Specialty(universityId = uni.id, name = "Юриспруденция", budgetPlaces = 50, paidPlaces = 100)
                    )
                    testSpecialties.forEach { spec -> specialtyDao.insertSpecialty(spec) }
                }
            }
        }
    }

    fun deleteUniversity(university: University) {
        viewModelScope.launch { uniDao.deleteUniversity(university) }
    }

    fun addStudent(
        fullName: String, score: Double, isBudget: Boolean, birthDate: Long,
        specialtyId: Long, login: String, password: String, onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            // Проверка уникальности логина
            if (studentDao.countStudentsByLogin(login) > 0) {
                onError("Студент с таким логином уже существует!")
                return@launch
            }
            if (teacherDao.countTeachersByLogin(login) > 0) {
                onError("Преподаватель с таким логином уже существует!")
                return@launch
            }

            if (isBudget) {
                val count = studentDao.countBudgetStudents(specialtyId)
                if (count >= 50) {
                    onError("На этой специальности уже 50 бюджетных мест!")
                    return@launch
                }
            }

            val newStudentId = studentDao.insertStudent(
                Student(
                    fullName = fullName, certificateScore = score, isBudget = isBudget,
                    birthDate = birthDate, login = login, password = password
                )
            )

            studentDao.insertStudentSpecialty(
                StudentSpecialty(studentId = newStudentId, specialtyId = specialtyId)
            )
            loadBudgetCounts()
        }
    }

    fun deleteStudent(student: Student) {
        viewModelScope.launch {
            studentDao.deleteStudent(student)
            loadBudgetCounts()
        }
    }

    // --- ПРЕПОДАВАТЕЛИ ---
    fun addTeacher(
        fullName: String, hours: Int, login: String, password: String, specialtyId: Long,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            // Проверка уникальности логина
            if (teacherDao.countTeachersByLogin(login) > 0) {
                onError("Преподаватель с таким логином уже существует!")
                return@launch
            }
            if (studentDao.countStudentsByLogin(login) > 0) {
                onError("Студент с таким логином уже существует!")
                return@launch
            }

            val newTeacherId = teacherDao.insertTeacher(
                Teacher(fullName = fullName, workloadHours = hours, login = login, password = password)
            )
            teacherDao.insertTeacherSpecialty(
                TeacherSpecialty(teacherId = newTeacherId, specialtyId = specialtyId, hours = hours)
            )
        }
    }

    fun deleteTeacher(teacher: Teacher) {
        viewModelScope.launch {
            teacherDao.deleteTeacher(teacher)
        }
    }

    suspend fun loginStudent(login: String, password: String): Student? = studentDao.loginStudent(login, password)
    suspend fun loginTeacher(login: String, password: String): Teacher? = teacherDao.loginTeacher(login, password)
}