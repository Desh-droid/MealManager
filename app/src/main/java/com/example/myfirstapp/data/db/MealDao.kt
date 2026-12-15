package com.example.myfirstapp.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface MealDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: MealEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealFoods(foods: List<MealFoodEntity>)

    @Transaction
    @Query("SELECT * FROM meals ORDER BY date DESC, time DESC")
    fun getAllMealsWithFoods(): Flow<List<MealWithFoods>>

    @Transaction
    @Query("SELECT * FROM meals WHERE date = :date ORDER BY time ASC")
    fun getMealsByDate(date: String): Flow<List<MealWithFoods>>

    @Transaction
    @Query("SELECT * FROM meals WHERE id = :mealId")
    suspend fun getMealById(mealId: Long): MealWithFoods?

    @Delete
    suspend fun deleteMeal(meal: MealEntity)

    @Query("DELETE FROM meals WHERE id = :mealId")
    suspend fun deleteMealById(mealId: Long)
}
