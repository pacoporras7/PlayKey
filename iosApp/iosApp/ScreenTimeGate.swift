import FamilyControls
import Shared
import SwiftUI

/** Shows Apple's picker for apps and categories when the parent asks for it from the Compose UI. */
final class PickerPresenter: ObservableObject {
    @Published var showing = false
    @Published var selection = ShieldStore.loadSelection()
}

/**
 * iOS side of PlayKey's [DeviceGate]: shared Kotlin code decides *when* play time is locked,
 * and this class uses Apple Screen Time to shield the games and social apps the parent chose.
 */
final class ScreenTimeGate: NSObject, DeviceGate {
    static let shared = ScreenTimeGate()

    let presenter = PickerPresenter()

    var mode: GateMode { GateMode.screenTime }

    var hasSystemPicker: Bool { true }

    func isReady() -> Bool {
        AuthorizationCenter.shared.authorizationStatus == .approved
    }

    func openSetup() {
        Task { @MainActor in
            try? await AuthorizationCenter.shared.requestAuthorization(for: .individual)
        }
    }

    func onLockChanged(enabled: Bool, unlockedUntilMillis: Int64) {
        ShieldStore.saveLock(enabled: enabled, unlockedUntilMillis: unlockedUntilMillis)
        ShieldStore.refresh()
        ShieldStore.scheduleRelock()
    }

    func installedApps() -> [GateApp] { [] }

    func blockedApps() -> Set<String> { [] }

    func setBlockedApps(ids: Set<String>) {}

    func openSystemPicker() {
        Task { @MainActor in
            if AuthorizationCenter.shared.authorizationStatus != .approved {
                try? await AuthorizationCenter.shared.requestAuthorization(for: .individual)
            }
            self.presenter.selection = ShieldStore.loadSelection()
            self.presenter.showing = true
        }
    }

    func blockedCount() -> Int32 {
        Int32(ShieldStore.blockedCount())
    }

    /** iOS cannot tell PlayKey which app is in front, so play time runs on the clock. */
    func effectiveUnlockedUntil(nowMillis: Int64) -> KotlinLong? { nil }

    /** The Screen Time shield explains the block itself. */
    func takeBlockedAttempt() -> String? { nil }

    /// Daily limits per kind of app are Android only for now.
    var supportsGroupLimits: Bool { false }

    func setGroupLimits(limits: [String: KotlinInt]) {}

    func usedTodayMinutes(group: String) -> Int32 { 0 }

    func takeLimitReached() -> String? { nil }
}
