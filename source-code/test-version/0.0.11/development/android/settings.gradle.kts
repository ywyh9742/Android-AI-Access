pluginManagement {
    repositories {
        google()
        // Prefer Google's mirror of Maven Central to reduce transient 429 responses
        // from repo.maven.apache.org on hosted CI runners.
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        // Resolve Central artifacts from the Google-hosted mirror first; keep
        // Maven Central as a fallback for artifacts not present on the mirror.
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        mavenCentral()
    }
}
rootProject.name = "FAAR-Android-Runtime"
include(":app")
