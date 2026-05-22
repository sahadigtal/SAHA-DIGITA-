package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.DailyJob
import com.example.ui.components.CustomTextField
import com.example.ui.components.PageTitle
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SoftCardBorder
import com.example.ui.components.SoftGrayBg
import com.example.ui.components.TealAccent
import com.example.ui.components.TealDark
import com.example.ui.components.TealPrimary
import com.example.viewmodel.JobViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditJobScreen(
    viewModel: JobViewModel,
    jobId: String?,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val jobs by viewModel.jobs.collectAsState()
    val editJob = remember(jobId, jobs) {
        jobs.firstOrNull { it.id == jobId }
    }

    // Form inputs states
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Marketing") }
    var description by remember { mutableStateOf("") }
    var startTime by remember { mutableStateOf("09:00") }
    var endTime by remember { mutableStateOf("17:00") }
    var date by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Belum Mulai") }
    var priority by remember { mutableStateOf("Sedang") }
    var photoUrl by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    // Init values if editing
    LaunchedEffect(editJob) {
        if (editJob != null) {
            title = editJob.title
            category = editJob.category
            description = editJob.description
            startTime = editJob.startTime
            endTime = editJob.endTime
            date = editJob.date
            status = editJob.status
            priority = editJob.priority
            photoUrl = if (editJob.photoUrls.isNotEmpty()) editJob.photoUrls[0] else ""
            notes = editJob.notes
        } else {
            // Set current date string default
            date = viewModel.getTodayString()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (jobId == null) "Tambah Pekerjaan" else "Edit Pekerjaan", fontWeight = FontWeight.Bold, color = TealDark) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("back_button")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = TealPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SoftGrayBg)
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            PageTitle(
                title = if (jobId == null) "Log Baru" else "Update Log Kerja",
                subtitle = "Catat rincian log harian secara tuntas & profesional"
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SoftCardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Title field
                    CustomTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = "Judul Pekerjaan",
                        placeholder = "e.g. Desain Poster Promo Instagram",
                        leadingIcon = Icons.Default.Title,
                        testTag = "job_title_input"
                    )

                    // Category Selection Chips
                    Column {
                        Text("Kategori Pekerjaan", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TealDark)
                        Spacer(modifier = Modifier.height(8.dp))
                        val categories = listOf("Marketing", "Design", "Writing", "Meeting", "Support", "Lainnya")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            categories.take(3).forEach { cat ->
                                CategoryChip(
                                    label = cat,
                                    isSelected = category == cat,
                                    onClick = { category = cat }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            categories.takeLast(3).forEach { cat ->
                                CategoryChip(
                                    label = cat,
                                    isSelected = category == cat,
                                    onClick = { category = cat }
                                )
                            }
                        }
                    }

                    // Times
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CustomTextField(
                            value = startTime,
                            onValueChange = { startTime = it },
                            label = "Jam Mulai",
                            placeholder = "09:00",
                            leadingIcon = Icons.Default.Schedule,
                            modifier = Modifier.weight(1f),
                            testTag = "start_time_input"
                        )
                        CustomTextField(
                            value = endTime,
                            onValueChange = { endTime = it },
                            label = "Jam Selesai",
                            placeholder = "11:30",
                            leadingIcon = Icons.Default.Schedule,
                            modifier = Modifier.weight(1f),
                            testTag = "end_time_input"
                        )
                    }

                    // Date String Input
                    CustomTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = "Tanggal Pekerjaan (yyyy-MM-dd)",
                        placeholder = "2026-05-22",
                        leadingIcon = Icons.Default.Schedule,
                        testTag = "job_date_input"
                    )

                    // Description Field
                    CustomTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = "Deskripsi Pekerjaan",
                        placeholder = "Apa saja yang Anda selesaikan pada pekerjaan ini?",
                        leadingIcon = Icons.Default.Description,
                        singleLine = false,
                        modifier = Modifier.height(110.dp),
                        testTag = "job_description_input"
                    )

                    // Priority Selector
                    Column {
                        Text("Prioritas", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TealDark)
                        Spacer(modifier = Modifier.height(8.dp))
                        val priorities = listOf("Rendah", "Sedang", "Penting")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            priorities.forEach { prio ->
                                PrioritySelectionChip(
                                    label = prio,
                                    isSelected = priority == prio,
                                    onClick = { priority = prio },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Status Selection Selector
                    Column {
                        Text("Status Pekerjaan", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TealDark)
                        Spacer(modifier = Modifier.height(8.dp))
                        val statuses = listOf("Belum Mulai", "Proses", "Selesai")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            statuses.forEach { stat ->
                                StatusSelectionChip(
                                    label = stat,
                                    isSelected = status == stat,
                                    onClick = { status = stat },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Photo Documentation Upload
                    Column {
                        Text("Foto Dokumentasi", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TealDark)
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        CustomTextField(
                            value = photoUrl,
                            onValueChange = { photoUrl = it },
                            label = "URL Foto / Klik Preset di bawah",
                            placeholder = "Format link URL (https://...)",
                            leadingIcon = Icons.Default.Image,
                            testTag = "photo_url_input"
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Preset mock photo options for fast quick demo selection
                        Text("Klik preset foto cepat untuk demonstasi:", fontSize = 10.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val samplePhotos = listOf(
                                "Medsos Ads" to "https://images.unsplash.com/photo-1460925895917-afdab827c52f?w=400&auto=format&fit=crop&q=40",
                                "Corporate" to "https://images.unsplash.com/photo-1542744094-3a31f103e35f?w=400&auto=format&fit=crop&q=40",
                                "Code UI" to "https://images.unsplash.com/photo-1551434678-e076c223a692?w=400&auto=format&fit=crop&q=40"
                            )
                            samplePhotos.forEach { (name, url) ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (photoUrl == url) TealAccent else Color.LightGray.copy(alpha = 0.2f))
                                        .border(1.dp, if (photoUrl == url) TealPrimary else Color.Transparent, RoundedCornerShape(6.dp))
                                        .clickable { photoUrl = url }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(name, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (photoUrl == url) TealPrimary else Color.Gray)
                                }
                            }
                        }

                        if (photoUrl.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            ) {
                                AsyncImage(
                                    model = photoUrl,
                                    contentDescription = "Dokumentasi",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }

                    // Notes Field
                    CustomTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = "Catatan Tambahan (Opsional)",
                        placeholder = "Tulislah link dokumen, evaluasi, budget, dsb.",
                        leadingIcon = Icons.Default.Note,
                        testTag = "job_notes_input"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    PrimaryButton(
                        text = if (jobId == null) "Simpan Pekerjaan" else "Perbarui Pekerjaan",
                        onClick = {
                            if (title.isBlank()) {
                                Toast.makeText(context, "Judul Pekerjaan tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.saveJob(
                                    id = jobId,
                                    title = title.trim(),
                                    category = category,
                                    description = description.trim(),
                                    startTime = startTime.trim(),
                                    endTime = endTime.trim(),
                                    date = date.trim(),
                                    status = status,
                                    priority = priority,
                                    photoUrl = photoUrl.trim(),
                                    notes = notes.trim()
                                ) { success ->
                                    if (success) {
                                        Toast.makeText(context, "Berhasil disimpan!", Toast.LENGTH_SHORT).show()
                                        onNavigateBack()
                                    } else {
                                        Toast.makeText(context, "Terjadi kesalahan!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        },
                        testTag = "save_job_button"
                    )
                }
            }
            Spacer(modifier = Modifier.height(120.dp))
        }
    }
}

@Composable
fun CategoryChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (isSelected) TealPrimary else TealAccent)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) Color.White else TealDark
        )
    }
}

@Composable
fun PrioritySelectionChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (activeBg, activeText, inactiveBg) = when (label) {
        "Penting" -> Triple(Color(0xFFFFEBEE), Color(0xFFC62828), Color(0xFFFAFAFA))
        "Sedang" -> Triple(Color(0xFFE3F2FD), Color(0xFF1565C0), Color(0xFFFAFAFA))
        else -> Triple(Color(0xFFEEEEEE), Color(0xFF424242), Triple(Color(0xFFEEEEEE), Color(0xFF424242), Color(0xFFFAFAFA)).third)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) activeBg else Color.White)
            .border(
                border = BorderStroke(1.5.dp, if (isSelected) activeText else SoftCardBorder),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) activeText else Color.Gray
        )
    }
}

@Composable
fun StatusSelectionChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (activeBg, activeText) = when (label) {
        "Selesai" -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        "Proses" -> Color(0xFFFFF3E0) to Color(0xFFEF6C00)
        else -> Color(0xFFECEFF1) to Color(0xFF455A64)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) activeBg else Color.White)
            .border(
                border = BorderStroke(1.5.dp, if (isSelected) activeText else SoftCardBorder),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) activeText else Color.Gray
        )
    }
}
