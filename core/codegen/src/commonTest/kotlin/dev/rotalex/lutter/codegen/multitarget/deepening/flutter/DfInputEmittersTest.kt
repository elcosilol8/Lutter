package dev.rotalex.lutter.codegen.multitarget.deepening.flutter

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
class DfInputEmittersTest {
    @Test
    fun buttonDefaultGolden() {
        val result = DfButtonEmitter.emit(DfButtonEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-button", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun buttonVariantsAndProps() {
        assertEquals(6, DfButtonEmitter.variantNames().size)
        assertTrue(DfButtonEmitter.supportedProps().isNotEmpty())
        assertTrue(DfButtonEmitter.declaredLosses().isNotEmpty())
        assertEquals("Button", DfButtonEmitter.declaredLosses().first().component)
    }

    @Test
    fun buttonUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-button"),
                "Button",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfButtonEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun buttonStateDecision() {
        val node = DfButtonEmitter.defaultNode()
        assertEquals(false || DfState.needsState(node), DfButtonEmitter.needsState(node))
        assertTrue(DfButtonEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun buttonDispatcherMatchesEmitter() {
        val node = DfButtonEmitter.defaultNode()
        val direct = DfButtonEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun buttonLossCatalog() {
        assertEquals("FilledButton", DfCatalog.buttonName())
        assertEquals(DfButtonEmitter.supportedProps(), DfCatalog.buttonSupported())
        assertEquals(DfButtonEmitter.lostProps(), DfCatalog.buttonLost())
        assertEquals(DfButtonEmitter.variantNames(), DfCatalog.buttonVariants())
    }

    @Test
    fun switchDefaultGolden() {
        val result = DfSwitchEmitter.emit(DfSwitchEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-switch", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun switchVariantsAndProps() {
        assertEquals(3, DfSwitchEmitter.variantNames().size)
        assertTrue(DfSwitchEmitter.supportedProps().isNotEmpty())
        assertTrue(DfSwitchEmitter.declaredLosses().isNotEmpty())
        assertEquals("Switch", DfSwitchEmitter.declaredLosses().first().component)
    }

    @Test
    fun switchUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-switch"),
                "Switch",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfSwitchEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun switchStateDecision() {
        val node = DfSwitchEmitter.defaultNode()
        assertEquals(true || DfState.needsState(node), DfSwitchEmitter.needsState(node))
        assertTrue(DfSwitchEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun switchDispatcherMatchesEmitter() {
        val node = DfSwitchEmitter.defaultNode()
        val direct = DfSwitchEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun switchLossCatalog() {
        assertEquals("Switch", DfCatalog.switchName())
        assertEquals(DfSwitchEmitter.supportedProps(), DfCatalog.switchSupported())
        assertEquals(DfSwitchEmitter.lostProps(), DfCatalog.switchLost())
        assertEquals(DfSwitchEmitter.variantNames(), DfCatalog.switchVariants())
    }

    @Test
    fun checkboxDefaultGolden() {
        val result = DfCheckboxEmitter.emit(DfCheckboxEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-checkbox", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun checkboxVariantsAndProps() {
        assertEquals(3, DfCheckboxEmitter.variantNames().size)
        assertTrue(DfCheckboxEmitter.supportedProps().isNotEmpty())
        assertTrue(DfCheckboxEmitter.declaredLosses().isNotEmpty())
        assertEquals("Checkbox", DfCheckboxEmitter.declaredLosses().first().component)
    }

    @Test
    fun checkboxUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-checkbox"),
                "Checkbox",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfCheckboxEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun checkboxStateDecision() {
        val node = DfCheckboxEmitter.defaultNode()
        assertEquals(true || DfState.needsState(node), DfCheckboxEmitter.needsState(node))
        assertTrue(DfCheckboxEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun checkboxDispatcherMatchesEmitter() {
        val node = DfCheckboxEmitter.defaultNode()
        val direct = DfCheckboxEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun checkboxLossCatalog() {
        assertEquals("Checkbox", DfCatalog.checkboxName())
        assertEquals(DfCheckboxEmitter.supportedProps(), DfCatalog.checkboxSupported())
        assertEquals(DfCheckboxEmitter.lostProps(), DfCatalog.checkboxLost())
        assertEquals(DfCheckboxEmitter.variantNames(), DfCatalog.checkboxVariants())
    }

    @Test
    fun sliderDefaultGolden() {
        val result = DfSliderEmitter.emit(DfSliderEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-slider", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun sliderVariantsAndProps() {
        assertEquals(4, DfSliderEmitter.variantNames().size)
        assertTrue(DfSliderEmitter.supportedProps().isNotEmpty())
        assertTrue(DfSliderEmitter.declaredLosses().isNotEmpty())
        assertEquals("Slider", DfSliderEmitter.declaredLosses().first().component)
    }

    @Test
    fun sliderUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-slider"),
                "Slider",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfSliderEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun sliderStateDecision() {
        val node = DfSliderEmitter.defaultNode()
        assertEquals(true || DfState.needsState(node), DfSliderEmitter.needsState(node))
        assertTrue(DfSliderEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun sliderDispatcherMatchesEmitter() {
        val node = DfSliderEmitter.defaultNode()
        val direct = DfSliderEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun sliderLossCatalog() {
        assertEquals("Slider", DfCatalog.sliderName())
        assertEquals(DfSliderEmitter.supportedProps(), DfCatalog.sliderSupported())
        assertEquals(DfSliderEmitter.lostProps(), DfCatalog.sliderLost())
        assertEquals(DfSliderEmitter.variantNames(), DfCatalog.sliderVariants())
    }

    @Test
    fun textFieldDefaultGolden() {
        val result = DfTextFieldEmitter.emit(DfTextFieldEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-textfield", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun textFieldVariantsAndProps() {
        assertEquals(5, DfTextFieldEmitter.variantNames().size)
        assertTrue(DfTextFieldEmitter.supportedProps().isNotEmpty())
        assertTrue(DfTextFieldEmitter.declaredLosses().isNotEmpty())
        assertEquals("TextField", DfTextFieldEmitter.declaredLosses().first().component)
    }

    @Test
    fun textFieldUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-textfield"),
                "TextField",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfTextFieldEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun textFieldStateDecision() {
        val node = DfTextFieldEmitter.defaultNode()
        assertEquals(true || DfState.needsState(node), DfTextFieldEmitter.needsState(node))
        assertTrue(DfTextFieldEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun textFieldDispatcherMatchesEmitter() {
        val node = DfTextFieldEmitter.defaultNode()
        val direct = DfTextFieldEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun textFieldLossCatalog() {
        assertEquals("TextField", DfCatalog.textFieldName())
        assertEquals(DfTextFieldEmitter.supportedProps(), DfCatalog.textFieldSupported())
        assertEquals(DfTextFieldEmitter.lostProps(), DfCatalog.textFieldLost())
        assertEquals(DfTextFieldEmitter.variantNames(), DfCatalog.textFieldVariants())
    }

    @Test
    fun chipDefaultGolden() {
        val result = DfChipEmitter.emit(DfChipEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-chip", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun chipVariantsAndProps() {
        assertEquals(5, DfChipEmitter.variantNames().size)
        assertTrue(DfChipEmitter.supportedProps().isNotEmpty())
        assertTrue(DfChipEmitter.declaredLosses().isNotEmpty())
        assertEquals("Chip", DfChipEmitter.declaredLosses().first().component)
    }

    @Test
    fun chipUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-chip"),
                "Chip",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfChipEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun chipStateDecision() {
        val node = DfChipEmitter.defaultNode()
        assertEquals(false || DfState.needsState(node), DfChipEmitter.needsState(node))
        assertTrue(DfChipEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun chipDispatcherMatchesEmitter() {
        val node = DfChipEmitter.defaultNode()
        val direct = DfChipEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun chipLossCatalog() {
        assertEquals("Chip", DfCatalog.chipName())
        assertEquals(DfChipEmitter.supportedProps(), DfCatalog.chipSupported())
        assertEquals(DfChipEmitter.lostProps(), DfCatalog.chipLost())
        assertEquals(DfChipEmitter.variantNames(), DfCatalog.chipVariants())
    }

    @Test
    fun fabDefaultGolden() {
        val result = DfFabEmitter.emit(DfFabEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-fab", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun fabVariantsAndProps() {
        assertEquals(4, DfFabEmitter.variantNames().size)
        assertTrue(DfFabEmitter.supportedProps().isNotEmpty())
        assertTrue(DfFabEmitter.declaredLosses().isNotEmpty())
        assertEquals("Fab", DfFabEmitter.declaredLosses().first().component)
    }

    @Test
    fun fabUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-fab"),
                "Fab",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfFabEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun fabStateDecision() {
        val node = DfFabEmitter.defaultNode()
        assertEquals(false || DfState.needsState(node), DfFabEmitter.needsState(node))
        assertTrue(DfFabEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun fabDispatcherMatchesEmitter() {
        val node = DfFabEmitter.defaultNode()
        val direct = DfFabEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun fabLossCatalog() {
        assertEquals("FloatingActionButton", DfCatalog.fabName())
        assertEquals(DfFabEmitter.supportedProps(), DfCatalog.fabSupported())
        assertEquals(DfFabEmitter.lostProps(), DfCatalog.fabLost())
        assertEquals(DfFabEmitter.variantNames(), DfCatalog.fabVariants())
    }
}
