package com.webrecipebook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.webrecipebook.ui.theme.WebRecipeBookTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WebRecipeBookTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    RequestBuilderScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun RequestBuilderScreen(modifier: Modifier = Modifier) {
    var selectedMethod by remember { mutableStateOf("GET") }
    var urlText by remember { mutableStateOf("https://jsonplaceholder.typicode.com/posts") }
    var requestBodyText by remember { mutableStateOf("{\n  \"title\": \"foo\",\n  \"body\": \"bar\",\n  \"userId\": 1\n}") }
    var responseText by remember { mutableStateOf("Response payload will appear here...") }
    var isLoading by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val httpMethods = listOf("GET", "POST", "PUT", "DELETE")

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Web API Recipe Book",
            style = MaterialTheme.typography.headlineMedium
        )

        // 1. Method Selector
        Text(
            text = "HTTP Method",
            style = MaterialTheme.typography.titleMedium
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            httpMethods.forEach { method ->
                FilterChip(
                    selected = selectedMethod == method,
                    onClick = {
                        selectedMethod = method
                        // Update default URL depending on operation
                        urlText = if (method == "GET") "https://jsonplaceholder.typicode.com/posts/1"
                        else "https://jsonplaceholder.typicode.com/posts"
                    },
                    label = { Text(method) }
                )
            }
        }

        // 2. URL Input
        OutlinedTextField(
            value = urlText,
            onValueChange = { urlText = it },
            label = { Text("Request URL") },
            placeholder = { Text("https://api.example.com/data") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // 3. Request Body (Visible for POST and PUT)
        if (selectedMethod == "POST" || selectedMethod == "PUT") {
            Text(
                text = "Request Body (JSON)",
                style = MaterialTheme.typography.titleMedium
            )
            OutlinedTextField(
                value = requestBodyText,
                onValueChange = { requestBodyText = it },
                label = { Text("JSON Payload") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            )
        }

        // 4. Send Request Button
        Button(
            enabled = !isLoading,
            onClick = {
                isLoading = true
                responseText = "Sending request..."
                coroutineScope.launch {
                    val result = ApiClient.executeRequest(
                        methodStr = selectedMethod,
                        urlStr = urlText,
                        requestBody = requestBodyText
                    )
                    responseText = result
                    isLoading = false
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isLoading) "Sending..." else "Send Request")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 5. Response Display
        Text(
            text = "Response Output",
            style = MaterialTheme.typography.titleMedium
        )
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Text(
                text = responseText,
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            )
        }
    }
}