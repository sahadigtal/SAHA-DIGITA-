package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.User
import com.example.repository.JobRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: JobRepository) : ViewModel() {

    val currentUser: StateFlow<User?> = repository.currentUser
    val isCloudSyncEnabled: StateFlow<Boolean> = repository.isCloudSyncEnabled

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            _error.value = "Email dan password tidak boleh kosong!"
            return
        }
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            repository.loginUser(email, password, {
                _loading.value = false
                _error.value = null
                onSuccess()
            }, { err ->
                _loading.value = false
                _error.value = err
            })
        }
    }

    fun register(name: String, email: String, password: String, onSuccess: () -> Unit) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _error.value = "Semua kolom input wajib diisi!"
            return
        }
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            repository.registerUser(name, email, password, {
                _loading.value = false
                _error.value = null
                onSuccess()
            }, { err ->
                _loading.value = false
                _error.value = err
            })
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logoutUser()
        }
    }

    fun clearError() {
        _error.value = null
    }
}
