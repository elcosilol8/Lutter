package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtTarget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WorkspaceLayoutTest {
    @Test
    fun defaultLayoutDocksPanels() {
        val layout = MtWorkspaceLayout()
        assertEquals(MtDockSide.LEFT, layout.sideOf(MtPanel.OUTLINE))
        assertEquals(MtDockSide.RIGHT, layout.sideOf(MtPanel.INSPECTOR))
        assertEquals(MtDockSide.BOTTOM, layout.sideOf(MtPanel.DIAGNOSTICS))
        assertFalse(layout.isVisible(MtPanel.PREVIEW))
        assertTrue(layout.leftWidth() > 0.0)
        assertTrue(layout.rightWidth() > 0.0)
    }

    @Test
    fun canvasRectSubtractsPanels() {
        val layout = MtWorkspaceLayout()
        val rect = layout.canvasRect(MtSize(1600.0, 900.0))
        assertEquals(layout.leftWidth(), rect.left)
        assertEquals(
            1600.0 - layout.leftWidth() - layout.rightWidth(),
            rect.width,
        )
        assertEquals(900.0 - layout.bottomHeight(), rect.height)
    }

    @Test
    fun canvasNeverCrushedBelowMinimum() {
        val layout = MtWorkspaceLayout()
        val rect = layout.canvasRect(MtSize(700.0, 500.0))
        assertTrue(rect.width >= MtWorkspaceLayout.MIN_CANVAS_WIDTH)
        assertTrue(layout.shouldCompact(700.0))
        assertFalse(layout.shouldCompact(1920.0))
    }

    @Test
    fun compactHidesSidePanelsExceptInspector() {
        val compact = MtWorkspaceLayout().compacted()
        assertFalse(compact.isVisible(MtPanel.OUTLINE))
        assertFalse(compact.isVisible(MtPanel.PALETTE))
        assertTrue(compact.isVisible(MtPanel.INSPECTOR))
        assertTrue(compact.isVisible(MtPanel.DIAGNOSTICS))
    }

    @Test
    fun toggleAndResizeClamp() {
        var layout = MtWorkspaceLayout()
        layout = layout.toggle(MtPanel.OUTLINE)
        assertFalse(layout.isVisible(MtPanel.OUTLINE))
        layout = layout.toggle(MtPanel.OUTLINE)
        assertTrue(layout.isVisible(MtPanel.OUTLINE))
        layout = layout.resize(MtPanel.INSPECTOR, 10000.0)
        assertEquals(520.0, layout.sizeOf(MtPanel.INSPECTOR))
        layout = layout.resize(MtPanel.INSPECTOR, 10.0)
        assertEquals(220.0, layout.sizeOf(MtPanel.INSPECTOR))
    }

    @Test
    fun encodeDecodeRoundTrip() {
        val layout =
            MtWorkspaceLayout()
                .toggle(MtPanel.PREVIEW)
                .resize(MtPanel.OUTLINE, 280.0)
        val decoded = MtWorkspaceLayout.decode(layout.encode())
        assertEquals(layout.sideOf(MtPanel.PREVIEW), decoded.sideOf(MtPanel.PREVIEW))
        assertEquals(280.0, decoded.sizeOf(MtPanel.OUTLINE))
        assertEquals(
            MtWorkspaceLayout().encode(),
            MtWorkspaceLayout.decode("junk").encode(),
        )
    }

    @Test
    fun preferencesValidateAndConvert() {
        val preferences = MtEditorPreferences(snapThresholdScreen = 8.0)
        assertEquals(4.0, preferences.snapThresholdCanvas(2.0))
        assertEquals(16.0, preferences.snapThresholdCanvas(0.5))
        val assessment =
            mtAssessSwitch(
                MtTargetSelectorState.DEFAULT,
                MtTarget.ANDROID_XML,
                usedKinds = setOf("Conditional"),
                usedProps = emptySet(),
            )
        assertTrue(preferences.needsSwitchConfirmation(assessment))
        val relaxed = preferences.copy(confirmLossySwitch = false)
        assertFalse(relaxed.needsSwitchConfirmation(assessment))
    }
}
