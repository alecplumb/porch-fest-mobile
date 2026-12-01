// Test support for anything built on :data: a fake backend, fixture snapshots and the real data layer over an in-memory database.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    id("porchfest.kmp")
}

kotlin {
    android { namespace = "org.towerporchfest.shared.data.testing" }

    sourceSets {
        commonMain.dependencies {
            api(project(":data"))
            api(libs.kotlinx.coroutines.test)
            api(libs.ktor.client.mock)
            api(libs.turbine)
        }
    }
}

kotlin {
    sourceSets {
        // JVM SQLite for the Android host tests; this module is only ever a test dependency.
        androidMain.dependencies { implementation(libs.sqldelight.sqlite.driver) }
        iosMain.dependencies { implementation(libs.sqldelight.native.driver) }
    }
}
