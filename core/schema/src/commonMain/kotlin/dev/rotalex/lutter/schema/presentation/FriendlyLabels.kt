package dev.rotalex.lutter.schema.presentation

import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.schema.action.ActionSpec
import dev.rotalex.lutter.schema.action.ArgRule
import dev.rotalex.lutter.schema.action.BranchSpec
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.EventSpec
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.modifier.ModifierSpec
import dev.rotalex.lutter.schema.types.EnumEntrySpec

/**
 * Plain-words labels derived from schema spellings, never from a name catalog.
 *
 * The document keeps the programmer spelling (`contentDescription`, `layout.fillMaxWidth`,
 * `nav.navigate`); that spelling is the JSON truth and never changes. What a person reads is
 * a different job, and it is answered here, once, in the schema layer, so every surface —
 * inspector, modifier catalog, action picker, CLI — derives the same label from the same
 * spec instead of each keeping its own table of known names. A table drifts the day a plugin
 * registers a component nobody listed; a derivation cannot, because it reads only the
 * spelling the spec already carries.
 *
 * The order of authority is deliberate: a spec that declares a display name in its metadata
 * wins, because its author knew the words. Only a blank or absent display name falls back to
 * deriving one from the id or key. Properties, events, branches and arguments declare no
 * display name at all, so theirs is always derived.

 *

 * [raw] split into words at camel-case, snake-case, kebab and digit boundaries, with the
 * first word capitalised: `contentDescription` reads `Content description`,
 * `fillMaxWidth` reads `Fill max width`, `maxLines2` reads `Max lines 2`.
 *
 * An all-caps run stays as written, because it is an acronym the author spelled that way:
 * `URLValue` reads `URL value`, not `Url value`. A blank or separator-only input returns
 * itself, so a label is never invented for a spelling that carries no words.
 */
public fun friendlyLabel(raw: String): String {
    val words: List<String> = splitWords(raw)
    if (words.isEmpty()) return raw
    return words
        .mapIndexed { index: Int, word: String ->
            when {
                isAcronym(word) -> word
                index == 0 -> word.replaceFirstChar { it.uppercaseChar() }
                else -> word.lowercase()
            }
        }.joinToString(" ")
}

/**
 * The label for a namespaced id: the namespace says who owns the name, not what it is, so
 * `m3.Dialog` reads `Dialog` and `layout.fillMaxWidth` reads `Fill max width`.
 */
public fun friendlyIdLabel(id: String): String = friendlyLabel(id.substringAfterLast('.'))

/** The label a property row shows, derived from its key; the key itself stays the JSON name. */
public val PropertySpec<*>.label: String
    get() = friendlyLabel(key.value)

/** The label an action argument row shows, derived from its key. */
public val ArgRule.label: String
    get() = friendlyLabel(key.value)

/**
 * The label an event row shows. The `on` prefix is handler vocabulary, not the event, so
 * `onClick` reads `Click` and `onValueChange` reads `Value change`; a key that merely starts
 * with those letters (`once`) is left whole.
 */
public val EventSpec.label: String
    get() {
        val raw: String = key.value
        val stripped: String =
            if (raw.length > 2 && raw.startsWith("on") && raw[2].isUpperCase()) {
                raw.substring(2)
            } else {
                raw
            }
        return friendlyLabel(stripped)
    }

/** The label a branch heading shows, derived from its name. */
public val BranchSpec.label: String
    get() = friendlyLabel(name.value)

/** The label a choice row shows for one enum entry, derived from the entry name. */
public val EnumEntrySpec.label: String
    get() = friendlyLabel(name)

/** The label a component shows: its declared display name, or one derived from its type. */
public val ComponentSpec.label: String
    get() = metadata.displayName.ifBlank { friendlyIdLabel(type.value) }

/** The label a modifier shows: its declared display name, or one derived from its type. */
public val ModifierSpec.label: String
    get() = metadata.displayName.ifBlank { friendlyIdLabel(type.value) }

/** The label an action shows: its declared display name, or one derived from its id. */
public val ActionSpec.label: String
    get() = metadata.displayName.ifBlank { friendlyIdLabel(id.value) }

/**
 * What a type is called where a person picks one: the closed [TypeRef] union spelled in
 * plain words, composed for the wrappers so `Nullable(ListOf(Str))` reads
 * `List of text, may be empty` rather than a serial tag.
 *
 * The named arms derive from the id they carry, so a plugin enum or object type is labelled
 * by its own name with no registration step here.
 */
public val TypeRef.friendlyName: String
    get() =
        when (this) {
            TypeRef.Bool -> "On / off"
            TypeRef.Int32, TypeRef.Int64 -> "Whole number"
            TypeRef.Float32, TypeRef.Float64 -> "Decimal number"
            TypeRef.Str -> "Text"
            TypeRef.Color -> "Colour"
            TypeRef.Dp -> "Size"
            TypeRef.Sp -> "Text size"
            TypeRef.Url -> "Link"
            TypeRef.Dimension -> "Size"
            is TypeRef.Nullable -> inner.friendlyName + ", may be empty"
            is TypeRef.ListOf -> "List of " + element.friendlyName.lowercaseFirst()
            is TypeRef.MapOf -> "Named " + value.friendlyName.lowercaseFirst() + " values"
            is TypeRef.Enum -> friendlyIdLabel(id.value)
            is TypeRef.Object -> friendlyIdLabel(id.value)
            is TypeRef.Ref -> friendlyLabel(kind.name) + " reference"
            is TypeRef.Token -> friendlyLabel(kind.name) + " theme value"
            is TypeRef.Icon -> set?.let { friendlyLabel(it) + " icon" } ?: "Icon"
        }

private fun String.lowercaseFirst(): String = replaceFirstChar { it.lowercaseChar() }

private fun isAcronym(word: String): Boolean = word.length >= 2 && word.all { it.isUpperCase() }

private fun splitWords(raw: String): List<String> {
    val words: MutableList<String> = mutableListOf()
    val current: StringBuilder = StringBuilder()

    fun flush() {
        if (current.isNotEmpty()) {
            words += current.toString()
            current.clear()
        }
    }
    for (index: Int in raw.indices) {
        val char: Char = raw[index]
        when {
            char == '_' || char == '-' || char == '.' || char == ' ' -> {
                flush()
            }

            char.isUpperCase() && current.isNotEmpty() -> {
                val previous: Char = raw[index - 1]
                val nextIsLower: Boolean =
                    index + 1 < raw.length && raw[index + 1].isLowerCase()
                if (previous.isLowerCase() || previous.isDigit() || nextIsLower) flush()
                current.append(char)
            }

            char.isDigit() && current.isNotEmpty() && !current.last().isDigit() -> {
                flush()
                current.append(char)
            }

            !char.isDigit() && current.isNotEmpty() && current.last().isDigit() -> {
                flush()
                current.append(char)
            }

            else -> {
                current.append(char)
            }
        }
    }
    flush()
    return words
}
