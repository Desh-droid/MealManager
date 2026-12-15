package com.example.myfirstapp.ui.screen

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.myfirstapp.data.db.AppDatabase
import com.example.myfirstapp.data.model.FoodItem
import com.example.myfirstapp.data.model.Meal
import com.example.myfirstapp.data.model.MealFood
import com.example.myfirstapp.data.model.MealType
import com.example.myfirstapp.data.repository.FoodRepository
import com.example.myfirstapp.data.repository.MealRepository
import com.example.myfirstapp.util.NutritionCalculator
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

data class SelectedMealFoodState(
    val food: FoodItem,
    var intakeGramsStr: String = "100"
) {
    val intakeGramsDouble: Double?
        get() = intakeGramsStr.toDoubleOrNull()

    val isValidIntake: Boolean
        get() {
            val value = intakeGramsDouble
            return value != null && value.isFinite() && value > 0.0
        }

    val validIntakeGrams: Double
        get() = if (isValidIntake) intakeGramsDouble!! else 0.0
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MealAddScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val calendar = remember { Calendar.getInstance() }
    val coroutineScope = rememberCoroutineScope()

    // Database & Repositories
    val db = remember { AppDatabase.getDatabase(context) }
    val mealRepository = remember { MealRepository(db.mealDao()) }
    val foodRepository = remember { FoodRepository(context) }

    var selectedDate by remember {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        mutableStateOf(String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month, day))
    }

    var selectedTime by remember {
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)
        mutableStateOf(String.format(Locale.getDefault(), "%02d:%02d", hour, minute))
    }

    var selectedMealType by remember { mutableStateOf(MealType.LUNCH) }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }

    // 식사 저장 처리 상태 (중복 클릭 방지 및 오류 메시지)
    var isSaving by remember { mutableStateOf(false) }
    var saveErrorMessage by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val flag = Intent.FLAG_GRANT_READ_URI_PERMISSION
            try {
                context.contentResolver.takePersistableUriPermission(uri, flag)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            selectedPhotoUri = uri
        }
    }

    var searchQuery by remember { mutableStateOf("") }
    val selectedFoods = remember { mutableStateListOf<SelectedMealFoodState>() }

    val searchResults by remember(searchQuery) {
        derivedStateOf {
            if (searchQuery.isBlank()) emptyList()
            else foodRepository.searchFoods(searchQuery).take(8)
        }
    }

    val datePickerDialog = remember {
        val initialYear = calendar.get(Calendar.YEAR)
        val initialMonth = calendar.get(Calendar.MONTH)
        val initialDay = calendar.get(Calendar.DAY_OF_MONTH)
        DatePickerDialog(
            context,
            { _, year, monthOfYear, dayOfMonth ->
                selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, monthOfYear + 1, dayOfMonth)
            },
            initialYear,
            initialMonth,
            initialDay
        )
    }

    val timePickerDialog = remember {
        val initialHour = calendar.get(Calendar.HOUR_OF_DAY)
        val initialMinute = calendar.get(Calendar.MINUTE)
        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                selectedTime = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute)
            },
            initialHour,
            initialMinute,
            true
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("식사 추가") },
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
            // 1. 날짜 및 시간 선택 섹션
            Text(
                text = "1. 식사 날짜 및 시간 선택",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { datePickerDialog.show() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "📅 $selectedDate")
                }

                OutlinedButton(
                    onClick = { timePickerDialog.show() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = "⏰ $selectedTime")
                }
            }

            // 2. 끼니 선택 섹션 (아침 점심 저녁 아점 점저 간식 야식)
            Text(
                text = "2. 끼니 구분 선택",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                MealType.entries.forEach { mealType ->
                    FilterChip(
                        selected = (selectedMealType == mealType),
                        onClick = { selectedMealType = mealType },
                        label = { Text(mealType.displayName) }
                    )
                }
            }

            // 3. 식사 사진 선택 및 미리보기 섹션 (Android Photo Picker)
            Text(
                text = "3. 식사 사진 등록 (Photo Picker)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedButton(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (selectedPhotoUri == null) "📷 식사 사진 선택" else "📷 사진 변경하기")
            }

            selectedPhotoUri?.let { uri ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AsyncImage(
                            model = uri,
                            contentDescription = "선택된 식사 사진 미리보기",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(MaterialTheme.shapes.medium),
                            contentScale = ContentScale.Crop
                        )

                        TextButton(
                            onClick = { selectedPhotoUri = null }
                        ) {
                            Text("사진 삭제", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // 4. 음식 검색 및 추가 섹션
            Text(
                text = "4. 음식 검색 및 추가",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("음식명 또는 카테고리 검색 (예: 밥, 찌개)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            if (searchResults.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    tonalElevation = 2.dp,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Column {
                        Text(
                            text = "검색 결과 (클릭하여 식사에 추가):",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        searchResults.forEach { food ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val isAlreadyAdded = selectedFoods.any { it.food.id == food.id }
                                        if (isAlreadyAdded) {
                                            Toast.makeText(context, "'${food.name}'은(는) 이미 추가된 음식입니다.", Toast.LENGTH_SHORT).show()
                                        } else {
                                            selectedFoods.add(SelectedMealFoodState(food = food, intakeGramsStr = "100"))
                                            searchQuery = ""
                                            saveErrorMessage = null
                                            focusManager.clearFocus()
                                        }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = food.name, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${food.category} • 100g 당 ${food.caloriesPer100g}kcal",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Text(
                                    text = "+ 추가",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            HorizontalDivider()
                        }
                    }
                }
            }

            if (searchQuery.isNotBlank() && searchResults.isEmpty()) {
                Text("검색 결과가 없습니다.", style = MaterialTheme.typography.bodyMedium)
            }

            // 5. 추가된 음식 목록 섹션
            Text(
                text = "5. 선택된 음식 목록 (${selectedFoods.size}개)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            if (selectedFoods.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(
                        text = "아직 추가된 음식이 없습니다. 위에서 음식을 검색하여 추가해보세요.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                selectedFoods.forEachIndexed { index, selectedItem ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = selectedItem.food.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(text = "분류: ${selectedItem.food.category}", style = MaterialTheme.typography.bodySmall)
                                }

                                TextButton(onClick = {
                                    selectedFoods.removeAt(index)
                                    saveErrorMessage = null
                                }) {
                                    Text("❌ 제거", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(text = "섭취량(g):", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                OutlinedTextField(
                                    value = selectedItem.intakeGramsStr,
                                    onValueChange = { newValue ->
                                        selectedFoods[index] = selectedItem.copy(intakeGramsStr = newValue)
                                        saveErrorMessage = null
                                    },
                                    modifier = Modifier.width(140.dp),
                                    singleLine = true,
                                    isError = !selectedItem.isValidIntake,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    placeholder = { Text("예: 150.5") }
                                )
                            }

                            if (!selectedItem.isValidIntake) {
                                Text(
                                    text = "⚠️ 섭취량은 0보다 큰 숫자(g)여야 합니다. (예: 100, 150.5)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                val itemNutrition = NutritionCalculator.calculateForFoodRaw(selectedItem.food, selectedItem.validIntakeGrams)
                                Text(
                                    text = "영양 성분: ${itemNutrition.displayCalories}kcal (탄: ${itemNutrition.displayCarbs}g, 단: ${itemNutrition.displayProtein}g, 지: ${itemNutrition.displayFat}g)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // 6. 선택된 값 요약 및 총 영양 정보 미리보기 카드
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "📌 선택한 식사 정보 및 영양성분 미리보기",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "날짜 / 시간:", fontWeight = FontWeight.SemiBold)
                        Text(text = "$selectedDate $selectedTime")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "끼니 구분:", fontWeight = FontWeight.SemiBold)
                        Text(
                            text = selectedMealType.displayName,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "식사 사진:", fontWeight = FontWeight.SemiBold)
                        Text(text = if (selectedPhotoUri != null) "첨부됨 🖼️" else "없음")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "추가된 음식 수:", fontWeight = FontWeight.SemiBold)
                        Text(text = "${selectedFoods.size}개")
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    val validItems = selectedFoods.filter { it.isValidIntake }.map { Pair(it.food, it.validIntakeGrams) }
                    val totalNutrition = NutritionCalculator.calculateTotalFromItems(validItems)

                    Text(
                        text = "⚡ 실시간 총 영양 정보 (소수점 첫째자리 반올림 표시):",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "🔥 총열량: ${totalNutrition.displayCalories} kcal\n" +
                                "🌾 탄수화물: ${totalNutrition.displayCarbs} g | " +
                                "🥩 단백질: ${totalNutrition.displayProtein} g | " +
                                "🥑 지방: ${totalNutrition.displayFat} g",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // 저장 오류 문구 표시
            saveErrorMessage?.let { errorMsg ->
                Text(
                    text = errorMsg,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            // 7. MealRepository 연동 저장 버튼
            Button(
                onClick = {
                    if (selectedFoods.isEmpty()) {
                        saveErrorMessage = "⚠️ 음식을 1개 이상 추가해야 저장할 수 있습니다."
                        return@Button
                    }

                    val hasInvalidIntake = selectedFoods.any { !it.isValidIntake }
                    if (hasInvalidIntake) {
                        saveErrorMessage = "⚠️ 모든 음식의 섭취량을 0보다 큰 유효한 숫자(g)로 입력해주세요."
                        return@Button
                    }

                    // 유효한 상태일 때 저장 진행 (중복 클릭 방지)
                    if (!isSaving) {
                        isSaving = true
                        saveErrorMessage = null

                        coroutineScope.launch {
                            try {
                                val mealToSave = Meal(
                                    id = 0, // Auto-generate ID in Room
                                    date = selectedDate,
                                    time = selectedTime,
                                    mealType = selectedMealType,
                                    photoUri = selectedPhotoUri?.toString(),
                                    foods = selectedFoods.map {
                                        MealFood(
                                            foodId = it.food.id,
                                            intakeGrams = it.validIntakeGrams
                                        )
                                    }
                                )

                                mealRepository.saveMeal(mealToSave)
                                Toast.makeText(context, "식사가 성공적으로 저장되었습니다.", Toast.LENGTH_SHORT).show()
                                onNavigateBack() // 성공 시 식사 목록 화면으로 이동
                            } catch (e: Exception) {
                                isSaving = false
                                saveErrorMessage = "❌ 저장 중 오류가 발생했습니다: ${e.localizedMessage ?: "알 수 없는 오류"}"
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.height(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("식사 저장 중...")
                } else {
                    Text("💾 식사 기록 저장하기", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
