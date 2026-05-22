package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.DailyJob
import com.example.model.Todo
import com.example.repository.JobRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class JobViewModel(private val repository: JobRepository) : ViewModel() {

    val jobs: StateFlow<List<DailyJob>> = repository.jobs
    val todos: StateFlow<List<Todo>> = repository.todos

    // Filters for Todos
    private val _todoFilter = MutableStateFlow("Semua") // Semua, Hari Ini, Pending, Selesai, Penting
    val todoFilter = _todoFilter.asStateFlow()

    // Screen selection reference for active viewing
    private val _selectedJobId = MutableStateFlow<String?>(null)
    val selectedJobId = _selectedJobId.asStateFlow()

    val selectedJob: StateFlow<DailyJob?> = combine(jobs, _selectedJobId) { list, id ->
        list.firstOrNull { it.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Filtered Todos
    val filteredTodos: StateFlow<List<Todo>> = combine(todos, _todoFilter) { list, filter ->
        val todayStr = getTodayString()
        when (filter) {
            "Hari Ini" -> list.filter { it.dueDate == todayStr }
            "Pending" -> list.filter { !it.isCompleted }
            "Selesai" -> list.filter { it.isCompleted }
            "Penting" -> list.filter { it.priority == "Penting" }
            else -> list
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Date range filters for PDF and Custom Report
    private val _reportFilter = MutableStateFlow("Hari Ini") // Hari Ini, Mingguan, Bulanan, Custom
    val reportFilter = _reportFilter.asStateFlow()

    private val _reportStartDate = MutableStateFlow(getTodayString())
    val reportStartDate = _reportStartDate.asStateFlow()

    private val _reportEndDate = MutableStateFlow(getTodayString())
    val reportEndDate = _reportEndDate.asStateFlow()

    // Generated Report list of Jobs
    val reportJobs: StateFlow<List<DailyJob>> = combine(jobs, _reportFilter, _reportStartDate, _reportEndDate) { list, filter, start, end ->
        val today = getTodayString()
        when (filter) {
            "Hari Ini" -> list.filter { it.date == today }
            "Mingguan" -> {
                val cal = Calendar.getInstance()
                cal.set(Calendar.DAY_OF_WEEK, cal.firstDayOfWeek)
                val startWeek = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
                cal.add(Calendar.DAY_OF_WEEK, 6)
                val endWeek = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
                list.filter { it.date in startWeek..endWeek }
            }
            "Bulanan" -> {
                val monthPrefix = today.substring(0, 7) // yyyy-MM
                list.filter { it.date.startsWith(monthPrefix) }
            }
            "Custom" -> {
                list.filter { it.date in start..end }
            }
            else -> list
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Path representing the export PDF outcome
    private val _generatedPdfFile = MutableStateFlow<File?>(null)
    val generatedPdfFile = _generatedPdfFile.asStateFlow()

    private val _pdfGeneratedMessage = MutableStateFlow<String?>(null)
    val pdfGeneratedMessage = _pdfGeneratedMessage.asStateFlow()

    // Form Temporary Images logic
    private val _uploadedPhotoUrl = MutableStateFlow<String?>(null)
    val uploadedPhotoUrl = _uploadedPhotoUrl.asStateFlow()

    private val _isLoadingPhoto = MutableStateFlow(false)
    val isLoadingPhoto = _isLoadingPhoto.asStateFlow()

    fun selectJob(id: String?) {
        _selectedJobId.value = id
    }

    fun setTodoFilter(filter: String) {
        _todoFilter.value = filter
    }

    fun setReportFilter(filter: String, start: String = "", end: String = "") {
        _reportFilter.value = filter
        if (start.isNotEmpty()) _reportStartDate.value = start
        if (end.isNotEmpty()) _reportEndDate.value = end
    }

    fun clearPdfMessage() {
        _pdfGeneratedMessage.value = null
    }

    fun setPdfFile(file: File?, message: String? = null) {
        _generatedPdfFile.value = file
        if (message != null) {
            _pdfGeneratedMessage.value = message
        }
    }

    fun getTodayString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    fun getTodayDisplayString(): String {
        val format = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale( "id", "ID"))
        return format.format(Date())
    }

    // JOB ACTIONS
    fun saveJob(
        id: String?,
        title: String,
        category: String,
        description: String,
        startTime: String,
        endTime: String,
        date: String,
        status: String,
        priority: String,
        photoUrl: String,
        notes: String,
        onComplete: (Boolean) -> Unit
    ) {
        val duration = DailyJob.calculateDuration(startTime, endTime)
        val photoList = if (photoUrl.isNotBlank()) listOf(photoUrl) else emptyList()

        if (id == null) {
            // New job mapping
            val newJob = DailyJob(
                title = title,
                category = category,
                description = description,
                startTime = startTime,
                endTime = endTime,
                durationMinutes = duration,
                date = if (date.isBlank()) getTodayString() else date,
                status = status,
                priority = priority,
                photoUrls = photoList,
                notes = notes,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            repository.createJob(newJob, onComplete)
        } else {
            // Edit existing
            val existingJob = jobs.value.firstOrNull { it.id == id } ?: return
            val updatedJob = existingJob.copy(
                title = title,
                category = category,
                description = description,
                startTime = startTime,
                endTime = endTime,
                durationMinutes = duration,
                date = if (date.isBlank()) getTodayString() else date,
                status = status,
                priority = priority,
                photoUrls = photoList,
                notes = notes,
                updatedAt = System.currentTimeMillis()
            )
            repository.updateJob(updatedJob, onComplete)
        }
    }

    fun deleteJob(jobId: String, onComplete: (Boolean) -> Unit) {
        repository.deleteJob(jobId, onComplete)
    }

    // TODO ACTIONS
    fun saveTodo(
        id: String?,
        title: String,
        description: String,
        priority: String,
        dueDate: String,
        onComplete: (Boolean) -> Unit
    ) {
        val finalDueDate = if (dueDate.isBlank()) getTodayString() else dueDate
        if (id == null) {
            val newTodo = Todo(
                title = title,
                description = description,
                priority = priority,
                dueDate = finalDueDate
            )
            repository.createTodo(newTodo, onComplete)
        } else {
            val existingTodo = todos.value.firstOrNull { it.id == id } ?: return
            val updatedTodo = existingTodo.copy(
                title = title,
                description = description,
                priority = priority,
                dueDate = finalDueDate,
                updatedAt = System.currentTimeMillis()
            )
            repository.updateTodo(updatedTodo, onComplete)
        }
    }

    fun deleteTodo(todoId: String, onComplete: (Boolean) -> Unit) {
        repository.deleteTodo(todoId, onComplete)
    }

    fun toggleTodoCompleted(todoId: String) {
        repository.toggleTodoCompleted(todoId) {}
    }

    // Convert Todo into Daily Job Form Starter helper
    fun convertTodoToJob(todo: Todo, onComplete: (DailyJob) -> Unit) {
        val todayStr = getTodayString()
        val generatedJob = DailyJob(
            title = todo.title,
            description = todo.description,
            priority = todo.priority,
            date = todayStr,
            status = "Belum Mulai"
        )
        // Mark as completed
        repository.updateTodo(todo.copy(isCompleted = true, updatedAt = System.currentTimeMillis())) {}
        onComplete(generatedJob)
    }

    // Photo uploading handler
    fun setPhotoUrl(url: String?) {
        _uploadedPhotoUrl.value = url
    }

    fun uploadPhoto(photoPath: String) {
        _isLoadingPhoto.value = true
        repository.uploadPhoto(photoPath) { url ->
            _uploadedPhotoUrl.value = url
            _isLoadingPhoto.value = false
        }
    }
}
