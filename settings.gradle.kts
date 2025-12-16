pluginManagement {
    repositories { google(); gradlePluginPortal(); mavenCentral() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "Talki"

includeBuild("build-logic")
include(":app")
include(":core:navigation")
include(":core:ui")
include(":core:ressources")
include(":core:utils")
include(":feature:auth")
include(":feature:home")
include(":feature:chat")
include(":feature:settings")
include(":feature:splash")
include(":feature:onboarding")
include(":feature:notifications")
