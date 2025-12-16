plugins {
    id("convention.android.app")
    id("convention.deps.core")
    id("convention.deps.compose")
    id("convention.network")
    id("convention.koin")
    id("convention.datastore")
}

android {
    namespace = "com.talki.app"
    defaultConfig { applicationId = "com.talki.app" }
}

dependencies {
    implementation(libs.androidx.splashscreen)
    implementation(project(":core:navigation"))
    implementation(project(":core:ui"))
    implementation(project(":core:ressources"))
    implementation(project(":feature:auth"))
    implementation(project(":feature:home"))
    implementation(project(":feature:chat"))
    implementation(project(":feature:settings"))
    implementation(project(":feature:splash"))
    implementation(project(":feature:onboarding"))
    implementation(project(":feature:notifications"))
}