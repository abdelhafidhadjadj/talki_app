plugins {
    id("convention.android.lib")
    id("convention.deps.core")
    id("convention.deps.compose")
}


android {
    namespace = "com.talki.core.ui"
}



dependencies {
    implementation(project(":core:ressources"))
    implementation(project(":core:navigation"))
    implementation(project(":core:utils"))
}