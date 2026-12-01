// DI contributions for :feature:schedule.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.ksp)
    id("porchfest.kmp")
    id("porchfest.inject")
}

kotlin {
    android { namespace = "org.towerporchfest.shared.feature.schedule.di" }

    sourceSets {
        commonMain.dependencies {
            api(project(":feature:schedule"))
            api(project(":core:viewmodel"))
        }
    }
}
