package com.example.hybriddemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Dashboard()
                }
            }
        }
    }
}

private data class ModuleCard(
    val title: String,
    val description: String,
    val dependencies: List<String>,
)

@Composable
private fun Dashboard() {
    val modules = listOf(
        ModuleCard(
            "Native Android",
            "Compose dashboard with networking, Room, WorkManager, image loading, Hilt, and serialization dependencies.",
            listOf("Retrofit", "OkHttp", "Room", "WorkManager", "Coil", "Hilt"),
        ),
        ModuleCard(
            "Flutter Feature",
            "Embedded module source with charts, HTTP, cache, SQLite, shared preferences, and URL launching dependencies.",
            listOf("dio", "fl_chart", "sqflite", "riverpod", "cached_network_image"),
        ),
        ModuleCard(
            "React Native Feature",
            "React Native source with navigation, HTTP, async storage, SVG, Lottie, MMKV, and device info dependencies.",
            listOf("axios", "react-navigation", "async-storage", "react-native-svg", "lottie"),
        ),
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9F8))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                "Hybrid CRA Demo",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "A mixed Android, Flutter, and React Native app designed as a CRA SBOM scanner fixture.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF42545A),
            )
            Spacer(Modifier.height(8.dp))
        }

        items(modules) { module ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(module.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text(module.description, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        module.dependencies.take(3).forEach {
                            AssistChip(onClick = {}, label = { Text(it) })
                        }
                    }
                }
            }
        }
    }
}
