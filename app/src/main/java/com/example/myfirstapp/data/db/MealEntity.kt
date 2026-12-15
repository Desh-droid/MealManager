package com.example.myfirstapp.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.myfirstapp.data.model.Meal
import com.example.myfirstapp.data.model.MealType

@Entity(tableName = "meals")
data class MealEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String, // 식사 날짜 (YYYY-MM-DD)
    val time: String, // 식사 시간 (HH:mm)
    val mealType: MealType, // 아침, 점심, 저녁, 아점, 점저, 간식
    val photoUri: String? = null // 사진 URI
) {
    fun toDomainModel(foods: List<MealFoodEntity> = emptyList()): Meal {
        return Meal(
            id = id,
            date = date,
            time = time,
            mealType = mealType,
            photoUri = photoUri,
            foods = foods.map { it.toDomainModel() }
        )
    }

    companion object {
        fun fromDomainModel(meal: Meal): MealEntity {
            return MealEntity(
                id = meal.id,
                date = meal.date,
                time = meal.time,
                mealType = meal.mealType,
                photoUri = meal.photoUri
            )
        }
    }
}
