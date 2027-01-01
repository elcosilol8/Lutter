package dev.rotalex.lutter.codegen.multitarget.deepening.reactnative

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
class DrnNavigationEmittersTest {
    @Test
    fun topBarDefaultGolden() {
        val result = DrnTopBarEmitter.emit(DrnTopBarEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-topbar", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun topBarVariantsAndProps() {
        assertEquals(5, DrnTopBarEmitter.variantNames().size)
        assertTrue(DrnTopBarEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnTopBarEmitter.declaredLosses().isNotEmpty())
        assertEquals("TopBar", DrnTopBarEmitter.declaredLosses().first().component)
    }

    @Test
    fun topBarUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-topbar"),
                "TopBar",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnTopBarEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun topBarStateDecision() {
        val node = DrnTopBarEmitter.defaultNode()
        assertEquals(false || DrnState.needsState(node), DrnTopBarEmitter.needsState(node))
        assertTrue(DrnTopBarEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun topBarDispatcherMatchesEmitter() {
        val node = DrnTopBarEmitter.defaultNode()
        val direct = DrnTopBarEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun topBarLossCatalog() {
        assertEquals("View", DrnCatalog.topBarName())
        assertEquals(DrnTopBarEmitter.supportedProps(), DrnCatalog.topBarSupported())
        assertEquals(DrnTopBarEmitter.lostProps(), DrnCatalog.topBarLost())
        assertEquals(DrnTopBarEmitter.variantNames(), DrnCatalog.topBarVariants())
    }

    @Test
    fun bottomBarDefaultGolden() {
        val result = DrnBottomBarEmitter.emit(DrnBottomBarEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-bottombar", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun bottomBarVariantsAndProps() {
        assertEquals(4, DrnBottomBarEmitter.variantNames().size)
        assertTrue(DrnBottomBarEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnBottomBarEmitter.declaredLosses().isNotEmpty())
        assertEquals("BottomBar", DrnBottomBarEmitter.declaredLosses().first().component)
    }

    @Test
    fun bottomBarUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-bottombar"),
                "BottomBar",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnBottomBarEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun bottomBarStateDecision() {
        val node = DrnBottomBarEmitter.defaultNode()
        assertEquals(true || DrnState.needsState(node), DrnBottomBarEmitter.needsState(node))
        assertTrue(DrnBottomBarEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun bottomBarDispatcherMatchesEmitter() {
        val node = DrnBottomBarEmitter.defaultNode()
        val direct = DrnBottomBarEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun bottomBarLossCatalog() {
        assertEquals("View", DrnCatalog.bottomBarName())
        assertEquals(DrnBottomBarEmitter.supportedProps(), DrnCatalog.bottomBarSupported())
        assertEquals(DrnBottomBarEmitter.lostProps(), DrnCatalog.bottomBarLost())
        assertEquals(DrnBottomBarEmitter.variantNames(), DrnCatalog.bottomBarVariants())
    }

    @Test
    fun tabsDefaultGolden() {
        val result = DrnTabsEmitter.emit(DrnTabsEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-tabs", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun tabsVariantsAndProps() {
        assertEquals(4, DrnTabsEmitter.variantNames().size)
        assertTrue(DrnTabsEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnTabsEmitter.declaredLosses().isNotEmpty())
        assertEquals("Tabs", DrnTabsEmitter.declaredLosses().first().component)
    }

    @Test
    fun tabsUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-tabs"),
                "Tabs",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnTabsEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun tabsStateDecision() {
        val node = DrnTabsEmitter.defaultNode()
        assertEquals(true || DrnState.needsState(node), DrnTabsEmitter.needsState(node))
        assertTrue(DrnTabsEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun tabsDispatcherMatchesEmitter() {
        val node = DrnTabsEmitter.defaultNode()
        val direct = DrnTabsEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun tabsLossCatalog() {
        assertEquals("View", DrnCatalog.tabsName())
        assertEquals(DrnTabsEmitter.supportedProps(), DrnCatalog.tabsSupported())
        assertEquals(DrnTabsEmitter.lostProps(), DrnCatalog.tabsLost())
        assertEquals(DrnTabsEmitter.variantNames(), DrnCatalog.tabsVariants())
    }
}
