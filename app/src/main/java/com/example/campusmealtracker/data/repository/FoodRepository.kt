package com.example.campusmealtracker.data.repository

import com.example.campusmealtracker.data.model.FoodInfo

interface FoodRepository {
    fun getAllFoods(): List<FoodInfo>
    fun searchFoods(query: String): List<FoodInfo>
    fun findByName(name: String): FoodInfo?
}
