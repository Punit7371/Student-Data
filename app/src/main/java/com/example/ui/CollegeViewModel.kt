package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CollegeRepository
import com.example.data.Course
import com.example.data.Staff
import com.example.data.Student
import com.example.data.Teacher
import com.example.data.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CollegeViewModel(private val repository: CollegeRepository) : ViewModel() {

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    fun login(username: String, passwordHash: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val user = repository.getUserByUsername(username)
            if (user != null && user.passwordHash == passwordHash) {
                _currentUser.value = user
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    fun firebaseLogin(firebaseUser: com.google.firebase.auth.FirebaseUser) {
        viewModelScope.launch {
            val username = firebaseUser.email ?: firebaseUser.phoneNumber ?: firebaseUser.uid
            var user = repository.getUserByUsername(username)
            if (user == null) {
                repository.insertUser(User(username = username, passwordHash = "firebase", role = "STUDENT"))
                user = repository.getUserByUsername(username)
            }
            if (user != null) {
                _currentUser.value = user
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        try {
            com.google.firebase.auth.FirebaseAuth.getInstance().signOut()
        } catch (e: Exception) {
            // Ignore if Firebase isn't cleanly initialized
        }
    }

    val students: StateFlow<List<Student>> = repository.allStudents.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val teachers: StateFlow<List<Teacher>> = repository.allTeachers.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val staff: StateFlow<List<Staff>> = repository.allStaff.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
    
    val courses: StateFlow<List<Course>> = repository.allCourses.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val averageCgpa: StateFlow<Float> = students.map { list ->
        if (list.isEmpty()) 0f else list.map { it.cgpa }.average().toFloat()
    }.stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = 0f)

    val averageAttendance: StateFlow<Float> = students.map { list ->
        if (list.isEmpty()) 0f else list.map { it.attendancePercentage }.average().toFloat()
    }.stateIn(scope = viewModelScope, started = SharingStarted.WhileSubscribed(5000), initialValue = 0f)


    fun addStudent(name: String, rollNo: String, totalClasses: Int, attendedClasses: Int, totalCredits: Float, totalGradePoints: Float) {
        viewModelScope.launch {
            repository.insertStudent(
                Student(
                    name = name,
                    rollNo = rollNo,
                    totalClasses = totalClasses,
                    attendedClasses = attendedClasses,
                    totalCredits = totalCredits,
                    totalGradePoints = totalGradePoints
                )
            )
        }
    }

    fun deleteStudent(id: Int) {
        viewModelScope.launch { repository.deleteStudent(id) }
    }

    fun addTeacher(name: String, employeeId: String, department: String) {
        viewModelScope.launch {
            repository.insertTeacher(Teacher(name = name, employeeId = employeeId, department = department))
        }
    }

    fun deleteTeacher(id: Int) {
        viewModelScope.launch { repository.deleteTeacher(id) }
    }

    fun addStaff(name: String, employeeId: String, role: String) {
        viewModelScope.launch {
            repository.insertStaff(Staff(name = name, employeeId = employeeId, role = role))
        }
    }

    fun deleteStaff(id: Int) {
        viewModelScope.launch { repository.deleteStaff(id) }
    }
    
    fun addCourse(name: String, code: String, credits: Int) {
        viewModelScope.launch {
            repository.insertCourse(Course(name = name, code = code, credits = credits))
        }
    }

    fun deleteCourse(id: Int) {
        viewModelScope.launch { repository.deleteCourse(id) }
    }
    
    // Seed test users if none
    init {
        viewModelScope.launch {
            val admin = repository.getUserByUsername("admin")
            if (admin == null) {
                repository.insertUser(User(username = "admin", passwordHash = "admin", role = "ADMIN"))
                repository.insertUser(User(username = "teacher", passwordHash = "teacher", role = "TEACHER"))
                repository.insertUser(User(username = "student", passwordHash = "student", role = "STUDENT"))
            }
        }
    }
}

class CollegeViewModelFactory(private val repository: CollegeRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CollegeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CollegeViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
