package dev.rotalex.lutter.codegen.multitarget.deepening.reactnative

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
class DrnContainerEmittersTest {
    @Test
    fun cardDefaultGolden() {
        val result = DrnCardEmitter.emit(DrnCardEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-card", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun cardVariantsAndProps() {
        assertEquals(3, DrnCardEmitter.variantNames().size)
        assertTrue(DrnCardEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnCardEmitter.declaredLosses().isNotEmpty())
        assertEquals("Card", DrnCardEmitter.declaredLosses().first().component)
    }

    @Test
    fun cardUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-card"),
                "Card",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnCardEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun cardStateDecision() {
        val node = DrnCardEmitter.defaultNode()
        assertEquals(false || DrnState.needsState(node), DrnCardEmitter.needsState(node))
        assertTrue(DrnCardEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun cardDispatcherMatchesEmitter() {
        val node = DrnCardEmitter.defaultNode()
        val direct = DrnCardEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun cardLossCatalog() {
        assertEquals("View", DrnCatalog.cardName())
        assertEquals(DrnCardEmitter.supportedProps(), DrnCatalog.cardSupported())
        assertEquals(DrnCardEmitter.lostProps(), DrnCatalog.cardLost())
        assertEquals(DrnCardEmitter.variantNames(), DrnCatalog.cardVariants())
    }

    @Test
    fun listDefaultGolden() {
        val result = DrnListEmitter.emit(DrnListEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-list", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun listVariantsAndProps() {
        assertEquals(4, DrnListEmitter.variantNames().size)
        assertTrue(DrnListEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnListEmitter.declaredLosses().isNotEmpty())
        assertEquals("List", DrnListEmitter.declaredLosses().first().component)
    }

    @Test
    fun listUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-list"),
                "List",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnListEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun listStateDecision() {
        val node = DrnListEmitter.defaultNode()
        assertEquals(false || DrnState.needsState(node), DrnListEmitter.needsState(node))
        assertTrue(DrnListEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun listDispatcherMatchesEmitter() {
        val node = DrnListEmitter.defaultNode()
        val direct = DrnListEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun listLossCatalog() {
        assertEquals("FlatList", DrnCatalog.listName())
        assertEquals(DrnListEmitter.supportedProps(), DrnCatalog.listSupported())
        assertEquals(DrnListEmitter.lostProps(), DrnCatalog.listLost())
        assertEquals(DrnListEmitter.variantNames(), DrnCatalog.listVariants())
    }

    @Test
    fun listItemDefaultGolden() {
        val result = DrnListItemEmitter.emit(DrnListItemEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-listitem", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun listItemVariantsAndProps() {
        assertEquals(4, DrnListItemEmitter.variantNames().size)
        assertTrue(DrnListItemEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnListItemEmitter.declaredLosses().isNotEmpty())
        assertEquals("ListItem", DrnListItemEmitter.declaredLosses().first().component)
    }

    @Test
    fun listItemUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-listitem"),
                "ListItem",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnListItemEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun listItemStateDecision() {
        val node = DrnListItemEmitter.defaultNode()
        assertEquals(false || DrnState.needsState(node), DrnListItemEmitter.needsState(node))
        assertTrue(DrnListItemEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun listItemDispatcherMatchesEmitter() {
        val node = DrnListItemEmitter.defaultNode()
        val direct = DrnListItemEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun listItemLossCatalog() {
        assertEquals("Pressable", DrnCatalog.listItemName())
        assertEquals(DrnListItemEmitter.supportedProps(), DrnCatalog.listItemSupported())
        assertEquals(DrnListItemEmitter.lostProps(), DrnCatalog.listItemLost())
        assertEquals(DrnListItemEmitter.variantNames(), DrnCatalog.listItemVariants())
    }

    @Test
    fun dialogDefaultGolden() {
        val result = DrnDialogEmitter.emit(DrnDialogEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-dialog", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun dialogVariantsAndProps() {
        assertEquals(5, DrnDialogEmitter.variantNames().size)
        assertTrue(DrnDialogEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnDialogEmitter.declaredLosses().isNotEmpty())
        assertEquals("Dialog", DrnDialogEmitter.declaredLosses().first().component)
    }

    @Test
    fun dialogUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-dialog"),
                "Dialog",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnDialogEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun dialogStateDecision() {
        val node = DrnDialogEmitter.defaultNode()
        assertEquals(true || DrnState.needsState(node), DrnDialogEmitter.needsState(node))
        assertTrue(DrnDialogEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun dialogDispatcherMatchesEmitter() {
        val node = DrnDialogEmitter.defaultNode()
        val direct = DrnDialogEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun dialogLossCatalog() {
        assertEquals("Modal", DrnCatalog.dialogName())
        assertEquals(DrnDialogEmitter.supportedProps(), DrnCatalog.dialogSupported())
        assertEquals(DrnDialogEmitter.lostProps(), DrnCatalog.dialogLost())
        assertEquals(DrnDialogEmitter.variantNames(), DrnCatalog.dialogVariants())
    }

    @Test
    fun scaffoldDefaultGolden() {
        val result = DrnScaffoldEmitter.emit(DrnScaffoldEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-scaffold", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun scaffoldVariantsAndProps() {
        assertEquals(3, DrnScaffoldEmitter.variantNames().size)
        assertTrue(DrnScaffoldEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnScaffoldEmitter.declaredLosses().isNotEmpty())
        assertEquals("Scaffold", DrnScaffoldEmitter.declaredLosses().first().component)
    }

    @Test
    fun scaffoldUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-scaffold"),
                "Scaffold",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnScaffoldEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun scaffoldStateDecision() {
        val node = DrnScaffoldEmitter.defaultNode()
        assertEquals(false || DrnState.needsState(node), DrnScaffoldEmitter.needsState(node))
        assertTrue(DrnScaffoldEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun scaffoldDispatcherMatchesEmitter() {
        val node = DrnScaffoldEmitter.defaultNode()
        val direct = DrnScaffoldEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun scaffoldLossCatalog() {
        assertEquals("SafeAreaView", DrnCatalog.scaffoldName())
        assertEquals(DrnScaffoldEmitter.supportedProps(), DrnCatalog.scaffoldSupported())
        assertEquals(DrnScaffoldEmitter.lostProps(), DrnCatalog.scaffoldLost())
        assertEquals(DrnScaffoldEmitter.variantNames(), DrnCatalog.scaffoldVariants())
    }

    @Test
    fun scrollDefaultGolden() {
        val result = DrnScrollEmitter.emit(DrnScrollEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-scroll", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun scrollVariantsAndProps() {
        assertEquals(4, DrnScrollEmitter.variantNames().size)
        assertTrue(DrnScrollEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnScrollEmitter.declaredLosses().isNotEmpty())
        assertEquals("Scroll", DrnScrollEmitter.declaredLosses().first().component)
    }

    @Test
    fun scrollUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-scroll"),
                "Scroll",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnScrollEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun scrollStateDecision() {
        val node = DrnScrollEmitter.defaultNode()
        assertEquals(false || DrnState.needsState(node), DrnScrollEmitter.needsState(node))
        assertTrue(DrnScrollEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun scrollDispatcherMatchesEmitter() {
        val node = DrnScrollEmitter.defaultNode()
        val direct = DrnScrollEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun scrollLossCatalog() {
        assertEquals("ScrollView", DrnCatalog.scrollName())
        assertEquals(DrnScrollEmitter.supportedProps(), DrnCatalog.scrollSupported())
        assertEquals(DrnScrollEmitter.lostProps(), DrnCatalog.scrollLost())
        assertEquals(DrnScrollEmitter.variantNames(), DrnCatalog.scrollVariants())
    }

    @Test
    fun gridDefaultGolden() {
        val result = DrnGridEmitter.emit(DrnGridEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-grid", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun gridVariantsAndProps() {
        assertEquals(4, DrnGridEmitter.variantNames().size)
        assertTrue(DrnGridEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnGridEmitter.declaredLosses().isNotEmpty())
        assertEquals("Grid", DrnGridEmitter.declaredLosses().first().component)
    }

    @Test
    fun gridUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-grid"),
                "Grid",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnGridEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun gridStateDecision() {
        val node = DrnGridEmitter.defaultNode()
        assertEquals(false || DrnState.needsState(node), DrnGridEmitter.needsState(node))
        assertTrue(DrnGridEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun gridDispatcherMatchesEmitter() {
        val node = DrnGridEmitter.defaultNode()
        val direct = DrnGridEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun gridLossCatalog() {
        assertEquals("FlatList", DrnCatalog.gridName())
        assertEquals(DrnGridEmitter.supportedProps(), DrnCatalog.gridSupported())
        assertEquals(DrnGridEmitter.lostProps(), DrnCatalog.gridLost())
        assertEquals(DrnGridEmitter.variantNames(), DrnCatalog.gridVariants())
    }
}
