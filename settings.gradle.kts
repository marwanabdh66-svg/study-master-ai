pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven(url = "https://maven.infomaniak.app/releases")
        maven(url = "https://jitpack.io")
    }
}
rootProject.name = "STUDY MASTER AI"
include(":app")
