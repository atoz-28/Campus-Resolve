package com.campusresolve.app.data.model

enum class UserRole(val value: String) {
    STUDENT("student"),
    ADMIN("admin");

    companion object {
        fun fromFirestore(value: String?): UserRole? =
            entries.firstOrNull { it.value == value }
    }
}

data class UserProfile(
    val uid: String,
    val firstName: String,
    val middleName: String? = null,
    val lastName: String,
    val email: String,
    val role: UserRole,
    val studentNumber: String? = null
)

data class StudentRegistration(
    val firstName: String,
    val middleName: String?,
    val lastName: String,
    val email: String,
    val studentNumber: String
)
