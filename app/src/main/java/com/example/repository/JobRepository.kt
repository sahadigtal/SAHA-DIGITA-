package com.example.repository

import android.content.Context
import com.example.firebase.FirebaseManager
import com.example.model.DailyJob
import com.example.model.Todo
import com.example.model.User
import kotlinx.coroutines.flow.StateFlow

class JobRepository(private val context: Context) {

    val currentUser: StateFlow<User?> = FirebaseManager.currentUser
    val jobs: StateFlow<List<DailyJob>> = FirebaseManager.jobs
    val todos: StateFlow<List<Todo>> = FirebaseManager.todos
    val isCloudSyncEnabled: StateFlow<Boolean> = FirebaseManager.isCloudSyncEnabled

    fun loginUser(email: String, password: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        FirebaseManager.login(email, password, context, onSuccess, onFailure)
    }

    fun registerUser(name: String, email: String, password: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        FirebaseManager.register(name, email, password, context, onSuccess, onFailure)
    }

    fun logoutUser() {
        FirebaseManager.logout(context)
    }

    fun createJob(job: DailyJob, onComplete: (Boolean) -> Unit) {
        FirebaseManager.addJob(job, context, onComplete)
    }

    fun updateJob(job: DailyJob, onComplete: (Boolean) -> Unit) {
        FirebaseManager.updateJob(job, context, onComplete)
    }

    fun deleteJob(jobId: String, onComplete: (Boolean) -> Unit) {
        FirebaseManager.deleteJob(jobId, context, onComplete)
    }

    fun createTodo(todo: Todo, onComplete: (Boolean) -> Unit) {
        FirebaseManager.addTodo(todo, context, onComplete)
    }

    fun updateTodo(todo: Todo, onComplete: (Boolean) -> Unit) {
        FirebaseManager.updateTodo(todo, context, onComplete)
    }

    fun deleteTodo(todoId: String, onComplete: (Boolean) -> Unit) {
        FirebaseManager.deleteTodo(todoId, context, onComplete)
    }

    fun toggleTodoCompleted(todoId: String, onComplete: (Boolean) -> Unit) {
        FirebaseManager.toggleTodoCompleted(todoId, context, onComplete)
    }

    fun uploadPhoto(photoUriString: String, onComplete: (String?) -> Unit) {
        FirebaseManager.uploadJobPhoto(photoUriString, onComplete)
    }
}
