package com.example.model

data class Todo(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val priority: String = "Sedang", // Rendah, Sedang, Penting
    val dueDate: String = "", // formatted as yyyy-MM-dd
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
