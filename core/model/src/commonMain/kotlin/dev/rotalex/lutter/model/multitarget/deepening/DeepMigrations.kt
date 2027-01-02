package dev.rotalex.lutter.model.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * One document transform used by schema migrations.
 */
public interface DeepTransform {
    public val name: String
    public val description: String

    /**
     * Applies the transform, returning a new document.
     */
    public fun apply(document: MtDocument): MtDocument
}

/**
 * Helpers shared by migration transforms.
 */
public object DeepTransformSupport {
    /**
     * Maps every node in the document.
     */
    public fun mapNodes(
        document: MtDocument,
        transform: (MtNode) -> MtNode,
    ): MtDocument = DeepTree.mapDocument(document, transform)

    /**
     * Renames a kind everywhere.
     */
    public fun renameKind(
        document: MtDocument,
        from: String,
        to: String,
    ): MtDocument = mapNodes(document) { if (it.kind == from) it.copy(kind = to) else it }

    /**
     * Renames a property on nodes of one kind, or all kinds when kind is null.
     */
    public fun renameProp(
        document: MtDocument,
        kind: String?,
        from: String,
        to: String,
    ): MtDocument =
        mapNodes(document) { node ->
            if ((kind == null || node.kind == kind) && node.hasProp(from) && !node.hasProp(to)) {
                node.copy(props = node.props.map { if (it.name == from) it.copy(name = to) else it })
            } else {
                node
            }
        }

    /**
     * Drops a property everywhere or on one kind.
     */
    public fun dropProp(
        document: MtDocument,
        kind: String?,
        prop: String,
    ): MtDocument =
        mapNodes(document) { node ->
            if (kind == null || node.kind == kind) node.withoutProp(prop) else node
        }

    /**
     * Sets a default property when missing.
     */
    public fun setDefault(
        document: MtDocument,
        kind: String,
        prop: String,
        value: MtValue,
    ): MtDocument =
        mapNodes(document) { node ->
            if (node.kind == kind && !node.hasProp(prop)) node.withProp(prop, value) else node
        }

    /**
     * Scales a numeric property by a factor.
     */
    public fun scaleProp(
        document: MtDocument,
        kind: String?,
        prop: String,
        factor: Double,
    ): MtDocument =
        mapNodes(document) { node ->
            val value = DeepCheck.number(node, prop)
            if ((kind == null || node.kind == kind) && value != null) {
                node.withProp(prop, MtValue.Number(value * factor))
            } else {
                node
            }
        }

    /**
     * Clamps a numeric property into a range.
     */
    public fun clampProp(
        document: MtDocument,
        kind: String?,
        prop: String,
        min: Double,
        max: Double,
    ): MtDocument =
        mapNodes(document) { node ->
            val value = DeepCheck.number(node, prop)
            if ((kind == null || node.kind == kind) && value != null) {
                node.withProp(prop, MtValue.Number(value.coerceIn(min, max)))
            } else {
                node
            }
        }

    /**
     * Remaps text values of a property through a table.
     */
    public fun remapText(
        document: MtDocument,
        kind: String?,
        prop: String,
        table: Map<String, String>,
    ): MtDocument =
        mapNodes(document) { node ->
            val value = DeepCheck.text(node, prop)
            if ((kind == null || node.kind == kind) && value != null && value in table) {
                node.withProp(prop, MtValue.Text(table.getValue(value)))
            } else {
                node
            }
        }

    /**
     * Transforms text property values.
     */
    public fun mapText(
        document: MtDocument,
        kind: String?,
        prop: String,
        transform: (String) -> String,
    ): MtDocument =
        mapNodes(document) { node ->
            val value = DeepCheck.text(node, prop)
            if ((kind == null || node.kind == kind) && value != null) {
                node.withProp(prop, MtValue.Text(transform(value)))
            } else {
                node
            }
        }
}

/**
 * One schema migration step between consecutive versions.
 */
public data class DeepMigrationStep(
    val fromVersion: Int,
    val toVersion: Int,
    val transforms: List<DeepTransform>,
    val notes: String = "",
) {
    /**
     * Applies every transform and stamps the new schema version.
     */
    public fun apply(document: MtDocument): MtDocument {
        var current = document
        for (transform in transforms) current = transform.apply(current)
        return current.copy(schemaVersion = toVersion)
    }
}

/**
 * Outcome of running a migration chain.
 */
public data class DeepMigrationOutcome(
    val document: MtDocument,
    val appliedSteps: List<DeepMigrationStep>,
    val warnings: List<String> = emptyList(),
) {
    /**
     * True when at least one step ran.
     */
    val migrated: Boolean get() = appliedSteps.isNotEmpty()
}

/**
 * Legacy kind VStack becomes Column.
 */
public object DeepTransformRenameVStackKind : DeepTransform {
    override val name: String = "RenameVStackKind"
    override val description: String = "Legacy kind VStack becomes Column"

    override fun apply(document: MtDocument): MtDocument = DeepTransformSupport.renameKind(document, "VStack", "Column")
}

/**
 * Legacy kind HStack becomes Row.
 */
public object DeepTransformRenameHStackKind : DeepTransform {
    override val name: String = "RenameHStackKind"
    override val description: String = "Legacy kind HStack becomes Row"

    override fun apply(document: MtDocument): MtDocument = DeepTransformSupport.renameKind(document, "HStack", "Row")
}

/**
 * Legacy kind ZStack becomes Box.
 */
public object DeepTransformRenameZStackKind : DeepTransform {
    override val name: String = "RenameZStackKind"
    override val description: String = "Legacy kind ZStack becomes Box"

    override fun apply(document: MtDocument): MtDocument = DeepTransformSupport.renameKind(document, "ZStack", "Box")
}

/**
 * Legacy kind Label becomes Text.
 */
public object DeepTransformRenameLabelKind : DeepTransform {
    override val name: String = "RenameLabelKind"
    override val description: String = "Legacy kind Label becomes Text"

    override fun apply(document: MtDocument): MtDocument = DeepTransformSupport.renameKind(document, "Label", "Text")
}

/**
 * Legacy kind Input becomes TextField.
 */
public object DeepTransformRenameInputKind : DeepTransform {
    override val name: String = "RenameInputKind"
    override val description: String = "Legacy kind Input becomes TextField"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.renameKind(document, "Input", "TextField")
}

/**
 * Legacy kind Toggle becomes Switch.
 */
public object DeepTransformRenameToggleKind : DeepTransform {
    override val name: String = "RenameToggleKind"
    override val description: String = "Legacy kind Toggle becomes Switch"

    override fun apply(document: MtDocument): MtDocument = DeepTransformSupport.renameKind(document, "Toggle", "Switch")
}

/**
 * Legacy kind Separator becomes Divider.
 */
public object DeepTransformRenameSeparatorKind : DeepTransform {
    override val name: String = "RenameSeparatorKind"
    override val description: String = "Legacy kind Separator becomes Divider"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.renameKind(document, "Separator", "Divider")
}

/**
 * Legacy kind LoadingIndicator becomes Progress.
 */
public object DeepTransformRenameLoadingIndicatorKind : DeepTransform {
    override val name: String = "RenameLoadingIndicatorKind"
    override val description: String = "Legacy kind LoadingIndicator becomes Progress"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.renameKind(document, "LoadingIndicator", "Progress")
}

/**
 * Legacy kind FloatingButton becomes Fab.
 */
public object DeepTransformRenameFloatingButtonKind : DeepTransform {
    override val name: String = "RenameFloatingButtonKind"
    override val description: String = "Legacy kind FloatingButton becomes Fab"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.renameKind(document, "FloatingButton", "Fab")
}

/**
 * Legacy kind Modal becomes Dialog.
 */
public object DeepTransformRenameModalKind : DeepTransform {
    override val name: String = "RenameModalKind"
    override val description: String = "Legacy kind Modal becomes Dialog"

    override fun apply(document: MtDocument): MtDocument = DeepTransformSupport.renameKind(document, "Modal", "Dialog")
}

/**
 * Text.content becomes Text.text.
 */
public object DeepTransformRenameTextContentProp : DeepTransform {
    override val name: String = "RenameTextContentProp"
    override val description: String = "Text.content becomes Text.text"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.renameProp(document, "Text", "content", "text")
}

/**
 * Button.title becomes Button.label.
 */
public object DeepTransformRenameButtonTitleProp : DeepTransform {
    override val name: String = "RenameButtonTitleProp"
    override val description: String = "Button.title becomes Button.label"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.renameProp(document, "Button", "title", "label")
}

/**
 * Image.url becomes Image.src.
 */
public object DeepTransformRenameImageUrlProp : DeepTransform {
    override val name: String = "RenameImageUrlProp"
    override val description: String = "Image.url becomes Image.src"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.renameProp(document, "Image", "url", "src")
}

/**
 * Icon.name becomes Icon.icon.
 */
public object DeepTransformRenameIconNameProp : DeepTransform {
    override val name: String = "RenameIconNameProp"
    override val description: String = "Icon.name becomes Icon.icon"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.renameProp(document, "Icon", "name", "icon")
}

/**
 * TextField.hint becomes TextField.placeholder.
 */
public object DeepTransformRenameTextFieldHintProp : DeepTransform {
    override val name: String = "RenameTextFieldHintProp"
    override val description: String = "TextField.hint becomes TextField.placeholder"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.renameProp(document, "TextField", "hint", "placeholder")
}

/**
 * Slider.current becomes Slider.value.
 */
public object DeepTransformRenameSliderCurrentProp : DeepTransform {
    override val name: String = "RenameSliderCurrentProp"
    override val description: String = "Slider.current becomes Slider.value"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.renameProp(document, "Slider", "current", "value")
}

/**
 * Switch.on becomes Switch.checked.
 */
public object DeepTransformRenameSwitchOnProp : DeepTransform {
    override val name: String = "RenameSwitchOnProp"
    override val description: String = "Switch.on becomes Switch.checked"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.renameProp(document, "Switch", "on", "checked")
}

/**
 * Checkbox.on becomes Checkbox.checked.
 */
public object DeepTransformRenameCheckboxOnProp : DeepTransform {
    override val name: String = "RenameCheckboxOnProp"
    override val description: String = "Checkbox.on becomes Checkbox.checked"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.renameProp(document, "Checkbox", "on", "checked")
}

/**
 * Grid.cols becomes Grid.columns.
 */
public object DeepTransformRenameGridColsProp : DeepTransform {
    override val name: String = "RenameGridColsProp"
    override val description: String = "Grid.cols becomes Grid.columns"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.renameProp(document, "Grid", "cols", "columns")
}

/**
 * List.spacing becomes List.gap.
 */
public object DeepTransformRenameListSpacingProp : DeepTransform {
    override val name: String = "RenameListSpacingProp"
    override val description: String = "List.spacing becomes List.gap"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.renameProp(document, "List", "spacing", "gap")
}

/**
 * Column.spacing becomes Column.gap.
 */
public object DeepTransformRenameColumnSpacingProp : DeepTransform {
    override val name: String = "RenameColumnSpacingProp"
    override val description: String = "Column.spacing becomes Column.gap"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.renameProp(document, "Column", "spacing", "gap")
}

/**
 * Row.spacing becomes Row.gap.
 */
public object DeepTransformRenameRowSpacingProp : DeepTransform {
    override val name: String = "RenameRowSpacingProp"
    override val description: String = "Row.spacing becomes Row.gap"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.renameProp(document, "Row", "spacing", "gap")
}

/**
 * Card.radius becomes Card.cornerRadius.
 */
public object DeepTransformRenameCardRadiusProp : DeepTransform {
    override val name: String = "RenameCardRadiusProp"
    override val description: String = "Card.radius becomes Card.cornerRadius"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.renameProp(document, "Card", "radius", "cornerRadius")
}

/**
 * Text.size becomes Text.fontSize.
 */
public object DeepTransformRenameTextSizeProp : DeepTransform {
    override val name: String = "RenameTextSizeProp"
    override val description: String = "Text.size becomes Text.fontSize"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.renameProp(document, "Text", "size", "fontSize")
}

/**
 * Progress.fraction becomes Progress.value.
 */
public object DeepTransformRenameProgressFractionProp : DeepTransform {
    override val name: String = "RenameProgressFractionProp"
    override val description: String = "Progress.fraction becomes Progress.value"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.renameProp(document, "Progress", "fraction", "value")
}

/**
 * Button gains default variant.
 */
public object DeepTransformDefaultButtonVariant : DeepTransform {
    override val name: String = "DefaultButtonVariant"
    override val description: String = "Button gains default variant"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.setDefault(document, "Button", "variant", MtValue.Text("filled"))
}

/**
 * Text gains default overflow.
 */
public object DeepTransformDefaultTextOverflow : DeepTransform {
    override val name: String = "DefaultTextOverflow"
    override val description: String = "Text gains default overflow"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.setDefault(document, "Text", "overflow", MtValue.Text("ellipsis"))
}

/**
 * Image gains default contentScale.
 */
public object DeepTransformDefaultImageContentScale : DeepTransform {
    override val name: String = "DefaultImageContentScale"
    override val description: String = "Image gains default contentScale"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.setDefault(document, "Image", "contentScale", MtValue.Text("crop"))
}

/**
 * List gains default orientation.
 */
public object DeepTransformDefaultListOrientation : DeepTransform {
    override val name: String = "DefaultListOrientation"
    override val description: String = "List gains default orientation"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.setDefault(document, "List", "orientation", MtValue.Text("vertical"))
}

/**
 * Scroll gains default orientation.
 */
public object DeepTransformDefaultScrollOrientation : DeepTransform {
    override val name: String = "DefaultScrollOrientation"
    override val description: String = "Scroll gains default orientation"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.setDefault(document, "Scroll", "orientation", MtValue.Text("vertical"))
}

/**
 * Divider gains default orientation.
 */
public object DeepTransformDefaultDividerOrientation : DeepTransform {
    override val name: String = "DefaultDividerOrientation"
    override val description: String = "Divider gains default orientation"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.setDefault(document, "Divider", "orientation", MtValue.Text("horizontal"))
}

/**
 * Chip gains default variant.
 */
public object DeepTransformDefaultChipVariant : DeepTransform {
    override val name: String = "DefaultChipVariant"
    override val description: String = "Chip gains default variant"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.setDefault(document, "Chip", "variant", MtValue.Text("assist"))
}

/**
 * Progress gains default variant.
 */
public object DeepTransformDefaultProgressVariant : DeepTransform {
    override val name: String = "DefaultProgressVariant"
    override val description: String = "Progress gains default variant"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.setDefault(document, "Progress", "variant", MtValue.Text("linear"))
}

/**
 * TextField gains default keyboardType.
 */
public object DeepTransformDefaultTextFieldKeyboardType : DeepTransform {
    override val name: String = "DefaultTextFieldKeyboardType"
    override val description: String = "TextField gains default keyboardType"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.setDefault(document, "TextField", "keyboardType", MtValue.Text("text"))
}

/**
 * Fab gains default sizeVariant.
 */
public object DeepTransformDefaultFabSizeVariant : DeepTransform {
    override val name: String = "DefaultFabSizeVariant"
    override val description: String = "Fab gains default sizeVariant"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.setDefault(document, "Fab", "sizeVariant", MtValue.Text("medium"))
}

/**
 * Deprecated Text.fontFamily is removed.
 */
public object DeepTransformDropTextFontFamily : DeepTransform {
    override val name: String = "DropTextFontFamily"
    override val description: String = "Deprecated Text.fontFamily is removed"

    override fun apply(document: MtDocument): MtDocument = DeepTransformSupport.dropProp(document, "Text", "fontFamily")
}

/**
 * Deprecated Button.rippleColor is removed.
 */
public object DeepTransformDropButtonRippleColor : DeepTransform {
    override val name: String = "DropButtonRippleColor"
    override val description: String = "Deprecated Button.rippleColor is removed"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.dropProp(document, "Button", "rippleColor")
}

/**
 * Deprecated Image.tint is removed.
 */
public object DeepTransformDropImageTint : DeepTransform {
    override val name: String = "DropImageTint"
    override val description: String = "Deprecated Image.tint is removed"

    override fun apply(document: MtDocument): MtDocument = DeepTransformSupport.dropProp(document, "Image", "tint")
}

/**
 * Deprecated Column.backgroundImage is removed.
 */
public object DeepTransformDropColumnBackgroundImage : DeepTransform {
    override val name: String = "DropColumnBackgroundImage"
    override val description: String = "Deprecated Column.backgroundImage is removed"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.dropProp(document, "Column", "backgroundImage")
}

/**
 * Deprecated Card.shadowColor is removed.
 */
public object DeepTransformDropCardShadowColor : DeepTransform {
    override val name: String = "DropCardShadowColor"
    override val description: String = "Deprecated Card.shadowColor is removed"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.dropProp(document, "Card", "shadowColor")
}

/**
 * Deprecated TextField.borderColor is removed.
 */
public object DeepTransformDropTextFieldBorderColor : DeepTransform {
    override val name: String = "DropTextFieldBorderColor"
    override val description: String = "Deprecated TextField.borderColor is removed"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.dropProp(document, "TextField", "borderColor")
}

/**
 * Deprecated TopBar.logo is removed.
 */
public object DeepTransformDropTopBarLogo : DeepTransform {
    override val name: String = "DropTopBarLogo"
    override val description: String = "Deprecated TopBar.logo is removed"

    override fun apply(document: MtDocument): MtDocument = DeepTransformSupport.dropProp(document, "TopBar", "logo")
}

/**
 * Deprecated Dialog.icon is removed.
 */
public object DeepTransformDropDialogIcon : DeepTransform {
    override val name: String = "DropDialogIcon"
    override val description: String = "Deprecated Dialog.icon is removed"

    override fun apply(document: MtDocument): MtDocument = DeepTransformSupport.dropProp(document, "Dialog", "icon")
}

/**
 * Text.fontSize clamped to [8, 96].
 */
public object DeepTransformClampTextFontSize : DeepTransform {
    override val name: String = "ClampTextFontSize"
    override val description: String = "Text.fontSize clamped to [8, 96]"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.clampProp(document, "Text", "fontSize", 8.0, 96.0)
}

/**
 * Button.height clamped to [32, 96].
 */
public object DeepTransformClampButtonHeight : DeepTransform {
    override val name: String = "ClampButtonHeight"
    override val description: String = "Button.height clamped to [32, 96]"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.clampProp(document, "Button", "height", 32.0, 96.0)
}

/**
 * Slider.steps clamped to [0, 1000].
 */
public object DeepTransformClampSliderSteps : DeepTransform {
    override val name: String = "ClampSliderSteps"
    override val description: String = "Slider.steps clamped to [0, 1000]"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.clampProp(document, "Slider", "steps", 0.0, 1000.0)
}

/**
 * Grid.columns clamped to [1, 12].
 */
public object DeepTransformClampGridColumns : DeepTransform {
    override val name: String = "ClampGridColumns"
    override val description: String = "Grid.columns clamped to [1, 12]"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.clampProp(document, "Grid", "columns", 1.0, 12.0)
}

/**
 * Progress.value clamped to [0, 1].
 */
public object DeepTransformClampProgressValue : DeepTransform {
    override val name: String = "ClampProgressValue"
    override val description: String = "Progress.value clamped to [0, 1]"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.clampProp(document, "Progress", "value", 0.0, 1.0)
}

/**
 * Column.padding clamped to [0, 96].
 */
public object DeepTransformClampColumnPadding : DeepTransform {
    override val name: String = "ClampColumnPadding"
    override val description: String = "Column.padding clamped to [0, 96]"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.clampProp(document, "Column", "padding", 0.0, 96.0)
}

/**
 * Row.gap clamped to [0, 64].
 */
public object DeepTransformClampRowGap : DeepTransform {
    override val name: String = "ClampRowGap"
    override val description: String = "Row.gap clamped to [0, 64]"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.clampProp(document, "Row", "gap", 0.0, 64.0)
}

/**
 * Card.elevation clamped to [0, 24].
 */
public object DeepTransformClampCardElevation : DeepTransform {
    override val name: String = "ClampCardElevation"
    override val description: String = "Card.elevation clamped to [0, 24]"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.clampProp(document, "Card", "elevation", 0.0, 24.0)
}

/**
 * Legacy pixel spacing converts to dp at 0.5 factor.
 */
public object DeepTransformScaleSpacingToDp : DeepTransform {
    override val name: String = "ScaleSpacingToDp"
    override val description: String = "Legacy pixel spacing converts to dp at 0.5 factor"

    override fun apply(document: MtDocument): MtDocument {
        var current = document
        for (prop in listOf("padding", "margin", "gap")) {
            current = DeepTransformSupport.scaleProp(current, null, prop, 0.5)
        }
        return current
    }
}

/**
 * Trims surrounding whitespace from text and label props.
 */
public object DeepTransformTrimAllText : DeepTransform {
    override val name: String = "TrimAllText"
    override val description: String = "Trims surrounding whitespace from text and label props"

    override fun apply(document: MtDocument): MtDocument {
        var current = DeepTransformSupport.mapText(document, null, "text") { it.trim() }
        current = DeepTransformSupport.mapText(current, null, "label") { it.trim() }
        return current
    }
}

/**
 * Collapses repeated whitespace in text props.
 */
public object DeepTransformCollapseTextWhitespace : DeepTransform {
    override val name: String = "CollapseTextWhitespace"
    override val description: String = "Collapses repeated whitespace in text props"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.mapText(document, null, "text") {
            it.replace(Regex("\\s+"), " ")
        }
}

/**
 * Node ids become kebab-case slugs.
 */
public object DeepTransformSlugifyNodeIds : DeepTransform {
    override val name: String = "SlugifyNodeIds"
    override val description: String = "Node ids become kebab-case slugs"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.mapNodes(document) { node ->
            val slug = MtId.slug(node.id.value, node.id.value).value
            if (slug == node.id.value) node else node.copy(id = MtId(slug))
        }
}

/**
 * Keeps the last assignment of duplicated props.
 */
public object DeepTransformDeduplicateProps : DeepTransform {
    override val name: String = "DeduplicateProps"
    override val description: String = "Keeps the last assignment of duplicated props"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.mapNodes(document) { node ->
            val deduped =
                node.props
                    .reversed()
                    .distinctBy { it.name }
                    .reversed()
            if (deduped.size == node.props.size) node else node.copy(props = deduped)
        }
}

/**
 * Sorts props alphabetically for stable diffs.
 */
public object DeepTransformSortProps : DeepTransform {
    override val name: String = "SortProps"
    override val description: String = "Sorts props alphabetically for stable diffs"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.mapNodes(document) {
            it.copy(props = it.props.sortedBy { prop -> prop.name })
        }
}

/**
 * Removes explicitly null props.
 */
public object DeepTransformDropNullProps : DeepTransform {
    override val name: String = "DropNullProps"
    override val description: String = "Removes explicitly null props"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.mapNodes(document) { node ->
            node.copy(props = node.props.filter { it.value != MtValue.Null })
        }
}

/**
 * Colors with zero alpha but non-zero rgb become opaque.
 */
public object DeepTransformFixTransparentColors : DeepTransform {
    override val name: String = "FixTransparentColors"
    override val description: String = "Colors with zero alpha but non-zero rgb become opaque"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.mapNodes(document) { node ->
            node.copy(
                props =
                    node.props.map { prop ->
                        val color = prop.value as? MtValue.Color
                        if (color != null && (color.argb ushr 24) == 0L && (color.argb and 0xFFFFFF) != 0L) {
                            prop.copy(value = MtValue.Color(color.argb or 0xFF000000L))
                        } else {
                            prop
                        }
                    },
            )
        }
}

/**
 * Screen routes gain a leading slash and lose trailing slashes.
 */
public object DeepTransformNormalizeRoutes : DeepTransform {
    override val name: String = "NormalizeRoutes"
    override val description: String = "Screen routes gain a leading slash and lose trailing slashes"

    override fun apply(document: MtDocument): MtDocument =
        document.copy(
            screens =
                document.screens.map { screen ->
                    if (screen.route.isEmpty()) {
                        screen
                    } else {
                        screen.copy(route = "/" + screen.route.trim('/'))
                    }
                },
        )
}

/**
 * Theme tokens move from the legacy palette prefix to color.
 */
public object DeepTransformRenameTokenPrefix : DeepTransform {
    override val name: String = "RenameTokenPrefix"
    override val description: String = "Theme tokens move from the legacy palette prefix to color"

    override fun apply(document: MtDocument): MtDocument {
        val tokens =
            document.theme.tokens.entries.associate { (name, value) ->
                (if (name.startsWith("palette.")) "color." + name.removePrefix("palette.") else name) to value
            }
        return document.copy(theme = document.theme.copy(tokens = tokens))
    }
}

/**
 * Token references follow the palette to color rename.
 */
public object DeepTransformUpdateTokenRefs : DeepTransform {
    override val name: String = "UpdateTokenRefs"
    override val description: String = "Token references follow the palette to color rename"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.mapNodes(document) { node ->
            node.copy(
                props =
                    node.props.map { prop ->
                        val ref = prop.value as? MtValue.TokenRef
                        if (ref != null && ref.name.startsWith("palette.")) {
                            prop.copy(value = MtValue.TokenRef("color." + ref.name.removePrefix("palette.")))
                        } else {
                            prop
                        }
                    },
            )
        }
}

/**
 * Bindings move from the legacy state root to app.
 */
public object DeepTransformRenameBindingRoot : DeepTransform {
    override val name: String = "RenameBindingRoot"
    override val description: String = "Bindings move from the legacy state root to app"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.mapNodes(document) { node ->
            node.copy(
                props =
                    node.props.map { prop ->
                        val binding = prop.value as? MtValue.Binding
                        if (binding != null && binding.path.startsWith("state.")) {
                            prop.copy(value = MtValue.Binding("app." + binding.path.removePrefix("state.")))
                        } else {
                            prop
                        }
                    },
            )
        }
}

/**
 * Screen roots that are not Scaffold get wrapped in one.
 */
public object DeepTransformWrapScreenRoots : DeepTransform {
    override val name: String = "WrapScreenRoots"
    override val description: String = "Screen roots that are not Scaffold get wrapped in one"

    override fun apply(document: MtDocument): MtDocument =
        document.copy(
            screens =
                document.screens.map { screen ->
                    if (screen.root.kind == "Scaffold") {
                        screen
                    } else {
                        screen.copy(
                            root =
                                MtNode(
                                    MtId(screen.id.value + "-scaffold"),
                                    "Scaffold",
                                    children = listOf(screen.root.copy(slot = "content")),
                                ),
                        )
                    }
                },
        )
}

/**
 * Box nodes wrapping a single unstyled child are removed.
 */
public object DeepTransformUnwrapSingleChildBoxes : DeepTransform {
    override val name: String = "UnwrapSingleChildBoxes"
    override val description: String = "Box nodes wrapping a single unstyled child are removed"

    override fun apply(document: MtDocument): MtDocument =
        DeepTree.mapDocument(document) { node ->
            node.copy(
                children =
                    node.children.flatMap { child ->
                        if (child.kind == "Box" && child.props.isEmpty() && child.children.size == 1) {
                            child.children
                        } else {
                            listOf(child)
                        }
                    },
            )
        }
}

/**
 * Buttons without an explicit height gain 48dp.
 */
public object DeepTransformEnsureButtonHeight : DeepTransform {
    override val name: String = "EnsureButtonHeight"
    override val description: String = "Buttons without an explicit height gain 48dp"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.setDefault(document, "Button", "height", MtValue.Number(48.0))
}

/**
 * Icons without a description inherit their icon name.
 */
public object DeepTransformEnsureContentDescriptions : DeepTransform {
    override val name: String = "EnsureContentDescriptions"
    override val description: String = "Icons without a description inherit their icon name"

    override fun apply(document: MtDocument): MtDocument {
        return DeepTransformSupport.mapNodes(document) { node ->
            if (node.kind == "Icon" && !node.hasProp("contentDescription")) {
                val icon = DeepCheck.text(node, "icon") ?: return@mapNodes node
                node.withProp("contentDescription", MtValue.Text(icon.replace('-', ' ')))
            } else {
                node
            }
        }
    }
}

/**
 * Button labels become sentence case.
 */
public object DeepTransformCapitalizeButtonLabels : DeepTransform {
    override val name: String = "CapitalizeButtonLabels"
    override val description: String = "Button labels become sentence case"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.mapText(document, "Button", "label") { label ->
            label.lowercase().replaceFirstChar { it.uppercase() }
        }
}

/**
 * Legacy alignment spellings become canonical.
 */
public object DeepTransformRemapAlignmentValues : DeepTransform {
    override val name: String = "RemapAlignmentValues"
    override val description: String = "Legacy alignment spellings become canonical"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.remapText(
            document,
            null,
            "alignment",
            mapOf("left" to "start", "right" to "end", "middle" to "center"),
        )
}

/**
 * Legacy arrangement spellings become canonical.
 */
public object DeepTransformRemapArrangementValues : DeepTransform {
    override val name: String = "RemapArrangementValues"
    override val description: String = "Legacy arrangement spellings become canonical"

    override fun apply(document: MtDocument): MtDocument =
        DeepTransformSupport.remapText(
            document,
            null,
            "arrangement",
            mapOf("space-between" to "spaceBetween", "space-around" to "spaceAround", "space-evenly" to "spaceEvenly"),
        )
}

/**
 * Padding shorthand text splits into numeric padding.
 */
public object DeepTransformSplitPaddingShorthand : DeepTransform {
    override val name: String = "SplitPaddingShorthand"
    override val description: String = "Padding shorthand text splits into numeric padding"

    override fun apply(document: MtDocument): MtDocument {
        return DeepTransformSupport.mapNodes(document) { node ->
            val raw = DeepCheck.text(node, "padding") ?: return@mapNodes node
            val first = raw.split(" ").firstOrNull()?.toDoubleOrNull() ?: return@mapNodes node
            node.withProp("padding", MtValue.Number(first))
        }
    }
}

/**
 * Percent width text becomes a fill fraction prop.
 */
public object DeepTransformConvertPercentWidths : DeepTransform {
    override val name: String = "ConvertPercentWidths"
    override val description: String = "Percent width text becomes a fill fraction prop"

    override fun apply(document: MtDocument): MtDocument {
        return DeepTransformSupport.mapNodes(document) { node ->
            val raw = DeepCheck.text(node, "width") ?: return@mapNodes node
            if (!raw.endsWith("%")) return@mapNodes node
            val percent = raw.dropLast(1).toDoubleOrNull() ?: return@mapNodes node
            node.withoutProp("width").withProp("fillFraction", MtValue.Number(percent / 100.0))
        }
    }
}

/**
 * Component params named props become properties.
 */
public object DeepTransformRenameComponentParams : DeepTransform {
    override val name: String = "RenameComponentParams"
    override val description: String = "Component params named props become properties"

    override fun apply(document: MtDocument): MtDocument =
        document.copy(
            components =
                document.components.map { component ->
                    component.copy(
                        params =
                            component.params.map { param ->
                                if (param.name == "props") param.copy(name = "properties") else param
                            },
                    )
                },
        )
}

/**
 * Screens with duplicated ids keep the first occurrence.
 */
public object DeepTransformDeduplicateScreens : DeepTransform {
    override val name: String = "DeduplicateScreens"
    override val description: String = "Screens with duplicated ids keep the first occurrence"

    override fun apply(document: MtDocument): MtDocument =
        document.copy(screens = document.screens.distinctBy { it.id })
}

/**
 * Zero-size spacers are removed from containers.
 */
public object DeepTransformDropEmptySpacers : DeepTransform {
    override val name: String = "DropEmptySpacers"
    override val description: String = "Zero-size spacers are removed from containers"

    override fun apply(document: MtDocument): MtDocument =
        DeepTree.mapDocument(document) { node ->
            node.copy(
                children =
                    node.children.filterNot { child ->
                        child.kind == "Spacer" &&
                            (DeepCheck.number(child, "width") ?: 0.0) == 0.0 &&
                            (DeepCheck.number(child, "height") ?: 0.0) == 0.0
                    },
            )
        }
}

/**
 * Consecutive dividers collapse into one.
 */
public object DeepTransformMergeAdjacentDividers : DeepTransform {
    override val name: String = "MergeAdjacentDividers"
    override val description: String = "Consecutive dividers collapse into one"

    override fun apply(document: MtDocument): MtDocument =
        DeepTree.mapDocument(document) { node ->
            val kept = mutableListOf<MtNode>()
            for (child in node.children) {
                if (child.kind == "Divider" && kept.lastOrNull()?.kind == "Divider") continue
                kept.add(child)
            }
            node.copy(children = kept)
        }
}

/**
 * List items inherit a title from their first text child.
 */
public object DeepTransformInferListItemTitles : DeepTransform {
    override val name: String = "InferListItemTitles"
    override val description: String = "List items inherit a title from their first text child"

    override fun apply(document: MtDocument): MtDocument {
        return DeepTransformSupport.mapNodes(document) { node ->
            if (node.kind != "ListItem" || node.hasProp("title")) return@mapNodes node
            val text =
                node.children
                    .firstOrNull { it.kind == "Text" }
                    ?.let { DeepCheck.text(it, "text") } ?: return@mapNodes node
            node.withProp("title", MtValue.Text(text))
        }
    }
}

/**
 * Resource kinds become lowercase.
 */
public object DeepTransformResourceKindLowercase : DeepTransform {
    override val name: String = "ResourceKindLowercase"
    override val description: String = "Resource kinds become lowercase"

    override fun apply(document: MtDocument): MtDocument =
        document.copy(
            resources =
                document.resources.map {
                    it.copy(kind = it.kind.lowercase())
                },
        )
}

/**
 * Ordered schema migration chain from version 1 to 14.
 */
public object DeepMigrations {
    /**
     * Latest schema version this chain can produce.
     */
    public const val LATEST_VERSION: Int = 14

    /**
     * Every migration step in order.
     */
    public val steps: List<DeepMigrationStep> =
        listOf(
            DeepMigrationStep(
                1,
                2,
                listOf(
                    DeepTransformRenameVStackKind,
                    DeepTransformRenameHStackKind,
                    DeepTransformRenameZStackKind,
                    DeepTransformRenameLabelKind,
                    DeepTransformRenameInputKind,
                    DeepTransformRenameToggleKind,
                ),
                "Step 1 to 2",
            ),
            DeepMigrationStep(
                2,
                3,
                listOf(
                    DeepTransformRenameSeparatorKind,
                    DeepTransformRenameLoadingIndicatorKind,
                    DeepTransformRenameFloatingButtonKind,
                    DeepTransformRenameModalKind,
                    DeepTransformRenameTextContentProp,
                    DeepTransformRenameButtonTitleProp,
                ),
                "Step 2 to 3",
            ),
            DeepMigrationStep(
                3,
                4,
                listOf(
                    DeepTransformRenameImageUrlProp,
                    DeepTransformRenameIconNameProp,
                    DeepTransformRenameTextFieldHintProp,
                    DeepTransformRenameSliderCurrentProp,
                    DeepTransformRenameSwitchOnProp,
                    DeepTransformRenameCheckboxOnProp,
                ),
                "Step 3 to 4",
            ),
            DeepMigrationStep(
                4,
                5,
                listOf(
                    DeepTransformRenameGridColsProp,
                    DeepTransformRenameListSpacingProp,
                    DeepTransformRenameColumnSpacingProp,
                    DeepTransformRenameRowSpacingProp,
                    DeepTransformRenameCardRadiusProp,
                    DeepTransformRenameTextSizeProp,
                ),
                "Step 4 to 5",
            ),
            DeepMigrationStep(
                5,
                6,
                listOf(
                    DeepTransformRenameProgressFractionProp,
                    DeepTransformDefaultButtonVariant,
                    DeepTransformDefaultTextOverflow,
                    DeepTransformDefaultImageContentScale,
                    DeepTransformDefaultListOrientation,
                    DeepTransformDefaultScrollOrientation,
                ),
                "Step 5 to 6",
            ),
            DeepMigrationStep(
                6,
                7,
                listOf(
                    DeepTransformDefaultDividerOrientation,
                    DeepTransformDefaultChipVariant,
                    DeepTransformDefaultProgressVariant,
                    DeepTransformDefaultTextFieldKeyboardType,
                    DeepTransformDefaultFabSizeVariant,
                    DeepTransformDropTextFontFamily,
                ),
                "Step 6 to 7",
            ),
            DeepMigrationStep(
                7,
                8,
                listOf(
                    DeepTransformDropButtonRippleColor,
                    DeepTransformDropImageTint,
                    DeepTransformDropColumnBackgroundImage,
                    DeepTransformDropCardShadowColor,
                    DeepTransformDropTextFieldBorderColor,
                    DeepTransformDropTopBarLogo,
                ),
                "Step 7 to 8",
            ),
            DeepMigrationStep(
                8,
                9,
                listOf(
                    DeepTransformDropDialogIcon,
                    DeepTransformClampTextFontSize,
                    DeepTransformClampButtonHeight,
                    DeepTransformClampSliderSteps,
                    DeepTransformClampGridColumns,
                    DeepTransformClampProgressValue,
                ),
                "Step 8 to 9",
            ),
            DeepMigrationStep(
                9,
                10,
                listOf(
                    DeepTransformClampColumnPadding,
                    DeepTransformClampRowGap,
                    DeepTransformClampCardElevation,
                    DeepTransformScaleSpacingToDp,
                    DeepTransformTrimAllText,
                    DeepTransformCollapseTextWhitespace,
                ),
                "Step 9 to 10",
            ),
            DeepMigrationStep(
                10,
                11,
                listOf(
                    DeepTransformSlugifyNodeIds,
                    DeepTransformDeduplicateProps,
                    DeepTransformSortProps,
                    DeepTransformDropNullProps,
                    DeepTransformFixTransparentColors,
                    DeepTransformNormalizeRoutes,
                ),
                "Step 10 to 11",
            ),
            DeepMigrationStep(
                11,
                12,
                listOf(
                    DeepTransformRenameTokenPrefix,
                    DeepTransformUpdateTokenRefs,
                    DeepTransformRenameBindingRoot,
                    DeepTransformWrapScreenRoots,
                    DeepTransformUnwrapSingleChildBoxes,
                    DeepTransformEnsureButtonHeight,
                ),
                "Step 11 to 12",
            ),
            DeepMigrationStep(
                12,
                13,
                listOf(
                    DeepTransformEnsureContentDescriptions,
                    DeepTransformCapitalizeButtonLabels,
                    DeepTransformRemapAlignmentValues,
                    DeepTransformRemapArrangementValues,
                    DeepTransformSplitPaddingShorthand,
                    DeepTransformConvertPercentWidths,
                ),
                "Step 12 to 13",
            ),
            DeepMigrationStep(
                13,
                14,
                listOf(
                    DeepTransformRenameComponentParams,
                    DeepTransformDeduplicateScreens,
                    DeepTransformDropEmptySpacers,
                    DeepTransformMergeAdjacentDividers,
                    DeepTransformInferListItemTitles,
                    DeepTransformResourceKindLowercase,
                ),
                "Step 13 to 14",
            ),
        )

    /**
     * Every individual transform in chain order.
     */
    public val transforms: List<DeepTransform> = steps.flatMap { it.transforms }

    /**
     * Migrates a document forward to the target version.
     */
    public fun migrate(
        document: MtDocument,
        targetVersion: Int = LATEST_VERSION,
    ): DeepMigrationOutcome {
        require(targetVersion >= document.schemaVersion) {
            "Cannot migrate backwards from " + document.schemaVersion + " to " + targetVersion
        }
        require(targetVersion <= LATEST_VERSION) {
            "Unknown target version " + targetVersion + ", latest is " + LATEST_VERSION
        }
        var current = document
        val applied = mutableListOf<DeepMigrationStep>()
        val warnings = mutableListOf<String>()
        for (step in steps) {
            if (step.fromVersion < document.schemaVersion) continue
            if (step.toVersion > targetVersion) break
            val before = DeepCanonical.fingerprint(current)
            current = step.apply(current)
            if (DeepCanonical.fingerprint(current) == before) {
                warnings.add("Step " + step.fromVersion + "->" + step.toVersion + " changed nothing")
            }
            applied.add(step)
        }
        return DeepMigrationOutcome(current, applied, warnings)
    }

    /**
     * True when the document is already at the latest version.
     */
    public fun isCurrent(document: MtDocument): Boolean = document.schemaVersion >= LATEST_VERSION

    /**
     * Steps that would run for a document, without applying them.
     */
    public fun pendingSteps(
        document: MtDocument,
        targetVersion: Int = LATEST_VERSION,
    ): List<DeepMigrationStep> =
        steps.filter { it.fromVersion >= document.schemaVersion && it.toVersion <= targetVersion }

    /**
     * Dry run report: transform names that would change the document.
     */
    public fun dryRun(
        document: MtDocument,
        targetVersion: Int = LATEST_VERSION,
    ): List<String> {
        var current = document
        val changing = mutableListOf<String>()
        for (step in pendingSteps(document, targetVersion)) {
            for (transform in step.transforms) {
                val next = transform.apply(current)
                if (!DeepCanonical.canonicallyEqual(current, next)) changing.add(transform.name)
                current = next
            }
            current = current.copy(schemaVersion = step.toVersion)
        }
        return changing
    }

    /**
     * Validates the migrated document and returns error findings.
     */
    public fun migrateAndValidate(document: MtDocument): Pair<DeepMigrationOutcome, DeepValidationReport> {
        val outcome = migrate(document)
        return outcome to DeepValidator.release(outcome.document)
    }
}
