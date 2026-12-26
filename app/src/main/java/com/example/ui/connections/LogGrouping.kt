package com.example.ui.connections

import com.example.database.ConnectionLogEntity

/**
 * One row in the Logs list: either a single connection or several duplicate
 * attempts to the same host and port collapsed into one scannable row.
 *
 * [representative] is the most recent log in the group; the detail sheet
 * opens with it. [count] is how many log entries the row stands for, and
 * [firstTimestamp]..[lastTimestamp] is the range they span.
 */
data class ConnectionLogGroup(
    val representative: ConnectionLogEntity,
    val count: Int,
    val firstTimestamp: Long,
    val lastTimestamp: Long
) {
    /** Stable LazyColumn key: the newest entry in the group. */
    val key: Long get() = representative.id

    val isGrouped: Boolean get() = count > 1
}

/**
 * How far back from a group's newest entry duplicates still collapse into
 * it. Anchored on the newest entry (not chained from entry to entry), so a
 * host retrying every few seconds for minutes becomes a few honest rows
 * with real time ranges instead of one row claiming to span all of it.
 */
const val LOG_GROUP_WINDOW_MS: Long = 60_000L

/**
 * Collapses duplicate log entries in the UI layer only; stored logs and the
 * firewall engine are untouched.
 *
 * Entries group together when they share the same host (case-insensitive),
 * port and blocked/allowed decision, and fall within [windowMs] of the
 * group's newest entry. The decision is part of the key so a blocked and an
 * allowed attempt to the same host never merge into a row that misstates
 * either one. Groups come back newest first, matching the log order.
 */
fun groupConnectionLogs(
    logs: List<ConnectionLogEntity>,
    windowMs: Long = LOG_GROUP_WINDOW_MS
): List<ConnectionLogGroup> {
    if (logs.isEmpty()) return emptyList()

    val sorted = logs.sortedByDescending { it.timestamp }
    val groups = mutableListOf<MutableGroup>()

    for (log in sorted) {
        val host = log.destinationHost.trim().lowercase()
        // Newest matching group first: sorted input means the first group
        // whose anchored window still covers this entry is the right one.
        val match = groups.firstOrNull { group ->
            group.host == host &&
                group.port == log.port &&
                group.isBlocked == log.isBlocked &&
                group.lastTimestamp - log.timestamp <= windowMs
        }
        if (match != null) {
            match.count++
            if (log.timestamp < match.firstTimestamp) match.firstTimestamp = log.timestamp
        } else {
            groups += MutableGroup(
                representative = log,
                host = host,
                port = log.port,
                isBlocked = log.isBlocked,
                count = 1,
                firstTimestamp = log.timestamp,
                lastTimestamp = log.timestamp
            )
        }
    }

    return groups.map { group ->
        ConnectionLogGroup(
            representative = group.representative,
            count = group.count,
            firstTimestamp = group.firstTimestamp,
            lastTimestamp = group.lastTimestamp
        )
    }
}

private class MutableGroup(
    val representative: ConnectionLogEntity,
    val host: String,
    val port: Int,
    val isBlocked: Boolean,
    var count: Int,
    var firstTimestamp: Long,
    val lastTimestamp: Long
)
