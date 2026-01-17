package com.healthcoach.app

import com.google.firebase.Timestamp

data class DailyProgressModel(
    val dateKey: String = "",
    val weightKg: Double? = null,
    val foodNote: String = "",
    val activityNote: String = "",
    val updatedAt: Timestamp? = null
)
