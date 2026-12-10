
package pl.stasplaypl.gtool

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GToolApp()
        }
    }
}

private val Background = Color(0xFF101116)
private val Panel = Color(0xFF1C1E27)
private val Accent = Color(0xFF7777FF)
private val executor = Executors.newSingleThreadExecutor()
private val mainHandler = Handler(Looper.getMainLooper())

data class ChatMessage(
    val role: String,
    val content: String
)

@Composable
fun GToolApp() {
    var host by remember { mutableStateOf("192.168.1.100") }
    var port by remember { mutableStateOf("1234") }
    var model by remember { mutableStateOf("") }

    var message by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Niepołączono") }
    var busy by remember { mutableStateOf(false) }

    val messages = remember { mutableStateListOf<ChatMessage>() }
    val scrollState = rememberScrollState()

    LaunchedEffect(messages.size) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Background)
                .verticalScroll(scrollState)
                .padding(18.dp)
        ) {
            Text(
                "GTool",
                color = Color.White,
                fontSize = 30.sp
            )

            Text(
                "COMPUTER SERVICE AI",
                color = Accent,
                fontSize = 16.sp
            )

            Spacer(Modifier.height(20.dp))

            Text(
                "POŁĄCZENIE Z LM STUDIO",
                color = Color.White,
                fontSize = 17.sp
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = host,
                onValueChange = { host = it },
                label = { Text("Adres IP komputera") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = port,
                onValueChange = { port = it },
                label = { Text("Port LM Studio") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = model,
                onValueChange = { model = it },
                label = { Text("Model AI") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {
                    if (busy) return@Button

                    busy = true
                    status = "Łączenie..."

                    executor.execute {
                        try {
                            val models = getModels(host, port)
                            val firstModel = models.firstOrNull()

                            mainHandler.post {
                                if (firstModel != null) {
                                    if (model.isBlank()) {
                                        model = firstModel
                                    }
                                    status = "Połączono! Dostępne modele: ${models.size}"
                                } else {
                                    status = "Połączenie działa, ale brak modeli."
                                }
                                busy = false
                            }
                        } catch (e: Exception) {
                            mainHandler.post {
                                status = "Błąd: ${e.message ?: "brak połączenia"}"
                                busy = false
                            }
                        }
                    }
                },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("SPRAWDŹ POŁĄCZENIE")
            }

            Text(
                text = status,
                color = if (status.startsWith("Połączono")) {
                    Color(0xFF70D99A)
                } else {
                    Color.LightGray
                },
                fontSize = 13.sp
            )

            Spacer(Modifier.height(25.dp))

            Text(
                "DIAGNOSTYKA KOMPUTEROWA AI",
                color = Color.White,
                fontSize = 17.sp
            )

            Spacer(Modifier.height(10.dp))

            messages.forEach { chat ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Panel
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(
                            if (chat.role == "user") "TY" else "GTOOL AI",
                            color = Accent,
                            fontSize = 12.sp
                        )

                        Spacer(Modifier.height(5.dp))

                        Text(
                            chat.content,
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                label = {
                    Text("Opisz problem z komputerem...")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 100.dp),
                enabled = !busy
            )

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = {
                    val question = message.trim()

                    if (question.isEmpty() || busy) {
                        return@Button
                    }

                    if (model.isBlank()) {
                        status = "Najpierw połącz się z LM Studio."
                        return@Button
                    }

                    messages.add(ChatMessage("user", question))
                    message = ""
                    busy = true
                    status = "AI analizuje problem..."

                    val history = messages.toList()

                    executor.execute {
                        try {
                            val answer = sendMessage(
                                host,
                                port,
                                model,
                                history
                            )

                            mainHandler.post {
                                messages.add(
                                    ChatMessage("assistant", answer)
                                )
                                status = "Gotowe"
                                busy = false
                            }
                        } catch (e: Exception) {
                            mainHandler.post {
                                status = "Błąd AI: ${e.message ?: "nieznany błąd"}"
                                busy = false
                            }
                        }
                    }
                },
                enabled = !busy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (busy) "PROSZĘ CZEKAĆ..." else "WYŚLIJ DO AI")
            }

            Spacer(Modifier.height(15.dp))

            OutlinedButton(
                onClick = {
                    messages.clear()
                    status = "Rozmowa wyczyszczona"
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("WYCZYŚĆ ROZMOWĘ")
            }

            Spacer(Modifier.height(25.dp))

            Text(
                "GTool • Computer Service AI • 1.0",
                color = Color.Gray,
                fontSize = 12.sp
            )
        }
    }
}

private fun getModels(host: String, port: String): List<String> {
    val url = URL("http://${host.trim()}:${port.trim()}/v1/models")

    val connection = url.openConnection() as HttpURLConnection

    try {
        connection.requestMethod = "GET"
        connection.connectTimeout = 10000
        connection.readTimeout = 15000

        val response = connection.inputStream
            .bufferedReader()
            .use { it.readText() }

        val data = JSONObject(response).getJSONArray("data")

        return (0 until data.length()).map {
            data.getJSONObject(it).getString("id")
        }
    } finally {
        connection.disconnect()
    }
}

private fun sendMessage(
    host: String,
    port: String,
    model: String,
    history: List<ChatMessage>
): String {
    val url = URL(
        "http://${host.trim()}:${port.trim()}/v1/chat/completions"
    )

    val connection = url.openConnection() as HttpURLConnection

    try {
        connection.requestMethod = "POST"
        connection.connectTimeout = 15000
        connection.readTimeout = 120000
        connection.doOutput = true
        connection.setRequestProperty(
            "Content-Type",
            "application/json"
        )

        val apiMessages = JSONArray()

        apiMessages.put(
            JSONObject()
                .put("role", "system")
                .put(
                    "content",
                    """
                    Jesteś GTool Computer Service AI.
                    Odpowiadasz po polsku.
                    Pomagasz diagnozować problemy komputerowe.

                    Dla każdego problemu podaj:
                    1. Problem
                    2. Możliwa przyczyna
                    3. Poziom pewności
                    4. Instrukcje krok po kroku
                    5. Potrzebne narzędzia
                    6. Ostrzeżenia dotyczące bezpieczeństwa
                    7. Alternatywne rozwiązania

                    Nie udawaj, że wykonałeś naprawę.
                    Nie zalecaj otwierania zasilacza komputerowego.
                    Przy pracach wewnątrz komputera zalecaj
                    odłączenie zasilania i ostrożność.
                    Jeśli brakuje informacji, zadawaj pytania.
                    """
                )
        )

        history.forEach {
            apiMessages.put(
                JSONObject()
                    .put("role", it.role)
                    .put("content", it.content)
            )
        }

        val body = JSONObject()
            .put("model", model)
            .put("messages", apiMessages)
            .put("temperature", 0.4)

        connection.outputStream.use {
            it.write(body.toString().toByteArray(Charsets.UTF_8))
        }

        val responseCode = connection.responseCode

        val stream = if (responseCode in 200..299) {
            connection.inputStream
        } else {
            connection.errorStream
        }

        val response = stream.bufferedReader()
            .use { it.readText() }

        if (responseCode !in 200..299) {
            throw Exception("HTTP $responseCode: $response")
        }

        return JSONObject(response)
            .getJSONArray("choices")
            .getJSONObject(0)
            .getJSONObject("message")
            .getString("content")

    } finally {
        connection.disconnect()
    }
}
