package app.nova.tv.television

import android.content.Context
import android.content.Intent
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.nova.tv.core.model.HealthFinding
import app.nova.tv.core.model.HealthSeverity
import app.nova.tv.core.model.MaintenanceAssessment

private val MaintenancePanel = Color(0xFF171719)
private val MaintenanceBorder = Color(0xFF343438)
private val MaintenanceMuted = Color(0xFF98989F)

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
    Column(
        Modifier.fillMaxWidth().background(MaintenancePanel, RoundedCornerShape(14.dp))
            .border(1.dp, MaintenanceBorder, RoundedCornerShape(14.dp)).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("ЦЕНТР ОБСЛУЖИВАНИЯ", color = Color.White, fontSize = 10.sp, letterSpacing = 1.8.sp)
        Text(
            when {
                warnings > 0 -> "Требуется внимание"
                findings.any { it.severity == HealthSeverity.NOTICE } -> "Есть ограничения данных"
                else -> "Критичных признаков не обнаружено"
            },
            color = Color.White, fontSize = 21.sp
        )
        Text(
            "Проверка использует сведения Android. NOVA не завершает процессы, не удаляет кэш и не меняет системные приложения без разрешения.",
            color = MaintenanceMuted, fontSize = 11.sp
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
        Modifier.fillMaxWidth().background(Color(0xFF202023), RoundedCornerShape(10.dp)).padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(finding.title, color = Color.White, fontSize = 13.sp)
            Text(marker, color = if (finding.severity == HealthSeverity.WARNING) Color(0xFFFFC078) else MaintenanceMuted, fontSize = 9.sp, letterSpacing = 1.sp)
        }
        Text(finding.detail, color = MaintenanceMuted, fontSize = 11.sp)
    }
}
