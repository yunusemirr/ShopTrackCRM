package com.yunusemireskikara.shoptrackcrm.presentation.auth.auth.auth


import androidx.lifecycle.ViewModel
import com.yunusemireskikara.shoptrackcrm.data.model.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AuthViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        _isLoading.value = true
        repository.login(
            email,
            password,
            onSuccess = {
                _isLoading.value = false
                onSuccess()
            },
            onError = {
                _isLoading.value = false
                _error.value = it
            }
        )
    }

    fun register(
        email: String, 
        password: String, 
        firstName: String, 
        lastName: String, 
        onSuccess: () -> Unit
    ) {
        _isLoading.value = true
        repository.register(
            email,
            password,
            firstName,
            lastName,
            onSuccess = {
                _isLoading.value = false
                onSuccess()
            },
            onError = {
                _isLoading.value = false
                _error.value = it
            }
        )
    }
}