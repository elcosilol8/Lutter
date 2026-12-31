package dev.rotalex.lutter.codegen.multitarget.deepening.reactnative

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Golden tests for content deepening emitters in this target.
 */
class DrnContentEmittersTest {
    @Test
    fun textDefaultGolden() {
        val result = DrnTextEmitter.emit(DrnTextEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-text", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun textVariantsAndProps() {
        assertEquals(6, DrnTextEmitter.variantNames().size)
        assertTrue(DrnTextEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnTextEmitter.declaredLosses().isNotEmpty())
        assertEquals("Text", DrnTextEmitter.declaredLosses().first().component)
    }

    @Test
    fun textUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-text"),
                "Text",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnTextEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun textStateDecision() {
        val node = DrnTextEmitter.defaultNode()
        assertEquals(false || DrnState.needsState(node), DrnTextEmitter.needsState(node))
        assertTrue(DrnTextEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun textDispatcherMatchesEmitter() {
        val node = DrnTextEmitter.defaultNode()
        val direct = DrnTextEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun textLossCatalog() {
        assertEquals("Text", DrnCatalog.textName())
        assertEquals(DrnTextEmitter.supportedProps(), DrnCatalog.textSupported())
        assertEquals(DrnTextEmitter.lostProps(), DrnCatalog.textLost())
        assertEquals(DrnTextEmitter.variantNames(), DrnCatalog.textVariants())
    }

    @Test
    fun imageDefaultGolden() {
        val result = DrnImageEmitter.emit(DrnImageEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-image", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun imageVariantsAndProps() {
        assertEquals(6, DrnImageEmitter.variantNames().size)
        assertTrue(DrnImageEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnImageEmitter.declaredLosses().isNotEmpty())
        assertEquals("Image", DrnImageEmitter.declaredLosses().first().component)
    }

    @Test
    fun imageUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-image"),
                "Image",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnImageEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun imageStateDecision() {
        val node = DrnImageEmitter.defaultNode()
        assertEquals(false || DrnState.needsState(node), DrnImageEmitter.needsState(node))
        assertTrue(DrnImageEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun imageDispatcherMatchesEmitter() {
        val node = DrnImageEmitter.defaultNode()
        val direct = DrnImageEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun imageLossCatalog() {
        assertEquals("Image", DrnCatalog.imageName())
        assertEquals(DrnImageEmitter.supportedProps(), DrnCatalog.imageSupported())
        assertEquals(DrnImageEmitter.lostProps(), DrnCatalog.imageLost())
        assertEquals(DrnImageEmitter.variantNames(), DrnCatalog.imageVariants())
    }

    @Test
    fun iconDefaultGolden() {
        val result = DrnIconEmitter.emit(DrnIconEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-icon", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun iconVariantsAndProps() {
        assertEquals(5, DrnIconEmitter.variantNames().size)
        assertTrue(DrnIconEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnIconEmitter.declaredLosses().isNotEmpty())
        assertEquals("Icon", DrnIconEmitter.declaredLosses().first().component)
    }

    @Test
    fun iconUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-icon"),
                "Icon",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnIconEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun iconStateDecision() {
        val node = DrnIconEmitter.defaultNode()
        assertEquals(false || DrnState.needsState(node), DrnIconEmitter.needsState(node))
        assertTrue(DrnIconEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun iconDispatcherMatchesEmitter() {
        val node = DrnIconEmitter.defaultNode()
        val direct = DrnIconEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun iconLossCatalog() {
        assertEquals("Text", DrnCatalog.iconName())
        assertEquals(DrnIconEmitter.supportedProps(), DrnCatalog.iconSupported())
        assertEquals(DrnIconEmitter.lostProps(), DrnCatalog.iconLost())
        assertEquals(DrnIconEmitter.variantNames(), DrnCatalog.iconVariants())
    }

    @Test
    fun dividerDefaultGolden() {
        val result = DrnDividerEmitter.emit(DrnDividerEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-divider", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun dividerVariantsAndProps() {
        assertEquals(3, DrnDividerEmitter.variantNames().size)
        assertTrue(DrnDividerEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnDividerEmitter.declaredLosses().isNotEmpty())
        assertEquals("Divider", DrnDividerEmitter.declaredLosses().first().component)
    }

    @Test
    fun dividerUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-divider"),
                "Divider",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnDividerEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun dividerStateDecision() {
        val node = DrnDividerEmitter.defaultNode()
        assertEquals(false || DrnState.needsState(node), DrnDividerEmitter.needsState(node))
        assertTrue(DrnDividerEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun dividerDispatcherMatchesEmitter() {
        val node = DrnDividerEmitter.defaultNode()
        val direct = DrnDividerEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun dividerLossCatalog() {
        assertEquals("View", DrnCatalog.dividerName())
        assertEquals(DrnDividerEmitter.supportedProps(), DrnCatalog.dividerSupported())
        assertEquals(DrnDividerEmitter.lostProps(), DrnCatalog.dividerLost())
        assertEquals(DrnDividerEmitter.variantNames(), DrnCatalog.dividerVariants())
    }

    @Test
    fun progressDefaultGolden() {
        val result = DrnProgressEmitter.emit(DrnProgressEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-progress", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun progressVariantsAndProps() {
        assertEquals(3, DrnProgressEmitter.variantNames().size)
        assertTrue(DrnProgressEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnProgressEmitter.declaredLosses().isNotEmpty())
        assertEquals("Progress", DrnProgressEmitter.declaredLosses().first().component)
    }

    @Test
    fun progressUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-progress"),
                "Progress",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnProgressEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun progressStateDecision() {
        val node = DrnProgressEmitter.defaultNode()
        assertEquals(false || DrnState.needsState(node), DrnProgressEmitter.needsState(node))
        assertTrue(DrnProgressEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun progressDispatcherMatchesEmitter() {
        val node = DrnProgressEmitter.defaultNode()
        val direct = DrnProgressEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun progressLossCatalog() {
        assertEquals("ActivityIndicator", DrnCatalog.progressName())
        assertEquals(DrnProgressEmitter.supportedProps(), DrnCatalog.progressSupported())
        assertEquals(DrnProgressEmitter.lostProps(), DrnCatalog.progressLost())
        assertEquals(DrnProgressEmitter.variantNames(), DrnCatalog.progressVariants())
    }

    @Test
    fun avatarDefaultGolden() {
        val result = DrnAvatarEmitter.emit(DrnAvatarEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-avatar", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun avatarVariantsAndProps() {
        assertEquals(3, DrnAvatarEmitter.variantNames().size)
        assertTrue(DrnAvatarEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnAvatarEmitter.declaredLosses().isNotEmpty())
        assertEquals("Avatar", DrnAvatarEmitter.declaredLosses().first().component)
    }

    @Test
    fun avatarUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-avatar"),
                "Avatar",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnAvatarEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun avatarStateDecision() {
        val node = DrnAvatarEmitter.defaultNode()
        assertEquals(false || DrnState.needsState(node), DrnAvatarEmitter.needsState(node))
        assertTrue(DrnAvatarEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun avatarDispatcherMatchesEmitter() {
        val node = DrnAvatarEmitter.defaultNode()
        val direct = DrnAvatarEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun avatarLossCatalog() {
        assertEquals("Image", DrnCatalog.avatarName())
        assertEquals(DrnAvatarEmitter.supportedProps(), DrnCatalog.avatarSupported())
        assertEquals(DrnAvatarEmitter.lostProps(), DrnCatalog.avatarLost())
        assertEquals(DrnAvatarEmitter.variantNames(), DrnCatalog.avatarVariants())
    }

    @Test
    fun badgeDefaultGolden() {
        val result = DrnBadgeEmitter.emit(DrnBadgeEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-badge", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun badgeVariantsAndProps() {
        assertEquals(3, DrnBadgeEmitter.variantNames().size)
        assertTrue(DrnBadgeEmitter.supportedProps().isNotEmpty())
        assertTrue(DrnBadgeEmitter.declaredLosses().isNotEmpty())
        assertEquals("Badge", DrnBadgeEmitter.declaredLosses().first().component)
    }

    @Test
    fun badgeUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-badge"),
                "Badge",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrnBadgeEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun badgeStateDecision() {
        val node = DrnBadgeEmitter.defaultNode()
        assertEquals(false || DrnState.needsState(node), DrnBadgeEmitter.needsState(node))
        assertTrue(DrnBadgeEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun badgeDispatcherMatchesEmitter() {
        val node = DrnBadgeEmitter.defaultNode()
        val direct = DrnBadgeEmitter.emit(node)
        val routed = DrnDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun badgeLossCatalog() {
        assertEquals("View", DrnCatalog.badgeName())
        assertEquals(DrnBadgeEmitter.supportedProps(), DrnCatalog.badgeSupported())
        assertEquals(DrnBadgeEmitter.lostProps(), DrnCatalog.badgeLost())
        assertEquals(DrnBadgeEmitter.variantNames(), DrnCatalog.badgeVariants())
    }
}
