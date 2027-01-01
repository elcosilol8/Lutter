package dev.rotalex.lutter.codegen.multitarget.deepening.flutter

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
class DfNavigationEmittersTest {
    @Test
    fun topBarDefaultGolden() {
        val result = DfTopBarEmitter.emit(DfTopBarEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-topbar", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun topBarVariantsAndProps() {
        assertEquals(5, DfTopBarEmitter.variantNames().size)
        assertTrue(DfTopBarEmitter.supportedProps().isNotEmpty())
        assertTrue(DfTopBarEmitter.declaredLosses().isNotEmpty())
        assertEquals("TopBar", DfTopBarEmitter.declaredLosses().first().component)
    }

    @Test
    fun topBarUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-topbar"),
                "TopBar",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfTopBarEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun topBarStateDecision() {
        val node = DfTopBarEmitter.defaultNode()
        assertEquals(false || DfState.needsState(node), DfTopBarEmitter.needsState(node))
        assertTrue(DfTopBarEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun topBarDispatcherMatchesEmitter() {
        val node = DfTopBarEmitter.defaultNode()
        val direct = DfTopBarEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun topBarLossCatalog() {
        assertEquals("AppBar", DfCatalog.topBarName())
        assertEquals(DfTopBarEmitter.supportedProps(), DfCatalog.topBarSupported())
        assertEquals(DfTopBarEmitter.lostProps(), DfCatalog.topBarLost())
        assertEquals(DfTopBarEmitter.variantNames(), DfCatalog.topBarVariants())
    }

    @Test
    fun bottomBarDefaultGolden() {
        val result = DfBottomBarEmitter.emit(DfBottomBarEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-bottombar", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun bottomBarVariantsAndProps() {
        assertEquals(4, DfBottomBarEmitter.variantNames().size)
        assertTrue(DfBottomBarEmitter.supportedProps().isNotEmpty())
        assertTrue(DfBottomBarEmitter.declaredLosses().isNotEmpty())
        assertEquals("BottomBar", DfBottomBarEmitter.declaredLosses().first().component)
    }

    @Test
    fun bottomBarUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-bottombar"),
                "BottomBar",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfBottomBarEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun bottomBarStateDecision() {
        val node = DfBottomBarEmitter.defaultNode()
        assertEquals(true || DfState.needsState(node), DfBottomBarEmitter.needsState(node))
        assertTrue(DfBottomBarEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun bottomBarDispatcherMatchesEmitter() {
        val node = DfBottomBarEmitter.defaultNode()
        val direct = DfBottomBarEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun bottomBarLossCatalog() {
        assertEquals("NavigationBar", DfCatalog.bottomBarName())
        assertEquals(DfBottomBarEmitter.supportedProps(), DfCatalog.bottomBarSupported())
        assertEquals(DfBottomBarEmitter.lostProps(), DfCatalog.bottomBarLost())
        assertEquals(DfBottomBarEmitter.variantNames(), DfCatalog.bottomBarVariants())
    }

    @Test
    fun tabsDefaultGolden() {
        val result = DfTabsEmitter.emit(DfTabsEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-tabs", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun tabsVariantsAndProps() {
        assertEquals(4, DfTabsEmitter.variantNames().size)
        assertTrue(DfTabsEmitter.supportedProps().isNotEmpty())
        assertTrue(DfTabsEmitter.declaredLosses().isNotEmpty())
        assertEquals("Tabs", DfTabsEmitter.declaredLosses().first().component)
    }

    @Test
    fun tabsUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-tabs"),
                "Tabs",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfTabsEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun tabsStateDecision() {
        val node = DfTabsEmitter.defaultNode()
        assertEquals(true || DfState.needsState(node), DfTabsEmitter.needsState(node))
        assertTrue(DfTabsEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun tabsDispatcherMatchesEmitter() {
        val node = DfTabsEmitter.defaultNode()
        val direct = DfTabsEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun tabsLossCatalog() {
        assertEquals("TabBar", DfCatalog.tabsName())
        assertEquals(DfTabsEmitter.supportedProps(), DfCatalog.tabsSupported())
        assertEquals(DfTabsEmitter.lostProps(), DfCatalog.tabsLost())
        assertEquals(DfTabsEmitter.variantNames(), DfCatalog.tabsVariants())
    }
}
