import org.gradle.kotlin.dsl.dependencies
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

plugins {
    id("com.google.devtools.ksp")
}

dependencies {
    // Room
    add("implementation", libs.findLibrary("room.runtime").get())
    add("implementation", libs.findLibrary("room.ktx").get())
    add("ksp", libs.findLibrary("room.compiler").get())

    // Coroutines (for Flow support in Room)
    add("implementation", libs.findLibrary("coroutines.android").get())
    add("implementation", libs.findLibrary("coroutines.core").get())
}