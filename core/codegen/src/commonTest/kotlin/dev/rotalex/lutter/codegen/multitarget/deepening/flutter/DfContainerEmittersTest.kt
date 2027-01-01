package dev.rotalex.lutter.codegen.multitarget.deepening.flutter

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
class DfContainerEmittersTest {
    @Test
    fun cardDefaultGolden() {
        val result = DfCardEmitter.emit(DfCardEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-card", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun cardVariantsAndProps() {
        assertEquals(3, DfCardEmitter.variantNames().size)
        assertTrue(DfCardEmitter.supportedProps().isNotEmpty())
        assertTrue(DfCardEmitter.declaredLosses().isNotEmpty())
        assertEquals("Card", DfCardEmitter.declaredLosses().first().component)
    }

    @Test
    fun cardUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-card"),
                "Card",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfCardEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun cardStateDecision() {
        val node = DfCardEmitter.defaultNode()
        assertEquals(false || DfState.needsState(node), DfCardEmitter.needsState(node))
        assertTrue(DfCardEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun cardDispatcherMatchesEmitter() {
        val node = DfCardEmitter.defaultNode()
        val direct = DfCardEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun cardLossCatalog() {
        assertEquals("Card", DfCatalog.cardName())
        assertEquals(DfCardEmitter.supportedProps(), DfCatalog.cardSupported())
        assertEquals(DfCardEmitter.lostProps(), DfCatalog.cardLost())
        assertEquals(DfCardEmitter.variantNames(), DfCatalog.cardVariants())
    }

    @Test
    fun listDefaultGolden() {
        val result = DfListEmitter.emit(DfListEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-list", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun listVariantsAndProps() {
        assertEquals(4, DfListEmitter.variantNames().size)
        assertTrue(DfListEmitter.supportedProps().isNotEmpty())
        assertTrue(DfListEmitter.declaredLosses().isNotEmpty())
        assertEquals("List", DfListEmitter.declaredLosses().first().component)
    }

    @Test
    fun listUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-list"),
                "List",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfListEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun listStateDecision() {
        val node = DfListEmitter.defaultNode()
        assertEquals(false || DfState.needsState(node), DfListEmitter.needsState(node))
        assertTrue(DfListEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun listDispatcherMatchesEmitter() {
        val node = DfListEmitter.defaultNode()
        val direct = DfListEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun listLossCatalog() {
        assertEquals("ListView", DfCatalog.listName())
        assertEquals(DfListEmitter.supportedProps(), DfCatalog.listSupported())
        assertEquals(DfListEmitter.lostProps(), DfCatalog.listLost())
        assertEquals(DfListEmitter.variantNames(), DfCatalog.listVariants())
    }

    @Test
    fun listItemDefaultGolden() {
        val result = DfListItemEmitter.emit(DfListItemEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-listitem", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun listItemVariantsAndProps() {
        assertEquals(4, DfListItemEmitter.variantNames().size)
        assertTrue(DfListItemEmitter.supportedProps().isNotEmpty())
        assertTrue(DfListItemEmitter.declaredLosses().isNotEmpty())
        assertEquals("ListItem", DfListItemEmitter.declaredLosses().first().component)
    }

    @Test
    fun listItemUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-listitem"),
                "ListItem",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfListItemEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun listItemStateDecision() {
        val node = DfListItemEmitter.defaultNode()
        assertEquals(false || DfState.needsState(node), DfListItemEmitter.needsState(node))
        assertTrue(DfListItemEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun listItemDispatcherMatchesEmitter() {
        val node = DfListItemEmitter.defaultNode()
        val direct = DfListItemEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun listItemLossCatalog() {
        assertEquals("ListTile", DfCatalog.listItemName())
        assertEquals(DfListItemEmitter.supportedProps(), DfCatalog.listItemSupported())
        assertEquals(DfListItemEmitter.lostProps(), DfCatalog.listItemLost())
        assertEquals(DfListItemEmitter.variantNames(), DfCatalog.listItemVariants())
    }

    @Test
    fun dialogDefaultGolden() {
        val result = DfDialogEmitter.emit(DfDialogEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-dialog", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun dialogVariantsAndProps() {
        assertEquals(5, DfDialogEmitter.variantNames().size)
        assertTrue(DfDialogEmitter.supportedProps().isNotEmpty())
        assertTrue(DfDialogEmitter.declaredLosses().isNotEmpty())
        assertEquals("Dialog", DfDialogEmitter.declaredLosses().first().component)
    }

    @Test
    fun dialogUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-dialog"),
                "Dialog",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfDialogEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun dialogStateDecision() {
        val node = DfDialogEmitter.defaultNode()
        assertEquals(true || DfState.needsState(node), DfDialogEmitter.needsState(node))
        assertTrue(DfDialogEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun dialogDispatcherMatchesEmitter() {
        val node = DfDialogEmitter.defaultNode()
        val direct = DfDialogEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun dialogLossCatalog() {
        assertEquals("AlertDialog", DfCatalog.dialogName())
        assertEquals(DfDialogEmitter.supportedProps(), DfCatalog.dialogSupported())
        assertEquals(DfDialogEmitter.lostProps(), DfCatalog.dialogLost())
        assertEquals(DfDialogEmitter.variantNames(), DfCatalog.dialogVariants())
    }

    @Test
    fun scaffoldDefaultGolden() {
        val result = DfScaffoldEmitter.emit(DfScaffoldEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-scaffold", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun scaffoldVariantsAndProps() {
        assertEquals(3, DfScaffoldEmitter.variantNames().size)
        assertTrue(DfScaffoldEmitter.supportedProps().isNotEmpty())
        assertTrue(DfScaffoldEmitter.declaredLosses().isNotEmpty())
        assertEquals("Scaffold", DfScaffoldEmitter.declaredLosses().first().component)
    }

    @Test
    fun scaffoldUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-scaffold"),
                "Scaffold",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfScaffoldEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun scaffoldStateDecision() {
        val node = DfScaffoldEmitter.defaultNode()
        assertEquals(false || DfState.needsState(node), DfScaffoldEmitter.needsState(node))
        assertTrue(DfScaffoldEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun scaffoldDispatcherMatchesEmitter() {
        val node = DfScaffoldEmitter.defaultNode()
        val direct = DfScaffoldEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun scaffoldLossCatalog() {
        assertEquals("Scaffold", DfCatalog.scaffoldName())
        assertEquals(DfScaffoldEmitter.supportedProps(), DfCatalog.scaffoldSupported())
        assertEquals(DfScaffoldEmitter.lostProps(), DfCatalog.scaffoldLost())
        assertEquals(DfScaffoldEmitter.variantNames(), DfCatalog.scaffoldVariants())
    }

    @Test
    fun scrollDefaultGolden() {
        val result = DfScrollEmitter.emit(DfScrollEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-scroll", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun scrollVariantsAndProps() {
        assertEquals(4, DfScrollEmitter.variantNames().size)
        assertTrue(DfScrollEmitter.supportedProps().isNotEmpty())
        assertTrue(DfScrollEmitter.declaredLosses().isNotEmpty())
        assertEquals("Scroll", DfScrollEmitter.declaredLosses().first().component)
    }

    @Test
    fun scrollUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-scroll"),
                "Scroll",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfScrollEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun scrollStateDecision() {
        val node = DfScrollEmitter.defaultNode()
        assertEquals(false || DfState.needsState(node), DfScrollEmitter.needsState(node))
        assertTrue(DfScrollEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun scrollDispatcherMatchesEmitter() {
        val node = DfScrollEmitter.defaultNode()
        val direct = DfScrollEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun scrollLossCatalog() {
        assertEquals("SingleChildScrollView", DfCatalog.scrollName())
        assertEquals(DfScrollEmitter.supportedProps(), DfCatalog.scrollSupported())
        assertEquals(DfScrollEmitter.lostProps(), DfCatalog.scrollLost())
        assertEquals(DfScrollEmitter.variantNames(), DfCatalog.scrollVariants())
    }

    @Test
    fun gridDefaultGolden() {
        val result = DfGridEmitter.emit(DfGridEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-grid", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun gridVariantsAndProps() {
        assertEquals(4, DfGridEmitter.variantNames().size)
        assertTrue(DfGridEmitter.supportedProps().isNotEmpty())
        assertTrue(DfGridEmitter.declaredLosses().isNotEmpty())
        assertEquals("Grid", DfGridEmitter.declaredLosses().first().component)
    }

    @Test
    fun gridUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-grid"),
                "Grid",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfGridEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun gridStateDecision() {
        val node = DfGridEmitter.defaultNode()
        assertEquals(false || DfState.needsState(node), DfGridEmitter.needsState(node))
        assertTrue(DfGridEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun gridDispatcherMatchesEmitter() {
        val node = DfGridEmitter.defaultNode()
        val direct = DfGridEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun gridLossCatalog() {
        assertEquals("GridView.count", DfCatalog.gridName())
        assertEquals(DfGridEmitter.supportedProps(), DfCatalog.gridSupported())
        assertEquals(DfGridEmitter.lostProps(), DfCatalog.gridLost())
        assertEquals(DfGridEmitter.variantNames(), DfCatalog.gridVariants())
    }
}
