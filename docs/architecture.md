# Architecture

## What is shared and what is native

The shared build holds everything that does not draw pixels. Each app holds its UI, its map
engine, and its environment settings. Both are split into small Gradle modules; a `:x:di`
module beside a module holds only its dependency-injection contributions (see [DI.md](DI.md)).

    shared/   Kotlin Multiplatform modules (Android, iOS)
      core/model        Porch, ScheduleItem, MapPin, AppConfig, time formatting
      core/viewmodel    ViewModelEntry and the factory built from the contributed set
      data              PorchFestApi (Ktor), SQLDelight database, SyncEngine (writes),
                        EventRepository (reads)
      data/testing      Fake backend, fixtures and an in-memory data layer for tests
      feature/porch     HomeViewModel, PorchDetailViewModel
      feature/schedule  ScheduleViewModel
      feature/map       MapViewModel
      ios               The "Shared" framework, IosComponent, SharedApp, ViewModelOwner

    android/  Jetpack Compose                      ios/  SwiftUI
      app               graph, navigation, tabs      Screens/
      core/ui           theme, injectedViewModel     Map/  FestivalMapView + MapLibre
      core/map          FestivalMap + MapLibre
      feature/{porch,schedule,map,more}  screens

    build-logic/   Convention plugins (porchfest.lint, .android, .kmp, .inject) for both builds
    gradle/        The one version catalog both builds read

View models are shared. Each one exposes a single `StateFlow` of an immutable UI state plus
functions for user actions. Android collects it with `collectAsStateWithLifecycle`; on iOS a
`ScreenModel` (an `@Observable` object held in `@State`) owns the view model for one screen and
follows the flow as an `AsyncSequence` from the view's `.task`, which
[SKIE](https://skie.touchlab.co) makes possible.

## iOS app

SwiftUI, iOS 18 or later, Swift 6 language mode with the main actor as the default isolation
and warnings treated as errors. `AppRouter` holds the selected tab and each tab's navigation
path, so anything that can build a route can put the app on a screen. A screen is a thin view
that owns a `ScreenModel` plus a content view that takes plain state and can be previewed; the
previews and the unit tests share `Support/PreviewData.swift`. Unit tests use Swift Testing;
UI tests use XCTest. Formatting is checked by swift-format (`ios/.swift-format`).

Kotlin objects reach Swift as non-`Sendable` classes. They are safe to use from any thread, and
the two places Swift needs telling so (`ScreenModel.swift`, pull to refresh) say it with
`nonisolated(unsafe)` and a comment.

## Offline sync

The backend returns the whole festival in one response, `GET /api/mobile/v1/snapshot`, with an
`ETag` header.

1. `SyncEngine.sync()` sends the saved ETag as `If-None-Match`.
2. On `304 Not Modified` nothing is downloaded and only the "last updated" time changes.
3. On `200` every table is emptied and refilled inside one database transaction. Replacing
   everything is what removes performances that were deleted on the server; the backend keeps
   no record of deletions to sync from.
4. On failure the saved data stays as it was and the UI shows when it was last updated.

The apps sync at launch, when they return to the foreground (each from one place: `PorchFestApp`
on Android, `RootView` on iOS), and on pull to refresh. Screens
never read the network: they observe `EventRepository` flows over the database, which re-emit
after a sync.

The database is a cache of the server. If its schema changes, add a SQLDelight migration or
bump the database file name and let the next sync refill it.

The backend stores performance times without a date. The shared module keeps them as minutes
since midnight and treats an end time earlier than the start as the following day.

The snapshot carries a `schema_version`. A build refuses a version newer than it understands
and asks the user to update, so the backend can change the format without corrupting old apps.

## Sponsors

The home tab lists sponsors by tier, like the website's home page. The list comes from the
snapshot's top-level `sponsors` array and is stored with everything else. A backend that does
not send that array still attaches a sponsor to each sponsored porch, and `SyncEngine` builds
the list from those instead; that fallback misses sponsors with no porch on the map.
`SyncEngine.insertSponsors` is the only code that knows there are two sources.

Logos are loaded from the backend's URLs when shown (Coil on Android, `AsyncImage` on iOS) and
cached by those libraries; iOS enlarges the shared `URLCache` at launch so they are kept. A logo that has never been loaded shows the sponsor's name when the
phone is offline.

## Maps

Both apps use MapLibre with [OpenFreeMap](https://openfreemap.org) tiles: open source, no API
key, no usage billing. Only the basemap needs a connection; pins come from the local database.
Downloading the festival area for offline use is planned and not built yet.

MapLibre is confined to one directory per app (`android/core/map/.../map/maplibre/`,
`ios/PorchFest/Map/MapLibre/`). The rest of each app uses a wrapper with its own types
(`FestivalMap`, `FestivalMapView`): pins in, taps out. Switching to Google Maps or MapKit means
writing one new file behind that wrapper.

## Dependency injection

kotlin-inject with kotlin-inject-anvil: compile-time, so a missing binding fails the build.
Each app merges the contributions of the `:di` modules it depends on into one component
(`AppComponent` on Android, `IosComponent` on iOS). Android gets view models with
`injectedViewModel()`; Swift goes through `SharedApp.start` and `ViewModelOwner`, which hands
out view models and clears them when a screen goes away. Rules and layout are in [DI.md](DI.md).

## Configuration

The shared module contains no URLs. Each app builds an `AppConfig` (base URL, environment name,
map style URL) from its own build settings and passes it to its DI component. Debug builds use the
local backend and release builds use production; see the README.

Debug builds have a Debug Settings screen (More tab) on both platforms. It is a separate screen
in each app, not shared UI, so each can add platform-specific developer settings; today it only
displays the `AppConfig` in use.

## Brand

Colours come from the website's stylesheet: indigo `#212133`, slate blue `#6F91A5`, gold
`#F2B814`, beige `#EBE2D8`. Android defines them in `theme/Color.kt` and `res/values/colors.xml`,
iOS in colour sets in `Assets.xcassets`. The website has no dark mode; the apps' dark themes are
built on the indigo. The festival logo is navy line art, so it is always shown on beige.

## Splitting into separate repos

The three directories are joined by two links, each one line:

- `android/settings.gradle.kts` has `includeBuild("../shared")`, which makes Gradle build the
  `org.towerporchfest.mobile…` modules from source. Remove it and the same dependencies are
  fetched from a Maven repository that `shared` publishes to.
- `ios/scripts/build-shared-framework.sh` runs `shared`'s Gradle build from an Xcode build
  phase. Replace it with a Swift package dependency on an XCFramework that `shared` publishes.

`shared/` and `android/` each have their own Gradle wrapper, and both read the convention
plugins in `build-logic/` and the version catalog in `gradle/libs.versions.toml`. A build that
moves to its own repository takes a copy of those two with it.

## Versions

Kotlin's tested range decides the Android Gradle Plugin and Gradle versions. Before upgrading
Kotlin, AGP, Gradle or SKIE, check the
[Kotlin Multiplatform compatibility guide](https://kotlinlang.org/docs/multiplatform/multiplatform-compatibility-guide.html)
and the [SKIE releases](https://github.com/touchlab/SKIE/releases): SKIE supports each Kotlin
version explicitly, so a Kotlin upgrade waits for a matching SKIE release.
