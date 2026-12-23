package app.nova.tv.core.model

/** Platform-neutral contracts for the approved NOVA product directions. */
enum class NovaCapability {
    DYNAMIC_HOME, PERSONAL_WIDGETS, APP_UPDATE_CATALOG, UNIVERSAL_SEARCH,
    VOICE_COMMANDS, MAINTENANCE_DIAGNOSTICS, NETWORK_DIAGNOSTICS,
    DEVICE_PASSPORT, PRIVACY_CENTER, SETTINGS_BACKUP, USER_PROFILES,
    CHILD_MODE, GUEST_MODE, NOTIFICATION_CENTER, NOVA_STORE,
    NOVA_OS_SERVICES, NOVA_CONNECT, UNIFIED_SHELL
}

enum class CapabilityState { AVAILABLE, LIMITED_BY_FIRMWARE, REQUIRES_PERMISSION, REQUIRES_PROVIDER, NOT_IMPLEMENTED, FUTURE_OS }

data class CapabilityStatus(
    val capability: NovaCapability,
    val state: CapabilityState,
    val explanation: String
)

enum class HomeWidgetKind { CLOCK, WEATHER, NETWORK, STORAGE, MEMORY, RECENT_APPS, FAVORITES, DEVICE }

data class HomeWidgetPreference(val profileId: String, val kind: HomeWidgetKind, val enabled: Boolean, val position: Int)

data class AppUpdateCandidate(
    val packageName: String,
    val installedVersion: String?,
    val availableVersion: String?,
    val sourceLabel: String,
    val sourceUri: String?,
    val checkedAtEpochMillis: Long,
    val requiresUserConfirmation: Boolean = true
)

enum class SearchEntryKind { APPLICATION, SETTING, STORE_ITEM, DEVICE_ACTION, HELP }
data class SearchEntry(val id: String, val title: String, val subtitle: String? = null, val kind: SearchEntryKind, val actionKey: String)

enum class VoiceCommandKind { OPEN_APP, SEARCH, OPEN_SECTION, DEVICE_STATUS, UNKNOWN }
data class NovaVoiceCommand(val kind: VoiceCommandKind, val argument: String? = null, val confidence: Float = 0f)

data class NetworkDiagnostics(
    val checkedAtEpochMillis: Long, val transport: String?, val connected: Boolean,
    val localAddress: String? = null, val gatewayReachable: Boolean? = null,
    val internetReachable: Boolean? = null, val latencyMillis: Long? = null,
    val downloadMbps: Double? = null, val uploadMbps: Double? = null, val note: String? = null
)

data class DevicePassport(
    val capturedAtEpochMillis: Long, val manufacturer: String, val model: String,
    val firmware: String?, val androidRelease: String?, val apiLevel: Int?,
    val supportedAbis: List<String>, val resolution: String?, val ramBytes: Long?,
    val storageBytes: Long?, val platformFamily: String, val reportedCapabilities: Set<String> = emptySet()
)

data class PrivacyAccess(
    val packageName: String, val permission: String, val granted: Boolean,
    val canBeChangedByUser: Boolean, val explanation: String? = null
)

data class SettingsBackup(
    val schemaVersion: Int, val createdAtEpochMillis: Long, val activeProfileId: String,
    val payloadJson: String, val checksumSha256: String
)

data class ProfilePolicy(
    val profileId: String, val childMode: Boolean, val guestMode: Boolean,
    val allowedPackageNames: Set<String> = emptySet(), val pinConfigured: Boolean = false
)

enum class NovaNoticeKind { APP_UPDATE, DEVICE_HEALTH, NETWORK, BACKUP, SECURITY, SYSTEM, STORE }
data class NovaNotice(
    val id: String, val kind: NovaNoticeKind, val title: String, val message: String,
    val createdAtEpochMillis: Long, val read: Boolean = false
)

data class StorePackage(
    val id: String, val packageName: String, val title: String, val version: String,
    val description: String, val downloadUri: String, val checksumSha256: String,
    val signingCertificateSha256: String, val minimumApi: Int, val supportedAbis: Set<String>
)

enum class LinkState { UNPAIRED, DISCOVERED, PAIRING, CONNECTED, ERROR }
data class NovaLinkedDevice(
    val id: String, val displayName: String, val model: String? = null,
    val state: LinkState = LinkState.UNPAIRED, val lastSeenEpochMillis: Long? = null
)
