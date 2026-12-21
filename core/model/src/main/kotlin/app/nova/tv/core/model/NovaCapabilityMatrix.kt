package app.nova.tv.core.model

/**
 * Reports what NOVA can honestly offer on stock Android versus a NOVA OS build.
 * This is a capability description, not a claim that the corresponding UI is complete.
 */
object NovaCapabilityMatrix {
    fun forStockAndroid(
        speechRecognitionAvailable: Boolean,
        canInspectAppPermissions: Boolean,
        localNetworkAvailable: Boolean
    ): Map<NovaCapability, CapabilityStatus> = mapOf(
        NovaCapability.DYNAMIC_HOME to status(NovaCapability.DYNAMIC_HOME, CapabilityState.AVAILABLE, "Profile-aware launcher layout is available inside NOVA."),
        NovaCapability.PERSONAL_WIDGETS to status(NovaCapability.PERSONAL_WIDGETS, CapabilityState.AVAILABLE, "Local widgets are available; provider-backed widgets may be limited."),
        NovaCapability.APP_UPDATE_CATALOG to status(NovaCapability.APP_UPDATE_CATALOG, CapabilityState.LIMITED_BY_FIRMWARE, "NOVA can inspect installed versions and open the relevant installer or store; it cannot silently update apps."),
        NovaCapability.UNIVERSAL_SEARCH to status(NovaCapability.UNIVERSAL_SEARCH, CapabilityState.AVAILABLE, "Search can cover installed apps and NOVA-owned destinations."),
        NovaCapability.VOICE_COMMANDS to status(NovaCapability.VOICE_COMMANDS, if (speechRecognitionAvailable) CapabilityState.AVAILABLE else CapabilityState.REQUIRES_PROVIDER, if (speechRecognitionAvailable) "Speech recognition is provided by the device." else "No compatible speech-recognition provider is available."),
        NovaCapability.MAINTENANCE_DIAGNOSTICS to status(NovaCapability.MAINTENANCE_DIAGNOSTICS, CapabilityState.AVAILABLE, "Read-only diagnostics are available; privileged cleanup is not promised."),
        NovaCapability.NETWORK_DIAGNOSTICS to status(NovaCapability.NETWORK_DIAGNOSTICS, if (localNetworkAvailable) CapabilityState.AVAILABLE else CapabilityState.REQUIRES_PERMISSION, if (localNetworkAvailable) "Basic connectivity diagnostics are available; throughput testing needs a test endpoint." else "Network access is unavailable or restricted."),
        NovaCapability.DEVICE_PASSPORT to status(NovaCapability.DEVICE_PASSPORT, CapabilityState.AVAILABLE, "Only hardware and firmware facts exposed by Android can be reported."),
        NovaCapability.PRIVACY_CENTER to status(NovaCapability.PRIVACY_CENTER, if (canInspectAppPermissions) CapabilityState.AVAILABLE else CapabilityState.LIMITED_BY_FIRMWARE, if (canInspectAppPermissions) "Permission visibility is available for exposed permissions; changes may require system settings." else "NOVA can link to Android privacy and application settings; full permission inventory is firmware-dependent."),
        NovaCapability.SETTINGS_BACKUP to status(NovaCapability.SETTINGS_BACKUP, CapabilityState.AVAILABLE, "NOVA-owned settings can be exported and restored with validation."),
        NovaCapability.USER_PROFILES to status(NovaCapability.USER_PROFILES, CapabilityState.AVAILABLE, "Profiles separate NOVA preferences, not Android OS accounts."),
        NovaCapability.CHILD_MODE to status(NovaCapability.CHILD_MODE, CapabilityState.LIMITED_BY_FIRMWARE, "PIN and app allow-list apply inside NOVA only; they do not prevent leaving the launcher on every firmware."),
        NovaCapability.GUEST_MODE to status(NovaCapability.GUEST_MODE, CapabilityState.AVAILABLE, "A temporary NOVA profile can isolate launcher preferences."),
        NovaCapability.NOTIFICATION_CENTER to status(NovaCapability.NOTIFICATION_CENTER, CapabilityState.AVAILABLE, "NOVA can store and display its own notices; system notification access is separate."),
        NovaCapability.NOVA_STORE to status(NovaCapability.NOVA_STORE, CapabilityState.REQUIRES_PROVIDER, "A trusted catalogue, package hosting and signing verification service must be configured before store availability."),
        NovaCapability.NOVA_OS_SERVICES to status(NovaCapability.NOVA_OS_SERVICES, CapabilityState.FUTURE_OS, "Privileged system services require the separate AOSP-based NOVA OS build."),
        NovaCapability.NOVA_CONNECT to status(NovaCapability.NOVA_CONNECT, CapabilityState.REQUIRES_PERMISSION, "Device pairing requires explicit local-network permissions and an authenticated companion app."),
        NovaCapability.UNIFIED_SHELL to status(NovaCapability.UNIFIED_SHELL, CapabilityState.LIMITED_BY_FIRMWARE, "NOVA can unify its own screens; system boot and privileged settings surfaces require NOVA OS.")
    )

    fun forNovaOs(): Map<NovaCapability, CapabilityStatus> =
        NovaCapability.values().associateWith { capability ->
            when (capability) {
                NovaCapability.DYNAMIC_HOME, NovaCapability.PERSONAL_WIDGETS,
                NovaCapability.UNIVERSAL_SEARCH, NovaCapability.MAINTENANCE_DIAGNOSTICS,
                NovaCapability.NETWORK_DIAGNOSTICS, NovaCapability.DEVICE_PASSPORT,
                NovaCapability.PRIVACY_CENTER, NovaCapability.SETTINGS_BACKUP,
                NovaCapability.USER_PROFILES, NovaCapability.CHILD_MODE,
                NovaCapability.GUEST_MODE, NovaCapability.NOTIFICATION_CENTER,
                NovaCapability.UNIFIED_SHELL ->
                    status(capability, CapabilityState.AVAILABLE, "Supported by the NOVA OS architecture; final support depends on the device build.")
                NovaCapability.APP_UPDATE_CATALOG, NovaCapability.VOICE_COMMANDS,
                NovaCapability.NOVA_STORE, NovaCapability.NOVA_CONNECT ->
                    status(capability, CapabilityState.REQUIRES_PROVIDER, "Requires a configured service, trusted catalogue or companion provider.")
                NovaCapability.NOVA_OS_SERVICES ->
                    status(capability, CapabilityState.AVAILABLE, "System integration is available on supported NOVA OS builds.")
            }
        }

    private fun status(capability: NovaCapability, state: CapabilityState, explanation: String) =
        CapabilityStatus(capability, state, explanation)
}
