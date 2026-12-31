
package dev.rotalex.lutter.codegen.multitarget.compose

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Mutable context for emitting one generated Compose file.
 *
 * The context owns the import collector for the file, the names that are in
 * scope for bindings, and the repeat item variable while a repeat template is
 * being emitted.
 */
internal class ComposeEmitContext(
    val document: MtDocument,
    val options: ComposeBackendOptions,
    val screen: MtScreen? = null,
    val component: MtComponent? = null,
) {
    /**
     * Emission context shared by the Compose node emitters.
     *
     * Imports requested while emitting the current file.
     */
    val imports = ComposeImportCollector()

    /** Allocator for local variable names inside the current function. */
    val locals = ComposeNameAllocator()

    /** Repeat item variable currently in scope, when inside a repeat. */
    var itemVariable: String? = null

    /** Depth of nested repeats, used to name item variables. */
    var repeatDepth: Int = 0

    /** Whether the current function receives a state parameter. */
    val hasState: Boolean get() = screen != null && options.generateState

    /** Whether the current function receives a callbacks parameter. */
    val hasCallbacks: Boolean get() = screen != null

    /** Component parameter names that bindings may reference directly. */
    fun componentParameterNames(): Set<String> =
        component?.params?.map { composeSafeIdentifier(it.name) }?.toSet() ?: emptySet()

    /** Finds a document component by name or identifier. */
    fun findComponent(reference: String): MtComponent? =
        document.components.firstOrNull { it.name == reference || it.id.value == reference }

    /** Finds a screen by route or name. */
    fun findScreen(reference: String): MtScreen? =
        document.screens.firstOrNull { it.route == reference || it.name == reference }
}

/** Returns a numeric property value, accepting numeric text as well. */
internal fun MtNode.composeNumberProp(name: String): Double? =
    when (val value = prop(name)) {
        is MtValue.Number -> {
            value.value
        }

        is MtValue.Text -> {
            value.value
                .removeSuffix("dp")
                .removeSuffix("sp")
                .trim()
                .toDoubleOrNull()
        }

        else -> {
            null
        }
    }

/** Returns a boolean property value, accepting boolean text as well. */
internal fun MtNode.composeBoolProp(name: String): Boolean? =
    when (val value = prop(name)) {
        is MtValue.Bool -> {
            value.value
        }

        is MtValue.Text -> {
            when (value.value.lowercase()) {
                "true", "yes", "1" -> true
                "false", "no", "0" -> false
                else -> null
            }
        }

        else -> {
            null
        }
    }

/** Returns the first present text property among the given names. */
internal fun MtNode.composeFirstText(vararg names: String): String? {
    for (name in names) {
        val value = prop(name)
        if (value is MtValue.Text && value.value.isNotEmpty()) return value.value
    }
    return null
}

/** Returns children assigned to a slot, or unslotted children for content. */
internal fun MtNode.composeSlotChildren(slot: String): List<MtNode> =
    if (slot == "content") {
        children.filter { it.slot == null || it.slot == "content" }
    } else {
        children.filter { it.slot == slot }
    }

/** Returns whether the node carries any of the given properties. */
internal fun MtNode.composeHasAnyProp(vararg names: String): Boolean = names.any { prop(it) != null }
