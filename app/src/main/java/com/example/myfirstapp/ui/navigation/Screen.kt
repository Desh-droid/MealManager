package com.example.myfirstapp.ui.navigation

sealed class Screen(val route: String, val title: String) {
    object MealList : Screen("meal_list", "식사 목록")
    object MealAdd : Screen("meal_add", "식사 추가")
    object MealAnalysis : Screen("meal_analysis", "식사 분석")
    object DataSource : Screen("data_source", "데이터 출처")
    object MealDetail : Screen("meal_detail/{mealId}", "식사 상세") {
        fun createRoute(mealId: Long) = "meal_detail/$mealId"
    }
}
