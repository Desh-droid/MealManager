package com.example.myfirstapp.data.model

enum class MealType(val displayName: String) {
    BREAKFAST("아침"),
    LUNCH("점심"),
    DINNER("저녁"),
    BRUNCH("아점"),
    LATE_LUNCH("점저"),
    SNACK("간식"),
    LATE_NIGHT("야식");

    companion object {
        fun fromDisplayName(name: String): MealType {
            return entries.find { it.displayName == name || it.name.equals(name, ignoreCase = true) } ?: SNACK
        }
    }
}
