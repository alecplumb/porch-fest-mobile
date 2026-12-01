// The Schedule tab: its view model and state.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    id("porchfest.kmp")
}

kotlin {
    android { namespace = "org.towerporchfest.shared.feature.schedule" }

    sourceSets {
        commonMain.dependencies {
            api(project(":data"))
            api(libs.androidx.lifecycle.viewmodel)
        }
        commonTest.dependencies {
            implementation(project(":data:testing"))
        }
    }
}
