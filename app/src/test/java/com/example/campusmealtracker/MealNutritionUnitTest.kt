package com.example.campusmealtracker

import com.example.campusmealtracker.data.model.FoodInfo
import com.example.campusmealtracker.data.model.MealFoodEntry
import com.example.campusmealtracker.data.model.MealRecord
import com.example.campusmealtracker.data.model.MealType
import com.example.campusmealtracker.data.repository.DefaultFoodRepository
import com.example.campusmealtracker.data.repository.InMemoryMealRepository
import com.example.campusmealtracker.domain.NutritionCalculator
import com.example.campusmealtracker.ui.MealViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class MealNutritionUnitTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var foodRepo: DefaultFoodRepository
    private lateinit var mealRepo: InMemoryMealRepository
    private lateinit var viewModel: MealViewModel

    @Before
    fun setUp() {
        foodRepo = DefaultFoodRepository()
        mealRepo = InMemoryMealRepository()
        viewModel = MealViewModel(foodRepo, mealRepo)
    }

    // 1) 식약처 시드 음식 데이터가 정확히 100개인지 검증
    @Test
    fun test01_foodSeedCountIsExactly100() {
        val foods = foodRepo.getAllFoods()
        assertEquals(100, foods.size)
    }

    // 2) 음식 키워드 검색("김치" 등)이 대소문자/공백 무관하게 정상 필터링되는지 검증
    @Test
    fun test02_foodSearchWorksCorrectly() {
        val results = foodRepo.searchFoods(" 김치 ")
        assertTrue(results.isNotEmpty())
        assertTrue(results.all { it.name.contains("김치") || it.category.contains("김치") })
    }

    // 3) 100g당 영양소 기준 250g 섭취 시 열량·탄·단·지가 정확히 2.5배로 비례 계산되는지 검증
    @Test
    fun test03_calculateEntryFor250g() {
        val food = FoodInfo(1, "테스트밥", "주식", 100.0, 20.0, 5.0, 2.0)
        val entry = NutritionCalculator.calculateEntry(food, 250.0)
        assertEquals(250.0, entry.calories, 0.01)
        assertEquals(50.0, entry.carbs, 0.01)
        assertEquals(12.5, entry.protein, 0.01)
        assertEquals(5.0, entry.fat, 0.01)
    }

    // 4) 50g 섭취 시 절반(0.5배)으로 정확히 계산되는지 검증
    @Test
    fun test04_calculateEntryFor50g() {
        val food = FoodInfo(1, "테스트밥", "주식", 100.0, 20.0, 5.0, 2.0)
        val entry = NutritionCalculator.calculateEntry(food, 50.0)
        assertEquals(50.0, entry.calories, 0.01)
        assertEquals(10.0, entry.carbs, 0.01)
        assertEquals(2.5, entry.protein, 0.01)
        assertEquals(1.0, entry.fat, 0.01)
    }

    // 5) 섭취량이 0g이거나 음수일 때 열량·탄·단·지가 모두 0.0으로 안전하게 방어되는지 검증
    @Test
    fun test05_calculateEntryForZeroOrNegative() {
        val food = FoodInfo(1, "테스트밥", "주식", 100.0, 20.0, 5.0, 2.0)
        val entryZero = NutritionCalculator.calculateEntry(food, 0.0)
        assertEquals(0.0, entryZero.calories, 0.01)
        val entryNeg = NutritionCalculator.calculateEntry(food, -100.0)
        assertEquals(0.0, entryNeg.calories, 0.01)
    }

    // 6) 한 끼에 메인 음식 + 반찬 3개를 담았을 때 총 열량 및 탄·단·지 합산이 정확한지 검증
    @Test
    fun test06_sumOfMultipleEntries() {
        val entries = listOf(
            MealFoodEntry("밥", 100.0, 150.0, 30.0, 5.0, 1.0),
            MealFoodEntry("국", 100.0, 50.0, 5.0, 2.0, 1.0),
            MealFoodEntry("반찬1", 100.0, 100.0, 10.0, 10.0, 5.0),
            MealFoodEntry("반찬2", 100.0, 50.0, 5.0, 5.0, 2.0)
        )
        val summary = NutritionCalculator.summarizeNutrients(entries)
        assertEquals(350.0, summary.totalCalories, 0.01)
        assertEquals(50.0, summary.totalCarbs, 0.01)
        assertEquals(22.0, summary.totalProtein, 0.01)
        assertEquals(9.0, summary.totalFat, 0.01)
    }

    // 7) 탄:단:지 칼로리 비율(4:4:9 kcal/g 가중치) 퍼센트 합계가 정상 계산되는지 검증
    @Test
    fun test07_macronutrientRatios() {
        // 탄: 50g * 4 = 200kcal
        // 단: 25g * 4 = 100kcal
        // 지: 20g * 9 = 180kcal
        // Total macro cal = 480kcal
        val entries = listOf(MealFoodEntry("테스트", 100.0, 480.0, 50.0, 25.0, 20.0))
        val summary = NutritionCalculator.summarizeNutrients(entries)
        
        assertEquals(200.0 / 480.0 * 100, summary.carbCalorieRatio, 0.5)
        assertEquals(100.0 / 480.0 * 100, summary.proteinCalorieRatio, 0.5)
        assertEquals(180.0 / 480.0 * 100, summary.fatCalorieRatio, 0.5)
    }

    // 8) 같은 날짜의 여러 끼니가 하나의 날짜로 묶이고 날짜별 총 열량과 끼니 수가 정확한지 검증
    @Test
    fun test08_summarizeByDateGroupAndCount() {
        val meals = listOf(
            MealRecord("1", "2025-01-01", "08:00", MealType.BREAKFAST, "", listOf(MealFoodEntry("A", 100.0, 300.0, 0.0, 0.0, 0.0))),
            MealRecord("2", "2025-01-01", "12:00", MealType.LUNCH, "", listOf(MealFoodEntry("B", 100.0, 500.0, 0.0, 0.0, 0.0))),
            MealRecord("3", "2025-01-02", "18:00", MealType.DINNER, "", listOf(MealFoodEntry("C", 100.0, 600.0, 0.0, 0.0, 0.0)))
        )
        val dailySummaries = NutritionCalculator.summarizeByDate(meals)
        assertEquals(2, dailySummaries.size)
        
        val jan1 = dailySummaries.find { it.date == "2025-01-01" }!!
        assertEquals(2, jan1.mealCount)
        assertEquals(800.0, jan1.totalCalories, 0.01)
    }

    // 9) 서로 다른 날짜의 식사가 최신 날짜순(내림차순)으로 정렬되는지 검증
    @Test
    fun test09_summarizeByDateSortDescending() {
        val meals = listOf(
            MealRecord("1", "2025-01-01", "08:00", MealType.BREAKFAST),
            MealRecord("2", "2025-01-05", "12:00", MealType.LUNCH),
            MealRecord("3", "2025-01-03", "18:00", MealType.DINNER)
        )
        val dailySummaries = NutritionCalculator.summarizeByDate(meals)
        assertEquals("2025-01-05", dailySummaries[0].date)
        assertEquals("2025-01-03", dailySummaries[1].date)
        assertEquals("2025-01-01", dailySummaries[2].date)
    }

    // 10) analyzePeriod(..., days = 30) 30일 이내 포함, 31일 이전 제외 검증
    @Test
    fun test10_analyzePeriod30DaysFiltering() {
        val targetDate = LocalDate.of(2025, 2, 1)
        val meals = listOf(
            MealRecord("1", "2025-02-01", "12:00", MealType.LUNCH, "", listOf(MealFoodEntry("A", 100.0, 500.0, 0.0, 0.0, 0.0))), // Day 1
            MealRecord("2", "2025-01-03", "12:00", MealType.LUNCH, "", listOf(MealFoodEntry("B", 100.0, 500.0, 0.0, 0.0, 0.0))), // Day 30
            MealRecord("3", "2025-01-02", "12:00", MealType.LUNCH, "", listOf(MealFoodEntry("C", 100.0, 500.0, 0.0, 0.0, 0.0))), // Day 31 (Should be excluded)
            MealRecord("4", "2024-12-15", "12:00", MealType.LUNCH, "", listOf(MealFoodEntry("D", 100.0, 500.0, 0.0, 0.0, 0.0)))  // Day 45 (Should be excluded)
        )
        val analysis = NutritionCalculator.analyzePeriod(meals, targetDate, 30)
        assertEquals(1000.0, analysis.totalCalories, 0.01)
    }

    // 11) 최근 1달 분석에서 끼니 종류(MealType)별 영양소 분리 집계 검증
    @Test
    fun test11_analyzePeriodMealTypesBreakdown() {
        val targetDate = LocalDate.of(2025, 2, 1)
        val meals = listOf(
            MealRecord("1", "2025-02-01", "08:00", MealType.BREAKFAST, "", listOf(MealFoodEntry("A", 100.0, 300.0, 0.0, 0.0, 0.0))),
            MealRecord("2", "2025-02-01", "12:00", MealType.LUNCH, "", listOf(MealFoodEntry("B", 100.0, 500.0, 0.0, 0.0, 0.0))),
            MealRecord("3", "2025-02-01", "18:00", MealType.DINNER, "", listOf(MealFoodEntry("C", 100.0, 700.0, 0.0, 0.0, 0.0))),
            MealRecord("4", "2025-02-01", "15:00", MealType.SNACK, "", listOf(MealFoodEntry("D", 100.0, 200.0, 0.0, 0.0, 0.0)))
        )
        val analysis = NutritionCalculator.analyzePeriod(meals, targetDate, 30)
        assertEquals(300.0, analysis.mealTypeStats[MealType.BREAKFAST]?.totalCalories ?: 0.0, 0.01)
        assertEquals(500.0, analysis.mealTypeStats[MealType.LUNCH]?.totalCalories ?: 0.0, 0.01)
        assertEquals(700.0, analysis.mealTypeStats[MealType.DINNER]?.totalCalories ?: 0.0, 0.01)
        assertEquals(200.0, analysis.mealTypeStats[MealType.SNACK]?.totalCalories ?: 0.0, 0.01)
    }

    // 12) 최근 7일(1주) 주간 영양 분석이 7일 범위를 정확히 필터링하는지 검증
    @Test
    fun test12_analyzePeriod7DaysFiltering() {
        val targetDate = LocalDate.of(2025, 2, 10)
        val meals = listOf(
            MealRecord("1", "2025-02-10", "12:00", MealType.LUNCH, "", listOf(MealFoodEntry("A", 100.0, 100.0, 0.0, 0.0, 0.0))), // Day 1
            MealRecord("2", "2025-02-04", "12:00", MealType.LUNCH, "", listOf(MealFoodEntry("B", 100.0, 100.0, 0.0, 0.0, 0.0))), // Day 7
            MealRecord("3", "2025-02-03", "12:00", MealType.LUNCH, "", listOf(MealFoodEntry("C", 100.0, 100.0, 0.0, 0.0, 0.0)))  // Day 8 (Excluded)
        )
        val analysis = NutritionCalculator.analyzePeriod(meals, targetDate, 7)
        assertEquals(200.0, analysis.totalCalories, 0.01)
    }

    // 13) MealViewModel에서 음식과 섭취량(g) 추가 시 실시간 미리보기 즉시 갱신 검증
    @Test
    fun test13_viewModelRealtimePreviewUpdate() = runTest {
        val food = foodRepo.getAllFoods().first() // 쌀밥 (147kcal / 100g)
        viewModel.selectFood(food)
        viewModel.updateGramsInput("200")
        
        val state = viewModel.uiState.value
        assertEquals(294.0, state.currentFoodPreview?.calories ?: 0.0, 0.01)
        assertEquals(294.0, state.totalSummary.totalCalories, 0.01)
    }

    // 14) MealViewModel에서 식사 저장 및 삭제 호출 시 Repository 목록 수 증감 검증
    @Test
    fun test14_viewModelSaveAndDelete() = runTest {
        assertEquals(0, mealRepo.mealsFlow.value.size)
        
        val food = foodRepo.getAllFoods().first()
        viewModel.selectFood(food)
        viewModel.updateGramsInput("200")
        viewModel.addDraftEntry() // Draft에 담기
        
        viewModel.saveCurrentMeal()
        assertEquals(1, mealRepo.mealsFlow.value.size)
        
        val savedMealId = mealRepo.mealsFlow.value.first().id
        viewModel.deleteMeal(savedMealId)
        assertEquals(0, mealRepo.mealsFlow.value.size)
    }
}
