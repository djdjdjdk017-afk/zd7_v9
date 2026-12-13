package com.example.zd7_v9.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface UniversityDao {
    @Query("SELECT * FROM universities")
    fun getAllUniversities(): Flow<List<University>>

    @Query("SELECT * FROM universities WHERE name LIKE '%' || :query || '%'")
    fun searchUniversities(query: String): Flow<List<University>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUniversities(universities: List<University>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUniversity(university: University): Long

    @Delete
    suspend fun deleteUniversity(university: University)

    @Query("SELECT COUNT(*) FROM universities WHERE name = :name")
    suspend fun countUniversityByName(name: String): Int

    @Query("DELETE FROM universities")
    suspend fun clearAllUniversities()

    @Query("SELECT COUNT(*) FROM universities")
    suspend fun getUniversityCount(): Int
}

@Dao
interface SpecialtyDao {
    @Query("DELETE FROM specialties")
    suspend fun clearSpecialties()

    @Query("SELECT COUNT(*) FROM specialties")
    suspend fun getSpecialtyCount(): Int

    @Query("SELECT * FROM specialties WHERE universityId = :uniId")
    fun getSpecialtiesByUniversity(uniId: Long): Flow<List<Specialty>>

    @Query("SELECT * FROM specialties")
    fun getAllSpecialties(): Flow<List<Specialty>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpecialty(specialty: Specialty)
}

@Dao
interface StudentDao {
    @Query("""
        SELECT s.*, sp.name AS specialtyName, u.name AS universityName 
        FROM students s
        LEFT JOIN student_specialty ss ON s.id = ss.studentId
        LEFT JOIN specialties sp ON ss.specialtyId = sp.id
        LEFT JOIN universities u ON sp.universityId = u.id
    """)
    fun getAllStudentsWithDetails(): Flow<List<StudentWithDetails>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student): Long

    @Delete
    suspend fun deleteStudent(student: Student)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudentSpecialty(studentSpecialty: StudentSpecialty)

    @Query("""
        SELECT COUNT(*) FROM student_specialty ss 
        INNER JOIN students s ON ss.studentId = s.id 
        WHERE ss.specialtyId = :specialtyId AND s.isBudget = 1
    """)
    suspend fun countBudgetStudents(specialtyId: Long): Int

    @Query("SELECT * FROM students WHERE login = :login AND password = :password LIMIT 1")
    suspend fun loginStudent(login: String, password: String): Student?

    // ДОБАВЛЕНО: Проверка логина
    @Query("SELECT COUNT(*) FROM students WHERE login = :login")
    suspend fun countStudentsByLogin(login: String): Int
}

@Dao
interface TeacherDao {
    @Query("""
        SELECT t.*, sp.name AS specialtyName, u.name AS universityName
        FROM teachers t
        LEFT JOIN teacher_specialty ts ON t.id = ts.teacherId
        LEFT JOIN specialties sp ON ts.specialtyId = sp.id
        LEFT JOIN universities u ON sp.universityId = u.id
    """)
    fun getAllTeachersWithDetails(): Flow<List<TeacherWithDetails>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacher(teacher: Teacher): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacherSpecialty(teacherSpecialty: TeacherSpecialty)

    @Delete
    suspend fun deleteTeacher(teacher: Teacher)

    @Query("SELECT * FROM teachers WHERE login = :login AND password = :password LIMIT 1")
    suspend fun loginTeacher(login: String, password: String): Teacher?

    @Query("SELECT COUNT(*) FROM teachers WHERE login = :login")
    suspend fun countTeachersByLogin(login: String): Int
}

@Database(
    entities = [
        University::class, Specialty::class, Student::class,
        StudentSpecialty::class, Teacher::class, TeacherSpecialty::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun universityDao(): UniversityDao
    abstract fun specialtyDao(): SpecialtyDao
    abstract fun studentDao(): StudentDao
    abstract fun teacherDao(): TeacherDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "university_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}