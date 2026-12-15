package com.example.myfirstapp.util

import com.example.myfirstapp.data.model.FoodItem
import com.example.myfirstapp.data.model.Meal
import com.example.myfirstapp.data.repository.FoodRepository
import kotlin.math.round

data class CalculatedNutrition(
    val calories: Double,
    val carbs: Double,
    val protein: Double,
    val fat: Double
) {
    // 표시할 때만 소수점 첫째자리에서 반올림 (정수로 반올림 표시)
    val displayCalories: Long get() = round(calories).toLong()
    val displayCarbs: Long get() = round(carbs).toLong()
    val displayProtein: Long get() = round(protein).toLong()
    val displayFat: Long get() = round(fat).toLong()
}

object NutritionCalculator {

    fun calculateForFoodRaw(food: FoodItem, intakeGrams: Double): CalculatedNutrition {
        val ratio = intakeGrams / food.servingBasisGrams
        return CalculatedNutrition(
            calories = food.caloriesPer100g * ratio,
            carbs = food.carbsPer100g * ratio,
            protein = food.proteinPer100g * ratio,
            fat = food.fatPer100g * ratio
        )
    }

    fun calculateForFood(food: FoodItem, intakeGrams: Double): CalculatedNutrition {
        val raw = calculateForFoodRaw(food, intakeGrams)
        return CalculatedNutrition(
            calories = (round(raw.calories * 10)) / 10.0,
            carbs = (round(raw.carbs * 10)) / 10.0,
            protein = (round(raw.protein * 10)) / 10.0,
            fat = (round(raw.fat * 10)) / 10.0
        )
    }

    fun calculateForMeal(meal: Meal, foodRepository: FoodRepository): CalculatedNutrition {
        var totalCalories = 0.0
        var totalCarbs = 0.0
        var totalProtein = 0.0
        var totalFat = 0.0

        for (mealFood in meal.foods) {
            val food = foodRepository.getFoodById(mealFood.foodId) ?: continue
            val raw = calculateForFoodRaw(food, mealFood.intakeGrams)
            totalCalories += raw.calories
            totalCarbs += raw.carbs
            totalProtein += raw.protein
            totalFat += raw.fat
        }

        return CalculatedNutrition(
            calories = totalCalories,
            carbs = totalCarbs,
            protein = totalProtein,
            fat = totalFat
        )
    }

    fun calculateTotalFromItems(items: List<Pair<FoodItem, Double>>): CalculatedNutrition {
        var totalCalories = 0.0
        var totalCarbs = 0.0
        var totalProtein = 0.0
        var totalFat = 0.0

        for ((food, grams) in items) {
            val raw = calculateForFoodRaw(food, grams)
            totalCalories += raw.calories
            totalCarbs += raw.carbs
            totalProtein += raw.protein
            totalFat += raw.fat
        }

        return CalculatedNutrition(
            calories = totalCalories,
            carbs = totalCarbs,
            protein = totalProtein,
            fat = totalFat
        )
    }
}
