package com.example.a211477_drnazatul_Project2

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.a211477_drnazatul_Project2.data.AppDatabase
import com.example.a211477_drnazatul_Project2.data.TodoRepository
import com.example.a211477_drnazatul_Project2.data.ForumRepository
import com.example.a211477_drnazatul_Project2.screens.*
import com.example.a211477_drnazatul_Project2.ui.theme.UpSkillTheme
import com.example.a211477_drnazatul_Project2.viewmodel.UpSkillViewModel
import com.example.a211477_drnazatul_Project2.viewmodel.UpSkillViewModel2
import kotlinx.coroutines.launch // FIXED: Missing import resolved
import kotlinx.coroutines.Dispatchers // FIXED: Missing import resolved
import kotlinx.coroutines.withContext // FIXED: Missing import resolved
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getDatabase(applicationContext)
        val repository = TodoRepository(database.todoDao())

        //SYNC DOWN TO EMULATOR: Fetch cloud resources at startup

        val firestore = FirebaseFirestore.getInstance()
        firestore.collection("todos").get()
            .addOnSuccessListener { result ->
                lifecycleScope.launch(Dispatchers.IO) {
                    val localItems = database.todoDao().getAllTodosDirect()
                    val localTitles = localItems.map { it.taskTitle }

                    for (document in result) {
                        val cloudTitle = document.getString("taskTitle") ?: ""
                        val cloudCompleted = document.getBoolean("isCompleted") ?: false

                        if (cloudTitle.isNotBlank() && !localTitles.contains(cloudTitle)) {
                            database.todoDao().insertTodo(
                                com.example.a211477_drnazatul_Project2.data.TodoEntity(
                                    taskTitle = cloudTitle,
                                    isCompleted = cloudCompleted
                                )
                            )
                        }
                    }
                }
            }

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
                        navController.navigate("scanner_screen")
                    } else {
                        Toast.makeText(context, "Camera permission required for scanning", Toast.LENGTH_SHORT).show()
                    }
                }

                MainScaffoldScreen(
                    currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route,
                    onTabSelected = { targetRoute ->
                        navController.navigate(targetRoute) {
                            popUpTo("main") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                ) {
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
                                onNavigateToProfile = { navController.navigate("profile_screen") },
                                onNavigateToSearch = { navController.navigate("search") },
                                onNavigateToSkills = { navController.navigate("todo_screen") },
                                onNavigateToScanner = {
                                    cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
                                }
                            )
                        }

                        composable("scanner_screen") {
                            val screenContext = LocalContext.current
                            val scope = rememberCoroutineScope() // Correctly scoped for Compose

                            val networkRepository = remember { com.example.a211477_drnazatul_Project2.data.NetworkRepository() }
                            val screenDatabase = remember { com.example.a211477_drnazatul_Project2.data.AppDatabase.getDatabase(screenContext) }

                            ScannerScreen(
                                onCodeScanned = { scannedKeyword ->
                                    networkRepository.fetchEducationalResources(scannedKeyword) { books ->
                                        if (!books.isNullOrEmpty()) {
                                            val topBook = books.first()
                                            val author = topBook.authorName?.firstOrNull() ?: "Unknown Author"
                                            val studyTaskText = "Read Bonus: ${topBook.title} by $author (Scanned: $scannedKeyword)"

                                            // 1. FIXED: Correctly launch coroutine on IO context
                                            scope.launch {
                                                withContext(Dispatchers.IO) {
                                                    val bonusTodo = com.example.a211477_drnazatul_Project2.data.TodoEntity(
                                                        taskTitle = studyTaskText,
                                                        isCompleted = false
                                                    )
                                                    screenDatabase.todoDao().insertTodo(bonusTodo)
                                                }
                                            }

                                            // 2. ☁️ Sync up to Firebase Firestore collection safely
                                            val cloudTodo = hashMapOf(
                                                "taskTitle" to studyTaskText,
                                                "isCompleted" to false
                                            )
                                            FirebaseFirestore.getInstance().collection("todos")
                                                .add(cloudTodo)
                                        }
                                        navController.popBackStack()
                                    }
                                },
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("qa_forum_screen") {
                            QaForumScreen(
                                onNavigateToNewPost = { navController.navigate("new_post_screen") }
                            )
                        }

                        composable("todo_screen") {
                            TodoScreen(
                                todoList = todoList,
                                onAddTodo = { title -> upSkillViewModel2.addTodo(title) },
                                onDeleteTodo = { todo -> upSkillViewModel2.removeTodo(todo) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("profile_screen") {
                            ProfileScreen(uiState, { newName, newEmail ->
                                upSkillViewModel.updateProfile(newName, newEmail)
                            }, {
                                navController.popBackStack()
                            })
                        }

                        composable("goal") {
                            GoalScreen(uiState.dailyGoal) {
                                upSkillViewModel.updateGoal(it)
                                navController.popBackStack()
                            }
                        }

                        composable("details") {
                            DetailScreen(uiState.enrolledCourse) {
                                navController.popBackStack()
                            }
                        }

                        composable("search") {
                            SearchScreen({ course ->
                                upSkillViewModel.enrollInCourse(course)
                                navController.navigate("details")
                            }, {
                                navController.popBackStack()
                            })
                        }

                        composable(
                            route = "course_detail_screen/{scannedCode}",
                            arguments = listOf(navArgument("scannedCode") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val scannedCode = backStackEntry.arguments?.getString("scannedCode") ?: ""
                            CourseDetailScreen(
                                scannedCode = scannedCode,
                                onBack = { navController.popBackStack() },
                                onSaveOffline = {}
                            )
                        }

                        composable("new_post_screen") {
                            NewPostScreen(
                                onPostSuccess = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}