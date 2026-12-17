package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.api.ConnectionTestResult
import com.example.data.repository.QuestionRepository
import com.example.ui.theme.AlgebrainPurpleContainer
import com.example.ui.theme.AlgebrainPurplePrimary
import com.example.ui.theme.StatusAiGenerated
import com.example.ui.theme.StatusAiGeneratedContainer
import com.example.ui.theme.StatusTeacherApproved
import com.example.ui.theme.StatusTeacherApprovedContainer
import kotlinx.coroutines.launch

@Composable
fun ConnectionSettingsScreen(
    repository: QuestionRepository,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isTesting by remember { mutableStateOf(false) }
    var testResult by remember { mutableStateOf<ConnectionTestResult?>(null) }
    var customProxyUrl by remember { mutableStateOf("") }
    var customApiKeyInput by remember { mutableStateOf("") }

    val isKeyConfigured = repository.ollamaClient.isApiKeyConfigured()
    val currentModel = repository.ollamaClient.getEffectiveModel()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            // Hero Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AlgebrainPurpleContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Ollama Cloud Connection",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AlgebrainPurplePrimary
                                )
                            )
                            Text(
                                text = "DeepSeek v4.1 Flash • South African CAPS Engine",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Cloud,
                            contentDescription = "Cloud",
                            tint = AlgebrainPurplePrimary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }

        // Section 1: Active Configuration Status
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ACTIVE AI CONFIGURATION",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = AlgebrainPurplePrimary,
                            letterSpacing = 0.5.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    ConfigRow(label = "AI Provider", value = "Ollama Cloud")
                    ConfigRow(label = "Target Model", value = currentModel)
                    ConfigRow(label = "Direct API Endpoint", value = "https://ollama.com/api/chat")
                    ConfigRow(
                        label = "API Key Status",
                        value = if (isKeyConfigured) "Configured via Secrets Panel" else "Placeholder / Not yet set",
                        isSuccess = isKeyConfigured
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Connection Test Button
                    Button(
                        onClick = {
                            isTesting = true
                            testResult = null
                            scope.launch {
                                val result = repository.ollamaClient.testConnection(
                                    testBaseUrl = customProxyUrl.takeIf { it.isNotBlank() },
                                    testApiKey = customApiKeyInput.takeIf { it.isNotBlank() }
                                )
                                testResult = result
                                isTesting = false
                            }
                        },
                        enabled = !isTesting,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AlgebrainPurplePrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        if (isTesting) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Testing Connection to Ollama...")
                        } else {
                            Icon(Icons.Default.NetworkCheck, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Test Ollama Cloud Connection")
                        }
                    }

                    // Test Results Display
                    testResult?.let { res ->
                        Spacer(modifier = Modifier.height(12.dp))
                        when (res) {
                            is ConnectionTestResult.Success -> {
                                Surface(
                                    color = StatusTeacherApprovedContainer,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = StatusTeacherApproved)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Connected Successfully!",
                                                fontWeight = FontWeight.Bold,
                                                color = StatusTeacherApproved
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Latency: ${res.latencyMs} ms", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                        Text("Model: ${res.model}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                        Text("Server Response: \"${res.responseSnippet}\"", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            is ConnectionTestResult.AuthFailure -> {
                                Surface(
                                    color = StatusAiGeneratedContainer,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Warning, contentDescription = null, tint = StatusAiGenerated)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Authentication Required (401)", fontWeight = FontWeight.Bold, color = StatusAiGenerated)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(res.message, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Follow step-by-step instructions below to set your Ollama API key.", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                            is ConnectionTestResult.NetworkFailure -> {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Error, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(if (res.isTimeout) "Connection Timeout" else "Network Error", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(res.message, fontSize = 12.sp, color = MaterialTheme.colorScheme.onErrorContainer)
                                    }
                                }
                            }
                            is ConnectionTestResult.ModelNotFound -> {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("Model Not Found", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                                        Text(res.message, fontSize = 12.sp, color = MaterialTheme.colorScheme.onErrorContainer)
                                    }
                                }
                            }
                            is ConnectionTestResult.ServerError -> {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("Server Error (${res.statusCode})", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                                        Text(res.message, fontSize = 12.sp, color = MaterialTheme.colorScheme.onErrorContainer)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 2: How to Configure Ollama API Key Securely
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = AlgebrainPurplePrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "WHERE TO CONFIGURE YOUR OLLAMA API KEY",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = AlgebrainPurplePrimary,
                                letterSpacing = 0.5.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    InstructionStep(
                        step = 1,
                        title = "Open the Secrets Panel in Google AI Studio",
                        body = "In the AI Studio interface, open the Secrets panel (found in project settings or environment variables configuration)."
                    )
                    InstructionStep(
                        step = 2,
                        title = "Set Variable: OLLAMA_API_KEY",
                        body = "Add the variable name 'OLLAMA_API_KEY' with your Ollama Cloud API Key. The Secrets Gradle Plugin securely links it to your build."
                    )
                    InstructionStep(
                        step = 3,
                        title = "Local Development via .env",
                        body = "If building locally outside AI Studio, copy .env.example to .env and set: OLLAMA_API_KEY=your_actual_key (Note: .env is gitignored and never committed)."
                    )
                    InstructionStep(
                        step = 4,
                        title = "Zero Key Exposure in Frontend",
                        body = "The API key is accessed strictly through BuildConfig.OLLAMA_API_KEY or the backend proxy. It is never exposed in client HTML or public scripts."
                    )
                }
            }
        }

        // Section 3: Backend Proxy Configuration
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Router, contentDescription = null, tint = AlgebrainPurplePrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "OPTIONAL SECURE BACKEND PROXY",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = AlgebrainPurplePrimary,
                                letterSpacing = 0.5.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "A complete, production-ready serverless backend proxy is bundled in the /backend folder. Deploy it to free-tier hosting (Cloudflare Workers or Vercel) and point this studio app to your proxy URL.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = customProxyUrl,
                        onValueChange = { customProxyUrl = it },
                        label = { Text("Proxy Backend URL") },
                        placeholder = { Text("https://my-algebrain-proxy.workers.dev") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            repository.ollamaClient.updateConfig(
                                baseUrl = customProxyUrl.takeIf { it.isNotBlank() },
                                apiKey = customApiKeyInput.takeIf { it.isNotBlank() },
                                model = null
                            )
                            Toast.makeText(context, "Saved custom endpoint configuration", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AlgebrainPurplePrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Apply Proxy URL")
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ConfigRow(
    label: String,
    value: String,
    isSuccess: Boolean? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = when (isSuccess) {
                true -> StatusTeacherApproved
                false -> StatusAiGenerated
                null -> MaterialTheme.colorScheme.onSurface
            }
        )
    }
}

@Composable
private fun InstructionStep(
    step: Int,
    title: String,
    body: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(AlgebrainPurplePrimary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$step",
                color = MaterialTheme.colorScheme.surface,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = body,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
