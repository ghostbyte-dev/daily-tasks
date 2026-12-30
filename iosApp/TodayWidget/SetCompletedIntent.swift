import AppIntents

/// Checks a task off, or unchecks it. The system reloads the widget afterwards.
struct SetCompletedIntent: AppIntent {
    static let title: LocalizedStringResource = "Check off task"
    static let isDiscoverable = false

    @Parameter(title: "Task")
    var taskId: Int

    @Parameter(title: "Done")
    var isCompleted: Bool

    init() {}

    init(taskId: Int64, isCompleted: Bool) {
        self.taskId = Int(taskId)
        self.isCompleted = isCompleted
    }

    func perform() async throws -> some IntentResult {
        TaskStore()?.setCompleted(isCompleted, taskId: Int64(taskId))
        return .result()
    }
}
