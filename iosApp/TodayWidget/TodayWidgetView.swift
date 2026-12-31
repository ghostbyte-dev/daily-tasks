import SwiftUI
import WidgetKit

struct TodayWidgetView: View {
    let day: DayTasks

    @Environment(\.widgetFamily) private var family
    @Environment(\.colorScheme) private var colorScheme

    private var theme: WidgetTheme { WidgetSettings.theme(for: colorScheme) }

    var body: some View {
        VStack(spacing: 0) {
            header

            if day.tasks.isEmpty {
                Text(WidgetSettings.text("nothing_planned"))
                    .font(.system(size: 13))
                    .foregroundStyle(theme.mutedText)
                    .multilineTextAlignment(.center)
                    .minimumScaleFactor(0.8)
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
            } else {
                ProgressBar(done: day.doneCount, total: day.tasks.count, theme: theme)
                    .padding(.top, 8)
                    .padding(.bottom, 4)
                TaskList(tasks: day.tasks, minRowHeight: family == .systemLarge ? 42 : 32, theme: theme)
            }
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 14)
        .containerBackground(theme.background, for: .widget)
    }

    private var header: some View {
        HStack(alignment: .firstTextBaseline, spacing: 8) {
            Text(WidgetSettings.text("today"))
                .font(.system(size: 18, weight: .bold))
                .foregroundStyle(theme.text)
                .layoutPriority(1)
            Spacer(minLength: 0)
            Text(progress)
                .font(.system(size: 13))
                .foregroundStyle(theme.mutedText)
        }
        .lineLimit(1)
    }

    private var progress: String {
        var parts: [String] = []
        if !day.tasks.isEmpty {
            parts.append(
                family == .systemSmall
                    ? "\(day.doneCount)/\(day.tasks.count)"
                    : WidgetSettings.text("progress_count", day.doneCount, day.tasks.count)
            )
        }
        if day.overdueCount > 0, family != .systemSmall {
            parts.append(WidgetSettings.text("overdue_count", day.overdueCount))
        }
        return parts.joined(separator: " · ")
    }
}

/// Widgets can't scroll on iOS, so this shows as many tasks as fit.
private struct TaskList: View {
    let tasks: [TaskItem]
    let minRowHeight: CGFloat
    let theme: WidgetTheme

    var body: some View {
        GeometryReader { geometry in
            let capacity = max(1, Int(geometry.size.height / minRowHeight))
            // Grows a little to fill the widget, but only as if it was full
            let rowHeight = geometry.size.height / CGFloat(capacity)

            VStack(spacing: 0) {
                ForEach(Array(visibleTasks(capacity).enumerated()), id: \.element.id) { index, task in
                    TaskRow(task: task, theme: theme)
                        .frame(height: rowHeight)
                        .overlay(alignment: .top) {
                            if index > 0 {
                                theme.divider.opacity(0.5).frame(height: 1)
                            }
                        }
                }
            }
        }
    }

    /// Finished tasks make room for the ones that are still to do.
    private func visibleTasks(_ capacity: Int) -> [TaskItem] {
        var hidden = max(0, tasks.count - capacity)
        let remaining = tasks.filter { task in
            guard task.isCompleted, hidden > 0 else { return true }
            hidden -= 1
            return false
        }
        return Array(remaining.prefix(capacity))
    }
}

private struct TaskRow: View {
    let task: TaskItem
    let theme: WidgetTheme

    var body: some View {
        HStack(spacing: 0) {
            Text(task.name)
                .font(.system(size: 15, weight: .bold))
                .strikethrough(task.isCompleted)
                .foregroundStyle(task.isCompleted ? theme.mutedText : theme.text)
                .lineLimit(1)
                .frame(maxWidth: .infinity, alignment: .leading)

            Toggle(
                isOn: task.isCompleted,
                intent: SetCompletedIntent(taskId: task.id, isCompleted: !task.isCompleted)
            ) {
                Text(task.name)
            }
            .toggleStyle(CheckboxStyle(theme: theme))
        }
    }
}

/// Looks like the TaskCheckbox of the app.
private struct CheckboxStyle: ToggleStyle {
    let theme: WidgetTheme

    func makeBody(configuration: Configuration) -> some View {
        ZStack {
            if configuration.isOn {
                RoundedRectangle(cornerRadius: 7)
                    .fill(theme.success)
                    .overlay {
                        // Cut out, so that it is also visible when the system tints the widget
                        CheckMark()
                            .stroke(style: StrokeStyle(lineWidth: 2.3, lineCap: .round, lineJoin: .round))
                            .blendMode(.destinationOut)
                    }
                    .compositingGroup()
            } else {
                RoundedRectangle(cornerRadius: 7)
                    .strokeBorder(theme.checkboxBorder, lineWidth: 2)
            }
        }
        .frame(width: 24, height: 24)
        // Larger touch target
        .padding(.leading, 12)
        .frame(maxHeight: .infinity)
        .contentShape(Rectangle())
        .widgetAccentable()
    }
}

private struct CheckMark: Shape {
    func path(in rect: CGRect) -> Path {
        Path { path in
            path.move(to: CGPoint(x: rect.width * 0.28, y: rect.height * 0.52))
            path.addLine(to: CGPoint(x: rect.width * 0.44, y: rect.height * 0.67))
            path.addLine(to: CGPoint(x: rect.width * 0.73, y: rect.height * 0.35))
        }
    }
}

/// One segment per task, filled from the start. Green once all are done, like in the app.
private struct ProgressBar: View {
    let done: Int
    let total: Int
    let theme: WidgetTheme

    private var color: Color { done == total ? theme.success : theme.primary }

    var body: some View {
        GeometryReader { geometry in
            // With very many tasks the segments would get too narrow, so show a plain bar then
            if geometry.size.width / CGFloat(total) >= 8 {
                HStack(spacing: 3) {
                    ForEach(0..<total, id: \.self) { index in
                        RoundedRectangle(cornerRadius: 3)
                            .fill(index < done ? color : theme.track)
                    }
                }
            } else {
                ZStack(alignment: .leading) {
                    RoundedRectangle(cornerRadius: 3).fill(theme.track)
                    RoundedRectangle(cornerRadius: 3)
                        .fill(color)
                        .frame(width: geometry.size.width * CGFloat(done) / CGFloat(total))
                }
            }
        }
        .frame(height: 7)
        .accessibilityHidden(true)
    }
}
