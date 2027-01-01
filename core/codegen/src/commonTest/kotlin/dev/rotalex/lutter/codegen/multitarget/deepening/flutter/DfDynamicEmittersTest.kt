package dev.rotalex.lutter.codegen.multitarget.deepening.flutter

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Golden tests for dynamic deepening emitters in this target.
 */
class DfDynamicEmittersTest {
    @Test
    fun conditionalDefaultGolden() {
        val result = DfConditionalEmitter.emit(DfConditionalEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-conditional", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun conditionalVariantsAndProps() {
        assertEquals(3, DfConditionalEmitter.variantNames().size)
        assertTrue(DfConditionalEmitter.supportedProps().isNotEmpty())
        assertTrue(DfConditionalEmitter.declaredLosses().isNotEmpty())
        assertEquals("Conditional", DfConditionalEmitter.declaredLosses().first().component)
    }

    @Test
    fun conditionalUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-conditional"),
                "Conditional",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfConditionalEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun conditionalStateDecision() {
        val node = DfConditionalEmitter.defaultNode()
        assertEquals(false || DfState.needsState(node), DfConditionalEmitter.needsState(node))
        assertTrue(DfConditionalEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun conditionalDispatcherMatchesEmitter() {
        val node = DfConditionalEmitter.defaultNode()
        val direct = DfConditionalEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun conditionalLossCatalog() {
        assertEquals("Visibility", DfCatalog.conditionalName())
        assertEquals(DfConditionalEmitter.supportedProps(), DfCatalog.conditionalSupported())
        assertEquals(DfConditionalEmitter.lostProps(), DfCatalog.conditionalLost())
        assertEquals(DfConditionalEmitter.variantNames(), DfCatalog.conditionalVariants())
    }

    @Test
    fun repeatDefaultGolden() {
        val result = DfRepeatEmitter.emit(DfRepeatEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-repeat", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun repeatVariantsAndProps() {
        assertEquals(4, DfRepeatEmitter.variantNames().size)
        assertTrue(DfRepeatEmitter.supportedProps().isNotEmpty())
        assertTrue(DfRepeatEmitter.declaredLosses().isNotEmpty())
        assertEquals("Repeat", DfRepeatEmitter.declaredLosses().first().component)
    }

    @Test
    fun repeatUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-repeat"),
                "Repeat",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfRepeatEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun repeatStateDecision() {
        val node = DfRepeatEmitter.defaultNode()
        assertEquals(false || DfState.needsState(node), DfRepeatEmitter.needsState(node))
        assertTrue(DfRepeatEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun repeatDispatcherMatchesEmitter() {
        val node = DfRepeatEmitter.defaultNode()
        val direct = DfRepeatEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun repeatLossCatalog() {
        assertEquals("ListView.builder", DfCatalog.repeatName())
        assertEquals(DfRepeatEmitter.supportedProps(), DfCatalog.repeatSupported())
        assertEquals(DfRepeatEmitter.lostProps(), DfCatalog.repeatLost())
        assertEquals(DfRepeatEmitter.variantNames(), DfCatalog.repeatVariants())
    }

    @Test
    fun componentInstanceDefaultGolden() {
        val result = DfComponentInstanceEmitter.emit(DfComponentInstanceEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("Sample keyValue", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun componentInstanceVariantsAndProps() {
        assertEquals(3, DfComponentInstanceEmitter.variantNames().size)
        assertTrue(DfComponentInstanceEmitter.supportedProps().isNotEmpty())
        assertTrue(DfComponentInstanceEmitter.declaredLosses().isNotEmpty())
        assertEquals("ComponentInstance", DfComponentInstanceEmitter.declaredLosses().first().component)
    }

    @Test
    fun componentInstanceUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-componentinstance"),
                "ComponentInstance",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfComponentInstanceEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun componentInstanceStateDecision() {
        val node = DfComponentInstanceEmitter.defaultNode()
        assertEquals(false || DfState.needsState(node), DfComponentInstanceEmitter.needsState(node))
        assertTrue(DfComponentInstanceEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun componentInstanceDispatcherMatchesEmitter() {
        val node = DfComponentInstanceEmitter.defaultNode()
        val direct = DfComponentInstanceEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun componentInstanceLossCatalog() {
        assertEquals("Widget", DfCatalog.componentInstanceName())
        assertEquals(DfComponentInstanceEmitter.supportedProps(), DfCatalog.componentInstanceSupported())
        assertEquals(DfComponentInstanceEmitter.lostProps(), DfCatalog.componentInstanceLost())
        assertEquals(DfComponentInstanceEmitter.variantNames(), DfCatalog.componentInstanceVariants())
    }
}
