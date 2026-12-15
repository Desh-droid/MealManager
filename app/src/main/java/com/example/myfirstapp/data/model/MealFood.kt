package com.example.myfirstapp.data.model

data class MealFood(
    val id: Long = 0,
    val mealId: Long = 0,
    val foodId: String,
    val intakeGrams: Double
)
