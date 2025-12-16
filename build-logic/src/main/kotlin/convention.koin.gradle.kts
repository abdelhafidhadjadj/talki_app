import org.gradle.kotlin.dsl.dependencies
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

dependencies {
    // Koin
    add("implementation", libs.findLibrary("koin.android").get())
    add("implementation", libs.findLibrary("koin.compose").get())
}