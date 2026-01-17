package com.healthcoach.app

data class Recipe(
    val name: String,
    val imageResource: Int,
    val caraMembuat: String? = null,
    val caraMemasak: String? = null
)

