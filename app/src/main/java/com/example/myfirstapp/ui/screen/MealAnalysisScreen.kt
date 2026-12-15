package com.example.myfirstapp.ui.screen

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myfirstapp.data.db.AppDatabase
import com.example.myfirstapp.data.model.MealType
import com.example.myfirstapp.data.repository.FoodRepository
import com.example.myfirstapp.data.repository.MealRepository
import com.example.myfirstapp.domain.usecase.CalculatePeriodNutritionUseCase
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MealAnalysisScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val calendar = remember { Calendar.getInstance() }
    val db = remember { AppDatabase.getDatabase(context) }
    val mealRepository = remember { MealRepository(db.mealDao()) }
    val foodRepository = remember { FoodRepository(context) }
    val calculateUseCase = remember { CalculatePeriodNutritionUseCase() }

    val todayStr = remember { LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) }
    var selectedDate by remember { mutableStateOf(todayStr) }
    var selectedPeriodDays by remember { mutableIntStateOf(7) } // 기본값: 최근 7일

    val meals by mealRepository.getAllMeals().collectAsState(initial = emptyList())

    // Domain layer UseCase를 이용한 7일/30일/오늘 기간 계산 및 영양성분/끼니별 집계
    val periodResult = remember(selectedDate, selectedPeriodDays, meals) {
        calculateUseCase.execute(selectedDate, meals, foodRepository, selectedPeriodDays, todayStr)
    }

    val datePickerDialog = remember {
        val initialYear = calendar.get(Calendar.YEAR)
        val initialMonth = calendar.get(Calendar.MONTH)
        val initialDay = calendar.get(Calendar.DAY_OF_MONTH)
        DatePickerDialog(
            context,
            { _, year, monthOfYear, dayOfMonth ->
                val chosenDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, monthOfYear + 1, dayOfMonth)
                selectedDate = chosenDate
            },
            initialYear,
            initialMonth,
            initialDay
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("식사 영양 분석", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Text(
                            text = "←",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. 기준 날짜 및 분석 기간 선택 섹션
            Text(
                text = "1. 분석 기준 날짜 및 기간 선택",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedButton(
                onClick = { datePickerDialog.show() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "📅 기준 날짜: $selectedDate" + if (selectedDate == todayStr) " (오늘)" else "",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = (selectedPeriodDays == 1),
                    onClick = { selectedPeriodDays = 1 },
                    label = { Text("오늘 (1일)") }
                )
                FilterChip(
                    selected = (selectedPeriodDays == 7),
                    onClick = { selectedPeriodDays = 7 },
                    label = { Text("최근 7일 (오늘 포함)") }
                )
                FilterChip(
                    selected = (selectedPeriodDays == 30),
                    onClick = { selectedPeriodDays = 30 },
                    label = { Text("최근 30일 (오늘 포함)") }
                )
            }

            // 2. 표시 기간 카드 (시작일 ~ 종료일 명시)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val periodTitle = when (selectedPeriodDays) {
                        1 -> "오늘 요약"
                        7 -> "최근 7일 전체 요약"
                        else -> "최근 30일 전체 요약"
                    }

                    Text(
                        text = "🗓️ $periodTitle (표시 기간 명시)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "• 표시 기간: ${periodResult.startDate} ~ ${periodResult.endDate} (${selectedPeriodDays}일간)",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "※ 미래 날짜의 식사 기록은 분석에서 제외됩니다.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                    )
                }
            }

            // 3. 선택한 기간 전체 총열량 및 영양성분 합계
            Text(
                text = "2. 선택한 기간 영양성분 전체 요약",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "🔥 선택 기간 총 섭취 열량",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = "${periodResult.totalNutrition.displayCalories} kcal",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))

                    Text(
                        text = "🌾 총 탄수화물: ${periodResult.totalNutrition.displayCarbs} g\n" +
                                "🥩 총 단백질: ${periodResult.totalNutrition.displayProtein} g\n" +
                                "🥑 총 지방: ${periodResult.totalNutrition.displayFat} g",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // 4. 선택 기간 끼니 종류별 요약 표 (아침, 아점, 점심, 점저, 저녁, 야식, 간식/음료)
            Text(
                text = "3. 끼니 종류별 섭취 횟수 및 영양성분 요약",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
                        .clip(MaterialTheme.shapes.medium)
                ) {
                    // Table Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "끼니 구분", modifier = Modifier.weight(1.5f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                        Text(text = "횟수", modifier = Modifier.weight(0.8f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.End)
                        Text(text = "열량", modifier = Modifier.weight(1.0f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.End)
                        Text(text = "탄 / 단 / 지(g)", modifier = Modifier.weight(2.0f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.End)
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Table Rows
                    periodResult.mealTypeBreakdowns.forEach { breakdown ->
                        val label = if (breakdown.mealType == MealType.SNACK) "간식/음료" else breakdown.mealType.displayName
                        val n = breakdown.totalNutrition

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = label, modifier = Modifier.weight(1.5f), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "${breakdown.count}회",
                                modifier = Modifier.weight(0.8f),
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.End,
                                fontWeight = if (breakdown.count > 0) FontWeight.Bold else FontWeight.Normal,
                                color = if (breakdown.count > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(text = "${n.displayCalories}kcal", modifier = Modifier.weight(1.0f), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.End)
                            Text(
                                text = "${n.displayCarbs} / ${n.displayProtein} / ${n.displayFat}",
                                modifier = Modifier.weight(2.0f),
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.End
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                }
            }

            // 5. 기록이 있는 날짜 수 명시
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = if (periodResult.isLessThan30Days) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                shape = MaterialTheme.shapes.medium
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val daysText = if (periodResult.isLessThan30Days) {
                        "ℹ️ 선택한 ${selectedPeriodDays}일 중 식사 기록이 존재하는 날은 총 ${periodResult.recordedDaysCount}일간의 데이터입니다. (총 ${periodResult.totalMealCount}건의 식사)"
                    } else {
                        "ℹ️ 선택한 ${selectedPeriodDays}일 전체 기간의 식사 기록 데이터 기준입니다. (총 ${periodResult.totalMealCount}건의 식사)"
                    }

                    Text(
                        text = daysText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (periodResult.isLessThan30Days) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onNavigateBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("식사 목록으로 돌아가기")
            }
        }
    }
}
