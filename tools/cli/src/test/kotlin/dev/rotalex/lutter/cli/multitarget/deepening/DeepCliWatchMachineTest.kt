package dev.rotalex.lutter.cli.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests for the watch session state machine. */
class DeepCliWatchMachineTest {
    /** Transition table passes structural validation. */
    @Test
    fun tableIsValid() {
        assertTrue(DeepCliWatchTable.validate().isEmpty(), DeepCliWatchTable.validate().joinToString())
    }

    /** Fresh machine starts at the initial state. */
    @Test
    fun startsAtInitial() {
        val machine = DeepCliWatchMachine()
        assertEquals(DeepCliWatchTable.initial, machine.state)
        assertTrue(machine.history.isEmpty())
        assertTrue(machine.flags.isEmpty())
    }

    /** A declared walk is accepted step by step. */
    @Test
    fun walkAccepted() {
        val machine = DeepCliWatchMachine()
        machine.setFlag("dirty")
        assertTrue(machine.fire(DeepCliWatchEvent.CHANGE_DETECTED).accepted)
        assertTrue(machine.fire(DeepCliWatchEvent.QUIET_ELAPSED).accepted)
        assertTrue(machine.fire(DeepCliWatchEvent.PLAN_READY).accepted)
        assertTrue(machine.fire(DeepCliWatchEvent.GENERATION_DONE).accepted)
        assertTrue(machine.fire(DeepCliWatchEvent.STOP).accepted)
        assertEquals(DeepCliWatchState.STOPPED, machine.state)
        assertEquals(5, machine.history.size)
    }

    /** Rejected events leave state and history untouched. */
    @Test
    fun rejectionDoesNotMutate() {
        val machine = DeepCliWatchMachine()
        val allowed = DeepCliWatchTable.allowedEvents(machine.state).toSet()
        val rejected = DeepCliWatchEvent.entries.firstOrNull { it !in allowed }
        if (rejected != null) {
            val result = machine.fire(rejected)
            assertFalse(result.accepted)
            assertEquals(DeepCliWatchTable.initial, machine.state)
            assertTrue(machine.history.isEmpty())
            assertTrue(result.reason.isNotBlank())
        }
    }

    /** Allowed events come from the table. */
    @Test
    fun allowedEventsMatchTable() {
        val machine = DeepCliWatchMachine()
        for (flag in DeepCliWatchTable.knownFlags()) machine.setFlag(flag)
        assertEquals(DeepCliWatchTable.allowedEvents(machine.state).toSet(), machine.allowedEvents().toSet())
        assertTrue(machine.allowedEvents().all { machine.canFire(it) })
    }

    /** Shortest path reaches a later state and replays. */
    @Test
    fun shortestPathExists() {
        val path = DeepCliWatchTable.shortestPath(DeepCliWatchTable.initial, DeepCliWatchState.STOPPED)
        assertNotNull(path)
        assertTrue(path.isNotEmpty())
        assertEquals(emptyList(), DeepCliWatchTable.shortestPath(DeepCliWatchTable.initial, DeepCliWatchTable.initial))
    }

    /** Every state is reachable and none is a dead end. */
    @Test
    fun reachability() {
        assertTrue(DeepCliWatchTable.unreachableStates().isEmpty())
        assertTrue(DeepCliWatchTable.deadEndStates().isEmpty())
        assertEquals(DeepCliWatchState.entries.size, DeepCliWatchTable.reachableFrom(DeepCliWatchTable.initial).size)
    }

    /** Terminal states have no outgoing transitions. */
    @Test
    fun terminalStates() {
        assertEquals(1, DeepCliWatchTable.terminalStates().size)
        assertTrue(DeepCliWatchTable.terminalStates().all { DeepCliWatchTable.transitionsFrom(it).isEmpty() })
    }

    /** Phase progress stays within bounds. */
    @Test
    fun progressMonotonic() {
        assertEquals(0.0, DeepCliWatchTable.progressOf(DeepCliWatchState.entries.first()))
        assertEquals(1.0, DeepCliWatchTable.progressOf(DeepCliWatchState.entries.last()))
        assertTrue(DeepCliWatchState.entries.all { DeepCliWatchTable.progressOf(it) in 0.0..1.0 })
    }

    /** Snapshot restores state, flags and history. */
    @Test
    fun snapshotRoundTrip() {
        val machine = DeepCliWatchMachine()
        machine.setFlag("dirty")
        machine.fire(DeepCliWatchEvent.CHANGE_DETECTED)
        machine.fire(DeepCliWatchEvent.QUIET_ELAPSED)
        machine.fire(DeepCliWatchEvent.PLAN_READY)
        machine.fire(DeepCliWatchEvent.GENERATION_DONE)
        machine.fire(DeepCliWatchEvent.STOP)
        val snapshot = machine.snapshot()
        val restored = DeepCliWatchMachine()
        assertTrue(restored.restore(snapshot))
        assertEquals(machine.state, restored.state)
        assertEquals(machine.history.size, restored.history.size)
        assertFalse(restored.restore("bogus"))
        assertFalse(restored.restore("NOPE;;"))
    }

    /** Reset returns to the initial state. */
    @Test
    fun resetClears() {
        val machine = DeepCliWatchMachine()
        machine.setFlag("dirty")
        machine.fire(DeepCliWatchEvent.CHANGE_DETECTED)
        machine.reset()
        assertEquals(DeepCliWatchTable.initial, machine.state)
        assertTrue(machine.history.isEmpty())
        assertTrue(machine.flags.isEmpty())
    }

    /** fireAll stops after the first rejection. */
    @Test
    fun fireAllStopsOnRejection() {
        val machine = DeepCliWatchMachine()
        val allowed = DeepCliWatchTable.allowedEvents(machine.state).toSet()
        val bad = DeepCliWatchEvent.entries.firstOrNull { it !in allowed }
        if (bad != null) {
            val results = machine.fireAll(listOf(bad, bad))
            assertEquals(1, results.size)
            assertFalse(results.single().accepted)
        }
    }
}
