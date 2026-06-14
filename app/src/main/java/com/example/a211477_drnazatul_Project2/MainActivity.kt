package com.example.a211477_drnazatul_Project2

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.example.a211477_drnazatul_Project2.data.AppDatabase
import com.example.a211477_drnazatul_Project2.data.TodoRepository
import com.example.a211477_drnazatul_Project2.viewmodel.UpSkillViewModel2
import com.example.a211477_drnazatul_Project2.screens.MainScreen
import com.example.a211477_drnazatul_Project2.screens.GoalScreen
import com.example.a211477_drnazatul_Project2.screens.DetailScreen
import com.example.a211477_drnazatul_Project2.screens.ProfileScreen
import com.example.a211477_drnazatul_Project2.screens.SearchScreen
import com.example.a211477_drnazatul_Project2.screens.TodoScreen
import com.example.a211477_drnazatul_Project2.screens.ScannerScreen
import com.example.a211477_drnazatul_Project2.ui.theme.UpSkillTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getDatabase(applicationContext)
        val repository = TodoRepository(database.todoDao())

        setContent {
            UpSkillTheme {
                val navController = rememberNavController()
                val context = LocalContext.current

                val upSkillViewModel: UpSkillViewModel = viewModel()
                val uiState by upSkillViewModel.uiState.collectAsState()

                val upSkillViewModel2: UpSkillViewModel2 = viewModel(
                    factory = UpSkillViewModel2.Factory(repository)
                )
                val todoList by upSkillViewModel2.todoListState.collectAsState()

                val cameraPermissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { isGranted ->
                    if (isGranted) {
                        navController.navigate("scanner")
                    } else {
                        Toast.makeText(context, "Permission Denied", Toast.LENGTH_SHORT).show()
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = "main"
                ) {
                    composable("main") {
                        MainScreen(
                            uiState = uiState,
                            onNavigateToGoal = { navController.navigate("goal") },
                            onEnrollClick = { course ->
                                upSkillViewModel.enrollInCourse(course)
                                navController.navigate("details")
                            },
                            onNavigateToProfile = { navController.navigate("profile") },
                            onNavigateToSearch = { navController.navigate("search") },
                            onNavigateToSkills = { navController.navigate("skills") }, // Triggers skills destination
                            onNavigateToScanner = {
                                // Requests permissions cleanly and navigates to your scanner automatically
                                cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
                            }
                        )
                    }
                    composable("goal") {
                        GoalScreen(uiState.dailyGoal, {
                            upSkillViewModel.updateGoal(it)
                            navController.popBackStack()
                        })
                    }
                    composable("details") {
                        DetailScreen(uiState.enrolledCourse, {
                            navController.popBackStack()
                        })
                    }
                    composable("profile") {
                        ProfileScreen(uiState, { newName, newEmail ->
                            upSkillViewModel.updateProfile(newName, newEmail)
                        }, {
                            navController.popBackStack()
                        })
                    }
                    composable("search") {
                        SearchScreen({ course ->
                            upSkillViewModel.enrollInCourse(course)
                            navController.navigate("details")
                        }, {
                            navController.popBackStack()
                        })
                    }
                    composable("skills") {
                        TodoScreen(
                            todoList = todoList,
                            onAddTodo = { title -> upSkillViewModel2.addTodo(title) },
                            onDeleteTodo = { todo -> upSkillViewModel2.removeTodo(todo) },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable("scanner") {
                        ScannerScreen(
                            onCodeScanned = { result ->
                                navController.popBackStack()
                                Toast.makeText(context, "Scanned: $result", Toast.LENGTH_LONG).show()
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}