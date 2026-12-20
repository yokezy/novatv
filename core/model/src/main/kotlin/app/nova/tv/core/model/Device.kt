package app.nova.tv.core.model

enum class ConnectionState {
    DISCONNECTED, DISCOVERED, PAIRING, CONNECTING, CONNECTED, ERROR
}

data class TvDevice(
    val id: String,
    val displayName: String,
    val host: String? = null,
    val port: Int? = null,
    val manufacturer: String? = null,
    val model: String? = null,
    val androidVersion: String? = null,
    val connectionState: ConnectionState = ConnectionState.DISCOVERED
)

data class DeviceSnapshot(
    val capturedAtEpochMillis: Long,
    val device: TvDevice,
    val totalStorageBytes: Long? = null,
    val availableStorageBytes: Long? = null,
    val installedPackageCount: Int? = null
)
