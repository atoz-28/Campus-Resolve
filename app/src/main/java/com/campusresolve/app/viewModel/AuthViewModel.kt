package com.campusresolve.app.viewModel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import com.campusresolve.app.data.model.StudentRegistration
import com.campusresolve.app.data.repository.AuthRepository
import com.campusresolve.app.data.repository.FirestoreUserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthViewModel(
    private val repository: AuthRepository = AuthRepository(),
    private val userRepository: FirestoreUserRepository = FirestoreUserRepository()
) : ViewModel() {

    private val _currentUser = MutableStateFlow(repository.getLoginUser())
    val currentUser: StateFlow<String?> = _currentUser.asStateFlow()

    private val _currentRole = MutableStateFlow<String?>(null)
    val currentRole: StateFlow<String?> = _currentRole.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _profileSetupPending = MutableStateFlow(false)
    val profileSetupPending: StateFlow<Boolean> = _profileSetupPending.asStateFlow()

    private var pendingRegistration: StudentRegistration? = null
    private var pendingRegistrationUid: String? = null

    fun resolveCurrentRole(onResolved: (String?) -> Unit) {
        repository.resolveCurrentRole { role ->
            _currentRole.value = role
            if (role == null) {
                repository.logout()
                _currentUser.value = null
            } else {
                _currentUser.value = repository.getLoginUser()
            }
            onResolved(role)
        }
    }

    fun register(
        firstName: String,
        middleName: String,
        lastName: String,
        email: String,
        studentNumber: String,
        password: String
    ) {
        if (firstName.isBlank() || lastName.isBlank() || email.isBlank() ||
            studentNumber.isBlank() || password.isBlank()
        ) {
            _errorMessage.value = "Complete all required fields."
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            _errorMessage.value = "Enter a valid email address."
            return
        }
        if (password.length < 6) {
            _errorMessage.value = "Password must be at least 6 characters."
            return
        }

        val registration = StudentRegistration(
            firstName = firstName,
            middleName = middleName,
            lastName = lastName,
            email = email,
            studentNumber = studentNumber
        )
        pendingRegistration = registration
        _profileSetupPending.value = false
        _errorMessage.value = null

        repository.register(email, password) { success, message ->
            if (!success) {
                _errorMessage.value = message
                return@register
            }

            val uid = repository.currentUid()
            if (uid == null) {
                _errorMessage.value = "Account created, but its profile could not be initialized."
                _profileSetupPending.value = true
                return@register
            }
            pendingRegistrationUid = uid
            savePendingStudentProfile()
        }
    }

    fun retryStudentProfileCreation() {
        savePendingStudentProfile()
    }

    private fun savePendingStudentProfile() {
        val uid = pendingRegistrationUid
        val registration = pendingRegistration
        if (uid == null || registration == null) {
            _errorMessage.value = "Sign in again to finish setting up your student profile."
            _profileSetupPending.value = true
            return
        }

        _profileSetupPending.value = true
        userRepository.createStudentProfile(uid, registration) { error ->
            if (error == null) {
                _profileSetupPending.value = false
                pendingRegistration = null
                pendingRegistrationUid = null
                _currentUser.value = repository.getLoginUser()
                _currentRole.value = "student"
                _errorMessage.value = null
            } else {
                _errorMessage.value =
                    "Your account exists, but the student profile could not be saved. Retry when connected."
                _profileSetupPending.value = true
            }
        }
    }

    fun login(email: String, password: String, requestedRole: String) {
        if (email.isBlank() || password.isBlank()) {
            _errorMessage.value = "Email and password are required"
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            _errorMessage.value = "Enter a valid email address."
            return
        }

        _errorMessage.value = null
        repository.login(email, password, requestedRole) { success, message ->
            if (success) {
                _currentUser.value = repository.getLoginUser()
                _currentRole.value = requestedRole
                _errorMessage.value = null
            } else {
                _currentUser.value = null
                _currentRole.value = null
                _errorMessage.value = message
            }
        }
    }

    fun sendPasswordReset(email: String, onResult: (String) -> Unit) {
        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            onResult("Enter a valid email address first.")
            return
        }
        repository.sendPasswordReset(email) { success, message ->
            onResult(message)
            if (!success) _errorMessage.value = message
        }
    }

    fun logout() {
        repository.logout()
        _currentUser.value = null
        _currentRole.value = null
        _errorMessage.value = null
    }

    fun getLoginUser(): String? = repository.getLoginUser()

    fun currentUid(): String? = repository.currentUid()

    fun isLogin(): Boolean = repository.isLogin()

    fun clearError() {
        _errorMessage.value = null
    }
}
