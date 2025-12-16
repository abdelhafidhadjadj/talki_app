plugins {
    id("convention.android.lib")
    id("convention.deps.core")
    id("convention.deps.compose")
    id("convention.koin")
}


android {
    namespace = "com.talki.feature.splash"
}

dependencies {

    implementation(libs.androidx.splashscreen)
    implementation(project(":core:ressources"))
    implementation(project(":feature:auth"))
}