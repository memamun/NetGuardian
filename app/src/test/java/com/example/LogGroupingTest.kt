package com.example

import com.example.database.ConnectionLogEntity
import com.example.ui.connections.groupConnectionLogs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LogGroupingTest {

    private val base = 1_700_000_000_000L

    private fun log(
        id: Long,
        host: String = "203.0.113.7",
        port: Int = 443,
        isBlocked: Boolean = true,
        timestamp: Long
    ) = ConnectionLogEntity(
        id = id,
        packageName = "Restricted App",
        appName = "Blocked Traffic",
        destinationHost = host,
        port = port,
        protocol = "TCP",
        isBlocked = isBlocked,
        blockReason = "Firewall Rule Applied",
        timestamp = timestamp
    )

    @Test
    fun duplicatesWithinWindow_collapseWithCountAndRange() {
        val groups = groupConnectionLogs(
            listOf(
                log(id = 3, timestamp = base + 2_000),
                log(id = 2, timestamp = base + 1_000),
                log(id = 1, timestamp = base)
            )
        )

        assertEquals(1, groups.size)
        assertEquals(3, groups[0].count)
        assertTrue(groups[0].isGrouped)
        assertEquals(3L, groups[0].representative.id)
        assertEquals(base, groups[0].firstTimestamp)
        assertEquals(base + 2_000, groups[0].lastTimestamp)
    }

    @Test
    fun duplicatesOutsideWindow_staySeparate() {
        val groups = groupConnectionLogs(
            listOf(
                log(id = 2, timestamp = base + 120_000),
                log(id = 1, timestamp = base)
            )
        )

        assertEquals(2, groups.size)
        assertTrue(groups.all { it.count == 1 })
    }

    @Test
    fun windowIsAnchoredOnNewest_notChained() {
        // 50s apart each: chaining would merge all three, anchoring on the
        // newest entry keeps the oldest in its own row.
        val groups = groupConnectionLogs(
            listOf(
                log(id = 3, timestamp = base + 100_000),
                log(id = 2, timestamp = base + 50_000),
                log(id = 1, timestamp = base)
            )
        )

        assertEquals(2, groups.size)
        assertEquals(2, groups[0].count)
        assertEquals(base + 50_000, groups[0].firstTimestamp)
        assertEquals(1, groups[1].count)
    }

    @Test
    fun differentPortOrDecision_neverMerge() {
        val groups = groupConnectionLogs(
            listOf(
                log(id = 3, port = 80, timestamp = base + 2_000),
                log(id = 2, isBlocked = false, timestamp = base + 1_000),
                log(id = 1, timestamp = base)
            )
        )

        assertEquals(3, groups.size)
        assertTrue(groups.all { it.count == 1 })
    }

    @Test
    fun hostCaseAndInterleaving_stillGroup() {
        val groups = groupConnectionLogs(
            listOf(
                log(id = 3, host = "Tracker.Example.com", timestamp = base + 2_000),
                log(id = 2, host = "other.example.com", timestamp = base + 1_000),
                log(id = 1, host = "tracker.example.com", timestamp = base)
            )
        )

        assertEquals(2, groups.size)
        assertEquals(2, groups[0].count)
        assertEquals("Tracker.Example.com", groups[0].representative.destinationHost)
        assertEquals(1, groups[1].count)
    }

    @Test
    fun emptyAndSingle_passThrough() {
        assertTrue(groupConnectionLogs(emptyList()).isEmpty())

        val groups = groupConnectionLogs(listOf(log(id = 1, timestamp = base)))
        assertEquals(1, groups.size)
        assertEquals(1, groups[0].count)
        assertEquals(base, groups[0].firstTimestamp)
        assertEquals(base, groups[0].lastTimestamp)
    }
}
