package com.example.a211477_drnazatul_Project2.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.a211477_drnazatul_Project2.data.PromoResponse
import com.example.a211477_drnazatul_Project2.data.RetrofitClient
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseDetailScreen(
    scannedCode: String,
    onBack: () -> Unit,
    onSaveOffline: (PromoResponse) -> Unit // We will hook this parameter up to Room later
) {
    var promoState by remember { mutableStateOf<PromoResponse?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // LAUNCHED EFFECT: Safely triggers the dynamic Internet data fetch when screen opens
    LaunchedEffect(scannedCode) {
        try {
            isLoading = true
            errorMessage = null

            // Call Retrofit Client asynchronously from the background
            val response = RetrofitClient.instance.getPromoDetails(scannedCode)
            promoState = response
        } catch (e: Exception) {
            errorMessage = "Failed to fetch details from internet.\nEnsure your device is connected."
            // Fallback mock model so you can still test it without working internet endpoints
            promoState = PromoResponse(
                code = scannedCode,
                courseTitle = "Advanced Android Development (Mock Link)",
                discountPercentage = 25,
                description = "Master Jetpack Compose, Retrofit APIs, and Room offline architectures.",
                validUntil = "31 Dec 2026"
            )
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Unlocked Promo Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator()
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    errorMessage?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }

                    promoState?.let { promo ->
                        // The Dynamic Discount Card Element
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(24.dp)) {
                                Text(
                                    text = "SUCCESSFULLY SCANNED",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = promo.courseTitle,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "${promo.discountPercentage}% OFF",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Black
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = promo.description,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Divider(color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.2f))
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "Code: ${promo.code}", style = MaterialTheme.typography.bodySmall)
                                    Text(text = "Expires: ${promo.validUntil}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        // Button connecting to Pillar 3 (Local Persistence Layer)
                        Button(
                            onClick = {
                                onSaveOffline(promo)
                                Toast.makeText(context, "Promo code cached locally!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Save Promo Offline")
                        }
                    }
                }
            }
        }
    }
}