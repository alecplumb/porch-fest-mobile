plugins {
    `kotlin-dsl`
}

dependencies {
    // Plugins a convention plugin applies are dependencies here.
    implementation(libs.kotlinter.gradle)
    implementation(libs.detekt.gradle)
    // What the conventions configure, but don't apply: each module applies the Android and Kotlin
    // plugins itself, from its own build's classpath, so compile against their APIs only.
    compileOnly(libs.android.gradle.api)
    compileOnly(libs.kotlin.gradle.plugin)
}
