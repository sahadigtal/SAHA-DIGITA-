package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.components.CategoryBadge
import com.example.ui.components.PageTitle
import com.example.ui.components.PriorityBadge
import com.example.ui.components.SoftCardBorder
import com.example.ui.components.SoftGrayBg
import com.example.ui.components.StatusBadge
import com.example.ui.components.TealDark
import com.example.ui.components.TealPrimary
import com.example.viewmodel.JobViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobDetailScreen(
    viewModel: JobViewModel,
    jobId: String,
    onNavigateToEdit: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val selectedJob by viewModel.selectedJob.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Pekerjaan", fontWeight = FontWeight.Bold, color = TealDark) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("detail_back_button")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = TealPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { onNavigateToEdit(jobId) }, modifier = Modifier.testTag("detail_edit_button")) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Pekerjaan", tint = TealPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { paddingValues ->
        val job = selectedJob
        if (job == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SoftGrayBg),
                contentAlignment = Alignment.Center
            ) {
                Text("Memuat data...", color = TealDark)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SoftGrayBg)
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CategoryBadge(category = job.category)
                    PriorityBadge(priority = job.priority)
                    StatusBadge(status = job.status)
                }

                Spacer(modifier = Modifier.height(8.dp))

                PageTitle(
                    title = job.title,
                    subtitle = "Log kerja tersimpan"
                )

                // --- DETAIL CARD METADATA ---
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SoftCardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DetailRow(
                            icon = Icons.Default.CalendarToday,
                            label = "Tanggal",
                            value = job.date
                        )
                        DetailRow(
                            icon = Icons.Default.History,
                            label = "Waktu Kerja",
                            value = "${job.startTime} - ${job.endTime}"
                        )
                        DetailRow(
                            icon = Icons.Default.Timer,
                            label = "Durasi Kerja",
                            value = "${job.durationMinutes} Menit"
                        )
                    }
                }

                // --- DESCRIPTION BOX ---
                Text(
                    text = "Deskripsi Pekerjaan",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TealDark,
                    modifier = Modifier.padding(top = 16.dp, bottom = 6.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SoftCardBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (job.description.isNotBlank()) job.description else "Tidak ada deskripsi.",
                            fontSize = 13.sp,
                            color = if (job.description.isNotBlank()) TealDark else Color.Gray,
                            lineHeight = 20.sp
                        )
                    }
                }

                // --- PHOTO DOCUMENTVIEW ---
                if (job.photoUrls.isNotEmpty()) {
                    val url = job.photoUrls[0]
                    Text(
                        text = "Dokumentasi Foto",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealDark,
                        modifier = Modifier.padding(top = 16.dp, bottom = 6.dp)
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SoftCardBorder)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            ) {
                                AsyncImage(
                                    model = url,
                                    contentDescription = "Dokumentasi Foto Kerja",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                }

                // --- NOTES BOX ---
                if (job.notes.isNotBlank()) {
                    Text(
                        text = "Catatan Tambahan",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealDark,
                        modifier = Modifier.padding(top = 16.dp, bottom = 6.dp)
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SoftCardBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = job.notes,
                                fontSize = 13.sp,
                                color = TealDark,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Delete Action button
                OutlinedButton(
                    onClick = {
                        viewModel.deleteJob(job.id) { success ->
                            if (success) {
                                Toast.makeText(context, "Pekerjaan berhasil dihapus", Toast.LENGTH_SHORT).show()
                                onNavigateBack()
                            } else {
                                Toast.makeText(context, "Gagal menghapus", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("delete_job_button"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                    border = BorderStroke(1.dp, Color.Red),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = Color.Red)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Hapus Pekerjaan", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

@Composable
fun DetailRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFFE0F2F1)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(16.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = label, fontSize = 10.sp, color = Color.Gray)
            Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TealDark, modifier = Modifier.padding(top = 1.dp))
        }
    }
}
