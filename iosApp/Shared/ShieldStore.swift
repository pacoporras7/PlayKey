import DeviceActivity
import FamilyControls
import Foundation
import ManagedSettings

/**
 * Everything the app and the Device Activity extension share: what the parent chose to block,
 * whether play time is locked, and the Screen Time shield itself.
 *
 * The values live in the App Group so the extension can re-apply the shield when play time
 * runs out, even if PlayKey is not open.
 */
enum ShieldStore {
    static let activity = DeviceActivityName("playkey.playtime")

    private static let selectionKey = "selection"
    private static let enabledKey = "lockEnabled"
    private static let untilKey = "unlockedUntil"

    private static var defaults: UserDefaults {
        let group = Bundle.main.object(forInfoDictionaryKey: "PlayKeyAppGroup") as? String ?? ""
        return UserDefaults(suiteName: group) ?? .standard
    }

    private static let store = ManagedSettingsStore()

    // MARK: - What to block

    static func loadSelection() -> FamilyActivitySelection {
        guard let data = defaults.data(forKey: selectionKey),
              let selection = try? JSONDecoder().decode(FamilyActivitySelection.self, from: data)
        else { return FamilyActivitySelection() }
        return selection
    }

    static func saveSelection(_ selection: FamilyActivitySelection) {
        if let data = try? JSONEncoder().encode(selection) {
            defaults.set(data, forKey: selectionKey)
        }
    }

    static func blockedCount() -> Int {
        let selection = loadSelection()
        return selection.applicationTokens.count + selection.categoryTokens.count + selection.webDomainTokens.count
    }

    // MARK: - Lock state

    static func saveLock(enabled: Bool, unlockedUntilMillis: Int64) {
        defaults.set(enabled, forKey: enabledKey)
        defaults.set(Double(unlockedUntilMillis) / 1000, forKey: untilKey)
    }

    private static var unlockedUntil: Date {
        Date(timeIntervalSince1970: defaults.double(forKey: untilKey))
    }

    static var isLockedNow: Bool {
        defaults.bool(forKey: enabledKey) && Date() >= unlockedUntil
    }

    // MARK: - Shield

    /** Shields the chosen apps while play time is locked, and lifts the shield otherwise. */
    static func refresh() {
        guard isLockedNow else {
            store.clearAllSettings()
            return
        }
        let selection = loadSelection()
        store.shield.applications = selection.applicationTokens.isEmpty ? nil : selection.applicationTokens
        store.shield.applicationCategories = selection.categoryTokens.isEmpty ? nil : .specific(selection.categoryTokens)
        store.shield.webDomains = selection.webDomainTokens.isEmpty ? nil : selection.webDomainTokens
        store.shield.webDomainCategories = selection.categoryTokens.isEmpty ? nil : .specific(selection.categoryTokens)
    }

    /**
     * Asks iOS to wake the extension when play time runs out, so the shield comes back
     * even if PlayKey is closed. Screen Time needs intervals of at least 15 minutes, so a
     * shorter play time uses the interval's warning, which fires before the interval ends.
     */
    static func scheduleRelock() {
        let center = DeviceActivityCenter()
        center.stopMonitoring([activity])
        let now = Date()
        let until = unlockedUntil
        guard defaults.bool(forKey: enabledKey), until > now else { return }

        let minimum: TimeInterval = 15 * 60
        var end = until
        var warning: DateComponents?
        let length = until.timeIntervalSince(now)
        if length < minimum {
            end = now.addingTimeInterval(minimum)
            let minutesEarly = Int(floor((minimum - length) / 60))
            if minutesEarly > 0 { warning = DateComponents(minute: minutesEarly) }
        }
        let parts: Set<Calendar.Component> = [.year, .month, .day, .hour, .minute, .second]
        let schedule = DeviceActivitySchedule(
            intervalStart: Calendar.current.dateComponents(parts, from: now),
            intervalEnd: Calendar.current.dateComponents(parts, from: end),
            repeats: false,
            warningTime: warning
        )
        try? center.startMonitoring(activity, during: schedule)
    }
}
