package com.example.a211477_drnazatul_Project2.screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a211477_drnazatul_Project2.data.ForumRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewPostScreen(
    onPostSuccess: () -> Unit, // Your exact parameter identifier
    modifier: Modifier = Modifier
) {
    val repository = remember { ForumRepository() }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Ask a Question", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onPostSuccess) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack, // Fixes deprecation warning on line 28
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Question Title") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Describe your question details...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                enabled = !isLoading
            )

            Button(
                onClick = {
                    if (title.isNotEmpty() && content.isNotEmpty()) {
                        isLoading = true // Turn on loading indicator
                        repository.uploadQuestion(title, content) { success ->
                            isLoading = false // Turn off spinner instantly on response
                            if (success) {
                                onPostSuccess() // Returns safely to the feed screen
                            } else {
                                Log.e("NewPostScreen", "Failed to upload post to Firestore")
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading && title.isNotEmpty() && content.isNotEmpty()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White // Resolved Color import
                    )
                } else {
                    Text("Submit Post", fontSize = 16.sp)
                }
            }
        }
    }
}