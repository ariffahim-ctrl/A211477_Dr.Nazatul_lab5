package com.example.a211477_drnazatul_Project2.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a211477_drnazatul_Project2.data.ForumRepository


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QaForumScreen(
    onNavigateToNewPost: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 1. Initialize your repository safely
    val repository = remember { ForumRepository() }

    // 2. Collect the Firestore real-time Flow as a Composable State
    val listOfFirestorePosts by repository.getRealTimePosts()
        .collectAsState(initial = emptyList())

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text("Q&A Discussion Forum", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            // A clean, modern floating action button to jump to NewPostScreen
            FloatingActionButton(
                onClick = onNavigateToNewPost,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Ask a Question")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            if (listOfFirestorePosts.isEmpty()) {
                // Shows a clean state if Firebase doesn't have any posts yet
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Connecting to cloud or waiting for posts...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                }
            } else {
                // 3. THIS IS WHERE YOUR LAZYCOLUMN SITS!
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 80.dp) // Extra padding so the FAB doesn't block items
                ) {
                    items(listOfFirestorePosts) { post ->
                        // Renders the clean card layout we built inside ForumPost.kt
                        ForumPostCard(post = post)
                    }
                }
            }
        }
    }
}