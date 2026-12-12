package com.example.campusmealtracker.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.campusmealtracker.data.model.MealType
import com.example.campusmealtracker.domain.NutritionCalculator
import java.time.LocalDate

@Composable
fun MealAnalysisScreen(viewModel: MealViewModel) {
    val meals by viewModel.mealsFlow.collectAsState(initial = emptyList())
    val today = LocalDate.now()

    val dailyAnalysis = remember(meals) { NutritionCalculator.analyzePeriod(meals, today, 1) }
    val weeklyAnalysis = remember(meals) { NutritionCalculator.analyzePeriod(meals, today, 7) }
    val monthlyAnalysis = remember(meals) { NutritionCalculator.analyzePeriod(meals, today, 30) }

    var showWeekly by remember { mutableStateOf(false) }
    val currentA = if (showWeekly) weeklyAnalysis else dailyAnalysis

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // 섹션 A: 하루 / 한 주 영양 균형
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("영양 균형 분석", style = MaterialTheme.typography.titleLarge)
                        Row {
                            FilterChip(
                                selected = !showWeekly,
                                onClick = { showWeekly = false },
                                label = { Text("오늘") }
                            )
                            Spacer(Modifier.width(8.dp))
                            FilterChip(
                                selected = showWeekly,
                                onClick = { showWeekly = true },
                                label = { Text("최근 7일") }
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "총 섭취 열량: ${currentA.totalCalories} kcal",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(16.dp))
                    
                    // 탄단지 비율 바
                    Text("탄:단:지 칼로리 비율 (권장 50:20:30)", style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.height(8.dp))
                    
                    val carbColor = Color(0xFF42A5F5) // Blue
                    val proColor = Color(0xFFFFA726)  // Orange
                    val fatColor = Color(0xFFEF5350)  // Red
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                            .clip(RoundedCornerShape(12.dp))
                    ) {
                        if (currentA.totalCalories > 0) {
                            Box(modifier = Modifier.weight(currentA.carbCalorieRatio.toFloat().coerceAtLeast(0.01f)).fillMaxHeight().background(carbColor))
                            Box(modifier = Modifier.weight(currentA.proteinCalorieRatio.toFloat().coerceAtLeast(0.01f)).fillMaxHeight().background(proColor))
                            Box(modifier = Modifier.weight(currentA.fatCalorieRatio.toFloat().coerceAtLeast(0.01f)).fillMaxHeight().background(fatColor))
                        } else {
                            Box(modifier = Modifier.fillMaxSize().background(Color.LightGray))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("탄 ${currentA.carbCalorieRatio}%", color = carbColor, fontWeight = FontWeight.Bold)
                        Text("단 ${currentA.proteinCalorieRatio}%", color = proColor, fontWeight = FontWeight.Bold)
                        Text("지 ${currentA.fatCalorieRatio}%", color = fatColor, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 섹션 B: 최근 1달 칼로리 총량 대시보드
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("최근 30일 누적 열량", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${monthlyAnalysis.totalCalories} kcal",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(), 
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("총 기록 끼니", style = MaterialTheme.typography.labelLarge)
                            val monthMeals = meals.filter { it.date >= today.minusDays(29).toString() }
                            Text("${monthMeals.size} 끼", style = MaterialTheme.typography.titleLarge)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("끼니당 평균", style = MaterialTheme.typography.labelLarge)
                            val monthMeals = meals.filter { it.date >= today.minusDays(29).toString() }
                            val avg = if (monthMeals.isNotEmpty()) monthlyAnalysis.totalCalories / monthMeals.size else 0.0
                            Text("${String.format("%.1f", avg)} kcal", style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            }
        }

        // 섹션 C: 최근 1달 끼니 종류별 영양소 분석
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("최근 30일 끼니별 비교 (Canvas Chart)", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(24.dp))
                    
                    val maxCal = monthlyAnalysis.mealTypeStats.values.maxOfOrNull { it.totalCalories }?.coerceAtLeast(1.0) ?: 1.0
                    val primaryColor = MaterialTheme.colorScheme.primary
                    
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        MealType.entries.forEach { mealType ->
                            val stats = monthlyAnalysis.mealTypeStats[mealType] ?: return@forEach
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(mealType.displayName, modifier = Modifier.width(60.dp), fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(8.dp))
                                Canvas(modifier = Modifier.weight(1f).height(24.dp)) {
                                    val barWidth = (stats.totalCalories / maxCal).toFloat() * size.width
                                    drawRoundRect(
                                        color = primaryColor,
                                        size = Size(width = barWidth, height = size.height),
                                        cornerRadius = CornerRadius(12f, 12f)
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "${stats.totalCalories} kcal",
                                    modifier = Modifier.width(80.dp),
                                    textAlign = TextAlign.End,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                    
                    Spacer(Modifier.height(24.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(16.dp))
                    
                    // 상세 수치 요약 테이블
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("종류", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                        Text("탄(g)", modifier = Modifier.weight(1f), textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        Text("단(g)", modifier = Modifier.weight(1f), textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                        Text("지(g)", modifier = Modifier.weight(1f), textAlign = TextAlign.End, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    MealType.entries.forEach { mealType ->
                        val stats = monthlyAnalysis.mealTypeStats[mealType]
                        if (stats != null) {
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(mealType.displayName, modifier = Modifier.weight(1f))
                                Text(stats.totalCarbs.toString(), modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                                Text(stats.totalProtein.toString(), modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                                Text(stats.totalFat.toString(), modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                            }
                        }
                    }
                }
            }
        }
    }
}
