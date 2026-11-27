package com.campusresolve.app.data.repository

import com.campusresolve.app.data.model.CampusLocation
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.Timestamp

private fun invalidIssueFields(title: String, description: String, location: String): String? = when {
    title.isBlank() -> "Add a title for the report."
    title.trim().length > 120 -> "Keep the title under 120 characters."
    description.isBlank() -> "Add a description for the report."
    description.trim().length > 5_000 -> "Keep the description under 5,000 characters."
    location.isBlank() -> "Add the report location."
    location.trim().length > 150 -> "Keep the location under 150 characters."
    else -> null
}

data class IssueReport(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val location: String = "",
    val status: String = "Pending",
    val reporterUid: String? = null,
    val createdAt: Timestamp? = null
)

class FirestoreIssueRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    fun addIssue(
        reporterUid: String,
        title: String,
        description: String,
        location: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        invalidIssueFields(title, description, location)?.let {
            onFailure(IllegalArgumentException(it))
            return
        }
        val authenticatedUid = auth.currentUser?.uid
        if (authenticatedUid.isNullOrBlank()) {
            onFailure(IllegalStateException("Sign in before submitting a report."))
            return
        }
        if (reporterUid != authenticatedUid) {
            onFailure(IllegalStateException("Your sign-in session changed. Please sign in again."))
            return
        }

        val issue = hashMapOf(
            "title" to title,
            "description" to description,
            "location" to location,
            "status" to "Pending",
            "reporter_uid" to authenticatedUid,
            "created_at" to FieldValue.serverTimestamp(),
            "updated_at" to FieldValue.serverTimestamp()
        )

        db.collection("coll_issues")
            .add(issue)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener(onFailure)
    }

    fun listenToStudentIssues(
        uid: String,
        onSuccess: (List<IssueReport>) -> Unit,
        onFailure: (Exception) -> Unit
    ): ListenerRegistration {
        return db.collection("coll_issues")
            .whereEqualTo("reporter_uid", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onFailure(error)
                    return@addSnapshotListener
                }
                onSuccess(snapshot?.documents.orEmpty().map(::toIssueReport))
            }
    }

    fun listenToAllIssues(
        onSuccess: (List<IssueReport>) -> Unit,
        onFailure: (Exception) -> Unit
    ): ListenerRegistration {
        return db.collection("coll_issues")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onFailure(error)
                    return@addSnapshotListener
                }
                onSuccess(snapshot?.documents.orEmpty().map(::toIssueReport))
            }
    }

    private fun toIssueReport(document: com.google.firebase.firestore.DocumentSnapshot) =
        IssueReport(
            id = document.id,
            title = document.getString("title").orEmpty(),
            description = document.getString("description").orEmpty(),
            location = document.getString("location").orEmpty(),
            status = document.getString("status") ?: "Pending",
            reporterUid = document.getString("reporter_uid"),
            createdAt = document.getTimestamp("created_at")
        )

    fun updateIssueStatus(
        issueId: String,
        newStatus: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        if (newStatus !in setOf("Pending", "In Progress", "Resolved")) {
            onFailure(IllegalArgumentException("Unsupported report status."))
            return
        }
        db.collection("coll_issues")
            .document(issueId)
            .update(
                "status", newStatus,
                "updated_at", FieldValue.serverTimestamp()
            )
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener(onFailure)
    }

    fun updateIssueDetails(
        issueId: String,
        title: String,
        description: String,
        location: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        invalidIssueFields(title, description, location)?.let {
            onFailure(IllegalArgumentException(it))
            return
        }
        db.collection("coll_issues")
            .document(issueId)
            .update(
                mapOf(
                    "title" to title,
                    "description" to description,
                    "location" to location,
                    "updated_at" to FieldValue.serverTimestamp()
                )
            )
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener(onFailure)
    }

    fun deleteIssue(
        issueId: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        db.collection("coll_issues")
            .document(issueId)
            .delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener(onFailure)
    }

    fun getLocations(
        onSuccess: (List<CampusLocation>) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        db.collection("location")
            .get()
            .addOnSuccessListener { snapshot ->
                onSuccess(snapshot.documents.map { document ->
                    CampusLocation(
                        id = document.id,
                        locationId = document.getString("location_id").orEmpty(),
                        building = document.getString("building").orEmpty(),
                        room = document.getString("room").orEmpty(),
                        description = document.getString("description").orEmpty()
                    )
                })
            }
            .addOnFailureListener(onFailure)
    }
}
