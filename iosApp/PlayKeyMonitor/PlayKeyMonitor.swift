import DeviceActivity

/**
 * Woken by iOS when play time runs out (see `ShieldStore.scheduleRelock`), even if PlayKey is closed.
 * It puts the shield back on the games and social apps the parent chose.
 */
final class PlayKeyMonitor: DeviceActivityMonitor {
    override func intervalWillEndWarning(for activity: DeviceActivityName) {
        super.intervalWillEndWarning(for: activity)
        ShieldStore.refresh()
    }

    override func intervalDidEnd(for activity: DeviceActivityName) {
        super.intervalDidEnd(for: activity)
        ShieldStore.refresh()
    }
}
