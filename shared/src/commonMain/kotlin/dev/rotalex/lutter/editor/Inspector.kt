package dev.rotalex.lutter.editor

import dev.rotalex.lutter.editing.choice.ChoiceValueState
import dev.rotalex.lutter.editing.choice.PropertyChoice
import dev.rotalex.lutter.editing.choice.PropertyControl
import dev.rotalex.lutter.editing.choice.modifierChoices
import dev.rotalex.lutter.editing.choice.modifierOffers
import dev.rotalex.lutter.editing.choice.propertyChoice
import dev.rotalex.lutter.editing.choice.propertyChoices
import dev.rotalex.lutter.model.doc.ResourceKind
import dev.rotalex.lutter.model.doc.UiDocument
import dev.rotalex.lutter.model.expr.PropertyValue
import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.ModifierType
import dev.rotalex.lutter.model.ids.NodeId
import dev.rotalex.lutter.model.ids.PropertyKey
import dev.rotalex.lutter.model.ids.ResourceId
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.type.RefKind
import dev.rotalex.lutter.model.type.TokenKind
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.schema.SchemaView
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.ModifierPolicy
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.ScopeId
import dev.rotalex.lutter.schema.modifier.ModifierSpec
import dev.rotalex.lutter.schema.types.TypeSpec

/**
 * One editable row of the inspector: a declared property, and what the document currently says
 * about it.
 *
 * The row carries both halves because they are the two things a field draws — the spec says
 * how to edit, the value says what is there — and a UI that fetched them separately would have
 * to keep them in step across every revision.
 */
public class PropertyRow(
    /** The property's key: what a commit names. */
    public val key: PropertyKey,
    /** The declared type, which decides the control when the hint does not. */
    public val type: TypeRef,
    /** Whether the document must carry it. A required row cannot be cleared. */
    public val required: Boolean,
    /** The spec's own help text, empty when it says nothing. */
    public val doc: String,
    /**
     * The field's initial text: the current value in canonical form, or the spec's default when
     * the document does not carry the property, or empty when there is neither.
     *
     * Empty is a real state and not a missing one: it is what an unset, undefaulted property
     * looks like, and [PropertyText.apply] refuses to turn it into a value.
     */
    public val text: String,
    /** Whether the current value is an expression rather than a literal (drives the hint chip). */
    public val isExpression: Boolean,
    /** The spec's editor affordance. One variant today; column grows with the editor. */
    public val editor: EditorHints,
    /** The resource kind a reference value must name, or `null` for an ordinary property. */
    public val resourceKind: ResourceKind? = null,
    /** The declared resources a reference can point at, in declaration order. */
    public val resourceOptions: List<ResourceOption> = emptyList(),
    /** The id the current value references, or `null` when it is not a resource reference. */
    public val selectedResourceId: String? = null,
    /**
     * The resolved hint: the core choice's control translated back into the hint vocabulary
     * the typed controls render, with the declared hint kept when it cannot edit the type so
     * the mismatch can be named beside the expression editor.
     */
    public val hint: EditorHints = EditorHints.None,
    /** The value state the document currently holds for this key. */
    public val state: PropertyRowState = PropertyRowState.AbsentNoDefault,
    /** Whether a computed expression may bind here. */
    public val bindable: Boolean = true,
    /** Human-readable declared type, e.g. `Color`, `Dp?`, `Enum<ContentScale>`. */
    public val typeLabel: String = "",
    /** Enum entries for a Choice control, from the schema's type registry. */
    public val enumOptions: List<EnumOption> = emptyList(),
    /** Icon options for an IconPicker control. */
    public val iconOptions: List<IconOption> = emptyList(),
    /** Token options for a TokenPicker control, each carrying its source label. */
    public val tokenOptions: List<TokenOption> = emptyList(),
    /** The spec default, or null when the spec declares none. */
    public val defaultValue: Value? = null,
    /** Mutually exclusive siblings currently present on the node, named by key. */
    public val presentConflicts: List<PropertyKey> = emptyList(),
)

/**
 * What the document currently holds for one property key.
 *
 * Absent-with-default and absent-without-default are spelled apart because the engine reads
 * a default the user never wrote; explicit null is its own state again, distinct from both.
 */
public sealed interface PropertyRowState {
    /** Absent, but the spec carries a default the control can show ghosted. */
    public data class AbsentDefault(
        public val value: Value,
    ) : PropertyRowState

    /** Absent and defaultless: nothing is set, and a nullable adds a Set affordance. */
    public data object AbsentNoDefault : PropertyRowState

    /** Present and null; only meaningful under a nullable type. */
    public data object ExplicitNull : PropertyRowState

    /** A literal value is written. */
    public data class Literal(
        public val value: Value,
    ) : PropertyRowState

    /** A computed expression is written; [expressionText] is its canonical spelling. */
    public data class Computed(
        public val expressionText: String,
    ) : PropertyRowState

    /** A resource reference is written; [id] is the declaration it names. */
    public data class ResourceRef(
        public val id: ResourceId,
    ) : PropertyRowState
}

/** One enum entry a Choice control offers: the name the document writes, and its label. */
public class EnumOption(
    /** The entry name, as documents write it. */
    public val name: String,
    /** The label the control shows: plain words for an enum entry, the name itself for a slot or icon set. */
    public val label: String,
)

/** One icon an IconPicker control offers: its set and its name inside that set. */
public class IconOption(
    /** The registered set the icon resolves through. */
    public val set: String,
    /** The icon's name inside [set], as documents write it. */
    public val name: String,
)

/** One token a TokenPicker control offers, with the source that declared it. */
public class TokenOption(
    /** The token name, as documents write it. */
    public val name: String,
    /** Where it was declared: `Theme`, `Custom` or `Material`. */
    public val source: String,
)

/** One resource a reference property can point at: its id and its label. */
public class ResourceOption(
    /** The id references use. */
    public val id: ResourceId,
    /** A label, so a person can tell two resources apart in a list. */
    public val name: String,
)

/** One modifier on the node, and the rows its arguments edit through. */
public class ModifierRow(
    /** The modifier type, as the node's chain names it. */
    public val type: ModifierType,
    /** The label a pane shows. Falls back to the type's spelling when the spec is silent or gone. */
    public val displayName: String,
    /** The declared arguments, in the spec's declaration order; empty when no spec describes it. */
    public val args: List<PropertyRow>,
    /** Position in the node's modifier chain; reorder and duplicate are index-addressed edits. */
    public val index: Int = 0,
    /** The spec's description, empty when it says nothing or the type is not in the schema. */
    public val description: String = "",
    /** Whether the installed schema describes this type; an unknown entry's args ride as expressions. */
    public val known: Boolean = true,
)

/**
 * One modifier the catalog can offer for the selected node, with its legality already decided.
 *
 * Availability is a model fact computed here, not a composable's improvisation: the policy of
 * the node's component, the scopes its ancestors actually provide, and the align scope rule
 * all read document structure the pane does not otherwise receive. An unavailable entry is
 * still an entry — discoverable with its reason beats hidden — and [args] carries the seeded
 * rows the add form edits before anything is written.
 */
public class ModifierCatalogEntry(
    /** The modifier type, as documents write it. */
    public val type: ModifierType,
    /** The label a catalog row shows. */
    public val displayName: String,
    /** The spec's description, empty when it says nothing. */
    public val description: String,
    /** The group heading: the type prefix before the first `.`. */
    public val group: String,
    /** The parameter names, in declaration order; the search reads them too. */
    public val paramNames: List<String>,
    /** `no arguments`, or `width: Dp, height: Dp`-shaped text a person scans before picking. */
    public val paramSummary: String,
    /** Whether this node, here, may take this modifier. */
    public val available: Boolean,
    /** Why not, in the pane's words; null exactly when [available]. */
    public val unavailableReason: String?,
    /** How many entries of this type the chain already holds; present entries stay addable. */
    public val inChain: Int,
    /** Seeded form rows for the add form, in declaration order; empty for a no-argument modifier. */
    public val args: List<PropertyRow>,
)

/** The inspector's answer for one node: its identity and its property rows. */
public class InspectorModel(
    /** The node these rows describe. */
    public val node: NodeId,
    /** Its component type. */
    public val type: ComponentType,
    /** The label a header shows. Falls back to the type's spelling when the spec is silent. */
    public val displayName: String,
    /** The spec's description, empty when it says nothing. */
    public val description: String,
    /** The declared properties, in the spec's declaration order. */
    public val properties: List<PropertyRow>,
    /** The node's modifiers, in chain order, with the rows their arguments edit through. */
    public val modifiers: List<ModifierRow>,
    /** Every registered modifier offered for this node, grouped and legality-checked. */
    public val modifierCatalog: List<ModifierCatalogEntry> = emptyList(),
    /** Whether the node's component accepts modifiers at all; false only under a None policy. */
    public val acceptsModifiers: Boolean = true,
)

/**
 * The property panel's model, from a document, a schema and a node id ("Property panel →
 * `ComponentSpec.properties`, `PropertySpec.editor` hints, `TypeRegistry`").
 *
 * ### Why a node the schema does not know is null, not an error
 *
 * A document can outlive the schema that authored it: a remove plugin leaves nodes whose spec
 * is gone, and analysis reports that as a diagnostic rather than refusing to open the file. An
 * inspector that threw would make such a document unopenable in the editor; one that showed an
 * empty panel would claim the component has no properties. Null says "nothing to edit here",
 * which is the truth, and the canvas is where the diagnostic is already visible.
 */
public object Inspector {
    /**
     * The rows for [node], or null when the document or the schema cannot describe it.
     *
     * The derivation itself is the core's: property, modifier and catalog choices come from
     * `core:editing` (`propertyChoices`, `modifierChoices`, `modifierOffers`), so the control,
     * the options and the value state a row shows are the same answers every other surface
     * gets. What stays here is translation into the row model the panes render, plus the
     * facts the core choice does not carry: the spelled text, the technical type label, the
     * dynamic Choice options of `m3.Icon.set` and `core.SlotOutlet.slot`, the sibling icon
     * set filter, the resolved-theme token options, catalog legality and add-form seeds, and
     * the arguments of a modifier the schema no longer describes.
     */
    public fun <A : Any, F : Any> of(
        document: UiDocument,
        schema: SchemaView<ComponentSpec, ModifierSpec, A, F, TypeSpec>,
        node: NodeId,
    ): InspectorModel? {
        val row = document.nodes[node] ?: return null
        val spec = schema.components[row.type] ?: return null
        val choices = propertyChoices(document, schema, node) ?: return null
        return InspectorModel(
            node = node,
            type = spec.type,
            displayName = spec.metadata.displayName.ifBlank { spec.type.value },
            description = spec.metadata.description,
            properties =
                choices.map { choice ->
                    propertyRow(
                        choice,
                        row.props[choice.spec.key],
                        document,
                        schema,
                        spec.type,
                        row.props,
                        node,
                    )
                },
            modifiers =
                modifierChoices(document, schema, node).map { choice ->
                    val entry = row.modifiers[choice.index]
                    ModifierRow(
                        type = choice.type,
                        displayName =
                            schema.modifiers[choice.type]
                                ?.metadata
                                ?.displayName
                                ?.ifBlank { choice.type.value }
                                ?: choice.type.value,
                        args =
                            if (choice.known) {
                                choice.args.map { arg ->
                                    propertyRow(
                                        arg,
                                        entry.args[arg.spec.key],
                                        document,
                                        schema,
                                        spec.type,
                                        entry.args,
                                        node,
                                    )
                                }
                            } else {
                                entry.args.map { (key, value) -> unknownArgRow(key, value) }
                            },
                        index = choice.index,
                        description = choice.description,
                        known = choice.known,
                    )
                },
            modifierCatalog =
                catalogEntries(
                    document = document,
                    schema = schema,
                    component = spec,
                    node = node,
                    chain = row.modifiers,
                    provided = providedScopes(document, schema, node),
                ),
            acceptsModifiers = spec.modifiers != ModifierPolicy.None,
        )
    }

    /**
     * The catalog rows matching [query]: a case-insensitive substring over display name, type,
     * description, the parameter summary and the parameter names. A blank query matches all.
     */
    public fun filterCatalog(
        entries: List<ModifierCatalogEntry>,
        query: String,
    ): List<ModifierCatalogEntry> {
        val needle = query.trim().lowercase()
        if (needle.isEmpty()) return entries
        return entries.filter { entry ->
            entry.displayName.lowercase().contains(needle) ||
                entry.type.value
                    .lowercase()
                    .contains(needle) ||
                entry.description.lowercase().contains(needle) ||
                entry.paramSummary.lowercase().contains(needle) ||
                entry.paramNames.any { it.lowercase().contains(needle) }
        }
    }

    /**
     * The scopes the node's ancestors actually open for it: the `provides` of every slot on
     * the path from the page root (or a component body's root) down to the node's parent.
     * The node itself is not consulted — a row inside a Row is offered RowScope members, the
     * row that is the Row is not.
     */
    private fun <A : Any, F : Any> providedScopes(
        document: UiDocument,
        schema: SchemaView<ComponentSpec, ModifierSpec, A, F, TypeSpec>,
        node: NodeId,
    ): Set<ScopeId> {
        val parents = mutableMapOf<NodeId, Pair<NodeId, SlotName>>()
        for (id in document.nodes.ids()) {
            val owner = document.nodes[id] ?: continue
            for ((slot, children) in owner.slots) {
                children.forEach { parents[it] = id to slot }
            }
        }
        val scopes = mutableSetOf<ScopeId>()
        val seen = mutableSetOf(node)
        var cursor = node
        while (true) {
            val (parentId, slot) = parents[cursor] ?: break
            if (!seen.add(parentId)) break
            val parentSpec = document.nodes[parentId]?.let { schema.components[it.type] }
            val slotSpec = parentSpec?.slots?.firstOrNull { it.name == slot }
            scopes += slotSpec?.provides.orEmpty()
            cursor = parentId
        }
        return scopes
    }

    private fun <A : Any, F : Any> catalogEntries(
        document: UiDocument,
        schema: SchemaView<ComponentSpec, ModifierSpec, A, F, TypeSpec>,
        component: ComponentSpec,
        node: NodeId,
        chain: List<dev.rotalex.lutter.model.doc.ModifierEntry>,
        provided: Set<ScopeId>,
    ): List<ModifierCatalogEntry> {
        val policy = component.modifiers
        val policyReason =
            when (policy) {
                ModifierPolicy.All -> {
                    null
                }

                ModifierPolicy.None -> {
                    "Not allowed on ${component.metadata.displayName.ifBlank { component.type.value }}"
                }

                is ModifierPolicy.Only -> {
                    null
                }

                is ModifierPolicy.Except -> {
                    null
                }
            }
        return modifierOffers(document, schema)
            .mapNotNull { offer ->
                val spec = schema.modifiers[offer.type] ?: return@mapNotNull null
                val type = offer.type
                val reason =
                    policyReason ?: when (policy) {
                        is ModifierPolicy.Only -> {
                            if (type in policy.types) {
                                null
                            } else {
                                "Not allowed on ${component.metadata.displayName.ifBlank { component.type.value }}"
                            }
                        }

                        is ModifierPolicy.Except -> {
                            if (type in policy.types) {
                                "Not allowed on ${component.metadata.displayName.ifBlank { component.type.value }}"
                            } else {
                                null
                            }
                        }

                        else -> {
                            null
                        }
                    } ?: spec.requiresScope
                        .takeIf { it.isNotEmpty() && it.none { scope -> scope in provided } }
                        ?.sortedBy { scopeLabel(it) }
                        ?.joinToString(" or ") { scopeLabel(it) }
                        ?.let { "Needs a $it parent" }
                        ?: alignReason(type.value, spec, provided)
                ModifierCatalogEntry(
                    type = type,
                    displayName = spec.metadata.displayName.ifBlank { type.value },
                    description = offer.description,
                    group = type.value.substringBefore('.'),
                    paramNames = offer.args.map { it.spec.key.value },
                    paramSummary =
                        if (offer.args.isEmpty()) {
                            "no arguments"
                        } else {
                            offer.args.joinToString(", ") { "${it.spec.key.value}: ${typeLabel(it.spec.type)}" }
                        },
                    available = reason == null,
                    unavailableReason = reason,
                    inChain = chain.count { it.type == type },
                    args =
                        offer.args.map { arg ->
                            val seeded = arg.spec.default ?: seedFor(type.value, arg, document, schema)
                            val current = seeded?.let { PropertyValue.Const(it) }
                            propertyRow(
                                propertyChoice(document, schema, arg.spec, current),
                                current,
                                document,
                                schema,
                                component.type,
                                emptyMap(),
                                node,
                            )
                        },
                )
            }.sortedWith(
                compareBy<ModifierCatalogEntry> { groupRank(it.group) }
                    .thenBy { it.group }
                    .thenBy { it.displayName.lowercase() }
                    .thenBy { it.type.value },
            )
    }

    private fun groupRank(group: String): Int =
        when (group) {
            "layout" -> 0
            "decoration" -> 1
            "interaction" -> 2
            else -> 3
        }

    private fun scopeLabel(scope: ScopeId): String =
        scope.value
            .removePrefix("compose.")
            .removeSuffix("Scope")
            .ifBlank { scope.value }

    private fun alignReason(
        type: String,
        spec: ModifierSpec,
        provided: Set<ScopeId>,
    ): String? {
        if (type != "layout.align") return null
        if (spec.emit.scopeEntries.keys
                .any { it in provided }
        ) {
            return null
        }
        return "Needs a Row, Column, Box or BoxWithConstraints parent"
    }

    /**
     * The value an add form starts a parameter from when the spec declares no default: the
     * shapes a first tap should mean (offset 0, size 100, border 1 on black), then a plain
     * inhabitant of the declared type. Null only when the type has no honest inhabitant to
     * offer, which the form then leaves for the person to fill.
     */
    private fun <A : Any, F : Any> seedFor(
        modifierType: String,
        choice: PropertyChoice,
        document: UiDocument,
        schema: SchemaView<ComponentSpec, ModifierSpec, A, F, TypeSpec>,
    ): Value? {
        val param = choice.spec
        val key = param.key.value
        val named: Value? =
            when {
                modifierType == "layout.size" && (key == "width" || key == "height") -> {
                    Value.Dp(100f)
                }

                modifierType == "layout.width" && key == "width" -> {
                    Value.Dp(100f)
                }

                modifierType == "layout.height" && key == "height" -> {
                    Value.Dp(100f)
                }

                modifierType == "layout.offset" && (key == "x" || key == "y") -> {
                    Value.Dp(0f)
                }

                modifierType == "layout.padding" -> {
                    Value.Dp(8f)
                }

                modifierType == "layout.align" && key == "alignment" -> {
                    Value.Enum("Center")
                }

                modifierType == "decoration.border" && key == "width" -> {
                    Value.Dp(1f)
                }

                modifierType == "decoration.border" && key == "color" -> {
                    Value.Color(ColorArgb.parse("#FF000000"))
                }

                modifierType == "decoration.background" && key == "color" -> {
                    Value.Color(ColorArgb.parse("#FF000000"))
                }

                modifierType == "decoration.alpha" && key == "alpha" -> {
                    Value.Float32(1f)
                }

                modifierType == "decoration.clip" && key == "shape" -> {
                    Value.Enum("Rectangle")
                }

                modifierType == "decoration.blur" && key == "radius" -> {
                    Value.Dp(8f)
                }

                modifierType == "decoration.shadow" && key == "elevation" -> {
                    Value.Dp(4f)
                }

                else -> {
                    null
                }
            }
        if (named != null) return clampedToHardRange(param, named)
        val inner = (param.type as? TypeRef.Nullable)?.inner ?: param.type
        val generic =
            when (inner) {
                is TypeRef.Bool -> {
                    Value.Bool(true)
                }

                is TypeRef.Color -> {
                    Value.Color(ColorArgb.parse("#FF000000"))
                }

                is TypeRef.Dp -> {
                    Value.Dp(if (key == "x" || key == "y") 0f else 100f)
                }

                is TypeRef.Sp -> {
                    Value.Sp(14f)
                }

                is TypeRef.Int32 -> {
                    Value.Int32(1)
                }

                is TypeRef.Int64 -> {
                    Value.Int64(1L)
                }

                is TypeRef.Float32 -> {
                    Value.Float32(1f)
                }

                is TypeRef.Float64 -> {
                    Value.Float64(1.0)
                }

                is TypeRef.Enum -> {
                    val asked =
                        (choice.control as? PropertyControl.Choice)?.options
                            ?: (
                                propertyChoice(document, schema, param.withEditor(EditorHints.Choice()), null)
                                    .control as? PropertyControl.Choice
                            )?.options.orEmpty()
                    val entries = asked.mapNotNull { (it.value as? Value.Enum)?.entry }
                    val pick = if ("Center" in entries) "Center" else entries.firstOrNull()
                    pick?.let { Value.Enum(it) }
                }

                is TypeRef.Token -> {
                    tokenOptionsFor(document, inner)
                        .firstOrNull()
                        ?.let { Value.Token(inner.kind, it.name) }
                }

                is TypeRef.ListOf -> {
                    Value.ListOf(emptyList())
                }

                is TypeRef.Str -> {
                    Value.Str("")
                }

                is TypeRef.Url -> {
                    Value.Url("")
                }

                else -> {
                    null
                }
            }
        return generic?.let { clampedToHardRange(param, it) }
    }

    /**
     * [seed] brought inside [param]'s hard editor range when it declares one, so the add
     * form never opens already refusing its own starting value. A soft range is guidance
     * the person may cross, so it leaves the seed alone.
     */
    private fun clampedToHardRange(
        param: PropertySpec<*>,
        seed: Value,
    ): Value {
        val hint = param.editor as? EditorHints.Numeric ?: return seed
        if (!hint.hardRange) return seed

        fun clamp(amount: Double): Double {
            var clamped = amount
            hint.min?.let { clamped = maxOf(clamped, it) }
            hint.max?.let { clamped = minOf(clamped, it) }
            return clamped
        }
        return when (seed) {
            is Value.Dp -> Value.Dp(clamp(seed.v.toDouble()).toFloat())
            is Value.Sp -> Value.Sp(clamp(seed.v.toDouble()).toFloat())
            is Value.Float32 -> Value.Float32(clamp(seed.v.toDouble()).toFloat())
            is Value.Float64 -> Value.Float64(clamp(seed.v))
            is Value.Int32 -> Value.Int32(clamp(seed.v.toDouble()).toInt())
            is Value.Int64 -> Value.Int64(clamp(seed.v.toDouble()).toLong())
            else -> seed
        }
    }

    /**
     * The row an argument of an uncatalogued modifier edits through: its stored value spelled
     * as an expression, which is the only honest editor for a parameter whose spec is gone.
     * The value is never rewritten by rendering; committing the expression is the person's
     * explicit act, through the index-addressed chain write.
     */
    private fun unknownArgRow(
        key: PropertyKey,
        value: PropertyValue,
    ): PropertyRow {
        val current = value
        val state =
            when (current) {
                is PropertyValue.Computed -> {
                    PropertyRowState.Computed(spell(current))
                }

                is PropertyValue.Const -> {
                    when (val v = current.value) {
                        is Value.Null -> {
                            PropertyRowState.ExplicitNull
                        }

                        is Value.Ref -> {
                            if (v.kind == RefKind.Resource) {
                                PropertyRowState.ResourceRef(ResourceId(v.id))
                            } else {
                                PropertyRowState.Literal(v)
                            }
                        }

                        else -> {
                            PropertyRowState.Literal(v)
                        }
                    }
                }
            }
        return PropertyRow(
            key = key,
            type = typeOfValue((current as? PropertyValue.Const)?.value),
            required = false,
            doc = "",
            text = spell(current),
            isExpression = current is PropertyValue.Computed,
            editor = EditorHints.Expression,
            hint = EditorHints.Expression,
            state = state,
            typeLabel = typeLabel(typeOfValue((current as? PropertyValue.Const)?.value)),
        )
    }

    private fun typeOfValue(value: Value?): TypeRef =
        when (value) {
            is Value.Str -> TypeRef.Str
            is Value.Bool -> TypeRef.Bool
            is Value.Int32 -> TypeRef.Int32
            is Value.Int64 -> TypeRef.Int64
            is Value.Float32 -> TypeRef.Float32
            is Value.Float64 -> TypeRef.Float64
            is Value.Dp -> TypeRef.Dp
            is Value.Sp -> TypeRef.Sp
            is Value.Color -> TypeRef.Color
            is Value.Token -> TypeRef.Token(value.kind)
            is Value.ListOf -> TypeRef.ListOf(TypeRef.Str)
            else -> TypeRef.Dimension
        }

    /**
     * One core [PropertyChoice] as the row the panes render.
     *
     * The choice already resolved the control, the options and the value state; this only
     * translates them into the row vocabulary and adds what the choice does not carry: the
     * spelled text, the technical type label, and the option lists whose semantics are the
     * pane's own (dynamic Choice entries, the sibling icon set, resolved-theme tokens).
     */
    private fun <A : Any, F : Any> propertyRow(
        choice: PropertyChoice,
        current: PropertyValue?,
        document: UiDocument,
        schema: SchemaView<ComponentSpec, ModifierSpec, A, F, TypeSpec>,
        componentType: ComponentType,
        nodeProps: Map<PropertyKey, PropertyValue>,
        nodeId: NodeId,
    ): PropertyRow {
        val spec = choice.spec
        return PropertyRow(
            key = spec.key,
            type = spec.type,
            required = choice.required,
            doc = choice.doc,
            text = spell(current ?: spec.default?.let { PropertyValue.Const(it) }),
            isExpression = current is PropertyValue.Computed,
            editor = spec.editor,
            resourceKind = spec.resourceKind,
            resourceOptions = resourceOptionsFor(choice, document, schema),
            selectedResourceId = (choice.state as? ChoiceValueState.ResourceRef)?.id?.value,
            hint = hintFor(choice, componentType),
            state = rowState(choice.state, current),
            bindable = choice.bindable,
            typeLabel = typeLabel(spec.type),
            defaultValue = spec.default,
            presentConflicts = choice.presentConflicts,
            enumOptions = enumOptionsFor(choice, document, schema, componentType, nodeId),
            iconOptions = iconOptionsFor(choice, schema, nodeProps),
            tokenOptions = tokenOptionsFor(document, spec.type),
        )
    }

    /** The core value state in the row vocabulary; a computed state carries its spelling. */
    private fun rowState(
        state: ChoiceValueState,
        current: PropertyValue?,
    ): PropertyRowState =
        when (state) {
            is ChoiceValueState.AbsentDefault -> {
                PropertyRowState.AbsentDefault(state.value)
            }

            ChoiceValueState.Absent -> {
                PropertyRowState.AbsentNoDefault
            }

            ChoiceValueState.ExplicitNull -> {
                PropertyRowState.ExplicitNull
            }

            is ChoiceValueState.Literal -> {
                PropertyRowState.Literal(state.value)
            }

            is ChoiceValueState.Computed -> {
                PropertyRowState.Computed(spell(current))
            }

            is ChoiceValueState.ResourceRef -> {
                PropertyRowState.ResourceRef(state.id)
            }
        }

    /**
     * The hint the typed controls render for [choice]: its core control translated back into
     * the hint vocabulary, with three pane rules the core does not decide.
     *
     * A declared hint that cannot edit its type stays declared, so the pane can name the
     * mismatch beside the expression editor instead of showing a bare expression field; the
     * one exception is a Choice over a plain `Str` outside the two dynamic cases, which
     * degrades to the expression editor outright. The dynamic cases themselves —
     * `m3.Icon.set` and `core.SlotOutlet.slot`, whose entries are the installed icon sets
     * and the enclosing component's slots — stay a Choice even though the core, which knows
     * no component names, resolves them as a mismatch. And a property with no declared hint
     * keeps the numeric step and unit its type implies, and a bare reference stays an
     * expression, exactly as derivation spelled them before the core owned the control.
     */
    private fun hintFor(
        choice: PropertyChoice,
        componentType: ComponentType,
    ): EditorHints {
        val spec = choice.spec
        val declared = spec.editor
        val inner = innerType(spec.type)
        if (declared is EditorHints.Choice && inner is TypeRef.Str) {
            return if (isDynamicChoice(spec, componentType)) declared else EditorHints.Expression
        }
        if (choice.control is PropertyControl.Expression &&
            declared != EditorHints.None &&
            declared != EditorHints.Expression &&
            !declared.isCompatibleWith(spec.type, spec.resourceKind)
        ) {
            return declared
        }
        if (declared == EditorHints.None && inner is TypeRef.Ref) return EditorHints.Expression
        return when (val control = choice.control) {
            PropertyControl.Toggle -> {
                EditorHints.Toggle
            }

            is PropertyControl.Choice -> {
                EditorHints.Choice(control.presentation)
            }

            is PropertyControl.Numeric -> {
                if (declared == EditorHints.None) derivedNumericHint(inner) else control.hint
            }

            is PropertyControl.Colour -> {
                EditorHints.Color(control.allowAlpha)
            }

            is PropertyControl.Text -> {
                EditorHints.Text(control.multiline, control.maxLength)
            }

            is PropertyControl.Resource -> {
                EditorHints.ResourcePicker
            }

            is PropertyControl.Icon -> {
                EditorHints.IconPicker
            }

            is PropertyControl.ThemeValue -> {
                EditorHints.TokenPicker
            }

            PropertyControl.TextList -> {
                EditorHints.StringList
            }

            is PropertyControl.Expression -> {
                EditorHints.Expression
            }
        }
    }

    /** The numeric presentation a hintless numeric type implies: whole steps, its own unit. */
    private fun derivedNumericHint(inner: TypeRef): EditorHints.Numeric =
        when (inner) {
            is TypeRef.Float32, is TypeRef.Float64 -> {
                EditorHints.Numeric(step = 0.01)
            }

            is TypeRef.Dp -> {
                EditorHints.Numeric(step = 1.0, unit = EditorHints.Numeric.Unit.Dp)
            }

            is TypeRef.Sp -> {
                EditorHints.Numeric(step = 1.0, unit = EditorHints.Numeric.Unit.Sp)
            }

            else -> {
                EditorHints.Numeric(step = 1.0)
            }
        }

    /** Whether [spec] is one of the two Choice-over-`Str` cases whose entries are dynamic. */
    private fun isDynamicChoice(
        spec: PropertySpec<*>,
        componentType: ComponentType,
    ): Boolean =
        (componentType == ComponentType("m3.Icon") && spec.key.value == "set") ||
            (componentType == ComponentType("core.SlotOutlet") && spec.key.value == "slot")

    /**
     * The Choice entries a row offers: the core control's options, relabelled in the pane's
     * plain words, or the dynamic entries of the two Choice-over-`Str` cases. An enum whose
     * declared hint is not a Choice still lists its entries, because the expression editor
     * accepts a bare entry name as the enum literal it spells; those entries are read from
     * the core by asking it for the same spec under a Choice hint.
     */
    private fun <A : Any, F : Any> enumOptionsFor(
        choice: PropertyChoice,
        document: UiDocument,
        schema: SchemaView<ComponentSpec, ModifierSpec, A, F, TypeSpec>,
        componentType: ComponentType,
        nodeId: NodeId,
    ): List<EnumOption> {
        val spec = choice.spec
        if (isDynamicChoice(spec, componentType)) {
            return if (componentType == ComponentType("m3.Icon")) {
                schema.icons.all().map { EnumOption(it.name, it.name) }
            } else {
                enclosingSlotNames(document, nodeId).map { EnumOption(it, it) }
            }
        }
        val options =
            (choice.control as? PropertyControl.Choice)?.options
                ?: if (innerType(spec.type) is TypeRef.Enum) {
                    val asked =
                        propertyChoice(document, schema, spec.withEditor(EditorHints.Choice()), null)
                    (asked.control as? PropertyControl.Choice)?.options.orEmpty()
                } else {
                    emptyList()
                }
        return options.mapNotNull { option ->
            (option.value as? Value.Enum)?.let { EnumOption(it.entry, friendlyChoiceLabel(it.entry)) }
        }
    }

    /**
     * The declared resources a reference can point at, from the core control's options. A
     * resource-backed property whose hint is not the picker still lists them — the text
     * control offers the literal/resource mode — so those are read from the core by asking
     * it for the same spec under a ResourcePicker hint. The label stays the declaration's
     * own name, blank included, as the row always spelled it.
     */
    private fun <A : Any, F : Any> resourceOptionsFor(
        choice: PropertyChoice,
        document: UiDocument,
        schema: SchemaView<ComponentSpec, ModifierSpec, A, F, TypeSpec>,
    ): List<ResourceOption> {
        val spec = choice.spec
        if (spec.resourceKind == null) return emptyList()
        val options =
            (choice.control as? PropertyControl.Resource)?.options
                ?: run {
                    val asked =
                        propertyChoice(document, schema, spec.withEditor(EditorHints.ResourcePicker), null)
                    (asked.control as? PropertyControl.Resource)?.options.orEmpty()
                }
        return options.mapNotNull { option ->
            (option.value as? Value.Ref)?.let { ref ->
                val id = ResourceId(ref.id)
                ResourceOption(id, document.resources[id]?.name ?: option.label)
            }
        }
    }

    /**
     * The icons a row offers: the core control's options, narrowed to the one set the row
     * edits through — the type's own set, the sibling `set` property's literal, or the only
     * installed set. With no set to narrow to, the row offers none, as it always did.
     */
    private fun <A : Any, F : Any> iconOptionsFor(
        choice: PropertyChoice,
        schema: SchemaView<ComponentSpec, ModifierSpec, A, F, TypeSpec>,
        nodeProps: Map<PropertyKey, PropertyValue>,
    ): List<IconOption> {
        val options = (choice.control as? PropertyControl.Icon)?.options ?: return emptyList()
        val inner = innerType(choice.spec.type)
        val sibling = nodeProps[PropertyKey("set")]
        val siblingName = ((sibling as? PropertyValue.Const)?.value as? Value.Str)?.v
        val setName =
            when (inner) {
                is TypeRef.Icon -> inner.set ?: singleIconSet(schema)
                else -> siblingName ?: singleIconSet(schema)
            } ?: return emptyList()
        return options
            .filter { it.source == setName }
            .mapNotNull { option ->
                (option.value as? Value.Icon)?.let { IconOption(it.set, it.name) }
            }
    }

    private fun <A : Any, F : Any> singleIconSet(
        schema: SchemaView<ComponentSpec, ModifierSpec, A, F, TypeSpec>,
    ): String? = schema.icons.all().let { sets -> if (sets.size == 1) sets[0].name else null }

    /** The same spec under another declared hint, for asking the core a narrower question. */
    private fun PropertySpec<*>.withEditor(editor: EditorHints): PropertySpec<*> =
        PropertySpec<Any>(
            key = key,
            type = type,
            default = default,
            required = required,
            bindable = bindable,
            editor = editor,
            doc = doc,
            resourceKind = resourceKind,
        )

    /** The type under any nullable wrappers, which is the type a control edits. */
    private fun innerType(type: TypeRef): TypeRef = if (type is TypeRef.Nullable) innerType(type.inner) else type

    private fun enclosingSlotNames(
        document: UiDocument,
        nodeId: NodeId,
    ): List<String> {
        for (decl in document.components.values) {
            val seen = mutableSetOf<NodeId>()
            val stack = mutableListOf(decl.root)
            while (stack.isNotEmpty()) {
                val current = stack.removeAt(stack.lastIndex)
                if (current == nodeId) return decl.slots.map { it.name.value }
                if (!seen.add(current)) continue
                val node = document.nodes[current] ?: continue
                for (children in node.slots.values) stack.addAll(children)
            }
        }
        return emptyList()
    }

    private fun tokenOptionsFor(
        document: UiDocument,
        type: TypeRef,
    ): List<TokenOption> {
        val tokenType = ((type as? TypeRef.Nullable)?.inner ?: type) as? TypeRef.Token ?: return emptyList()
        val kind = tokenType.kind
        val theme =
            document.theme?.let { document.themes[it] }
                ?: if (document.themes.size == 1) document.themes.values.single() else null
        if (theme != null) {
            val roleNames =
                when (kind) {
                    TokenKind.Color -> theme.colors.keys.map { it.value }
                    TokenKind.Typography -> theme.typography.keys.map { it.value }
                    TokenKind.Shape -> theme.shapes.keys.map { it.value }
                    TokenKind.Dimension -> theme.dimensions.keys.map { it.value }
                }
            return roleNames.map { TokenOption(it, "Theme") } +
                theme.custom.keys.map { TokenOption(it.value, "Custom") }
        }
        return when (kind) {
            TokenKind.Color -> MATERIAL_COLOR_ROLES.map { TokenOption("md.color.$it", "Material") }
            TokenKind.Typography -> MATERIAL_TEXT_ROLES.map { TokenOption("md.typography.$it", "Material") }
            TokenKind.Shape -> MATERIAL_SHAPE_ROLES.map { TokenOption("md.shape.$it", "Material") }
            TokenKind.Dimension -> emptyList()
        }
    }

    /**
     * The row's initial text, or empty when the text view cannot spell the value.
     *
     * `ExprPrinter` refuses the value kinds the expression grammar has no literal for — a
     * colour, an icon, a token. That refusal is right for the *grammar*, but this panel is a
     * view of whatever the document holds, including a value a future spec defaults to or a
     * person wrote into the JSON, and a view that threw would take the editor down with it. An
     * empty field is the honest fallback: nothing here can be edited as text, and typing a new
     * value replaces the stored one.
     */
    private fun spell(value: PropertyValue?): String {
        if (value == null) return ""
        return try {
            PropertyText.of(value)
        } catch (_: IllegalArgumentException) {
            ""
        }
    }
}

/** The Material colour roles `md.color.*` names address, in `MaterialTheme.colorScheme` order. */
private val MATERIAL_COLOR_ROLES: List<String> =
    listOf(
        "primary",
        "onPrimary",
        "primaryContainer",
        "onPrimaryContainer",
        "inversePrimary",
        "secondary",
        "onSecondary",
        "secondaryContainer",
        "onSecondaryContainer",
        "tertiary",
        "onTertiary",
        "tertiaryContainer",
        "onTertiaryContainer",
        "background",
        "onBackground",
        "surface",
        "onSurface",
        "surfaceVariant",
        "onSurfaceVariant",
        "surfaceTint",
        "inverseSurface",
        "inverseOnSurface",
        "error",
        "onError",
        "errorContainer",
        "onErrorContainer",
        "outline",
        "outlineVariant",
        "scrim",
        "surfaceBright",
        "surfaceContainer",
        "surfaceContainerHigh",
        "surfaceContainerHighest",
        "surfaceContainerLow",
        "surfaceContainerLowest",
        "surfaceDim",
    )

/** The Material typography roles `md.typography.*` names address. */
private val MATERIAL_TEXT_ROLES: List<String> =
    listOf(
        "displayLarge",
        "displayMedium",
        "displaySmall",
        "headlineLarge",
        "headlineMedium",
        "headlineSmall",
        "titleLarge",
        "titleMedium",
        "titleSmall",
        "bodyLarge",
        "bodyMedium",
        "bodySmall",
        "labelLarge",
        "labelMedium",
        "labelSmall",
    )

/** The Material shape roles `md.shape.*` names address. */
private val MATERIAL_SHAPE_ROLES: List<String> = listOf("extraSmall", "small", "medium", "large", "extraLarge")

/** Whether this hint can present values of [type]; a mismatch renders the expression editor. */
internal fun EditorHints.isCompatibleWith(
    type: TypeRef,
    resourceKind: ResourceKind?,
): Boolean {
    val inner = (type as? TypeRef.Nullable)?.inner ?: type
    return when (this) {
        is EditorHints.None, is EditorHints.Expression -> {
            true
        }

        is EditorHints.Color -> {
            inner is TypeRef.Color
        }

        is EditorHints.Toggle -> {
            inner is TypeRef.Bool
        }

        is EditorHints.Choice -> {
            inner is TypeRef.Enum || inner is TypeRef.Str
        }

        is EditorHints.Numeric -> {
            inner is TypeRef.Int32 ||
                inner is TypeRef.Int64 ||
                inner is TypeRef.Float32 ||
                inner is TypeRef.Float64 ||
                inner is TypeRef.Dp ||
                inner is TypeRef.Sp
        }

        is EditorHints.Text -> {
            inner is TypeRef.Str || inner is TypeRef.Url
        }

        is EditorHints.ResourcePicker -> {
            resourceKind != null
        }

        is EditorHints.IconPicker -> {
            inner is TypeRef.Icon ||
                (inner is TypeRef.Str && resourceKind == ResourceKind.Icon)
        }

        is EditorHints.TokenPicker -> {
            inner is TypeRef.Token
        }

        is EditorHints.StringList -> {
            inner is TypeRef.ListOf && inner.element is TypeRef.Str
        }
    }
}

/** The declared type as a person reads it: `Color`, `Dp?`, `Enum<ContentScale>`, `List<String>`. */
internal fun typeLabel(type: TypeRef): String =
    when (type) {
        is TypeRef.Bool -> "Bool"
        is TypeRef.Int32 -> "Int32"
        is TypeRef.Int64 -> "Int64"
        is TypeRef.Float32 -> "Float32"
        is TypeRef.Float64 -> "Float64"
        is TypeRef.Str -> "Str"
        is TypeRef.Color -> "Color"
        is TypeRef.Dp -> "Dp"
        is TypeRef.Sp -> "Sp"
        is TypeRef.Url -> "Url"
        is TypeRef.Nullable -> typeLabel(type.inner) + "?"
        is TypeRef.ListOf -> "List<${typeLabel(type.element)}>"
        is TypeRef.MapOf -> "Map<String, ${typeLabel(type.value)}>"
        is TypeRef.Enum -> "Enum<${type.id.value}>"
        is TypeRef.Object -> "Object<${type.id.value}>"
        is TypeRef.Ref -> "Ref<${type.kind.name}>"
        is TypeRef.Token -> "Token<${type.kind.name}>"
        is TypeRef.Icon -> "Icon"
        is TypeRef.Dimension -> "Dimension"
    }
