package com.phonetostreamdeck

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private data class PadAction(val title: String, val id: String)

private val actions = listOf(
    PadAction("Notepad", "notepad"), PadAction("Calculator", "calculator"),
    PadAction("Explorer", "explorer"), PadAction("Browser", "browser"),
    PadAction("Paint", "paint"), PadAction("Settings", "settings"),
    PadAction("Notepad 2", "notepad"), PadAction("Calculator 2", "calculator"),
    PadAction("Explorer 2", "explorer"), PadAction("Browser 2", "browser"),
    PadAction("Paint 2", "paint"), PadAction("Settings 2", "settings")
)

class MainActivity : ComponentActivity() {
    private val client = OkHttpClient.Builder().pingInterval(20, TimeUnit.SECONDS).build()
    private var socket: WebSocket? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var host by remember { mutableStateOf("192.168.1.100") }
            var status by remember { mutableStateOf("Not connected") }
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("PhoneToStreamDeck", style = MaterialTheme.typography.headlineSmall)
                        OutlinedTextField(
                            value = host, onValueChange = { host = it },
                            label = { Text("Windows PC IP address") },
                            modifier = Modifier.fillMaxWidth(), singleLine = true
                        )
                        Button(onClick = {
                            socket?.close(1000, "Reconnect")
                            val request = Request.Builder().url("ws://${host.trim()}:8765/").build()
                            socket = client.newWebSocket(request, object : WebSocketListener() {
                                override fun onOpen(webSocket: WebSocket, response: okhttp3.Response) {
                                    runOnUiThread { status = "Connected to ${host.trim()}" }
                                }
                                override fun onFailure(webSocket: WebSocket, t: Throwable, response: okhttp3.Response?) {
                                    runOnUiThread { status = "Connection failed: ${t.message}" }
                                }
                                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                                    runOnUiThread { status = "Disconnected" }
                                }
                            })
                        }) { Text("Connect") }
                        Text(status, style = MaterialTheme.typography.bodyMedium)
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(2.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(actions) { action ->
                                Button(
                                    onClick = {
                                        val payload = JSONObject()
                                            .put("type", "press")
                                            .put("actionId", action.id)
                                            .toString()
                                        if (socket?.send(payload) != true) status = "Connect to your PC first"
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text(action.title) }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        socket?.close(1000, "App closed")
        client.dispatcher.executorService.shutdown()
        super.onDestroy()
    }
}
