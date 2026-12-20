package app.nova.tv.mobile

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
        setContent { NovaMobileHome() }
    }
}

@Composable
private fun NovaMobileHome() {
    val background = Color(0xFF080A10)
    MaterialTheme(colorScheme = darkColorScheme(
        background = background,
        surface = Color(0xFF141925),
        primary = Color(0xFF8DA8FF)
    )) {
        Column(
            modifier = Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF171D31), background)))
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("NOVA", fontSize = 17.sp, fontWeight = FontWeight.Black, letterSpacing = 4.sp)
                Spacer(Modifier.weight(1f))
                Text("SYSTEM / 001", color = Color(0xFF8C96AA), fontSize = 10.sp, letterSpacing = 2.sp)
            }
            Spacer(Modifier.height(20.dp))
            Text("Технологии\nпод контролем.", fontSize = 42.sp, lineHeight = 46.sp, fontWeight = FontWeight.SemiBold)
            Text("Единое пространство для диагностики и обслуживания телевизора.", color = Color(0xFF9AA4B8), fontSize = 14.sp)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF171E2D))
            ) {
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("ВАШЕ УСТРОЙСТВО", color = Color(0xFF8C96AA), fontSize = 10.sp, letterSpacing = 2.sp)
                    Text("Телевизор не подключён", fontSize = 21.sp, fontWeight = FontWeight.Medium)
                    Text("Подключите Android TV или Google TV, чтобы начать диагностику.", color = Color(0xFF9AA4B8), fontSize = 13.sp)
                    Button(onClick = { }, enabled = false) { Text("Скоро: поиск устройств") }
                }
            }
            Spacer(Modifier.weight(1f))
            Text("NOVA TV  ·  EARLY ACCESS", color = Color(0xFF657087), fontSize = 10.sp, letterSpacing = 2.sp)
        }
    }
}
