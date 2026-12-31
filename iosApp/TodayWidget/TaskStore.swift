import Foundation
import SQLite3

struct TaskItem: Identifiable {
    let id: Int64
    let name: String
    let isCompleted: Bool
}

/// What the widget shows on one day.
struct DayTasks {
    var tasks: [TaskItem] = []
    /// Number of unfinished tasks from earlier days.
    var overdueCount = 0

    var doneCount: Int { tasks.filter(\.isCompleted).count }
}

/// Reads and changes the database of the app, which is in the shared app group.
///
/// The Kotlin code isn't available in the widget. The queries are the same as in TaskDao.kt, and
/// the table is that of Task.kt.
final class TaskStore {
    static let appGroup = "group.com.daniebeler.dailytasks"

    private let database: OpaquePointer

    /// Nil if the app was never opened, as it creates the database.
    init?() {
        guard let container = FileManager.default
            .containerURL(forSecurityApplicationGroupIdentifier: Self.appGroup) else { return nil }
        let path = container.appendingPathComponent("daily_tasks_v3").path

        var connection: OpaquePointer?
        guard sqlite3_open_v2(path, &connection, SQLITE_OPEN_READWRITE, nil) == SQLITE_OK,
              let connection else {
            sqlite3_close(connection)
            return nil
        }
        database = connection
        // The app may be writing at the same time
        sqlite3_busy_timeout(database, 3000)
    }

    deinit {
        sqlite3_close(database)
    }

    static func epochDay(of date: Date) -> Int64 {
        // The calendar day of the user, counted like LocalDate.toEpochDays()
        let day = Calendar(identifier: .gregorian).dateComponents([.year, .month, .day], from: date)
        var utc = Calendar(identifier: .gregorian)
        utc.timeZone = TimeZone(identifier: "UTC")!
        return Int64((utc.date(from: day)!.timeIntervalSince1970 / 86_400).rounded())
    }

    func tasks(on day: Int64) -> DayTasks {
        var result = DayTasks()
        query(
            "SELECT id, name, isCompleted FROM tasks WHERE date = ? ORDER BY orderNumber, id",
            [day]
        ) { row in
            result.tasks.append(TaskItem(
                id: sqlite3_column_int64(row, 0),
                name: String(cString: sqlite3_column_text(row, 1)),
                isCompleted: sqlite3_column_int(row, 2) != 0
            ))
        }

        query(
            "SELECT COUNT(*) FROM tasks WHERE isCompleted = 0 AND date < ?",
            [day]
        ) { row in
            result.overdueCount = Int(sqlite3_column_int(row, 0))
        }
        return result
    }

    func setCompleted(_ isCompleted: Bool, taskId: Int64) {
        execute("UPDATE tasks SET isCompleted = ? WHERE id = ?", [isCompleted ? 1 : 0, taskId])
    }

    private func query(
        _ sql: String, _ arguments: [Int64] = [], onRow: (OpaquePointer) -> Void
    ) {
        var statement: OpaquePointer?
        defer { sqlite3_finalize(statement) }
        guard sqlite3_prepare_v2(database, sql, -1, &statement, nil) == SQLITE_OK,
              let statement else { return }
        bind(arguments, to: statement)
        while sqlite3_step(statement) == SQLITE_ROW { onRow(statement) }
    }

    private func execute(_ sql: String, _ arguments: [Int64] = []) {
        var statement: OpaquePointer?
        defer { sqlite3_finalize(statement) }
        guard sqlite3_prepare_v2(database, sql, -1, &statement, nil) == SQLITE_OK,
              let statement else { return }
        bind(arguments, to: statement)
        sqlite3_step(statement)
    }

    private func bind(_ arguments: [Int64], to statement: OpaquePointer) {
        for (index, argument) in arguments.enumerated() {
            sqlite3_bind_int64(statement, Int32(index + 1), argument)
        }
    }
}
