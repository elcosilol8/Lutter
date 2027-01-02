package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.TypeId
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.types.EnumEntrySpec
import dev.rotalex.lutter.schema.types.EnumTypeSpec

/**
 * Shared choice vocabularies for parameter variants that several specs name.
 *
 * One enum per Compose type, declared once: an intrinsic size, a semantics role, an
 * orientation, a window-insets source, a hover pointer, a blur edge and a marquee mode
 * are each a closed set Compose itself closes, so the document names an entry and both
 * backends resolve the same symbol.
 */
public object IntrinsicSizeSpec {
    /** The document enum id. */
    public val Id: TypeId = TypeId("IntrinsicSize")

    /** The type a property declares to draw its entries from. */
    public val Type: TypeRef = TypeRef.Enum(Id)

    /** Every entry, with the symbol each one names. */
    public val entries: List<EnumEntrySpec> =
        listOf("Min", "Max").map {
            EnumEntrySpec(it, KotlinSymbol("androidx.compose.foundation.layout", "IntrinsicSize.$it"))
        }

    /** The schema-side declaration of the enum. */
    public val spec: EnumTypeSpec = EnumTypeSpec(Id, entries)
}

/** The semantics role a pressable node announces, as Compose closes the set. */
public object RoleSpec {
    /** The document enum id. */
    public val Id: TypeId = TypeId("Role")

    /** The type a property declares to draw its entries from. */
    public val Type: TypeRef = TypeRef.Enum(Id)

    /** Every entry, with the symbol each one names. */
    public val entries: List<EnumEntrySpec> =
        listOf(
            "Button",
            "Checkbox",
            "Switch",
            "RadioButton",
            "Tab",
            "Image",
            "DropdownList",
            "ValuePicker",
            "Carousel",
        ).map {
            EnumEntrySpec(it, KotlinSymbol("androidx.compose.ui.semantics", "Role.$it"))
        }

    /** The schema-side declaration of the enum. */
    public val spec: EnumTypeSpec = EnumTypeSpec(Id, entries)
}

/** Which axis a scrollable or clipped container runs along. */
public object OrientationSpec {
    /** The document enum id. */
    public val Id: TypeId = TypeId("Orientation")

    /** The type a property declares to draw its entries from. */
    public val Type: TypeRef = TypeRef.Enum(Id)

    /** Every entry, with the symbol each one names. */
    public val entries: List<EnumEntrySpec> =
        listOf("Vertical", "Horizontal").map {
            EnumEntrySpec(it, KotlinSymbol("androidx.compose.foundation.gestures", "Orientation.$it"))
        }

    /** The schema-side declaration of the enum. */
    public val spec: EnumTypeSpec = EnumTypeSpec(Id, entries)
}

/**
 * Which system inset source a window-insets modifier reads.
 *
 * The entries are the `WindowInsets` companions Compose publishes; naming the source
 * rather than four numbers is what keeps a document correct on a device whose bars
 * differ from the one it was drawn on.
 */
public object WindowInsetsKindSpec {
    /** The document enum id. */
    public val Id: TypeId = TypeId("WindowInsetsKind")

    /** The type a property declares to draw its entries from. */
    public val Type: TypeRef = TypeRef.Enum(Id)

    /** Every entry, with the symbol each one names. */
    public val entries: List<EnumEntrySpec> =
        listOf(
            "statusBars" to "Status bars",
            "navigationBars" to "Navigation bars",
            "systemBars" to "System bars",
            "ime" to "Keyboard",
            "displayCutout" to "Display cutout",
            "safeDrawing" to "Safe drawing",
            "safeContent" to "Safe content",
            "safeGestures" to "Safe gestures",
            "systemGestures" to "System gestures",
            "mandatorySystemGestures" to "Mandatory gestures",
            "captionBar" to "Caption bar",
            "waterfall" to "Waterfall",
            "tappableElement" to "Tappable element",
        ).map { (name, _) ->
            EnumEntrySpec(
                name,
                KotlinSymbol("androidx.compose.foundation.layout", "WindowInsets.$name"),
                imports =
                    listOf(KotlinSymbol("androidx.compose.foundation.layout", name)),
            )
        }

    /** The schema-side declaration of the enum. */
    public val spec: EnumTypeSpec = EnumTypeSpec(Id, entries)
}

/** The pointer a hovering mouse shows over the node. */
public object PointerIconKindSpec {
    /** The document enum id. */
    public val Id: TypeId = TypeId("PointerIconKind")

    /** The type a property declares to draw its entries from. */
    public val Type: TypeRef = TypeRef.Enum(Id)

    /** Every entry, with the symbol each one names. */
    public val entries: List<EnumEntrySpec> =
        listOf("Default", "Crosshair", "Text", "Hand").map {
            EnumEntrySpec(it, KotlinSymbol("androidx.compose.ui.input.pointer", "PointerIcon.$it"))
        }

    /** The schema-side declaration of the enum. */
    public val spec: EnumTypeSpec = EnumTypeSpec(Id, entries)
}

/** How a blur treats the edge of the node it blurs. */
public object BlurredEdgeTreatmentSpec {
    /** The document enum id. */
    public val Id: TypeId = TypeId("BlurredEdgeTreatment")

    /** The type a property declares to draw its entries from. */
    public val Type: TypeRef = TypeRef.Enum(Id)

    /** Every entry, with the symbol each one names. */
    public val entries: List<EnumEntrySpec> =
        listOf("Rectangle", "Unbounded").map {
            EnumEntrySpec(it, KotlinSymbol("androidx.compose.ui.draw", "BlurredEdgeTreatment.$it"))
        }

    /** The schema-side declaration of the enum. */
    public val spec: EnumTypeSpec = EnumTypeSpec(Id, entries)
}

/** When a marquee starts moving: at once, or only while it holds focus or a press. */
public object MarqueeAnimationModeSpec {
    /** The document enum id. */
    public val Id: TypeId = TypeId("MarqueeAnimationMode")

    /** The type a property declares to draw its entries from. */
    public val Type: TypeRef = TypeRef.Enum(Id)

    /** Every entry, with the symbol each one names. */
    public val entries: List<EnumEntrySpec> =
        listOf("Immediately", "WhileFocused").map {
            EnumEntrySpec(it, KotlinSymbol("androidx.compose.foundation", "MarqueeAnimationMode.$it"))
        }

    /** The schema-side declaration of the enum. */
    public val spec: EnumTypeSpec = EnumTypeSpec(Id, entries)
}

/** Where content sits on the horizontal axis, as Compose names the three stops. */
public object HorizontalAlignmentSpec {
    /** The document enum id. */
    public val Id: TypeId = TypeId("HorizontalAlignment")

    /** The type a property declares to draw its entries from. */
    public val Type: TypeRef = TypeRef.Enum(Id)

    /** Every entry, with the symbol each one names. */
    public val entries: List<EnumEntrySpec> =
        listOf(
            EnumEntrySpec(
                "Start",
                KotlinSymbol("androidx.compose.ui", "Alignment.Start"),
            ),
            EnumEntrySpec(
                "CenterHorizontally",
                KotlinSymbol("androidx.compose.ui", "Alignment.CenterHorizontally"),
            ),
            EnumEntrySpec(
                "End",
                KotlinSymbol("androidx.compose.ui", "Alignment.End"),
            ),
        )

    /** The schema-side declaration of the enum. */
    public val spec: EnumTypeSpec = EnumTypeSpec(Id, entries)
}

/** Where content sits on the vertical axis, as Compose names the three stops. */
public object VerticalAlignmentSpec {
    /** The document enum id. */
    public val Id: TypeId = TypeId("VerticalAlignment")

    /** The type a property declares to draw its entries from. */
    public val Type: TypeRef = TypeRef.Enum(Id)

    /** Every entry, with the symbol each one names. */
    public val entries: List<EnumEntrySpec> =
        listOf(
            EnumEntrySpec("Top", KotlinSymbol("androidx.compose.ui", "Alignment.Top")),
            EnumEntrySpec(
                "CenterVertically",
                KotlinSymbol("androidx.compose.ui", "Alignment.CenterVertically"),
            ),
            EnumEntrySpec(
                "Bottom",
                KotlinSymbol("androidx.compose.ui", "Alignment.Bottom"),
            ),
        )

    /** The schema-side declaration of the enum. */
    public val spec: EnumTypeSpec = EnumTypeSpec(Id, entries)
}

/** How the end of a progress stroke is capped. */
public object StrokeCapSpec {
    /** The document enum id. */
    public val Id: TypeId = TypeId("StrokeCap")

    /** The type a property declares to draw its entries from. */
    public val Type: TypeRef = TypeRef.Enum(Id)

    /** Every entry, with the symbol each one names. */
    public val entries: List<EnumEntrySpec> =
        listOf("Butt", "Round", "Square").map {
            EnumEntrySpec(it, KotlinSymbol("androidx.compose.ui.graphics", "StrokeCap.$it"))
        }

    /** The schema-side declaration of the enum. */
    public val spec: EnumTypeSpec = EnumTypeSpec(Id, entries)
}

/** Where text sits inside its own box. */
public object TextAlignSpec {
    /** The document enum id. */
    public val Id: TypeId = TypeId("TextAlign")

    /** The type a property declares to draw its entries from. */
    public val Type: TypeRef = TypeRef.Enum(Id)

    /** Every entry, with the symbol each one names. */
    public val entries: List<EnumEntrySpec> =
        listOf("Left", "Right", "Center", "Justify", "Start", "End").map {
            EnumEntrySpec(it, KotlinSymbol("androidx.compose.ui.text.style", "TextAlign.$it"))
        }

    /** The schema-side declaration of the enum. */
    public val spec: EnumTypeSpec = EnumTypeSpec(Id, entries)
}

/** What text does when it does not fit. */
public object TextOverflowSpec {
    /** The document enum id. */
    public val Id: TypeId = TypeId("TextOverflow")

    /** The type a property declares to draw its entries from. */
    public val Type: TypeRef = TypeRef.Enum(Id)

    /** Every entry, with the symbol each one names. */
    public val entries: List<EnumEntrySpec> =
        listOf("Clip", "Ellipsis", "Visible", "StartEllipsis", "MiddleEllipsis").map {
            EnumEntrySpec(it, KotlinSymbol("androidx.compose.ui.text.style", "TextOverflow.$it"))
        }

    /** The schema-side declaration of the enum. */
    public val spec: EnumTypeSpec = EnumTypeSpec(Id, entries)
}

/** How heavy text draws. */
public object FontWeightSpec {
    /** The document enum id. */
    public val Id: TypeId = TypeId("FontWeight")

    /** The type a property declares to draw its entries from. */
    public val Type: TypeRef = TypeRef.Enum(Id)

    /** Every entry, with the symbol each one names. */
    public val entries: List<EnumEntrySpec> =
        listOf(
            "Thin",
            "ExtraLight",
            "Light",
            "Normal",
            "Medium",
            "SemiBold",
            "Bold",
            "ExtraBold",
            "Black",
        ).map {
            EnumEntrySpec(it, KotlinSymbol("androidx.compose.ui.text.font", "FontWeight.$it"))
        }

    /** The schema-side declaration of the enum. */
    public val spec: EnumTypeSpec = EnumTypeSpec(Id, entries)
}

/** Which keyboard a text field asks for. */
public object KeyboardTypeSpec {
    /** The document enum id. */
    public val Id: TypeId = TypeId("KeyboardType")

    /** The type a property declares to draw its entries from. */
    public val Type: TypeRef = TypeRef.Enum(Id)

    /** Every entry, with the symbol each one names. */
    public val entries: List<EnumEntrySpec> =
        listOf(
            "Text",
            "Ascii",
            "Number",
            "Phone",
            "Uri",
            "Email",
            "Password",
            "NumberPassword",
            "Decimal",
        ).map {
            EnumEntrySpec(
                it,
                KotlinSymbol("androidx.compose.ui.text.input", "KeyboardType.$it"),
            )
        }

    /** The schema-side declaration of the enum. */
    public val spec: EnumTypeSpec = EnumTypeSpec(Id, entries)
}
