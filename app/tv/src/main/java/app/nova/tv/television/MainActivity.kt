package app.nova.tv.television

import android.app.Activity
import android.os.Bundle
import android.os.Build
import android.os.StatFs
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

private val Ink = Color(0xFF080A10)
private val Steel = Color(0xFF171E2D)
private val Accent = Color(0xFF9CB2FF)
private val Subtle = Color(0xFF9BA7BC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TelevisionDashboard(this) }
    }
}

private data class TvFacts(val brand: String, val model: String, val android: String, val api: Int, val packages: Int, val total: Long, val free: Long)

private fun collectFacts(context: Context): TvFacts {
    val stat = StatFs(File(context.filesDir.absolutePath).absolutePath)
    @Suppress("DEPRECATION")
    val count = context.packageManager.getInstalledPackages(PackageManager.GET_META_DATA).size
    return TvFacts(
        Build.MANUFACTURER.orEmpty().replaceFirstChar { it.uppercase() },
        Build.MODEL.orEmpty(),
        Build.VERSION.RELEASE.orEmpty(),
        Build.VERSION.SDK_INT,
        count,
        stat.totalBytes,
        stat.availableBytes
    )
}

private fun formatBytes(value: Long): String {
    val gb = value / (1024.0 * 1024.0 * 1024.0)
    return String.format(java.util.Locale.US, "%.1f ГБ", gb)
}

@Composable
private fun TelevisionDashboard(context: Context) {
    val facts = remember { collectFacts(context) }
    var selected by remember { mutableIntStateOf(0) }
    val sections = listOf("Обзор", "Диагностика", "Приложения", "О NOVA")
    MaterialTheme(colorScheme = darkColorScheme(background = Ink, surface = Steel, primary = Accent)) {
        Row(
            Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF202945), Ink, Color(0xFF090B12))))
                .padding(start = 54.dp, end = 54.dp, top = 36.dp, bottom = 36.dp),
            horizontalArrangement = Arrangement.spacedBy(34.dp)
        ) {
            Column(Modifier.width(220.dp).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("N O V A", color = Accent, fontSize = 18.sp, fontWeight = FontWeight.Black, letterSpacing = 5.sp)
                Text("TELEVISION OS", color = Subtle, fontSize = 10.sp, letterSpacing = 2.sp)
                Spacer(Modifier.height(20.dp))
                sections.forEachIndexed { index, item ->
                    Surface(
                        onClick = { selected = index },
                        modifier = Modifier.fillMaxWidth().focusable(),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected == index) Color(0xFF293653) else Color.Transparent
                    ) {
                        Text(item, modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp), color = if (selected == index) Color.White else Subtle, fontSize = 16.sp)
                    }
                }
                Spacer(Modifier.weight(1f))
                Text("VERSION 0.2.0", color = Color(0xFF657087), fontSize = 10.sp)
            }
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Text("СИСТЕМА / ${facts.model.uppercase()}", color = Subtle, fontSize = 10.sp, letterSpacing = 2.sp)
                when (selected) {
                    0 -> {
                        Text("Ваш экран.\nВаши правила.", fontSize = 44.sp, lineHeight = 48.sp, fontWeight = FontWeight.SemiBold)
                        Text("Центр состояния и обслуживания телевизора.", color = Subtle, fontSize = 17.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            MetricCard("УСТРОЙСТВО", facts.brand, facts.model, Modifier.weight(1f))
                            MetricCard("ANDROID", facts.android, "API ${facts.api}", Modifier.weight(1f))
                            MetricCard("ПРИЛОЖЕНИЯ", facts.packages.toString(), "Установлено в системе", Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            MetricCard("ХРАНИЛИЩЕ", formatBytes(facts.free), "Свободно в разделе данных", Modifier.weight(1f))
                            MetricCard("ОБЪЁМ РАЗДЕЛА", formatBytes(facts.total), "Раздел данных приложения", Modifier.weight(1f))
                        }
                    }
                    1 -> {
                        Text("Диагностика", fontSize = 42.sp, fontWeight = FontWeight.SemiBold)
                        Text("Собраны только сведения, доступные обычному приложению без системных привилегий.", color = Subtle, fontSize = 16.sp)
                        MetricCard("РЕЗУЛЬТАТ", "Базовая проверка завершена", "Модель, версия Android, число пакетов и доступное хранилище прочитаны.", Modifier.fillMaxWidth())
                        Text("NOVA не очищает кэш других приложений и не отключает системные пакеты без отдельного подтверждённого ADB-канала.", color = Subtle, fontSize = 14.sp)
                    }
                    2 -> {
                        Text("Приложения", fontSize = 42.sp, fontWeight = FontWeight.SemiBold)
                        Text("В системе обнаружено ${facts.packages} пакетов. Управление и безопасная классификация появятся после реализации мобильного ADB-сопряжения.", color = Subtle, fontSize = 16.sp)
                        MetricCard("ЗАЩИТА", "Системные пакеты не затрагиваются", "На этом этапе доступен только подсчёт установленных пакетов.", Modifier.fillMaxWidth())
                    }
                    else -> {
                        Text("NOVA TV", fontSize = 46.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                        Text("Независимый инструмент диагностики и обслуживания Android TV / Google TV.", color = Subtle, fontSize = 18.sp)
                        Text("Эта версия собирает базовые локальные сведения. Приложение не получает системные права автоматически и не обещает функций, которые Android не разрешает обычным приложениям.", color = Subtle, fontSize = 14.sp)
                    }
                }
                Spacer(Modifier.weight(1f))
                Text("NOVA TV  /  SYSTEM STATUS", color = Color(0xFF657087), fontSize = 10.sp, letterSpacing = 2.sp)
            }
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, detail: String, modifier: Modifier = Modifier) {
    Column(modifier.background(Steel, RoundedCornerShape(20.dp)).border(1.dp, Color(0xFF2A3449), RoundedCornerShape(20.dp)).padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(label, color = Subtle, fontSize = 9.sp, letterSpacing = 2.sp)
        Text(value, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
        Text(detail, color = Subtle, fontSize = 12.sp)
    }
}
