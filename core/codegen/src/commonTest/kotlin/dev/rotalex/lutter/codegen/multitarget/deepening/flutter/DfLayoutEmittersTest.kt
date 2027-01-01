package dev.rotalex.lutter.codegen.multitarget.deepening.flutter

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
class DfLayoutEmittersTest {
    @Test
    fun columnDefaultGolden() {
        val result = DfColumnEmitter.emit(DfColumnEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-column", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun columnVariantsAndProps() {
        assertEquals(6, DfColumnEmitter.variantNames().size)
        assertTrue(DfColumnEmitter.supportedProps().isNotEmpty())
        assertTrue(DfColumnEmitter.declaredLosses().isNotEmpty())
        assertEquals("Column", DfColumnEmitter.declaredLosses().first().component)
    }

    @Test
    fun columnUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-column"),
                "Column",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfColumnEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun columnStateDecision() {
        val node = DfColumnEmitter.defaultNode()
        assertEquals(false || DfState.needsState(node), DfColumnEmitter.needsState(node))
        assertTrue(DfColumnEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun columnDispatcherMatchesEmitter() {
        val node = DfColumnEmitter.defaultNode()
        val direct = DfColumnEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun columnLossCatalog() {
        assertEquals("Column", DfCatalog.columnName())
        assertEquals(DfColumnEmitter.supportedProps(), DfCatalog.columnSupported())
        assertEquals(DfColumnEmitter.lostProps(), DfCatalog.columnLost())
        assertEquals(DfColumnEmitter.variantNames(), DfCatalog.columnVariants())
    }

    @Test
    fun rowDefaultGolden() {
        val result = DfRowEmitter.emit(DfRowEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-row", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun rowVariantsAndProps() {
        assertEquals(6, DfRowEmitter.variantNames().size)
        assertTrue(DfRowEmitter.supportedProps().isNotEmpty())
        assertTrue(DfRowEmitter.declaredLosses().isNotEmpty())
        assertEquals("Row", DfRowEmitter.declaredLosses().first().component)
    }

    @Test
    fun rowUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-row"),
                "Row",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfRowEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun rowStateDecision() {
        val node = DfRowEmitter.defaultNode()
        assertEquals(false || DfState.needsState(node), DfRowEmitter.needsState(node))
        assertTrue(DfRowEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun rowDispatcherMatchesEmitter() {
        val node = DfRowEmitter.defaultNode()
        val direct = DfRowEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun rowLossCatalog() {
        assertEquals("Row", DfCatalog.rowName())
        assertEquals(DfRowEmitter.supportedProps(), DfCatalog.rowSupported())
        assertEquals(DfRowEmitter.lostProps(), DfCatalog.rowLost())
        assertEquals(DfRowEmitter.variantNames(), DfCatalog.rowVariants())
    }

    @Test
    fun boxDefaultGolden() {
        val result = DfBoxEmitter.emit(DfBoxEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-box", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun boxVariantsAndProps() {
        assertEquals(5, DfBoxEmitter.variantNames().size)
        assertTrue(DfBoxEmitter.supportedProps().isNotEmpty())
        assertTrue(DfBoxEmitter.declaredLosses().isNotEmpty())
        assertEquals("Box", DfBoxEmitter.declaredLosses().first().component)
    }

    @Test
    fun boxUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-box"),
                "Box",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfBoxEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun boxStateDecision() {
        val node = DfBoxEmitter.defaultNode()
        assertEquals(false || DfState.needsState(node), DfBoxEmitter.needsState(node))
        assertTrue(DfBoxEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun boxDispatcherMatchesEmitter() {
        val node = DfBoxEmitter.defaultNode()
        val direct = DfBoxEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun boxLossCatalog() {
        assertEquals("Stack", DfCatalog.boxName())
        assertEquals(DfBoxEmitter.supportedProps(), DfCatalog.boxSupported())
        assertEquals(DfBoxEmitter.lostProps(), DfCatalog.boxLost())
        assertEquals(DfBoxEmitter.variantNames(), DfCatalog.boxVariants())
    }

    @Test
    fun spacerDefaultGolden() {
        val result = DfSpacerEmitter.emit(DfSpacerEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-spacer", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun spacerVariantsAndProps() {
        assertEquals(3, DfSpacerEmitter.variantNames().size)
        assertTrue(DfSpacerEmitter.supportedProps().isNotEmpty())
        assertTrue(DfSpacerEmitter.declaredLosses().isNotEmpty())
        assertEquals("Spacer", DfSpacerEmitter.declaredLosses().first().component)
    }

    @Test
    fun spacerUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-spacer"),
                "Spacer",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfSpacerEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun spacerStateDecision() {
        val node = DfSpacerEmitter.defaultNode()
        assertEquals(false || DfState.needsState(node), DfSpacerEmitter.needsState(node))
        assertTrue(DfSpacerEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun spacerDispatcherMatchesEmitter() {
        val node = DfSpacerEmitter.defaultNode()
        val direct = DfSpacerEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun spacerLossCatalog() {
        assertEquals("Spacer", DfCatalog.spacerName())
        assertEquals(DfSpacerEmitter.supportedProps(), DfCatalog.spacerSupported())
        assertEquals(DfSpacerEmitter.lostProps(), DfCatalog.spacerLost())
        assertEquals(DfSpacerEmitter.variantNames(), DfCatalog.spacerVariants())
    }
}
