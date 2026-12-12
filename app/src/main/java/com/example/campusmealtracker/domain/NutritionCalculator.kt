package com.example.campusmealtracker.domain

import com.example.campusmealtracker.data.model.FoodInfo
import com.example.campusmealtracker.data.model.MealFoodEntry
import com.example.campusmealtracker.data.model.MealRecord
import com.example.campusmealtracker.data.model.MealType
import java.time.LocalDate
import kotlin.math.round

object NutritionCalculator {

    private fun roundToOneDecimalPlace(value: Double): Double = round(value * 10.0) / 10.0

    fun calculateEntry(food: FoodInfo, grams: Double): MealFoodEntry {
        if (grams <= 0.0) {
            return MealFoodEntry(food.name, grams, 0.0, 0.0, 0.0, 0.0)
        }
        val factor = grams / 100.0
        return MealFoodEntry(
            foodName = food.name,
            grams = grams,
            calories = roundToOneDecimalPlace(food.caloriesPer100g * factor),
            carbs = roundToOneDecimalPlace(food.carbsPer100g * factor),
            protein = roundToOneDecimalPlace(food.proteinPer100g * factor),
            fat = roundToOneDecimalPlace(food.fatPer100g * factor)
        )
    }

    fun calculateCustomEntry(
        name: String,
        grams: Double,
        kcalPer100g: Double,
        carbsPer100g: Double,
        proteinPer100g: Double,
        fatPer100g: Double
    ): MealFoodEntry {
        if (grams <= 0.0) {
            return MealFoodEntry(name, grams, 0.0, 0.0, 0.0, 0.0)
        }
        val factor = grams / 100.0
        return MealFoodEntry(
            foodName = name,
            grams = grams,
            calories = roundToOneDecimalPlace(kcalPer100g * factor),
            carbs = roundToOneDecimalPlace(carbsPer100g * factor),
            protein = roundToOneDecimalPlace(proteinPer100g * factor),
            fat = roundToOneDecimalPlace(fatPer100g * factor)
        )
    }

    fun summarizeNutrients(entries: List<MealFoodEntry>): NutrientSummary {
        val tCals = entries.sumOf { it.calories }
        val tCarbs = entries.sumOf { it.carbs }
        val tProtein = entries.sumOf { it.protein }
        val tFat = entries.sumOf { it.fat }

        val carbCals = tCarbs * 4.0
        val proCals = tProtein * 4.0
        val fatCals = tFat * 9.0
        val totalMacroCals = carbCals + proCals + fatCals

        val carbRatio = if (totalMacroCals > 0) roundToOneDecimalPlace((carbCals / totalMacroCals) * 100.0) else 0.0
        val proRatio = if (totalMacroCals > 0) roundToOneDecimalPlace((proCals / totalMacroCals) * 100.0) else 0.0
        val fatRatio = if (totalMacroCals > 0) roundToOneDecimalPlace((fatCals / totalMacroCals) * 100.0) else 0.0

        return NutrientSummary(
            totalCalories = roundToOneDecimalPlace(tCals),
            totalCarbs = roundToOneDecimalPlace(tCarbs),
            totalProtein = roundToOneDecimalPlace(tProtein),
            totalFat = roundToOneDecimalPlace(tFat),
            carbCalorieRatio = carbRatio,
            proteinCalorieRatio = proRatio,
            fatCalorieRatio = fatRatio
        )
    }

    fun summarizeByDate(meals: List<MealRecord>): List<DailyMealSummary> {
        val grouped = meals.groupBy { it.date }
        return grouped.map { (dateStr, dateMeals) ->
            DailyMealSummary(
                date = dateStr,
                mealCount = dateMeals.size,
                totalCalories = roundToOneDecimalPlace(dateMeals.sumOf { it.totalCalories }),
                totalCarbs = roundToOneDecimalPlace(dateMeals.sumOf { it.totalCarbs }),
                totalProtein = roundToOneDecimalPlace(dateMeals.sumOf { it.totalProtein }),
                totalFat = roundToOneDecimalPlace(dateMeals.sumOf { it.totalFat }),
                meals = dateMeals.sortedByDescending { it.time }
            )
        }.sortedByDescending { it.date }
    }

    fun analyzePeriod(meals: List<MealRecord>, targetDate: LocalDate, days: Int): PeriodAnalysis {
        val startDateStr = targetDate.minusDays((days - 1).toLong()).toString()
        val endDateStr = targetDate.toString()
        
        val filteredMeals = meals.filter { it.date in startDateStr..endDateStr }

        val totalCals = filteredMeals.sumOf { it.totalCalories }
        val totalCarbs = filteredMeals.sumOf { it.totalCarbs }
        val totalProtein = filteredMeals.sumOf { it.totalProtein }
        val totalFat = filteredMeals.sumOf { it.totalFat }

        val carbCals = totalCarbs * 4.0
        val proCals = totalProtein * 4.0
        val fatCals = totalFat * 9.0
        val totalMacroCals = carbCals + proCals + fatCals

        val carbRatio = if (totalMacroCals > 0) roundToOneDecimalPlace((carbCals / totalMacroCals) * 100.0) else 0.0
        val proRatio = if (totalMacroCals > 0) roundToOneDecimalPlace((proCals / totalMacroCals) * 100.0) else 0.0
        val fatRatio = if (totalMacroCals > 0) roundToOneDecimalPlace((fatCals / totalMacroCals) * 100.0) else 0.0

        val averageDailyCalories = if (days > 0) totalCals / days else 0.0

        val mealTypeStats = MealType.entries.associateWith { mealType ->
            val typeMeals = filteredMeals.filter { it.mealType == mealType }
            MealTypeStats(
                totalCalories = roundToOneDecimalPlace(typeMeals.sumOf { it.totalCalories }),
                totalCarbs = roundToOneDecimalPlace(typeMeals.sumOf { it.totalCarbs }),
                totalProtein = roundToOneDecimalPlace(typeMeals.sumOf { it.totalProtein }),
                totalFat = roundToOneDecimalPlace(typeMeals.sumOf { it.totalFat })
            )
        }

        return PeriodAnalysis(
            days = days,
            totalCalories = roundToOneDecimalPlace(totalCals),
            averageDailyCalories = roundToOneDecimalPlace(averageDailyCalories),
            totalCarbs = roundToOneDecimalPlace(totalCarbs),
            totalProtein = roundToOneDecimalPlace(totalProtein),
            totalFat = roundToOneDecimalPlace(totalFat),
            carbCalorieRatio = carbRatio,
            proteinCalorieRatio = proRatio,
            fatCalorieRatio = fatRatio,
            mealTypeStats = mealTypeStats
        )
    }
}
