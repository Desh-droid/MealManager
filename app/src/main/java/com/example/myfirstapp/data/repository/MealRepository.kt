package com.example.myfirstapp.data.repository

import com.example.myfirstapp.data.db.MealDao
import com.example.myfirstapp.data.db.MealEntity
import com.example.myfirstapp.data.db.MealFoodEntity
import com.example.myfirstapp.data.model.Meal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MealRepository(private val mealDao: MealDao) {

    fun getAllMeals(): Flow<List<Meal>> {
        return mealDao.getAllMealsWithFoods().map { list ->
            list.map { it.toDomainModel() }
        }
    }

    fun getMealsByDate(date: String): Flow<List<Meal>> {
        return mealDao.getMealsByDate(date).map { list ->
            list.map { it.toDomainModel() }
        }
    }

    suspend fun getMealById(mealId: Long): Meal? {
        return mealDao.getMealById(mealId)?.toDomainModel()
    }

    suspend fun saveMeal(meal: Meal): Long {
        val mealEntity = MealEntity.fromDomainModel(meal)
        val mealId = mealDao.insertMeal(mealEntity)
        if (meal.foods.isNotEmpty()) {
            val foodEntities = meal.foods.map { MealFoodEntity.fromDomainModel(it, mealId = mealId) }
            mealDao.insertMealFoods(foodEntities)
        }
        return mealId
    }

    suspend fun deleteMeal(mealId: Long) {
        mealDao.deleteMealById(mealId)
    }
}
