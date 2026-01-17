package com.healthcoach.app

data class BulkingItem(
    val dayNumber: String, // Nama hari
    val description: String, // Deskripsi
    val imageResource: Int, // Gambar
    val isCompleted: Boolean // Status selesai
)

