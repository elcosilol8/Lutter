package dev.rotalex.lutter.codegen.multitarget.deepening.flutter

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
class DfContentEmittersTest {
    @Test
    fun textDefaultGolden() {
        val result = DfTextEmitter.emit(DfTextEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-text", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun textVariantsAndProps() {
        assertEquals(6, DfTextEmitter.variantNames().size)
        assertTrue(DfTextEmitter.supportedProps().isNotEmpty())
        assertTrue(DfTextEmitter.declaredLosses().isNotEmpty())
        assertEquals("Text", DfTextEmitter.declaredLosses().first().component)
    }

    @Test
    fun textUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-text"),
                "Text",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfTextEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun textStateDecision() {
        val node = DfTextEmitter.defaultNode()
        assertEquals(false || DfState.needsState(node), DfTextEmitter.needsState(node))
        assertTrue(DfTextEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun textDispatcherMatchesEmitter() {
        val node = DfTextEmitter.defaultNode()
        val direct = DfTextEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun textLossCatalog() {
        assertEquals("Text", DfCatalog.textName())
        assertEquals(DfTextEmitter.supportedProps(), DfCatalog.textSupported())
        assertEquals(DfTextEmitter.lostProps(), DfCatalog.textLost())
        assertEquals(DfTextEmitter.variantNames(), DfCatalog.textVariants())
    }

    @Test
    fun imageDefaultGolden() {
        val result = DfImageEmitter.emit(DfImageEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-image", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun imageVariantsAndProps() {
        assertEquals(6, DfImageEmitter.variantNames().size)
        assertTrue(DfImageEmitter.supportedProps().isNotEmpty())
        assertTrue(DfImageEmitter.declaredLosses().isNotEmpty())
        assertEquals("Image", DfImageEmitter.declaredLosses().first().component)
    }

    @Test
    fun imageUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-image"),
                "Image",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfImageEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun imageStateDecision() {
        val node = DfImageEmitter.defaultNode()
        assertEquals(false || DfState.needsState(node), DfImageEmitter.needsState(node))
        assertTrue(DfImageEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun imageDispatcherMatchesEmitter() {
        val node = DfImageEmitter.defaultNode()
        val direct = DfImageEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun imageLossCatalog() {
        assertEquals("Image.network", DfCatalog.imageName())
        assertEquals(DfImageEmitter.supportedProps(), DfCatalog.imageSupported())
        assertEquals(DfImageEmitter.lostProps(), DfCatalog.imageLost())
        assertEquals(DfImageEmitter.variantNames(), DfCatalog.imageVariants())
    }

    @Test
    fun iconDefaultGolden() {
        val result = DfIconEmitter.emit(DfIconEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-icon", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun iconVariantsAndProps() {
        assertEquals(5, DfIconEmitter.variantNames().size)
        assertTrue(DfIconEmitter.supportedProps().isNotEmpty())
        assertTrue(DfIconEmitter.declaredLosses().isNotEmpty())
        assertEquals("Icon", DfIconEmitter.declaredLosses().first().component)
    }

    @Test
    fun iconUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-icon"),
                "Icon",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfIconEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun iconStateDecision() {
        val node = DfIconEmitter.defaultNode()
        assertEquals(false || DfState.needsState(node), DfIconEmitter.needsState(node))
        assertTrue(DfIconEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun iconDispatcherMatchesEmitter() {
        val node = DfIconEmitter.defaultNode()
        val direct = DfIconEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun iconLossCatalog() {
        assertEquals("Icon", DfCatalog.iconName())
        assertEquals(DfIconEmitter.supportedProps(), DfCatalog.iconSupported())
        assertEquals(DfIconEmitter.lostProps(), DfCatalog.iconLost())
        assertEquals(DfIconEmitter.variantNames(), DfCatalog.iconVariants())
    }

    @Test
    fun dividerDefaultGolden() {
        val result = DfDividerEmitter.emit(DfDividerEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-divider", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun dividerVariantsAndProps() {
        assertEquals(3, DfDividerEmitter.variantNames().size)
        assertTrue(DfDividerEmitter.supportedProps().isNotEmpty())
        assertTrue(DfDividerEmitter.declaredLosses().isNotEmpty())
        assertEquals("Divider", DfDividerEmitter.declaredLosses().first().component)
    }

    @Test
    fun dividerUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-divider"),
                "Divider",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfDividerEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun dividerStateDecision() {
        val node = DfDividerEmitter.defaultNode()
        assertEquals(false || DfState.needsState(node), DfDividerEmitter.needsState(node))
        assertTrue(DfDividerEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun dividerDispatcherMatchesEmitter() {
        val node = DfDividerEmitter.defaultNode()
        val direct = DfDividerEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun dividerLossCatalog() {
        assertEquals("Divider", DfCatalog.dividerName())
        assertEquals(DfDividerEmitter.supportedProps(), DfCatalog.dividerSupported())
        assertEquals(DfDividerEmitter.lostProps(), DfCatalog.dividerLost())
        assertEquals(DfDividerEmitter.variantNames(), DfCatalog.dividerVariants())
    }

    @Test
    fun progressDefaultGolden() {
        val result = DfProgressEmitter.emit(DfProgressEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-progress", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun progressVariantsAndProps() {
        assertEquals(3, DfProgressEmitter.variantNames().size)
        assertTrue(DfProgressEmitter.supportedProps().isNotEmpty())
        assertTrue(DfProgressEmitter.declaredLosses().isNotEmpty())
        assertEquals("Progress", DfProgressEmitter.declaredLosses().first().component)
    }

    @Test
    fun progressUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-progress"),
                "Progress",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfProgressEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun progressStateDecision() {
        val node = DfProgressEmitter.defaultNode()
        assertEquals(false || DfState.needsState(node), DfProgressEmitter.needsState(node))
        assertTrue(DfProgressEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun progressDispatcherMatchesEmitter() {
        val node = DfProgressEmitter.defaultNode()
        val direct = DfProgressEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun progressLossCatalog() {
        assertEquals("LinearProgressIndicator", DfCatalog.progressName())
        assertEquals(DfProgressEmitter.supportedProps(), DfCatalog.progressSupported())
        assertEquals(DfProgressEmitter.lostProps(), DfCatalog.progressLost())
        assertEquals(DfProgressEmitter.variantNames(), DfCatalog.progressVariants())
    }

    @Test
    fun avatarDefaultGolden() {
        val result = DfAvatarEmitter.emit(DfAvatarEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-avatar", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun avatarVariantsAndProps() {
        assertEquals(3, DfAvatarEmitter.variantNames().size)
        assertTrue(DfAvatarEmitter.supportedProps().isNotEmpty())
        assertTrue(DfAvatarEmitter.declaredLosses().isNotEmpty())
        assertEquals("Avatar", DfAvatarEmitter.declaredLosses().first().component)
    }

    @Test
    fun avatarUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-avatar"),
                "Avatar",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfAvatarEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun avatarStateDecision() {
        val node = DfAvatarEmitter.defaultNode()
        assertEquals(false || DfState.needsState(node), DfAvatarEmitter.needsState(node))
        assertTrue(DfAvatarEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun avatarDispatcherMatchesEmitter() {
        val node = DfAvatarEmitter.defaultNode()
        val direct = DfAvatarEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun avatarLossCatalog() {
        assertEquals("CircleAvatar", DfCatalog.avatarName())
        assertEquals(DfAvatarEmitter.supportedProps(), DfCatalog.avatarSupported())
        assertEquals(DfAvatarEmitter.lostProps(), DfCatalog.avatarLost())
        assertEquals(DfAvatarEmitter.variantNames(), DfCatalog.avatarVariants())
    }

    @Test
    fun badgeDefaultGolden() {
        val result = DfBadgeEmitter.emit(DfBadgeEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-badge", result.key)
        assertTrue(result.imports.isNotEmpty() || false)
    }

    @Test
    fun badgeVariantsAndProps() {
        assertEquals(3, DfBadgeEmitter.variantNames().size)
        assertTrue(DfBadgeEmitter.supportedProps().isNotEmpty())
        assertTrue(DfBadgeEmitter.declaredLosses().isNotEmpty())
        assertEquals("Badge", DfBadgeEmitter.declaredLosses().first().component)
    }

    @Test
    fun badgeUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-badge"),
                "Badge",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DfBadgeEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun badgeStateDecision() {
        val node = DfBadgeEmitter.defaultNode()
        assertEquals(false || DfState.needsState(node), DfBadgeEmitter.needsState(node))
        assertTrue(DfBadgeEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun badgeDispatcherMatchesEmitter() {
        val node = DfBadgeEmitter.defaultNode()
        val direct = DfBadgeEmitter.emit(node)
        val routed = DfDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun badgeLossCatalog() {
        assertEquals("Badge", DfCatalog.badgeName())
        assertEquals(DfBadgeEmitter.supportedProps(), DfCatalog.badgeSupported())
        assertEquals(DfBadgeEmitter.lostProps(), DfCatalog.badgeLost())
        assertEquals(DfBadgeEmitter.variantNames(), DfCatalog.badgeVariants())
    }
}
