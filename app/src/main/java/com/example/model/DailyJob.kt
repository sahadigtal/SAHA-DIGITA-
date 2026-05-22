package com.example.model

import java.text.SimpleDateFormat
import java.util.Locale

data class DailyJob(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = "Lainnya",
    val description: String = "",
    val startTime: String = "08:00",
    val endTime: String = "17:00",
    val durationMinutes: Int = 540,
    val date: String = "", // formatted as yyyy-MM-dd
    val status: String = "Belum Mulai", // Belum Mulai, Proses, Selesai
    val priority: String = "Sedang", // Rendah, Sedang, Penting
    val photoUrls: List<String> = emptyList(),
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        fun calculateDuration(start: String, end: String): Int {
            return try {
                val format = SimpleDateFormat("HH:mm", Locale.getDefault())
                val startDate = format.parse(start) ?: return 0
                val endDate = format.parse(end) ?: return 0
                
                var diffInMillis = endDate.time - startDate.time
                if (diffInMillis < 0) {
                    // Over midnight case
                    diffInMillis += 24 * 60 * 60 * 1000
                }
                (diffInMillis / (1000 * 60)).toInt()
            } catch (e: Exception) {
                0
            }
        }
    }
}
