package dev.rotalex.lutter.editor

import dev.rotalex.lutter.model.doc.ExternalStateDecl
import dev.rotalex.lutter.model.doc.HostFunctionDecl
import dev.rotalex.lutter.model.doc.Page
import dev.rotalex.lutter.model.doc.ParamDecl
import dev.rotalex.lutter.model.doc.StateDecl
import dev.rotalex.lutter.model.doc.UiDocument
import dev.rotalex.lutter.model.expr.Expr
import dev.rotalex.lutter.model.expr.PropertyValue
import dev.rotalex.lutter.model.ids.NodeId
import dev.rotalex.lutter.model.ids.ParamName
import dev.rotalex.lutter.model.ids.StateId
import dev.rotalex.lutter.model.index.DocumentIndex
import dev.rotalex.lutter.model.index.NodeOwner
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.Value

/**
 * The state panel's arithmetic: the rows it draws, the ids it mints, and the page it edits.
 *
 * ### Why this is a file and not four expressions inside the pane
 *
 * The pane can only be tested through a host, and a host test that drove the state panel by
 * clicking would be asserting the same four rules through a 320dp phone with no unit of its
 * own to fail in. Everything here is a pure function of a document and a selection, so
 * `:shared`'s `commonTest` can pin it directly — the same split D37 made for geometry.
 *
 * ### The page a declaration belongs to
 *
 * puts state at three scopes, and this panel edits the page's. Which page is not a
 * separate selection: it is the page that owns the selected node, because that is the page the
 * author is looking at, and asking them to pick it again would let the panel and the canvas
 * disagree about which screen is being edited. With nothing selected the first page is the
 * answer — a document has at least one, and an empty panel would be a state list nobody can
 * reach.
 */
internal object StateEditor {
    /**
     * The types a new declaration may have.
     *
     * Not every [TypeRef]: a declaration the panel creates needs an *opening value* that
     * `PropertyText` can spell, and the arms of `Value` are the bound. `Bool`, `Int32`, `Int64`,
     * `Float64`, `Str`, `Color` and `Dp` all have one and all round-trip through
     * `ExprParser`/`ExprPrinter`; `Float32` is left out because its printed form carries an `f`
     * the parser reads back as the same type — legal, but a spelling nobody types — and the
     * composite arms (`ListOf`, `MapOf`, `Object`, `Nullable`) are declarations the DSL spells
     * rather than a picker. A type outside this list is still editable: the panel renders the
     * one the document holds, it just cannot create one.
     */
    val types: List<TypeRef> =
        listOf(
            TypeRef.Bool,
            TypeRef.Int32,
            TypeRef.Int64,
            TypeRef.Float64,
            TypeRef.Str,
            TypeRef.Color,
            TypeRef.Dp,
        )

    /** What one declaration looks like as a row. */
    data class Row(
        /** The declaration itself, which the panel copies a field out of and writes back. */
        val decl: StateDecl,
        /** The type's document spelling (`serialTag`), which is the word the DSL uses too. */
        val typeLabel: String,
        /** The opening value as the field shows it; empty when the declaration has none. */
        val initialText: String,
        /** Where the value comes from; decides which field the row edits. */
        val source: StateSource,
        /** The derived expression as the field shows it; empty unless [source] is calculated. */
        val derivedText: String,
    )

    /** [states] as rows, in declaration order — the order the generated properties keep. */
    fun rows(states: List<StateDecl>): List<Row> =
        states.map { decl ->
            Row(
                decl = decl,
                typeLabel = decl.type.serialTag,
                initialText = decl.initial?.let { text(it) }.orEmpty(),
                source = sourceOf(decl),
                derivedText = decl.derived?.let { PropertyText.of(PropertyValue.Computed(it)) }.orEmpty(),
            )
        }

    /** The literal [value] prints as, through the same printer every property field uses. */
    fun text(value: Value): String = PropertyText.of(PropertyValue.Const(value))

    /**
     * The page whose state the panel edits, or `null` for a document with no pages at all.
     *
     * The selection's owner wins; the first page is the fallback, and [ownsSelection] is what
     * lets the panel say which of the two it is showing so a declaration is never edited under
     * a heading that names the wrong screen.
     */
    fun page(
        document: UiDocument,
        selected: NodeId?,
    ): Page? {
        val resolved: Page? =
            selected
                ?.let { DocumentIndex(document).ownerOf(it) }
                ?.let { owner ->
                    when (owner) {
                        is NodeOwner.Page -> document.pages[owner.id]
                        is NodeOwner.Component -> null
                    }
                }
        return resolved ?: document.pages.values.firstOrNull()
    }

    /** Whether [page] is the selection's own page rather than the fallback. */
    fun ownsSelection(
        document: UiDocument,
        selected: NodeId?,
        page: Page,
    ): Boolean =
        selected
            ?.let { DocumentIndex(document).ownerOf(it) }
            ?.let { it is NodeOwner.Page && it.id == page.id }
            ?: false

    /**
     * An id derived from [name] that no declaration in [taken] holds.
     *
     * The prefix is the document's own: `s_count`, matching what the DSL fixtures spell and
     * what `RefTarget.State` addresses. A derived id is not an identity in sense — the
     * editor mints it once, the declaration keeps it across a rename — but it has to be unique
     * because a second `PutState` under an id the page holds would replace the wrong
     * declaration rather than add one, so a collision is suffixed rather than trusted.
     */
    fun freshId(
        name: String,
        taken: Collection<StateId>,
    ): StateId {
        val stem: String = "s_" + name.filter { it.isLetterOrDigit() || it == '_' }.ifEmpty { "state" }
        var candidate = stem
        var suffix = 2
        while (taken.any { it.value == candidate }) {
            candidate = stem + "_" + suffix
            suffix += 1
        }
        return StateId(candidate)
    }
}

/**
 * What a commit from a declaration's opening-value field means.
 *
 * Three arms, and the third is why this is not a [PropertyEdit]: blank is legal for a state —
 * a declaration with no opening value is a real one — while it is not for a property, whose
 * clear has its own command. And a *computed* opening value is not an opening value at all: it
 * is a `derived` declaration, which is a different field with different semantics, so the
 * panel refuses it here rather than writing something `PropertyValue.Const` cannot hold.
 */
internal sealed interface InitialEdit {
    /** A literal to write into `initial`. */
    data class Literal(
        val value: Value,
    ) : InitialEdit

    /** The field is blank: the declaration keeps no opening value. */
    data object Absent : InitialEdit

    /** The text is not a literal, with the reason to show in the field. */
    data class Unparseable(
        val message: String,
    ) : InitialEdit
}

/**
 * [text] as an opening value.
 *
 * The literal path is `PropertyText`'s, so the state panel and the inspector accept exactly the
 * same spelling of `true`, `8` and `"Alpha"` — one parser, not two that agree today.
 */
internal fun initialEdit(text: String): InitialEdit {
    if (text.isBlank()) return InitialEdit.Absent
    return when (val parsed = PropertyText.apply(text)) {
        is PropertyEdit.Unparseable -> {
            InitialEdit.Unparseable(parsed.message)
        }

        is PropertyEdit.Value -> {
            when (val value = parsed.value) {
                is PropertyValue.Const -> {
                    InitialEdit.Literal(value.value)
                }

                is PropertyValue.Computed -> {
                    InitialEdit.Unparseable(
                        "an opening value is a literal; a computed value is a derived state",
                    )
                }
            }
        }
    }
}

/** Where a declaration's value comes from, in the words the panel offers. */
internal enum class StateSource {
    /** Held here, starting from an opening value. */
    Held,

    /** Calculated from other values by an expression. */
    Calculated,

    /** Supplied by the app through a named adapter stream. */
    FromApp,
}

/** [decl]'s source: an adapter wins, then a derived expression, else it is held. */
internal fun sourceOf(decl: StateDecl): StateSource =
    when {
        decl.external != null -> StateSource.FromApp
        decl.derived != null -> StateSource.Calculated
        else -> StateSource.Held
    }

/** What a commit from a calculated declaration's expression field means. */
internal sealed interface DerivedEdit {
    /** An expression to write into `derived`. */
    data class Expression(
        val expr: Expr,
    ) : DerivedEdit

    /** The text is blank or not an expression; nothing is written. */
    data class Unparseable(
        val message: String,
    ) : DerivedEdit
}

/**
 * [text] as a derived expression. A bare literal is refused: a constant is an opening
 * value, and storing it as derived would make the declaration read-only for no reason.
 */
internal fun derivedEdit(text: String): DerivedEdit {
    if (text.isBlank()) return DerivedEdit.Unparseable("a calculated value needs an expression")
    return when (val parsed = PropertyText.apply(text)) {
        is PropertyEdit.Unparseable -> {
            DerivedEdit.Unparseable(parsed.message)
        }

        is PropertyEdit.Value -> {
            when (val value = parsed.value) {
                is PropertyValue.Computed -> {
                    DerivedEdit.Expression(value.expr)
                }

                is PropertyValue.Const -> {
                    DerivedEdit.Unparseable("that is a fixed value; use an opening value instead")
                }
            }
        }
    }
}

/**
 * A new declaration from the add form, or the reason it cannot be made.
 *
 * Exactly one producer is written: held and from-app carry the opening value (an adapter
 * stream needs one before its first emission), calculated carries the expression and no
 * opening value, so the panel can never mint the two-producer document the model refuses.
 */
internal fun stateDeclDraft(
    id: StateId,
    name: String,
    type: TypeRef,
    source: StateSource,
    initialText: String,
    derivedText: String,
    adapter: String,
): Result<StateDecl> {
    val opening: Value? =
        when (val parsed = initialEdit(initialText)) {
            is InitialEdit.Literal -> parsed.value
            InitialEdit.Absent -> null
            is InitialEdit.Unparseable -> return Result.failure(IllegalArgumentException(parsed.message))
        }
    return when (source) {
        StateSource.Held -> {
            Result.success(StateDecl(id = id, name = name, type = type, initial = opening))
        }

        StateSource.Calculated -> {
            when (val parsed = derivedEdit(derivedText)) {
                is DerivedEdit.Expression -> {
                    Result.success(StateDecl(id = id, name = name, type = type, derived = parsed.expr))
                }

                is DerivedEdit.Unparseable -> {
                    Result.failure(IllegalArgumentException(parsed.message))
                }
            }
        }

        StateSource.FromApp -> {
            val trimmed = adapter.trim()
            if (trimmed.isEmpty()) {
                Result.failure(IllegalArgumentException("a value from the app needs the adapter name"))
            } else {
                Result.success(
                    StateDecl(
                        id = id,
                        name = name,
                        type = type,
                        initial = opening,
                        external = ExternalStateDecl(trimmed),
                    ),
                )
            }
        }
    }
}

/**
 * A host-function declaration from the dependency form, or the reason it cannot be made.
 *
 * [paramsText] is `name:type` pairs separated by commas, the type spelled as the panel's
 * type picker spells it (`i32`, `str`, `bool`, …); blank means no inputs. Parsing lives
 * here, not in the pane, so a bad pair is a message beside the form and never a half-made
 * declaration dispatched to the document.
 */
internal fun hostFunctionDraft(
    name: String,
    paramsText: String,
    returns: TypeRef?,
    suspend: Boolean,
): Result<HostFunctionDecl> {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) {
        return Result.failure(IllegalArgumentException("a host function needs a name"))
    }
    val params = mutableListOf<ParamDecl>()
    for (pair in paramsText.split(',').map { it.trim() }.filter { it.isNotEmpty() }) {
        val parts = pair.split(':').map { it.trim() }
        if (parts.size != 2 || parts[0].isEmpty() || parts[1].isEmpty()) {
            return Result.failure(
                IllegalArgumentException("inputs read as name:type, for example count:i32, label:str"),
            )
        }
        val type =
            StateEditor.types.firstOrNull { it.serialTag == parts[1] }
                ?: return Result.failure(
                    IllegalArgumentException(
                        "unknown input type '${parts[1]}'; use one of " +
                            StateEditor.types.joinToString(", ") { it.serialTag },
                    ),
                )
        val paramName =
            runCatching { ParamName(parts[0]) }.getOrNull()
                ?: return Result.failure(IllegalArgumentException("'${parts[0]}' is not a usable input name"))
        if (params.any { it.name == paramName }) {
            return Result.failure(IllegalArgumentException("input '${parts[0]}' is listed twice"))
        }
        params += ParamDecl(paramName, type)
    }
    return Result.success(HostFunctionDecl(trimmed, params, returns, suspend))
}
