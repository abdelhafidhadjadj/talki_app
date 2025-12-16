plugins {
    id("convention.android.lib")
    id("convention.deps.core")
    id("convention.deps.compose")
    id("convention.network")
    id("convention.koin")
    id("convention.datastore")
}


android {
    namespace = "com.talki.feature.auth"
}


dependencies {
    implementation(project(":core:ui"))
    implementation(project(":core:ressources"))
    implementation(project(":core:navigation"))
    implementation(project(":core:utils"))
}