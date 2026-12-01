import Shared
import SwiftUI

/// The home tab: festival art, the date, and the sponsors, laid out like the website's home page.
struct PorchHomeView: View {
    @State private var model = ScreenModel({ $0.homeViewModel() }, state: \.state)

    var body: some View {
        PorchHomeContent(state: model.state)
            .toolbar(.hidden, for: .navigationBar)
            .refreshable {
                // Kotlin objects may be used from any thread, which Swift has no way to know.
                nonisolated(unsafe) let viewModel = model.viewModel
                try? await viewModel.awaitRefresh()
            }
            .task { await model.observe() }
    }
}

/// The home tab without its view model, so it can be previewed.
private struct PorchHomeContent: View {
    let state: HomeUiState

    var body: some View {
        ScrollView {
            VStack(spacing: 0) {
                FestivalArt()
                DateBand()
                if state.sponsorGroups.isEmpty {
                    NoSponsorsYet(state: state)
                }
                ForEach(state.sponsorGroups, id: \.level) { group in
                    SponsorGroupView(group: group)
                }
            }
            .padding(.bottom, 24)
        }
    }
}

// The logo is navy line art, so it always sits on the website's beige, in light and dark mode.
private struct FestivalArt: View {
    // Grows with the user's text size, so the art keeps its place in a page of larger type.
    @ScaledMetric private var height = 300.0

    var body: some View {
        Image(.brandLogo)
            .resizable()
            .scaledToFit()
            .frame(height: height)
            .padding(24)
            .frame(maxWidth: .infinity)
            .background(Color(.brandBeige))
            .accessibilityLabel("\(FestivalInfo.shared.name): building community through music and art")
    }
}

private struct DateBand: View {
    var body: some View {
        VStack(spacing: 4) {
            Text(FestivalInfo.shared.location)
                .textCase(.uppercase)
                .font(.subheadline.weight(.heavy))
                .kerning(2)
                .foregroundStyle(Color(.brandGold))
            Text(FestivalInfo.shared.date)
                .font(.title)
                .foregroundStyle(.white)
            Text(FestivalInfo.shared.tagline)
                .textCase(.uppercase)
                .font(.caption)
                .foregroundStyle(.white)
                .multilineTextAlignment(.center)
        }
        .padding(.vertical, 20)
        .padding(.horizontal)
        .frame(maxWidth: .infinity)
        .background(Color(.brandIndigo))
        // One thing to VoiceOver: place, date and what it is.
        .accessibilityElement(children: .combine)
    }
}

/// Shown under the date until the first sync has brought the sponsors: progress, or why not.
private struct NoSponsorsYet: View {
    let state: HomeUiState

    var body: some View {
        Group {
            switch onEnum(of: state.sync) {
            case .syncing:
                ProgressView()
            case .failed(let failure):
                Text(failure.message)
                    .font(.callout)
                    .foregroundStyle(.secondary)
                    .multilineTextAlignment(.center)
            case .idle:
                EmptyView()
            }
        }
        .padding(32)
    }
}

private struct SponsorGroupView: View {
    let group: SponsorGroup
    @Environment(\.dynamicTypeSize) private var dynamicTypeSize

    var body: some View {
        // The top tier gets full-width logos; the others sit two to a row, or one to a row at
        // the largest text sizes, where a sponsor's name would not fit in half the width.
        let perRow = group.level == 0 || dynamicTypeSize.isAccessibilitySize ? 1 : 2
        let columns = Array(repeating: GridItem(.flexible(), spacing: 12), count: perRow)

        VStack(alignment: .leading, spacing: 12) {
            Text(group.title)
                .textCase(.uppercase)
                .font(.headline)
                .accessibilityAddTraits(.isHeader)
            LazyVGrid(columns: columns, spacing: 12) {
                ForEach(group.sponsors, id: \.id) { sponsor in
                    SponsorCard(sponsor: sponsor)
                }
            }
        }
        .padding(.horizontal)
        .padding(.top, 24)
    }
}

/// Sponsor logos are 2:1 artwork on white, so the card is always white, whatever the appearance.
private struct SponsorCard: View {
    let sponsor: Sponsor
    @Environment(\.openURL) private var openURL

    var body: some View {
        // A sponsor without a website is a picture, not a button that does nothing.
        if !sponsor.website.isEmpty, let website = URL(string: sponsor.website) {
            Button {
                openURL(website)
            } label: {
                card
            }
            .buttonStyle(.plain)
            .accessibilityLabel(sponsor.name)
            .accessibilityHint("Opens the sponsor's website")
        } else {
            card
                .accessibilityElement(children: .ignore)
                .accessibilityLabel(sponsor.name)
        }
    }

    private var card: some View {
        logo
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .aspectRatio(2, contentMode: .fit)
            .background(.white)
            .clipShape(.rect(cornerRadius: 16))
            .overlay(RoundedRectangle(cornerRadius: 16).strokeBorder(Color(.separator), lineWidth: 1))
    }

    @ViewBuilder private var logo: some View {
        if let url = sponsor.logoUrl.flatMap(URL.init(string:)) {
            AsyncImage(url: url) { phase in
                switch phase {
                case .success(let image):
                    image.resizable().scaledToFit()
                case .empty:
                    Color.white
                default:
                    // Couldn't be loaded (for example offline before it was ever cached): show the name.
                    name
                }
            }
        } else {
            name
        }
    }

    private var name: some View {
        Text(sponsor.name)
            .font(.subheadline.weight(.semibold))
            .foregroundStyle(Color(.brandIndigo))
            .multilineTextAlignment(.center)
            .padding(8)
    }
}

#if DEBUG
    #Preview("Sponsors") {
        PorchHomeContent(state: PreviewData.homeState)
    }

    #Preview("Offline, nothing saved") {
        PorchHomeContent(state: PreviewData.offlineHomeState)
    }
#endif
