plugins {
    id("convention.android.lib")
    id("convention.deps.core")
    id("convention.deps.compose")
}


android {
    namespace = "com.talki.feature.home"
}

dependencies {
    implementation(project(":core:ressources"))
    implementation(project(":core:ui"))
}

