import FamilyControls
import Shared
import SwiftUI
import UIKit

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController(gate: ScreenTimeGate.shared)
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

struct ContentView: View {
    @ObservedObject private var presenter = ScreenTimeGate.shared.presenter
    @Environment(\.scenePhase) private var scenePhase

    var body: some View {
        ComposeView()
            .ignoresSafeArea()
            .familyActivityPicker(isPresented: $presenter.showing, selection: $presenter.selection)
            .onChange(of: presenter.selection) { selection in
                ShieldStore.saveSelection(selection)
                ShieldStore.refresh()
            }
            .onChange(of: scenePhase) { phase in
                if phase == .active { ShieldStore.refresh() }
            }
    }
}
