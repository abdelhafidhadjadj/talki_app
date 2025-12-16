import org.gradle.kotlin.dsl.dependencies
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

dependencies {
    // Retrofit
    add("implementation", libs.findLibrary("retrofit").get())
    add("implementation", libs.findLibrary("retrofit.gson").get())

    // OkHttp
    add("implementation", libs.findLibrary("okhttp").get())
    add("implementation", libs.findLibrary("okhttp.logging").get())

    // Gson
    add("implementation", libs.findLibrary("gson").get())

    // Coroutines
    add("implementation", libs.findLibrary("coroutines.android").get())
    add("implementation", libs.findLibrary("coroutines.core").get())
}