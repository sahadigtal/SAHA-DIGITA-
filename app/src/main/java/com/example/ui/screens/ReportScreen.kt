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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QueryBuilder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DailyJob
import com.example.pdf.PdfGenerator
import com.example.ui.components.CategoryBadge
import com.example.ui.components.EmptyStateWidget
import com.example.ui.components.PageTitle
import com.example.ui.components.PrimaryButton
import com.example.ui.components.SoftCardBorder
import com.example.ui.components.SoftGrayBg
import com.example.ui.components.StatusBadge
import com.example.ui.components.TealAccent
import com.example.ui.components.TealDark
import com.example.ui.components.TealPrimary
import com.example.viewmodel.JobViewModel
import java.io.File

@Composable
fun ReportScreen(
    viewModel: JobViewModel,
    userName: String,
    onNavigateToPdfPreview: () -> Unit
) {
    val context = LocalContext.current
    val activeReportFilter by viewModel.reportFilter.collectAsState()
    val reportJobs by viewModel.reportJobs.collectAsState()

    var isGeneratingPdf by remember { mutableStateOf(false) }

    // Metrics for reports
    val totalCount = reportJobs.size
    val completedCount = reportJobs.count { it.status == "Selesai" }
    val pendingCount = reportJobs.count { it.status != "Selesai" }
    val totalDurationMinutes = reportJobs.sumOf { it.durationMinutes }
    val durationText = "${totalDurationMinutes / 60}j ${totalDurationMinutes % 60}m"

    val reportPeriodLabel = when (activeReportFilter) {
        "Hari Ini" -> viewModel.getTodayDisplayString()
        "Mingguan" -> "Minggu Ini (${viewModel.getTodayString().substringBeforeLast("-")})"
        "Bulanan" -> "Bulan Ini (${viewModel.getTodayString().substringBeforeLast("-")})"
        else -> "Rentang Custom"
    }

    Scaffold { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(SoftGrayBg)
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))

                PageTitle(
                    title = "Ekspor Laporan Kerja",
                    subtitle = "Filter dan cetak rincian log kerja Anda langsung jadi dokumen PDF"
                )

                // --- REPORT DATES SELECTOR BAR ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val reportFilters = listOf("Hari Ini", "Mingguan", "Bulanan")
                    reportFilters.forEach { filter ->
                        val isSelected = activeReportFilter == filter
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) TealPrimary else Color.White)
                                .border(1.dp, if (isSelected) TealPrimary else SoftCardBorder, RoundedCornerShape(8.dp))
                                .clickable { viewModel.setReportFilter(filter) }
                                .padding(vertical = 10.dp)
                                .testTag("report_time_filter_$filter"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = filter,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else Color.Gray
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- LIVE METRICS SUMMARY HEADER CARD ---
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SoftCardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Ringkasan $reportPeriodLabel",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TealPrimary
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ReportMetricSubRow(label = "Total Kerja", value = totalCount.toString())
                            ReportMetricSubRow(label = "Selesai", value = completedCount.toString())
                            ReportMetricSubRow(label = "Pending/Proses", value = pendingCount.toString())
                            ReportMetricSubRow(label = "Total Durasi", value = durationText)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- PDF EXPORT GENERATION ACTION BUTTON ---
                if (isGeneratingPdf) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(color = TealPrimary, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Menggambar PDF ... Silakan tunggu", fontSize = 13.sp, color = TealPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    PrimaryButton(
                        text = "Download / Ekspor PDF Laporan",
                        onClick = {
                            if (reportJobs.isEmpty()) {
                                Toast.makeText(context, "Daftar pekerjaan kosong, silakan tambah log pekerjaan harian terlebih dahulu!", Toast.LENGTH_LONG).show()
                            } else {
                                isGeneratingPdf = true
                                PdfGenerator.generateReportPdf(
                                    context = context,
                                    period = reportPeriodLabel,
                                    authorName = userName,
                                    jobs = reportJobs,
                                    callback = object : PdfGenerator.PdfCallback {
                                        override fun onPdfGenerated(file: File) {
                                            isGeneratingPdf = false
                                            viewModel.setPdfFile(file, "Penyusunan Laporan PDF Berhasil!")
                                            onNavigateToPdfPreview()
                                        }

                                        override fun onPdfGenerationError(e: Exception) {
                                            isGeneratingPdf = false
                                            Toast.makeText(context, "Gagal membuat PDF: ${e.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                )
                            }
                        },
                        modifier = Modifier.testTag("export_pdf_button")
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Pratinjau Daftar Pekerjaan Dalam Laporan:",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TealDark,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            if (reportJobs.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SoftCardBorder)
                    ) {
                        EmptyStateWidget(
                            title = "Tidak Ada Pekerjaan",
                            description = "Tambahkan log pekerjaan harian pada filter waktu ini agar berekspor mulus ke PDF.",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                items(reportJobs) { job ->
                    ReportJobItemRow(job = job)
                }
            }

            item {
                Spacer(modifier = Modifier.height(140.dp))
            }
        }
    }
}

@Composable
fun ReportMetricSubRow(
    label: String,
    value: String
) {
    Column {
        Text(text = label, fontSize = 9.sp, color = Color.Gray)
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TealDark, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
fun ReportJobItemRow(job: DailyJob) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, SoftCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(TealAccent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = TealPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = job.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TealDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${job.date} | ${job.startTime} - ${job.endTime} (${job.durationMinutes}m)",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            StatusBadge(status = job.status)
        }
    }
}
