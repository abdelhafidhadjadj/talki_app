plugins {
    `kotlin-dsl`

}

repositories {
    google()
    mavenCentral()
    gradlePluginPortal()
}

dependencies {
    implementation("com.android.tools.build:gradle:8.8.0-alpha05")
    implementation("org.jetbrains.kotlin:kotlin-gradle-plugin:2.0.0")
    implementation("org.jetbrains.kotlin:compose-compiler-gradle-plugin:2.0.0")
    implementation("com.google.devtools.ksp:com.google.devtools.ksp.gradle.plugin:1.9.20-1.0.14")

}

// Optional: Reuse root catalog
gradle.beforeProject {
    dependencies {
        constraints {
            // This makes the version catalog from root available
        }
    }
}