// DI contributions for :data, including the per-platform HTTP engine and SQL driver.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.ksp)
    id("porchfest.kmp")
    id("porchfest.inject")
}

kotlin {
    android { namespace = "org.towerporchfest.shared.data.di" }

    sourceSets {
        commonMain.dependencies {
            api(project(":data"))
            implementation(libs.kermit)
        }
    }
}

kotlin {
    sourceSets {
        androidMain.dependencies {
            implementation(libs.ktor.client.okhttp)
            implementation(libs.sqldelight.android.driver)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
            implementation(libs.sqldelight.native.driver)
        }
    }
}
