package com.example.myfirstapp.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.myfirstapp.data.model.MealFood

@Entity(
    tableName = "meal_foods",
    foreignKeys = [
        ForeignKey(
            entity = MealEntity::class,
            parentColumns = ["id"],
            childColumns = ["mealId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["mealId"])]
)
data class MealFoodEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val mealId: Long, // 외래 키 (MealEntity.id)
    val foodId: String, // 음식 ID (e.g. "food_001")
    val intakeGrams: Double // 섭취량 (g)
) {
    fun toDomainModel(): MealFood {
        return MealFood(
            id = id,
            mealId = mealId,
            foodId = foodId,
            intakeGrams = intakeGrams
        )
    }

    companion object {
        fun fromDomainModel(food: MealFood, mealId: Long = food.mealId): MealFoodEntity {
            return MealFoodEntity(
                id = food.id,
                mealId = mealId,
                foodId = food.foodId,
                intakeGrams = food.intakeGrams
            )
        }
    }
}
