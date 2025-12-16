plugins { /* no-op */ }

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

dependencies {
    add("implementation", libs.findLibrary("core.ktx").get())
    add("implementation", libs.findLibrary("lifecycle.runtime.ktx").get())

    // UI (Views / general)
    add("implementation", libs.findLibrary("androidx.appcompat").get())
    add("implementation", libs.findLibrary("material").get())

    // Navigation + Splash
    add("implementation", libs.findLibrary("androidx.navigation.compose").get())
    add("implementation", libs.findLibrary("androidx.splashscreen").get())
}