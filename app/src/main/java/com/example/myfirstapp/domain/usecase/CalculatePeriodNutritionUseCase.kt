package com.example.myfirstapp.domain.usecase

import com.example.myfirstapp.data.model.Meal
import com.example.myfirstapp.data.model.MealType
import com.example.myfirstapp.data.repository.FoodRepository
import com.example.myfirstapp.domain.model.MealTypeNutritionBreakdown
import com.example.myfirstapp.domain.model.PeriodNutritionResult
import com.example.myfirstapp.util.CalculatedNutrition
import com.example.myfirstapp.util.NutritionCalculator
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class CalculatePeriodNutritionUseCase {

    fun execute(
        selectedDateStr: String,
        meals: List<Meal>,
        foodRepository: FoodRepository,
        windowDays: Int = 30, // 1(오늘), 7(최근 7일), 30(최근 30일)
        todayStr: String = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
    ): PeriodNutritionResult {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

        val today = try {
            LocalDate.parse(todayStr, formatter)
        } catch (e: Exception) {
            LocalDate.now()
        }

        val parsedSelectedDate = try {
            LocalDate.parse(selectedDateStr, formatter)
        } catch (e: Exception) {
            today
        }

        // 미래 날짜 기록 제외: 종료일은 오늘 또는 선택 날짜 중 미래가 아닌 날짜로 한정
        val endDate = if (parsedSelectedDate.isAfter(today)) today else parsedSelectedDate
        val startDate = endDate.minusDays((windowDays - 1).coerceAtLeast(0).toLong()) // 오늘/선택일 포함 지정 기간 (7일, 30일, 오늘 등)

        val startDateStr = startDate.format(formatter)
        val endDateStr = endDate.format(formatter)

        // 1. 미래 날짜 제외 및 2. 지정 기간 범위 (startDate <= mealDate <= endDate) 필터링
        val filteredMeals = meals.filter { meal ->
            try {
                val mealDate = LocalDate.parse(meal.date, formatter)
                val isNotFuture = !mealDate.isAfter(today)
                val isInWindow = !mealDate.isBefore(startDate) && !mealDate.isAfter(endDate)
                isNotFuture && isInWindow
            } catch (e: Exception) {
                false
            }
        }

        // 실제 식사 기록이 있는 고유 날짜 수 계산
        val recordedDates = filteredMeals.map { it.date }.toSet()
        val recordedDaysCount = recordedDates.size

        // 선택된 기간 전체 총 영양 정보 합산 로직
        var totalCalories = 0.0
        var totalCarbs = 0.0
        var totalProtein = 0.0
        var totalFat = 0.0

        for (meal in filteredMeals) {
            val nutrition = NutritionCalculator.calculateForMeal(meal, foodRepository)
            totalCalories += nutrition.calories
            totalCarbs += nutrition.carbs
            totalProtein += nutrition.protein
            totalFat += nutrition.fat
        }

        // 끼니 종류별 횟수 및 영양성분 합계 집계 (기록 없는 종류는 0으로 표시)
        val targetMealTypes = listOf(
            MealType.BREAKFAST,
            MealType.BRUNCH,
            MealType.LUNCH,
            MealType.LATE_LUNCH,
            MealType.DINNER,
            MealType.LATE_NIGHT,
            MealType.SNACK
        )

        val mealTypeBreakdowns = targetMealTypes.map { type ->
            val mealsForType = filteredMeals.filter { it.mealType == type }
            val count = mealsForType.size

            var typeCalories = 0.0
            var typeCarbs = 0.0
            var typeProtein = 0.0
            var typeFat = 0.0

            for (meal in mealsForType) {
                val n = NutritionCalculator.calculateForMeal(meal, foodRepository)
                typeCalories += n.calories
                typeCarbs += n.carbs
                typeProtein += n.protein
                typeFat += n.fat
            }

            MealTypeNutritionBreakdown(
                mealType = type,
                count = count,
                totalNutrition = CalculatedNutrition(
                    calories = typeCalories,
                    carbs = typeCarbs,
                    protein = typeProtein,
                    fat = typeFat
                )
            )
        }

        return PeriodNutritionResult(
            startDate = startDateStr,
            endDate = endDateStr,
            todayDate = today.format(formatter),
            totalNutrition = CalculatedNutrition(
                calories = totalCalories,
                carbs = totalCarbs,
                protein = totalProtein,
                fat = totalFat
            ),
            recordedDaysCount = recordedDaysCount,
            totalMealCount = filteredMeals.size,
            mealTypeBreakdowns = mealTypeBreakdowns,
            windowDaysCount = windowDays
        )
    }
}
