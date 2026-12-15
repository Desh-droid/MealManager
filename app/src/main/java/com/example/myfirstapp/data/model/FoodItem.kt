package com.example.myfirstapp.data.model

data class FoodItem(
    val id: String,
    val name: String,
    val category: String,
    val servingBasisGrams: Double = 100.0,
    val caloriesPer100g: Double,
    val carbsPer100g: Double,
    val proteinPer100g: Double,
    val fatPer100g: Double,
    val source: String = "식품의약품안전처"
)
