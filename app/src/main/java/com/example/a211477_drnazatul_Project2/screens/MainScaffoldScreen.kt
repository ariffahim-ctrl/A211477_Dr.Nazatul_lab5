package com.example.a211477_drnazatul_Project2.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

data class NavigationTabItem(
    val title: String,
    val selectedIcon: ImageVector,
    val route: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffoldScreen(
    currentRoute: String?,
    onTabSelected: (String) -> Unit,
    content: @Composable () -> Unit
) {
    val navigationTabs = remember {
        listOf(
            NavigationTabItem("Home", Icons.Default.Home, "main"),
            NavigationTabItem("Scanner", Icons.Default.PlayArrow, "scanner_screen"),
            NavigationTabItem("Forum", Icons.Default.Share, "qa_forum_screen"), // FIXED: Universally bundled, zero dependency errors
            NavigationTabItem("My Tasks", Icons.Default.CheckCircle, "todo_screen"),
            NavigationTabItem("Profile", Icons.Default.Person, "profile_screen")
        )
    }

    // This bar will now remain active across ALL 5 main screens without vanishing
    val showBottomBar = currentRoute in listOf("main", "scanner_screen", "qa_forum_screen", "todo_screen", "profile_screen")

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    tonalElevation = 8.dp
                ) {
                    navigationTabs.forEach { tab ->
                        val isSelected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { if (!isSelected) onTabSelected(tab.route) },
                            label = { Text(tab.title, style = MaterialTheme.typography.labelMedium) },
                            icon = { Icon(imageVector = tab.selectedIcon, contentDescription = tab.title) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            content()
        }
    }
}