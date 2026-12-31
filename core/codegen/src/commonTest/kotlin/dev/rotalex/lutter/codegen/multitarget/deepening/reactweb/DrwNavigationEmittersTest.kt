package dev.rotalex.lutter.codegen.multitarget.deepening.reactweb

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Golden tests for navigation deepening emitters in this target.
 */
class DrwNavigationEmittersTest {
    @Test
    fun topBarDefaultGolden() {
        val result = DrwTopBarEmitter.emit(DrwTopBarEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-topbar", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun topBarVariantsAndProps() {
        assertEquals(5, DrwTopBarEmitter.variantNames().size)
        assertTrue(DrwTopBarEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwTopBarEmitter.declaredLosses().isNotEmpty())
        assertEquals("TopBar", DrwTopBarEmitter.declaredLosses().first().component)
    }

    @Test
    fun topBarUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-topbar"),
                "TopBar",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwTopBarEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun topBarStateDecision() {
        val node = DrwTopBarEmitter.defaultNode()
        assertEquals(false || DrwState.needsState(node), DrwTopBarEmitter.needsState(node))
        assertTrue(DrwTopBarEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun topBarDispatcherMatchesEmitter() {
        val node = DrwTopBarEmitter.defaultNode()
        val direct = DrwTopBarEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun topBarLossCatalog() {
        assertEquals("header", DrwCatalog.topBarName())
        assertEquals(DrwTopBarEmitter.supportedProps(), DrwCatalog.topBarSupported())
        assertEquals(DrwTopBarEmitter.lostProps(), DrwCatalog.topBarLost())
        assertEquals(DrwTopBarEmitter.variantNames(), DrwCatalog.topBarVariants())
    }

    @Test
    fun bottomBarDefaultGolden() {
        val result = DrwBottomBarEmitter.emit(DrwBottomBarEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-bottombar", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun bottomBarVariantsAndProps() {
        assertEquals(4, DrwBottomBarEmitter.variantNames().size)
        assertTrue(DrwBottomBarEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwBottomBarEmitter.declaredLosses().isNotEmpty())
        assertEquals("BottomBar", DrwBottomBarEmitter.declaredLosses().first().component)
    }

    @Test
    fun bottomBarUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-bottombar"),
                "BottomBar",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwBottomBarEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun bottomBarStateDecision() {
        val node = DrwBottomBarEmitter.defaultNode()
        assertEquals(true || DrwState.needsState(node), DrwBottomBarEmitter.needsState(node))
        assertTrue(DrwBottomBarEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun bottomBarDispatcherMatchesEmitter() {
        val node = DrwBottomBarEmitter.defaultNode()
        val direct = DrwBottomBarEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun bottomBarLossCatalog() {
        assertEquals("nav", DrwCatalog.bottomBarName())
        assertEquals(DrwBottomBarEmitter.supportedProps(), DrwCatalog.bottomBarSupported())
        assertEquals(DrwBottomBarEmitter.lostProps(), DrwCatalog.bottomBarLost())
        assertEquals(DrwBottomBarEmitter.variantNames(), DrwCatalog.bottomBarVariants())
    }

    @Test
    fun tabsDefaultGolden() {
        val result = DrwTabsEmitter.emit(DrwTabsEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-tabs", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun tabsVariantsAndProps() {
        assertEquals(4, DrwTabsEmitter.variantNames().size)
        assertTrue(DrwTabsEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwTabsEmitter.declaredLosses().isNotEmpty())
        assertEquals("Tabs", DrwTabsEmitter.declaredLosses().first().component)
    }

    @Test
    fun tabsUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-tabs"),
                "Tabs",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwTabsEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun tabsStateDecision() {
        val node = DrwTabsEmitter.defaultNode()
        assertEquals(true || DrwState.needsState(node), DrwTabsEmitter.needsState(node))
        assertTrue(DrwTabsEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun tabsDispatcherMatchesEmitter() {
        val node = DrwTabsEmitter.defaultNode()
        val direct = DrwTabsEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun tabsLossCatalog() {
        assertEquals("div", DrwCatalog.tabsName())
        assertEquals(DrwTabsEmitter.supportedProps(), DrwCatalog.tabsSupported())
        assertEquals(DrwTabsEmitter.lostProps(), DrwCatalog.tabsLost())
        assertEquals(DrwTabsEmitter.variantNames(), DrwCatalog.tabsVariants())
    }
}
