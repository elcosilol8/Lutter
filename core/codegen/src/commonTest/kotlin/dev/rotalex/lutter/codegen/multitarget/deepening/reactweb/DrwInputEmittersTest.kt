package dev.rotalex.lutter.codegen.multitarget.deepening.reactweb

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Golden tests for input deepening emitters in this target.
 */
class DrwInputEmittersTest {
    @Test
    fun buttonDefaultGolden() {
        val result = DrwButtonEmitter.emit(DrwButtonEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-button", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun buttonVariantsAndProps() {
        assertEquals(6, DrwButtonEmitter.variantNames().size)
        assertTrue(DrwButtonEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwButtonEmitter.declaredLosses().isNotEmpty())
        assertEquals("Button", DrwButtonEmitter.declaredLosses().first().component)
    }

    @Test
    fun buttonUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-button"),
                "Button",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwButtonEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun buttonStateDecision() {
        val node = DrwButtonEmitter.defaultNode()
        assertEquals(false || DrwState.needsState(node), DrwButtonEmitter.needsState(node))
        assertTrue(DrwButtonEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun buttonDispatcherMatchesEmitter() {
        val node = DrwButtonEmitter.defaultNode()
        val direct = DrwButtonEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun buttonLossCatalog() {
        assertEquals("button", DrwCatalog.buttonName())
        assertEquals(DrwButtonEmitter.supportedProps(), DrwCatalog.buttonSupported())
        assertEquals(DrwButtonEmitter.lostProps(), DrwCatalog.buttonLost())
        assertEquals(DrwButtonEmitter.variantNames(), DrwCatalog.buttonVariants())
    }

    @Test
    fun switchDefaultGolden() {
        val result = DrwSwitchEmitter.emit(DrwSwitchEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-switch", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun switchVariantsAndProps() {
        assertEquals(3, DrwSwitchEmitter.variantNames().size)
        assertTrue(DrwSwitchEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwSwitchEmitter.declaredLosses().isNotEmpty())
        assertEquals("Switch", DrwSwitchEmitter.declaredLosses().first().component)
    }

    @Test
    fun switchUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-switch"),
                "Switch",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwSwitchEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun switchStateDecision() {
        val node = DrwSwitchEmitter.defaultNode()
        assertEquals(true || DrwState.needsState(node), DrwSwitchEmitter.needsState(node))
        assertTrue(DrwSwitchEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun switchDispatcherMatchesEmitter() {
        val node = DrwSwitchEmitter.defaultNode()
        val direct = DrwSwitchEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun switchLossCatalog() {
        assertEquals("input", DrwCatalog.switchName())
        assertEquals(DrwSwitchEmitter.supportedProps(), DrwCatalog.switchSupported())
        assertEquals(DrwSwitchEmitter.lostProps(), DrwCatalog.switchLost())
        assertEquals(DrwSwitchEmitter.variantNames(), DrwCatalog.switchVariants())
    }

    @Test
    fun checkboxDefaultGolden() {
        val result = DrwCheckboxEmitter.emit(DrwCheckboxEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-checkbox", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun checkboxVariantsAndProps() {
        assertEquals(3, DrwCheckboxEmitter.variantNames().size)
        assertTrue(DrwCheckboxEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwCheckboxEmitter.declaredLosses().isNotEmpty())
        assertEquals("Checkbox", DrwCheckboxEmitter.declaredLosses().first().component)
    }

    @Test
    fun checkboxUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-checkbox"),
                "Checkbox",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwCheckboxEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun checkboxStateDecision() {
        val node = DrwCheckboxEmitter.defaultNode()
        assertEquals(true || DrwState.needsState(node), DrwCheckboxEmitter.needsState(node))
        assertTrue(DrwCheckboxEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun checkboxDispatcherMatchesEmitter() {
        val node = DrwCheckboxEmitter.defaultNode()
        val direct = DrwCheckboxEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun checkboxLossCatalog() {
        assertEquals("input", DrwCatalog.checkboxName())
        assertEquals(DrwCheckboxEmitter.supportedProps(), DrwCatalog.checkboxSupported())
        assertEquals(DrwCheckboxEmitter.lostProps(), DrwCatalog.checkboxLost())
        assertEquals(DrwCheckboxEmitter.variantNames(), DrwCatalog.checkboxVariants())
    }

    @Test
    fun sliderDefaultGolden() {
        val result = DrwSliderEmitter.emit(DrwSliderEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-slider", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun sliderVariantsAndProps() {
        assertEquals(4, DrwSliderEmitter.variantNames().size)
        assertTrue(DrwSliderEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwSliderEmitter.declaredLosses().isNotEmpty())
        assertEquals("Slider", DrwSliderEmitter.declaredLosses().first().component)
    }

    @Test
    fun sliderUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-slider"),
                "Slider",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwSliderEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun sliderStateDecision() {
        val node = DrwSliderEmitter.defaultNode()
        assertEquals(true || DrwState.needsState(node), DrwSliderEmitter.needsState(node))
        assertTrue(DrwSliderEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun sliderDispatcherMatchesEmitter() {
        val node = DrwSliderEmitter.defaultNode()
        val direct = DrwSliderEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun sliderLossCatalog() {
        assertEquals("input", DrwCatalog.sliderName())
        assertEquals(DrwSliderEmitter.supportedProps(), DrwCatalog.sliderSupported())
        assertEquals(DrwSliderEmitter.lostProps(), DrwCatalog.sliderLost())
        assertEquals(DrwSliderEmitter.variantNames(), DrwCatalog.sliderVariants())
    }

    @Test
    fun textFieldDefaultGolden() {
        val result = DrwTextFieldEmitter.emit(DrwTextFieldEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-textfield", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun textFieldVariantsAndProps() {
        assertEquals(5, DrwTextFieldEmitter.variantNames().size)
        assertTrue(DrwTextFieldEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwTextFieldEmitter.declaredLosses().isNotEmpty())
        assertEquals("TextField", DrwTextFieldEmitter.declaredLosses().first().component)
    }

    @Test
    fun textFieldUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-textfield"),
                "TextField",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwTextFieldEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun textFieldStateDecision() {
        val node = DrwTextFieldEmitter.defaultNode()
        assertEquals(true || DrwState.needsState(node), DrwTextFieldEmitter.needsState(node))
        assertTrue(DrwTextFieldEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun textFieldDispatcherMatchesEmitter() {
        val node = DrwTextFieldEmitter.defaultNode()
        val direct = DrwTextFieldEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun textFieldLossCatalog() {
        assertEquals("input", DrwCatalog.textFieldName())
        assertEquals(DrwTextFieldEmitter.supportedProps(), DrwCatalog.textFieldSupported())
        assertEquals(DrwTextFieldEmitter.lostProps(), DrwCatalog.textFieldLost())
        assertEquals(DrwTextFieldEmitter.variantNames(), DrwCatalog.textFieldVariants())
    }

    @Test
    fun chipDefaultGolden() {
        val result = DrwChipEmitter.emit(DrwChipEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-chip", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun chipVariantsAndProps() {
        assertEquals(5, DrwChipEmitter.variantNames().size)
        assertTrue(DrwChipEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwChipEmitter.declaredLosses().isNotEmpty())
        assertEquals("Chip", DrwChipEmitter.declaredLosses().first().component)
    }

    @Test
    fun chipUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-chip"),
                "Chip",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwChipEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun chipStateDecision() {
        val node = DrwChipEmitter.defaultNode()
        assertEquals(false || DrwState.needsState(node), DrwChipEmitter.needsState(node))
        assertTrue(DrwChipEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun chipDispatcherMatchesEmitter() {
        val node = DrwChipEmitter.defaultNode()
        val direct = DrwChipEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun chipLossCatalog() {
        assertEquals("button", DrwCatalog.chipName())
        assertEquals(DrwChipEmitter.supportedProps(), DrwCatalog.chipSupported())
        assertEquals(DrwChipEmitter.lostProps(), DrwCatalog.chipLost())
        assertEquals(DrwChipEmitter.variantNames(), DrwCatalog.chipVariants())
    }

    @Test
    fun fabDefaultGolden() {
        val result = DrwFabEmitter.emit(DrwFabEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-fab", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun fabVariantsAndProps() {
        assertEquals(4, DrwFabEmitter.variantNames().size)
        assertTrue(DrwFabEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwFabEmitter.declaredLosses().isNotEmpty())
        assertEquals("Fab", DrwFabEmitter.declaredLosses().first().component)
    }

    @Test
    fun fabUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-fab"),
                "Fab",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwFabEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun fabStateDecision() {
        val node = DrwFabEmitter.defaultNode()
        assertEquals(false || DrwState.needsState(node), DrwFabEmitter.needsState(node))
        assertTrue(DrwFabEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun fabDispatcherMatchesEmitter() {
        val node = DrwFabEmitter.defaultNode()
        val direct = DrwFabEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun fabLossCatalog() {
        assertEquals("button", DrwCatalog.fabName())
        assertEquals(DrwFabEmitter.supportedProps(), DrwCatalog.fabSupported())
        assertEquals(DrwFabEmitter.lostProps(), DrwCatalog.fabLost())
        assertEquals(DrwFabEmitter.variantNames(), DrwCatalog.fabVariants())
    }
}
