package dev.rotalex.lutter.editing.choice

import dev.rotalex.lutter.model.doc.HostFunctionDecl
import dev.rotalex.lutter.model.doc.Persistence
import dev.rotalex.lutter.model.doc.StateDecl
import dev.rotalex.lutter.model.doc.UiDocument
import dev.rotalex.lutter.model.expr.Expr
import dev.rotalex.lutter.model.expr.PropertyValue
import dev.rotalex.lutter.model.expr.RefTarget
import dev.rotalex.lutter.model.ids.FunctionId
import dev.rotalex.lutter.model.ids.NodeId
import dev.rotalex.lutter.model.ids.ParamName
import dev.rotalex.lutter.model.index.DocumentIndex
import dev.rotalex.lutter.model.index.NodeOwner
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.schema.presentation.friendlyIdLabel
import dev.rotalex.lutter.schema.presentation.friendlyLabel
import dev.rotalex.lutter.schema.presentation.friendlyName

/**
 * The state, ViewModel and dependency choices a property can bind to, derived from the
 * document.
 *
 * A document remembers values at three scopes — the app, the page a node sits on, and the
 * document component that owns it — and a page's remembered values are exactly what
 * generated code holds in that page's state holder or ViewModel. The editor's question is
 * never "which ViewModel class" but "which remembered value may this property read, and may
 * an action write it back". That is answered here from the declarations themselves: scope
 * from the node's owner, writability from how the declaration gets its value (held values
 * are writable; derived and host-supplied ones are read-only, because two producers for one
 * value is a document that has not decided), and type fit from the declared types.
 *
 * Host functions are the document's dependencies: values the embedding application supplies.
 * They are offered as bindings only when they take no arguments and return a fitting type,
 * because a call with arguments is an expression somebody composes, not a pick from a list.
 * Page and component inputs are offered the same way. Nothing here names a dependency
 * framework; how generated code injects the host is a codegen strategy, not a document fact.

 *
 Where one remembered value lives, in the words a surface shows. */
public enum class StateScope {
    /** Remembered for the whole app. */
    App,

    /** Remembered for one page; generated code holds it in the page's state holder. */
    Page,

    /** Remembered inside one document component instance. */
    Component,
}

/** How one declaration gets its value, which is what decides whether it can be written. */
public enum class StateSource {
    /** Held by the document, starting from its opening value. Writable. */
    Held,

    /** Computed from an expression. Read-only. */
    Derived,

    /** Supplied by the embedding application as a stream. Read-only. */
    FromApp,
}

/** One remembered value as a surface lists it: its declaration, scope, source and words. */
public class StateChoice(
    /** The declaration itself; edits copy a field out of it and write it back. */
    public val decl: StateDecl,
    /** Where the value lives. */
    public val scope: StateScope,
    /** How the value is produced. */
    public val source: StateSource,
    /** The plain-words label, derived from the declaration name. */
    public val label: String,
    /** What its type is called in plain words. */
    public val typeLabel: String,
) {
    /** Whether an action may write this value: held values only. */
    public val writable: Boolean get() = source == StateSource.Held

    /** Whether the value survives a configuration change through the saveable store. */
    public val survivesRotation: Boolean get() = decl.persistence == Persistence.Saveable

    /** The exact value binding a property to this declaration writes. */
    public val binding: PropertyValue
        get() = PropertyValue.Computed(Expr.Ref(RefTarget.State(decl.id)))
}

/** What one binding choice reads from. */
public enum class BindingSource {
    /** A remembered value, at app, page or component scope. */
    State,

    /** An input the page or component was given. */
    Input,

    /** A value the embedding application supplies through a host function. */
    FromApp,
}

/**
 * One value a property may read instead of holding a literal: the words to show, where it
 * comes from, whether it can be written back, and the exact computed value a commit writes.
 */
public class BindingChoice(
    /** The plain-words label. */
    public val label: String,
    /** Where the value comes from. */
    public val source: BindingSource,
    /** The scope, when the source is a remembered value; else null. */
    public val scope: StateScope?,
    /** What its type is called in plain words. */
    public val typeLabel: String,
    /** Whether an action may write this value back. */
    public val writable: Boolean,
    /** The exact computed value binding the property writes. */
    public val value: PropertyValue,
)

/**
 * Every remembered value in scope for [node]: the app's, then its owner's — the page's or
 * the component's — each in declaration order. A node no root reaches still sees the app's.
 */
public fun stateChoices(
    document: UiDocument,
    node: NodeId,
): List<StateChoice> {
    val choices: MutableList<StateChoice> = mutableListOf()
    choices += document.appState.map { stateChoice(it, StateScope.App) }
    when (val owner: NodeOwner? = DocumentIndex(document).ownerOf(node)) {
        is NodeOwner.Page -> {
            document.pages[owner.id]?.state?.let { states: List<StateDecl> ->
                choices += states.map { stateChoice(it, StateScope.Page) }
            }
        }

        is NodeOwner.Component -> {
            document.components[owner.id]?.state?.let { states: List<StateDecl> ->
                choices += states.map { stateChoice(it, StateScope.Component) }
            }
        }

        null -> {}
    }
    return choices
}

/**
 * Every value a property of type [type] on [node] may bind to: remembered values in scope,
 * the owner's inputs, and argument-free host functions returning a fitting type. A value
 * whose type does not fit is not offered at all, so a pick from this list can never write
 * a binding analysis would refuse for its type.
 */
public fun bindingChoices(
    document: UiDocument,
    node: NodeId,
    type: TypeRef,
): List<BindingChoice> {
    val choices: MutableList<BindingChoice> = mutableListOf()
    choices +=
        stateChoices(document, node)
            .filter { isAssignable(type, it.decl.type) }
            .map { state: StateChoice ->
                BindingChoice(
                    label = state.label,
                    source = BindingSource.State,
                    scope = state.scope,
                    typeLabel = state.typeLabel,
                    writable = state.writable,
                    value = state.binding,
                )
            }
    val inputs: List<Pair<String, TypeRef>> =
        when (
            val owner: NodeOwner? =
                DocumentIndex(document).ownerOf(node)
        ) {
            is NodeOwner.Page -> {
                document.pages[owner.id]?.params?.map { it.name.value to it.type } ?: emptyList()
            }

            is NodeOwner.Component -> {
                document.components[owner.id]?.params?.map { it.name.value to it.type }
                    ?: emptyList()
            }

            null -> {
                emptyList()
            }
        }
    choices +=
        inputs
            .filter { (_, inputType: TypeRef) -> isAssignable(type, inputType) }
            .map { (name: String, inputType: TypeRef) ->
                BindingChoice(
                    label = friendlyLabel(name),
                    source = BindingSource.Input,
                    scope = null,
                    typeLabel = inputType.friendlyName,
                    writable = false,
                    value =
                        PropertyValue.Computed(
                            Expr.Ref(RefTarget.Param(ParamName(name))),
                        ),
                )
            }
    choices +=
        document.hostFunctions
            .filter { function: HostFunctionDecl ->
                function.params.isEmpty() &&
                    function.returns?.let { isAssignable(type, it) } == true
            }.map { function: HostFunctionDecl ->
                BindingChoice(
                    label = friendlyIdLabel(function.name),
                    source = BindingSource.FromApp,
                    scope = null,
                    typeLabel = function.returns?.friendlyName ?: "",
                    writable = false,
                    value =
                        PropertyValue.Computed(
                            Expr.Call(FunctionId(function.name), emptyList()),
                        ),
                )
            }
    return choices
}

/**
 * Whether a value of type [found] may fill a position declared [expected]: the same type,
 * a non-empty value into a may-be-empty position, and the same rule inside lists and named
 * values. There is no implicit number conversion, so a whole number never fills a decimal
 * position by being offered here.
 */
public fun isAssignable(
    expected: TypeRef,
    found: TypeRef,
): Boolean =
    when {
        expected == found -> {
            true
        }

        expected is TypeRef.Nullable -> {
            isAssignable(expected.inner, found)
        }

        expected is TypeRef.ListOf && found is TypeRef.ListOf -> {
            isAssignable(expected.element, found.element)
        }

        expected is TypeRef.MapOf && found is TypeRef.MapOf -> {
            isAssignable(expected.value, found.value)
        }

        else -> {
            false
        }
    }

private fun stateChoice(
    decl: StateDecl,
    scope: StateScope,
): StateChoice =
    StateChoice(
        decl = decl,
        scope = scope,
        source =
            when {
                decl.external != null -> StateSource.FromApp
                decl.derived != null -> StateSource.Derived
                else -> StateSource.Held
            },
        label = friendlyLabel(decl.name),
        typeLabel = decl.type.friendlyName,
    )
