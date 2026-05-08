package com.medicalconsultant.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.medicalconsultant.ui.theme.StatusGreen
import com.medicalconsultant.ui.theme.StatusRed
import com.medicalconsultant.viewmodel.MedicalViewModel
import com.medicalconsultant.viewmodel.QueryUiState
import com.medicalconsultant.viewmodel.ServerStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicalConsultantApp(viewModel: MedicalViewModel = viewModel()) {
    val serverStatus by viewModel.serverStatus.collectAsState()
    val queryState by viewModel.queryState.collectAsState()
    var textFieldValue by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.MedicalServices,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Medical Consultant", fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    ServerStatusDot(serverStatus)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DisclaimerBox()

            Spacer(Modifier.height(24.dp))

            // Input Area
            OutlinedTextField(
                value = textFieldValue,
                onValueChange = { textFieldValue = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Ask a medical question...") },
                label = { Text("Your Query") },
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    if (textFieldValue.isNotEmpty()) {
                        IconButton(onClick = { textFieldValue = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                maxLines = 5
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = { 
                    viewModel.submitQuery(textFieldValue)
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = textFieldValue.isNotBlank() && queryState !is QueryUiState.Loading && serverStatus is ServerStatus.Healthy,
                shape = RoundedCornerShape(12.dp)
            ) {
                if (queryState is QueryUiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Consult AI", fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(24.dp))

            // Results Area
            AnimatedContent(
                targetState = queryState,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "QueryStateContent"
            ) { state ->
                when (state) {
                    is QueryUiState.Idle -> {
                        Text(
                            "Your AI-generated response will appear here.",
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 40.dp)
                        )
                    }
                    is QueryUiState.Loading -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 20.dp)) {
                            CircularProgressIndicator()
                            Spacer(Modifier.height(8.dp))
                            Text("Analyzing medical data...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    is QueryUiState.Success -> {
                        ResultCard(state.response)
                    }
                    is QueryUiState.Error -> {
                        ErrorBox(state.message)
                    }
                }
            }
            
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
fun ServerStatusDot(status: ServerStatus) {
    val color = when (status) {
        is ServerStatus.Checking -> Color.Gray
        is ServerStatus.Healthy -> StatusGreen
        is ServerStatus.Unavailable -> StatusRed
    }
    
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(end = 16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = if (status is ServerStatus.Healthy) "Live" else "Offline",
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}

@Composable
fun DisclaimerBox() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF3E0) 
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                Icons.Default.Warning,
                contentDescription = null,
                tint = Color(0xFFE65100),
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                "DISCLAIMER: This is an AI tool, not a doctor. Do not use for emergencies. Always consult a certified medical professional for diagnosis.",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFE65100),
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
fun ResultCard(response: com.medicalconsultant.api.QueryResponse) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "AI Consultation Result",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(Modifier.height(12.dp))
            
            Text(
                text = response.answer,
                style = MaterialTheme.typography.bodyLarge,
                lineHeight = 24.sp
            )
            
            if (response.sources.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(Modifier.height(12.dp))
                Text(
                    "Sources & References:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    response.sources.forEach { source ->
                        SuggestionChip(
                            onClick = { },
                            label = { 
                                Text(
                                    text = "${source.source ?: "Unknown"} (p. ${source.page ?: "?"})",
                                    fontSize = 10.sp
                                ) 
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ErrorBox(message: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Error, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            Spacer(Modifier.width(12.dp))
            Text(message, color = MaterialTheme.colorScheme.onErrorContainer)
        }
    }
}
