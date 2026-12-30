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
/// The Kotlin code isn't available in the widget. The rules for routines and overdue tasks are the
/// same as in TaskPlanner.kt, and the tables are those of Task.kt and Routine.kt.
final class TaskStore {
    static let appGroup = "group.com.daniebeler.dailytasks"

    private let database: OpaquePointer

    /// Nil if the app was never opened, as it creates the database.
    init?() {
        guard let container = FileManager.default
            .containerURL(forSecurityApplicationGroupIdentifier: Self.appGroup) else { return nil }
        let path = container.appendingPathComponent("daily_tasks").path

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

        // The app stores this day on its first start. See SettingsRepository.getOverdueSince
        let since = WidgetSettings.overdueSince ?? day - 7
        // A missed routine only counts until it is due again
        query(
            """
            SELECT COUNT(*) FROM tasks LEFT JOIN routines ON routines.id = tasks.routineId
            WHERE tasks.isCompleted = 0 AND tasks.date >= ?1 AND tasks.date < ?2 AND (
                tasks.routineId IS NULL OR (
                    routines.id IS NOT NULL AND (
                        ?2 < routines.startDate OR tasks.date >=
                            ?2 - (?2 - routines.startDate) % routines.intervalDays
                    )
                )
            )
            """,
            [since, day]
        ) { row in
            result.overdueCount = Int(sqlite3_column_int(row, 0))
        }
        return result
    }

    func setCompleted(_ isCompleted: Bool, taskId: Int64) {
        execute("UPDATE tasks SET isCompleted = ? WHERE id = ?", [isCompleted ? 1 : 0, taskId])
    }

    /// Creates the tasks of routines that are due today, were missed, or are due tomorrow, unless
    /// the app already did.
    func generateDueRoutines(today: Int64) {
        // Locks the database, so that the app can't create the same tasks meanwhile
        guard execute("BEGIN IMMEDIATE") else { return }

        var routines: [(id: Int64, interval: Int64, start: Int64, lastGenerated: Int64)] = []
        query("SELECT id, intervalDays, startDate, lastGeneratedDate FROM routines") { row in
            routines.append((
                sqlite3_column_int64(row, 0), sqlite3_column_int64(row, 1),
                sqlite3_column_int64(row, 2), sqlite3_column_int64(row, 3)
            ))
        }

        var succeeded = true
        for routine in routines where routine.interval > 0 {
            var dueDays: [Int64] = []
            if today >= routine.start {
                dueDays.append(today - (today - routine.start) % routine.interval)
            }
            let tomorrow = today + 1
            if tomorrow >= routine.start, (tomorrow - routine.start) % routine.interval == 0 {
                dueDays.append(tomorrow)
            }
            for day in dueDays where day > routine.lastGenerated {
                succeeded = succeeded && execute(
                    """
                    INSERT INTO tasks (date, name, isCompleted, orderNumber, routineId)
                    SELECT ?1, name, 0, (SELECT COUNT(*) FROM tasks WHERE date = ?1), id
                    FROM routines WHERE id = ?2
                    """,
                    [day, routine.id]
                ) && execute(
                    "UPDATE routines SET lastGeneratedDate = ? WHERE id = ?", [day, routine.id]
                )
            }
        }
        execute(succeeded ? "COMMIT" : "ROLLBACK")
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

    @discardableResult
    private func execute(_ sql: String, _ arguments: [Int64] = []) -> Bool {
        var statement: OpaquePointer?
        defer { sqlite3_finalize(statement) }
        guard sqlite3_prepare_v2(database, sql, -1, &statement, nil) == SQLITE_OK,
              let statement else { return false }
        bind(arguments, to: statement)
        return sqlite3_step(statement) == SQLITE_DONE
    }

    private func bind(_ arguments: [Int64], to statement: OpaquePointer) {
        for (index, argument) in arguments.enumerated() {
            sqlite3_bind_int64(statement, Int32(index + 1), argument)
        }
    }
}
