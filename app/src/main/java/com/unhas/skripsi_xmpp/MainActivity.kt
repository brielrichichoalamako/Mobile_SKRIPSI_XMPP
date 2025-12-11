package com.unhas.skripsi_xmpp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.gson.Gson
import com.unhas.skripsi_xmpp.ui.theme.SKRIPSI_XMPPTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SKRIPSI_XMPPTheme {
                MainXmppScreen()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        XmppManager.disconnect()
    }
}

@Composable
fun MainXmppScreen() {
    var statusText by remember { mutableStateOf("Status: belum connect") }
    var summaryText by remember { mutableStateOf("Belum ada data") }
    var lastPayload by remember { mutableStateOf<Esp32Payload?>(null) }

    val scope = rememberCoroutineScope()
    val gson = remember { Gson() }
    val scrollState = rememberScrollState()

    // Pasang listener pesan sekali saat composable aktif
    LaunchedEffect(Unit) {
        XmppManager.onMessageReceivedListener = { from, body ->
            scope.launch {
                try {
                    val payload = gson.fromJson(body, Esp32Payload::class.java)
                    lastPayload = payload

                    val validMlx = payload.mlx.filter { it.v == 1 }
                    val validMax = payload.max.filter { it.v == 1 }

                    val avgTo   = validMlx.map { it.To }.average()
                    val avgHr   = validMax.map { it.HR }.average()
                    val avgSpO2 = validMax.map { it.SpO2 }.average()

                    summaryText = buildString {
                        appendLine("From: $from")
                        appendLine("Sumber: ${payload.src}")
                        appendLine("Total sampel MLX  : ${payload.mlxCount}")
                        appendLine("Total sampel MAX  : ${payload.maxCount}")
                        appendLine()
                        appendLine("=== Ringkasan ===")
                        appendLine("Suhu objek (To) rata-rata : ${"%.1f".format(avgTo)} °C")
                        appendLine("Denyut jantung rata-rata  : ${"%.1f".format(avgHr)} bpm")
                        appendLine("SpO₂ rata-rata            : ${"%.1f".format(avgSpO2)} %")
                    }
                } catch (e: Exception) {
                    lastPayload = null
                    summaryText = "From: $from\n\n[Gagal parse JSON: ${e.message}]\n\n$body"
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {
            // Tombol connect
            Button(
                onClick = {
                    scope.launch {
                        statusText = "Status: connecting..."
                    }
                    XmppManager.connectAndLogin { _, message ->
                        scope.launch {
                            statusText = "Status: $message"
                        }
                    }
                }
            ) {
                Text(text = "Connect ke XMPP")
            }

            Spacer(Modifier.height(8.dp))
            Text(text = statusText)

            Spacer(Modifier.height(16.dp))
            Text(text = summaryText)

            // -------- Tabel MLX & MAX --------
            lastPayload?.let { payload ->
                Spacer(Modifier.height(16.dp))

                // Tabel MLX
                Text(
                    text = "Tabel MLX (Ta / To)",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )

                // Header MLX
                Row(Modifier.padding(vertical = 2.dp)) {
                    Text("No", Modifier.weight(0.5f))
                    Text("Ta (°C)", Modifier.weight(1f))
                    Text("To (°C)", Modifier.weight(1f))
                }

                payload.mlx.filter { it.v == 1 }.forEach { row ->
                    Row(Modifier.padding(vertical = 2.dp)) {
                        Text((row.i + 1).toString(), Modifier.weight(0.5f))
                        Text(String.format("%.1f", row.Ta), Modifier.weight(1f))
                        Text(String.format("%.1f", row.To), Modifier.weight(1f))
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Tabel MAX
                Text(
                    text = "Tabel MAX (HR / SpO₂)",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )

                // Header MAX
                Row(Modifier.padding(vertical = 2.dp)) {
                    Text("No", Modifier.weight(0.5f))
                    Text("HR (bpm)", Modifier.weight(1f))
                    Text("SpO₂ (%)", Modifier.weight(1f))
                }

                payload.max.filter { it.v == 1 }.forEach { row ->
                    Row(Modifier.padding(vertical = 2.dp)) {
                        Text((row.i + 1).toString(), Modifier.weight(0.5f))
                        Text(String.format("%.1f", row.HR), Modifier.weight(1f))
                        Text(String.format("%.1f", row.SpO2), Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainXmppScreenPreview() {
    SKRIPSI_XMPPTheme {
        MainXmppScreen()
    }
}
