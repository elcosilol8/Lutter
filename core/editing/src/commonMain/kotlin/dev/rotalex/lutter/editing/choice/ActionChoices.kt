package dev.rotalex.lutter.editing.choice

import dev.rotalex.lutter.model.action.ActionSequence
import dev.rotalex.lutter.model.action.ActionStep
import dev.rotalex.lutter.model.doc.Page
import dev.rotalex.lutter.model.doc.UiDocument
import dev.rotalex.lutter.model.expr.Expr
import dev.rotalex.lutter.model.expr.PropertyValue
import dev.rotalex.lutter.model.expr.RefTarget
import dev.rotalex.lutter.model.ids.ActionId
import dev.rotalex.lutter.model.ids.BranchName
import dev.rotalex.lutter.model.ids.NodeId
import dev.rotalex.lutter.model.ids.PropertyKey
import dev.rotalex.lutter.model.ids.StateId
import dev.rotalex.lutter.model.type.RefKind
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.Value
import dev.rotalex.lutter.schema.SchemaView
import dev.rotalex.lutter.schema.action.ActionSpec
import dev.rotalex.lutter.schema.action.ArgRule
import dev.rotalex.lutter.schema.action.ArgShape
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.modifier.ModifierSpec
import dev.rotalex.lutter.schema.presentation.friendlyLabel
import dev.rotalex.lutter.schema.presentation.label
import dev.rotalex.lutter.schema.types.TypeSpec

/**
 * Every action the schema declares, as a friendly choice with its fields already resolved.
 *
 * A handler picker answers "what should happen when this is tapped" in plain words, then
 * asks only the questions that action actually has: which page, which remembered value,
 * what words. Those questions are facts about the [ActionSpec] and the document, so they
 * are resolved here: typed parameters reuse the property-choice derivation, a state
 * reference offers the writable remembered values in scope, a page reference offers the
 * document's pages by name, and a target value is typed by whichever declaration the
 * sibling state field names. No action id is named here; a plugin action declaring the
 * same shapes gets the same fields.

 *
 What one action field asks for. */
public enum class ActionFieldKind {
    /** A typed value, edited through its property choice. */
    Value,

    /** A remembered value to write, picked from the writable ones in scope. */
    RememberedValue,

    /** A page to open, picked by name. */
    Page,

    /** A value typed by the declaration the sibling remembered-value field names. */
    NewValue,

    /** One element of the list the sibling remembered-value field names. */
    ListItem,

    /** Arguments typed position by position by a host declaration; edited as expressions. */
    HostArguments,
}

/** One question an action asks, with its options derived from the schema and document. */
public class ActionFieldChoice(
    /** The argument key a commit writes. */
    public val key: PropertyKey,
    /** The plain-words label. */
    public val label: String,
    /** What the field asks for. */
    public val kind: ActionFieldKind,
    /** Whether the step is incomplete without this field. */
    public val required: Boolean,
    /** The help text the spec declares, empty when it says nothing. */
    public val doc: String,
    /** The typed choice, when the field is a typed value; else null. */
    public val property: PropertyChoice?,
    /** Pickable options, each carrying the exact value selecting it writes. */
    public val options: List<ValueOption>,
)

/** One branch an action accepts, with its plain-words heading. */
public class BranchChoice(
    /** The branch name steps write. */
    public val name: BranchName,
    /** The plain-words heading. */
    public val label: String,
    /** Whether the step is incomplete without this branch. */
    public val required: Boolean,
    /** The help text the spec declares, empty when it says nothing. */
    public val doc: String,
)

/**
 * One action as a picker offers it: plain words, its fields, its branches, and the seed
 * step inserting it writes before any field is filled.
 */
public class ActionChoice(
    /** The action id steps name. */
    public val id: ActionId,
    /** The plain-words label: the declared display name, or one derived from the id. */
    public val label: String,
    /** The spec's description, in plain words. */
    public val description: String,
    /** The questions this action asks, in declaration order. */
    public val fields: List<ActionFieldChoice>,
    /** The branches this action accepts, in declaration order. */
    public val branches: List<BranchChoice>,
    /** The step inserting this choice writes, seeded from field defaults. */
    public val seedStep: ActionStep,
)

/**
 * Every registered action as a friendly choice for a handler on [node], in registry order.
 * Remembered-value options are the writable values in that node's scope, so a choice can
 * never offer writing a derived or host-supplied value.
 */
public fun <F : Any> actionChoices(
    document: UiDocument,
    schema: SchemaView<ComponentSpec, ModifierSpec, ActionSpec, F, TypeSpec>,
    node: NodeId,
): List<ActionChoice> {
    val writable: List<StateChoice> =
        stateChoices(document, node).filter { it.writable }
    return schema.actions.all().map { spec: ActionSpec ->
        val fields: List<ActionFieldChoice> =
            spec.params.map { param: PropertySpec<*> ->
                paramField(document, schema, param)
            } + spec.argRules.map { rule: ArgRule -> ruleField(rule, writable) }
        ActionChoice(
            id = spec.id,
            label = spec.label,
            description = spec.metadata.description,
            fields = fields,
            branches =
                spec.branches.map { branch ->
                    BranchChoice(
                        name = branch.name,
                        label = branch.label,
                        required = branch.required,
                        doc = branch.doc,
                    )
                },
            seedStep =
                ActionStep(
                    action = spec.id,
                    args =
                        fields
                            .mapNotNull { field: ActionFieldChoice ->
                                seedArg(field)?.let { field.key to it }
                            }.toMap(),
                    branches =
                        spec.branches
                            .filter { it.required }
                            .associate { it.name to ActionSequence(emptyList()) },
                ),
        )
    }
}

private fun <F : Any> paramField(
    document: UiDocument,
    schema: SchemaView<ComponentSpec, ModifierSpec, ActionSpec, F, TypeSpec>,
    param: PropertySpec<*>,
): ActionFieldChoice {
    val type: TypeRef = unwrapNullable(param.type)
    if (type is TypeRef.Ref && type.kind == RefKind.Page) {
        return ActionFieldChoice(
            key = param.key,
            label = param.label,
            kind = ActionFieldKind.Page,
            required = param.required,
            doc = param.doc,
            property = null,
            options =
                document.pages.values.map { page: Page ->
                    ValueOption(
                        Value.Ref(RefKind.Page, page.id.value),
                        friendlyLabel(page.name) +
                            if (page.params.any { it.required }) " (needs extra info)" else "",
                    )
                },
        )
    }
    return ActionFieldChoice(
        key = param.key,
        label = param.label,
        kind = ActionFieldKind.Value,
        required = param.required,
        doc = param.doc,
        property = propertyChoice(document, schema, param, null),
        options = emptyList(),
    )
}

private fun ruleField(
    rule: ArgRule,
    writable: List<StateChoice>,
): ActionFieldChoice {
    val kind: ActionFieldKind =
        when (rule.shape) {
            ArgShape.StateRef -> ActionFieldKind.RememberedValue
            ArgShape.TargetValue -> ActionFieldKind.NewValue
            ArgShape.ElementValue -> ActionFieldKind.ListItem
            is ArgShape.Positional -> ActionFieldKind.HostArguments
        }
    val options: List<ValueOption> =
        when (rule.shape) {
            ArgShape.StateRef -> {
                writable.map { state: StateChoice ->
                    ValueOption(
                        value = Value.Str(state.decl.id.value),
                        label = state.label + " (" + state.typeLabel + ")",
                        source = state.scope.name,
                    )
                }
            }

            else -> {
                emptyList()
            }
        }
    return ActionFieldChoice(
        key = rule.key,
        label = rule.label,
        kind = kind,
        required = rule.required,
        doc = rule.doc,
        property = null,
        options = options,
    )
}

private fun seedArg(field: ActionFieldChoice): PropertyValue? =
    when (field.kind) {
        ActionFieldKind.Value -> {
            field.property
                ?.seed
                ?.takeIf { field.required }
                ?.let { PropertyValue.Const(it) }
        }

        ActionFieldKind.Page -> {
            field.options
                .firstOrNull()
                ?.takeIf { field.required }
                ?.let { PropertyValue.Const(it.value) }
        }

        else -> {
            null
        }
    }

/**
 * The exact argument value picking [option] for a remembered-value [field] writes: a
 * reference to the declaration, never its current value, because writing back what a value
 * already holds is not a write. Null for a field that is not a remembered-value pick.
 */
public fun rememberedValueArg(
    field: ActionFieldChoice,
    option: ValueOption,
): PropertyValue? {
    if (field.kind != ActionFieldKind.RememberedValue) return null
    val id: String = (option.value as? Value.Str)?.v ?: return null
    return PropertyValue.Computed(
        Expr.Ref(RefTarget.State(StateId(id))),
    )
}
