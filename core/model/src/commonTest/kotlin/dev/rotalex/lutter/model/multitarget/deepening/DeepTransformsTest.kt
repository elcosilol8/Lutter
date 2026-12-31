package dev.rotalex.lutter.model.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFalse
import kotlin.test.assertFailsWith

class DeepTransformsTest {
    @Test
    fun deepTransformRenameVStackKindAppliesToSample() {
        val result = DeepTransformRenameVStackKind.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameVStackKind.name.isNotBlank())
        assertTrue(DeepTransformRenameVStackKind.description.isNotBlank())
        val empty = DeepTransformRenameVStackKind.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameHStackKindAppliesToSample() {
        val result = DeepTransformRenameHStackKind.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameHStackKind.name.isNotBlank())
        assertTrue(DeepTransformRenameHStackKind.description.isNotBlank())
        val empty = DeepTransformRenameHStackKind.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameZStackKindAppliesToSample() {
        val result = DeepTransformRenameZStackKind.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameZStackKind.name.isNotBlank())
        assertTrue(DeepTransformRenameZStackKind.description.isNotBlank())
        val empty = DeepTransformRenameZStackKind.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameLabelKindAppliesToSample() {
        val result = DeepTransformRenameLabelKind.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameLabelKind.name.isNotBlank())
        assertTrue(DeepTransformRenameLabelKind.description.isNotBlank())
        val empty = DeepTransformRenameLabelKind.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameInputKindAppliesToSample() {
        val result = DeepTransformRenameInputKind.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameInputKind.name.isNotBlank())
        assertTrue(DeepTransformRenameInputKind.description.isNotBlank())
        val empty = DeepTransformRenameInputKind.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameToggleKindAppliesToSample() {
        val result = DeepTransformRenameToggleKind.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameToggleKind.name.isNotBlank())
        assertTrue(DeepTransformRenameToggleKind.description.isNotBlank())
        val empty = DeepTransformRenameToggleKind.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameSeparatorKindAppliesToSample() {
        val result = DeepTransformRenameSeparatorKind.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameSeparatorKind.name.isNotBlank())
        assertTrue(DeepTransformRenameSeparatorKind.description.isNotBlank())
        val empty = DeepTransformRenameSeparatorKind.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameLoadingIndicatorKindAppliesToSample() {
        val result = DeepTransformRenameLoadingIndicatorKind.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameLoadingIndicatorKind.name.isNotBlank())
        assertTrue(DeepTransformRenameLoadingIndicatorKind.description.isNotBlank())
        val empty = DeepTransformRenameLoadingIndicatorKind.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameFloatingButtonKindAppliesToSample() {
        val result = DeepTransformRenameFloatingButtonKind.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameFloatingButtonKind.name.isNotBlank())
        assertTrue(DeepTransformRenameFloatingButtonKind.description.isNotBlank())
        val empty = DeepTransformRenameFloatingButtonKind.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameModalKindAppliesToSample() {
        val result = DeepTransformRenameModalKind.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameModalKind.name.isNotBlank())
        assertTrue(DeepTransformRenameModalKind.description.isNotBlank())
        val empty = DeepTransformRenameModalKind.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameTextContentPropAppliesToSample() {
        val result = DeepTransformRenameTextContentProp.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameTextContentProp.name.isNotBlank())
        assertTrue(DeepTransformRenameTextContentProp.description.isNotBlank())
        val empty = DeepTransformRenameTextContentProp.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameButtonTitlePropAppliesToSample() {
        val result = DeepTransformRenameButtonTitleProp.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameButtonTitleProp.name.isNotBlank())
        assertTrue(DeepTransformRenameButtonTitleProp.description.isNotBlank())
        val empty = DeepTransformRenameButtonTitleProp.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameImageUrlPropAppliesToSample() {
        val result = DeepTransformRenameImageUrlProp.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameImageUrlProp.name.isNotBlank())
        assertTrue(DeepTransformRenameImageUrlProp.description.isNotBlank())
        val empty = DeepTransformRenameImageUrlProp.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameIconNamePropAppliesToSample() {
        val result = DeepTransformRenameIconNameProp.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameIconNameProp.name.isNotBlank())
        assertTrue(DeepTransformRenameIconNameProp.description.isNotBlank())
        val empty = DeepTransformRenameIconNameProp.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameTextFieldHintPropAppliesToSample() {
        val result = DeepTransformRenameTextFieldHintProp.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameTextFieldHintProp.name.isNotBlank())
        assertTrue(DeepTransformRenameTextFieldHintProp.description.isNotBlank())
        val empty = DeepTransformRenameTextFieldHintProp.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameSliderCurrentPropAppliesToSample() {
        val result = DeepTransformRenameSliderCurrentProp.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameSliderCurrentProp.name.isNotBlank())
        assertTrue(DeepTransformRenameSliderCurrentProp.description.isNotBlank())
        val empty = DeepTransformRenameSliderCurrentProp.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameSwitchOnPropAppliesToSample() {
        val result = DeepTransformRenameSwitchOnProp.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameSwitchOnProp.name.isNotBlank())
        assertTrue(DeepTransformRenameSwitchOnProp.description.isNotBlank())
        val empty = DeepTransformRenameSwitchOnProp.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameCheckboxOnPropAppliesToSample() {
        val result = DeepTransformRenameCheckboxOnProp.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameCheckboxOnProp.name.isNotBlank())
        assertTrue(DeepTransformRenameCheckboxOnProp.description.isNotBlank())
        val empty = DeepTransformRenameCheckboxOnProp.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameGridColsPropAppliesToSample() {
        val result = DeepTransformRenameGridColsProp.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameGridColsProp.name.isNotBlank())
        assertTrue(DeepTransformRenameGridColsProp.description.isNotBlank())
        val empty = DeepTransformRenameGridColsProp.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameListSpacingPropAppliesToSample() {
        val result = DeepTransformRenameListSpacingProp.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameListSpacingProp.name.isNotBlank())
        assertTrue(DeepTransformRenameListSpacingProp.description.isNotBlank())
        val empty = DeepTransformRenameListSpacingProp.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameColumnSpacingPropAppliesToSample() {
        val result = DeepTransformRenameColumnSpacingProp.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameColumnSpacingProp.name.isNotBlank())
        assertTrue(DeepTransformRenameColumnSpacingProp.description.isNotBlank())
        val empty = DeepTransformRenameColumnSpacingProp.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameRowSpacingPropAppliesToSample() {
        val result = DeepTransformRenameRowSpacingProp.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameRowSpacingProp.name.isNotBlank())
        assertTrue(DeepTransformRenameRowSpacingProp.description.isNotBlank())
        val empty = DeepTransformRenameRowSpacingProp.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameCardRadiusPropAppliesToSample() {
        val result = DeepTransformRenameCardRadiusProp.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameCardRadiusProp.name.isNotBlank())
        assertTrue(DeepTransformRenameCardRadiusProp.description.isNotBlank())
        val empty = DeepTransformRenameCardRadiusProp.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameTextSizePropAppliesToSample() {
        val result = DeepTransformRenameTextSizeProp.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameTextSizeProp.name.isNotBlank())
        assertTrue(DeepTransformRenameTextSizeProp.description.isNotBlank())
        val empty = DeepTransformRenameTextSizeProp.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameProgressFractionPropAppliesToSample() {
        val result = DeepTransformRenameProgressFractionProp.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameProgressFractionProp.name.isNotBlank())
        assertTrue(DeepTransformRenameProgressFractionProp.description.isNotBlank())
        val empty = DeepTransformRenameProgressFractionProp.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformDefaultButtonVariantAppliesToSample() {
        val result = DeepTransformDefaultButtonVariant.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformDefaultButtonVariant.name.isNotBlank())
        assertTrue(DeepTransformDefaultButtonVariant.description.isNotBlank())
        val empty = DeepTransformDefaultButtonVariant.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformDefaultTextOverflowAppliesToSample() {
        val result = DeepTransformDefaultTextOverflow.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformDefaultTextOverflow.name.isNotBlank())
        assertTrue(DeepTransformDefaultTextOverflow.description.isNotBlank())
        val empty = DeepTransformDefaultTextOverflow.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformDefaultImageContentScaleAppliesToSample() {
        val result = DeepTransformDefaultImageContentScale.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformDefaultImageContentScale.name.isNotBlank())
        assertTrue(DeepTransformDefaultImageContentScale.description.isNotBlank())
        val empty = DeepTransformDefaultImageContentScale.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformDefaultListOrientationAppliesToSample() {
        val result = DeepTransformDefaultListOrientation.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformDefaultListOrientation.name.isNotBlank())
        assertTrue(DeepTransformDefaultListOrientation.description.isNotBlank())
        val empty = DeepTransformDefaultListOrientation.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformDefaultScrollOrientationAppliesToSample() {
        val result = DeepTransformDefaultScrollOrientation.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformDefaultScrollOrientation.name.isNotBlank())
        assertTrue(DeepTransformDefaultScrollOrientation.description.isNotBlank())
        val empty = DeepTransformDefaultScrollOrientation.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformDefaultDividerOrientationAppliesToSample() {
        val result = DeepTransformDefaultDividerOrientation.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformDefaultDividerOrientation.name.isNotBlank())
        assertTrue(DeepTransformDefaultDividerOrientation.description.isNotBlank())
        val empty = DeepTransformDefaultDividerOrientation.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformDefaultChipVariantAppliesToSample() {
        val result = DeepTransformDefaultChipVariant.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformDefaultChipVariant.name.isNotBlank())
        assertTrue(DeepTransformDefaultChipVariant.description.isNotBlank())
        val empty = DeepTransformDefaultChipVariant.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformDefaultProgressVariantAppliesToSample() {
        val result = DeepTransformDefaultProgressVariant.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformDefaultProgressVariant.name.isNotBlank())
        assertTrue(DeepTransformDefaultProgressVariant.description.isNotBlank())
        val empty = DeepTransformDefaultProgressVariant.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformDefaultTextFieldKeyboardTypeAppliesToSample() {
        val result = DeepTransformDefaultTextFieldKeyboardType.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformDefaultTextFieldKeyboardType.name.isNotBlank())
        assertTrue(DeepTransformDefaultTextFieldKeyboardType.description.isNotBlank())
        val empty = DeepTransformDefaultTextFieldKeyboardType.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformDefaultFabSizeVariantAppliesToSample() {
        val result = DeepTransformDefaultFabSizeVariant.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformDefaultFabSizeVariant.name.isNotBlank())
        assertTrue(DeepTransformDefaultFabSizeVariant.description.isNotBlank())
        val empty = DeepTransformDefaultFabSizeVariant.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformDropTextFontFamilyAppliesToSample() {
        val result = DeepTransformDropTextFontFamily.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformDropTextFontFamily.name.isNotBlank())
        assertTrue(DeepTransformDropTextFontFamily.description.isNotBlank())
        val empty = DeepTransformDropTextFontFamily.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformDropButtonRippleColorAppliesToSample() {
        val result = DeepTransformDropButtonRippleColor.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformDropButtonRippleColor.name.isNotBlank())
        assertTrue(DeepTransformDropButtonRippleColor.description.isNotBlank())
        val empty = DeepTransformDropButtonRippleColor.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformDropImageTintAppliesToSample() {
        val result = DeepTransformDropImageTint.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformDropImageTint.name.isNotBlank())
        assertTrue(DeepTransformDropImageTint.description.isNotBlank())
        val empty = DeepTransformDropImageTint.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformDropColumnBackgroundImageAppliesToSample() {
        val result = DeepTransformDropColumnBackgroundImage.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformDropColumnBackgroundImage.name.isNotBlank())
        assertTrue(DeepTransformDropColumnBackgroundImage.description.isNotBlank())
        val empty = DeepTransformDropColumnBackgroundImage.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformDropCardShadowColorAppliesToSample() {
        val result = DeepTransformDropCardShadowColor.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformDropCardShadowColor.name.isNotBlank())
        assertTrue(DeepTransformDropCardShadowColor.description.isNotBlank())
        val empty = DeepTransformDropCardShadowColor.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformDropTextFieldBorderColorAppliesToSample() {
        val result = DeepTransformDropTextFieldBorderColor.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformDropTextFieldBorderColor.name.isNotBlank())
        assertTrue(DeepTransformDropTextFieldBorderColor.description.isNotBlank())
        val empty = DeepTransformDropTextFieldBorderColor.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformDropTopBarLogoAppliesToSample() {
        val result = DeepTransformDropTopBarLogo.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformDropTopBarLogo.name.isNotBlank())
        assertTrue(DeepTransformDropTopBarLogo.description.isNotBlank())
        val empty = DeepTransformDropTopBarLogo.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformDropDialogIconAppliesToSample() {
        val result = DeepTransformDropDialogIcon.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformDropDialogIcon.name.isNotBlank())
        assertTrue(DeepTransformDropDialogIcon.description.isNotBlank())
        val empty = DeepTransformDropDialogIcon.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformClampTextFontSizeAppliesToSample() {
        val result = DeepTransformClampTextFontSize.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformClampTextFontSize.name.isNotBlank())
        assertTrue(DeepTransformClampTextFontSize.description.isNotBlank())
        val empty = DeepTransformClampTextFontSize.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformClampButtonHeightAppliesToSample() {
        val result = DeepTransformClampButtonHeight.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformClampButtonHeight.name.isNotBlank())
        assertTrue(DeepTransformClampButtonHeight.description.isNotBlank())
        val empty = DeepTransformClampButtonHeight.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformClampSliderStepsAppliesToSample() {
        val result = DeepTransformClampSliderSteps.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformClampSliderSteps.name.isNotBlank())
        assertTrue(DeepTransformClampSliderSteps.description.isNotBlank())
        val empty = DeepTransformClampSliderSteps.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformClampGridColumnsAppliesToSample() {
        val result = DeepTransformClampGridColumns.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformClampGridColumns.name.isNotBlank())
        assertTrue(DeepTransformClampGridColumns.description.isNotBlank())
        val empty = DeepTransformClampGridColumns.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformClampProgressValueAppliesToSample() {
        val result = DeepTransformClampProgressValue.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformClampProgressValue.name.isNotBlank())
        assertTrue(DeepTransformClampProgressValue.description.isNotBlank())
        val empty = DeepTransformClampProgressValue.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformClampColumnPaddingAppliesToSample() {
        val result = DeepTransformClampColumnPadding.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformClampColumnPadding.name.isNotBlank())
        assertTrue(DeepTransformClampColumnPadding.description.isNotBlank())
        val empty = DeepTransformClampColumnPadding.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformClampRowGapAppliesToSample() {
        val result = DeepTransformClampRowGap.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformClampRowGap.name.isNotBlank())
        assertTrue(DeepTransformClampRowGap.description.isNotBlank())
        val empty = DeepTransformClampRowGap.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformClampCardElevationAppliesToSample() {
        val result = DeepTransformClampCardElevation.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformClampCardElevation.name.isNotBlank())
        assertTrue(DeepTransformClampCardElevation.description.isNotBlank())
        val empty = DeepTransformClampCardElevation.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformScaleSpacingToDpAppliesToSample() {
        val result = DeepTransformScaleSpacingToDp.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformScaleSpacingToDp.name.isNotBlank())
        assertTrue(DeepTransformScaleSpacingToDp.description.isNotBlank())
        val empty = DeepTransformScaleSpacingToDp.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformTrimAllTextAppliesToSample() {
        val result = DeepTransformTrimAllText.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformTrimAllText.name.isNotBlank())
        assertTrue(DeepTransformTrimAllText.description.isNotBlank())
        val empty = DeepTransformTrimAllText.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformCollapseTextWhitespaceAppliesToSample() {
        val result = DeepTransformCollapseTextWhitespace.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformCollapseTextWhitespace.name.isNotBlank())
        assertTrue(DeepTransformCollapseTextWhitespace.description.isNotBlank())
        val empty = DeepTransformCollapseTextWhitespace.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformSlugifyNodeIdsAppliesToSample() {
        val result = DeepTransformSlugifyNodeIds.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformSlugifyNodeIds.name.isNotBlank())
        assertTrue(DeepTransformSlugifyNodeIds.description.isNotBlank())
        val empty = DeepTransformSlugifyNodeIds.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformDeduplicatePropsAppliesToSample() {
        val result = DeepTransformDeduplicateProps.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformDeduplicateProps.name.isNotBlank())
        assertTrue(DeepTransformDeduplicateProps.description.isNotBlank())
        val empty = DeepTransformDeduplicateProps.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformSortPropsAppliesToSample() {
        val result = DeepTransformSortProps.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformSortProps.name.isNotBlank())
        assertTrue(DeepTransformSortProps.description.isNotBlank())
        val empty = DeepTransformSortProps.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformDropNullPropsAppliesToSample() {
        val result = DeepTransformDropNullProps.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformDropNullProps.name.isNotBlank())
        assertTrue(DeepTransformDropNullProps.description.isNotBlank())
        val empty = DeepTransformDropNullProps.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformFixTransparentColorsAppliesToSample() {
        val result = DeepTransformFixTransparentColors.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformFixTransparentColors.name.isNotBlank())
        assertTrue(DeepTransformFixTransparentColors.description.isNotBlank())
        val empty = DeepTransformFixTransparentColors.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformNormalizeRoutesAppliesToSample() {
        val result = DeepTransformNormalizeRoutes.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformNormalizeRoutes.name.isNotBlank())
        assertTrue(DeepTransformNormalizeRoutes.description.isNotBlank())
        val empty = DeepTransformNormalizeRoutes.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameTokenPrefixAppliesToSample() {
        val result = DeepTransformRenameTokenPrefix.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameTokenPrefix.name.isNotBlank())
        assertTrue(DeepTransformRenameTokenPrefix.description.isNotBlank())
        val empty = DeepTransformRenameTokenPrefix.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformUpdateTokenRefsAppliesToSample() {
        val result = DeepTransformUpdateTokenRefs.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformUpdateTokenRefs.name.isNotBlank())
        assertTrue(DeepTransformUpdateTokenRefs.description.isNotBlank())
        val empty = DeepTransformUpdateTokenRefs.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameBindingRootAppliesToSample() {
        val result = DeepTransformRenameBindingRoot.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameBindingRoot.name.isNotBlank())
        assertTrue(DeepTransformRenameBindingRoot.description.isNotBlank())
        val empty = DeepTransformRenameBindingRoot.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformWrapScreenRootsAppliesToSample() {
        val result = DeepTransformWrapScreenRoots.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformWrapScreenRoots.name.isNotBlank())
        assertTrue(DeepTransformWrapScreenRoots.description.isNotBlank())
        val empty = DeepTransformWrapScreenRoots.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformUnwrapSingleChildBoxesAppliesToSample() {
        val result = DeepTransformUnwrapSingleChildBoxes.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformUnwrapSingleChildBoxes.name.isNotBlank())
        assertTrue(DeepTransformUnwrapSingleChildBoxes.description.isNotBlank())
        val empty = DeepTransformUnwrapSingleChildBoxes.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformEnsureButtonHeightAppliesToSample() {
        val result = DeepTransformEnsureButtonHeight.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformEnsureButtonHeight.name.isNotBlank())
        assertTrue(DeepTransformEnsureButtonHeight.description.isNotBlank())
        val empty = DeepTransformEnsureButtonHeight.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformEnsureContentDescriptionsAppliesToSample() {
        val result = DeepTransformEnsureContentDescriptions.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformEnsureContentDescriptions.name.isNotBlank())
        assertTrue(DeepTransformEnsureContentDescriptions.description.isNotBlank())
        val empty = DeepTransformEnsureContentDescriptions.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformCapitalizeButtonLabelsAppliesToSample() {
        val result = DeepTransformCapitalizeButtonLabels.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformCapitalizeButtonLabels.name.isNotBlank())
        assertTrue(DeepTransformCapitalizeButtonLabels.description.isNotBlank())
        val empty = DeepTransformCapitalizeButtonLabels.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRemapAlignmentValuesAppliesToSample() {
        val result = DeepTransformRemapAlignmentValues.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRemapAlignmentValues.name.isNotBlank())
        assertTrue(DeepTransformRemapAlignmentValues.description.isNotBlank())
        val empty = DeepTransformRemapAlignmentValues.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRemapArrangementValuesAppliesToSample() {
        val result = DeepTransformRemapArrangementValues.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRemapArrangementValues.name.isNotBlank())
        assertTrue(DeepTransformRemapArrangementValues.description.isNotBlank())
        val empty = DeepTransformRemapArrangementValues.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformSplitPaddingShorthandAppliesToSample() {
        val result = DeepTransformSplitPaddingShorthand.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformSplitPaddingShorthand.name.isNotBlank())
        assertTrue(DeepTransformSplitPaddingShorthand.description.isNotBlank())
        val empty = DeepTransformSplitPaddingShorthand.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformConvertPercentWidthsAppliesToSample() {
        val result = DeepTransformConvertPercentWidths.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformConvertPercentWidths.name.isNotBlank())
        assertTrue(DeepTransformConvertPercentWidths.description.isNotBlank())
        val empty = DeepTransformConvertPercentWidths.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformRenameComponentParamsAppliesToSample() {
        val result = DeepTransformRenameComponentParams.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformRenameComponentParams.name.isNotBlank())
        assertTrue(DeepTransformRenameComponentParams.description.isNotBlank())
        val empty = DeepTransformRenameComponentParams.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformDeduplicateScreensAppliesToSample() {
        val result = DeepTransformDeduplicateScreens.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformDeduplicateScreens.name.isNotBlank())
        assertTrue(DeepTransformDeduplicateScreens.description.isNotBlank())
        val empty = DeepTransformDeduplicateScreens.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformDropEmptySpacersAppliesToSample() {
        val result = DeepTransformDropEmptySpacers.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformDropEmptySpacers.name.isNotBlank())
        assertTrue(DeepTransformDropEmptySpacers.description.isNotBlank())
        val empty = DeepTransformDropEmptySpacers.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformMergeAdjacentDividersAppliesToSample() {
        val result = DeepTransformMergeAdjacentDividers.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformMergeAdjacentDividers.name.isNotBlank())
        assertTrue(DeepTransformMergeAdjacentDividers.description.isNotBlank())
        val empty = DeepTransformMergeAdjacentDividers.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformInferListItemTitlesAppliesToSample() {
        val result = DeepTransformInferListItemTitles.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformInferListItemTitles.name.isNotBlank())
        assertTrue(DeepTransformInferListItemTitles.description.isNotBlank())
        val empty = DeepTransformInferListItemTitles.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun deepTransformResourceKindLowercaseAppliesToSample() {
        val result = DeepTransformResourceKindLowercase.apply(DeepFixtures.sampleDocument())
        assertEquals(1, result.screens.size)
        assertTrue(DeepTransformResourceKindLowercase.name.isNotBlank())
        assertTrue(DeepTransformResourceKindLowercase.description.isNotBlank())
        val empty = DeepTransformResourceKindLowercase.apply(MtDocument(MtId("e"), "Empty"))
        assertTrue(empty.screens.isEmpty())
    }

    @Test
    fun chainMigratesLegacyDocumentToLatest() {
        val legacy =
            DeepFixtures.document(
                DeepFixtures.node(
                    "root",
                    "VStack",
                    children =
                        listOf(
                            DeepFixtures.node("t", "Label", "content" to DeepFixtures.text(" Hi ")),
                            DeepFixtures.node("b", "Button", "title" to DeepFixtures.text("GO")),
                        ),
                ),
            )
        val outcome = DeepMigrations.migrate(legacy)
        assertEquals(DeepMigrations.LATEST_VERSION, outcome.document.schemaVersion)
        assertTrue(outcome.migrated)
        val kinds = DeepTree.documentContexts(outcome.document).map { it.node.kind }
        assertFalse("VStack" in kinds)
        assertFalse("Label" in kinds)
    }

    @Test
    fun migrateRejectsBackwardsAndUnknown() {
        val doc = DeepFixtures.sampleDocument().copy(schemaVersion = 5)
        assertFailsWith<IllegalArgumentException> { DeepMigrations.migrate(doc, 2) }
        assertFailsWith<IllegalArgumentException> { DeepMigrations.migrate(doc, 999) }
    }

    @Test
    fun dryRunListsChangingTransforms() {
        val legacy = DeepFixtures.document(DeepFixtures.node("r", "VStack"))
        assertTrue(DeepMigrations.dryRun(legacy).isNotEmpty())
        assertTrue(DeepMigrations.pendingSteps(legacy).isNotEmpty())
        assertFalse(DeepMigrations.isCurrent(legacy))
    }
}
