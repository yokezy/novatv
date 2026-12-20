package app.nova.tv.mobile

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import java.net.InetAddress

private val Night = Color(0xFF080A10)
private val Panel = Color(0xFF141A27)
private val Muted = Color(0xFF9BA7BC)
private val Glow = Color(0xFF9CB2FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NovaMobileScreen(this) }
    }
}

private data class FoundEndpoint(val name: String, val host: String, val port: Int, val type: String)

@Composable
private fun NovaMobileScreen(context: Context) {
    var scanning by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Телевизоры в локальной сети пока не искали.") }
    val endpoints = remember { mutableStateListOf<FoundEndpoint>() }
    val scanner = remember { AdbServiceScanner(context) }

    DisposableEffect(Unit) { onDispose { scanner.stop() } }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Night, surface = Panel, primary = Glow,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF19223A), Night)))) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("NOVA", fontSize = 17.sp, fontWeight = FontWeight.Black, letterSpacing = 5.sp)
                        Spacer(Modifier.weight(1f))
                        Text("DEVICE CONTROL  /  02", color = Muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
                    }
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Техника.\nПод контролем.", fontSize = 39.sp, lineHeight = 43.sp, fontWeight = FontWeight.SemiBold)
                        Text("Обнаружение и диагностика устройств Android TV в вашей сети.", color = Muted, fontSize = 14.sp)
                    }
                }
                item {
                    Column(
                        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(24.dp))
                            .border(1.dp, Color(0xFF293248), RoundedCornerShape(24.dp)).padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(8.dp).background(if (scanning) Glow else Color(0xFF59657C), CircleShape))
                            Spacer(Modifier.width(9.dp))
                            Text(if (scanning) "ПОИСК УСТРОЙСТВ" else "СЕТЬ И УСТРОЙСТВА", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                        }
                        Text(if (endpoints.isEmpty()) "Найдем телевизор рядом." else "Найдено служб: ${endpoints.size}", fontSize = 22.sp, fontWeight = FontWeight.Medium)
                        Text(message, color = Muted, fontSize = 13.sp)
                        Button(
                            onClick = {
                                endpoints.clear()
                                scanning = true
                                message = "Ищем опубликованные ADB-службы в локальной сети. Это не сканирование диапазона IP."
                                scanner.start(
                                    onFound = { endpoint -> if (endpoints.none { it.host == endpoint.host && it.port == endpoint.port }) endpoints.add(endpoint) },
                                    onFinished = { scanning = false; if (endpoints.isEmpty()) message = "Службы ADB не обнаружены. Проверьте, что телевизор и телефон подключены к одной сети, а отладка включена." }
                                )
                            },
                            enabled = !scanning,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Glow, contentColor = Night)
                        ) { Text(if (scanning) "Поиск..." else "Найти телевизор") }
                        OutlinedButton(onClick = { scanner.stop(); scanning = false; message = "Поиск остановлен." }, enabled = scanning, modifier = Modifier.fillMaxWidth()) { Text("Остановить поиск") }
                    }
                }
                if (endpoints.isNotEmpty()) {
                    item { Text("ОБНАРУЖЕННЫЕ СЛУЖБЫ", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp) }
                    items(endpoints) { endpoint ->
                        Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(16.dp)) {
                            Text(endpoint.name, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                            Text("${endpoint.host}:${endpoint.port}", color = Glow, fontSize = 13.sp)
                            Text(endpoint.type, color = Muted, fontSize = 11.sp)
                            Text("Служба обнаружена. Для управления потребуется отдельное ADB-сопряжение с подтверждением на телевизоре.", color = Muted, fontSize = 12.sp)
                        }
                    }
                }
                item {
                    Column(Modifier.fillMaxWidth().background(Color(0xFF101521), RoundedCornerShape(20.dp)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("БЕЗОПАСНОСТЬ", color = Glow, fontSize = 10.sp, letterSpacing = 2.sp)
                        Text("Сначала анализ — затем действия.", fontSize = 18.sp, fontWeight = FontWeight.Medium)
                        Text("NOVA пока не меняет системные приложения и не выполняет очистку удалённо. На этом этапе доступно безопасное обнаружение ADB-служб.", color = Muted, fontSize = 12.sp)
                    }
                }
                item { Text("NOVA TV  ·  FOUNDATION BUILD", color = Color(0xFF64718A), fontSize = 9.sp, letterSpacing = 2.sp) }
            }
        }
    }
}

private class AdbServiceScanner(context: Context) {
    private val manager = context.getSystemService(Context.NSD_SERVICE) as NsdManager
    private val listeners = mutableListOf<NsdManager.DiscoveryListener>()
    private val serviceTypes = listOf("_adb-tls-connect._tcp.", "_adb._tcp.")
    private var stopped = false

    fun start(onFound: (FoundEndpoint) -> Unit, onFinished: () -> Unit) {
        stop()
        stopped = false
        var active = serviceTypes.size
        serviceTypes.forEach { serviceType ->
            val listener = object : NsdManager.DiscoveryListener {
                override fun onDiscoveryStarted(type: String) = Unit
                override fun onServiceFound(service: NsdServiceInfo) {
                    if (service.serviceType != serviceType) return
                    try {
                        @Suppress("DEPRECATION")
                        manager.resolveService(service, object : NsdManager.ResolveListener {
                            override fun onResolveFailed(info: NsdServiceInfo, errorCode: Int) = Unit
                            override fun onServiceResolved(info: NsdServiceInfo) {
                                val host: InetAddress? = info.host
                                if (host != null && !stopped) onFound(FoundEndpoint(info.serviceName ?: "Android TV", host.hostAddress ?: return, info.port, serviceType))
                            }
                        })
                    } catch (_: IllegalArgumentException) { }
                }
                override fun onServiceLost(service: NsdServiceInfo) = Unit
                override fun onDiscoveryStopped(type: String) { active--; if (active <= 0) onFinished() }
                override fun onStartDiscoveryFailed(type: String, errorCode: Int) { try { manager.stopServiceDiscovery(this) } catch (_: Exception) { }; active--; if (active <= 0) onFinished() }
                override fun onStopDiscoveryFailed(type: String, errorCode: Int) { try { manager.stopServiceDiscovery(this) } catch (_: Exception) { } }
            }
            listeners += listener
            try { manager.discoverServices(serviceType, NsdManager.PROTOCOL_DNS_SD, listener) }
            catch (_: Exception) { active--; if (active <= 0) onFinished() }
        }
    }

    fun stop() {
        stopped = true
        listeners.toList().forEach { try { manager.stopServiceDiscovery(it) } catch (_: Exception) { } }
        listeners.clear()
    }
}
