import ManagedSettings
import ManagedSettingsUI
import UIKit

/** The screen iOS shows over a blocked app: PlayKey's colours and a friendly message. */
final class ShieldConfigurationExtension: ShieldConfigurationDataSource {
    override func configuration(shielding application: Application) -> ShieldConfiguration { playKey() }

    override func configuration(shielding application: Application, in category: ActivityCategory) -> ShieldConfiguration { playKey() }

    override func configuration(shielding webDomain: WebDomain) -> ShieldConfiguration { playKey() }

    override func configuration(shielding webDomain: WebDomain, in category: ActivityCategory) -> ShieldConfiguration { playKey() }

    private func playKey() -> ShieldConfiguration {
        let spanish = Locale.preferredLanguages.first?.hasPrefix("es") ?? true
        return ShieldConfiguration(
            backgroundBlurStyle: .systemUltraThinMaterialDark,
            backgroundColor: UIColor(red: 0.36, green: 0.31, blue: 0.91, alpha: 1),
            icon: UIImage(systemName: "lock.fill"),
            title: ShieldConfiguration.Label(
                text: spanish ? "Tiempo de juego bloqueado" : "Play time is locked",
                color: .white
            ),
            subtitle: ShieldConfiguration.Label(
                text: spanish ? "Abre PlayKey y haz un reto para desbloquearlo. ¡Tú puedes!" : "Open PlayKey and do a challenge to unlock it. You can do it!",
                color: .white
            ),
            primaryButtonLabel: ShieldConfiguration.Label(text: spanish ? "Vale" : "OK", color: .black),
            primaryButtonBackgroundColor: .white,
            secondaryButtonLabel: nil
        )
    }
}
