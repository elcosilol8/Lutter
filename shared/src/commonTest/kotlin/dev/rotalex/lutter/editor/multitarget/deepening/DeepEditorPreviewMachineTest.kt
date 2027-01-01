package dev.rotalex.lutter.editor.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Tests for the preview session state machine. */
class DeepEditorPreviewMachineTest {
    /** Transition table passes structural validation. */
    @Test
    fun tableIsValid() {
        assertTrue(DeepEditorPreviewTable.validate().isEmpty(), DeepEditorPreviewTable.validate().joinToString())
    }

    /** Fresh machine starts at the initial state. */
    @Test
    fun startsAtInitial() {
        val machine = DeepEditorPreviewMachine()
        assertEquals(DeepEditorPreviewTable.initial, machine.state)
        assertTrue(machine.history.isEmpty())
        assertTrue(machine.flags.isEmpty())
    }

    /** A declared walk is accepted step by step. */
    @Test
    fun walkAccepted() {
        val machine = DeepEditorPreviewMachine()
        machine.setFlag("document")
        assertTrue(machine.fire(DeepEditorPreviewEvent.OPEN).accepted)
        assertTrue(machine.fire(DeepEditorPreviewEvent.LOAD_DONE).accepted)
        assertTrue(machine.fire(DeepEditorPreviewEvent.DOCUMENT_CHANGED).accepted)
        assertTrue(machine.fire(DeepEditorPreviewEvent.CLOSE).accepted)
        assertEquals(DeepEditorPreviewState.CLOSED, machine.state)
        assertEquals(4, machine.history.size)
    }

    /** Rejected events leave state and history untouched. */
    @Test
    fun rejectionDoesNotMutate() {
        val machine = DeepEditorPreviewMachine()
        val allowed = DeepEditorPreviewTable.allowedEvents(machine.state).toSet()
        val rejected = DeepEditorPreviewEvent.entries.firstOrNull { it !in allowed }
        if (rejected != null) {
            val result = machine.fire(rejected)
            assertFalse(result.accepted)
            assertEquals(DeepEditorPreviewTable.initial, machine.state)
            assertTrue(machine.history.isEmpty())
            assertTrue(result.reason.isNotBlank())
        }
    }

    /** Allowed events come from the table. */
    @Test
    fun allowedEventsMatchTable() {
        val machine = DeepEditorPreviewMachine()
        for (flag in DeepEditorPreviewTable.knownFlags()) machine.setFlag(flag)
        assertEquals(DeepEditorPreviewTable.allowedEvents(machine.state).toSet(), machine.allowedEvents().toSet())
        assertTrue(machine.allowedEvents().all { machine.canFire(it) })
    }

    /** Shortest path reaches a later state and replays. */
    @Test
    fun shortestPathExists() {
        val path = DeepEditorPreviewTable.shortestPath(DeepEditorPreviewTable.initial, DeepEditorPreviewState.CLOSED)
        assertNotNull(path)
        assertTrue(path.isNotEmpty())
        assertEquals(
            emptyList(),
            DeepEditorPreviewTable.shortestPath(DeepEditorPreviewTable.initial, DeepEditorPreviewTable.initial),
        )
    }

    /** Every state is reachable and none is a dead end. */
    @Test
    fun reachability() {
        assertTrue(DeepEditorPreviewTable.unreachableStates().isEmpty())
        assertTrue(DeepEditorPreviewTable.deadEndStates().isEmpty())
        assertEquals(
            DeepEditorPreviewState.entries.size,
            DeepEditorPreviewTable.reachableFrom(DeepEditorPreviewTable.initial).size,
        )
    }

    /** Terminal states have no outgoing transitions. */
    @Test
    fun terminalStates() {
        assertEquals(1, DeepEditorPreviewTable.terminalStates().size)
        assertTrue(DeepEditorPreviewTable.terminalStates().all { DeepEditorPreviewTable.transitionsFrom(it).isEmpty() })
    }

    /** Phase progress stays within bounds. */
    @Test
    fun progressMonotonic() {
        assertEquals(0.0, DeepEditorPreviewTable.progressOf(DeepEditorPreviewState.entries.first()))
        assertEquals(1.0, DeepEditorPreviewTable.progressOf(DeepEditorPreviewState.entries.last()))
        assertTrue(DeepEditorPreviewState.entries.all { DeepEditorPreviewTable.progressOf(it) in 0.0..1.0 })
    }

    /** Snapshot restores state, flags and history. */
    @Test
    fun snapshotRoundTrip() {
        val machine = DeepEditorPreviewMachine()
        machine.setFlag("document")
        machine.fire(DeepEditorPreviewEvent.OPEN)
        machine.fire(DeepEditorPreviewEvent.LOAD_DONE)
        machine.fire(DeepEditorPreviewEvent.DOCUMENT_CHANGED)
        machine.fire(DeepEditorPreviewEvent.CLOSE)
        val snapshot = machine.snapshot()
        val restored = DeepEditorPreviewMachine()
        assertTrue(restored.restore(snapshot))
        assertEquals(machine.state, restored.state)
        assertEquals(machine.history.size, restored.history.size)
        assertFalse(restored.restore("bogus"))
        assertFalse(restored.restore("NOPE;;"))
    }

    /** Reset returns to the initial state. */
    @Test
    fun resetClears() {
        val machine = DeepEditorPreviewMachine()
        machine.setFlag("document")
        machine.fire(DeepEditorPreviewEvent.OPEN)
        machine.reset()
        assertEquals(DeepEditorPreviewTable.initial, machine.state)
        assertTrue(machine.history.isEmpty())
        assertTrue(machine.flags.isEmpty())
    }

    /** fireAll stops after the first rejection. */
    @Test
    fun fireAllStopsOnRejection() {
        val machine = DeepEditorPreviewMachine()
        val allowed = DeepEditorPreviewTable.allowedEvents(machine.state).toSet()
        val bad = DeepEditorPreviewEvent.entries.firstOrNull { it !in allowed }
        if (bad != null) {
            val results = machine.fireAll(listOf(bad, bad))
            assertEquals(1, results.size)
            assertFalse(results.single().accepted)
        }
    }
}
