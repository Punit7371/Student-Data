package com.example.data

import kotlinx.coroutines.flow.Flow

class CollegeRepository(private val dao: CollegeDao) {
    val allStudents: Flow<List<Student>> = dao.getAllStudents()
    val allTeachers: Flow<List<Teacher>> = dao.getAllTeachers()
    val allStaff: Flow<List<Staff>> = dao.getAllStaff()
    val allCourses: Flow<List<Course>> = dao.getAllCourses()

    suspend fun insertStudent(student: Student) {
        dao.insertStudent(student)
    }

    suspend fun deleteStudent(id: Int) {
        dao.deleteStudentById(id)
    }

    suspend fun insertTeacher(teacher: Teacher) {
        dao.insertTeacher(teacher)
    }

    suspend fun deleteTeacher(id: Int) {
        dao.deleteTeacherById(id)
    }

    suspend fun insertStaff(staff: Staff) {
        dao.insertStaff(staff)
    }

    suspend fun deleteStaff(id: Int) {
        dao.deleteStaffById(id)
    }
    
    suspend fun insertCourse(course: Course) {
        dao.insertCourse(course)
    }

    suspend fun deleteCourse(id: Int) {
        dao.deleteCourseById(id)
    }

    suspend fun getUserByUsername(username: String): User? {
        return dao.getUserByUsername(username)
    }

    suspend fun insertUser(user: User) {
        dao.insertUser(user)
    }
}
