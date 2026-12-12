package com.example.campusmealtracker.data.model

data class FoodInfo(
    val id: Int,
    val name: String,
    val category: String,
    val caloriesPer100g: Double,
    val carbsPer100g: Double,
    val proteinPer100g: Double,
    val fatPer100g: Double
)
