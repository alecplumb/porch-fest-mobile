# Coroutines

The rules the Kotlin code follows. They apply to the
shared modules and the Android app alike.

1. **Scopes have owners.** A view model uses `viewModelScope`. Work that must outlive a
   screen runs in the app scope the graph provides
   (`SupervisorJob() + Dispatchers.Default + CoroutineName("app")` with a logging
   `CoroutineExceptionHandler`). Never `GlobalScope`, and no scope without an owner that
   cancels it or that is the app itself.

2. **A sync belongs to the app, not to a screen.** `SyncEngine` runs each sync in the app
   scope. `sync()` waits for the result and can be cancelled without stopping the sync;
   `requestSync()` does not wait. Callers that arrive during a sync share it. The apps ask for
   one at launch and on every return to the foreground, in one place each
   (`PorchFestApp` on Android, the root scene on iOS); screens only add pull to refresh.

3. **`runBlocking` only at process edges**, which today means nowhere outside a `main`.

4. **Cancellation is sacred.** A `catch (e: Exception)` around suspending code rethrows
   `CancellationException` first. No `runCatching` around suspending code: it catches
   cancellation.

5. **Blocking is allowed, on IO, and labelled.** SQLite and the HTTP call run on
   `Dispatchers.IO`. The dispatcher is a constructor parameter with that default so a test can
   pass its own; there is no dispatcher provider and nothing injects one.

6. **State out as flows, commands in as functions.** A view model exposes one
   `StateFlow<XUiState>` built with
   `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), XUiState())`, and plain
   functions for what the user does. A command that a caller needs to wait on has a suspending
   twin (`refresh()` and `awaitRefresh()`). Never `distinctUntilChanged()` directly on a
   `StateFlow`; it already is.

7. **Failures are values by the time they reach a screen.** `PorchFestApi` turns everything
   the HTTP stack throws into one `ApiException` with a `Kind` and a message written for the
   user. `SyncEngine` turns that into `SyncStatus.Failed`. A screen shows the message; it never
   sees an exception or its text.

8. **Opt-ins are local.** `@OptIn(...)` goes on the declaration that needs it, not in the build.

9. **Tests** use `runTest`, Turbine, the real data layer over in-memory SQLite and a fake
   server (`TestGraph` in `shared/data/testing`). No mocking library. A test passes its
   dispatcher to what it builds, and sets `Dispatchers.Main` when it builds a view model.
