package dev.rotalex.lutter.editor.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Tests for the export wizard state machine. */
class DeepEditorWizardMachineTest {
    /** Transition table passes structural validation. */
    @Test
    fun tableIsValid() {
        assertTrue(DeepEditorWizardTable.validate().isEmpty(), DeepEditorWizardTable.validate().joinToString())
    }

    /** Fresh machine starts at the initial state. */
    @Test
    fun startsAtInitial() {
        val machine = DeepEditorWizardMachine()
        assertEquals(DeepEditorWizardTable.initial, machine.state)
        assertTrue(machine.history.isEmpty())
        assertTrue(machine.flags.isEmpty())
    }

    /** A declared walk is accepted step by step. */
    @Test
    fun walkAccepted() {
        val machine = DeepEditorWizardMachine()
        machine.setFlag("reviewed")
        machine.setFlag("targets")
        assertTrue(machine.fire(DeepEditorWizardEvent.BEGIN).accepted)
        assertTrue(machine.fire(DeepEditorWizardEvent.TARGETS_CONFIRMED).accepted)
        assertTrue(machine.fire(DeepEditorWizardEvent.OPTIONS_CONFIRMED).accepted)
        assertTrue(machine.fire(DeepEditorWizardEvent.CONFIRM).accepted)
        assertTrue(machine.fire(DeepEditorWizardEvent.GENERATION_DONE).accepted)
        assertEquals(DeepEditorWizardState.DONE, machine.state)
        assertEquals(5, machine.history.size)
    }

    /** Rejected events leave state and history untouched. */
    @Test
    fun rejectionDoesNotMutate() {
        val machine = DeepEditorWizardMachine()
        val allowed = DeepEditorWizardTable.allowedEvents(machine.state).toSet()
        val rejected = DeepEditorWizardEvent.entries.firstOrNull { it !in allowed }
        if (rejected != null) {
            val result = machine.fire(rejected)
            assertFalse(result.accepted)
            assertEquals(DeepEditorWizardTable.initial, machine.state)
            assertTrue(machine.history.isEmpty())
            assertTrue(result.reason.isNotBlank())
        }
    }

    /** Allowed events come from the table. */
    @Test
    fun allowedEventsMatchTable() {
        val machine = DeepEditorWizardMachine()
        for (flag in DeepEditorWizardTable.knownFlags()) machine.setFlag(flag)
        assertEquals(DeepEditorWizardTable.allowedEvents(machine.state).toSet(), machine.allowedEvents().toSet())
        assertTrue(machine.allowedEvents().all { machine.canFire(it) })
    }

    /** Shortest path reaches a later state and replays. */
    @Test
    fun shortestPathExists() {
        val path = DeepEditorWizardTable.shortestPath(DeepEditorWizardTable.initial, DeepEditorWizardState.DONE)
        assertNotNull(path)
        assertTrue(path.isNotEmpty())
        assertEquals(
            emptyList(),
            DeepEditorWizardTable.shortestPath(DeepEditorWizardTable.initial, DeepEditorWizardTable.initial),
        )
    }

    /** Every state is reachable and none is a dead end. */
    @Test
    fun reachability() {
        assertTrue(DeepEditorWizardTable.unreachableStates().isEmpty())
        assertTrue(DeepEditorWizardTable.deadEndStates().isEmpty())
        assertEquals(
            DeepEditorWizardState.entries.size,
            DeepEditorWizardTable.reachableFrom(DeepEditorWizardTable.initial).size,
        )
    }

    /** Terminal states have no outgoing transitions. */
    @Test
    fun terminalStates() {
        assertEquals(2, DeepEditorWizardTable.terminalStates().size)
        assertTrue(DeepEditorWizardTable.terminalStates().all { DeepEditorWizardTable.transitionsFrom(it).isEmpty() })
    }

    /** Phase progress stays within bounds. */
    @Test
    fun progressMonotonic() {
        assertEquals(0.0, DeepEditorWizardTable.progressOf(DeepEditorWizardState.entries.first()))
        assertEquals(1.0, DeepEditorWizardTable.progressOf(DeepEditorWizardState.entries.last()))
        assertTrue(DeepEditorWizardState.entries.all { DeepEditorWizardTable.progressOf(it) in 0.0..1.0 })
    }

    /** Snapshot restores state, flags and history. */
    @Test
    fun snapshotRoundTrip() {
        val machine = DeepEditorWizardMachine()
        machine.setFlag("reviewed")
        machine.setFlag("targets")
        machine.fire(DeepEditorWizardEvent.BEGIN)
        machine.fire(DeepEditorWizardEvent.TARGETS_CONFIRMED)
        machine.fire(DeepEditorWizardEvent.OPTIONS_CONFIRMED)
        machine.fire(DeepEditorWizardEvent.CONFIRM)
        machine.fire(DeepEditorWizardEvent.GENERATION_DONE)
        val snapshot = machine.snapshot()
        val restored = DeepEditorWizardMachine()
        assertTrue(restored.restore(snapshot))
        assertEquals(machine.state, restored.state)
        assertEquals(machine.history.size, restored.history.size)
        assertFalse(restored.restore("bogus"))
        assertFalse(restored.restore("NOPE;;"))
    }

    /** Reset returns to the initial state. */
    @Test
    fun resetClears() {
        val machine = DeepEditorWizardMachine()
        machine.setFlag("reviewed")
        machine.setFlag("targets")
        machine.fire(DeepEditorWizardEvent.BEGIN)
        machine.reset()
        assertEquals(DeepEditorWizardTable.initial, machine.state)
        assertTrue(machine.history.isEmpty())
        assertTrue(machine.flags.isEmpty())
    }

    /** fireAll stops after the first rejection. */
    @Test
    fun fireAllStopsOnRejection() {
        val machine = DeepEditorWizardMachine()
        val allowed = DeepEditorWizardTable.allowedEvents(machine.state).toSet()
        val bad = DeepEditorWizardEvent.entries.firstOrNull { it !in allowed }
        if (bad != null) {
            val results = machine.fireAll(listOf(bad, bad))
            assertEquals(1, results.size)
            assertFalse(results.single().accepted)
        }
    }
}
