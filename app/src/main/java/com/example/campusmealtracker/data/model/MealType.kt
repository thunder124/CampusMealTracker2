package com.example.campusmealtracker.data.model

enum class MealType(val displayName: String) {
    BREAKFAST("조식"),
    LUNCH("중식"),
    DINNER("석식"),
    SNACK("간식/음료");

    companion object {
        fun fromDisplayName(name: String): MealType {
            return entries.firstOrNull { 
                it.displayName == name || it.name.equals(name, ignoreCase = true) 
            } ?: LUNCH
        }
    }
}
