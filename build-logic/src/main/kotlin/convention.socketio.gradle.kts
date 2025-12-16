import org.gradle.kotlin.dsl.dependencies
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

dependencies {
    // Socket.io client
    add("implementation", libs.findLibrary("socketio.client").get())

    // Coroutines (needed for Flow support)
    add("implementation", libs.findLibrary("coroutines.android").get())
    add("implementation", libs.findLibrary("coroutines.core").get())
}