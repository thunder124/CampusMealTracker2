package com.example.campusmealtracker.data.repository

import com.example.campusmealtracker.data.model.FoodInfo
import com.example.campusmealtracker.data.seed.FoodSeedData

class DefaultFoodRepository : FoodRepository {
    override fun getAllFoods(): List<FoodInfo> = FoodSeedData.foods

    override fun searchFoods(query: String): List<FoodInfo> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return getAllFoods()
        return FoodSeedData.foods.filter {
            it.name.contains(trimmed, ignoreCase = true) ||
                    it.category.contains(trimmed, ignoreCase = true)
        }
    }

    override fun findByName(name: String): FoodInfo? {
        return FoodSeedData.foods.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }
    }
}
