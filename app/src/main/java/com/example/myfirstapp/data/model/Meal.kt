package com.example.myfirstapp.data.model

data class Meal(
    val id: Long = 0,
    val date: String, // 식사 날짜 (e.g. "2026-12-13")
    val time: String, // 식사 시간 (e.g. "12:30")
    val mealType: MealType, // 아침, 점심, 저녁, 아점, 점저, 간식
    val photoUri: String? = null, // 식사 사진 URI/경로
    val foods: List<MealFood> = emptyList() // 식사에 포함된 음식 목록
)
