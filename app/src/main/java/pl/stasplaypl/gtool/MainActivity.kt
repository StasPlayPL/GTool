package pl.stasplaypl.gtool

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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

@Composable
fun GToolApp() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Background)
                .padding(20.dp)
        ) {
            Text(
                text = "GTool",
                color = Color.White,
                fontSize = 32.sp
            )

            Text(
                text = "NFC & Computer Service AI",
                color = Color.LightGray,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(30.dp))

            FeatureCard(
                title = "NFC TOOLS",
                description = "Odczyt i zapis tagów NFC"
            )

            Spacer(modifier = Modifier.height(14.dp))

            FeatureCard(
                title = "COMPUTER SERVICE AI",
                description = "Diagnostyka komputerów z pomocą AI"
            )

            Spacer(modifier = Modifier.height(14.dp))

            FeatureCard(
                title = "USTAWIENIA",
                description = "Konfiguracja aplikacji i połączenia"
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "GTool • Version 1.0",
                color = Color.Gray,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
fun FeatureCard(title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(title, color = Accent, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(description, color = Color.White, fontSize = 14.sp)
        }
    }
}
