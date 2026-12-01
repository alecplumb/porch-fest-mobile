import Shared
import SwiftUI

struct MapScreen: View {
    @Environment(AppRouter.self) private var router
    @State private var model = ScreenModel({ $0.mapViewModel() }, state: \.state)
    // The sheet's own state, kept in step with the view model's selection. Binding the sheet
    // straight to the view model would have SwiftUI read a value that arrives a moment late.
    @State private var sheet: PorchRoute?
    // Set by the sheet's "Open full page"; the push waits for the sheet to finish closing.
    @State private var openAfterSheet: PorchRoute?
    @State private var showsList = false

    var body: some View {
        let state = model.state
        let viewModel = model.viewModel

        Group {
            if showsList {
                PorchList(pins: state.pins) { router.openPorch($0, from: .map) }
            } else {
                FestivalMapView(
                    pins: state.pins,
                    selectedPorchId: state.selectedPorchId,
                    styleURL: AppEnvironment.current.sharedConfig.mapStyleUrl,
                    initialCenter: (FestivalMapDefaults.shared.latitude, FestivalMapDefaults.shared.longitude),
                    initialZoom: FestivalMapDefaults.shared.zoom,
                    onPinTap: { viewModel.selectPorch(porchId: $0) },
                    onMapTap: { viewModel.selectPorch(porchId: nil) }
                )
                .ignoresSafeArea(edges: .top)
            }
        }
        .navigationTitle("Map")
        .toolbar(.hidden, for: .navigationBar)
        // A map of unlabelled pins is nothing to VoiceOver, so the same porches are a tap away
        // as a list, for anyone who would rather read than pan.
        .safeAreaInset(edge: .top) {
            Picker("Show porches as", selection: $showsList) {
                Text("Map").tag(false)
                Text("List").tag(true)
            }
            .pickerStyle(.segmented)
            .padding(.horizontal)
            .padding(.vertical, 8)
            .background(.bar)
        }
        .onChange(of: state.selectedPorchId) { _, porchId in
            sheet = porchId.map(PorchRoute.init(porchId:))
        }
        .sheet(item: $sheet, onDismiss: sheetDismissed) { route in
            PorchSheet(porchId: route.porchId) {
                openAfterSheet = route
                sheet = nil
            }
        }
        .task { await model.observe() }
    }

    private func sheetDismissed() {
        model.viewModel.selectPorch(porchId: nil)
        if let route = openAfterSheet {
            openAfterSheet = nil
            router.openPorch(route.porchId, from: .map)
        }
    }
}

/// Every porch on the map as rows, for reading instead of panning.
private struct PorchList: View {
    let pins: [MapPin]
    let onOpen: (String) -> Void

    var body: some View {
        List(pins, id: \.porchId) { pin in
            Button {
                onOpen(pin.porchId)
            } label: {
                LabeledContent(pin.label, value: pin.performanceCount == 1 ? "1 set" : "\(pin.performanceCount) sets")
            }
            .foregroundStyle(.primary)
        }
        .listStyle(.plain)
        .overlay {
            if pins.isEmpty {
                ContentUnavailableView("No porches yet", systemImage: "map")
            }
        }
    }
}

private struct PorchSheet: View {
    let onOpenFullPage: () -> Void
    @State private var model: ScreenModel<PorchDetailViewModel, PorchDetailUiState>

    init(porchId: String, onOpenFullPage: @escaping () -> Void) {
        self.onOpenFullPage = onOpenFullPage
        _model = State(initialValue: ScreenModel({ $0.porchDetailViewModel(porchId: porchId) }, state: \.state))
    }

    var body: some View {
        let state = model.state

        ScrollView {
            VStack(alignment: .trailing, spacing: 12) {
                PorchDetailContent(state: state, showTitle: true)
                if !state.isMissing {
                    Button("Open full page", action: onOpenFullPage)
                }
            }
            .padding()
        }
        .presentationDetents([.medium, .large])
        // At half height the map behind stays live, so another pin can be tapped straight away.
        .presentationBackgroundInteraction(.enabled(upThrough: .medium))
        .task { await model.observe() }
    }
}

#if DEBUG
    #Preview("Porches as a list") {
        PorchList(pins: PreviewData.pins, onOpen: { _ in })
    }
#endif
