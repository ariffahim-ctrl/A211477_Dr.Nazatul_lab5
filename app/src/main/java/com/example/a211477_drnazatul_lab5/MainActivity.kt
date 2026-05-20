package com.example.a211477_drnazatul_lab5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.example.a211477_drnazatul_lab5.data.AppDatabase
import com.example.a211477_drnazatul_lab5.data.TodoRepository
import com.example.a211477_drnazatul_lab5.viewmodel.UpSkillViewModel2
import com.example.a211477_drnazatul_lab5.screens.MainScreen
import com.example.a211477_drnazatul_lab5.screens.GoalScreen
import com.example.a211477_drnazatul_lab5.screens.DetailScreen
import com.example.a211477_drnazatul_lab5.screens.ProfileScreen
import com.example.a211477_drnazatul_lab5.screens.SearchScreen
import com.example.a211477_drnazatul_lab5.screens.TodoScreen
import com.example.a211477_drnazatul_lab5.ui.theme.UpSkillTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getDatabase(applicationContext)
        val repository = TodoRepository(database.todoDao())

        setContent {
            UpSkillTheme {
                val navController = rememberNavController()

                val upSkillViewModel: UpSkillViewModel = viewModel()
                val uiState by upSkillViewModel.uiState.collectAsState()

                val upSkillViewModel2: UpSkillViewModel2 = viewModel(
                    factory = UpSkillViewModel2.Factory(repository)
                )
                val todoList by upSkillViewModel2.todoListState.collectAsState()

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
                            navController = navController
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
                    composable("lab5") {
                        TodoScreen(
                            todoList = todoList,
                            onAddTodo = { title -> upSkillViewModel2.addTodo(title) },
                            onDeleteTodo = { todo -> upSkillViewModel2.removeTodo(todo) },
                            onBack = { navController.popBackStack() } // Back handler works perfectly now!
                        )
                    }
                }
            }
        }
    }
}