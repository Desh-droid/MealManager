package com.example.myfirstapp.data.db

import androidx.room.Embedded
import androidx.room.Relation
import com.example.myfirstapp.data.model.Meal

data class MealWithFoods(
    @Embedded val meal: MealEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "mealId"
    )
    val foods: List<MealFoodEntity>
) {
    fun toDomainModel(): Meal {
        return meal.toDomainModel(foods)
    }
}
