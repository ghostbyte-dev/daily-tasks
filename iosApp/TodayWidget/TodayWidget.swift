import SwiftUI
import WidgetKit

@main
struct TodayWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: "TodayWidget", provider: TodayProvider()) { entry in
            TodayWidgetView(day: entry.day)
        }
        .configurationDisplayName("today")
        .description("widget_description")
        .supportedFamilies([.systemSmall, .systemMedium, .systemLarge])
        .contentMarginsDisabled()
    }
}

struct TodayEntry: TimelineEntry {
    let date: Date
    let day: DayTasks
}

struct TodayProvider: TimelineProvider {
    func placeholder(in context: Context) -> TodayEntry { .sample }

    func getSnapshot(in context: Context, completion: @escaping (TodayEntry) -> Void) {
        completion(context.isPreview ? .sample : entries(now: .now)[0])
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<TodayEntry>) -> Void) {
        // The app asks for a new timeline when something changes
        completion(Timeline(entries: entries(now: .now), policy: .atEnd))
    }

    /// Now and midnight. The system may load the next timeline late, but tomorrow's tasks are
    /// already known, so the widget still changes on time.
    private func entries(now: Date) -> [TodayEntry] {
        let calendar = Calendar.current
        let midnight = calendar.startOfDay(
            for: calendar.date(byAdding: .day, value: 1, to: now) ?? now.addingTimeInterval(86_400)
        )
        guard let store = TaskStore() else {
            return [now, midnight].map { TodayEntry(date: $0, day: DayTasks()) }
        }
        // Nobody may have opened the app yet today
        store.generateDueRoutines(today: TaskStore.epochDay(of: now))
        return [now, midnight].map {
            TodayEntry(date: $0, day: store.tasks(on: TaskStore.epochDay(of: $0)))
        }
    }
}

private extension TodayEntry {
    static var sample: TodayEntry {
        TodayEntry(date: .now, day: DayTasks(tasks: (1...3).map {
            TaskItem(
                id: Int64($0), name: WidgetSettings.text("sample_task_\($0)"), isCompleted: $0 == 1
            )
        }))
    }
}
