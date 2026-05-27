package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.ui.platform.LocalContext
import com.firebase.ui.auth.AuthUI
import com.firebase.ui.auth.FirebaseAuthUIActivityResultContract
import com.google.firebase.auth.FirebaseAuth
import com.example.data.Staff
import com.example.data.Student
import com.example.data.Teacher
import com.example.data.Course

@Composable
fun MainApp(viewModel: CollegeViewModel) {
    val navController = rememberNavController()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    if (currentUser == null) {
        LoginScreen(viewModel = viewModel)
    } else {
        Scaffold(
            bottomBar = {
                BottomNavBar(navController = navController, currentRole = currentUser?.role ?: "")
            }
        ) { padding ->
            NavHost(navController = navController, startDestination = "home", modifier = Modifier.padding(padding)) {
                composable("home") {
                    HomeScreen(viewModel = viewModel, navController = navController)
                }
                composable("students") {
                    StudentsScreen(viewModel = viewModel, navController = navController)
                }
                composable("teachers") {
                    TeachersScreen(viewModel = viewModel, navController = navController)
                }
                composable("staff") {
                    StaffScreen(viewModel = viewModel, navController = navController)
                }
                composable("courses") {
                    CoursesScreen(viewModel = viewModel, navController = navController)
                }
                composable("reporting") {
                    ReportingScreen(viewModel = viewModel, navController = navController)
                }
                composable("downloads") {
                    DownloadsScreen(navController = navController)
                }
                composable("ai_assistant") {
                    AiAssistantScreen(navController = navController)
                }
            }
        }
    }
}

@Composable
fun BottomNavBar(navController: NavController, currentRole: String) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(Color.White)
            .border(1.dp, Color(0xFFC4C6D0))
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavItem(
                icon = Icons.Default.Home,
                label = "Home",
                selected = currentRoute == "home",
                onClick = { navController.navigate("home") }
            )
            NavItem(
                icon = Icons.Default.Groups,
                label = "Students",
                selected = currentRoute == "students",
                onClick = { navController.navigate("students") }
            )
            
            // FAB Center
            if (currentRole == "ADMIN" || currentRole == "TEACHER") {
                Box(
                    modifier = Modifier
                        .offset(y = (-20).dp)
                        .size(56.dp)
                        .background(Color(0xFFDDE1FF), RoundedCornerShape(16.dp))
                        .border(4.dp, Color(0xFFF7F9FF), RoundedCornerShape(16.dp))
                        .clickable { navController.navigate("courses") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MenuBook, contentDescription = "Courses", tint = Color(0xFF001552))
                }
            }
            
            NavItem(
                icon = Icons.Default.Badge,
                label = "Teachers",
                selected = currentRoute == "teachers",
                onClick = { navController.navigate("teachers") }
            )
            NavItem(
                icon = Icons.Default.Settings,
                label = "Staff",
                selected = currentRoute == "staff",
                onClick = { navController.navigate("staff") }
            )
        }
    }
}

@Composable
fun NavItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(if (selected) Color(0xFFDDE1FF) else Color.Transparent)
                .padding(horizontal = 20.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (selected) Color(0xFF001552) else Color(0xFF44474E)
            )
        }
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color(0xFF001552) else Color(0xFF44474E)
        )
    }
}

@Composable
fun LoginScreen(viewModel: CollegeViewModel) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val signInLauncher = rememberLauncherForActivityResult(
        FirebaseAuthUIActivityResultContract()
    ) { res ->
        val response = res.idpResponse
        if (res.resultCode == Activity.RESULT_OK) {
            val user = FirebaseAuth.getInstance().currentUser
            // Automatically log them in as a local user for our dummy mockup
            if (user != null) {
                viewModel.firebaseLogin(user)
            }
        } else {
            Toast.makeText(context, "Sign in failed. Make sure google-services.json & Client ID are configured.", Toast.LENGTH_LONG).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FF))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Color(0xFFDDE1FF)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.AccountCircle, contentDescription = null, tint = Color(0xFF001552), modifier = Modifier.size(32.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("EduBase C", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E))
        Text("Sign in to continue", fontSize = 12.sp, color = Color(0xFF44474E))
        
        Spacer(modifier = Modifier.height(32.dp))
        
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth().testTag("login_username")
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth().testTag("login_password")
        )
        
        if (isError) {
            Text("Invalid username or password", color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = {
                viewModel.login(username, password) { success ->
                    isError = !success
                }
            },
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("login_button"),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F5B92))
        ) {
            Text("Sign In")
        }

        Spacer(modifier = Modifier.height(16.dp))
        
        Text("OR", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF44474E))

        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedButton(
            onClick = {
                try {
                    val providers = arrayListOf(
                        AuthUI.IdpConfig.GoogleBuilder().build(),
                        AuthUI.IdpConfig.PhoneBuilder().build()
                    )
                    val signInIntent = AuthUI.getInstance()
                        .createSignInIntentBuilder()
                        .setAvailableProviders(providers)
                        .build()
                    signInLauncher.launch(signInIntent)
                } catch (e: Exception) {
                    Toast.makeText(context, "Google Sign-In is not configured yet. Set up Google Services in AI Studio to use this feature.", Toast.LENGTH_LONG).show()
                }
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF4F5B92)),
            border = BorderStroke(1.dp, Color(0xFF4F5B92))
        ) {
            Icon(Icons.Default.PhoneAndroid, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Sign in with Google / Phone")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: CollegeViewModel, navController: NavController) {
    val students by viewModel.students.collectAsStateWithLifecycle()
    val teachers by viewModel.teachers.collectAsStateWithLifecycle()
    val avgCgpa by viewModel.averageCgpa.collectAsStateWithLifecycle()
    val avgAttendance by viewModel.averageAttendance.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FF))
    ) {
        // App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFDDE1FF)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.School, contentDescription = null, tint = Color(0xFF001552))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("EduBase C", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A1C1E))
                    Text("${currentUser?.role} Dashboard", fontSize = 12.sp, color = Color(0xFF44474E))
                }
            }
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFE2E2E6)).clickable {
                    viewModel.logout()
                },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Color(0xFF44474E))
            }
        }

        // Search Bar
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(Color(0xFFEEF0F6), RoundedCornerShape(24.dp))
                    .border(1.dp, Color(0xFFC4C6D0), RoundedCornerShape(24.dp))
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF44474E))
                Spacer(modifier = Modifier.width(12.dp))
                Text("Search staff or students...", color = Color(0xFF44474E), fontSize = 14.sp)
            }
        }

        // Real content
        Column(modifier = Modifier.padding(16.dp).weight(1f)) {
            // High Density Stats Grid
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    title = "STUDENTS",
                    value = "${students.size}",
                    icon = Icons.Default.Groups,
                    bgColor = Color(0xFFE1E2EC),
                    iconColor = Color(0xFF43474E)
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    title = "FACULTY",
                    value = "${teachers.size}",
                    icon = Icons.Default.Badge,
                    bgColor = Color(0xFFDDE1FF),
                    iconColor = Color(0xFF001552)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    title = "AVG CGPA",
                    value = "%.2f".format(avgCgpa),
                    icon = Icons.Default.Analytics,
                    bgColor = Color(0xFFF1E0FF),
                    iconColor = Color(0xFF21005D)
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    title = "ATTENDANCE",
                    value = "${avgAttendance.toInt()}%",
                    icon = Icons.Default.EventAvailable,
                    bgColor = Color(0xFFE0F2F1),
                    iconColor = Color(0xFF00201D)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Recent Records
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.White, RoundedCornerShape(24.dp))
                    .border(1.dp, Color(0xFFC4C6D0), RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Recent Records", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A1C1E))
                    Text("View All", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF4F5B92))
                }
                
                LazyColumn {
                    items(students.take(5)) { student ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFFFDBCB)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(student.name.take(2).uppercase(), color = Color(0xFF331200), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(student.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text("ID: ${student.rollNo}", fontSize = 11.sp, color = Color(0xFF44474E))
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("%.2f".format(student.cgpa), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4F5B92))
                                Text("CGPA", fontSize = 10.sp, color = Color(0xFF44474E))
                            }
                        }
                        HorizontalDivider(color = Color(0xFFE2E2E6))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Tools
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
                Button(
                    onClick = { 
                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                        navController.navigate("ai_assistant") 
                    },
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D47A1))
                ) {
                    Icon(Icons.Default.SmartToy, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("AI Assistant")
                }
                OutlinedButton(
                    onClick = { navController.navigate("reporting") },
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF4F5B92)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF4F5B92))
                ) {
                    Icon(Icons.Default.Calculate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Reporting")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { navController.navigate("downloads") },
                modifier = Modifier.fillMaxWidth().height(44.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF4F5B92)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF4F5B92))
            ) {
                Icon(Icons.Default.Download, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Get App (Mobile/PC)")
            }
        }
    }
}

@Composable
fun StatCard(modifier: Modifier = Modifier, title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, bgColor: Color, iconColor: Color) {
    Column(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(12.dp))
        Column {
            Text(title, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color(0xFF44474E))
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentsScreen(viewModel: CollegeViewModel, navController: NavController) {
    val students by viewModel.students.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Students") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.testTag("add_student_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Student")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(students) { student ->
                StudentCard(student = student, onDelete = { viewModel.deleteStudent(student.id) })
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var rollNo by remember { mutableStateOf("") }
        var totalClasses by remember { mutableStateOf("0") }
        var attendedClasses by remember { mutableStateOf("0") }
        var totalCredits by remember { mutableStateOf("0.0") }
        var totalGradePoints by remember { mutableStateOf("0.0") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Student") },
            text = {
                Column {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.testTag("student_name_input"))
                    OutlinedTextField(value = rollNo, onValueChange = { rollNo = it }, label = { Text("Roll No") }, modifier = Modifier.testTag("student_roll_input"))
                    OutlinedTextField(value = totalClasses, onValueChange = { totalClasses = it }, label = { Text("Total Classes") })
                    OutlinedTextField(value = attendedClasses, onValueChange = { attendedClasses = it }, label = { Text("Attended Classes") })
                    OutlinedTextField(value = totalCredits, onValueChange = { totalCredits = it }, label = { Text("Total Credits") })
                    OutlinedTextField(value = totalGradePoints, onValueChange = { totalGradePoints = it }, label = { Text("Total Grade Points") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.addStudent(
                        name = name,
                        rollNo = rollNo,
                        totalClasses = totalClasses.toIntOrNull() ?: 0,
                        attendedClasses = attendedClasses.toIntOrNull() ?: 0,
                        totalCredits = totalCredits.toFloatOrNull() ?: 0f,
                        totalGradePoints = totalGradePoints.toFloatOrNull() ?: 0f
                    )
                    showAddDialog = false
                }, modifier = Modifier.testTag("submit_student")) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun StudentCard(student: Student, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(student.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Roll No: ${student.rollNo}", style = MaterialTheme.typography.bodyMedium)
                Text("Attendance: %.1f%% (%d/%d)".format(student.attendancePercentage, student.attendedClasses, student.totalClasses), style = MaterialTheme.typography.bodyMedium)
                Text("CGPA: %.2f".format(student.cgpa), style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeachersScreen(viewModel: CollegeViewModel, navController: NavController) {
    val teachers by viewModel.teachers.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Teachers") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.testTag("add_teacher_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Teacher")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(teachers) { teacher ->
                TeacherCard(teacher = teacher, onDelete = { viewModel.deleteTeacher(teacher.id) })
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var employeeId by remember { mutableStateOf("") }
        var department by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Teacher") },
            text = {
                Column {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
                    OutlinedTextField(value = employeeId, onValueChange = { employeeId = it }, label = { Text("Employee ID") })
                    OutlinedTextField(value = department, onValueChange = { department = it }, label = { Text("Department") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.addTeacher(name, employeeId, department)
                    showAddDialog = false
                }) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun TeacherCard(teacher: Teacher, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(teacher.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Emp ID: ${teacher.employeeId}", style = MaterialTheme.typography.bodyMedium)
                Text("Dept: ${teacher.department}", style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffScreen(viewModel: CollegeViewModel, navController: NavController) {
    val staffList by viewModel.staff.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Staff") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.testTag("add_staff_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Staff")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(staffList) { staff ->
                StaffCard(staff = staff, onDelete = { viewModel.deleteStaff(staff.id) })
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var employeeId by remember { mutableStateOf("") }
        var role by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Staff") },
            text = {
                Column {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
                    OutlinedTextField(value = employeeId, onValueChange = { employeeId = it }, label = { Text("Employee ID") })
                    OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Role") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.addStaff(name, employeeId, role)
                    showAddDialog = false
                }) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun StaffCard(staff: Staff, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(staff.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Emp ID: ${staff.employeeId}", style = MaterialTheme.typography.bodyMedium)
                Text("Role: ${staff.role}", style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoursesScreen(viewModel: CollegeViewModel, navController: NavController) {
    val courses by viewModel.courses.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Courses") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            if (currentUser?.role == "ADMIN") {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Course")
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(courses) { course ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(course.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Code: ${course.code}", style = MaterialTheme.typography.bodyMedium)
                            Text("Credits: ${course.credits}", style = MaterialTheme.typography.bodyMedium)
                        }
                        if (currentUser?.role == "ADMIN") {
                            IconButton(onClick = { viewModel.deleteCourse(course.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var code by remember { mutableStateOf("") }
        var credits by remember { mutableStateOf("3") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Course") },
            text = {
                Column {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Course Name") })
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Course Code") })
                    OutlinedTextField(value = credits, onValueChange = { credits = it }, label = { Text("Credits") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.addCourse(name, code, credits.toIntOrNull() ?: 3)
                    showAddDialog = false
                }) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportingScreen(viewModel: CollegeViewModel, navController: NavController) {
    val students by viewModel.students.collectAsStateWithLifecycle()
    val staffList by viewModel.staff.collectAsStateWithLifecycle()
    val teachers by viewModel.teachers.collectAsStateWithLifecycle()
    
    val sortedStudents = students.sortedByDescending { it.cgpa }.take(10)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reports & Analytics") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Student CGPA Rankings (Top 10)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            items(sortedStudents) { student ->
                Row(
                    modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp)).border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)).padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${student.name} (${student.rollNo})", style = MaterialTheme.typography.bodyMedium)
                    Text("%.2f".format(student.cgpa), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Overall Attendance Rates", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            items(students.sortedByDescending { it.attendancePercentage }) { student ->
                Row(
                    modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp)).border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)).padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(student.name, style = MaterialTheme.typography.bodyMedium)
                    Text("%.1f%%".format(student.attendancePercentage), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Faculty Assignments Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            
            val deptGroups = teachers.groupBy { it.department }
            deptGroups.forEach { (dept, members) ->
                item {
                    Text("Department: ${if(dept.isEmpty()) "Unassigned" else dept}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
                    Text("Total Members: ${members.size}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Support Staff Roles", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            
            val roleGroups = staffList.groupBy { it.role }
            roleGroups.forEach { (role, members) ->
                item {
                    Text("Role: ${if(role.isEmpty()) "Unassigned" else role}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
                    Text("Total Count: ${members.size}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadsScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Download App", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0D47A1)),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF7F9FF))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.CloudDownload, contentDescription = null, tint = Color(0xFF0D47A1), modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("Available for Download", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E))
            Spacer(modifier = Modifier.height(8.dp))
            Text("Get the CollegeManager app for all your devices.", color = Color(0xFF44474E), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            
            Spacer(modifier = Modifier.height(32.dp))
            
            DownloadButton(icon = Icons.Default.Shop, title = "Get it on Play Store", subtitle = "Official Android App")
            Spacer(modifier = Modifier.height(16.dp))
            DownloadButton(icon = Icons.Default.Android, title = "Download APK directly", subtitle = "Requires Android 8.0+")
            Spacer(modifier = Modifier.height(16.dp))
            DownloadButton(icon = Icons.Default.PhoneIphone, title = "Download for iOS", subtitle = "Requires iOS 13.0+")
            Spacer(modifier = Modifier.height(16.dp))
            DownloadButton(icon = Icons.Default.Computer, title = "Download for Windows", subtitle = "Requires Windows 10/11")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantScreen(navController: NavController) {
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var responseText by remember { mutableStateOf("Hello! I am your AI Assistant. How can I help you manage the college today?") }
    var isThinking by remember { mutableStateOf(false) }

    // Camera Intent
    val cameraLauncher = rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            responseText = "Captured an image! Let me analyze it... Looks like a nice picture."
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Assistant") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0D47A1), titleContentColor = Color.White),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { cameraLauncher.launch(null) }) {
                        Icon(Icons.Default.CameraAlt, contentDescription = "Launch Camera", tint = Color.White)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFF1E1E1E))
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF2D2D2D))
                    .padding(16.dp),
                contentAlignment = Alignment.TopStart
            ) {
                if (isThinking) {
                    CircularProgressIndicator(color = Color(0xFF64B5F6))
                } else {
                    Text(responseText, color = Color.White, fontSize = 16.sp)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.foundation.text.BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(32.dp))
                        .background(Color(0xFF333333))
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 16.sp),
                    decorationBox = { innerTextField ->
                        if (query.isEmpty()) {
                            Text("Ask something...", color = Color(0xFF888888))
                        }
                        innerTextField()
                    }
                )
                Spacer(modifier = Modifier.width(12.dp))
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                        if (query.isNotBlank()) {
                            isThinking = true
                            // Here would be actual Gemini API call, simulating for now to avoid secrets requirement
                            // To actually use Gemini: `val generativeModel = GenerativeModel(modelName = "gemini-pro", apiKey = BuildConfig.apiKey)`
                            // `generativeModel.generateContent(query)`
                            val q = query
                            query = ""
                            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                responseText = "You said: $q\n\nI am processing this with my advanced AI capabilities. I can help with grading, analyzing attendance patterns, and predicting college statistics."
                                isThinking = false
                            }, 1500)
                        }
                    },
                    modifier = Modifier
                        .background(Color(0xFF0D47A1), CircleShape)
                        .size(48.dp)
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun DownloadButton(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String) {
    val context = LocalContext.current
    OutlinedButton(
        onClick = { Toast.makeText(context, "Download started...", Toast.LENGTH_SHORT).show() },
        modifier = Modifier.fillMaxWidth().height(72.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF0D47A1)),
        border = BorderStroke(1.dp, Color(0xFF0D47A1))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, fontSize = 12.sp, color = Color(0xFF44474E))
            }
            Icon(Icons.Default.Download, contentDescription = null, tint = Color(0xFF0D47A1))
        }
    }
}


