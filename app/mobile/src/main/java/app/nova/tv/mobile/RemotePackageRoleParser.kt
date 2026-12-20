package app.nova.tv.mobile

/**
 * Runtime roles that make an otherwise user-installed app critical to device operation.
 * Detection is advisory and deliberately does not authorize any package mutation.
 */
enum class PackageSpecialRole(val displayName: String) {
    HOME_SCREEN("Главный экран"),
    INPUT_METHOD("Клавиатура"),
    ACCESSIBILITY("Служба специальных возможностей"),
    DEVICE_ADMIN("Администратор устройства"),
    PERMISSION_CONTROLLER("Управление разрешениями")
}

object RemotePackageRoleParser {
    private val componentPackage = Regex(
        "(?:ComponentInfo\\{)?([A-Za-z0-9_]+(?:\\.[A-Za-z0-9_]+)+)/[A-Za-z0-9_.$]+"
    )
    private val packageName = Regex("^[A-Za-z0-9_]+(?:\\.[A-Za-z0-9_]+)+$")

    /**
     * Parses output from fixed, read-only Android settings/package-manager queries.
     * Missing or unrecognized output yields no role; it never grants permission.
     */
    fun parse(
        defaultInputMethod: String,
        enabledAccessibilityServices: String,
        devicePolicyDump: String,
        homeActivities: String,
        leanbackActivities: String,
        permissionControllerActivity: String
    ): Map<String, Set<PackageSpecialRole>> {
        val result = linkedMapOf<String, MutableSet<PackageSpecialRole>>()

        fun add(value: String, role: PackageSpecialRole) {
            componentPackage.findAll(value).forEach { match ->
                val name = match.groupValues[1]
                if (packageName.matches(name)) {
                    result.getOrPut(name) { linkedSetOf() }.add(role)
                }
            }
        }

        add(defaultInputMethod, PackageSpecialRole.INPUT_METHOD)
        add(enabledAccessibilityServices, PackageSpecialRole.ACCESSIBILITY)
        add(devicePolicyDump, PackageSpecialRole.DEVICE_ADMIN)
        add(homeActivities, PackageSpecialRole.HOME_SCREEN)
        add(leanbackActivities, PackageSpecialRole.HOME_SCREEN)
        add(permissionControllerActivity, PackageSpecialRole.PERMISSION_CONTROLLER)

        return result.mapValues { (_, roles) -> roles.toSet() }
    }
}
