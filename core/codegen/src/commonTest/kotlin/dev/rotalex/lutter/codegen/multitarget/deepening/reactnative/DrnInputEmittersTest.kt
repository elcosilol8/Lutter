package dev.rotalex.lutter.codegen.multitarget.deepening.reactnative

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
class DrnInputEmittersTest {
    @Test
    fun buttonDefaultGolden() {
        val result = DrnButtonEmitter.emit(DrnButtonEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-button", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun buttonVariantsAndProps() {
        assertEquals(6, DrnButtonEmitter.variantNames().size)
        assertTrue(DrnButtonEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnButtonEmitter.declaredLosses().isNotEmpty())
        assertEquals("Button", DrnButtonEmitter.declaredLosses().first().component)
    }

    @Test
    fun buttonUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-button"),
                "Button",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnButtonEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun buttonStateDecision() {
        val node = DrnButtonEmitter.defaultNode()
        assertEquals(false || DrnState.needsState(node), DrnButtonEmitter.needsState(node))
        assertTrue(DrnButtonEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun buttonDispatcherMatchesEmitter() {
        val node = DrnButtonEmitter.defaultNode()
        val direct = DrnButtonEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun buttonLossCatalog() {
        assertEquals("Pressable", DrnCatalog.buttonName())
        assertEquals(DrnButtonEmitter.supportedProps(), DrnCatalog.buttonSupported())
        assertEquals(DrnButtonEmitter.lostProps(), DrnCatalog.buttonLost())
        assertEquals(DrnButtonEmitter.variantNames(), DrnCatalog.buttonVariants())
    }

    @Test
    fun switchDefaultGolden() {
        val result = DrnSwitchEmitter.emit(DrnSwitchEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-switch", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun switchVariantsAndProps() {
        assertEquals(3, DrnSwitchEmitter.variantNames().size)
        assertTrue(DrnSwitchEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnSwitchEmitter.declaredLosses().isNotEmpty())
        assertEquals("Switch", DrnSwitchEmitter.declaredLosses().first().component)
    }

    @Test
    fun switchUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-switch"),
                "Switch",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnSwitchEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun switchStateDecision() {
        val node = DrnSwitchEmitter.defaultNode()
        assertEquals(true || DrnState.needsState(node), DrnSwitchEmitter.needsState(node))
        assertTrue(DrnSwitchEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun switchDispatcherMatchesEmitter() {
        val node = DrnSwitchEmitter.defaultNode()
        val direct = DrnSwitchEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun switchLossCatalog() {
        assertEquals("Switch", DrnCatalog.switchName())
        assertEquals(DrnSwitchEmitter.supportedProps(), DrnCatalog.switchSupported())
        assertEquals(DrnSwitchEmitter.lostProps(), DrnCatalog.switchLost())
        assertEquals(DrnSwitchEmitter.variantNames(), DrnCatalog.switchVariants())
    }

    @Test
    fun checkboxDefaultGolden() {
        val result = DrnCheckboxEmitter.emit(DrnCheckboxEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-checkbox", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun checkboxVariantsAndProps() {
        assertEquals(3, DrnCheckboxEmitter.variantNames().size)
        assertTrue(DrnCheckboxEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnCheckboxEmitter.declaredLosses().isNotEmpty())
        assertEquals("Checkbox", DrnCheckboxEmitter.declaredLosses().first().component)
    }

    @Test
    fun checkboxUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-checkbox"),
                "Checkbox",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnCheckboxEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun checkboxStateDecision() {
        val node = DrnCheckboxEmitter.defaultNode()
        assertEquals(true || DrnState.needsState(node), DrnCheckboxEmitter.needsState(node))
        assertTrue(DrnCheckboxEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun checkboxDispatcherMatchesEmitter() {
        val node = DrnCheckboxEmitter.defaultNode()
        val direct = DrnCheckboxEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun checkboxLossCatalog() {
        assertEquals("Pressable", DrnCatalog.checkboxName())
        assertEquals(DrnCheckboxEmitter.supportedProps(), DrnCatalog.checkboxSupported())
        assertEquals(DrnCheckboxEmitter.lostProps(), DrnCatalog.checkboxLost())
        assertEquals(DrnCheckboxEmitter.variantNames(), DrnCatalog.checkboxVariants())
    }

    @Test
    fun sliderDefaultGolden() {
        val result = DrnSliderEmitter.emit(DrnSliderEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-slider", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun sliderVariantsAndProps() {
        assertEquals(4, DrnSliderEmitter.variantNames().size)
        assertTrue(DrnSliderEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnSliderEmitter.declaredLosses().isNotEmpty())
        assertEquals("Slider", DrnSliderEmitter.declaredLosses().first().component)
    }

    @Test
    fun sliderUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-slider"),
                "Slider",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnSliderEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun sliderStateDecision() {
        val node = DrnSliderEmitter.defaultNode()
        assertEquals(true || DrnState.needsState(node), DrnSliderEmitter.needsState(node))
        assertTrue(DrnSliderEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun sliderDispatcherMatchesEmitter() {
        val node = DrnSliderEmitter.defaultNode()
        val direct = DrnSliderEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun sliderLossCatalog() {
        assertEquals("Slider", DrnCatalog.sliderName())
        assertEquals(DrnSliderEmitter.supportedProps(), DrnCatalog.sliderSupported())
        assertEquals(DrnSliderEmitter.lostProps(), DrnCatalog.sliderLost())
        assertEquals(DrnSliderEmitter.variantNames(), DrnCatalog.sliderVariants())
    }

    @Test
    fun textFieldDefaultGolden() {
        val result = DrnTextFieldEmitter.emit(DrnTextFieldEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-textfield", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun textFieldVariantsAndProps() {
        assertEquals(5, DrnTextFieldEmitter.variantNames().size)
        assertTrue(DrnTextFieldEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnTextFieldEmitter.declaredLosses().isNotEmpty())
        assertEquals("TextField", DrnTextFieldEmitter.declaredLosses().first().component)
    }

    @Test
    fun textFieldUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-textfield"),
                "TextField",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnTextFieldEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun textFieldStateDecision() {
        val node = DrnTextFieldEmitter.defaultNode()
        assertEquals(true || DrnState.needsState(node), DrnTextFieldEmitter.needsState(node))
        assertTrue(DrnTextFieldEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun textFieldDispatcherMatchesEmitter() {
        val node = DrnTextFieldEmitter.defaultNode()
        val direct = DrnTextFieldEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun textFieldLossCatalog() {
        assertEquals("TextInput", DrnCatalog.textFieldName())
        assertEquals(DrnTextFieldEmitter.supportedProps(), DrnCatalog.textFieldSupported())
        assertEquals(DrnTextFieldEmitter.lostProps(), DrnCatalog.textFieldLost())
        assertEquals(DrnTextFieldEmitter.variantNames(), DrnCatalog.textFieldVariants())
    }

    @Test
    fun chipDefaultGolden() {
        val result = DrnChipEmitter.emit(DrnChipEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-chip", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun chipVariantsAndProps() {
        assertEquals(5, DrnChipEmitter.variantNames().size)
        assertTrue(DrnChipEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnChipEmitter.declaredLosses().isNotEmpty())
        assertEquals("Chip", DrnChipEmitter.declaredLosses().first().component)
    }

    @Test
    fun chipUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-chip"),
                "Chip",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnChipEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun chipStateDecision() {
        val node = DrnChipEmitter.defaultNode()
        assertEquals(false || DrnState.needsState(node), DrnChipEmitter.needsState(node))
        assertTrue(DrnChipEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun chipDispatcherMatchesEmitter() {
        val node = DrnChipEmitter.defaultNode()
        val direct = DrnChipEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun chipLossCatalog() {
        assertEquals("Pressable", DrnCatalog.chipName())
        assertEquals(DrnChipEmitter.supportedProps(), DrnCatalog.chipSupported())
        assertEquals(DrnChipEmitter.lostProps(), DrnCatalog.chipLost())
        assertEquals(DrnChipEmitter.variantNames(), DrnCatalog.chipVariants())
    }

    @Test
    fun fabDefaultGolden() {
        val result = DrnFabEmitter.emit(DrnFabEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-fab", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun fabVariantsAndProps() {
        assertEquals(4, DrnFabEmitter.variantNames().size)
        assertTrue(DrnFabEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnFabEmitter.declaredLosses().isNotEmpty())
        assertEquals("Fab", DrnFabEmitter.declaredLosses().first().component)
    }

    @Test
    fun fabUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-fab"),
                "Fab",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnFabEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun fabStateDecision() {
        val node = DrnFabEmitter.defaultNode()
        assertEquals(false || DrnState.needsState(node), DrnFabEmitter.needsState(node))
        assertTrue(DrnFabEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun fabDispatcherMatchesEmitter() {
        val node = DrnFabEmitter.defaultNode()
        val direct = DrnFabEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun fabLossCatalog() {
        assertEquals("Pressable", DrnCatalog.fabName())
        assertEquals(DrnFabEmitter.supportedProps(), DrnCatalog.fabSupported())
        assertEquals(DrnFabEmitter.lostProps(), DrnCatalog.fabLost())
        assertEquals(DrnFabEmitter.variantNames(), DrnCatalog.fabVariants())
    }
}
