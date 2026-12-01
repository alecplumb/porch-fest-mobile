#if DEBUG
    import Shared

    /// Made-up festival data for previews and tests, built from the shared Kotlin types the screens
    /// take. Never real data, and compiled into debug builds only.
    enum PreviewData {
        static let genres = [
            Genre(id: 1, name: "Rock", slug: "rock"),
            Genre(id: 2, name: "Folk", slug: "folk"),
            Genre(id: 3, name: "Jazz", slug: "jazz"),
        ]

        static let schedule = [
            item(
                "perf-1", start: 13 * 60, end: 13 * 60 + 45, performer: "The Olives", genres: "Rock, Folk", porch: "Blue Porch", number: 7),
            item("perf-2", start: 13 * 60, end: 14 * 60, performer: "Solo Sam", genres: "", porch: "", number: nil),
            item("perf-3", start: 23 * 60 + 30, end: 24 * 60 + 30, performer: "Night Owls", genres: "Jazz", porch: "", number: nil),
        ]

        static let scheduleState = ScheduleUiState(
            sections: [
                ScheduleSection(startMinute: 13 * 60, title: "1:00 PM", items: Array(schedule.prefix(2))),
                ScheduleSection(startMinute: 23 * 60 + 30, title: "11:30 PM", items: Array(schedule.suffix(1))),
            ],
            genres: genres,
            search: "",
            selectedGenre: genres[1],
            sync: SyncStatusIdle.shared,
            lastSyncedAtEpochMillis: 1_800_000_000_000
        )

        static let offline = SyncStatusFailed(kind: .unreachable, message: "Can't reach the server. Check your connection.")

        static let offlineScheduleState = ScheduleUiState(
            sections: [], genres: [], search: "", selectedGenre: nil, sync: offline, lastSyncedAtEpochMillis: nil
        )

        static let sponsors = [
            Sponsor(id: "1", name: "Valley Radio", level: 0, website: "https://example.com", logoUrl: nil, porchId: nil),
            Sponsor(id: "2", name: "Tower Yoga", level: 2, website: "", logoUrl: nil, porchId: "porch-blue"),
            Sponsor(id: "3", name: "Alpha Print", level: 2, website: "https://example.com", logoUrl: nil, porchId: nil),
        ]

        static let homeState = HomeUiState(
            sponsorGroups: [
                SponsorGroup(level: 0, title: "Event Sponsor", sponsors: Array(sponsors.prefix(1))),
                SponsorGroup(level: 2, title: "Platinum Sponsors", sponsors: Array(sponsors.suffix(2))),
            ],
            sync: SyncStatusIdle.shared
        )

        static let offlineHomeState = HomeUiState(sponsorGroups: [], sync: offline)

        static let porch = Porch(
            id: "porch-blue", slug: "blue-porch", name: "Blue Porch", number: 7,
            details: "Shady front yard with room for chairs. Lemonade stand run by the kids next door.",
            streetAddress: "123 Olive Ave", city: "Fresno", latitude: 36.765, longitude: -119.805, imageUrl: nil,
            sponsorName: "Tower Yoga", sponsorLogoUrl: nil, amenities: [.parking, .restroom, .drinkingWater]
        )

        static let porchState = PorchDetailUiState(
            isLoading: false,
            porch: porch,
            performances: [
                PorchPerformance(
                    performanceId: "perf-1", startMinute: 13 * 60, endMinute: 13 * 60 + 45, performerName: "The Olives",
                    performerBio: "Two guitars and a kick drum.", performerLink: "", performerImageUrl: nil, genres: "Rock, Folk"
                )
            ]
        )

        static let missingPorchState = PorchDetailUiState(isLoading: false, porch: nil, performances: [])

        static let pins = [
            MapPin(
                porchId: "porch-blue", label: "#7 Blue Porch", number: 7, latitude: 36.765, longitude: -119.805, performanceCount: 1,
                sponsored: true),
            MapPin(
                porchId: "porch-plain", label: "9 Wishon Ave", number: nil, latitude: 36.76, longitude: -119.8, performanceCount: 2,
                sponsored: false),
        ]

        private static func item(
            _ id: String, start: Int32, end: Int32, performer: String, genres: String, porch: String, number: Int32?
        ) -> ScheduleItem {
            ScheduleItem(
                performanceId: id, startMinute: start, endMinute: end, performerName: performer, performerImageUrl: nil,
                genres: genres, porchId: porch.isEmpty ? "porch-plain" : "porch-blue", porchName: porch,
                porchNumber: number.map(KotlinInt.init(int:)), streetAddress: porch.isEmpty ? "9 Wishon Ave" : "123 Olive Ave"
            )
        }
    }
#endif
