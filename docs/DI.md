# Dependency injection

kotlin-inject with kotlin-inject-anvil, through KSP. The graph is checked by the compiler:
a missing binding fails the build (`Cannot find an @Inject constructor or provider for …`),
not a screen at runtime. This replaced Koin, which resolved at runtime and needed a test to
resolve every entry point.

## Layout

- A module that takes part in the graph has a sibling `:x:di` module holding only
  `@ContributesTo(AppScope::class) interface XComponent` with `@Provides` functions. The module
  beside it has no DI annotations and its classes take plain constructor arguments.
- An app's graph is the `:di` modules it depends on, merged:
  - Android: `AppComponent` in `android/app` (`@MergeComponent`, created in `PorchFestApp`).
  - iOS: `IosComponent` in `shared/ios`, created by `SharedApp.start(config)`.
- Per-platform bindings (the Ktor engine, the SQL driver) are contributed from `androidMain`
  and `iosMain` of `shared/data/di`, so each app merges only its own.
- `porchfest.inject` (build-logic) adds the runtimes and both KSP processors. A module applies
  `alias(libs.plugins.ksp)` and then `id("porchfest.inject")`.

## Rules

- Everything with state or a thread is `@SingleIn(AppScope::class)`.
- No `@Provides` starts anything. Building the graph has no side effects.
- Qualifiers only where two values share a type; prefer a named wrapper type or a provided lambda.
- Tests construct classes by hand (`TestGraph` in `shared/data/testing`). If a change forces a
  test through a component, the change is wrong.
- What an app asks the graph for is an abstract member of its component, and nothing else is.

## View models

A feature's `:di` module contributes `@Provides @IntoSet ViewModelEntry` per view model.
`shared/core/viewmodel/di` turns the set into one `ViewModelProvider.Factory`. Both apps use it:

- Android: `MainActivity` provides it as `LocalViewModelFactory`; a composable asks with
  `injectedViewModel<XViewModel>()`.
- iOS: `ViewModelOwner` (one per SwiftUI screen) resolves through the same factory and clears
  its store when the screen goes away.

A view model with a runtime argument reads it from the creation extras
(`PorchDetailViewModel.PorchId`), so the graph never sees the argument.

## What the spike established (2026-12-01)

Kotlin 2.4.21, KSP 2.3.14, kotlin-inject 0.9.0, kotlin-inject-anvil 0.1.7, SKIE 0.10.16.

1. KSP runs once per target in a multiplatform module (`kspAndroid`, `kspIosArm64`,
   `kspIosSimulatorArm64`) and coexists with SKIE in the framework module.
2. An iOS `@MergeComponent` merges contributions from other Gradle modules. Generated code is
   per target, so shared `iosMain` code reaches the component through an
   `@MergeComponent.CreateComponent expect fun`, not `::class.create()`.
3. The Android app, a separate Gradle build, merges contributions from the shared build's
   `:di` modules through `includeBuild` substitution. Several modules are named `di`, so each
   module's group carries its parent path (`org.towerporchfest.mobile.feature.porch:di`).
