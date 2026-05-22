package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueryBuilder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DailyJob
import com.example.model.Todo
import com.example.ui.components.CategoryBadge
import com.example.ui.components.EmptyStateWidget
import com.example.ui.components.PageTitle
import com.example.ui.components.PriorityBadge
import com.example.ui.components.SoftCardBorder
import com.example.ui.components.SoftGrayBg
import com.example.ui.components.StatusBadge
import com.example.ui.components.TealAccent
import com.example.ui.components.TealDark
import com.example.ui.components.TealPrimary
import com.example.viewmodel.JobViewModel

@Composable
fun DashboardScreen(
    viewModel: JobViewModel,
    userName: String,
    onNavigateToAddJob: () -> Unit,
    onNavigateToJobDetail: (String) -> Unit,
    onNavigateToTodoList: () -> Unit
) {
    val jobs by viewModel.jobs.collectAsState()
    val todos by viewModel.todos.collectAsState()

    val todayStr = viewModel.getTodayString()
    val todayDisplay = viewModel.getTodayDisplayString()

    // Metric Filters
    val todayJobs = jobs.filter { it.date == todayStr }
    val totalCount = todayJobs.size
    val completedCount = todayJobs.count { it.status == "Selesai" }
    val pendingCount = todayJobs.count { it.status != "Selesai" }
    val totalDurationMinutes = todayJobs.sumOf { it.durationMinutes }

    val hours = totalDurationMinutes / 60
    val minutes = totalDurationMinutes % 60
    val durationText = if (hours > 0) "${hours}j ${minutes}m" else "${minutes}m"

    val todayTodos = todos.filter { it.dueDate == todayStr }.take(4)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddJob,
                containerColor = TealPrimary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .testTag("add_job_fab")
                    .padding(bottom = 60.dp) // Cushion above Navigation Bar
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Pekerjaan")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(SoftGrayBg)
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                // Profile & Greeting Heading
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Halo, $userName!",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = TealDark
                        )
                        Text(
                            text = todayDisplay,
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(TealAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = userName.take(1).uppercase(),
                            color = TealDark,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // --- STATS OVERVIEW CARDS (2x2 Grid) ---
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCard(
                            label = "Total Pekerjaan",
                            value = totalCount.toString(),
                            icon = Icons.Default.ListAlt,
                            iconColor = TealPrimary,
                            bgColor = TealAccent,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            label = "Pekerjaan Selesai",
                            value = completedCount.toString(),
                            icon = Icons.Default.CheckCircle,
                            iconColor = Color(0xFF2E7D32),
                            bgColor = Color(0xFFE8F5E9),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCard(
                            label = "Sisa Pending / Proses",
                            value = pendingCount.toString(),
                            icon = Icons.Default.PendingActions,
                            iconColor = Color(0xFFEF6C00),
                            bgColor = Color(0xFFFFF3E0),
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            label = "Total Durasi Kerja",
                            value = durationText,
                            icon = Icons.Default.QueryBuilder,
                            iconColor = Color(0xFF6A1B9A),
                            bgColor = Color(0xFFF3E5F5),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // --- TODAY'S DAILY JOB SECTION ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pekerjaan Hari Ini",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealDark
                    )
                    
                    Text(
                        text = "Tambah Cepat",
                        fontSize = 13.sp,
                        color = TealPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { onNavigateToAddJob() }
                            .testTag("quick_add_job_label")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            if (todayJobs.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        EmptyStateWidget(
                            title = "Belum Ada Pekerjaan",
                            description = "Catatan kerjaan harian Anda hari ini masih kosong. Klik Tambah Pekerjaan untuk memulai!",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                items(todayJobs) { job ->
                    DashboardJobItemCard(
                        job = job,
                        onClick = {
                            viewModel.selectJob(job.id)
                            onNavigateToJobDetail(job.id)
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))

                // --- TO-DO LIST SHORT SUMMARY SECTION ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "To-Do List Terkini",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealDark
                    )
                    
                    Text(
                        text = "Lihat Semua",
                        fontSize = 13.sp,
                        color = TealPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { onNavigateToTodoList() }
                            .testTag("view_all_todos_label")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            if (todayTodos.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .padding(bottom = 100.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        EmptyStateWidget(
                            title = "Tidak Ada Target To-Do",
                            description = "Belum ada rencana to-do list untuk hari ini.",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                items(todayTodos) { todo ->
                    DashboardTodoRow(
                        todo = todo,
                        onToggle = { viewModel.toggleTodoCompleted(todo.id) }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(100.dp)) // Avoid final element hidden under bottom navigation
                }
            }
        }
    }
}

@Composable
fun StatCard(
    label: String,
    value: String,
    icon: ImageVector,
    iconColor: Color,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SoftCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = label,
                    fontSize = 10.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = value,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TealDark,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

@Composable
fun DashboardJobItemCard(
    job: DailyJob,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SoftCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${job.startTime} - ${job.endTime}",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                StatusBadge(status = job.status)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = job.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TealDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (job.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = job.description,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CategoryBadge(category = job.category)
                    PriorityBadge(priority = job.priority)
                }

                if (job.photoUrls.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(TealAccent)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "📸 Ada Foto",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = TealPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardTodoRow(
    todo: Todo,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SoftCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggle,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = if (todo.isCompleted) Icons.Default.CheckCircle else Icons.Default.PendingActions,
                        contentDescription = "Toggle Complete",
                        tint = if (todo.isCompleted) TealPrimary else Color.LightGray,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = todo.title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (todo.isCompleted) Color.Gray else TealDark,
                        textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            PriorityBadge(priority = todo.priority)
        }
    }
}
