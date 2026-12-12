package com.example.campusmealtracker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.RamenDining
import androidx.compose.material.icons.rounded.RiceBowl
import androidx.compose.material.icons.rounded.SetMeal
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.campusmealtracker.data.model.MealRecord
import com.example.campusmealtracker.domain.NutritionCalculator
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealListScreen(viewModel: MealViewModel) {
    val meals by viewModel.mealsFlow.collectAsState(initial = emptyList())
    val dailySummaries = remember(meals) { NutritionCalculator.summarizeByDate(meals) }

    var selectedMeal by remember { mutableStateOf<MealRecord?>(null) }

    Scaffold { innerPadding ->
        if (dailySummaries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "아직 기록된 식사가 없습니다.\n상단의 [시연 샘플 채우기] 또는\n하단 [음식 입력] 탭을 눌러보세요!",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                dailySummaries.forEach { dailySummary ->
                    item {
                        // 날짜별 헤더 카드
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = dailySummary.date,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "총 ${dailySummary.totalCalories} kcal",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                        Text("${dailySummary.mealCount}끼", modifier = Modifier.padding(horizontal = 4.dp))
                                    }
                                }
                            }
                        }
                    }

                    items(dailySummary.meals) { meal ->
                        MealCard(meal = meal, onClick = { selectedMeal = meal })
                    }
                }
            }
        }
    }

    if (selectedMeal != null) {
        MealDetailBottomSheet(
            meal = selectedMeal!!,
            onDismiss = { selectedMeal = null },
            onDelete = {
                viewModel.deleteMeal(it.id)
                selectedMeal = null
            }
        )
    }
}

@Composable
fun MealCard(meal: MealRecord, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 이미지 썸네일
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                if (meal.photoUri.startsWith("preset:")) {
                    val presetIcon = when (meal.photoUri) {
                        "preset:rice" -> Icons.Rounded.RiceBowl
                        "preset:bowl" -> Icons.Rounded.SetMeal
                        "preset:noodle" -> Icons.Rounded.RamenDining
                        "preset:salad" -> Icons.Rounded.Eco
                        else -> Icons.Rounded.RiceBowl
                    }
                    Icon(
                        imageVector = presetIcon,
                        contentDescription = null,
                        modifier = Modifier
                            .size(48.dp)
                            .align(Alignment.Center),
                        tint = MaterialTheme.colorScheme.primary
                    )
                } else if (meal.photoUri.isNotEmpty()) {
                    AsyncImage(
                        model = File(meal.photoUri),
                        contentDescription = "식사 사진",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // 내용
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SuggestionChip(
                        onClick = { },
                        label = { Text(meal.mealType.displayName) }
                    )
                    Text(text = meal.time, style = MaterialTheme.typography.bodySmall)
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                val title = if (meal.entries.isEmpty()) {
                    "음식 없음"
                } else if (meal.entries.size == 1) {
                    meal.entries.first().foodName
                } else {
                    "${meal.entries.first().foodName} 외 ${meal.entries.size - 1}종"
                }
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = "${meal.totalCalories} kcal",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealDetailBottomSheet(
    meal: MealRecord,
    onDismiss: () -> Unit,
    onDelete: (MealRecord) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 헤더
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${meal.date} ${meal.time} - ${meal.mealType.displayName}",
                    style = MaterialTheme.typography.titleLarge
                )
                IconButton(onClick = { onDelete(meal) }) {
                    Icon(Icons.Default.Delete, "삭제", tint = MaterialTheme.colorScheme.error)
                }
            }

            // 큰 이미지
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                if (meal.photoUri.startsWith("preset:")) {
                    val presetIcon = when (meal.photoUri) {
                        "preset:rice" -> Icons.Rounded.RiceBowl
                        "preset:bowl" -> Icons.Rounded.SetMeal
                        "preset:noodle" -> Icons.Rounded.RamenDining
                        "preset:salad" -> Icons.Rounded.Eco
                        else -> Icons.Rounded.RiceBowl
                    }
                    Icon(
                        imageVector = presetIcon,
                        contentDescription = null,
                        modifier = Modifier
                            .size(100.dp)
                            .align(Alignment.Center),
                        tint = MaterialTheme.colorScheme.primary
                    )
                } else if (meal.photoUri.isNotEmpty()) {
                    AsyncImage(
                        model = File(meal.photoUri),
                        contentDescription = "식사 사진",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // 영양소 요약
            val summary = remember(meal) { NutritionCalculator.summarizeNutrients(meal.entries) }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("해당 끼니 총 열량", style = MaterialTheme.typography.labelLarge)
                    Text("${summary.totalCalories} kcal", style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    NutrientProgressRow("탄수화물", summary.totalCarbs, summary.carbCalorieRatio)
                    NutrientProgressRow("단백질", summary.totalProtein, summary.proteinCalorieRatio)
                    NutrientProgressRow("지방", summary.totalFat, summary.fatCalorieRatio)
                }
            }

            // 개별 음식 목록
            Text("섭취한 음식 상세", style = MaterialTheme.typography.titleMedium)
            meal.entries.forEach { entry ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(entry.foodName)
                    Text("${entry.grams}g • ${entry.calories}kcal", color = Color.Gray)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("닫기")
            }
        }
    }
}
