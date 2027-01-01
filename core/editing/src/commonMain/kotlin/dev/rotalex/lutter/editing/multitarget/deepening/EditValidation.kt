package dev.rotalex.lutter.editing.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Severity of an edit-time validation problem.
 */
public enum class EdProblemSeverity {
    INFO,
    WARNING,
    ERROR,
}

/**
 * One edit-time problem attached to a node, shown inline in the editor
 * before the document ever reaches analysis or generation.
 */
public data class EdProblem(
    val code: String,
    val severity: EdProblemSeverity,
    val message: String,
    val nodeId: MtId? = null,
    val propName: String? = null,
)

/**
 * Edit-time validation rules: structural invariants, property types and
 * ranges from the editor catalog, and naming conventions. These run on
 * every keystroke, so each rule is a single tree pass.
 */
public object EdValidation {
    private val knownKinds =
        setOf(
            "Column",
            "Row",
            "Box",
            "Text",
            "Button",
            "Image",
            "Icon",
            "TextField",
            "Switch",
            "Checkbox",
            "Slider",
            "Card",
            "List",
            "ListItem",
            "TopBar",
            "BottomBar",
            "Tabs",
            "Chip",
            "Fab",
            "Dialog",
            "Spacer",
            "Divider",
            "Progress",
            "Avatar",
            "Badge",
            "Scaffold",
            "Scroll",
            "Grid",
            "ComponentInstance",
            "Conditional",
            "Repeat",
        )

    private val leafKinds =
        setOf(
            "Text",
            "Button",
            "Image",
            "Icon",
            "TextField",
            "Switch",
            "Checkbox",
            "Slider",
            "Chip",
            "Fab",
            "Spacer",
            "Divider",
            "Progress",
            "Avatar",
            "Badge",
        )

    /**
     * Validates a whole tree, returning every problem found.
     */
    public fun validate(tree: MtNode): List<EdProblem> {
        val problems = mutableListOf<EdProblem>()
        val seenIds = mutableSetOf<MtId>()

        fun walk(
            node: MtNode,
            depth: Int,
        ) {
            if (!seenIds.add(node.id)) {
                problems.add(
                    EdProblem(
                        "duplicate-id",
                        EdProblemSeverity.ERROR,
                        "Duplicate node id " + node.id.value,
                        node.id,
                    ),
                )
            }
            if (node.kind !in knownKinds) {
                problems.add(
                    EdProblem(
                        "unknown-kind",
                        EdProblemSeverity.WARNING,
                        "Unknown kind " + node.kind,
                        node.id,
                    ),
                )
            }
            if (node.kind in leafKinds && node.children.isNotEmpty()) {
                problems.add(
                    EdProblem(
                        "leaf-with-children",
                        EdProblemSeverity.WARNING,
                        node.kind + " should not have children",
                        node.id,
                    ),
                )
            }
            if (depth > 24) {
                problems.add(
                    EdProblem(
                        "excessive-depth",
                        EdProblemSeverity.WARNING,
                        "Nesting depth " + depth + " at " + node.kind,
                        node.id,
                    ),
                )
            }
            val propNames = node.props.map { it.name }
            if (propNames.size != propNames.distinct().size) {
                problems.add(
                    EdProblem(
                        "duplicate-prop",
                        EdProblemSeverity.ERROR,
                        "Duplicate property on " + node.kind,
                        node.id,
                    ),
                )
            }
            for (prop in node.props) {
                val spec = EdPropEditors.spec(prop.name)
                if (EdPropEditors.isKnown(prop.name)) {
                    val error = spec.validate(prop.value)
                    if (error != null) {
                        problems.add(
                            EdProblem(
                                "prop-value",
                                EdProblemSeverity.ERROR,
                                error,
                                node.id,
                                prop.name,
                            ),
                        )
                    }
                }
                val value = prop.value
                if (value is MtValue.Number &&
                    (
                        value.value.isNaN() ||
                            value.value.isInfinite()
                    )
                ) {
                    problems.add(
                        EdProblem(
                            "prop-not-finite",
                            EdProblemSeverity.ERROR,
                            prop.name + " is not a finite number",
                            node.id,
                            prop.name,
                        ),
                    )
                }
                if (value is MtValue.Text && value.value.length > 10000) {
                    problems.add(
                        EdProblem(
                            "prop-text-huge",
                            EdProblemSeverity.WARNING,
                            prop.name + " text is " + value.value.length +
                                " characters",
                            node.id,
                            prop.name,
                        ),
                    )
                }
            }
            validateKindSpecific(node, problems)
            node.children.forEach { walk(it, depth + 1) }
        }
        walk(tree, 0)
        return problems
    }

    private fun validateKindSpecific(
        node: MtNode,
        problems: MutableList<EdProblem>,
    ) {
        when (node.kind) {
            "Slider" -> {
                val min = (node.prop("min") as? MtValue.Number)?.value
                val max = (node.prop("max") as? MtValue.Number)?.value
                val value = (node.prop("value") as? MtValue.Number)?.value
                if (min != null && max != null && min >= max) {
                    problems.add(
                        EdProblem(
                            "slider-range",
                            EdProblemSeverity.ERROR,
                            "Slider min must be below max",
                            node.id,
                            "min",
                        ),
                    )
                }
                if (value != null &&
                    min != null &&
                    max != null &&
                    (value < min || value > max)
                ) {
                    problems.add(
                        EdProblem(
                            "slider-value",
                            EdProblemSeverity.WARNING,
                            "Slider value outside its range",
                            node.id,
                            "value",
                        ),
                    )
                }
            }

            "Grid" -> {
                val columns = (node.prop("columns") as? MtValue.Number)?.value
                if (columns != null && columns < 1.0) {
                    problems.add(
                        EdProblem(
                            "grid-columns",
                            EdProblemSeverity.ERROR,
                            "Grid needs at least one column",
                            node.id,
                            "columns",
                        ),
                    )
                }
            }

            "ComponentInstance" -> {
                if (node.textProp("component").isEmpty()) {
                    problems.add(
                        EdProblem(
                            "instance-no-component",
                            EdProblemSeverity.ERROR,
                            "Component instance names no component",
                            node.id,
                            "component",
                        ),
                    )
                }
            }

            "Image" -> {
                if (node.textProp("src").isEmpty() &&
                    node.prop("src") !is MtValue.Binding
                ) {
                    problems.add(
                        EdProblem(
                            "image-no-src",
                            EdProblemSeverity.WARNING,
                            "Image has no source",
                            node.id,
                            "src",
                        ),
                    )
                }
            }

            "Text" -> {
                if (node.prop("text") == null) {
                    problems.add(
                        EdProblem(
                            "text-empty",
                            EdProblemSeverity.INFO,
                            "Text node has no text",
                            node.id,
                            "text",
                        ),
                    )
                }
            }

            "Repeat" -> {
                if (node.prop("items") == null) {
                    problems.add(
                        EdProblem(
                            "repeat-no-items",
                            EdProblemSeverity.WARNING,
                            "Repeat binds no items",
                            node.id,
                            "items",
                        ),
                    )
                }
            }

            "Conditional" -> {
                if (node.prop("condition") == null) {
                    problems.add(
                        EdProblem(
                            "conditional-no-condition",
                            EdProblemSeverity.WARNING,
                            "Conditional has no condition",
                            node.id,
                            "condition",
                        ),
                    )
                }
            }
        }
        val width = (node.prop("width") as? MtValue.Number)?.value
        val height = (node.prop("height") as? MtValue.Number)?.value
        if (width != null && width < 0.0) {
            problems.add(
                EdProblem(
                    "negative-size",
                    EdProblemSeverity.ERROR,
                    "Width is negative",
                    node.id,
                    "width",
                ),
            )
        }
        if (height != null && height < 0.0) {
            problems.add(
                EdProblem(
                    "negative-size",
                    EdProblemSeverity.ERROR,
                    "Height is negative",
                    node.id,
                    "height",
                ),
            )
        }
        val opacity = (node.prop("opacity") as? MtValue.Number)?.value
        if (opacity != null && (opacity < 0.0 || opacity > 1.0)) {
            problems.add(
                EdProblem(
                    "opacity-range",
                    EdProblemSeverity.ERROR,
                    "Opacity must be between 0 and 1",
                    node.id,
                    "opacity",
                ),
            )
        }
    }

    /**
     * Problems for one node only, for inspector inline display.
     */
    public fun validateNode(
        tree: MtNode,
        nodeId: MtId,
    ): List<EdProblem> = validate(tree).filter { it.nodeId == nodeId }

    /**
     * True when the tree has no error-severity problems.
     */
    public fun isValid(tree: MtNode): Boolean = validate(tree).none { it.severity == EdProblemSeverity.ERROR }

    /**
     * Problem counts by severity.
     */
    public fun countBySeverity(tree: MtNode): Map<EdProblemSeverity, Int> =
        EdProblemSeverity.entries.associateWith { severity ->
            validate(tree).count { it.severity == severity }
        }

    /**
     * Validates an operation before applying it: target existence is
     * checked by the algebra, here we check the resulting tree would stay
     * valid at error level.
     */
    public fun validateOp(
        tree: MtNode,
        op: EdOp,
    ): List<EdProblem> {
        val result = EdOps.apply(tree, EdOps.capture(tree, op))
        return when (result) {
            is EdOpResult.Rejected -> {
                listOf(
                    EdProblem(result.code, EdProblemSeverity.ERROR, result.message),
                )
            }

            is EdOpResult.Applied -> {
                validate(result.tree)
                    .filter { it.severity == EdProblemSeverity.ERROR }
            }
        }
    }
}

/**
 * Identifier naming rules and generation for new nodes.
 */
public object EdNaming {
    /**
     * True when [id] follows the editor identifier convention: lowercase
     * letters, digits and hyphens, starting with a letter.
     */
    public fun isConventional(id: String): Boolean {
        if (id.isEmpty() || id.length > 64) return false
        if (!id.first().isLowerCase()) return false
        return id.all { it.isLowerCase() || it.isDigit() || it == '-' }
    }

    /**
     * Slugifies free text into a conventional identifier.
     */
    public fun slugify(
        text: String,
        fallback: String = "node",
    ): String {
        val builder = StringBuilder()
        var lastDash = false
        for (ch in text.lowercase()) {
            when {
                ch.isLetterOrDigit() -> {
                    builder.append(ch)
                    lastDash = false
                }

                !lastDash && builder.isNotEmpty() -> {
                    builder.append('-')
                    lastDash = true
                }
            }
        }
        val cleaned = builder.toString().trim('-')
        return if (cleaned.isEmpty() || !cleaned.first().isLetter()) {
            fallback + if (cleaned.isEmpty()) "" else "-" + cleaned
        } else {
            cleaned
        }
    }

    /**
     * Unique identifier based on [base], suffixing a counter when taken.
     */
    public fun unique(
        base: String,
        taken: Set<MtId>,
    ): MtId {
        val takenValues = taken.map { it.value }.toSet()
        val slug = slugify(base)
        if (slug !in takenValues) return MtId(slug)
        var counter = 2
        while (slug + "-" + counter in takenValues) {
            counter += 1
        }
        return MtId(slug + "-" + counter)
    }

    /**
     * Suggested identifier for a new node of [kind] in [tree].
     */
    public fun suggestForKind(
        tree: MtNode,
        kind: String,
    ): MtId = unique(kind, EdTree.allIds(tree))

    /**
     * Display name for a node: label or text when present, else kind.
     */
    public fun displayName(node: MtNode): String {
        val label = node.textProp("label")
        if (label.isNotBlank()) return label
        val text = node.textProp("text")
        if (text.isNotBlank()) return text.take(40)
        val component = node.textProp("component")
        if (component.isNotBlank()) return component
        return node.kind
    }

    /**
     * Breadcrumb labels from the root to [nodeId].
     */
    public fun breadcrumb(
        tree: MtNode,
        nodeId: MtId,
    ): List<String> = EdTree.pathTo(tree, nodeId).map { displayName(it) }
}
