package app.nova.tv.mobile

/**
 * Metadata returned by Android's package manager over an authenticated ADB session.
 * The values are descriptive only; they are not sufficient to authorize a package action.
 */
data class RemotePackageInfo(
    val packageName: String,
    val versionName: String?,
    val versionCode: Long?,
    val targetSdk: Int?,
    val firstInstallTime: String?,
    val lastUpdateTime: String?,
    val apkPath: String?,
    val specialRoles: Set<PackageSpecialRole> = emptySet()
)

object RemotePackageParser {
    private val packageNamePattern = Regex("^[A-Za-z0-9_]+(?:\\.[A-Za-z0-9_]+)+$")
    private val blockStart = Regex("^\\s*Package \\[([^]]+)] \\(")
    private val versionCodePattern = Regex("\\bversionCode=(\\d+)")
    private val versionNamePattern = Regex("\\bversionName=([^\\s]+)")
    private val targetSdkPattern = Regex("\\btargetSdk=(\\d+)")

    fun parsePackageList(output: String): Map<String, String?> {
        return output.lineSequence().mapNotNull { line ->
            val value = line.trim().removePrefix("package:")
            val separator = value.lastIndexOf('=')
            if (separator <= 0) return@mapNotNull null
            val path = value.substring(0, separator).takeIf { it.startsWith("/") }
            val name = value.substring(separator + 1).trim()
            if (!packageNamePattern.matches(name)) null else name to path
        }.toMap()
    }

    fun parseDumpsys(
        output: String,
        apkPaths: Map<String, String?>,
        rolesByPackage: Map<String, Set<PackageSpecialRole>> = emptyMap()
    ): List<RemotePackageInfo> {
        val blocks = linkedMapOf<String, StringBuilder>()
        var current: String? = null
        output.lineSequence().forEach { line ->
            val match = blockStart.find(line)
            if (match != null) {
                current = match.groupValues[1].takeIf { packageNamePattern.matches(it) }
                current?.let { blocks[it] = StringBuilder() }
            } else {
                current?.let { blocks[it]?.append(line)?.append('\n') }
            }
        }
        return apkPaths.keys.sorted().map { packageName ->
            val block = blocks[packageName]?.toString().orEmpty()
            fun lineValue(key: String): String? =
                block.lineSequence().firstOrNull { it.trim().startsWith("$key=") }
                    ?.substringAfter('=')?.trim()?.takeIf { it.isNotEmpty() }
            RemotePackageInfo(
                packageName = packageName,
                versionName = versionNamePattern.find(block)?.groupValues?.getOrNull(1),
                versionCode = versionCodePattern.find(block)?.groupValues?.getOrNull(1)?.toLongOrNull(),
                targetSdk = targetSdkPattern.find(block)?.groupValues?.getOrNull(1)?.toIntOrNull(),
                firstInstallTime = lineValue("firstInstallTime"),
                lastUpdateTime = lineValue("lastUpdateTime"),
                apkPath = apkPaths[packageName],
                specialRoles = rolesByPackage[packageName].orEmpty()
            )
        }
    }
}
