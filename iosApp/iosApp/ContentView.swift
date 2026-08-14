import SwiftUI
import UIKit

// Representation of the Kotlin Multiplatform Compose UI in SwiftUI
struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        // Calls the shared Kotlin Multiplatform ComposeViewController entry point
        #if canImport(shared)
        return MainViewControllerKt.MainViewController()
        #else
        // Fallback placeholder UI when previewing in Xcode without the built KMP framework
        let fallbackVC = UIViewController()
        fallbackVC.view.backgroundColor = UIColor(red: 0.07, green: 0.06, blue: 0.09, alpha: 1.0)
        
        let label = UILabel()
        label.text = "AmorChat AI (iOS)\n\nCompilando módulo KMP / Compose Multiplatform..."
        label.textColor = .white
        label.numberOfLines = 0
        label.textAlignment = .center
        label.font = UIFont.systemFont(ofSize: 16, weight: .semibold)
        label.translatesAutoresizingMaskIntoConstraints = false
        
        fallbackVC.view.addSubview(label)
        NSLayoutConstraint.activate([
            label.centerXAnchor.constraint(equalTo: fallbackVC.view.centerXAnchor),
            label.centerYAnchor.constraint(equalTo: fallbackVC.view.centerYAnchor),
            label.leadingAnchor.constraint(greaterThanOrEqualTo: fallbackVC.view.leadingAnchor, constant: 24),
            label.trailingAnchor.constraint(lessThanOrEqualTo: fallbackVC.view.trailingAnchor, constant: -24)
        ])
        
        return fallbackVC
        #endif
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

struct ContentView: View {
    var body: some View {
        ComposeView()
            .ignoresSafeArea(.all)
    }
}

struct ContentView_Previews: PreviewProvider {
    static var previews: some View {
        ContentView()
    }
}
