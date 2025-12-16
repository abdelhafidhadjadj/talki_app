plugins { /* no-op */ }

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

dependencies {
    add("testImplementation", libs.findLibrary("junit").get())
    add("androidTestImplementation", libs.findLibrary("androidx.test.ext.junit").get())
    add("androidTestImplementation", libs.findLibrary("androidx.test.espresso.core").get())
}