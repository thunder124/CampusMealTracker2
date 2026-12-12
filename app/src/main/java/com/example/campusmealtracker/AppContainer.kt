package com.example.campusmealtracker

import android.content.Context
import com.example.campusmealtracker.data.repository.DefaultFoodRepository
import com.example.campusmealtracker.data.repository.FileMealRepository
import com.example.campusmealtracker.data.repository.FoodRepository
import com.example.campusmealtracker.data.repository.MealRepository

interface AppContainer {
    val foodRepository: FoodRepository
    val mealRepository: MealRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    override val foodRepository: FoodRepository by lazy {
        DefaultFoodRepository()
    }

    override val mealRepository: MealRepository by lazy {
        FileMealRepository(context)
    }
}
