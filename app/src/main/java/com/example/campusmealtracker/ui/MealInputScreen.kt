package com.example.campusmealtracker.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Flatware
import androidx.compose.material.icons.rounded.RamenDining
import androidx.compose.material.icons.rounded.RiceBowl
import androidx.compose.material.icons.rounded.SetMeal
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.campusmealtracker.data.model.MealType
import com.example.campusmealtracker.util.ImageUtils
import java.io.File
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealInputScreen(
    viewModel: MealViewModel,
    onSaveSuccess: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            val path = ImageUtils.copyUriToInternal(context, it)
            if (path != null) {
                viewModel.updatePhotoUri(path)
            }
        }
    }

    Scaffold(
        bottomBar = {
            BottomAppBar {
                Button(
                    onClick = {
                        viewModel.saveCurrentMeal()
                        onSaveSuccess()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    enabled = state.draftEntries.isNotEmpty()
                ) {
                    Text("식사 기록 저장하기")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 날짜 및 시간 선택
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = state.date,
                    onValueChange = {},
                    label = { Text("날짜") },
                    readOnly = true,
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            val c = Calendar.getInstance()
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    val formatted = String.format("%04d-%02d-%02d", y, m + 1, d)
                                    viewModel.updateDate(formatted)
                                },
                                c.get(Calendar.YEAR),
                                c.get(Calendar.MONTH),
                                c.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        },
                    enabled = false,
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    trailingIcon = { Icon(Icons.Default.DateRange, "날짜") }
                )
                OutlinedTextField(
                    value = state.time,
                    onValueChange = {},
                    label = { Text("시간") },
                    readOnly = true,
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            val c = Calendar.getInstance()
                            TimePickerDialog(
                                context,
                                { _, h, m ->
                                    val formatted = String.format("%02d:%02d", h, m)
                                    viewModel.updateTime(formatted)
                                },
                                c.get(Calendar.HOUR_OF_DAY),
                                c.get(Calendar.MINUTE),
                                true
                            ).show()
                        },
                    enabled = false,
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }

            // 끼니 종류 선택
            Text("끼니 종류", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MealType.entries.forEach { mealType ->
                    FilterChip(
                        selected = state.mealType == mealType,
                        onClick = { viewModel.updateMealType(mealType) },
                        label = { Text(mealType.displayName) }
                    )
                }
            }

            // 사진 입력 및 프리셋
            Text("음식 사진", style = MaterialTheme.typography.titleMedium)
            if (state.photoUri.isNotEmpty()) {
                val isPreset = state.photoUri.startsWith("preset:")
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (isPreset) {
                            val presetIcon = when (state.photoUri) {
                                "preset:rice" -> Icons.Rounded.RiceBowl
                                "preset:bowl" -> Icons.Rounded.SetMeal
                                "preset:noodle" -> Icons.Rounded.RamenDining
                                "preset:salad" -> Icons.Rounded.Eco
                                else -> Icons.Default.Image
                            }
                            Icon(
                                imageVector = presetIcon,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(100.dp)
                                    .align(Alignment.Center),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            AsyncImage(
                                model = File(state.photoUri),
                                contentDescription = "음식 사진",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        IconButton(
                            onClick = { viewModel.updatePhotoUri("") },
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Icon(Icons.Default.Close, "사진 삭제")
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            photoPickerLauncher.launch(
                                androidx.activity.result.PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("갤러리")
                    }
                }
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item { PresetChip("백반", "preset:rice", Icons.Rounded.RiceBowl) { viewModel.updatePhotoUri(it) } }
                    item { PresetChip("덮밥", "preset:bowl", Icons.Rounded.SetMeal) { viewModel.updatePhotoUri(it) } }
                    item { PresetChip("면류", "preset:noodle", Icons.Rounded.RamenDining) { viewModel.updatePhotoUri(it) } }
                    item { PresetChip("샐러드", "preset:salad", Icons.Rounded.Eco) { viewModel.updatePhotoUri(it) } }
                }
            }

            HorizontalDivider()

            // 음식 검색 및 추가
            Text("음식 추가", style = MaterialTheme.typography.titleMedium)
            if (state.selectedFood == null) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    label = { Text("음식 검색") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    modifier = Modifier.fillMaxWidth()
                )
                if (state.searchResults.isNotEmpty()) {
                    Card(modifier = Modifier.heightIn(max = 200.dp)) {
                        LazyColumn {
                            items(state.searchResults) { food ->
                                ListItem(
                                    headlineContent = { Text(food.name) },
                                    supportingContent = { Text("${food.category} • 100g당 ${food.caloriesPer100g}kcal") },
                                    modifier = Modifier.clickable { viewModel.selectFood(food) }
                                )
                            }
                        }
                    }
                }
            } else {
                val food = state.selectedFood!!
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(food.name, style = MaterialTheme.typography.titleMedium)
                            IconButton(onClick = { viewModel.clearSelectedFood() }) {
                                Icon(Icons.Default.Close, "취소")
                            }
                        }
                        OutlinedTextField(
                            value = state.gramsInput,
                            onValueChange = { viewModel.updateGramsInput(it) },
                            label = { Text("섭취량 (g)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { viewModel.addDraftEntry() },
                            modifier = Modifier.align(Alignment.End),
                            enabled = (state.gramsInput.toDoubleOrNull() ?: 0.0) > 0
                        ) {
                            Text("식단에 음식 담기")
                        }
                    }
                }
            }

            // 실시간 영양소 미리보기 카드
            val summary = state.totalSummary
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("nutrient_preview_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("실시간 영양소 미리보기", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("총 열량: ${summary.totalCalories} kcal", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(16.dp))

                    NutrientProgressRow("탄수화물", summary.totalCarbs, summary.carbCalorieRatio)
                    NutrientProgressRow("단백질", summary.totalProtein, summary.proteinCalorieRatio)
                    NutrientProgressRow("지방", summary.totalFat, summary.fatCalorieRatio)
                }
            }

            // 담긴 음식 목록
            if (state.draftEntries.isNotEmpty()) {
                Text("담긴 음식", style = MaterialTheme.typography.titleMedium)
                state.draftEntries.forEach { entry ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        ListItem(
                            headlineContent = { Text(entry.foodName) },
                            supportingContent = {
                                Text("${entry.grams}g • ${entry.calories}kcal (탄:${entry.carbs}g 단:${entry.protein}g 지:${entry.fat}g)")
                            },
                            trailingContent = {
                                IconButton(onClick = { viewModel.removeDraftEntry(entry) }) {
                                    Icon(Icons.Default.Delete, "삭제", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PresetChip(label: String, uri: String, icon: ImageVector, onClick: (String) -> Unit) {
    ElevatedFilterChip(
        selected = false,
        onClick = { onClick(uri) },
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) }
    )
}

@Composable
fun NutrientProgressRow(label: String, amountGrams: Double, ratioPercent: Double) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.width(60.dp), style = MaterialTheme.typography.bodyMedium)
        LinearProgressIndicator(
            progress = { (ratioPercent / 100.0).toFloat() },
            modifier = Modifier
                .weight(1f)
                .height(8.dp),
        )
        Text(
            "${amountGrams}g (${ratioPercent}%)",
            modifier = Modifier.width(90.dp).padding(start = 8.dp),
            style = MaterialTheme.typography.bodySmall,
            textAlign = androidx.compose.ui.text.style.TextAlign.End
        )
    }
    Spacer(Modifier.height(4.dp))
}
