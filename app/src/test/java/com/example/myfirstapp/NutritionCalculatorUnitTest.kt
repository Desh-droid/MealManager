package com.example.myfirstapp

import com.example.myfirstapp.data.model.FoodItem
import com.example.myfirstapp.util.NutritionCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class NutritionCalculatorUnitTest {

    private val sampleRice = FoodItem(
        id = "food_001",
        name = "현미밥",
        category = "밥류",
        servingBasisGrams = 100.0,
        caloriesPer100g = 172.0,
        carbsPer100g = 38.9,
        proteinPer100g = 3.1,
        fatPer100g = 0.47
    )

    private val sampleStew = FoodItem(
        id = "food_015",
        name = "김치찌개",
        category = "찌개 및 전골류",
        servingBasisGrams = 100.0,
        caloriesPer100g = 61.0,
        carbsPer100g = 2.98,
        proteinPer100g = 3.77,
        fatPer100g = 3.75
    )

    @Test
    fun testCalculateForFood_100g() {
        val result = NutritionCalculator.calculateForFoodRaw(sampleRice, 100.0)
        assertEquals(172.0, result.calories, 0.001)
        assertEquals(38.9, result.carbs, 0.001)
        assertEquals(3.1, result.protein, 0.001)
        assertEquals(0.47, result.fat, 0.001)

        // 반올림 표시값 검증 (소수 첫째자리 반올림)
        assertEquals(172L, result.displayCalories)
        assertEquals(39L, result.displayCarbs)
        assertEquals(3L, result.displayProtein)
        assertEquals(0L, result.displayFat)
    }

    @Test
    fun testCalculateForFood_50g() {
        val result = NutritionCalculator.calculateForFoodRaw(sampleRice, 50.0) // 0.5x
        assertEquals(86.0, result.calories, 0.001)
        assertEquals(19.45, result.carbs, 0.001)
        assertEquals(1.55, result.protein, 0.001)
        assertEquals(0.235, result.fat, 0.001)

        // 반올림 표시값 검증
        assertEquals(86L, result.displayCalories)
        assertEquals(19L, result.displayCarbs)
        assertEquals(2L, result.displayProtein)
        assertEquals(0L, result.displayFat)
    }

    @Test
    fun testCalculateForFood_200g() {
        val result = NutritionCalculator.calculateForFoodRaw(sampleRice, 200.0) // 2.0x
        assertEquals(344.0, result.calories, 0.001)
        assertEquals(77.8, result.carbs, 0.001)
        assertEquals(6.2, result.protein, 0.001)
        assertEquals(0.94, result.fat, 0.001)

        // 반올림 표시값 검증
        assertEquals(344L, result.displayCalories)
        assertEquals(78L, result.displayCarbs)
        assertEquals(6L, result.displayProtein)
        assertEquals(1L, result.displayFat)
    }

    @Test
    fun testCalculateForFood_0g() {
        val result = NutritionCalculator.calculateForFoodRaw(sampleRice, 0.0) // 0.0x
        assertEquals(0.0, result.calories, 0.001)
        assertEquals(0.0, result.carbs, 0.001)
        assertEquals(0.0, result.protein, 0.001)
        assertEquals(0.0, result.fat, 0.001)

        // 반올림 표시값 검증
        assertEquals(0L, result.displayCalories)
        assertEquals(0L, result.displayCarbs)
        assertEquals(0L, result.displayProtein)
        assertEquals(0L, result.displayFat)
    }

    @Test
    fun testCalculateTotalFromItems_MultipleFoods() {
        val items = listOf(
            Pair(sampleRice, 150.0), // 172 * 1.5 = 258.0 kcal, carbs: 58.35, protein: 4.65, fat: 0.705
            Pair(sampleStew, 200.0)  // 61 * 2.0 = 122.0 kcal, carbs: 5.96, protein: 7.54, fat: 7.50
        )

        val total = NutritionCalculator.calculateTotalFromItems(items)

        // 예상 원값 검증 (계산값 유효성)
        assertEquals(380.0, total.calories, 0.001)
        assertEquals(64.31, total.carbs, 0.001)
        assertEquals(12.19, total.protein, 0.001)
        assertEquals(8.205, total.fat, 0.001)

        // 반올림 표시값 검증 (소수 첫째자리 반올림)
        assertEquals(380L, total.displayCalories)
        assertEquals(64L, total.displayCarbs)
        assertEquals(12L, total.displayProtein)
        assertEquals(8L, total.displayFat)
    }

    @Test
    fun testCalculateTotalFromItems_EmptyList() {
        val emptyItems = emptyList<Pair<FoodItem, Double>>()
        val total = NutritionCalculator.calculateTotalFromItems(emptyItems)

        assertEquals(0.0, total.calories, 0.001)
        assertEquals(0.0, total.carbs, 0.001)
        assertEquals(0.0, total.protein, 0.001)
        assertEquals(0.0, total.fat, 0.001)

        assertEquals(0L, total.displayCalories)
        assertEquals(0L, total.displayCarbs)
        assertEquals(0L, total.displayProtein)
        assertEquals(0L, total.displayFat)
    }

    @Test
    fun testCalculateForFood_InvalidNegativeIntake() {
        val result = NutritionCalculator.calculateForFoodRaw(sampleRice, -50.0)
        assertEquals(-86.0, result.calories, 0.001)
        assertEquals(-19.45, result.carbs, 0.001)
        assertEquals(-1.55, result.protein, 0.001)
        assertEquals(-0.235, result.fat, 0.001)
    }
}
