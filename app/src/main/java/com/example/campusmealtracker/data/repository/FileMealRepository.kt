package com.example.campusmealtracker.data.repository

import android.content.Context
import com.example.campusmealtracker.data.model.MealFoodEntry
import com.example.campusmealtracker.data.model.MealRecord
import com.example.campusmealtracker.data.model.MealType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate

class FileMealRepository(context: Context) : MealRepository {
    private val file = File(context.filesDir, "meals_records.json")
    private val _mealsFlow = MutableStateFlow<List<MealRecord>>(emptyList())
    override val mealsFlow: StateFlow<List<MealRecord>> = _mealsFlow.asStateFlow()

    init {
        _mealsFlow.value = loadFromFile()
    }

    override suspend fun addMeal(record: MealRecord) {
        val current = _mealsFlow.value.toMutableList()
        current.removeAll { it.id == record.id }
        current.add(0, record)
        val sorted = current.sortedWith(compareByDescending<MealRecord> { it.date }.thenByDescending { it.time })
        _mealsFlow.value = sorted
        saveToFile(sorted)
    }

    override suspend fun deleteMeal(id: String) {
        val filtered = _mealsFlow.value.filterNot { it.id == id }
        _mealsFlow.value = filtered
        saveToFile(filtered)
    }

    override suspend fun seedDemoMonthMeals(today: LocalDate) {
        val demoMeals = DemoMealGenerator.generateDemoMonthMeals(today)
        _mealsFlow.value = demoMeals
        saveToFile(demoMeals)
    }

    override suspend fun clearAll() {
        _mealsFlow.value = emptyList()
        saveToFile(emptyList())
    }

    private fun loadFromFile(): List<MealRecord> {
        if (!file.exists()) return emptyList()
        return try {
            val content = file.readText()
            if (content.isBlank()) return emptyList()
            val array = JSONArray(content)
            val list = mutableListOf<MealRecord>()
            for (i in 0 until array.length()) {
                list.add(parseMealRecord(array.getJSONObject(i)))
            }
            list.sortedWith(compareByDescending<MealRecord> { it.date }.thenByDescending { it.time })
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private fun saveToFile(records: List<MealRecord>) {
        try {
            val array = JSONArray()
            for (record in records) {
                array.put(serializeMealRecord(record))
            }
            file.writeText(array.toString(2))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun serializeMealRecord(record: MealRecord): JSONObject {
        return JSONObject().apply {
            put("id", record.id)
            put("date", record.date)
            put("time", record.time)
            put("mealType", record.mealType.name)
            put("photoUri", record.photoUri)
            val entriesArray = JSONArray()
            for (entry in record.entries) {
                val entryObj = JSONObject().apply {
                    put("foodName", entry.foodName)
                    put("grams", entry.grams)
                    put("calories", entry.calories)
                    put("carbs", entry.carbs)
                    put("protein", entry.protein)
                    put("fat", entry.fat)
                }
                entriesArray.put(entryObj)
            }
            put("entries", entriesArray)
        }
    }

    private fun parseMealRecord(obj: JSONObject): MealRecord {
        val id = obj.getString("id")
        val date = obj.getString("date")
        val time = obj.getString("time")
        val mealTypeStr = obj.optString("mealType", "LUNCH")
        val mealType = try {
            MealType.valueOf(mealTypeStr)
        } catch (e: Exception) {
            MealType.fromDisplayName(mealTypeStr)
        }
        val photoUri = obj.optString("photoUri", "")
        val entriesArray = obj.optJSONArray("entries") ?: JSONArray()
        val entries = mutableListOf<MealFoodEntry>()
        for (i in 0 until entriesArray.length()) {
            val eObj = entriesArray.getJSONObject(i)
            entries.add(
                MealFoodEntry(
                    foodName = eObj.getString("foodName"),
                    grams = eObj.getDouble("grams"),
                    calories = eObj.getDouble("calories"),
                    carbs = eObj.getDouble("carbs"),
                    protein = eObj.getDouble("protein"),
                    fat = eObj.getDouble("fat")
                )
            )
        }
        return MealRecord(
            id = id,
            date = date,
            time = time,
            mealType = mealType,
            photoUri = photoUri,
            entries = entries
        )
    }
}
