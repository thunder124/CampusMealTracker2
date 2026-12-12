package com.example.campusmealtracker

import com.example.campusmealtracker.data.repository.DefaultFoodRepository
import com.example.campusmealtracker.data.seed.FoodSeedData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FoodSeedDataTest {

    @Test
    fun testFoodSeedDataCountIsExactly100() {
        assertEquals("FoodSeedData list size must be exactly 100", 100, FoodSeedData.foods.size)
    }

    @Test
    fun testDefaultFoodRepositorySearch() {
        val repo = DefaultFoodRepository()
        assertEquals(100, repo.getAllFoods().size)

        val searchResult = repo.searchFoods("제육")
        assertTrue(searchResult.isNotEmpty())
        assertTrue(searchResult.any { it.name.contains("제육") })

        val exactFood = repo.findByName("쌀밥")
        assertNotNull(exactFood)
        assertEquals("쌀밥", exactFood?.name)
    }
}
