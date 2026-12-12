package com.example.campusmealtracker.data.repository

import com.example.campusmealtracker.data.model.FoodInfo
import com.example.campusmealtracker.data.model.MealFoodEntry
import com.example.campusmealtracker.data.model.MealRecord
import com.example.campusmealtracker.data.model.MealType
import com.example.campusmealtracker.data.seed.FoodSeedData
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlin.math.roundToInt

object DemoMealGenerator {
    fun generateDemoMonthMeals(today: LocalDate): List<MealRecord> {
        val foodMap = FoodSeedData.foods.associateBy { it.name }
        val records = mutableListOf<MealRecord>()
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

        fun createEntry(foodName: String, grams: Double): MealFoodEntry {
            val food = foodMap[foodName] ?: FoodInfo(0, foodName, "기타", 150.0, 20.0, 5.0, 3.0)
            val factor = grams / 100.0
            val cal = (food.caloriesPer100g * factor * 10).roundToInt() / 10.0
            val carbs = (food.carbsPer100g * factor * 10).roundToInt() / 10.0
            val protein = (food.proteinPer100g * factor * 10).roundToInt() / 10.0
            val fat = (food.fatPer100g * factor * 10).roundToInt() / 10.0
            return MealFoodEntry(foodName, grams, cal, carbs, protein, fat)
        }

        val lunchMenus = listOf(
            listOf("쌀밥" to 200.0, "된장찌개" to 150.0, "제육볶음" to 150.0, "배추김치" to 40.0),
            listOf("현미밥" to 200.0, "김치찌개" to 150.0, "소불고기" to 140.0, "깍두기" to 40.0),
            listOf("잡곡밥" to 200.0, "순두부찌개" to 150.0, "돈까스" to 180.0, "단무지" to 30.0),
            listOf("김치볶음밥" to 250.0, "계란국" to 120.0, "계란말이" to 80.0, "배추김치" to 30.0),
            listOf("제육덮밥" to 300.0, "콩나물국" to 150.0, "단무지" to 30.0),
            listOf("치킨마요덮밥" to 300.0, "미역국" to 120.0, "배추김치" to 40.0),
            listOf("비빔밥" to 300.0, "콩나물국" to 150.0, "계란말이" to 60.0),
            listOf("카레라이스" to 280.0, "배추김치" to 40.0, "콘샐러드" to 50.0),
            listOf("돈까스" to 200.0, "쌀밥" to 150.0, "양배추샐러드" to 60.0, "배추김치" to 30.0),
            listOf("닭갈비" to 180.0, "쌀밥" to 200.0, "콩나물무침" to 50.0, "깍두기" to 40.0)
        )

        val breakfastMenus = listOf(
            listOf("쌀밥" to 180.0, "콩나물국" to 150.0, "계란말이" to 80.0, "배추김치" to 30.0),
            listOf("샌드위치" to 150.0, "우유" to 200.0, "바나나" to 100.0),
            listOf("토스트" to 120.0, "아메리카노" to 250.0),
            listOf("현미밥" to 180.0, "미역국" to 150.0, "멸치볶음" to 30.0, "배추김치" to 30.0)
        )

        val dinnerMenus = listOf(
            listOf("잡곡밥" to 200.0, "부대찌개" to 180.0, "어묵볶음" to 50.0, "배추김치" to 40.0),
            listOf("돌솥비빔밥" to 300.0, "된장찌개" to 120.0, "깍두기" to 40.0),
            listOf("훈제오리구이" to 160.0, "잡곡밥" to 180.0, "시금치나물" to 50.0, "배추김치" to 30.0),
            listOf("고등어구이" to 140.0, "쌀밥" to 200.0, "소고기무국" to 150.0, "배추김치" to 40.0),
            listOf("찜닭" to 200.0, "쌀밥" to 180.0, "무생채" to 40.0, "깍두기" to 30.0)
        )

        val snackMenus = listOf(
            listOf("아메리카노" to 250.0, "바나나" to 110.0),
            listOf("카페라떼" to 250.0, "초콜릿" to 30.0),
            listOf("삼각김밥" to 110.0, "두유" to 190.0),
            listOf("단백질바" to 60.0, "아메리카노" to 250.0)
        )

        for (dayOffset in 0..29) {
            val dateStr = today.minusDays(dayOffset.toLong()).format(formatter)

            // Lunch every day
            val lMenu = lunchMenus[dayOffset % lunchMenus.size]
            records.add(
                MealRecord(
                    id = UUID.randomUUID().toString(),
                    date = dateStr,
                    time = "12:${15 + (dayOffset % 25)}",
                    mealType = MealType.LUNCH,
                    entries = lMenu.map { createEntry(it.first, it.second) }
                )
            )

            // Breakfast ~8 days
            if (dayOffset % 4 == 0) {
                val bMenu = breakfastMenus[(dayOffset / 4) % breakfastMenus.size]
                records.add(
                    MealRecord(
                        id = UUID.randomUUID().toString(),
                        date = dateStr,
                        time = "08:${20 + (dayOffset % 20)}",
                        mealType = MealType.BREAKFAST,
                        entries = bMenu.map { createEntry(it.first, it.second) }
                    )
                )
            }

            // Dinner ~10 days
            if (dayOffset % 3 == 0) {
                val dMenu = dinnerMenus[(dayOffset / 3) % dinnerMenus.size]
                records.add(
                    MealRecord(
                        id = UUID.randomUUID().toString(),
                        date = dateStr,
                        time = "18:${30 + (dayOffset % 25)}",
                        mealType = MealType.DINNER,
                        entries = dMenu.map { createEntry(it.first, it.second) }
                    )
                )
            }

            // Snack ~6 days
            if (dayOffset % 5 == 1) {
                val sMenu = snackMenus[(dayOffset / 5) % snackMenus.size]
                records.add(
                    MealRecord(
                        id = UUID.randomUUID().toString(),
                        date = dateStr,
                        time = "15:${10 + (dayOffset % 30)}",
                        mealType = MealType.SNACK,
                        entries = sMenu.map { createEntry(it.first, it.second) }
                    )
                )
            }
        }

        return records.sortedWith(compareByDescending<MealRecord> { it.date }.thenByDescending { it.time })
    }
}
