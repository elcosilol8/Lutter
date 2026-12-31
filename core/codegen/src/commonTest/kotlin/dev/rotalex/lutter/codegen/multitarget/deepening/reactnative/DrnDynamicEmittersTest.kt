package dev.rotalex.lutter.codegen.multitarget.deepening.reactnative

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
class DrnDynamicEmittersTest {
    @Test
    fun conditionalDefaultGolden() {
        val result = DrnConditionalEmitter.emit(DrnConditionalEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-conditional", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun conditionalVariantsAndProps() {
        assertEquals(3, DrnConditionalEmitter.variantNames().size)
        assertTrue(DrnConditionalEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnConditionalEmitter.declaredLosses().isNotEmpty())
        assertEquals("Conditional", DrnConditionalEmitter.declaredLosses().first().component)
    }

    @Test
    fun conditionalUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-conditional"),
                "Conditional",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnConditionalEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun conditionalStateDecision() {
        val node = DrnConditionalEmitter.defaultNode()
        assertEquals(false || DrnState.needsState(node), DrnConditionalEmitter.needsState(node))
        assertTrue(DrnConditionalEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun conditionalDispatcherMatchesEmitter() {
        val node = DrnConditionalEmitter.defaultNode()
        val direct = DrnConditionalEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun conditionalLossCatalog() {
        assertEquals("View", DrnCatalog.conditionalName())
        assertEquals(DrnConditionalEmitter.supportedProps(), DrnCatalog.conditionalSupported())
        assertEquals(DrnConditionalEmitter.lostProps(), DrnCatalog.conditionalLost())
        assertEquals(DrnConditionalEmitter.variantNames(), DrnCatalog.conditionalVariants())
    }

    @Test
    fun repeatDefaultGolden() {
        val result = DrnRepeatEmitter.emit(DrnRepeatEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-repeat", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun repeatVariantsAndProps() {
        assertEquals(4, DrnRepeatEmitter.variantNames().size)
        assertTrue(DrnRepeatEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnRepeatEmitter.declaredLosses().isNotEmpty())
        assertEquals("Repeat", DrnRepeatEmitter.declaredLosses().first().component)
    }

    @Test
    fun repeatUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-repeat"),
                "Repeat",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnRepeatEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun repeatStateDecision() {
        val node = DrnRepeatEmitter.defaultNode()
        assertEquals(false || DrnState.needsState(node), DrnRepeatEmitter.needsState(node))
        assertTrue(DrnRepeatEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun repeatDispatcherMatchesEmitter() {
        val node = DrnRepeatEmitter.defaultNode()
        val direct = DrnRepeatEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun repeatLossCatalog() {
        assertEquals("FlatList", DrnCatalog.repeatName())
        assertEquals(DrnRepeatEmitter.supportedProps(), DrnCatalog.repeatSupported())
        assertEquals(DrnRepeatEmitter.lostProps(), DrnCatalog.repeatLost())
        assertEquals(DrnRepeatEmitter.variantNames(), DrnCatalog.repeatVariants())
    }

    @Test
    fun componentInstanceDefaultGolden() {
        val result = DrnComponentInstanceEmitter.emit(DrnComponentInstanceEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("Sample keyValue", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun componentInstanceVariantsAndProps() {
        assertEquals(3, DrnComponentInstanceEmitter.variantNames().size)
        assertTrue(DrnComponentInstanceEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnComponentInstanceEmitter.declaredLosses().isNotEmpty())
        assertEquals("ComponentInstance", DrnComponentInstanceEmitter.declaredLosses().first().component)
    }

    @Test
    fun componentInstanceUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-componentinstance"),
                "ComponentInstance",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnComponentInstanceEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun componentInstanceStateDecision() {
        val node = DrnComponentInstanceEmitter.defaultNode()
        assertEquals(false || DrnState.needsState(node), DrnComponentInstanceEmitter.needsState(node))
        assertTrue(DrnComponentInstanceEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun componentInstanceDispatcherMatchesEmitter() {
        val node = DrnComponentInstanceEmitter.defaultNode()
        val direct = DrnComponentInstanceEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun componentInstanceLossCatalog() {
        assertEquals("Component", DrnCatalog.componentInstanceName())
        assertEquals(DrnComponentInstanceEmitter.supportedProps(), DrnCatalog.componentInstanceSupported())
        assertEquals(DrnComponentInstanceEmitter.lostProps(), DrnCatalog.componentInstanceLost())
        assertEquals(DrnComponentInstanceEmitter.variantNames(), DrnCatalog.componentInstanceVariants())
    }
}
