import Shared
import Testing

@testable import PorchFest

@MainActor
struct PresentationTests {
    @Test func `a pin carries the porch number as text and empty when there is none`() {
        let pins = PreviewData.pins.map(FestivalPin.init)

        #expect(pins.map(\.number) == ["7", ""])
        #expect(pins[0].sponsored)
        #expect(pins[0].porchId == "porch-blue")
        #expect(pins[1].latitude == 36.76)
    }

    @Test func `a synced schedule says when it was updated`() throws {
        let message = try #require(SyncMessage(state: PreviewData.scheduleState))

        #expect(message.text.hasPrefix("Updated "))
        #expect(!message.isError)
    }

    @Test func `a failed first sync shows the shared code's message and nothing else`() throws {
        let message = try #require(SyncMessage(state: PreviewData.offlineScheduleState))

        #expect(message.text == "Can't reach the server. Check your connection.")
        #expect(message.isError)
    }

    @Test func `a failed later sync says the saved schedule is showing`() throws {
        let saved = PreviewData.scheduleState
        let state = ScheduleUiState(
            sections: saved.sections, genres: saved.genres, search: "", selectedGenre: nil,
            sync: PreviewData.offline, lastSyncedAtEpochMillis: saved.lastSyncedAtEpochMillis
        )

        let message = try #require(SyncMessage(state: state))

        #expect(message.text.hasPrefix("Couldn't update. Showing the schedule saved "))
        #expect(message.isError)
    }

    @Test func `nothing synced and nothing wrong says nothing`() {
        let state = ScheduleUiState(
            sections: [], genres: [], search: "", selectedGenre: nil, sync: SyncStatusIdle.shared, lastSyncedAtEpochMillis: nil
        )

        #expect(SyncMessage(state: state) == nil)
    }
}
