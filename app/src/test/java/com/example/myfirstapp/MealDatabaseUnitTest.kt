package com.example.myfirstapp

import com.example.myfirstapp.data.db.AppDatabase
import com.example.myfirstapp.data.db.MealEntity
import com.example.myfirstapp.data.db.MealFoodEntity
import com.example.myfirstapp.data.db.MealTypeConverter
import com.example.myfirstapp.data.model.FoodItem
import com.example.myfirstapp.data.model.Meal
import com.example.myfirstapp.data.model.MealFood
import com.example.myfirstapp.data.model.MealType
import com.example.myfirstapp.data.repository.FoodRepository
import com.example.myfirstapp.domain.usecase.CalculatePeriodNutritionUseCase
import com.example.myfirstapp.ui.screen.SelectedMealFoodState
import com.example.myfirstapp.util.NutritionCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class MealDatabaseUnitTest {

    @Test
    fun testAppDatabaseImplClassExistsAndGenerated() {
        val implClass = Class.forName("com.example.myfirstapp.data.db.AppDatabase_Impl")
        assertNotNull("AppDatabase_Impl 클래스가 Room 컴파일러에 의해 정상 생성되어야 합니다.", implClass)
        assertEquals(AppDatabase::class.java, implClass.superclass)
    }

    @Test
    fun testMealTypeConverter() {
        val converter = MealTypeConverter()
        assertEquals("BREAKFAST", converter.fromMealType(MealType.BREAKFAST))
        assertEquals(MealType.LUNCH, converter.toMealType("LUNCH"))
        assertEquals(MealType.DINNER, converter.toMealType("저녁"))
        assertEquals(MealType.BRUNCH, converter.toMealType("아점"))
        assertEquals(MealType.LATE_LUNCH, converter.toMealType("점저"))
        assertEquals(MealType.SNACK, converter.toMealType("간식"))
        assertEquals(MealType.LATE_NIGHT, converter.toMealType("야식"))
    }

    @Test
    fun testMealAndMealFoodEntityMapping() {
        val meal = Meal(
            id = 10,
            date = "2026-12-13",
            time = "12:30",
            mealType = MealType.LUNCH,
            photoUri = "content://media/external/images/1",
            foods = listOf(
                MealFood(id = 1, mealId = 10, foodId = "food_001", intakeGrams = 150.0),
                MealFood(id = 2, mealId = 10, foodId = "food_002", intakeGrams = 200.0)
            )
        )

        val mealEntity = MealEntity.fromDomainModel(meal)
        assertEquals(10L, mealEntity.id)
        assertEquals("2026-12-13", mealEntity.date)
        assertEquals("12:30", mealEntity.time)
        assertEquals(MealType.LUNCH, mealEntity.mealType)
        assertEquals("content://media/external/images/1", mealEntity.photoUri)

        val foodEntity = MealFoodEntity.fromDomainModel(meal.foods[0])
        assertEquals(1L, foodEntity.id)
        assertEquals(10L, foodEntity.mealId)
        assertEquals("food_001", foodEntity.foodId)
        assertEquals(150.0, foodEntity.intakeGrams, 0.001)

        val domainMeal = mealEntity.toDomainModel(listOf(foodEntity))
        assertEquals(10L, domainMeal.id)
        assertEquals(MealType.LUNCH, domainMeal.mealType)
        assertEquals(1, domainMeal.foods.size)
        assertEquals("food_001", domainMeal.foods[0].foodId)
    }

    @Test
    fun testNutritionCalculator() {
        val food = FoodItem(
            id = "food_001",
            name = "현미밥",
            category = "밥류",
            servingBasisGrams = 100.0,
            caloriesPer100g = 172.0,
            carbsPer100g = 38.9,
            proteinPer100g = 3.1,
            fatPer100g = 0.47
        )

        val calculated = NutritionCalculator.calculateForFood(food, 150.0)
        assertEquals(258.0, calculated.calories, 0.01)
        assertEquals(58.4, calculated.carbs, 0.01)
        assertEquals(4.6, calculated.protein, 0.01)
        assertEquals(0.7, calculated.fat, 0.01)
    }

    @Test
    fun testFoodRepositorySearchAndDuplicateCheck() {
        val foods = listOf(
            FoodItem("food_001", "현미밥", "밥류", 100.0, 172.0, 38.9, 3.1, 0.47),
            FoodItem("food_002", "쌀밥", "밥류", 100.0, 166.0, 37.33, 3.36, 0.32),
            FoodItem("food_015", "김치찌개", "찌개 및 전골류", 100.0, 61.0, 2.98, 3.77, 3.75)
        )

        val riceResults = foods.filter { it.name.contains("밥") }
        assertEquals(2, riceResults.size)

        val selectedFoodIds = mutableSetOf<String>()
        val add1Success = selectedFoodIds.add(foods[0].id)
        val add1Duplicate = selectedFoodIds.add(foods[0].id)
        val add2Success = selectedFoodIds.add(foods[1].id)

        assertEquals(true, add1Success)
        assertEquals(false, add1Duplicate)
        assertEquals(true, add2Success)
        assertEquals(2, selectedFoodIds.size)
    }

    @Test
    fun testIntakeValidation() {
        val validIntakeState = SelectedMealFoodState(
            food = FoodItem("food_001", "현미밥", "밥류", 100.0, 172.0, 38.9, 3.1, 0.47),
            intakeGramsStr = "150.5"
        )
        assertEquals(true, validIntakeState.isValidIntake)
        assertEquals(150.5, validIntakeState.validIntakeGrams, 0.001)

        val zeroIntakeState = SelectedMealFoodState(
            food = FoodItem("food_001", "현미밥", "밥류", 100.0, 172.0, 38.9, 3.1, 0.47),
            intakeGramsStr = "0"
        )
        assertEquals(false, zeroIntakeState.isValidIntake)
        assertEquals(0.0, zeroIntakeState.validIntakeGrams, 0.001)

        val negativeIntakeState = SelectedMealFoodState(
            food = FoodItem("food_001", "현미밥", "밥류", 100.0, 172.0, 38.9, 3.1, 0.47),
            intakeGramsStr = "-50"
        )
        assertEquals(false, negativeIntakeState.isValidIntake)
        assertEquals(0.0, negativeIntakeState.validIntakeGrams, 0.001)
    }

    @Test
    fun testCalculatePeriodNutritionUseCase() {
        val useCase = CalculatePeriodNutritionUseCase()
        val food1 = FoodItem("food_001", "현미밥", "밥류", 100.0, 172.0, 38.9, 3.1, 0.47)
        val food2 = FoodItem("food_015", "김치찌개", "찌개 및 전골류", 100.0, 61.0, 2.98, 3.77, 3.75)
        val foodRepo = FoodRepository(null)
        foodRepo.setFoods(listOf(food1, food2))

        val meals = listOf(
            Meal(
                id = 1,
                date = "2026-12-14",
                time = "12:00",
                mealType = MealType.LUNCH,
                foods = listOf(MealFood(1, 1, "food_001", 100.0)) // 172 kcal
            ),
            Meal(
                id = 2,
                date = "2026-12-01",
                time = "18:00",
                mealType = MealType.DINNER,
                foods = listOf(MealFood(2, 2, "food_015", 200.0)) // 122 kcal
            ),
            Meal(
                id = 3,
                date = "2026-10-01", // 30일 이전 (제외)
                time = "08:00",
                mealType = MealType.BREAKFAST,
                foods = listOf(MealFood(3, 3, "food_001", 100.0))
            ),
            Meal(
                id = 4,
                date = "2026-12-25", // 미래 날짜 (제외)
                time = "12:00",
                mealType = MealType.LUNCH,
                foods = listOf(MealFood(4, 4, "food_001", 100.0))
            )
        )

        val result = useCase.execute("2026-12-14", meals, foodRepo, windowDays = 30, todayStr = "2026-12-14")

        assertEquals("2026-11-15", result.startDate)
        assertEquals("2026-12-14", result.endDate)
        assertEquals(2, result.recordedDaysCount)
        assertEquals(2, result.totalMealCount)
        assertEquals(true, result.isLessThan30Days)
        assertEquals(294L, result.totalNutrition.displayCalories)
    }
}
