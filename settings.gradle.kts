pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

// Защита от запуска сборки системным Gradle: проект рассчитан на wrapper Gradle 8.2
// и AGP 8.2.2. Gradle 9+ несовместим с AGP 8.2 и падает с криптичной ошибкой
// «Cannot mutate the dependencies of configuration ... after it was resolved».
val gradleMajorVersion = gradle.gradleVersion.substringBefore('.').toIntOrNull() ?: 0
if (gradleMajorVersion >= 9) {
    throw GradleException(
        "Проект рассчитан на Gradle 8.2 (wrapper), а запущен Gradle ${gradle.gradleVersion}. " +
            "AGP 8.2.2 несовместим с Gradle 9+.\n" +
            "Запускайте сборку через wrapper из корня проекта:\n" +
            "    ./gradlew :app:assembleDebug\n" +
            "а не системной командой gradle."
    )
}

rootProject.name = "Weather"
include(":app")
