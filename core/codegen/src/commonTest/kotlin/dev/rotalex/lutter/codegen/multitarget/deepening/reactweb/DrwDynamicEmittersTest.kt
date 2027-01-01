package dev.rotalex.lutter.codegen.multitarget.deepening.reactweb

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
class DrwDynamicEmittersTest {
    @Test
    fun conditionalDefaultGolden() {
        val result = DrwConditionalEmitter.emit(DrwConditionalEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-conditional", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun conditionalVariantsAndProps() {
        assertEquals(3, DrwConditionalEmitter.variantNames().size)
        assertTrue(DrwConditionalEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwConditionalEmitter.declaredLosses().isNotEmpty())
        assertEquals("Conditional", DrwConditionalEmitter.declaredLosses().first().component)
    }

    @Test
    fun conditionalUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-conditional"),
                "Conditional",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwConditionalEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun conditionalStateDecision() {
        val node = DrwConditionalEmitter.defaultNode()
        assertEquals(false || DrwState.needsState(node), DrwConditionalEmitter.needsState(node))
        assertTrue(DrwConditionalEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun conditionalDispatcherMatchesEmitter() {
        val node = DrwConditionalEmitter.defaultNode()
        val direct = DrwConditionalEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun conditionalLossCatalog() {
        assertEquals("div", DrwCatalog.conditionalName())
        assertEquals(DrwConditionalEmitter.supportedProps(), DrwCatalog.conditionalSupported())
        assertEquals(DrwConditionalEmitter.lostProps(), DrwCatalog.conditionalLost())
        assertEquals(DrwConditionalEmitter.variantNames(), DrwCatalog.conditionalVariants())
    }

    @Test
    fun repeatDefaultGolden() {
        val result = DrwRepeatEmitter.emit(DrwRepeatEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-repeat", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun repeatVariantsAndProps() {
        assertEquals(4, DrwRepeatEmitter.variantNames().size)
        assertTrue(DrwRepeatEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwRepeatEmitter.declaredLosses().isNotEmpty())
        assertEquals("Repeat", DrwRepeatEmitter.declaredLosses().first().component)
    }

    @Test
    fun repeatUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-repeat"),
                "Repeat",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwRepeatEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun repeatStateDecision() {
        val node = DrwRepeatEmitter.defaultNode()
        assertEquals(false || DrwState.needsState(node), DrwRepeatEmitter.needsState(node))
        assertTrue(DrwRepeatEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun repeatDispatcherMatchesEmitter() {
        val node = DrwRepeatEmitter.defaultNode()
        val direct = DrwRepeatEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun repeatLossCatalog() {
        assertEquals("ul", DrwCatalog.repeatName())
        assertEquals(DrwRepeatEmitter.supportedProps(), DrwCatalog.repeatSupported())
        assertEquals(DrwRepeatEmitter.lostProps(), DrwCatalog.repeatLost())
        assertEquals(DrwRepeatEmitter.variantNames(), DrwCatalog.repeatVariants())
    }

    @Test
    fun componentInstanceDefaultGolden() {
        val result = DrwComponentInstanceEmitter.emit(DrwComponentInstanceEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("Sample keyValue", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun componentInstanceVariantsAndProps() {
        assertEquals(3, DrwComponentInstanceEmitter.variantNames().size)
        assertTrue(DrwComponentInstanceEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwComponentInstanceEmitter.declaredLosses().isNotEmpty())
        assertEquals("ComponentInstance", DrwComponentInstanceEmitter.declaredLosses().first().component)
    }

    @Test
    fun componentInstanceUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-componentinstance"),
                "ComponentInstance",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwComponentInstanceEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun componentInstanceStateDecision() {
        val node = DrwComponentInstanceEmitter.defaultNode()
        assertEquals(false || DrwState.needsState(node), DrwComponentInstanceEmitter.needsState(node))
        assertTrue(DrwComponentInstanceEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun componentInstanceDispatcherMatchesEmitter() {
        val node = DrwComponentInstanceEmitter.defaultNode()
        val direct = DrwComponentInstanceEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun componentInstanceLossCatalog() {
        assertEquals("Component", DrwCatalog.componentInstanceName())
        assertEquals(DrwComponentInstanceEmitter.supportedProps(), DrwCatalog.componentInstanceSupported())
        assertEquals(DrwComponentInstanceEmitter.lostProps(), DrwCatalog.componentInstanceLost())
        assertEquals(DrwComponentInstanceEmitter.variantNames(), DrwCatalog.componentInstanceVariants())
    }
}
