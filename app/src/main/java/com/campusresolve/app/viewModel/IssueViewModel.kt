package com.campusresolve.app.viewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import com.campusresolve.app.data.model.CampusLocation
import com.campusresolve.app.data.repository.FirestoreIssueRepository
import com.campusresolve.app.data.repository.IssueReport
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private fun validateIssueFields(title: String, description: String, location: String): String? = when {
    title.isBlank() -> "Add a title for the report."
    title.trim().length > 120 -> "Keep the title under 120 characters."
    description.isBlank() -> "Add a description for the report."
    description.trim().length > 5_000 -> "Keep the description under 5,000 characters."
    location.isBlank() -> "Add the report location."
    location.trim().length > 150 -> "Keep the location under 150 characters."
    else -> null
}

class IssueViewModel(
    private val repository: FirestoreIssueRepository
) : ViewModel() {

    private val _issues = MutableStateFlow<List<IssueReport>>(emptyList())
    val issues: StateFlow<List<IssueReport>> = _issues.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _loadError = MutableStateFlow<String?>(null)
    val loadError: StateFlow<String?> = _loadError.asStateFlow()

    private val _locations = MutableStateFlow<List<CampusLocation>>(emptyList())
    val locations: StateFlow<List<CampusLocation>> = _locations.asStateFlow()

    private var issuesListener: ListenerRegistration? = null
    private var activeUid: String? = null
    private var activeRole: String? = null

    fun observeIssues(uid: String?, role: String?) {
        if (uid.isNullOrBlank() || role !in setOf("student", "admin")) {
            clearIdentity()
            return
        }
        if (activeUid == uid && activeRole == role && issuesListener != null) return

        issuesListener?.remove()
        _issues.value = emptyList()
        _isLoading.value = true
        _loadError.value = null
        activeUid = uid
        activeRole = role

        val callbacks: ((List<IssueReport>) -> Unit) = { reports ->
            if (activeUid == uid && activeRole == role) {
                _issues.value = reports
                _isLoading.value = false
                _loadError.value = null
            }
        }
        val onFailure: (Exception) -> Unit = { error ->
            Log.e("IssueViewModel", "Failed to load reports", error)
            if (activeUid == uid && activeRole == role) {
                _issues.value = emptyList()
                _isLoading.value = false
                _loadError.value = "Reports could not be loaded. Check your connection or account access."
            }
        }
        issuesListener = if (role == "admin") {
            repository.listenToAllIssues(callbacks, onFailure)
        } else {
            repository.listenToStudentIssues(uid, callbacks, onFailure)
        }
    }

    fun retryObservingIssues() {
        val uid = activeUid
        val role = activeRole
        if (!uid.isNullOrBlank() && role in setOf("student", "admin")) {
            issuesListener?.remove()
            issuesListener = null
            observeIssues(uid, role)
        }
    }

    private fun clearIdentity() {
        issuesListener?.remove()
        issuesListener = null
        activeUid = null
        activeRole = null
        _issues.value = emptyList()
        _isLoading.value = false
        _loadError.value = null
    }

    fun loadLocations(onFailure: (Exception) -> Unit) {
        repository.getLocations(
            onSuccess = { _locations.value = it },
            onFailure = onFailure
        )
    }

    fun addIssue(
        title: String,
        description: String,
        location: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val validationError = validateIssueFields(title, description, location)
        if (validationError != null) {
            onFailure(IllegalArgumentException(validationError))
            return
        }
        val uid = activeUid
        if (activeRole != "student" || uid.isNullOrBlank()) {
            onFailure(IllegalStateException("A verified student session is required."))
            return
        }
        repository.addIssue(
            reporterUid = uid,
            title = title,
            description = description,
            location = location,
            onSuccess = onSuccess,
            onFailure = onFailure
        )
    }

    fun updateIssueStatus(
        issueId: String,
        newStatus: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        if (activeRole != "admin") {
            onFailure(IllegalStateException("Only admins can update report status."))
            return
        }
        repository.updateIssueStatus(issueId, newStatus, onSuccess, onFailure)
    }

    fun updateIssueDetails(
        issueId: String,
        title: String,
        description: String,
        location: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val validationError = validateIssueFields(title, description, location)
        if (validationError != null) {
            onFailure(IllegalArgumentException(validationError))
            return
        }
        if (activeRole != "admin") {
            onFailure(IllegalStateException("Only admins can edit reports."))
            return
        }
        repository.updateIssueDetails(
            issueId, title, description, location, onSuccess, onFailure
        )
    }

    fun deleteIssue(
        issueId: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        if (activeRole != "admin") {
            onFailure(IllegalStateException("Only admins can delete reports."))
            return
        }
        repository.deleteIssue(issueId, onSuccess, onFailure)
    }

    override fun onCleared() {
        issuesListener?.remove()
        super.onCleared()
    }
}
