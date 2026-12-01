// The Porch tab (festival art and sponsors) and the porch detail page: view models and their state.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    id("porchfest.kmp")
}

kotlin {
    android { namespace = "org.towerporchfest.shared.feature.porch" }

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
