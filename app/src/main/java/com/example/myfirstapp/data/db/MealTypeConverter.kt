package com.example.myfirstapp.data.db

import androidx.room.TypeConverter
import com.example.myfirstapp.data.model.MealType

class MealTypeConverter {
    @TypeConverter
    fun fromMealType(type: MealType): String = type.name

    @TypeConverter
    fun toMealType(value: String): MealType = try {
        MealType.valueOf(value)
    } catch (e: Exception) {
        MealType.fromDisplayName(value)
    }
}
