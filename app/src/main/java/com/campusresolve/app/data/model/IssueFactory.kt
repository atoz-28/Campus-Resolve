
package com.campusresolve.app.data.model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.campusresolve.app.data.repository.AuthRepository
import com.campusresolve.app.data.repository.FirestoreIssueRepository
import com.campusresolve.app.viewModel.AuthViewModel
import com.campusresolve.app.viewModel.IssueViewModel

class IssueFactory(
    private val repository: FirestoreIssueRepository,
    private val authRepository: AuthRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(IssueViewModel::class.java)) {
            return IssueViewModel(repository) as T
        }

        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            return AuthViewModel(authRepository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
