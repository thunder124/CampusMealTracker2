package com.example.campusmealtracker

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.campusmealtracker.data.model.MealFoodEntry
import com.example.campusmealtracker.data.model.MealRecord
import com.example.campusmealtracker.data.model.MealType
import com.example.campusmealtracker.data.repository.DefaultFoodRepository
import com.example.campusmealtracker.data.repository.InMemoryMealRepository
import com.example.campusmealtracker.ui.MealViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@RunWith(AndroidJUnit4::class)
class CampusMealUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var foodRepo: DefaultFoodRepository
    private lateinit var mealRepo: InMemoryMealRepository
    private lateinit var viewModel: MealViewModel

    @Before
    fun setUp() {
        foodRepo = DefaultFoodRepository()
        mealRepo = InMemoryMealRepository()
        viewModel = MealViewModel(foodRepo, mealRepo)
    }

    // 1) 출처 텍스트 확인 & 음식 입력 탭 이동 후 실시간 미리보기 검증
    @Test
    fun foodInput_showsRealtimeNutrientPreviewAndSourceAttribution() {
        composeTestRule.setContent {
            CampusMealApp(viewModel = viewModel)
        }

        // 출처 텍스트 항상 표시되는지 확인
        composeTestRule
            .onNodeWithText("영양 데이터 출처: 식품의약품안전처 식품영양성분 데이터베이스 (공공데이터 100선)")
            .assertIsDisplayed()

        // 음식 입력 탭 클릭
        composeTestRule.onNodeWithText("음식 입력").performClick()

        // 쌀밥 검색
        composeTestRule.onNodeWithText("음식 검색").performTextInput("쌀밥")
        
        // 검색된 리스트의 쌀밥 선택 (입력 필드의 '쌀밥' 텍스트와 구별하기 위해 !hasSetTextAction() 적용)
        composeTestRule
            .onNode(hasText("쌀밥") and !hasSetTextAction())
            .performClick()

        // 섭취량 입력
        composeTestRule.onNodeWithText("섭취량 (g)").performTextClearance()
        composeTestRule.onNodeWithText("섭취량 (g)").performTextInput("200")

        // 200g 입력 시 쌀밥(147kcal/100g) -> 294.0 kcal 계산 확인 (스크롤 이동 후 확인)
        composeTestRule
            .onNodeWithTag("nutrient_preview_card")
            .performScrollTo()
            .assertIsDisplayed()
        
        composeTestRule
            .onNode(hasText("총 열량: 294.0 kcal") and hasAnyAncestor(hasTestTag("nutrient_preview_card")))
            .assertIsDisplayed()
    }

    // 2) 테스트용 식사 추가 후 '식사 목록'에서 터치하여 상세 모달(바텀시트) 표시 검증
    @Test
    fun mealList_clickItem_opensDetailWithNutrients() {
        runBlocking {
            val record = MealRecord(
                id = "test_meal_1",
                date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                time = "12:00",
                mealType = MealType.LUNCH,
                entries = listOf(
                    MealFoodEntry("제육볶음", 200.0, 430.0, 13.0, 32.4, 27.6)
                )
            )
            mealRepo.addMeal(record)
        }

        composeTestRule.setContent {
            CampusMealApp(viewModel = viewModel)
        }

        // 식사 목록 탭 클릭
        composeTestRule.onNodeWithText("식사 목록").performClick()

        // 제육볶음 텍스트가 있는 카드 클릭
        composeTestRule.onNodeWithText("제육볶음").assertIsDisplayed().performClick()

        // 모달에서 상세 정보 표시되는지 확인 (onAllNodesWithText 사용)
        composeTestRule.onNodeWithText("해당 끼니 총 열량").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("430.0 kcal")[0].assertIsDisplayed()
    }

    // 3) 식사 분석 탭 클릭 시 최근 1달 총 칼로리 수치 및 끼니 종류(조식/중식 등) 표시 검증
    @Test
    fun mealAnalysis_displaysMonthlyTotalCaloriesAndMealTypes() {
        runBlocking {
            val record = MealRecord(
                id = "test_meal_2",
                date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                time = "08:00",
                mealType = MealType.BREAKFAST,
                entries = listOf(
                    MealFoodEntry("테스트샐러드", 100.0, 150.0, 10.0, 5.0, 2.0)
                )
            )
            mealRepo.addMeal(record)
        }

        composeTestRule.setContent {
            CampusMealApp(viewModel = viewModel)
        }

        // 식사 분석 탭 클릭
        composeTestRule.onNodeWithText("식사 분석").performClick()

        // 최근 30일 누적 열량 섹션 확인
        composeTestRule.onNodeWithText("최근 30일 누적 열량").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("150.0 kcal")[0].assertIsDisplayed()

        // 끼니별 표시 여부 확인 (onAllNodesWithText 및 스크롤 적용)
        composeTestRule.onAllNodesWithText("조식")[0].performScrollTo().assertIsDisplayed()
        composeTestRule.onAllNodesWithText("중식")[0].performScrollTo().assertIsDisplayed()
        composeTestRule.onAllNodesWithText("석식")[0].performScrollTo().assertIsDisplayed()
        composeTestRule.onAllNodesWithText("간식/음료")[0].performScrollTo().assertIsDisplayed()
    }
}
