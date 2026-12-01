import Observation
import Shared

/// Owns one shared (Kotlin) view model for a SwiftUI screen and mirrors its state.
///
/// Keep it in `@State` and call `observe()` from the view's `.task`: the task follows the
/// view model's `StateFlow` while the screen is visible and stops when it is not. When SwiftUI
/// discards the screen this object is deallocated and the view model's coroutines are cancelled,
/// the same way Android clears a view model when its screen leaves the back stack.
///
/// The view model is created on first use, not in `init`. SwiftUI evaluates a `@State` default
/// every time it rebuilds the view struct and keeps only the first, so a copy that is thrown
/// away never touches Kotlin.
@Observable
final class ScreenModel<ViewModel: AnyObject, UiState: AnyObject> {
    @ObservationIgnored private let scope = ViewModelScope()
    @ObservationIgnored private let make: (ViewModelOwner) -> ViewModel
    @ObservationIgnored private let flow: (ViewModel) -> SkieSwiftStateFlow<UiState>
    @ObservationIgnored private var created: ViewModel?
    private var latest: UiState?

    init(_ make: @escaping (ViewModelOwner) -> ViewModel, state flow: @escaping (ViewModel) -> SkieSwiftStateFlow<UiState>) {
        self.make = make
        self.flow = flow
    }

    var viewModel: ViewModel {
        if let created { return created }
        let viewModel = make(scope.owner)
        created = viewModel
        return viewModel
    }

    /// The latest state: the flow's current value until `observe()` has delivered one.
    var state: UiState { latest ?? flow(viewModel).value }

    /// Follows the view model's state until the calling task is cancelled.
    func observe() async {
        for await next in flow(viewModel) {
            latest = next
        }
    }

    // Written out, though it does nothing: the deinit Swift 6.3 would otherwise synthesise for
    // this generic class crashes the optimiser in Release builds ("EarlyPerfInliner"). The
    // cleanup itself is in ViewModelScope's deinit.
    deinit {}
}

/// Clears the screen's view models when the screen model that holds it goes away.
///
/// A class of its own because a `deinit` is not on the main actor and so cannot read
/// `ScreenModel`'s state. This class is not isolated to any actor, which is sound because Kotlin
/// objects may be used from any thread.
private nonisolated final class ViewModelScope {
    nonisolated(unsafe) let owner = ViewModelOwner()

    deinit {
        owner.clear()
    }
}
