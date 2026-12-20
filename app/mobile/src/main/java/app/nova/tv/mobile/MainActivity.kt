package app.nova.tv.mobile

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.net.InetAddress

private val Night = Color(0xFF09090B)
private val Panel = Color(0xFF171719)
private val Muted = Color(0xFF98989F)
private val Glow = Color(0xFFF2F2F4)
private val PanelBorder = Color(0xFF343438)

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
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Телевизоры в локальной сети пока не искали.") }
    var pairingCode by remember { mutableStateOf("") }
    var identityAvailable by remember { mutableStateOf(WirelessAdbSession.restoreIdentity(context)) }
    var packageInventory by remember { mutableStateOf<List<RemotePackageInfo>>(emptyList()) }
    var selectedSection by remember { mutableIntStateOf(0) }
    val endpoints = remember { mutableStateListOf<FoundEndpoint>() }
    val scanner = remember { AdbServiceScanner(context) }
    val scope = rememberCoroutineScope()

    DisposableEffect(Unit) { onDispose { scanner.stop() } }
    BackHandler(enabled = selectedSection != 0) { selectedSection = 0 }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Night, surface = Panel, primary = Glow, onPrimary = Night,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Box(Modifier.fillMaxSize().background(Night)) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("NOVA", fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                                Text("HOME", color = Muted, fontSize = 8.sp, letterSpacing = 3.sp)
                            }
                            Spacer(Modifier.weight(1f))
                            Text("DEVICE CONTROL", color = Muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            listOf("Главная", "Приложения", "Профили", "Настройки").forEachIndexed { index, label ->
                                MobileNavigationItem(label, selectedSection == index, Modifier.weight(1f)) { selectedSection = index }
                            }
                        }
                    }
                }
                if (selectedSection == 0) item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Всё\nна своих местах.", fontSize = 39.sp, lineHeight = 43.sp, fontWeight = FontWeight.Medium, letterSpacing = (-1.2).sp)
                        Text("Подключение телевизора и управление устройствами в едином пространстве NOVA.", color = Muted, fontSize = 14.sp)
                    }
                }
                if (selectedSection == 0) item {
                    Column(
                        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(12.dp))
                            .border(1.dp, PanelBorder, RoundedCornerShape(12.dp)).padding(20.dp),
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
                                message = "Ищем службы сопряжения и защищённого ADB-подключения в локальной сети."
                                scanner.start(
                                    onFound = { endpoint -> if (endpoints.none { it.host == endpoint.host && it.port == endpoint.port }) endpoints.add(endpoint) },
                                    onFinished = { scanning = false; if (endpoints.isEmpty()) message = "Службы ADB не обнаружены. Проверьте беспроводную отладку и одну сеть для телефона и телевизора." }
                                )
                            },
                            enabled = !scanning && !busy,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Glow, contentColor = Night)
                        ) { Text(if (scanning) "Поиск..." else "Найти телевизор") }
                        OutlinedButton(onClick = { scanner.stop(); scanning = false; message = "Поиск остановлен." }, enabled = scanning, modifier = Modifier.fillMaxWidth()) { Text("Остановить поиск") }
                    }
                }
                if (selectedSection == 0 || selectedSection == 1) {
                if (endpoints.isNotEmpty()) {
                    item { Text("ОБНАРУЖЕННЫЕ СЛУЖБЫ", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp) }
                    items(endpoints, key = { "${it.host}:${it.port}:${it.type}" }) { endpoint ->
                        Column(
                            Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(12.dp))
                                .border(1.dp, PanelBorder, RoundedCornerShape(12.dp)).padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(endpoint.name, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                            Text("${endpoint.host}:${endpoint.port}", color = Glow, fontSize = 13.sp)
                            Text(endpoint.type, color = Muted, fontSize = 11.sp)
                            if (endpoint.type.contains("pairing")) {
                                Text("На телевизоре откройте «Для разработчиков → Беспроводная отладка → Сопряжение по коду».", color = Muted, fontSize = 12.sp)
                                OutlinedTextField(
                                    value = pairingCode,
                                    onValueChange = { pairingCode = it.filter(Char::isDigit).take(6) },
                                    label = { Text("Шестизначный код с телевизора") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        scope.launch {
                                            busy = true
                                            message = "Выполняем настоящее ADB-сопряжение. Подтвердите его на телевизоре, если появится запрос."
                                            val result = runCatching { WirelessAdbSession.pair(context, endpoint.host, endpoint.port, pairingCode) }
                                            result.onSuccess {
                                                identityAvailable = true
                                                pairingCode = ""
                                                message = "Сопряжение завершено. Теперь выберите службу защищённого подключения ниже."
                                            }.onFailure {
                                                message = "Не удалось выполнить сопряжение: ${it.message ?: "проверьте код и порт"}"
                                            }
                                            busy = false
                                        }
                                    },
                                    enabled = pairingCode.length == 6 && !busy,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = Glow, contentColor = Night)
                                ) { Text(if (busy) "Подождите..." else "Сопрячь устройство") }
                            } else if (endpoint.type.contains("tls-connect")) {
                                Text(
                                    if (identityAvailable) "Защищённая служба ADB. Можно получить перечень пользовательских приложений без изменения настроек телевизора."
                                    else "Служба найдена. Сначала выполните сопряжение через службу _adb-tls-pairing.",
                                    color = Muted, fontSize = 12.sp
                                )
                                Button(
                                    onClick = {
                                        scope.launch {
                                            busy = true
                                            message = "Устанавливаем аутентифицированное TLS-соединение и читаем список пользовательских приложений."
                                            val result = runCatching { WirelessAdbSession.readThirdPartyPackages(endpoint.host, endpoint.port) }
                                            result.onSuccess {
                                                packageInventory = it
                                                message = "Защищённое подключение установлено. Получено пользовательских пакетов: ${it.size}."
                                            }.onFailure {
                                                message = "Подключение не выполнено: ${it.message ?: "устройство недоступно"}"
                                            }
                                            busy = false
                                        }
                                    },
                                    enabled = identityAvailable && !busy,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = Glow, contentColor = Night)
                                ) { Text(if (busy) "Подключаемся..." else "Подключить и проверить приложения") }
                            } else {
                                Text("Обнаружена служба ADB. Для сопряжения используйте отдельную службу с типом _adb-tls-pairing.", color = Muted, fontSize = 12.sp)
                            }
                        }
                    }
                }
                }
                if (selectedSection == 1) {
                if (packageInventory.isEmpty()) {
                    item {
                        Column(
                            Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(12.dp))
                                .border(1.dp, PanelBorder, RoundedCornerShape(12.dp)).padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("ПРИЛОЖЕНИЯ", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                            Text("Пока нет данных", fontSize = 20.sp, fontWeight = FontWeight.Medium)
                            Text("Вернитесь на главную, найдите телевизор и установите защищённое подключение. После этого здесь появится список приложений телевизора.", color = Muted, fontSize = 13.sp)
                        }
                    }
                }
                if (packageInventory.isNotEmpty()) {
                    item {
                        Column(
                            Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(12.dp)).border(1.dp, PanelBorder, RoundedCornerShape(12.dp)).padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("ПОЛЬЗОВАТЕЛЬСКИЕ ПРИЛОЖЕНИЯ", color = Glow, fontSize = 10.sp, letterSpacing = 2.sp)
                            Text("Найдено: ${packageInventory.size}", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                            packageInventory.take(30).forEach { app ->
                                Column(
                                    Modifier.fillMaxWidth().padding(vertical = 5.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(app.packageName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                    if (app.specialRoles.isNotEmpty()) {
                                        Text(
                                            "ЗАЩИЩЁННАЯ РОЛЬ: " + app.specialRoles.joinToString(" · ") { it.displayName },
                                            color = Color(0xFFF2F2F4),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Text(
                                        buildString {
                                            append("Версия: ${app.versionName ?: "неизвестна"}")
                                            app.versionCode?.let { append("  ·  код ${it}") }
                                            app.targetSdk?.let { append("  ·  Android API ${it}") }
                                        },
                                        color = Muted, fontSize = 11.sp
                                    )
                                    app.lastUpdateTime?.let { Text("Обновлено: $it", color = Muted, fontSize = 10.sp) }
                                    app.apkPath?.let { Text(it, color = Muted, fontSize = 9.sp) }
                                }
                            }
                            if (packageInventory.size > 30) Text("И ещё ${packageInventory.size - 30} приложений", color = Muted, fontSize = 12.sp)
                            Text("Показаны имя пакета, версия, целевой уровень Android, дата обновления и путь APK. Специальные роли отмечены отдельно. Это только чтение — ничего не отключалось и не удалялось.", color = Glow, fontSize = 12.sp)
                        }
                    }
                }
                }
                if (selectedSection == 2) item {
                    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(12.dp)).border(1.dp, PanelBorder, RoundedCornerShape(12.dp)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("ПРОФИЛИ", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                        Text("Ваше пространство NOVA", fontSize = 21.sp, fontWeight = FontWeight.Medium)
                        Text("Мобильное приложение использует защищённую идентичность устройства для сопряжения с телевизорами. Отдельные пользовательские профили будут синхронизированы с NOVA Home на следующем этапе.", color = Muted, fontSize = 13.sp)
                        Text(if (identityAvailable) "УСТРОЙСТВО СОПРЯЖЕНО РАНЕЕ" else "УСТРОЙСТВО ЕЩЁ НЕ СОПРЯЖЕНО", color = Glow, fontSize = 10.sp, letterSpacing = 1.2.sp)
                    }
                }
                if (selectedSection == 3) item {
                    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(12.dp)).border(1.dp, PanelBorder, RoundedCornerShape(12.dp)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("БЕЗОПАСНОСТЬ", color = Glow, fontSize = 10.sp, letterSpacing = 2.sp)
                        Text("Сначала анализ — затем действия.", fontSize = 18.sp, fontWeight = FontWeight.Medium)
                        Text("NOVA использует настоящее ADB-сопряжение Android 11+ и сохраняет ключ телефона в зашифрованном виде через Android Keystore. На этом этапе доступна только диагностика чтением; отключение приложений ещё не включено.", color = Muted, fontSize = 12.sp)
                    }
                }
                if (selectedSection == 3) item { Text("NOVA HOME  ·  WIRELESS ADB", color = Muted, fontSize = 9.sp, letterSpacing = 2.sp) }
            }
        }
    }
}

@Composable
private fun MobileNavigationItem(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = if (selected) Color(0xFF29292D) else Color.Transparent,
        border = if (selected) androidx.compose.foundation.BorderStroke(1.dp, Glow) else null
    ) {
        Box(Modifier.padding(horizontal = 3.dp, vertical = 11.dp), contentAlignment = Alignment.Center) {
            Text(
                label,
                color = if (selected) Color.White else Muted,
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                maxLines = 1
            )
        }
    }
}

private class AdbServiceScanner(context: Context) {
    private val manager = context.getSystemService(Context.NSD_SERVICE) as NsdManager
    private val listeners = mutableListOf<NsdManager.DiscoveryListener>()
    private val serviceTypes = listOf("_adb-tls-pairing._tcp.", "_adb-tls-connect._tcp.", "_adb._tcp.")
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
