// The offline data layer: the snapshot API, the SQLDelight cache, the sync engine and the read-side repository.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.sqldelight)
    id("porchfest.kmp")
}

kotlin {
    android { namespace = "org.towerporchfest.shared.data" }

    sourceSets {
        commonMain.dependencies {
            api(project(":core:model"))
            api(libs.kotlinx.coroutines.core)
            api(libs.ktor.client.core)
            api(libs.sqldelight.runtime)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.sqldelight.coroutines)
            implementation(libs.kermit)
        }
        commonTest.dependencies {
            implementation(project(":data:testing"))
        }
    }
}

sqldelight {
    databases {
        create("PorchFestDatabase") {
            packageName.set("org.towerporchfest.data.local")
        }
    }
}
