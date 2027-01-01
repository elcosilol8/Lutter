package dev.rotalex.lutter.mcp.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for the MCP session state machine. */
class DeepMcpSessionMachineTest {
    /** Transition table passes structural validation. */
    @Test
    fun tableIsValid() {
        assertTrue(DeepMcpSessionTable.validate().isEmpty(), DeepMcpSessionTable.validate().joinToString())
    }

    /** Fresh machine starts at the initial state. */
    @Test
    fun startsAtInitial() {
        val machine = DeepMcpSessionMachine()
        assertEquals(DeepMcpSessionTable.initial, machine.state)
        assertTrue(machine.history.isEmpty())
        assertTrue(machine.flags.isEmpty())
    }

    /** A declared walk is accepted step by step. */
    @Test
    fun walkAccepted() {
        val machine = DeepMcpSessionMachine()
        machine.setFlag("client-info")
        machine.setFlag("ready")
        assertTrue(machine.fire(DeepMcpSessionEvent.INITIALIZE).accepted)
        assertTrue(machine.fire(DeepMcpSessionEvent.INITIALIZED).accepted)
        assertTrue(machine.fire(DeepMcpSessionEvent.CALL_STARTED).accepted)
        assertTrue(machine.fire(DeepMcpSessionEvent.CALL_FAILED).accepted)
        assertTrue(machine.fire(DeepMcpSessionEvent.SHUTDOWN).accepted)
        assertTrue(machine.fire(DeepMcpSessionEvent.CLOSE).accepted)
        assertEquals(DeepMcpSessionState.CLOSED, machine.state)
        assertEquals(6, machine.history.size)
    }

    /** Rejected events leave state and history untouched. */
    @Test
    fun rejectionDoesNotMutate() {
        val machine = DeepMcpSessionMachine()
        val allowed = DeepMcpSessionTable.allowedEvents(machine.state).toSet()
        val rejected = DeepMcpSessionEvent.entries.firstOrNull { it !in allowed }
        if (rejected != null) {
            val result = machine.fire(rejected)
            assertFalse(result.accepted)
            assertEquals(DeepMcpSessionTable.initial, machine.state)
            assertTrue(machine.history.isEmpty())
            assertTrue(result.reason.isNotBlank())
        }
    }

    /** Allowed events come from the table. */
    @Test
    fun allowedEventsMatchTable() {
        val machine = DeepMcpSessionMachine()
        for (flag in DeepMcpSessionTable.knownFlags()) machine.setFlag(flag)
        assertEquals(DeepMcpSessionTable.allowedEvents(machine.state).toSet(), machine.allowedEvents().toSet())
        assertTrue(machine.allowedEvents().all { machine.canFire(it) })
    }

    /** Shortest path reaches a later state and replays. */
    @Test
    fun shortestPathExists() {
        val path = DeepMcpSessionTable.shortestPath(DeepMcpSessionTable.initial, DeepMcpSessionState.CLOSED)
        assertNotNull(path)
        assertTrue(path.isNotEmpty())
        assertEquals(
            emptyList(),
            DeepMcpSessionTable.shortestPath(
                DeepMcpSessionTable.initial,
                DeepMcpSessionTable.initial,
            ),
        )
    }

    /** Every state is reachable and none is a dead end. */
    @Test
    fun reachability() {
        assertTrue(DeepMcpSessionTable.unreachableStates().isEmpty())
        assertTrue(DeepMcpSessionTable.deadEndStates().isEmpty())
        assertEquals(
            DeepMcpSessionState.entries.size,
            DeepMcpSessionTable.reachableFrom(DeepMcpSessionTable.initial).size,
        )
    }

    /** Terminal states have no outgoing transitions. */
    @Test
    fun terminalStates() {
        assertEquals(1, DeepMcpSessionTable.terminalStates().size)
        assertTrue(DeepMcpSessionTable.terminalStates().all { DeepMcpSessionTable.transitionsFrom(it).isEmpty() })
    }

    /** Phase progress stays within bounds. */
    @Test
    fun progressMonotonic() {
        assertEquals(0.0, DeepMcpSessionTable.progressOf(DeepMcpSessionState.entries.first()))
        assertEquals(1.0, DeepMcpSessionTable.progressOf(DeepMcpSessionState.entries.last()))
        assertTrue(DeepMcpSessionState.entries.all { DeepMcpSessionTable.progressOf(it) in 0.0..1.0 })
    }

    /** Snapshot restores state, flags and history. */
    @Test
    fun snapshotRoundTrip() {
        val machine = DeepMcpSessionMachine()
        machine.setFlag("client-info")
        machine.setFlag("ready")
        machine.fire(DeepMcpSessionEvent.INITIALIZE)
        machine.fire(DeepMcpSessionEvent.INITIALIZED)
        machine.fire(DeepMcpSessionEvent.CALL_STARTED)
        machine.fire(DeepMcpSessionEvent.CALL_FAILED)
        machine.fire(DeepMcpSessionEvent.SHUTDOWN)
        machine.fire(DeepMcpSessionEvent.CLOSE)
        val snapshot = machine.snapshot()
        val restored = DeepMcpSessionMachine()
        assertTrue(restored.restore(snapshot))
        assertEquals(machine.state, restored.state)
        assertEquals(machine.history.size, restored.history.size)
        assertFalse(restored.restore("bogus"))
        assertFalse(restored.restore("NOPE;;"))
    }

    /** Reset returns to the initial state. */
    @Test
    fun resetClears() {
        val machine = DeepMcpSessionMachine()
        machine.setFlag("client-info")
        machine.setFlag("ready")
        machine.fire(DeepMcpSessionEvent.INITIALIZE)
        machine.reset()
        assertEquals(DeepMcpSessionTable.initial, machine.state)
        assertTrue(machine.history.isEmpty())
        assertTrue(machine.flags.isEmpty())
    }

    /** fireAll stops after the first rejection. */
    @Test
    fun fireAllStopsOnRejection() {
        val machine = DeepMcpSessionMachine()
        val allowed = DeepMcpSessionTable.allowedEvents(machine.state).toSet()
        val bad = DeepMcpSessionEvent.entries.firstOrNull { it !in allowed }
        if (bad != null) {
            val results = machine.fireAll(listOf(bad, bad))
            assertEquals(1, results.size)
            assertFalse(results.single().accepted)
        }
    }
}
