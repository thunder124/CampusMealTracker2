package com.example.campusmealtracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.campusmealtracker.data.model.FoodInfo
import com.example.campusmealtracker.data.model.MealFoodEntry
import com.example.campusmealtracker.data.model.MealRecord
import com.example.campusmealtracker.data.model.MealType
import com.example.campusmealtracker.data.repository.FoodRepository
import com.example.campusmealtracker.data.repository.MealRepository
import com.example.campusmealtracker.domain.NutrientSummary
import com.example.campusmealtracker.domain.NutritionCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.UUID

data class MealInputState(
    val date: String = "",
    val time: String = "",
    val mealType: MealType = MealType.LUNCH,
    val photoUri: String = "",
    val searchQuery: String = "",
    val searchResults: List<FoodInfo> = emptyList(),
    val selectedFood: FoodInfo? = null,
    val gramsInput: String = "",
    val draftEntries: List<MealFoodEntry> = emptyList()
) {
    val currentFoodPreview: MealFoodEntry?
        get() = selectedFood?.let { food ->
            val grams = gramsInput.toDoubleOrNull() ?: 0.0
            NutritionCalculator.calculateEntry(food, grams)
        }

    val totalSummary: NutrientSummary
        get() {
            val list = draftEntries.toMutableList()
            currentFoodPreview?.let { if (it.grams > 0) list.add(it) }
            return NutritionCalculator.summarizeNutrients(list)
        }
}

class MealViewModel(
    private val foodRepository: FoodRepository,
    private val mealRepository: MealRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MealInputState())
    val uiState: StateFlow<MealInputState> = _uiState.asStateFlow()

    val mealsFlow = mealRepository.mealsFlow

    init {
        resetForm()
    }

    fun updateDate(date: String) = _uiState.update { it.copy(date = date) }
    fun updateTime(time: String) = _uiState.update { it.copy(time = time) }
    fun updateMealType(mealType: MealType) = _uiState.update { it.copy(mealType = mealType) }
    fun updatePhotoUri(uri: String) = _uiState.update { it.copy(photoUri = uri) }

    fun updateSearchQuery(query: String) {
        val results = if (query.trim().isEmpty()) emptyList() else foodRepository.searchFoods(query)
        _uiState.update { 
            it.copy(
                searchQuery = query,
                searchResults = results
            )
        }
    }

    fun selectFood(food: FoodInfo) {
        _uiState.update {
            it.copy(
                selectedFood = food,
                searchQuery = food.name,
                searchResults = emptyList(),
                gramsInput = "100" // Default 100g
            )
        }
    }

    fun clearSelectedFood() {
        _uiState.update {
            it.copy(selectedFood = null, searchQuery = "", gramsInput = "")
        }
    }

    fun updateGramsInput(grams: String) {
        _uiState.update { it.copy(gramsInput = grams) }
    }

    fun addDraftEntry() {
        val currentState = _uiState.value
        val preview = currentState.currentFoodPreview ?: return
        if (preview.grams <= 0) return

        _uiState.update {
            it.copy(
                draftEntries = it.draftEntries + preview,
                selectedFood = null,
                searchQuery = "",
                gramsInput = "",
                searchResults = emptyList()
            )
        }
    }

    fun removeDraftEntry(entry: MealFoodEntry) {
        _uiState.update {
            it.copy(draftEntries = it.draftEntries - entry)
        }
    }

    fun saveCurrentMeal() {
        val state = _uiState.value
        if (state.draftEntries.isEmpty()) return

        val newRecord = MealRecord(
            id = UUID.randomUUID().toString(),
            date = state.date,
            time = state.time,
            mealType = state.mealType,
            photoUri = state.photoUri,
            entries = state.draftEntries
        )

        viewModelScope.launch {
            mealRepository.addMeal(newRecord)
            resetForm()
        }
    }

    fun deleteMeal(id: String) {
        viewModelScope.launch {
            mealRepository.deleteMeal(id)
        }
    }

    fun loadDemoData() {
        viewModelScope.launch {
            mealRepository.seedDemoMonthMeals(LocalDate.now())
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            mealRepository.clearAll()
        }
    }

    private fun resetForm() {
        val now = LocalDate.now()
        val time = LocalTime.now()
        _uiState.value = MealInputState(
            date = now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
            time = time.format(DateTimeFormatter.ofPattern("HH:mm"))
        )
    }

    companion object {
        fun provideFactory(
            foodRepository: FoodRepository,
            mealRepository: MealRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(MealViewModel::class.java)) {
                    return MealViewModel(foodRepository, mealRepository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
}
