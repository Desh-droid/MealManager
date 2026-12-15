package com.example.myfirstapp.domain.model

import com.example.myfirstapp.data.model.MealType
import com.example.myfirstapp.util.CalculatedNutrition

data class MealTypeNutritionBreakdown(
    val mealType: MealType,
    val count: Int, // 끼니별 식사 기록 횟수
    val totalNutrition: CalculatedNutrition // 해당 끼니별 영양소 합계
)

data class PeriodNutritionResult(
    val startDate: String, // 분석 시작일 (YYYY-MM-DD)
    val endDate: String,   // 분석 종료일 (YYYY-MM-DD)
    val todayDate: String, // 오늘 날짜 (YYYY-MM-DD)
    val totalNutrition: CalculatedNutrition, // 최근 30일 총 영양소 합산
    val recordedDaysCount: Int, // 최근 30일 중 실제 식사 기록이 존재하는 고유 날짜 수
    val totalMealCount: Int,    // 해당 기간 내 총 식사 건수
    val mealTypeBreakdowns: List<MealTypeNutritionBreakdown> = emptyList(), // 끼니 종류별 섭취 횟수 및 영양성분 합계
    val windowDaysCount: Int = 30 // 전체 분석 기간 기준일 (30일)
) {
    val isLessThan30Days: Boolean
        get() = recordedDaysCount < windowDaysCount
}
