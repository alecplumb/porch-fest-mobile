// The lint baseline every Kotlin module applies: ktlint through kotlinter, whose lintKotlin task
// runs as part of `check`, plus the Compose rule set. The rules live in .editorconfig at the
// repo root; formatKotlin rewrites what it can.
import org.gradle.api.artifacts.VersionCatalogsExtension

plugins {
    id("org.jmailen.kotlinter")
}

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

dependencies {
    "ktlint"(libs.findLibrary("compose-rules-ktlint").get())
}

// Generated sources (SQLDelight, KSP) live under build/ and are not ours to format.
tasks.withType<org.jmailen.gradle.kotlinter.tasks.ConfigurableKtLintTask>().configureEach {
    exclude { it.file.path.contains("/build/") }
}
