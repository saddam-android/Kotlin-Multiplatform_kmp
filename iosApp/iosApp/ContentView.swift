import UIKit
import SwiftUI
import ComposeApp

struct ComposeView: UIViewControllerRepresentable {
    
    init() {
        DataManager.shared.registerCallback(cb: IOSCallback())
        DataManager.shared.screenWidth = UIScreen.main.bounds.size.width
        DataManager.shared.screenHeight = UIScreen.main.bounds.size.height
    }
    
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

struct ContentView: View {
    var body: some View {
        ComposeView()
            .ignoresSafeArea(.all) // Compose has own keyboard handler
    }
}



