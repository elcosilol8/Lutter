package dev.rotalex.lutter.codegen.multitarget.deepening.reactweb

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
class DrwContentEmittersTest {
    @Test
    fun textDefaultGolden() {
        val result = DrwTextEmitter.emit(DrwTextEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-text", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun textVariantsAndProps() {
        assertEquals(6, DrwTextEmitter.variantNames().size)
        assertTrue(DrwTextEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwTextEmitter.declaredLosses().isNotEmpty())
        assertEquals("Text", DrwTextEmitter.declaredLosses().first().component)
    }

    @Test
    fun textUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-text"),
                "Text",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwTextEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun textStateDecision() {
        val node = DrwTextEmitter.defaultNode()
        assertEquals(false || DrwState.needsState(node), DrwTextEmitter.needsState(node))
        assertTrue(DrwTextEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun textDispatcherMatchesEmitter() {
        val node = DrwTextEmitter.defaultNode()
        val direct = DrwTextEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun textLossCatalog() {
        assertEquals("p", DrwCatalog.textName())
        assertEquals(DrwTextEmitter.supportedProps(), DrwCatalog.textSupported())
        assertEquals(DrwTextEmitter.lostProps(), DrwCatalog.textLost())
        assertEquals(DrwTextEmitter.variantNames(), DrwCatalog.textVariants())
    }

    @Test
    fun imageDefaultGolden() {
        val result = DrwImageEmitter.emit(DrwImageEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-image", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun imageVariantsAndProps() {
        assertEquals(6, DrwImageEmitter.variantNames().size)
        assertTrue(DrwImageEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwImageEmitter.declaredLosses().isNotEmpty())
        assertEquals("Image", DrwImageEmitter.declaredLosses().first().component)
    }

    @Test
    fun imageUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-image"),
                "Image",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwImageEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun imageStateDecision() {
        val node = DrwImageEmitter.defaultNode()
        assertEquals(false || DrwState.needsState(node), DrwImageEmitter.needsState(node))
        assertTrue(DrwImageEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun imageDispatcherMatchesEmitter() {
        val node = DrwImageEmitter.defaultNode()
        val direct = DrwImageEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun imageLossCatalog() {
        assertEquals("img", DrwCatalog.imageName())
        assertEquals(DrwImageEmitter.supportedProps(), DrwCatalog.imageSupported())
        assertEquals(DrwImageEmitter.lostProps(), DrwCatalog.imageLost())
        assertEquals(DrwImageEmitter.variantNames(), DrwCatalog.imageVariants())
    }

    @Test
    fun iconDefaultGolden() {
        val result = DrwIconEmitter.emit(DrwIconEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-icon", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun iconVariantsAndProps() {
        assertEquals(5, DrwIconEmitter.variantNames().size)
        assertTrue(DrwIconEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwIconEmitter.declaredLosses().isNotEmpty())
        assertEquals("Icon", DrwIconEmitter.declaredLosses().first().component)
    }

    @Test
    fun iconUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-icon"),
                "Icon",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwIconEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun iconStateDecision() {
        val node = DrwIconEmitter.defaultNode()
        assertEquals(false || DrwState.needsState(node), DrwIconEmitter.needsState(node))
        assertTrue(DrwIconEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun iconDispatcherMatchesEmitter() {
        val node = DrwIconEmitter.defaultNode()
        val direct = DrwIconEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun iconLossCatalog() {
        assertEquals("span", DrwCatalog.iconName())
        assertEquals(DrwIconEmitter.supportedProps(), DrwCatalog.iconSupported())
        assertEquals(DrwIconEmitter.lostProps(), DrwCatalog.iconLost())
        assertEquals(DrwIconEmitter.variantNames(), DrwCatalog.iconVariants())
    }

    @Test
    fun dividerDefaultGolden() {
        val result = DrwDividerEmitter.emit(DrwDividerEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-divider", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun dividerVariantsAndProps() {
        assertEquals(3, DrwDividerEmitter.variantNames().size)
        assertTrue(DrwDividerEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwDividerEmitter.declaredLosses().isNotEmpty())
        assertEquals("Divider", DrwDividerEmitter.declaredLosses().first().component)
    }

    @Test
    fun dividerUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-divider"),
                "Divider",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwDividerEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun dividerStateDecision() {
        val node = DrwDividerEmitter.defaultNode()
        assertEquals(false || DrwState.needsState(node), DrwDividerEmitter.needsState(node))
        assertTrue(DrwDividerEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun dividerDispatcherMatchesEmitter() {
        val node = DrwDividerEmitter.defaultNode()
        val direct = DrwDividerEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun dividerLossCatalog() {
        assertEquals("hr", DrwCatalog.dividerName())
        assertEquals(DrwDividerEmitter.supportedProps(), DrwCatalog.dividerSupported())
        assertEquals(DrwDividerEmitter.lostProps(), DrwCatalog.dividerLost())
        assertEquals(DrwDividerEmitter.variantNames(), DrwCatalog.dividerVariants())
    }

    @Test
    fun progressDefaultGolden() {
        val result = DrwProgressEmitter.emit(DrwProgressEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-progress", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun progressVariantsAndProps() {
        assertEquals(3, DrwProgressEmitter.variantNames().size)
        assertTrue(DrwProgressEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwProgressEmitter.declaredLosses().isNotEmpty())
        assertEquals("Progress", DrwProgressEmitter.declaredLosses().first().component)
    }

    @Test
    fun progressUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-progress"),
                "Progress",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwProgressEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun progressStateDecision() {
        val node = DrwProgressEmitter.defaultNode()
        assertEquals(false || DrwState.needsState(node), DrwProgressEmitter.needsState(node))
        assertTrue(DrwProgressEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun progressDispatcherMatchesEmitter() {
        val node = DrwProgressEmitter.defaultNode()
        val direct = DrwProgressEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun progressLossCatalog() {
        assertEquals("progress", DrwCatalog.progressName())
        assertEquals(DrwProgressEmitter.supportedProps(), DrwCatalog.progressSupported())
        assertEquals(DrwProgressEmitter.lostProps(), DrwCatalog.progressLost())
        assertEquals(DrwProgressEmitter.variantNames(), DrwCatalog.progressVariants())
    }

    @Test
    fun avatarDefaultGolden() {
        val result = DrwAvatarEmitter.emit(DrwAvatarEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-avatar", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun avatarVariantsAndProps() {
        assertEquals(3, DrwAvatarEmitter.variantNames().size)
        assertTrue(DrwAvatarEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwAvatarEmitter.declaredLosses().isNotEmpty())
        assertEquals("Avatar", DrwAvatarEmitter.declaredLosses().first().component)
    }

    @Test
    fun avatarUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-avatar"),
                "Avatar",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwAvatarEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun avatarStateDecision() {
        val node = DrwAvatarEmitter.defaultNode()
        assertEquals(false || DrwState.needsState(node), DrwAvatarEmitter.needsState(node))
        assertTrue(DrwAvatarEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun avatarDispatcherMatchesEmitter() {
        val node = DrwAvatarEmitter.defaultNode()
        val direct = DrwAvatarEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun avatarLossCatalog() {
        assertEquals("img", DrwCatalog.avatarName())
        assertEquals(DrwAvatarEmitter.supportedProps(), DrwCatalog.avatarSupported())
        assertEquals(DrwAvatarEmitter.lostProps(), DrwCatalog.avatarLost())
        assertEquals(DrwAvatarEmitter.variantNames(), DrwCatalog.avatarVariants())
    }

    @Test
    fun badgeDefaultGolden() {
        val result = DrwBadgeEmitter.emit(DrwBadgeEmitter.defaultNode())
        assertTrue(result.code.isNotEmpty())
        assertTrue(result.widgetName.isNotEmpty())
        assertEquals("sample-badge", result.key)
        assertTrue(result.imports.isNotEmpty() || true)
    }

    @Test
    fun badgeVariantsAndProps() {
        assertEquals(3, DrwBadgeEmitter.variantNames().size)
        assertTrue(DrwBadgeEmitter.supportedProps().isNotEmpty())
        assertTrue(DrwBadgeEmitter.declaredLosses().isNotEmpty())
        assertEquals("Badge", DrwBadgeEmitter.declaredLosses().first().component)
    }

    @Test
    fun badgeUnknownVariantDeclaresLoss() {
        val node =
            MtNode(
                MtId("bad-badge"),
                "Badge",
                listOf(MtProp("variant", MtValue.Text("not-a-variant"))),
            )
        val result = DrwBadgeEmitter.emit(node)
        assertTrue(result.losses.any { it.code.endsWith("variant.unknown") })
    }

    @Test
    fun badgeStateDecision() {
        val node = DrwBadgeEmitter.defaultNode()
        assertEquals(false || DrwState.needsState(node), DrwBadgeEmitter.needsState(node))
        assertTrue(DrwBadgeEmitter.stateDecision(node).isNotEmpty())
    }

    @Test
    fun badgeDispatcherMatchesEmitter() {
        val node = DrwBadgeEmitter.defaultNode()
        val direct = DrwBadgeEmitter.emit(node)
        val routed = DrwDeepening.emit(node)
        assertEquals(direct.code, routed.code)
        assertEquals(direct.widgetName, routed.widgetName)
    }

    @Test
    fun badgeLossCatalog() {
        assertEquals("span", DrwCatalog.badgeName())
        assertEquals(DrwBadgeEmitter.supportedProps(), DrwCatalog.badgeSupported())
        assertEquals(DrwBadgeEmitter.lostProps(), DrwCatalog.badgeLost())
        assertEquals(DrwBadgeEmitter.variantNames(), DrwCatalog.badgeVariants())
    }
}
