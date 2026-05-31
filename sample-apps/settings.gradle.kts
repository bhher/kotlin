pluginManagement {
    repositories {
        google()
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

rootProject.name = "KotlinSampleApps"

include(":app-counter")
include(":app-res-demo")
include(":app-tip")
include(":app-todo")
include(":app-todo-room")
include(":app-quiz")
include(":app-notes")
include(":app-timer")
include(":app-nav")
include(":app-bmi")
include(":app-expense")
include(":app-expense-room")
