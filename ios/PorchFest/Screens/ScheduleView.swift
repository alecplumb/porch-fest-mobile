import Shared
import SwiftUI

struct ScheduleView: View {
    @State private var model = ScreenModel({ $0.scheduleViewModel() }, state: \.state)
    // The search field's own text. Binding the field straight to the view model's state would
    // feed each keystroke back through an asynchronous flow, which can drop characters.
    @State private var searchText = ""

    var body: some View {
        let state = model.state

        ScheduleList(state: state) { genre in
            model.viewModel.selectGenre(genre: state.selectedGenre == genre ? nil : genre)
        }
        .navigationTitle("Schedule")
        .searchable(text: $searchText, prompt: "Bands, porches, streets")
        .onChange(of: searchText) { _, text in model.viewModel.setSearch(text: text) }
        // The spinner stays until the sync has finished, not just until it has been asked for.
        .refreshable {
            // Kotlin objects may be used from any thread, which Swift has no way to know.
            nonisolated(unsafe) let viewModel = model.viewModel
            try? await viewModel.awaitRefresh()
        }
        .task { await model.observe() }
    }
}

/// The schedule without its view model, so it can be previewed.
private struct ScheduleList: View {
    let state: ScheduleUiState
    let onGenreTap: (Genre) -> Void

    var body: some View {
        List {
            // Filters and sync status scroll with the list, under the navigation title and search field.
            Section {
                GenreChips(genres: state.genres, selected: state.selectedGenre, onTap: onGenreTap)
                    .listRowInsets(EdgeInsets())
                SyncBanner(state: state)
            }
            .listRowSeparator(.hidden)

            ForEach(state.sections, id: \.startMinute) { section in
                Section(section.title) {
                    ForEach(section.items, id: \.performanceId) { item in
                        NavigationLink(value: PorchRoute(porchId: item.porchId)) {
                            ScheduleRow(item: item)
                        }
                    }
                }
            }
        }
        .listStyle(.plain)
        .overlay {
            if state.sections.isEmpty {
                EmptyScheduleView(state: state)
            }
        }
    }
}

private struct ScheduleRow: View {
    let item: ScheduleItem

    var body: some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(item.timeRange)
                .font(.caption)
                .foregroundStyle(.secondary)
            Text(item.performerName)
                .font(.headline)
            Text(item.porchLabel)
                .font(.subheadline)
            if !item.genres.isEmpty {
                Text(item.genres)
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }
        }
        .padding(.vertical, 2)
    }
}

private struct GenreChips: View {
    let genres: [Genre]
    let selected: Genre?
    let onTap: (Genre) -> Void

    var body: some View {
        if !genres.isEmpty {
            ScrollView(.horizontal) {
                HStack(spacing: 8) {
                    ForEach(genres, id: \.id) { genre in
                        // A toggle, so VoiceOver announces it as selected or not without help.
                        Toggle(genre.name, isOn: Binding(get: { selected == genre }, set: { _ in onTap(genre) }))
                            .toggleStyle(.button)
                            .buttonStyle(.bordered)
                            .buttonBorderShape(.capsule)
                    }
                }
                .padding(.horizontal)
                .padding(.vertical, 8)
            }
            .scrollIndicators(.hidden)
        }
    }
}

/// What the line under the filters says: when the schedule was last updated, or why it wasn't.
struct SyncMessage: Equatable {
    let text: String
    let isError: Bool

    init?(state: ScheduleUiState) {
        let lastSynced = state.lastSyncedAtEpochMillis.map { Self.format(epochMillis: $0.int64Value) }
        switch onEnum(of: state.sync) {
        case .failed(let failure):
            if let lastSynced {
                self.init(text: "Couldn't update. Showing the schedule saved \(lastSynced).", isError: true)
            } else {
                // Written for the user by the shared code; never an exception's own text.
                self.init(text: failure.message, isError: true)
            }
        case .idle, .syncing:
            guard let lastSynced else { return nil }
            self.init(text: "Updated \(lastSynced)", isError: false)
        }
    }

    private init(text: String, isError: Bool) {
        self.text = text
        self.isError = isError
    }

    private static func format(epochMillis: Int64) -> String {
        Date(timeIntervalSince1970: TimeInterval(epochMillis) / 1000)
            .formatted(date: .abbreviated, time: .shortened)
    }
}

private struct SyncBanner: View {
    let state: ScheduleUiState

    var body: some View {
        if let message = SyncMessage(state: state) {
            Text(message.text)
                .font(.caption)
                .foregroundStyle(message.isError ? Color.red : Color.secondary)
                .frame(maxWidth: .infinity, alignment: .leading)
        }
    }
}

private struct EmptyScheduleView: View {
    let state: ScheduleUiState

    var body: some View {
        if state.isRefreshing {
            ProgressView("Loading the schedule…")
        } else if state.hasNoData {
            ContentUnavailableView(
                "No schedule yet",
                systemImage: "wifi.slash",
                description: Text("Pull down to try again once you're online.")
            )
        } else if state.isFiltered {
            ContentUnavailableView.search
        } else {
            ContentUnavailableView("No performances have been scheduled yet", systemImage: "calendar")
        }
    }
}

#if DEBUG
    #Preview("Schedule") {
        NavigationStack {
            ScheduleList(state: PreviewData.scheduleState, onGenreTap: { _ in })
                .navigationTitle("Schedule")
        }
    }

    #Preview("Offline, nothing saved") {
        ScheduleList(state: PreviewData.offlineScheduleState, onGenreTap: { _ in })
    }
#endif
