//
//  IOSCallback.swift
//  iosApp
//
//  Created by Venkatesh Sandhana on 22/07/25.
//  Copyright © 2025 orgName. All rights reserved.
//

import Combine
import ComposeApp

class IOSCallback: PlatformCallback {
    private var observers = Set<AnyCancellable>()
    private var subtitles:[Subtitle] = [Subtitle]()
    
    private func fetchSubtitle(subtitleDict: [String:String]) {
        DataManager.shared.isSubtitleLoaded = false
        observers.removeAll()
        self.subtitles = [Subtitle]()
        SubtitleParser.fetchExternalSubtitles(dictionary: subtitleDict)
            .sink(receiveCompletion: { completion in
                                    switch completion {
                                    case .finished:
                                        print("All API calls finished.")
                                    case .failure(let error):
                                        print("Error: \(error)")
                                    }
            }, receiveValue: { [self] result in
                                    self.subtitles = result
                                    DataManager.shared.isSubtitleLoaded = true
                                })
                                .store(in: &observers)
    }
    
    private func getExternalSubtitle(subtitles:[Subtitle], language: String, time: Double) -> String? {
            // Find the subtitle object with the specified language
            guard let subtitle = subtitles.first(where: { $0.language == language }),
                  let cues = subtitle.cues else {
                return nil
            }

            // Find the cue that contains the specified time
            return cues.first(where: { $0.startTime <= time && $0.endTime >= time })?.text
    }
            
    func getSubtitleAt(time: Double,languageCode:String) -> String {
        if let title = getExternalSubtitle(subtitles: self.subtitles, language: languageCode, time: time) {
            return title
        }
        return ""
    }
    
    func loadSubtitles(subtitleDict: [String : String]) {
        var filteredDict = subtitleDict.filter { !$0.value.isEmpty }
        filteredDict = filteredDict.filter { !$0.key.isEmpty }
        if !filteredDict.keys.isEmpty {
            self.fetchSubtitle(subtitleDict: filteredDict)
        }        
    }
    
}


