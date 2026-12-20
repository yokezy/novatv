package app.nova.tv.television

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NovaTvHome() }
    }
}

@Composable
private fun NovaTvHome() {
    val ink = Color(0xFF080A10)
    MaterialTheme(colorScheme = darkColorScheme(background = ink, primary = Color(0xFF91A9FF))) {
        Row(
            Modifier.fillMaxSize()
                .background(Brush.linearGradient(listOf(Color(0xFF202945), ink, Color(0xFF090B12))))
                .padding(horizontal = 64.dp, vertical = 48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(22.dp)) {
                Text("N O V A   /   T V", color = Color(0xFFADB9D5), fontSize = 14.sp)
                Text("Твой экран.\nПод твоим контролем.", fontSize = 48.sp, lineHeight = 54.sp, fontWeight = FontWeight.SemiBold)
                Text("Диагностика, состояние системы и полезные инструменты в одном месте.", color = Color(0xFFABB4C8), fontSize = 18.sp)
                Button(onClick = { }, enabled = false) { Text("Подключение появится позже") }
            }
            Card(
                modifier = Modifier.width(300.dp).height(230.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF171F32))
            ) {
                Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    Text("СОСТОЯНИЕ СИСТЕМЫ", color = Color(0xFF8E9BB6), fontSize = 11.sp, letterSpacing = 2.sp)
                    Text("Ожидание\nподключения", fontSize = 27.sp, fontWeight = FontWeight.Medium)
                    Text("NOVA TV  /  001", color = Color(0xFF8E9BB6), fontSize = 11.sp)
                }
            }
        }
    }
}
