package app.nova.tv.television

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.PermissionInfo
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import app.nova.tv.core.model.HealthFinding
import app.nova.tv.core.model.HealthSeverity
import app.nova.tv.core.model.MaintenanceAssessment

private val MaintenancePanel = NovaDesign.Surface
private val MaintenanceBorder = NovaDesign.Divider
private val MaintenanceMuted = NovaDesign.Secondary

private data class AppPermissionAudit(
    val label: String,
    val packageName: String,
    val grantedDangerousPermissions: List<String>
)

@Suppress("DEPRECATION")
private fun scanGrantedDangerousPermissions(context: Context): List<AppPermissionAudit> {
    val pm = context.packageManager
    return pm.getInstalledPackages(PackageManager.GET_PERMISSIONS).mapNotNull { packageInfo ->
        val requested = packageInfo.requestedPermissions ?: return@mapNotNull null
        val flags = packageInfo.requestedPermissionsFlags
        val granted = requested.mapIndexedNotNull { index, permission ->
            val dangerous = runCatching {
                val protection = pm.getPermissionInfo(permission, 0).protectionLevel
                protection and PermissionInfo.PROTECTION_MASK_BASE == PermissionInfo.PROTECTION_DANGEROUS
            }.getOrDefault(false)
            val permissionFlags = flags?.getOrNull(index)
            val isGranted = if (permissionFlags != null) {
                permissionFlags and PackageInfo.REQUESTED_PERMISSION_GRANTED != 0
            } else {
                pm.checkPermission(permission, packageInfo.packageName) == PackageManager.PERMISSION_GRANTED
            }
            if (dangerous && isGranted) permission else null
        }
        if (granted.isEmpty()) return@mapNotNull null
        val label = runCatching {
            pm.getApplicationLabel(requireNotNull(packageInfo.applicationInfo)).toString()
        }.getOrDefault(packageInfo.packageName)
        AppPermissionAudit(label, packageInfo.packageName, granted)
    }.sortedBy { it.label.lowercase() }
}

private fun permissionLabel(permission: String): String = when (permission.substringAfterLast('.')) {
    "CAMERA" -> "Камера"
    "RECORD_AUDIO" -> "Микрофон"
    "ACCESS_FINE_LOCATION", "ACCESS_COARSE_LOCATION", "ACCESS_BACKGROUND_LOCATION" -> "Местоположение"
    "READ_CONTACTS", "WRITE_CONTACTS" -> "Контакты"
    "READ_CALENDAR", "WRITE_CALENDAR" -> "Календарь"
    "READ_CALL_LOG", "WRITE_CALL_LOG", "PROCESS_OUTGOING_CALLS" -> "Журнал звонков"
    "READ_SMS", "RECEIVE_SMS", "SEND_SMS", "RECEIVE_MMS" -> "СМС"
    "READ_PHONE_STATE", "CALL_PHONE", "ANSWER_PHONE_CALLS" -> "Телефон"
    "BODY_SENSORS" -> "Датчики тела"
    "ACTIVITY_RECOGNITION" -> "Физическая активность"
    "READ_MEDIA_IMAGES", "READ_MEDIA_VIDEO", "READ_MEDIA_AUDIO", "READ_EXTERNAL_STORAGE" -> "Файлы и медиа"
    else -> permission.substringAfterLast('.').lowercase().replace('_', ' ')
}

@Composable
internal fun MaintenanceCenter(
    context: Context,
    totalStorageBytes: Long,
    availableStorageBytes: Long,
    totalRamBytes: Long,
    availableRamBytes: Long,
    launchableAppCount: Int,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    onStatus: (String) -> Unit
) {
    val findings = MaintenanceAssessment.evaluate(
        totalStorageBytes = totalStorageBytes,
        availableStorageBytes = availableStorageBytes,
        totalRamBytes = totalRamBytes,
        availableRamBytes = availableRamBytes,
        launchableAppCount = launchableAppCount
    )
    val warnings = findings.count { it.severity == HealthSeverity.WARNING }
    var permissionAudit by remember { mutableStateOf<List<AppPermissionAudit>?>(null) }
    var privacyLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun refreshPrivacyAudit() {
        scope.launch {
            privacyLoading = true
            runCatching { withContext(Dispatchers.IO) { scanGrantedDangerousPermissions(context) } }
                .onSuccess { permissionAudit = it; onStatus("Проверка разрешений приложений завершена.") }
                .onFailure { onStatus("Не удалось проверить разрешения: ${it.message ?: "ошибка Android"}") }
            privacyLoading = false
        }
    }

    LaunchedEffect(Unit) {
        refreshPrivacyAudit()
    }

    Column(
        Modifier.fillMaxWidth().background(MaintenancePanel, RoundedCornerShape(NovaDesign.RadiusLarge))
            .border(1.dp, MaintenanceBorder, RoundedCornerShape(NovaDesign.RadiusLarge)).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("ЦЕНТР ОБСЛУЖИВАНИЯ", color = NovaDesign.Primary, fontSize = NovaDesign.MetadataSize, letterSpacing = 1.8.sp)
        Text(
            when {
                warnings > 0 -> "Требуется внимание"
                findings.any { it.severity == HealthSeverity.NOTICE } -> "Есть ограничения данных"
                else -> "Критичных признаков не обнаружено"
            },
            color = Color.White, fontSize = NovaDesign.PanelTitleSize
        )
        Text(
            "Проверка использует сведения Android. NOVA не завершает процессы, не удаляет кэш и не меняет системные приложения без разрешения.",
            color = MaintenanceMuted, fontSize = NovaDesign.MetadataSize
        )
        findings.forEach { finding -> MaintenanceFindingRow(finding) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onRefresh, enabled = !refreshing, modifier = Modifier.weight(1f)) {
                Text(if (refreshing) "Проверяем…" else "Повторить проверку", fontSize = 11.sp)
            }
            OutlinedButton(
                onClick = {
                    runCatching { context.startActivity(Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)) }
                        .onFailure {
                            runCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
                                .onFailure { onStatus("Системные настройки недоступны на этой прошивке.") }
                        }
                },
                modifier = Modifier.weight(1f)
            ) { Text("Управление памятью", fontSize = 11.sp) }
        }
        OutlinedButton(
            onClick = {
                runCatching { context.startActivity(Intent(Settings.ACTION_APPLICATION_SETTINGS)) }
                    .onFailure { onStatus("Системный список приложений недоступен на этой прошивке.") }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Открыть управление приложениями") }

        Column(
            Modifier.fillMaxWidth().background(NovaDesign.SurfaceRaised, RoundedCornerShape(NovaDesign.RadiusMedium)).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text("ЦЕНТР КОНФИДЕНЦИАЛЬНОСТИ", color = Color.White, fontSize = 10.sp, letterSpacing = 1.6.sp)
            Text(
                permissionAudit?.let { "${it.size} приложений имеют выданные опасные разрешения" }
                    ?: "Собираем сведения о выданных разрешениях…",
                color = Color.White, fontSize = NovaDesign.HeadingSize
            )
            Text(
                "Показываются только опасные разрешения Android, которые уже выданы приложениям. NOVA ничего не отзывает и не читает личные данные.",
                color = MaintenanceMuted, fontSize = 11.sp
            )
            if (permissionAudit != null && permissionAudit!!.isEmpty()) {
                Text("Выданных опасных разрешений не обнаружено.", color = MaintenanceMuted, fontSize = NovaDesign.CaptionSize)
            }
            permissionAudit.orEmpty().take(10).forEach { app ->
                Column(
                    Modifier.fillMaxWidth().background(MaintenancePanel, RoundedCornerShape(NovaDesign.RadiusSmall)).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(app.label, color = Color.White, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Text("${app.grantedDangerousPermissions.size}", color = MaintenanceMuted, fontSize = 10.sp)
                    }
                    Text(
                        app.grantedDangerousPermissions.map(::permissionLabel).distinct().joinToString(" · "),
                        color = MaintenanceMuted, fontSize = 10.sp
                    )
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${app.packageName}"))
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }.onFailure { onStatus("Не удалось открыть настройки приложения: ${it.message ?: "ошибка"}") }
                        }
                    ) { Text("Настроить разрешения", fontSize = 10.sp) }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { refreshPrivacyAudit() }, enabled = !privacyLoading, modifier = Modifier.weight(1f)) {
                    Text(if (privacyLoading) "Проверяем…" else "Обновить проверку", fontSize = 10.sp)
                }
                OutlinedButton(
                    onClick = {
                        runCatching { context.startActivity(Intent(Settings.ACTION_PRIVACY_SETTINGS)) }
                            .onFailure { onStatus("Центр конфиденциальности Android недоступен на этой прошивке.") }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Настройки Android", fontSize = 10.sp) }
            }
        }
    }
}

@Composable
private fun MaintenanceFindingRow(finding: HealthFinding) {
    val marker = when (finding.severity) {
        HealthSeverity.GOOD -> "НОРМА"
        HealthSeverity.NOTICE -> "ВНИМАНИЕ"
        HealthSeverity.WARNING -> "ПРОВЕРИТЬ"
    }
    Column(
        Modifier.fillMaxWidth().background(Color(0xFF202023), RoundedCornerShape(NovaDesign.RadiusSmall)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(finding.title, color = Color.White, fontSize = NovaDesign.BodySize)
            Text(marker, color = if (finding.severity == HealthSeverity.WARNING) Color(0xFFFFC078) else MaintenanceMuted, fontSize = NovaDesign.MetadataSize, letterSpacing = 1.sp)
        }
        Text(finding.detail, color = MaintenanceMuted, fontSize = 11.sp)
    }
}
