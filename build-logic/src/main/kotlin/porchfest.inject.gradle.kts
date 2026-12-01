// Dependency injection for a module that takes part in the graph: kotlin-inject and
// kotlin-inject-anvil. The module applies KSP itself (`alias(libs.plugins.ksp)`, before this);
// this adds the runtimes and both processors, once per target in a multiplatform module because
// KSP generates per target. A :di module contributes (@ContributesTo) and an app merges
// (@MergeComponent); anvil's processor has to run in both. See docs/DI.md.
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
fun lib(name: String) = libs.findLibrary(name).get()
val runtimes = listOf("kotlin-inject-runtime", "kotlin-inject-anvil-runtime", "kotlin-inject-anvil-runtime-optional")
val processors = listOf("kotlin-inject-compiler", "kotlin-inject-anvil-compiler")

pluginManager.withPlugin("org.jetbrains.kotlin.multiplatform") {
    // api, not implementation: a component interface is part of the module's surface, and the
    // module that merges it needs the annotations it carries.
    extensions.configure<KotlinMultiplatformExtension> { sourceSets.commonMain.dependencies { runtimes.forEach { api(lib(it)) } } }
    pluginManager.withPlugin("com.google.devtools.ksp") {
        // Whichever of these targets the module has; the iOS framework module has no Android one.
        for (target in listOf("kspAndroid", "kspIosArm64", "kspIosSimulatorArm64")) {
            configurations.matching { it.name == target }.configureEach { processors.forEach { project.dependencies.add(target, lib(it)) } }
        }
    }
}

pluginManager.withPlugin("com.android.base") {
    if (!pluginManager.hasPlugin("org.jetbrains.kotlin.multiplatform")) {
        dependencies { runtimes.forEach { "implementation"(lib(it)) } }
        pluginManager.withPlugin("com.google.devtools.ksp") { dependencies { processors.forEach { "ksp"(lib(it)) } } }
    }
}
