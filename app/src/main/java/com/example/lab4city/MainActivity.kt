package com.example.lab4city

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MyCityApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyCityApp() {
    val navController = rememberNavController()
    val viewModel: CityViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(12.dp))
                Text("Разделы", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.titleLarge)
                HorizontalDivider()
                LocalDataProvider.categories.forEach { category ->
                    NavigationDrawerItem(
                        label = { Text(category.name) },
                        selected = uiState.selectedCategoryId == category.id,
                        onClick = {
                            viewModel.selectCategory(category.id)
                            scope.launch { drawerState.close() }
                            navController.navigate("recommendations") {
                                popUpTo("categories") { saveState = true }
                            }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("Мой Город") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = null)
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Home, null) },
                        label = { Text("Главная") },
                        selected = true,
                        onClick = { navController.navigate("categories") }
                    )
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "categories",
                modifier = Modifier.padding(innerPadding)
            ) {
                composable("categories") {
                    CategoryListScreen { catId ->
                        viewModel.selectCategory(catId)
                        navController.navigate("recommendations")
                    }
                }
                composable("recommendations") {
                    RecommendationListScreen(uiState.selectedCategoryId) { recId ->
                        viewModel.selectRecommendation(recId)
                        navController.navigate("detail")
                    }
                }
                composable("detail") {
                    DetailScreen(uiState.selectedRecommendationId)
                }
            }
        }
    }
}

@Composable
fun CategoryListScreen(onCategoryClick: (Int) -> Unit) {
    LazyColumn {
        items(LocalDataProvider.categories) { category ->
            ListItem(
                headlineContent = { Text(category.name) },
                modifier = Modifier.clickable { onCategoryClick(category.id) },
                leadingContent = { Icon(Icons.Default.Star, null) }
            )
            HorizontalDivider()
        }
    }
}

@Composable
fun RecommendationListScreen(categoryId: Int, onRecClick: (Int) -> Unit) {
    val list = LocalDataProvider.recommendations.filter { it.categoryId == categoryId }
    LazyColumn {
        items(list) { rec ->
            ListItem(
                headlineContent = { Text(rec.name) },
                modifier = Modifier.clickable { onRecClick(rec.id) },
                leadingContent = { Icon(Icons.Default.Place, null) }
            )
            HorizontalDivider()
        }
    }
}

@Composable
fun DetailScreen(recId: Int) {
    val rec = LocalDataProvider.recommendations.find { it.id == recId }
    rec?.let {
        Column(modifier = Modifier.padding(16.dp)) {
            // Вместо картинки из ресурсов используем стандартную иконку, чтобы не было ошибок R.
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                modifier = Modifier.size(100.dp).padding(bottom = 16.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(text = it.name, style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = it.description, style = MaterialTheme.typography.bodyLarge)
        }
    }
}