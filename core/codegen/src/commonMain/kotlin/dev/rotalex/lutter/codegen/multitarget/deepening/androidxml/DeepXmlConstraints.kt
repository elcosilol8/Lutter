
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

/**
 * ConstraintLayout constraint attribute construction for generated layouts.
 *
 * Sides a constraint can attach to.
 */
public enum class DeepXmlConstraintSide {
    START,
    END,
    TOP,
    BOTTOM,
    BASELINE,
}

/**
 * Builder for `app:layout_constraint*` attributes of one child view.
 *
 * Constraints are accumulated by side and rendered in a canonical order, so two builders
 * fed the same constraints in different orders produce identical attribute lists.
 */
public class DeepXmlConstraintBuilder {
    private val constraints = mutableMapOf<String, String>()
    private var widthMode: String = ""
    private var heightMode: String = ""

    /** Constrains the start edge to the start of [targetId], or the parent when empty. */
    public fun startToStartOf(targetId: String = ""): DeepXmlConstraintBuilder =
        put("app:layout_constraintStart_toStartOf", target(targetId))

    /** Constrains the start edge to the end of [targetId]. */
    public fun startToEndOf(targetId: String): DeepXmlConstraintBuilder =
        put("app:layout_constraintStart_toEndOf", target(targetId))

    /** Constrains the end edge to the end of [targetId], or the parent when empty. */
    public fun endToEndOf(targetId: String = ""): DeepXmlConstraintBuilder =
        put("app:layout_constraintEnd_toEndOf", target(targetId))

    /** Constrains the end edge to the start of [targetId]. */
    public fun endToStartOf(targetId: String): DeepXmlConstraintBuilder =
        put("app:layout_constraintEnd_toStartOf", target(targetId))

    /** Constrains the top edge to the top of [targetId], or the parent when empty. */
    public fun topToTopOf(targetId: String = ""): DeepXmlConstraintBuilder =
        put("app:layout_constraintTop_toTopOf", target(targetId))

    /** Constrains the top edge to the bottom of [targetId]. */
    public fun topToBottomOf(targetId: String): DeepXmlConstraintBuilder =
        put("app:layout_constraintTop_toBottomOf", target(targetId))

    /** Constrains the bottom edge to the bottom of [targetId], or the parent when empty. */
    public fun bottomToBottomOf(targetId: String = ""): DeepXmlConstraintBuilder =
        put("app:layout_constraintBottom_toBottomOf", target(targetId))

    /** Constrains the bottom edge to the top of [targetId]. */
    public fun bottomToTopOf(targetId: String): DeepXmlConstraintBuilder =
        put("app:layout_constraintBottom_toTopOf", target(targetId))

    /** Aligns the baseline with the baseline of [targetId]. */
    public fun baselineToBaselineOf(targetId: String): DeepXmlConstraintBuilder =
        put("app:layout_constraintBaseline_toBaselineOf", target(targetId))

    /** Centers horizontally in the parent. */
    public fun centerHorizontally(): DeepXmlConstraintBuilder = startToStartOf().endToEndOf()

    /** Centers vertically in the parent. */
    public fun centerVertically(): DeepXmlConstraintBuilder = topToTopOf().bottomToBottomOf()

    /** Centers in the parent on both axes. */
    public fun centerInParent(): DeepXmlConstraintBuilder = centerHorizontally().centerVertically()

    /** Fills the parent on both axes with match constraint sizing. */
    public fun fillParent(): DeepXmlConstraintBuilder {
        centerInParent()
        widthMode = "0dp"
        heightMode = "0dp"
        return this
    }

    /** Sets horizontal bias between zero and one. */
    public fun horizontalBias(bias: Float): DeepXmlConstraintBuilder =
        put("app:layout_constraintHorizontal_bias", bias.coerceIn(0f, 1f).toString())

    /** Sets vertical bias between zero and one. */
    public fun verticalBias(bias: Float): DeepXmlConstraintBuilder =
        put("app:layout_constraintVertical_bias", bias.coerceIn(0f, 1f).toString())

    /** Sets the horizontal chain style for the head of a chain. */
    public fun horizontalChainStyle(style: String): DeepXmlConstraintBuilder =
        put("app:layout_constraintHorizontal_chainStyle", style)

    /** Sets the vertical chain style for the head of a chain. */
    public fun verticalChainStyle(style: String): DeepXmlConstraintBuilder =
        put("app:layout_constraintVertical_chainStyle", style)

    /** Sets the horizontal weight inside a chain. */
    public fun horizontalWeight(weight: Float): DeepXmlConstraintBuilder =
        put("app:layout_constraintHorizontal_weight", weight.toString())

    /** Sets the vertical weight inside a chain. */
    public fun verticalWeight(weight: Float): DeepXmlConstraintBuilder =
        put("app:layout_constraintVertical_weight", weight.toString())

    /** Sets the dimension ratio such as `16:9` or `W,16:9`. */
    public fun dimensionRatio(ratio: String): DeepXmlConstraintBuilder =
        put("app:layout_constraintDimensionRatio", ratio)

    /** Sets the width as a percentage of the parent. */
    public fun widthPercent(percent: Float): DeepXmlConstraintBuilder {
        widthMode = "0dp"
        return put(
            "app:layout_constraintWidth_percent",
            percent.coerceIn(0f, 1f).toString(),
        )
    }

    /** Sets the height as a percentage of the parent. */
    public fun heightPercent(percent: Float): DeepXmlConstraintBuilder {
        heightMode = "0dp"
        return put(
            "app:layout_constraintHeight_percent",
            percent.coerceIn(0f, 1f).toString(),
        )
    }

    /** Sets minimum and maximum constrained width. */
    public fun widthMinMax(
        minDp: Float,
        maxDp: Float,
    ): DeepXmlConstraintBuilder {
        if (minDp > 0f) put("app:layout_constraintWidth_min", deepXmlDp(minDp))
        if (maxDp > 0f) put("app:layout_constraintWidth_max", deepXmlDp(maxDp))
        return this
    }

    /** Sets minimum and maximum constrained height. */
    public fun heightMinMax(
        minDp: Float,
        maxDp: Float,
    ): DeepXmlConstraintBuilder {
        if (minDp > 0f) put("app:layout_constraintHeight_min", deepXmlDp(minDp))
        if (maxDp > 0f) put("app:layout_constraintHeight_max", deepXmlDp(maxDp))
        return this
    }

    /** Sets gone margins applied while the target is gone. */
    public fun goneMargins(
        startDp: Float = 0f,
        topDp: Float = 0f,
        endDp: Float = 0f,
        bottomDp: Float = 0f,
    ): DeepXmlConstraintBuilder {
        if (startDp != 0f) put("app:layout_goneMarginStart", deepXmlDp(startDp))
        if (topDp != 0f) put("app:layout_goneMarginTop", deepXmlDp(topDp))
        if (endDp != 0f) put("app:layout_goneMarginEnd", deepXmlDp(endDp))
        if (bottomDp != 0f) put("app:layout_goneMarginBottom", deepXmlDp(bottomDp))
        return this
    }

    /** Marks this view as referenced by a barrier or group through [referencedIds] elsewhere. */
    public fun circleConstraint(
        targetId: String,
        radiusDp: Float,
        angleDegrees: Float,
    ): DeepXmlConstraintBuilder {
        put("app:layout_constraintCircle", target(targetId))
        put("app:layout_constraintCircleRadius", deepXmlDp(radiusDp))
        put("app:layout_constraintCircleAngle", angleDegrees.toString())
        return this
    }

    private fun target(targetId: String): String =
        if (targetId.isBlank() || targetId == "parent") {
            "parent"
        } else {
            deepXmlIdReference(targetId, create = false)
        }

    private fun put(
        name: String,
        value: String,
    ): DeepXmlConstraintBuilder {
        constraints[name] = value
        return this
    }

    /** Constraint attributes in canonical order, including match constraint sizes. */
    public fun build(): List<Pair<String, String>> {
        val attrs = mutableListOf<Pair<String, String>>()
        if (widthMode.isNotEmpty()) attrs += "android:layout_width" to widthMode
        if (heightMode.isNotEmpty()) attrs += "android:layout_height" to heightMode
        attrs +=
            constraints.entries
                .map { it.key to it.value }
                .sortedBy { it.first }
        return attrs
    }

    /** True when at least one horizontal and one vertical constraint exist. */
    public fun isFullyConstrained(): Boolean {
        val names = constraints.keys
        val horizontal =
            names.any {
                it.contains("Start_to") ||
                    it.contains("End_to") ||
                    it.contains("Left_to") ||
                    it.contains("Right_to")
            }
        val vertical =
            names.any {
                it.contains("Top_to") ||
                    it.contains("Bottom_to") ||
                    it.contains("Baseline_to")
            }
        return horizontal && vertical
    }

    /** Reports missing axis constraints that would leave the view at the origin. */
    public fun validate(viewId: String): List<DeepXmlDiagnostic> {
        val diagnostics = mutableListOf<DeepXmlDiagnostic>()
        val names = constraints.keys
        val horizontal = names.any { it.contains("Start_to") || it.contains("End_to") }
        val vertical = names.any { it.contains("Top_to") || it.contains("Bottom_to") }
        if (!horizontal) {
            diagnostics +=
                DeepXmlDiagnostic(
                    code = "constraint.horizontal.missing",
                    message = "View $viewId has no horizontal constraint",
                    severity = DeepXmlSeverity.WARNING,
                    prop = viewId,
                )
        }
        if (!vertical) {
            diagnostics +=
                DeepXmlDiagnostic(
                    code = "constraint.vertical.missing",
                    message = "View $viewId has no vertical constraint",
                    severity = DeepXmlSeverity.WARNING,
                    prop = viewId,
                )
        }
        return diagnostics
    }
}

/** Emits a guideline element at a fixed offset or percentage. */
public fun deepXmlEmitGuideline(
    id: String,
    vertical: Boolean,
    beginDp: Float = 0f,
    endDp: Float = 0f,
    percent: Float = -1f,
    options: DeepXmlOptions = DeepXmlOptions(),
): String {
    val attrs = mutableListOf<Pair<String, String>>()
    attrs += "android:id" to deepXmlIdReference(id, create = true)
    attrs += "android:layout_width" to "wrap_content"
    attrs += "android:layout_height" to "wrap_content"
    attrs += "android:orientation" to if (vertical) "vertical" else "horizontal"
    when {
        percent >= 0f -> {
            attrs += "app:layout_constraintGuide_percent" to
                percent.coerceIn(0f, 1f).toString()
        }

        beginDp > 0f -> {
            attrs += "app:layout_constraintGuide_begin" to deepXmlDp(beginDp)
        }

        endDp > 0f -> {
            attrs += "app:layout_constraintGuide_end" to deepXmlDp(endDp)
        }
    }
    return deepXmlFormatElement(
        "androidx.constraintlayout.widget.Guideline",
        attrs,
        options = options,
    )
}

/** Emits a barrier element referencing the given view ids. */
public fun deepXmlEmitBarrier(
    id: String,
    direction: String,
    referencedIds: List<String>,
    marginDp: Float = 0f,
    options: DeepXmlOptions = DeepXmlOptions(),
): DeepXmlSnippet {
    val diagnostics = mutableListOf<DeepXmlDiagnostic>()
    val validDirections = setOf("start", "end", "top", "bottom", "left", "right")
    if (direction !in validDirections) {
        diagnostics +=
            DeepXmlDiagnostic(
                code = "constraint.barrier.direction",
                message = "Unknown barrier direction: $direction",
                prop = "direction",
            )
    }
    if (referencedIds.isEmpty()) {
        diagnostics +=
            DeepXmlDiagnostic(
                code = "constraint.barrier.empty",
                message = "Barrier $id references no views",
                prop = "referencedIds",
            )
    }
    val attrs = mutableListOf<Pair<String, String>>()
    attrs += "android:id" to deepXmlIdReference(id, create = true)
    attrs += "android:layout_width" to "wrap_content"
    attrs += "android:layout_height" to "wrap_content"
    attrs += "app:barrierDirection" to direction
    attrs += "app:constraint_referenced_ids" to
        referencedIds.joinToString(",") { deepXmlSanitizeResourceName(it) }
    if (marginDp != 0f) attrs += "app:barrierMargin" to deepXmlDp(marginDp)
    val code =
        deepXmlFormatElement(
            "androidx.constraintlayout.widget.Barrier",
            attrs,
            options = options,
        )
    return DeepXmlSnippet(code, diagnostics)
}

/** Emits a group element controlling visibility of referenced views together. */
public fun deepXmlEmitGroup(
    id: String,
    referencedIds: List<String>,
    visibility: String = "visible",
    options: DeepXmlOptions = DeepXmlOptions(),
): String {
    val attrs = mutableListOf<Pair<String, String>>()
    attrs += "android:id" to deepXmlIdReference(id, create = true)
    attrs += "android:layout_width" to "wrap_content"
    attrs += "android:layout_height" to "wrap_content"
    if (visibility != "visible") attrs += "android:visibility" to visibility
    attrs += "app:constraint_referenced_ids" to
        referencedIds.joinToString(",") { deepXmlSanitizeResourceName(it) }
    return deepXmlFormatElement(
        "androidx.constraintlayout.widget.Group",
        attrs,
        options = options,
    )
}

/** Emits a flow helper arranging referenced views in wrapped rows or columns. */
public fun deepXmlEmitFlow(
    id: String,
    referencedIds: List<String>,
    orientation: String = "horizontal",
    wrapMode: String = "chain",
    horizontalGapDp: Float = 0f,
    verticalGapDp: Float = 0f,
    maxElementsWrap: Int = 0,
    options: DeepXmlOptions = DeepXmlOptions(),
): String {
    val attrs = mutableListOf<Pair<String, String>>()
    attrs += "android:id" to deepXmlIdReference(id, create = true)
    attrs += "android:layout_width" to "0dp"
    attrs += "android:layout_height" to "wrap_content"
    attrs += "app:flow_orientation" to orientation
    attrs += "app:flow_wrapMode" to wrapMode
    if (horizontalGapDp > 0f) {
        attrs += "app:flow_horizontalGap" to deepXmlDp(horizontalGapDp)
    }
    if (verticalGapDp > 0f) {
        attrs += "app:flow_verticalGap" to deepXmlDp(verticalGapDp)
    }
    if (maxElementsWrap > 0) {
        attrs += "app:flow_maxElementsWrap" to maxElementsWrap.toString()
    }
    attrs += "app:constraint_referenced_ids" to
        referencedIds.joinToString(",") { deepXmlSanitizeResourceName(it) }
    return deepXmlFormatElement(
        "androidx.constraintlayout.helper.widget.Flow",
        attrs,
        options = options,
    )
}
