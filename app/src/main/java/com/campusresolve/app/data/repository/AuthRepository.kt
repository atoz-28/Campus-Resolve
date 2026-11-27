package com.campusresolve.app.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun register(
        email: String,
        password: String,
        onResult: (Boolean, String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnCompleteListener { result ->
                if (result.isSuccessful) {
                    onResult(true, "Registration Successful")
                } else {
                    onResult(false, result.exception?.message ?: "Registration failed")
                }
            }
    }

    fun login(
        email: String,
        password: String,
        requestedRole: String,
        onResult: (Boolean, String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email.trim(), password)
            .addOnSuccessListener { result ->
                val user = result.user
                if (user == null) {
                    onResult(false, "Unable to verify this account.")
                    return@addOnSuccessListener
                }

                when (requestedRole) {
                    "admin" -> verifyAdminProfile(user, onResult)
                    "student" -> verifyStudentProfileOrLegacy(user, onResult)
                    else -> rejectRole(onResult)
                }
            }
            .addOnFailureListener { error ->
                onResult(false, error.message ?: "Login Failed")
            }
    }

    private fun verifyAdminProfile(
        user: FirebaseUser,
        onResult: (Boolean, String) -> Unit
    ) {
        db.collection("users")
            .document(user.uid)
            .get(Source.SERVER)
            .addOnSuccessListener { profile ->
                if (profile.getString("role") == "admin") {
                    onResult(true, "Login Successful")
                } else {
                    rejectRole(onResult)
                }
            }
            .addOnFailureListener {
                auth.signOut()
                onResult(
                    false,
                    "Unable to verify administrator access. Check your connection and account profile."
                )
            }
    }

    private fun verifyStudentProfileOrLegacy(
        user: FirebaseUser,
        onResult: (Boolean, String) -> Unit
    ) {
        db.collection("users")
            .document(user.uid)
            .get(Source.SERVER)
            .addOnSuccessListener { profile ->
                when {
                    profile.exists() && profile.getString("role") == "student" ->
                        onResult(true, "Login Successful")

                    profile.exists() ->
                        rejectRole(onResult)

                    else ->
                        verifyLegacyStudentClaim(user, onResult)
                }
            }
            .addOnFailureListener {
                // Keep existing Student login available for accounts that do not yet
                // have a readable users/{uid} profile. This fallback never grants Admin.
                verifyLegacyStudentClaim(user, onResult)
            }
    }

    private fun verifyLegacyStudentClaim(
        user: FirebaseUser,
        onResult: (Boolean, String) -> Unit
    ) {
        user.getIdToken(true)
            .addOnSuccessListener { token ->
                val claimRole = token.claims["role"] as? String
                if (claimRole == null || claimRole == "student") {
                    onResult(true, "Login Successful")
                } else {
                    rejectRole(onResult)
                }
            }
            .addOnFailureListener {
                auth.signOut()
                onResult(false, "Unable to verify this account. Please try again.")
            }
    }

    private fun rejectRole(onResult: (Boolean, String) -> Unit) {
        auth.signOut()
        onResult(
            false,
            "This account is not authorized for the selected account type."
        )
    }

    fun resolveCurrentRole(onResult: (String?) -> Unit) {
        val user = auth.currentUser
        if (user == null) {
            onResult(null)
            return
        }

        db.collection("users")
            .document(user.uid)
            .get(Source.SERVER)
            .addOnSuccessListener { profile ->
                when {
                    profile.exists() && profile.getString("role") == "admin" ->
                        onResult("admin")

                    profile.exists() && profile.getString("role") == "student" ->
                        onResult("student")

                    profile.exists() ->
                        onResult(null)

                    else ->
                        resolveLegacyStudentRole(user, onResult)
                }
            }
            .addOnFailureListener {
                // A claim may preserve legacy Student access, but can never restore Admin.
                resolveLegacyStudentRole(user, onResult)
            }
    }

    private fun resolveLegacyStudentRole(
        user: FirebaseUser,
        onResult: (String?) -> Unit
    ) {
        user.getIdToken(true)
            .addOnSuccessListener { token ->
                val claimRole = token.claims["role"] as? String
                onResult(if (claimRole == null || claimRole == "student") "student" else null)
            }
            .addOnFailureListener { onResult(null) }
    }

    fun sendPasswordReset(email: String, onResult: (Boolean, String) -> Unit) {
        if (email.isBlank()) {
            onResult(false, "Enter your email address first.")
            return
        }
        auth.sendPasswordResetEmail(email.trim())
            .addOnSuccessListener {
                onResult(true, "Password reset instructions have been sent.")
            }
            .addOnFailureListener { error ->
                onResult(false, error.message ?: "Unable to send password reset instructions.")
            }
    }

    fun logout() = auth.signOut()

    fun getLoginUser(): String? = auth.currentUser?.email

    fun currentUid(): String? = auth.currentUser?.uid

    fun isLogin(): Boolean = auth.currentUser != null
}
