package com.example.myfirstapp.data.repository

import android.content.Context
import com.example.myfirstapp.data.model.FoodItem
import org.json.JSONArray

class FoodRepository(private val context: Context? = null) {
    private val foodMap = mutableMapOf<String, FoodItem>()

    init {
        loadFoodsFromAssets()
    }

    private fun loadFoodsFromAssets() {
        if (context == null) return
        try {
            val jsonString = context.assets.open("foods_100.json").bufferedReader().use { it.readText() }
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val food = FoodItem(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    category = obj.optString("category", "기타"),
                    servingBasisGrams = obj.optDouble("servingBasisGrams", 100.0),
                    caloriesPer100g = obj.getDouble("caloriesPer100g"),
                    carbsPer100g = obj.getDouble("carbsPer100g"),
                    proteinPer100g = obj.getDouble("proteinPer100g"),
                    fatPer100g = obj.getDouble("fatPer100g"),
                    source = obj.optString("source", "식품의약품안전처")
                )
                foodMap[food.id] = food
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getAllFoods(): List<FoodItem> = foodMap.values.toList()

    fun getFoodById(id: String): FoodItem? = foodMap[id]

    fun searchFoods(query: String): List<FoodItem> {
        if (query.isBlank()) return getAllFoods()
        return foodMap.values.filter {
            it.name.contains(query, ignoreCase = true) || it.category.contains(query, ignoreCase = true)
        }
    }

    fun setFoods(foods: List<FoodItem>) {
        foodMap.clear()
        foods.forEach { foodMap[it.id] = it }
    }
}
