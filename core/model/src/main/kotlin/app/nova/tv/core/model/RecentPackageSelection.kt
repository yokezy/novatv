package app.nova.tv.core.model

/**
 * Selects the first usable item from a profile's most-recent-first launch history.
 *
 * The history may outlive installed packages, and hidden apps must not be surfaced
 * through the Home resume action. Inputs are treated as immutable snapshots.
 */
fun selectRecentPackage(
    recentPackages: List<String>,
    installedPackages: Set<String>,
    hiddenPackages: Set<String>
): String? = recentPackages.firstOrNull { packageName ->
    packageName.isNotBlank() &&
        packageName in installedPackages &&
        packageName !in hiddenPackages
}
