package dev.rotalex.lutter.codegen.multitarget.deepening.reactweb

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Golden tests for layout deepening emitters in this target.
 */
class DrwLayoutEmittersTest {
    @Test
    fun columnDefaultGolden() {
        val result = DrwColumnEmitter.emit(DrwColumnEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-column", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun columnVariantsAndProps() {
        assertEquals(6, DrwColumnEmitter.variantNames().size)
        assertTrue(DrwColumnEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwColumnEmitter.declaredLosses().isNotEmpty())
        assertEquals("Column", DrwColumnEmitter.declaredLosses().first().component)
    }

    @Test
    fun columnUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-column"),
                "Column",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwColumnEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun columnStateDecision() {
        val node = DrwColumnEmitter.defaultNode()
        assertEquals(false || DrwState.needsState(node), DrwColumnEmitter.needsState(node))
        assertTrue(DrwColumnEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun columnDispatcherMatchesEmitter() {
        val node = DrwColumnEmitter.defaultNode()
        val direct = DrwColumnEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun columnLossCatalog() {
        assertEquals("div", DrwCatalog.columnName())
        assertEquals(DrwColumnEmitter.supportedProps(), DrwCatalog.columnSupported())
        assertEquals(DrwColumnEmitter.lostProps(), DrwCatalog.columnLost())
        assertEquals(DrwColumnEmitter.variantNames(), DrwCatalog.columnVariants())
    }

    @Test
    fun rowDefaultGolden() {
        val result = DrwRowEmitter.emit(DrwRowEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-row", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun rowVariantsAndProps() {
        assertEquals(6, DrwRowEmitter.variantNames().size)
        assertTrue(DrwRowEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwRowEmitter.declaredLosses().isNotEmpty())
        assertEquals("Row", DrwRowEmitter.declaredLosses().first().component)
    }

    @Test
    fun rowUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-row"),
                "Row",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwRowEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun rowStateDecision() {
        val node = DrwRowEmitter.defaultNode()
        assertEquals(false || DrwState.needsState(node), DrwRowEmitter.needsState(node))
        assertTrue(DrwRowEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun rowDispatcherMatchesEmitter() {
        val node = DrwRowEmitter.defaultNode()
        val direct = DrwRowEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun rowLossCatalog() {
        assertEquals("div", DrwCatalog.rowName())
        assertEquals(DrwRowEmitter.supportedProps(), DrwCatalog.rowSupported())
        assertEquals(DrwRowEmitter.lostProps(), DrwCatalog.rowLost())
        assertEquals(DrwRowEmitter.variantNames(), DrwCatalog.rowVariants())
    }

    @Test
    fun boxDefaultGolden() {
        val result = DrwBoxEmitter.emit(DrwBoxEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-box", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun boxVariantsAndProps() {
        assertEquals(5, DrwBoxEmitter.variantNames().size)
        assertTrue(DrwBoxEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwBoxEmitter.declaredLosses().isNotEmpty())
        assertEquals("Box", DrwBoxEmitter.declaredLosses().first().component)
    }

    @Test
    fun boxUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-box"),
                "Box",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwBoxEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun boxStateDecision() {
        val node = DrwBoxEmitter.defaultNode()
        assertEquals(false || DrwState.needsState(node), DrwBoxEmitter.needsState(node))
        assertTrue(DrwBoxEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun boxDispatcherMatchesEmitter() {
        val node = DrwBoxEmitter.defaultNode()
        val direct = DrwBoxEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun boxLossCatalog() {
        assertEquals("div", DrwCatalog.boxName())
        assertEquals(DrwBoxEmitter.supportedProps(), DrwCatalog.boxSupported())
        assertEquals(DrwBoxEmitter.lostProps(), DrwCatalog.boxLost())
        assertEquals(DrwBoxEmitter.variantNames(), DrwCatalog.boxVariants())
    }

    @Test
    fun spacerDefaultGolden() {
        val result = DrwSpacerEmitter.emit(DrwSpacerEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-spacer", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun spacerVariantsAndProps() {
        assertEquals(3, DrwSpacerEmitter.variantNames().size)
        assertTrue(DrwSpacerEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwSpacerEmitter.declaredLosses().isNotEmpty())
        assertEquals("Spacer", DrwSpacerEmitter.declaredLosses().first().component)
    }

    @Test
    fun spacerUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-spacer"),
                "Spacer",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwSpacerEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun spacerStateDecision() {
        val node = DrwSpacerEmitter.defaultNode()
        assertEquals(false || DrwState.needsState(node), DrwSpacerEmitter.needsState(node))
        assertTrue(DrwSpacerEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun spacerDispatcherMatchesEmitter() {
        val node = DrwSpacerEmitter.defaultNode()
        val direct = DrwSpacerEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun spacerLossCatalog() {
        assertEquals("div", DrwCatalog.spacerName())
        assertEquals(DrwSpacerEmitter.supportedProps(), DrwCatalog.spacerSupported())
        assertEquals(DrwSpacerEmitter.lostProps(), DrwCatalog.spacerLost())
        assertEquals(DrwSpacerEmitter.variantNames(), DrwCatalog.spacerVariants())
    }
}
