package com.healthcoach.app

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.*
import com.google.firebase.firestore.ktx.toObject

class FirestoreDailyProgressRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private fun uid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("User belum login (uid null).")

    private fun col(): CollectionReference =
        db.collection("user")
            .document(uid())
            .collection("daily_progress")

    fun listenAll(
        onUpdate: (List<DailyProgressModel>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return col()
            .orderBy("dateKey", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    onError(err)
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { it.toObject<DailyProgressModel>() } ?: emptyList()
                onUpdate(list)
            }
    }

    fun upsert(
        dateKey: String,
        weightKg: Double?,
        foodNote: String,
        activityNote: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val data = hashMapOf<String, Any?>(
            "dateKey" to dateKey,
            "weightKg" to weightKg, // harus Number
            "foodNote" to foodNote,
            "activityNote" to activityNote,
            "updatedAt" to FieldValue.serverTimestamp()
        )

        col().document(dateKey)
            .set(data, SetOptions.merge())
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }

    fun delete(
        dateKey: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        col().document(dateKey)
            .delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onFailure(it) }
    }
}
