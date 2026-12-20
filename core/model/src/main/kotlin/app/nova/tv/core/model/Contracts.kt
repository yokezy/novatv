package app.nova.tv.core.model

enum class RiskLevel { SAFE, CAUTION, UNSUPPORTED }

data class PlannedAction(
    val id: String,
    val packageName: String,
    val title: String,
    val explanation: String,
    val risk: RiskLevel,
    val reversible: Boolean
)

data class MaintenancePlan(
    val deviceId: String,
    val createdAtEpochMillis: Long,
    val actions: List<PlannedAction>
)

interface DeviceDiscovery {
    suspend fun discover(): List<TvDevice>
}

interface DeviceInspector {
    suspend fun inspect(device: TvDevice): DeviceSnapshot
}

interface PlanExecutor {
    suspend fun execute(plan: MaintenancePlan): ExecutionReport
}

data class ExecutionReport(
    val completedActionIds: List<String>,
    val failedActionId: String? = null,
    val message: String? = null
)
