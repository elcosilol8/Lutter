package dev.rotalex.lutter.codegen.multitarget.deepening.reactnative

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
class DrnLayoutEmittersTest {
    @Test
    fun columnDefaultGolden() {
        val result = DrnColumnEmitter.emit(DrnColumnEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-column", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun columnVariantsAndProps() {
        assertEquals(6, DrnColumnEmitter.variantNames().size)
        assertTrue(DrnColumnEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnColumnEmitter.declaredLosses().isNotEmpty())
        assertEquals("Column", DrnColumnEmitter.declaredLosses().first().component)
    }

    @Test
    fun columnUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-column"),
                "Column",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnColumnEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun columnStateDecision() {
        val node = DrnColumnEmitter.defaultNode()
        assertEquals(false || DrnState.needsState(node), DrnColumnEmitter.needsState(node))
        assertTrue(DrnColumnEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun columnDispatcherMatchesEmitter() {
        val node = DrnColumnEmitter.defaultNode()
        val direct = DrnColumnEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun columnLossCatalog() {
        assertEquals("View", DrnCatalog.columnName())
        assertEquals(DrnColumnEmitter.supportedProps(), DrnCatalog.columnSupported())
        assertEquals(DrnColumnEmitter.lostProps(), DrnCatalog.columnLost())
        assertEquals(DrnColumnEmitter.variantNames(), DrnCatalog.columnVariants())
    }

    @Test
    fun rowDefaultGolden() {
        val result = DrnRowEmitter.emit(DrnRowEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-row", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun rowVariantsAndProps() {
        assertEquals(6, DrnRowEmitter.variantNames().size)
        assertTrue(DrnRowEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnRowEmitter.declaredLosses().isNotEmpty())
        assertEquals("Row", DrnRowEmitter.declaredLosses().first().component)
    }

    @Test
    fun rowUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-row"),
                "Row",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnRowEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun rowStateDecision() {
        val node = DrnRowEmitter.defaultNode()
        assertEquals(false || DrnState.needsState(node), DrnRowEmitter.needsState(node))
        assertTrue(DrnRowEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun rowDispatcherMatchesEmitter() {
        val node = DrnRowEmitter.defaultNode()
        val direct = DrnRowEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun rowLossCatalog() {
        assertEquals("View", DrnCatalog.rowName())
        assertEquals(DrnRowEmitter.supportedProps(), DrnCatalog.rowSupported())
        assertEquals(DrnRowEmitter.lostProps(), DrnCatalog.rowLost())
        assertEquals(DrnRowEmitter.variantNames(), DrnCatalog.rowVariants())
    }

    @Test
    fun boxDefaultGolden() {
        val result = DrnBoxEmitter.emit(DrnBoxEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-box", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun boxVariantsAndProps() {
        assertEquals(5, DrnBoxEmitter.variantNames().size)
        assertTrue(DrnBoxEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnBoxEmitter.declaredLosses().isNotEmpty())
        assertEquals("Box", DrnBoxEmitter.declaredLosses().first().component)
    }

    @Test
    fun boxUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-box"),
                "Box",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnBoxEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun boxStateDecision() {
        val node = DrnBoxEmitter.defaultNode()
        assertEquals(false || DrnState.needsState(node), DrnBoxEmitter.needsState(node))
        assertTrue(DrnBoxEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun boxDispatcherMatchesEmitter() {
        val node = DrnBoxEmitter.defaultNode()
        val direct = DrnBoxEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun boxLossCatalog() {
        assertEquals("View", DrnCatalog.boxName())
        assertEquals(DrnBoxEmitter.supportedProps(), DrnCatalog.boxSupported())
        assertEquals(DrnBoxEmitter.lostProps(), DrnCatalog.boxLost())
        assertEquals(DrnBoxEmitter.variantNames(), DrnCatalog.boxVariants())
    }

    @Test
    fun spacerDefaultGolden() {
        val result = DrnSpacerEmitter.emit(DrnSpacerEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-spacer", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun spacerVariantsAndProps() {
        assertEquals(3, DrnSpacerEmitter.variantNames().size)
        assertTrue(DrnSpacerEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnSpacerEmitter.declaredLosses().isNotEmpty())
        assertEquals("Spacer", DrnSpacerEmitter.declaredLosses().first().component)
    }

    @Test
    fun spacerUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-spacer"),
                "Spacer",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnSpacerEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun spacerStateDecision() {
        val node = DrnSpacerEmitter.defaultNode()
        assertEquals(false || DrnState.needsState(node), DrnSpacerEmitter.needsState(node))
        assertTrue(DrnSpacerEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun spacerDispatcherMatchesEmitter() {
        val node = DrnSpacerEmitter.defaultNode()
        val direct = DrnSpacerEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun spacerLossCatalog() {
        assertEquals("View", DrnCatalog.spacerName())
        assertEquals(DrnSpacerEmitter.supportedProps(), DrnCatalog.spacerSupported())
        assertEquals(DrnSpacerEmitter.lostProps(), DrnCatalog.spacerLost())
        assertEquals(DrnSpacerEmitter.variantNames(), DrnCatalog.spacerVariants())
    }
}
