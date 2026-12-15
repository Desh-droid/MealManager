package com.example.myfirstapp.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.myfirstapp.data.db.AppDatabase
import com.example.myfirstapp.data.model.Meal
import com.example.myfirstapp.data.repository.FoodRepository
import com.example.myfirstapp.data.repository.MealRepository
import com.example.myfirstapp.util.NutritionCalculator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealListScreen(
    onNavigateToAddMeal: () -> Unit,
    onNavigateToAnalysis: () -> Unit,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToDataSource: () -> Unit
) {
    val context = LocalContext.current
    val db = remember { AppDatabase.getDatabase(context) }
    val mealRepository = remember { MealRepository(db.mealDao()) }
    val foodRepository = remember { FoodRepository(context) }

    val meals by mealRepository.getAllMeals().collectAsState(initial = emptyList())

    // 날짜별 식사 묶기 (날짜 내림차순 보존)
    val groupedMeals by remember(meals) {
        derivedStateOf {
            meals.groupBy { it.date }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "식사 기록 목록",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onNavigateToAddMeal,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("식사 추가")
                }

                OutlinedButton(
                    onClick = onNavigateToAnalysis,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("식사 분석")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (meals.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "아직 식사 기록이 없어요",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                            Button(onClick = onNavigateToAddMeal) {
                                Text("첫 식사 추가하기")
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    groupedMeals.forEach { (date, dateMeals) ->
                        val totalCaloriesForDate = dateMeals.sumOf { meal ->
                            NutritionCalculator.calculateForMeal(meal, foodRepository).calories
                        }
                        val displayCaloriesForDate = kotlin.math.round(totalCaloriesForDate).toLong()

                        item(key = "header_$date") {
                            DateHeaderCard(
                                date = date,
                                mealCount = dateMeals.size,
                                totalCalories = displayCaloriesForDate
                            )
                        }

                        items(dateMeals, key = { it.id }) { meal ->
                            MealItemCard(
                                meal = meal,
                                foodRepository = foodRepository,
                                onClick = { onNavigateToDetail(meal.id) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 앱 하단 데이터 출처 확인 화면 버튼
            OutlinedButton(
                onClick = onNavigateToDataSource,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("영양 데이터 출처")
            }
        }
    }
}

@Composable
fun DateHeaderCard(
    date: String,
    mealCount: Int,
    totalCalories: Long
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = date,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Text(
                text = "${totalCalories} kcal · ${mealCount}끼",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun MealItemCard(
    meal: Meal,
    foodRepository: FoodRepository,
    onClick: () -> Unit
) {
    val nutrition = remember(meal) {
        NutritionCalculator.calculateForMeal(meal, foodRepository)
    }

    val foodNames = remember(meal) {
        meal.foods.mapNotNull { mealFood ->
            foodRepository.getFoodById(mealFood.foodId)?.name
        }.joinToString(", ").ifEmpty { "음식 정보 없음" }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!meal.photoUri.isNullOrBlank()) {
                AsyncImage(
                    model = meal.photoUri,
                    contentDescription = "식사 사진",
                    modifier = Modifier
                        .size(84.dp)
                        .clip(MaterialTheme.shapes.medium),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(12.dp))
            } else {
                Surface(
                    modifier = Modifier.size(84.dp),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("사진 없음", style = MaterialTheme.typography.labelMedium)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = meal.time,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = meal.mealType.displayName,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = foodNames,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${nutrition.displayCalories} kcal",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "탄 ${nutrition.displayCarbs}g · 단 ${nutrition.protein.toInt()}g · 지 ${nutrition.fat.toInt()}g",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}
