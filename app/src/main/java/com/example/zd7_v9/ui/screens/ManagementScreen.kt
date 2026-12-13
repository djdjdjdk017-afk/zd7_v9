package com.example.zd7_v9.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.zd7_v9.AuthPrefs
import com.example.zd7_v9.Role
import com.example.zd7_v9.ui.viewmodel.ManagementViewModel
import com.example.zd7_v9.data.local.*
import android.app.DatePickerDialog
import android.widget.Toast
import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagementScreen() {
    val context = LocalContext.current
    val userRole = AuthPrefs.getRole(context) ?: Role.STUDENT
    val viewModel: ManagementViewModel = viewModel()

    val universities by viewModel.universities.collectAsState()
    val students by viewModel.students.collectAsState()
    val teachers by viewModel.teachers.collectAsState()
    val specialties by viewModel.specialties.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val canEdit = userRole == Role.MINISTRY

    var selectedStudentDetails by remember { mutableStateOf<StudentWithDetails?>(null) }
    var selectedTeacherDetails by remember { mutableStateOf<TeacherWithDetails?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) { Text("Вузы", modifier = Modifier.padding(16.dp)) }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) { Text("Студенты", modifier = Modifier.padding(16.dp)) }
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }) { Text("Преподаватели", modifier = Modifier.padding(16.dp)) }
        }

        if (!canEdit) {
            Text("Вы вошли как ${userRole.displayName}. Редактирование недоступно.", color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
        }

        // --- ВУЗЫ ---
        if (selectedTab == 0) {
            LazyColumn(modifier = Modifier.padding(16.dp)) {
                items(universities) { uni ->
                    ListItem(
                        headlineContent = { Text(uni.name) },
                        supportingContent = { Text(uni.region) },
                        trailingContent = {
                            if (canEdit) {
                                IconButton(onClick = { viewModel.deleteUniversity(uni) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Удалить")
                                }
                            }
                        }
                    )
                }
            }
        }
        // --- СТУДЕНТЫ ---
        else if (selectedTab == 1) {
            var showAddDialog by remember { mutableStateOf(false) }

            LazyColumn(modifier = Modifier.padding(16.dp)) {
                if (canEdit) {
                    item {
                        Button(onClick = { showAddDialog = true }, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                            Text("Добавить студента")
                        }
                    }
                }
                items(students) { details ->
                    val student = details.student
                    val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
                    val formattedDate = dateFormat.format(Date(student.birthDate))

                    ListItem(
                        modifier = Modifier.clickable { selectedStudentDetails = details },
                        headlineContent = { Text(student.fullName) },
                        supportingContent = {
                            Column {
                                Text("Дата рождения: $formattedDate")
                                Text("Балл: ${student.certificateScore} | Бюджет: ${if (student.isBudget) "Да" else "Нет"}")
                            }
                        },
                        trailingContent = {
                            if (canEdit) {
                                IconButton(onClick = { viewModel.deleteStudent(student) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Удалить")
                                }
                            }
                        }
                    )
                }
            }

            if (showAddDialog) {
                AddStudentDialog(universities, specialties, onDismiss = { showAddDialog = false },
                    onAdd = { name, score, isBudget, birthDate, specialtyId, login, pass ->
                        viewModel.addStudent(name, score, isBudget, birthDate, specialtyId, login, pass,
                            onError = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() })
                        showAddDialog = false
                    }
                )
            }

            if (selectedStudentDetails != null) {
                val details = selectedStudentDetails!!
                AlertDialog(
                    onDismissRequest = { selectedStudentDetails = null },
                    title = { Text("Карточка студента") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("ФИО: ${details.student.fullName}", fontWeight = FontWeight.Bold)
                            Text("Логин: ${details.student.login}")
                            if (canEdit) {
                                Text("Пароль: ${details.student.password}", color = MaterialTheme.colorScheme.error)
                            }
                            Text("Балл: ${details.student.certificateScore}")
                            Text("Статус: ${if (details.student.isBudget) "Бюджет" else "Внебюджет"}")
                            HorizontalDivider()
                            Text("ВУЗ: ${details.universityName ?: "Не указан"}")
                            Text("Специальность: ${details.specialtyName ?: "Не указана"}")
                        }
                    },
                    confirmButton = { TextButton(onClick = { selectedStudentDetails = null }) { Text("Закрыть") } }
                )
            }
        }
        // --- ПРЕПОДАВАТЕЛИ ---
        else if (selectedTab == 2) {
            var showAddTeacherDialog by remember { mutableStateOf(false) }

            LazyColumn(modifier = Modifier.padding(16.dp)) {
                if (canEdit) {
                    item {
                        Button(onClick = { showAddTeacherDialog = true }, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                            Text("Добавить преподавателя")
                        }
                    }
                }
                items(teachers) { details ->
                    val teacher = details.teacher
                    val isOverworked = teacher.workloadHours > 1440

                    ListItem(
                        modifier = Modifier.clickable { selectedTeacherDetails = details },
                        headlineContent = { Text(teacher.fullName) },
                        supportingContent = {
                            Column {
                                // ВМЕСТО ЛОГИНА ПОКАЗЫВАЕМ ВУЗ
                                Text("ВУЗ: ${details.universityName ?: "Не указан"}")
                                Text("Часы: ${teacher.workloadHours} / 1440")
                                if (isOverworked) {
                                    Text("ПРЕМИЯ начислена!", color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        },
                        trailingContent = {
                            if (canEdit) {
                                IconButton(onClick = { viewModel.deleteTeacher(teacher) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Удалить")
                                }
                            }
                        }
                    )
                }
            }

            if (showAddTeacherDialog) {
                AddTeacherDialog(
                    universities = universities,
                    specialties = specialties,
                    onDismiss = { showAddTeacherDialog = false },
                    onAdd = { name, hours, login, pass, specialtyId ->
                        // ВАЖНО: Передаем onError для показа ошибки
                        viewModel.addTeacher(
                            fullName = name,
                            hours = hours,
                            login = login,
                            password = pass,
                            specialtyId = specialtyId,
                            onError = { errorMsg ->
                                Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                            }
                        )
                        showAddTeacherDialog = false
                    }
                )
            }

            if (selectedTeacherDetails != null) {
                val details = selectedTeacherDetails!!
                AlertDialog(
                    onDismissRequest = { selectedTeacherDetails = null },
                    title = { Text("Карточка преподавателя") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("ФИО: ${details.teacher.fullName}", fontWeight = FontWeight.Bold)
                            Text("Логин: ${details.teacher.login}")
                            if (canEdit) {
                                Text("Пароль: ${details.teacher.password}", color = MaterialTheme.colorScheme.error)
                            }
                            val hours = details.teacher.workloadHours
                            Text("Нагрузка: $hours часов")
                            if (hours > 1440) {
                                Text("Превышение на ${hours - 1440} ч. Начислена премия!", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                            HorizontalDivider()
                            Text("ВУЗ: ${details.universityName ?: "Не указан"}")
                            Text("Специальность: ${details.specialtyName ?: "Не указана"}")
                        }
                    },
                    confirmButton = { TextButton(onClick = { selectedTeacherDetails = null }) { Text("Закрыть") } }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStudentDialog(
    universities: List<University>, specialties: List<Specialty>,
    onDismiss: () -> Unit, onAdd: (String, Double, Boolean, Long, Long, String, String) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var score by remember { mutableStateOf("") }
    var isBudget by remember { mutableStateOf(false) }
    var login by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val initialCalendar = Calendar.getInstance().apply { set(2008, Calendar.JANUARY, 1) }
    var birthDate by remember { mutableStateOf(initialCalendar.timeInMillis) }

    var expandedUni by remember { mutableStateOf(false) }
    var expandedSpec by remember { mutableStateOf(false) }
    var selectedUni by remember { mutableStateOf<University?>(null) }
    var selectedSpec by remember { mutableStateOf<Specialty?>(null) }

    val availableSpecialties = if (selectedUni != null) specialties.filter { it.universityId == selectedUni!!.id } else emptyList()
    val maxDate = System.currentTimeMillis() - (16L * 365 * 24 * 60 * 60 * 1000)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новый студент") },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("ФИО") })
                OutlinedTextField(value = score, onValueChange = { if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d*$"))) score = it }, label = { Text("Балл") })

                ExposedDropdownMenuBox(expanded = expandedUni, onExpandedChange = { expandedUni = !expandedUni }) {
                    OutlinedTextField(value = selectedUni?.name ?: "Выберите ВУЗ", onValueChange = {}, readOnly = true, label = { Text("Университет") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedUni) }, modifier = Modifier.menuAnchor().fillMaxWidth())
                    ExposedDropdownMenu(expanded = expandedUni, onDismissRequest = { expandedUni = false }) {
                        universities.forEach { uni -> DropdownMenuItem(text = { Text(uni.name) }, onClick = { selectedUni = uni; selectedSpec = null; expandedUni = false }) }
                    }
                }
                ExposedDropdownMenuBox(expanded = expandedSpec, onExpandedChange = { if (selectedUni != null) expandedSpec = !expandedSpec }) {
                    OutlinedTextField(value = selectedSpec?.name ?: "Выберите специальность", onValueChange = {}, readOnly = true, enabled = selectedUni != null, label = { Text("Специальность") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedSpec) }, modifier = Modifier.menuAnchor().fillMaxWidth())
                    ExposedDropdownMenu(expanded = expandedSpec, onDismissRequest = { expandedSpec = false }) {
                        availableSpecialties.forEach { spec -> DropdownMenuItem(text = { Text(spec.name) }, onClick = { selectedSpec = spec; expandedSpec = false }) }
                    }
                }

                OutlinedTextField(value = login, onValueChange = { login = it }, label = { Text("Логин для входа") })
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Пароль") })

                OutlinedButton(onClick = {
                    val dp = DatePickerDialog(context, { _, y, m, d -> val c = Calendar.getInstance(); c.set(y, m, d); birthDate = c.timeInMillis }, initialCalendar.get(Calendar.YEAR), initialCalendar.get(Calendar.MONTH), initialCalendar.get(Calendar.DAY_OF_MONTH))
                    dp.datePicker.maxDate = maxDate; dp.show()
                }, modifier = Modifier.fillMaxWidth()) {
                    Text("Дата рождения: ${SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date(birthDate))}")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isBudget, onCheckedChange = { isBudget = it }); Text("Бюджет")
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank() && score.isNotBlank() && selectedSpec != null && login.isNotBlank() && password.isNotBlank()) {
                    onAdd(name, score.toDoubleOrNull() ?: 0.0, isBudget, birthDate, selectedSpec!!.id, login, password)
                } else Toast.makeText(context, "Заполните все поля", Toast.LENGTH_SHORT).show()
            }) { Text("Добавить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTeacherDialog(
    universities: List<University>,
    specialties: List<Specialty>,
    onDismiss: () -> Unit,
    onAdd: (String, Int, String, String, Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var hours by remember { mutableStateOf("") }
    var login by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var expandedUni by remember { mutableStateOf(false) }
    var expandedSpec by remember { mutableStateOf(false) }
    var selectedUni by remember { mutableStateOf<University?>(null) }
    var selectedSpec by remember { mutableStateOf<Specialty?>(null) }

    val availableSpecialties = if (selectedUni != null) specialties.filter { it.universityId == selectedUni!!.id } else emptyList()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новый преподаватель") },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("ФИО") })
                OutlinedTextField(value = hours, onValueChange = { if (it.isEmpty() || it.matches(Regex("^\\d*$"))) hours = it }, label = { Text("Часы нагрузки") })
                OutlinedTextField(value = login, onValueChange = { login = it }, label = { Text("Логин") })
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Пароль") })

                ExposedDropdownMenuBox(expanded = expandedUni, onExpandedChange = { expandedUni = !expandedUni }) {
                    OutlinedTextField(value = selectedUni?.name ?: "Выберите ВУЗ", onValueChange = {}, readOnly = true, label = { Text("Университет") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedUni) }, modifier = Modifier.menuAnchor().fillMaxWidth())
                    ExposedDropdownMenu(expanded = expandedUni, onDismissRequest = { expandedUni = false }) {
                        universities.forEach { uni -> DropdownMenuItem(text = { Text(uni.name) }, onClick = { selectedUni = uni; selectedSpec = null; expandedUni = false }) }
                    }
                }

                ExposedDropdownMenuBox(expanded = expandedSpec, onExpandedChange = { if (selectedUni != null) expandedSpec = !expandedSpec }) {
                    OutlinedTextField(value = selectedSpec?.name ?: "Выберите специальность", onValueChange = {}, readOnly = true, enabled = selectedUni != null, label = { Text("Специальность") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedSpec) }, modifier = Modifier.menuAnchor().fillMaxWidth())
                    ExposedDropdownMenu(expanded = expandedSpec, onDismissRequest = { expandedSpec = false }) {
                        availableSpecialties.forEach { spec -> DropdownMenuItem(text = { Text(spec.name) }, onClick = { selectedSpec = spec; expandedSpec = false }) }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank() && hours.isNotBlank() && login.isNotBlank() && password.isNotBlank() && selectedSpec != null) {
                    onAdd(name, hours.toIntOrNull() ?: 0, login, password, selectedSpec!!.id)
                }
            }) { Text("Добавить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}