// DI contributions for :feature:map.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.ksp)
    id("porchfest.kmp")
    id("porchfest.inject")
}

kotlin {
    android { namespace = "org.towerporchfest.shared.feature.map.di" }

    sourceSets {
        commonMain.dependencies {
            api(project(":feature:map"))
            api(project(":core:viewmodel"))
        }
    }
}
