// The lint baseline every Kotlin module applies. Both run as part of `check`.
//  - ktlint through kotlinter (lintKotlin), plus the Compose rule set: formatting and Compose
//    conventions. The rules live in .editorconfig at the repo root; formatKotlin rewrites what it can.
//  - detekt: complexity, likely bugs, coroutine and exception misuse. Its configuration, on top
//    of detekt's defaults, is config/detekt/detekt.yml at the repo root.
import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.artifacts.VersionCatalogsExtension

plugins {
    id("org.jmailen.kotlinter")
    id("dev.detekt")
}

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

dependencies {
    "ktlint"(libs.findLibrary("compose-rules-ktlint").get())
}

// Generated sources (SQLDelight, KSP) live under build/ and are not ours to format.
tasks.withType<org.jmailen.gradle.kotlinter.tasks.ConfigurableKtLintTask>().configureEach {
    exclude { it.file.path.contains("/build/") }
}

extensions.configure<DetektExtension> {
    // build-logic sits beside both builds, so the repo root is one level above either root project.
    config.setFrom(rootDir.resolve("../config/detekt/detekt.yml"))
    buildUponDefaultConfig = true
    // Every source set, whatever the module is: src/main, src/commonMain, src/iosMain, tests.
    source.setFrom(files("src"))
    parallel = true
}
tasks.withType<Detekt>().configureEach {
    // What the code is compiled for. Without it detekt takes the Gradle JVM (25), which it does not know.
    jvmTarget = "17"
    // Formatting belongs to ktlint; detekt reports to the console and to HTML for a browser.
    reports { html.required.set(true); sarif.required.set(false) }
}
