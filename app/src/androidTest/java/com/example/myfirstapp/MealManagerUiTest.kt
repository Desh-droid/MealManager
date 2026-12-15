package com.example.myfirstapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MealManagerUiTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun selectingKoreanFoodAddsItToMeal() {
        compose.onNodeWithText("식사 추가").performClick()
        compose.onNodeWithText("음식명 또는 카테고리 검색 (예: 밥, 찌개)")
            .performScrollTo()
            .performTextInput("현미밥")

        compose.onNodeWithText("현미밥").performScrollTo().performClick()

        compose.onNodeWithText("5. 선택된 음식 목록 (1개)")
            .performScrollTo()
            .assertIsDisplayed()
        compose.onNodeWithText("현미밥").assertExists()
    }

    @Test
    fun opensNutritionAnalysisFromMealHistory() {
        compose.onNodeWithText("식사 기록 목록").assertIsDisplayed()
        compose.onNodeWithText("식사 분석").performClick()

        compose.onNodeWithText("식사 영양 분석").assertIsDisplayed()
        compose.onNodeWithText("최근 30일", substring = true).assertExists()
    }
}
