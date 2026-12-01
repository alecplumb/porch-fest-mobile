// DI contributions for :feature:porch.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.ksp)
    id("porchfest.kmp")
    id("porchfest.inject")
}

kotlin {
    android { namespace = "org.towerporchfest.shared.feature.porch.di" }

    sourceSets {
        commonMain.dependencies {
            api(project(":feature:porch"))
            api(project(":core:viewmodel"))
        }
    }
}
