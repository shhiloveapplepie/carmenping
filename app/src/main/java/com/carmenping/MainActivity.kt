package com.carmenping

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.carmenping.nativecore.NativeBridge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Keep the UI available even when the optional native library cannot be loaded.
        val coreStatus = runCatching { NativeBridge.nativeCoreVersion() }
            .getOrElse { "Rust core unavailable: ${it.javaClass.simpleName}" }

        setContent { CarmenpingApp(coreStatus) }
    }
}

@Composable
private fun CarmenpingApp(coreStatus: String) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Color(0xFF090D12),
            surface = Color(0xFF141C25),
            primary = Color(0xFF8FC7D8)
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Carmenping", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "BETA",
                        color = Color(0xFF8FC7D8),
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Text(
                    "YOUR NEXT STORY STARTS HERE",
                    color = Color(0xFF9AAAB8),
                    style = MaterialTheme.typography.labelMedium
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF17232D), RoundedCornerShape(24.dp))
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Discover something good.",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        "Movies and series, brought together in one place.",
                        color = Color(0xFFB6C2CC)
                    )
                    Text(
                        "The catalog is not connected yet. Search and playback will appear here after their integrations are implemented.",
                        color = Color(0xFF9AAAB8),
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Text(
                    "SOURCE ENGINE",
                    color = Color(0xFF8FC7D8),
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    coreStatus,
                    color = Color(0xFFB6C2CC),
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text("Coming next", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Movie catalog • Search • Details • Provider resolver • Player",
                    color = Color(0xFF9AAAB8),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
