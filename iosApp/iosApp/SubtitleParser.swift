//
//  SubtitleParser.swift
//  iosApp
//
//  Created by Venkatesh Sandhana on 21/07/25.
//  Copyright © 2025 orgName. All rights reserved.
//

import Foundation
import Combine

public struct Subtitle {
    var language: String
    var cues: [Cue]?
}

public struct Cue {
    var startTime: Double
    var endTime: Double
    var text: String
}

class SubtitleParser {
    static func fetchExternalSubtitles(dictionary: [String: String]) -> AnyPublisher<[Subtitle], Never> {
           let publishers = dictionary.map { key, url in
               URLSession.shared.dataTaskPublisher(for: URL(string: url)!)
                   .map { data, _ in
                       Result<String, Error>.success(String(data: data, encoding: .utf8) ?? "")
                   }
                   .catch { error in
                       Just(Result<String, Error>.failure(error))
                   }
                   .map { result in
                       (key, result)
                   }
                   .eraseToAnyPublisher()
           }

           return Publishers.MergeMany(publishers)
               .collect()
               .map { results in
                   let resultDictionay = Dictionary(uniqueKeysWithValues: results)
                   var subTitles: [Subtitle] = []
                       for key in resultDictionay.keys {
                           if let result = resultDictionay[key] {
                               if case let .success(subTitleString) = result {
                                   subTitles.append(Subtitle(language: key, cues: parse(payload: subTitleString)))
                               }
                           }
                   }
                   return subTitles

               }
               .eraseToAnyPublisher()
       }
}

extension SubtitleParser {
    static private func parse(payload: String) -> [Cue] {
        var cues = [Cue]()

        do {
            // Prepare payload
            var payload = payload.replacingOccurrences(of: "\n\r\n", with: "\n\n")
            payload = payload.replacingOccurrences(of: "\n\n\n", with: "\n\n")
            payload = payload.replacingOccurrences(of: "\r\n", with: "\n")

            // Parsed dict
            let parsed = NSMutableDictionary()

            // Get groups
            let regexStr = "(\\d+)\\n{0,1}([\\d:,.]+)\\s+-{2}\\>\\s+([\\d:,.]+)(.)+\\n([\\s\\S]*?(?=\\n{2,}|$))"
            let regex = try NSRegularExpression(pattern: regexStr, options: .caseInsensitive)
            let matches = regex.matches(in: payload, options: NSRegularExpression.MatchingOptions(rawValue: 0), range: NSMakeRange(0, payload.count))

            for (index, m) in matches.enumerated() {
                let group = (payload as NSString).substring(with: m.range)
                // Get index
                let currentIndex = index + 1
                // Get "from" & "to" time
                let regex = try NSRegularExpression(pattern: "(\\d{1,2}:){0,2}\\d{1,2}[,.]\\d{1,3}", options: .caseInsensitive)
                let match = regex.matches(in: group, options: NSRegularExpression.MatchingOptions(rawValue: 0), range: NSMakeRange(0, group.count))
                guard match.count == 2 else {
                    continue
                }
                guard let from = match.first, let to = match.last else {
                    continue
                }

                var h: TimeInterval = 0.0, m: TimeInterval = 0.0, s: TimeInterval = 0.0, c: TimeInterval = 0.0

                var fromStr = (group as NSString).substring(with: from.range)
                fromStr = configureTimeString(str: fromStr)
                var scanner = Scanner(string: fromStr)
                scanner.scanDouble(&h)
                scanner.scanString(":", into: nil)
                scanner.scanDouble(&m)
                scanner.scanString(":", into: nil)
                scanner.scanDouble(&s)
                var secDelimitor = fromStr.contains(",") ? "," : "."
                scanner.scanString(secDelimitor, into: nil)
                scanner.scanDouble(&c)
                let fromTime = (h * 3600.0) + (m * 60.0) + s + (c / 1000.0)

                var toStr = (group as NSString).substring(with: to.range)
                toStr = configureTimeString(str: toStr)
                scanner = Scanner(string: toStr)
                scanner.scanDouble(&h)
                scanner.scanString(":", into: nil)
                scanner.scanDouble(&m)
                scanner.scanString(":", into: nil)
                scanner.scanDouble(&s)
                secDelimitor = toStr.contains(",") ? "," : "."
                scanner.scanString(secDelimitor, into: nil)
                scanner.scanDouble(&c)
                let toTime = (h * 3600.0) + (m * 60.0) + s + (c / 1000.0)

                // Get text & check if empty
                let range = NSMakeRange(0, to.range.location + to.range.length)
                guard (group as NSString).length - range.length > 0 else {
                    continue
                }
                let allText = (group as NSString).replacingCharacters(in: range, with: "")
                // removing unwanted param text in the allText
                var text = allText
                if let newLineIndex = allText.firstIndex(of: "\n") {
                    let nextIndex = allText.index(after: newLineIndex)
                    text = String(allText[nextIndex...])
                }

                cues.append(Cue(startTime: fromTime, endTime: toTime, text: text))
            }
            return cues
        } catch {
            return []
        }
    }

    static private func configureTimeString(str: String) -> String{
        let colonCount = str.components(separatedBy: ":").count - 1
        if colonCount == 2 { return str}
        var configStr = str
        for _ in colonCount..<2 {
            configStr = "00:" + configStr
        }
        return configStr
    }
}
