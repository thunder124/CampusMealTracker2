package com.example.campusmealtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.campusmealtracker.ui.MealAnalysisScreen
import com.example.campusmealtracker.ui.MealInputScreen
import com.example.campusmealtracker.ui.MealListScreen
import com.example.campusmealtracker.ui.MealViewModel
import com.example.campusmealtracker.ui.theme.CampusMealTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CampusMealTrackerTheme {
                val appContainer = (application as CampusMealApplication).container
                val viewModel: MealViewModel = viewModel(
                    factory = MealViewModel.provideFactory(
                        appContainer.foodRepository,
                        appContainer.mealRepository
                    )
                )
                CampusMealApp(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusMealApp(viewModel: MealViewModel) {
    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("학식 영양 매니저") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    TextButton(onClick = { viewModel.loadDemoData() }) {
                        Text("1달 샘플 채우기", color = MaterialTheme.colorScheme.onPrimary)
                    }
                    TextButton(onClick = { viewModel.clearAllData() }) {
                        Text("초기화", color = MaterialTheme.colorScheme.errorContainer)
                    }
                }
            )
        },
        bottomBar = {
            Column {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "영양 데이터 출처: 식품의약품안전처 식품영양성분 데이터베이스 (공공데이터 100선)",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "목록") },
                        label = { Text("식사 목록") },
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Add, contentDescription = "입력") },
                        label = { Text("음식 입력") },
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Analytics, contentDescription = "분석") },
                        label = { Text("식사 분석") },
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 }
                    )
                }
            }
        }
    ) { innerPadding ->
        Surface(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when (selectedTab) {
                0 -> MealListScreen(viewModel)
                1 -> MealInputScreen(viewModel) { selectedTab = 0 }
                2 -> MealAnalysisScreen(viewModel)
            }
        }
    }
}
