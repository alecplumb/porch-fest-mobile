// DI contributions for :core:viewmodel: the factory, built from every contributed entry.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.ksp)
    id("porchfest.kmp")
    id("porchfest.inject")
}

kotlin {
    android { namespace = "org.towerporchfest.shared.core.viewmodel.di" }

    sourceSets {
        commonMain.dependencies {
            api(project(":core:viewmodel"))
        }
    }
}
