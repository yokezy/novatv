package app.nova.tv.core.model

enum class HealthSeverity { GOOD, NOTICE, WARNING }

data class HealthFinding(
    val id: String,
    val title: String,
    val detail: String,
    val severity: HealthSeverity
)

/** Conservative, read-only checks. No process killing or cache deletion is implied. */
object MaintenanceAssessment {
    fun evaluate(
        totalStorageBytes: Long,
        availableStorageBytes: Long,
        totalRamBytes: Long,
        availableRamBytes: Long,
        launchableAppCount: Int
    ): List<HealthFinding> = buildList {
        val storageRatio = if (totalStorageBytes > 0) availableStorageBytes.coerceIn(0L, totalStorageBytes).toDouble() / totalStorageBytes else null
        when {
            storageRatio == null -> add(HealthFinding("storage", "Хранилище", "Android не предоставил достоверные данные о свободном месте.", HealthSeverity.NOTICE))
            storageRatio < 0.05 -> add(HealthFinding("storage", "Мало свободного места", "Свободно менее 5% доступного раздела. Проверьте крупные файлы и приложения.", HealthSeverity.WARNING))
            storageRatio < 0.15 -> add(HealthFinding("storage", "Свободное место заканчивается", "Свободно менее 15% доступного раздела.", HealthSeverity.NOTICE))
            else -> add(HealthFinding("storage", "Хранилище в норме", "Свободно не менее 15% доступного раздела.", HealthSeverity.GOOD))
        }
        val ramRatio = if (totalRamBytes > 0) availableRamBytes.coerceIn(0L, totalRamBytes).toDouble() / totalRamBytes else null
        when {
            ramRatio == null -> add(HealthFinding("memory", "Оперативная память", "Android не предоставил данные о памяти.", HealthSeverity.NOTICE))
            ramRatio < 0.08 -> add(HealthFinding("memory", "Низкий запас памяти", "Свободно менее 8% физической памяти. Android сам управляет фоновыми процессами.", HealthSeverity.WARNING))
            ramRatio < 0.18 -> add(HealthFinding("memory", "Умеренный запас памяти", "Свободно менее 18% физической памяти.", HealthSeverity.NOTICE))
            else -> add(HealthFinding("memory", "Память в норме", "Доступно не менее 18% физической памяти.", HealthSeverity.GOOD))
        }
        add(
            HealthFinding(
                "apps",
                "Установленные приложения",
                "В NOVA доступно для запуска: ${launchableAppCount.coerceAtLeast(0)}. Проверяйте редко используемые приложения вручную.",
                HealthSeverity.GOOD
            )
        )
    }
}
