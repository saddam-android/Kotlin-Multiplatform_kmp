import SwiftUI
import SwiftData
import AVKit

@main
struct iOSApp: App {
@UIApplicationDelegateAdaptor(AppDelegate.self) var appDelegate
    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}

class AppDelegate: NSObject, UIApplicationDelegate {
    func application(_ application: UIApplication, didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey : Any]? = nil) -> Bool {

        // Include the following lines, to add background audio and video services.
        let audioSession = AVAudioSession.sharedInstance()
           do {
               try audioSession.setCategory(.playback)
               try audioSession.setActive(true, options: [])
           } catch {
               print("Setting category to AVAudioSessionCategoryPlayback failed.")
           }

        return true
    }
}
