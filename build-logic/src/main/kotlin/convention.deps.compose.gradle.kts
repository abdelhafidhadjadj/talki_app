plugins { /* no-op */ }

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

dependencies {
    // BOM first
    add("implementation", platform(libs.findLibrary("compose.bom").get()))

    // Compose runtime/UI set
    add("implementation", libs.findLibrary("activity.compose").get())
    add("implementation", libs.findLibrary("compose.ui").get())
    add("implementation", libs.findLibrary("compose.ui.graphics").get())
    add("implementation", libs.findLibrary("compose.ui.tooling.preview").get())
    add("implementation", libs.findLibrary("compose.material3").get())
    //add("implementation", libs.findLibrary("coil3.compose").get())
    // add("implementation", libs.findLibrary("coil3.network.okhttp").get())
    // Tooling (debug only)
    add("debugImplementation", libs.findLibrary("compose.ui.tooling").get())

    // Compose UI tests
    add("androidTestImplementation", platform(libs.findLibrary("compose.bom").get()))
    add("androidTestImplementation", libs.findLibrary("compose.ui.test.junit4").get())
    add("debugImplementation", libs.findLibrary("compose.ui.test.manifest").get())
}