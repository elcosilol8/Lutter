package dev.rotalex.lutter.editor.redesign

/**
 * Inspector property model.
 *
 * Properties are rows in one alignment: label column, value column, no
 * buttons. Editing happens in the value itself; the single primary action
 * applies the group. Groups disclose progressively so the first screen of
 * the inspector answers the common edit without scrolling.
 */
public enum class RdFieldKind { TEXT, NUMBER, COLOR, SEGMENTED, SWITCH, SLIDER, READONLY }

/** One editable property. */
public data class RdPropertyField(
    val id: String,
    val label: String,
    val kind: RdFieldKind,
    val defaultValue: String,
) {
    /** Whether the value can be edited in place. */
    public fun editable(): Boolean = kind != RdFieldKind.READONLY

    /** Whether the value renders in the mono value face. */
    public fun monoValue(): Boolean = kind in setOf(RdFieldKind.NUMBER, RdFieldKind.COLOR)
}

/** A titled group of properties. */
public data class RdPropertyGroup(
    val name: String,
    val fields: List<RdPropertyField>,
) {
    /** Editable field count. */
    public fun editableCount(): Int = fields.count { it.editable() }
}

/** Inspector groups in disclosure order. */
public object RdInspector {
    /** Groups shown without scrolling on desktop. */
    public const val GROUPS_ABOVE_FOLD_DESKTOP: Int = 3

    /** Groups shown in the mobile sheet before expanding. */
    public const val GROUPS_ABOVE_FOLD_MOBILE: Int = 2

    /** All property groups. */
    public val groups: List<RdPropertyGroup> =
        listOf(
            RdPropertyGroup(
                name = "Selection",
                fields =
                    listOf(
                        RdPropertyField(
                            id = "selection-name",
                            label = "name",
                            kind = RdFieldKind.TEXT,
                            defaultValue = "Hero",
                        ),
                        RdPropertyField(
                            id = "selection-type",
                            label = "type",
                            kind = RdFieldKind.READONLY,
                            defaultValue = "Frame",
                        ),
                        RdPropertyField(
                            id = "selection-visible",
                            label = "visible",
                            kind = RdFieldKind.SWITCH,
                            defaultValue = "true",
                        ),
                        RdPropertyField(
                            id = "selection-locked",
                            label = "locked",
                            kind = RdFieldKind.SWITCH,
                            defaultValue = "false",
                        ),
                    ),
            ),
            RdPropertyGroup(
                name = "Position",
                fields =
                    listOf(
                        RdPropertyField(
                            id = "position-x",
                            label = "x",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "24",
                        ),
                        RdPropertyField(
                            id = "position-y",
                            label = "y",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "96",
                        ),
                        RdPropertyField(
                            id = "position-width",
                            label = "width",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "320",
                        ),
                        RdPropertyField(
                            id = "position-height",
                            label = "height",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "180",
                        ),
                        RdPropertyField(
                            id = "position-rotation",
                            label = "rotation",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "0",
                        ),
                    ),
            ),
            RdPropertyGroup(
                name = "Layout",
                fields =
                    listOf(
                        RdPropertyField(
                            id = "layout-direction",
                            label = "direction",
                            kind = RdFieldKind.SEGMENTED,
                            defaultValue = "Column",
                        ),
                        RdPropertyField(
                            id = "layout-gap",
                            label = "gap",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "12",
                        ),
                        RdPropertyField(
                            id = "layout-padding",
                            label = "padding",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "16",
                        ),
                        RdPropertyField(
                            id = "layout-align",
                            label = "align",
                            kind = RdFieldKind.SEGMENTED,
                            defaultValue = "Start",
                        ),
                        RdPropertyField(
                            id = "layout-arrange",
                            label = "arrange",
                            kind = RdFieldKind.SEGMENTED,
                            defaultValue = "Start",
                        ),
                        RdPropertyField(
                            id = "layout-wrap",
                            label = "wrap",
                            kind = RdFieldKind.SWITCH,
                            defaultValue = "false",
                        ),
                    ),
            ),
            RdPropertyGroup(
                name = "Appearance",
                fields =
                    listOf(
                        RdPropertyField(
                            id = "appearance-fill",
                            label = "fill",
                            kind = RdFieldKind.COLOR,
                            defaultValue = "surfaceRaised",
                        ),
                        RdPropertyField(
                            id = "appearance-stroke",
                            label = "stroke",
                            kind = RdFieldKind.COLOR,
                            defaultValue = "hairline",
                        ),
                        RdPropertyField(
                            id = "appearance-stroke-width",
                            label = "stroke width",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "1",
                        ),
                        RdPropertyField(
                            id = "appearance-radius",
                            label = "radius",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "8",
                        ),
                        RdPropertyField(
                            id = "appearance-opacity",
                            label = "opacity",
                            kind = RdFieldKind.SLIDER,
                            defaultValue = "100",
                        ),
                        RdPropertyField(
                            id = "appearance-shadow",
                            label = "shadow",
                            kind = RdFieldKind.SEGMENTED,
                            defaultValue = "None",
                        ),
                    ),
            ),
            RdPropertyGroup(
                name = "Typography",
                fields =
                    listOf(
                        RdPropertyField(
                            id = "typography-style",
                            label = "style",
                            kind = RdFieldKind.SEGMENTED,
                            defaultValue = "headline",
                        ),
                        RdPropertyField(
                            id = "typography-size",
                            label = "size",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "28",
                        ),
                        RdPropertyField(
                            id = "typography-weight",
                            label = "weight",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "700",
                        ),
                        RdPropertyField(
                            id = "typography-line-height",
                            label = "line height",
                            kind = RdFieldKind.NUMBER,
                            defaultValue = "34",
                        ),
                        RdPropertyField(
                            id = "typography-colour",
                            label = "colour",
                            kind = RdFieldKind.COLOR,
                            defaultValue = "textPrimary",
                        ),
                    ),
            ),
            RdPropertyGroup(
                name = "Behaviour",
                fields =
                    listOf(
                        RdPropertyField(
                            id = "behaviour-on-tap",
                            label = "on tap",
                            kind = RdFieldKind.SEGMENTED,
                            defaultValue = "Navigate",
                        ),
                        RdPropertyField(
                            id = "behaviour-destination",
                            label = "destination",
                            kind = RdFieldKind.TEXT,
                            defaultValue = "Detail",
                        ),
                        RdPropertyField(
                            id = "behaviour-enabled",
                            label = "enabled",
                            kind = RdFieldKind.SWITCH,
                            defaultValue = "true",
                        ),
                    ),
            ),
        )

    /** Every field, flattened in display order. */
    public fun allFields(): List<RdPropertyField> = groups.flatMap { it.fields }

    /** Field by id, or null. */
    public fun field(id: String): RdPropertyField? = allFields().firstOrNull { it.id == id }

    /** Groups visible before expansion for [formFactor]. */
    public fun aboveFold(formFactor: RdFormFactor): List<RdPropertyGroup> =
        groups.take(
            if (formFactor == RdFormFactor.DESKTOP) {
                GROUPS_ABOVE_FOLD_DESKTOP
            } else {
                GROUPS_ABOVE_FOLD_MOBILE
            },
        )

    /** Inspector content height in dp at [density]. */
    public fun contentHeightDp(density: RdDensity): Double = groups.sumOf { density.rowHeightDp * (1 + it.fields.size) }
}
