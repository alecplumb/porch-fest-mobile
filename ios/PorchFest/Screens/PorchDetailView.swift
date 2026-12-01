import Shared
import SwiftUI

struct PorchDetailView: View {
    @State private var model: ScreenModel<PorchDetailViewModel, PorchDetailUiState>

    init(porchId: String) {
        _model = State(initialValue: ScreenModel({ $0.porchDetailViewModel(porchId: porchId) }, state: \.state))
    }

    var body: some View {
        let state = model.state

        ScrollView {
            PorchDetailContent(state: state, showTitle: false)
                .padding()
        }
        .navigationTitle(state.porch?.label ?? "")
        .navigationBarTitleDisplayMode(.inline)
        .task { await model.observe() }
    }
}

/// Porch details without any screen chrome, so the map's sheet can show the same content.
struct PorchDetailContent: View {
    let state: PorchDetailUiState
    let showTitle: Bool

    var body: some View {
        if let porch = state.porch {
            details(of: porch)
        } else if state.isMissing {
            // A sync took this porch off the schedule while its page was open or linked to.
            ContentUnavailableView(
                "No longer on the schedule",
                systemImage: "mappin.slash",
                description: Text("This porch was removed after the schedule was last updated.")
            )
        } else {
            ProgressView()
                .frame(maxWidth: .infinity)
                .padding(32)
        }
    }

    private func details(of porch: Porch) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            if showTitle {
                Text(porch.label)
                    .font(.title2.bold())
                    .accessibilityAddTraits(.isHeader)
            }
            Text([porch.streetAddress, porch.city].filter { !$0.isEmpty }.joined(separator: ", "))
                .font(.subheadline)
                .foregroundStyle(.secondary)

            if !porch.amenities.isEmpty {
                Text(porch.amenities.map(\.label).joined(separator: " · "))
                    .font(.footnote)
            }
            if !porch.details.isEmpty {
                Text(porch.details)
            }
            if let sponsor = porch.sponsorName {
                Text("Sponsored by \(sponsor)").font(.footnote.weight(.semibold))
            }

            Text("Performances")
                .font(.headline)
                .padding(.top, 4)
                .accessibilityAddTraits(.isHeader)
            if state.performances.isEmpty {
                Text("No performances scheduled here.").foregroundStyle(.secondary)
            }
            ForEach(state.performances, id: \.performanceId) { performance in
                Divider()
                PerformanceBlock(performance: performance)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}

private struct PerformanceBlock: View {
    let performance: PorchPerformance

    var body: some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(performance.timeRange).font(.caption).foregroundStyle(.secondary)
            Text(performance.performerName).font(.subheadline.weight(.semibold))
            if !performance.genres.isEmpty {
                Text(performance.genres).font(.caption).foregroundStyle(.secondary)
            }
            if !performance.performerBio.isEmpty {
                Text(performance.performerBio).font(.callout)
            }
        }
        // Read as one item: when, who, what they play.
        .accessibilityElement(children: .combine)
    }
}

#if DEBUG
    #Preview("Porch") {
        ScrollView { PorchDetailContent(state: PreviewData.porchState, showTitle: true).padding() }
    }

    #Preview("Removed by a sync") {
        PorchDetailContent(state: PreviewData.missingPorchState, showTitle: true)
    }
#endif
