pluginManagement { repositories { google(); maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }; mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // Prefer Google's Maven Central mirror to avoid transient Maven Central HTTP 429 throttling.
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        google()
        mavenCentral()
    }
}
rootProject.name = "FAAR-Android-Runtime"
include(":app")
