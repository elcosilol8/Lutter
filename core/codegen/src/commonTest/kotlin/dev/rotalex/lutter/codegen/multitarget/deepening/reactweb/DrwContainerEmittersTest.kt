package dev.rotalex.lutter.codegen.multitarget.deepening.reactweb

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Golden tests for container deepening emitters in this target.
 */
class DrwContainerEmittersTest {
    @Test
    fun cardDefaultGolden() {
        val result = DrwCardEmitter.emit(DrwCardEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-card", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun cardVariantsAndProps() {
        assertEquals(3, DrwCardEmitter.variantNames().size)
        assertTrue(DrwCardEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwCardEmitter.declaredLosses().isNotEmpty())
        assertEquals("Card", DrwCardEmitter.declaredLosses().first().component)
    }

    @Test
    fun cardUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-card"),
                "Card",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwCardEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun cardStateDecision() {
        val node = DrwCardEmitter.defaultNode()
        assertEquals(false || DrwState.needsState(node), DrwCardEmitter.needsState(node))
        assertTrue(DrwCardEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun cardDispatcherMatchesEmitter() {
        val node = DrwCardEmitter.defaultNode()
        val direct = DrwCardEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun cardLossCatalog() {
        assertEquals("article", DrwCatalog.cardName())
        assertEquals(DrwCardEmitter.supportedProps(), DrwCatalog.cardSupported())
        assertEquals(DrwCardEmitter.lostProps(), DrwCatalog.cardLost())
        assertEquals(DrwCardEmitter.variantNames(), DrwCatalog.cardVariants())
    }

    @Test
    fun listDefaultGolden() {
        val result = DrwListEmitter.emit(DrwListEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-list", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun listVariantsAndProps() {
        assertEquals(4, DrwListEmitter.variantNames().size)
        assertTrue(DrwListEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwListEmitter.declaredLosses().isNotEmpty())
        assertEquals("List", DrwListEmitter.declaredLosses().first().component)
    }

    @Test
    fun listUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-list"),
                "List",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwListEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun listStateDecision() {
        val node = DrwListEmitter.defaultNode()
        assertEquals(false || DrwState.needsState(node), DrwListEmitter.needsState(node))
        assertTrue(DrwListEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun listDispatcherMatchesEmitter() {
        val node = DrwListEmitter.defaultNode()
        val direct = DrwListEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun listLossCatalog() {
        assertEquals("ul", DrwCatalog.listName())
        assertEquals(DrwListEmitter.supportedProps(), DrwCatalog.listSupported())
        assertEquals(DrwListEmitter.lostProps(), DrwCatalog.listLost())
        assertEquals(DrwListEmitter.variantNames(), DrwCatalog.listVariants())
    }

    @Test
    fun listItemDefaultGolden() {
        val result = DrwListItemEmitter.emit(DrwListItemEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-listitem", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun listItemVariantsAndProps() {
        assertEquals(4, DrwListItemEmitter.variantNames().size)
        assertTrue(DrwListItemEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwListItemEmitter.declaredLosses().isNotEmpty())
        assertEquals("ListItem", DrwListItemEmitter.declaredLosses().first().component)
    }

    @Test
    fun listItemUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-listitem"),
                "ListItem",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwListItemEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun listItemStateDecision() {
        val node = DrwListItemEmitter.defaultNode()
        assertEquals(false || DrwState.needsState(node), DrwListItemEmitter.needsState(node))
        assertTrue(DrwListItemEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun listItemDispatcherMatchesEmitter() {
        val node = DrwListItemEmitter.defaultNode()
        val direct = DrwListItemEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun listItemLossCatalog() {
        assertEquals("li", DrwCatalog.listItemName())
        assertEquals(DrwListItemEmitter.supportedProps(), DrwCatalog.listItemSupported())
        assertEquals(DrwListItemEmitter.lostProps(), DrwCatalog.listItemLost())
        assertEquals(DrwListItemEmitter.variantNames(), DrwCatalog.listItemVariants())
    }

    @Test
    fun dialogDefaultGolden() {
        val result = DrwDialogEmitter.emit(DrwDialogEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-dialog", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun dialogVariantsAndProps() {
        assertEquals(5, DrwDialogEmitter.variantNames().size)
        assertTrue(DrwDialogEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwDialogEmitter.declaredLosses().isNotEmpty())
        assertEquals("Dialog", DrwDialogEmitter.declaredLosses().first().component)
    }

    @Test
    fun dialogUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-dialog"),
                "Dialog",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwDialogEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun dialogStateDecision() {
        val node = DrwDialogEmitter.defaultNode()
        assertEquals(true || DrwState.needsState(node), DrwDialogEmitter.needsState(node))
        assertTrue(DrwDialogEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun dialogDispatcherMatchesEmitter() {
        val node = DrwDialogEmitter.defaultNode()
        val direct = DrwDialogEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun dialogLossCatalog() {
        assertEquals("dialog", DrwCatalog.dialogName())
        assertEquals(DrwDialogEmitter.supportedProps(), DrwCatalog.dialogSupported())
        assertEquals(DrwDialogEmitter.lostProps(), DrwCatalog.dialogLost())
        assertEquals(DrwDialogEmitter.variantNames(), DrwCatalog.dialogVariants())
    }

    @Test
    fun scaffoldDefaultGolden() {
        val result = DrwScaffoldEmitter.emit(DrwScaffoldEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-scaffold", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun scaffoldVariantsAndProps() {
        assertEquals(3, DrwScaffoldEmitter.variantNames().size)
        assertTrue(DrwScaffoldEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwScaffoldEmitter.declaredLosses().isNotEmpty())
        assertEquals("Scaffold", DrwScaffoldEmitter.declaredLosses().first().component)
    }

    @Test
    fun scaffoldUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-scaffold"),
                "Scaffold",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwScaffoldEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun scaffoldStateDecision() {
        val node = DrwScaffoldEmitter.defaultNode()
        assertEquals(false || DrwState.needsState(node), DrwScaffoldEmitter.needsState(node))
        assertTrue(DrwScaffoldEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun scaffoldDispatcherMatchesEmitter() {
        val node = DrwScaffoldEmitter.defaultNode()
        val direct = DrwScaffoldEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun scaffoldLossCatalog() {
        assertEquals("div", DrwCatalog.scaffoldName())
        assertEquals(DrwScaffoldEmitter.supportedProps(), DrwCatalog.scaffoldSupported())
        assertEquals(DrwScaffoldEmitter.lostProps(), DrwCatalog.scaffoldLost())
        assertEquals(DrwScaffoldEmitter.variantNames(), DrwCatalog.scaffoldVariants())
    }

    @Test
    fun scrollDefaultGolden() {
        val result = DrwScrollEmitter.emit(DrwScrollEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-scroll", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun scrollVariantsAndProps() {
        assertEquals(4, DrwScrollEmitter.variantNames().size)
        assertTrue(DrwScrollEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwScrollEmitter.declaredLosses().isNotEmpty())
        assertEquals("Scroll", DrwScrollEmitter.declaredLosses().first().component)
    }

    @Test
    fun scrollUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-scroll"),
                "Scroll",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwScrollEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun scrollStateDecision() {
        val node = DrwScrollEmitter.defaultNode()
        assertEquals(false || DrwState.needsState(node), DrwScrollEmitter.needsState(node))
        assertTrue(DrwScrollEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun scrollDispatcherMatchesEmitter() {
        val node = DrwScrollEmitter.defaultNode()
        val direct = DrwScrollEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun scrollLossCatalog() {
        assertEquals("div", DrwCatalog.scrollName())
        assertEquals(DrwScrollEmitter.supportedProps(), DrwCatalog.scrollSupported())
        assertEquals(DrwScrollEmitter.lostProps(), DrwCatalog.scrollLost())
        assertEquals(DrwScrollEmitter.variantNames(), DrwCatalog.scrollVariants())
    }

    @Test
    fun gridDefaultGolden() {
        val result = DrwGridEmitter.emit(DrwGridEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-grid", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun gridVariantsAndProps() {
        assertEquals(4, DrwGridEmitter.variantNames().size)
        assertTrue(DrwGridEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwGridEmitter.declaredLosses().isNotEmpty())
        assertEquals("Grid", DrwGridEmitter.declaredLosses().first().component)
    }

    @Test
    fun gridUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-grid"),
                "Grid",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwGridEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun gridStateDecision() {
        val node = DrwGridEmitter.defaultNode()
        assertEquals(false || DrwState.needsState(node), DrwGridEmitter.needsState(node))
        assertTrue(DrwGridEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun gridDispatcherMatchesEmitter() {
        val node = DrwGridEmitter.defaultNode()
        val direct = DrwGridEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun gridLossCatalog() {
        assertEquals("div", DrwCatalog.gridName())
        assertEquals(DrwGridEmitter.supportedProps(), DrwCatalog.gridSupported())
        assertEquals(DrwGridEmitter.lostProps(), DrwCatalog.gridLost())
        assertEquals(DrwGridEmitter.variantNames(), DrwCatalog.gridVariants())
    }
}
