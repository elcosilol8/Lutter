package dev.rotalex.lutter.builtins.enums

import dev.rotalex.lutter.model.ids.TypeId
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.types.EnumEntrySpec
import dev.rotalex.lutter.schema.types.EnumTypeSpec

/**
 * The document's `ToggleableState` enum: on, off, or the indeterminate middle a parent
 * checkbox shows when only some of its children are checked.
 *
 * The three names are Compose's own `ToggleableState` entries, member-qualified so codegen
 * splits each symbol into its import plus the spelled text.
 */
public object ToggleableStateSpec {
    /** The document enum id. First: [Type] reads it. */
    public val Id: TypeId = TypeId("ToggleableState")

    /** The type a property declares to draw its entries from. */
    public val Type: TypeRef = TypeRef.Enum(Id)

    /** Every entry, in reading order. */
    public val entries: List<EnumEntrySpec> =
        listOf("On", "Off", "Indeterminate").map { entry ->
            EnumEntrySpec(entry, KotlinSymbol("androidx.compose.ui.state", "ToggleableState." + entry))
        }

    /** The schema-side declaration of the enum. */
    public val spec: EnumTypeSpec = EnumTypeSpec(Id, entries)
}
