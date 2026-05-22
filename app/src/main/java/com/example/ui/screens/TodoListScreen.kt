package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Todo
import com.example.ui.components.CustomTextField
import com.example.ui.components.EmptyStateWidget
import com.example.ui.components.PageTitle
import com.example.ui.components.PrimaryButton
import com.example.ui.components.PriorityBadge
import com.example.ui.components.SoftCardBorder
import com.example.ui.components.SoftGrayBg
import com.example.ui.components.TealAccent
import com.example.ui.components.TealDark
import com.example.ui.components.TealPrimary
import com.example.viewmodel.JobViewModel

@Composable
fun TodoListScreen(
    viewModel: JobViewModel,
    onNavigateToCreateJobFromTodo: () -> Unit
) {
    val context = LocalContext.current
    val testList by viewModel.filteredTodos.collectAsState()
    val activeFilter by viewModel.todoFilter.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var editingTodo by remember { mutableStateOf<Todo?>(null) }

    var todoTitle by remember { mutableStateOf("") }
    var todoDesc by remember { mutableStateOf("") }
    var todoPriority by remember { mutableStateOf("Sedang") }
    var todoDueDate by remember { mutableStateOf("") }

    // Floating dialog launch triggers
    fun openAddTodo() {
        editingTodo = null
        todoTitle = ""
        todoDesc = ""
        todoPriority = "Sedang"
        todoDueDate = viewModel.getTodayString()
        showDialog = true
    }

    fun openEditTodo(todo: Todo) {
        editingTodo = todo
        todoTitle = todo.title
        todoDesc = todo.description
        todoPriority = todo.priority
        todoDueDate = todo.dueDate
        showDialog = true
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { openAddTodo() },
                containerColor = TealPrimary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .testTag("add_todo_fab")
                    .padding(bottom = 60.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Tugas")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SoftGrayBg)
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            PageTitle(
                title = "To-Do List Kerja",
                subtitle = "Siapkan daftar tugas harian sebelum mulai dicatat"
            )

            // --- HORIZONTAL CHIPS FILTER BAR ---
            val filterChips = listOf("Semua", "Hari Ini", "Pending", "Selesai", "Penting")
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(filterChips) { filter ->
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (activeFilter == filter) TealPrimary else Color.White)
                            .border(1.dp, if (activeFilter == filter) TealPrimary else SoftCardBorder, CircleShape)
                            .clickable { viewModel.setTodoFilter(filter) }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .testTag("filter_chip_$filter")
                    ) {
                        Text(
                            text = filter,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (activeFilter == filter) Color.White else Color.Gray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // --- CHECKLIST LAZY COLUMN ---
            if (testList.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    EmptyStateWidget(
                        title = "Daftar Tugas Kosong",
                        description = "Tidak ada tugas dengan filter '$activeFilter' saat ini. Mulailah dengan membuat tugas baru!",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(testList) { todo ->
                        TodoCardItem(
                            todo = todo,
                            onToggleComplete = { viewModel.toggleTodoCompleted(todo.id) },
                            onEdit = { openEditTodo(todo) },
                            onDelete = {
                                viewModel.deleteTodo(todo.id) { success ->
                                    if (success) Toast.makeText(context, "Hapus tugas berhasil", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onConvertToJob = {
                                viewModel.convertTodoToJob(todo) { prefilledJob ->
                                    // Set form to start with this job preset title & description is handled by navigation trigger
                                    // Trigger Navigation route form redirect!
                                    onNavigateToCreateJobFromTodo()
                                }
                            }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(140.dp))
                    }
                }
            }
        }

        // --- DIALOG MODAL ADD / EDIT TODO ---
        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text(if (editingTodo == null) "Tambah To-Do baru" else "Edit To-Do") },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CustomTextField(
                            value = todoTitle,
                            onValueChange = { todoTitle = it },
                            label = "Judul Tugas",
                            placeholder = "Isikan judul...",
                            testTag = "input_todo_title"
                        )
                        CustomTextField(
                            value = todoDesc,
                            onValueChange = { todoDesc = it },
                            label = "Deskripsi / Langkah",
                            placeholder = "Tulis deskripsi detail...",
                            testTag = "input_todo_desc"
                        )
                        CustomTextField(
                            value = todoDueDate,
                            onValueChange = { todoDueDate = it },
                            label = "Jatuh Tempo (yyyy-MM-dd)",
                            placeholder = "2026-05-22",
                            testTag = "input_todo_due"
                        )

                        // Priorities Dialog Selector Row
                        Column {
                            Text("Prioritas", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TealDark)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("Rendah", "Sedang", "Penting").forEach { priorityStr ->
                                    val isSelected = todoPriority == priorityStr
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isSelected) TealAccent else Color.White)
                                            .border(1.dp, if (isSelected) TealPrimary else SoftCardBorder, RoundedCornerShape(6.dp))
                                            .clickable { todoPriority = priorityStr }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(priorityStr, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSelected) TealPrimary else Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        modifier = Modifier.testTag("todo_dialog_save_button"),
                        onClick = {
                            if (todoTitle.isBlank()) {
                                Toast.makeText(context, "Judul tugas wajib diisi!", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.saveTodo(
                                    id = editingTodo?.id,
                                    title = todoTitle.trim(),
                                    description = todoDesc.trim(),
                                    priority = todoPriority,
                                    dueDate = todoDueDate
                                ) { success ->
                                    if (success) {
                                        showDialog = false
                                        Toast.makeText(context, "Berhasil disimpan", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        }
                    ) {
                        Text("Simpan", color = TealPrimary, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Batal", color = Color.Gray)
                    }
                }
            )
        }
    }
}

@Composable
fun TodoCardItem(
    todo: Todo,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onConvertToJob: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, SoftCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Checklist Status circle and Labels
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.Top
                ) {
                    IconButton(
                        onClick = onToggleComplete,
                        modifier = Modifier
                            .testTag("toggle_todo_${todo.id}")
                            .size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (todo.isCompleted) Icons.Default.CheckCircle else Icons.Default.PendingActions,
                            contentDescription = "Toggle Toodo",
                            tint = if (todo.isCompleted) TealPrimary else Color.LightGray,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = todo.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (todo.isCompleted) Color.Gray else TealDark,
                            textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (todo.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = todo.description,
                                fontSize = 12.sp,
                                color = Color.Gray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        
                        // Due date
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Dateline: ${todo.dueDate}",
                            fontSize = 10.sp,
                            color = Color.Gray,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )
                    }
                }

                PriorityBadge(priority = todo.priority)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action row buttons inside Todo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Use style outlined button to make todo a Daily Job card
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(TealAccent)
                        .clickable { onConvertToJob() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("convert_todo_job_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = TealPrimary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Kerjakan",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TealPrimary
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(28.dp).testTag("edit_todo_${todo.id}")) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit To-Do", tint = Color.Gray, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp).testTag("delete_todo_${todo.id}")) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus To-Do", tint = Color.Red.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
