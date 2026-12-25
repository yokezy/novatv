pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "NOVA-TV"

include(":app:tv", ":core:model", ":novaLauncher")
project(":novaLauncher").projectDir = file("third_party/cleanyourtv/launcher/app")
