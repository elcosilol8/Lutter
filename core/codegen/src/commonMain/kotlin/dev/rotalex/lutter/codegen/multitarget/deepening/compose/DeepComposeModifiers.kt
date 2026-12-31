
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

/**
 * Modifier chain construction with canonical ordering and conflict detection.
 *
 * Modifier categories in the order they should appear in a chain.
 */
public enum class DeepModifierKind(
    public val rank: Int,
) {
    LAYOUT_SIZE(0),
    LAYOUT_WEIGHT(1),
    LAYOUT_OFFSET(2),
    LAYOUT_PADDING(3),
    DRAW_BACKGROUND(4),
    DRAW_BORDER(5),
    DRAW_CLIP(6),
    DRAW_SHADOW(7),
    DRAW_ALPHA(8),
    INPUT_CLICKABLE(9),
    INPUT_SCROLL(10),
    SEMANTICS(11),
    TEST_TAG(12),
    CUSTOM(13),
}

/** One modifier in a chain under construction. */
public data class DeepModifierPart(
    val kind: DeepModifierKind,
    val expression: String,
)

/**
 * Builder for modifier chains that keeps parts in canonical order.
 *
 * Modifier order is significant in Compose: padding before background paints a different
 * result than background before padding. The builder therefore sorts by category rank and
 * keeps insertion order inside one category, which makes chains deterministic and matches
 * the layout, then draw, then input reading order reviewers expect.
 */
public class DeepModifierBuilder {
    private val parts = mutableListOf<DeepModifierPart>()

    /** Adds a raw modifier expression in the given category. */
    public fun add(
        kind: DeepModifierKind,
        expression: String,
    ): DeepModifierBuilder {
        if (expression.isNotBlank()) parts += DeepModifierPart(kind, expression.trim())
        return this
    }

    /** Adds `fillMaxWidth` with an optional fraction. */
    public fun fillMaxWidth(fraction: Float = 1f): DeepModifierBuilder =
        add(
            DeepModifierKind.LAYOUT_SIZE,
            if (fraction == 1f) "fillMaxWidth()" else "fillMaxWidth(" + deepFloatLiteral(fraction) + ")",
        )

    /** Adds `fillMaxHeight` with an optional fraction. */
    public fun fillMaxHeight(fraction: Float = 1f): DeepModifierBuilder =
        add(
            DeepModifierKind.LAYOUT_SIZE,
            if (fraction == 1f) "fillMaxHeight()" else "fillMaxHeight(" + deepFloatLiteral(fraction) + ")",
        )

    /** Adds `fillMaxSize` with an optional fraction. */
    public fun fillMaxSize(fraction: Float = 1f): DeepModifierBuilder =
        add(
            DeepModifierKind.LAYOUT_SIZE,
            if (fraction == 1f) "fillMaxSize()" else "fillMaxSize(" + deepFloatLiteral(fraction) + ")",
        )

    /** Adds a fixed square size. */
    public fun size(sizeDp: Float): DeepModifierBuilder =
        add(DeepModifierKind.LAYOUT_SIZE, "size(" + deepDpLiteral(sizeDp) + ")")

    /** Adds fixed width and height, skipping zero dimensions. */
    public fun size(
        widthDp: Float,
        heightDp: Float,
    ): DeepModifierBuilder {
        if (widthDp > 0f) {
            add(DeepModifierKind.LAYOUT_SIZE, "width(" + deepDpLiteral(widthDp) + ")")
        }
        if (heightDp > 0f) {
            add(DeepModifierKind.LAYOUT_SIZE, "height(" + deepDpLiteral(heightDp) + ")")
        }
        return this
    }

    /** Adds minimum and maximum size constraints, skipping unset bounds. */
    public fun sizeIn(
        minWidthDp: Float = 0f,
        maxWidthDp: Float = 0f,
        minHeightDp: Float = 0f,
        maxHeightDp: Float = 0f,
    ): DeepModifierBuilder {
        val args = mutableListOf<String>()
        if (minWidthDp > 0f) args += "minWidth = " + deepDpLiteral(minWidthDp)
        if (maxWidthDp > 0f) args += "maxWidth = " + deepDpLiteral(maxWidthDp)
        if (minHeightDp > 0f) args += "minHeight = " + deepDpLiteral(minHeightDp)
        if (maxHeightDp > 0f) args += "maxHeight = " + deepDpLiteral(maxHeightDp)
        if (args.isNotEmpty()) {
            add(DeepModifierKind.LAYOUT_SIZE, "sizeIn(" + args.joinToString(", ") + ")")
        }
        return this
    }

    /** Adds an aspect ratio constraint. */
    public fun aspectRatio(ratio: Float): DeepModifierBuilder =
        add(DeepModifierKind.LAYOUT_SIZE, "aspectRatio(" + deepFloatLiteral(ratio) + ")")

    /** Adds a layout weight for row and column scopes. */
    public fun weight(
        weight: Float,
        fill: Boolean = true,
    ): DeepModifierBuilder =
        add(
            DeepModifierKind.LAYOUT_WEIGHT,
            if (fill) {
                "weight(" + deepFloatLiteral(weight) + ")"
            } else {
                "weight(" + deepFloatLiteral(weight) + ", fill = false)"
            },
        )

    /** Adds a layout offset. */
    public fun offset(
        xDp: Float,
        yDp: Float,
    ): DeepModifierBuilder =
        add(
            DeepModifierKind.LAYOUT_OFFSET,
            "offset(x = " + deepDpLiteral(xDp) + ", y = " + deepDpLiteral(yDp) + ")",
        )

    /** Adds uniform padding. */
    public fun padding(allDp: Float): DeepModifierBuilder =
        add(DeepModifierKind.LAYOUT_PADDING, "padding(" + deepDpLiteral(allDp) + ")")

    /** Adds horizontal and vertical padding, skipping zero axes. */
    public fun padding(
        horizontalDp: Float,
        verticalDp: Float,
    ): DeepModifierBuilder {
        val args = mutableListOf<String>()
        if (horizontalDp != 0f) args += "horizontal = " + deepDpLiteral(horizontalDp)
        if (verticalDp != 0f) args += "vertical = " + deepDpLiteral(verticalDp)
        if (args.isNotEmpty()) {
            add(DeepModifierKind.LAYOUT_PADDING, "padding(" + args.joinToString(", ") + ")")
        }
        return this
    }

    /** Adds per edge padding, skipping zero edges. */
    public fun padding(
        startDp: Float,
        topDp: Float,
        endDp: Float,
        bottomDp: Float,
    ): DeepModifierBuilder {
        val args = mutableListOf<String>()
        if (startDp != 0f) args += "start = " + deepDpLiteral(startDp)
        if (topDp != 0f) args += "top = " + deepDpLiteral(topDp)
        if (endDp != 0f) args += "end = " + deepDpLiteral(endDp)
        if (bottomDp != 0f) args += "bottom = " + deepDpLiteral(bottomDp)
        if (args.isNotEmpty()) {
            add(DeepModifierKind.LAYOUT_PADDING, "padding(" + args.joinToString(", ") + ")")
        }
        return this
    }

    /** Adds a background color, optionally clipped to a shape expression. */
    public fun background(
        colorExpression: String,
        shapeExpression: String = "",
    ): DeepModifierBuilder =
        add(
            DeepModifierKind.DRAW_BACKGROUND,
            if (shapeExpression.isEmpty()) {
                "background($colorExpression)"
            } else {
                "background($colorExpression, $shapeExpression)"
            },
        )

    /** Adds a border stroke. */
    public fun border(
        widthDp: Float,
        colorExpression: String,
        shapeExpression: String = "",
    ): DeepModifierBuilder =
        add(
            DeepModifierKind.DRAW_BORDER,
            if (shapeExpression.isEmpty()) {
                "border(" + deepDpLiteral(widthDp) + ", $colorExpression)"
            } else {
                "border(" + deepDpLiteral(widthDp) + ", $colorExpression, $shapeExpression)"
            },
        )

    /** Adds a clip to the given shape expression. */
    public fun clip(shapeExpression: String): DeepModifierBuilder =
        add(DeepModifierKind.DRAW_CLIP, "clip($shapeExpression)")

    /** Adds a shadow with elevation and optional shape. */
    public fun shadow(
        elevationDp: Float,
        shapeExpression: String = "",
    ): DeepModifierBuilder =
        add(
            DeepModifierKind.DRAW_SHADOW,
            if (shapeExpression.isEmpty()) {
                "shadow(" + deepDpLiteral(elevationDp) + ")"
            } else {
                "shadow(" + deepDpLiteral(elevationDp) + ", $shapeExpression)"
            },
        )

    /** Adds an alpha below one; fully opaque values emit nothing. */
    public fun alpha(alpha: Float): DeepModifierBuilder {
        if (alpha < 1f) {
            add(DeepModifierKind.DRAW_ALPHA, "alpha(" + deepFloatLiteral(alpha) + ")")
        }
        return this
    }

    /** Adds a clickable handler with optional role and enabled state. */
    public fun clickable(
        handlerName: String,
        role: String = "",
        enabled: Boolean = true,
    ): DeepModifierBuilder {
        val args = mutableListOf<String>()
        if (!enabled) args += "enabled = false"
        val roleMember = deepSemanticsRoles[role]
        if (roleMember != null) args += "role = Role.$roleMember"
        args += "onClick = " + deepSanitizeIdentifier(handlerName, "onClick")
        return add(DeepModifierKind.INPUT_CLICKABLE, "clickable(" + args.joinToString(", ") + ")")
    }

    /** Adds vertical or horizontal scrolling with a remembered scroll state. */
    public fun scroll(
        vertical: Boolean,
        stateName: String = "scrollState",
    ): DeepModifierBuilder {
        val function = if (vertical) "verticalScroll" else "horizontalScroll"
        return add(
            DeepModifierKind.INPUT_SCROLL,
            function + "(" + deepSanitizeIdentifier(stateName, "scrollState") + ")",
        )
    }

    /** Adds a semantics modifier from a spec. */
    public fun semantics(spec: DeepSemanticsSpec): DeepModifierBuilder {
        val expression = spec.emitModifier()
        if (expression.isNotEmpty()) {
            add(DeepModifierKind.SEMANTICS, expression)
        }
        return this
    }

    /** Adds a test tag. */
    public fun testTag(tag: String): DeepModifierBuilder =
        add(DeepModifierKind.TEST_TAG, "testTag(" + deepStringLiteral(tag) + ")")

    /** Parts in canonical chain order. */
    public fun orderedParts(): List<DeepModifierPart> =
        parts
            .withIndex()
            .sortedWith(
                compareBy<IndexedValue<DeepModifierPart>> { it.value.kind.rank }
                    .thenBy { it.index },
            ).map { it.value }

    /** True when the chain has no parts. */
    public fun isEmpty(): Boolean = parts.isEmpty()

    /**
     * Builds the chain expression rooted at `Modifier`, or empty when there are no parts.
     *
     * Short chains stay on one line; longer chains wrap one modifier per line.
     */
    public fun build(options: DeepEmitOptions = DeepEmitOptions()): String {
        val ordered = orderedParts().map { it.expression }.distinct()
        if (ordered.isEmpty()) return ""
        val singleLine = "Modifier." + ordered.joinToString(".")
        if (singleLine.length <= options.maxLineWidth && ordered.none { '\n' in it }) {
            return singleLine
        }
        val indent = " ".repeat(options.indentWidth)
        return ordered.joinToString(separator = "\n$indent.", prefix = "Modifier\n$indent.") { part ->
            part.lines().joinToString("\n") { line ->
                if (line.startsWith("    ") || line == "}") indent + line else line
            }
        }
    }

    /** Imports implied by the parts currently in the builder. */
    public fun imports(): Set<String> {
        val code = orderedParts().joinToString("\n") { it.expression }
        return deepInferImports(code) + "androidx.compose.ui.Modifier"
    }

    /** Reports conflicting parts such as two fixed widths or two click handlers. */
    public fun validate(componentName: String): List<DeepDiagnostic> {
        val diagnostics = mutableListOf<DeepDiagnostic>()
        val expressions = parts.map { it.expression }

        fun countPrefix(prefix: String): Int = expressions.count { it.startsWith(prefix) }
        if (countPrefix("width(") > 1 || countPrefix("fillMaxWidth(") > 1) {
            diagnostics +=
                DeepDiagnostic(
                    code = "modifier.duplicateWidth",
                    message = "$componentName sets its width more than once",
                    severity = DeepSeverity.WARNING,
                    prop = "modifier",
                )
        }
        if (countPrefix("height(") > 1 || countPrefix("fillMaxHeight(") > 1) {
            diagnostics +=
                DeepDiagnostic(
                    code = "modifier.duplicateHeight",
                    message = "$componentName sets its height more than once",
                    severity = DeepSeverity.WARNING,
                    prop = "modifier",
                )
        }
        if (countPrefix("clickable(") > 1) {
            diagnostics +=
                DeepDiagnostic(
                    code = "modifier.duplicateClickable",
                    message = "$componentName has more than one clickable modifier",
                    severity = DeepSeverity.WARNING,
                    prop = "modifier",
                )
        }
        if (countPrefix("testTag(") > 1) {
            diagnostics +=
                DeepDiagnostic(
                    code = "modifier.duplicateTestTag",
                    message = "$componentName has more than one test tag",
                    prop = "modifier",
                )
        }
        return diagnostics
    }
}

/** Parses a modifier chain expression back into its top level parts. */
public fun deepParseModifierChain(chain: String): List<String> {
    val trimmed = chain.trim().removePrefix("Modifier").trim()
    if (trimmed.isEmpty()) return emptyList()
    val parts = mutableListOf<String>()
    val current = StringBuilder()
    var depth = 0
    var inString = false
    var escaped = false
    for (char in trimmed) {
        when {
            escaped -> {
                current.append(char)
                escaped = false
            }

            char == '\\' && inString -> {
                current.append(char)
                escaped = true
            }

            char == '"' -> {
                current.append(char)
                inString = !inString
            }

            inString -> {
                current.append(char)
            }

            char == '(' || char == '{' || char == '[' -> {
                depth += 1
                current.append(char)
            }

            char == ')' || char == '}' || char == ']' -> {
                depth -= 1
                current.append(char)
            }

            char == '.' && depth == 0 -> {
                val part = current.toString().trim()
                if (part.isNotEmpty()) parts += part
                current.clear()
            }

            else -> {
                current.append(char)
            }
        }
    }
    val tail = current.toString().trim()
    if (tail.isNotEmpty()) parts += tail
    return parts
}
