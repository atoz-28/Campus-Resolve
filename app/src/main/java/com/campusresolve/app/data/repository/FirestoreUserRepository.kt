package com.campusresolve.app.data.repository

import com.campusresolve.app.data.model.StudentRegistration
import com.campusresolve.app.data.model.UserProfile
import com.campusresolve.app.data.model.UserRole
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class FirestoreUserRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    fun createStudentProfile(
        uid: String,
        registration: StudentRegistration,
        onResult: (Exception?) -> Unit
    ) {
        val profile = UserProfile(
            uid = uid,
            firstName = registration.firstName.trim(),
            middleName = registration.middleName?.trim()?.ifBlank { null },
            lastName = registration.lastName.trim(),
            email = registration.email.trim(),
            role = UserRole.STUDENT,
            studentNumber = registration.studentNumber.trim()
        )

        val document = hashMapOf<String, Any>(
            "first_name" to profile.firstName,
            "Last_name" to profile.lastName,
            "email" to profile.email,
            "role" to profile.role.value,
            "student_number" to profile.studentNumber.orEmpty(),
            "created_at" to FieldValue.serverTimestamp()
        )
        profile.middleName?.let { document["middle_name"] = it }

        val reference = db.collection("users").document(uid)
        db.runTransaction { transaction ->
            val existing = transaction.get(reference)
            check(!existing.exists()) { "A user profile already exists for this account." }
            transaction.set(reference, document)
        }.addOnSuccessListener {
            onResult(null)
        }.addOnFailureListener { error ->
            onResult(error)
        }
    }

    fun getProfile(
        uid: String,
        onResult: (UserProfile?, Exception?) -> Unit
    ) {
        db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { snapshot ->
                if (!snapshot.exists()) {
                    onResult(null, null)
                    return@addOnSuccessListener
                }

                val role = UserRole.fromFirestore(snapshot.getString("role"))
                if (role == null) {
                    onResult(null, IllegalArgumentException("Unsupported user role."))
                    return@addOnSuccessListener
                }

                onResult(
                    UserProfile(
                        uid = snapshot.id,
                        firstName = snapshot.getString("first_name").orEmpty(),
                        middleName = snapshot.getString("middle_name"),
                        lastName = snapshot.getString("Last_name").orEmpty(),
                        email = snapshot.getString("email").orEmpty(),
                        role = role,
                        studentNumber = snapshot.getString("student_number")
                    ),
                    null
                )
            }
            .addOnFailureListener { error -> onResult(null, error) }
    }
}
