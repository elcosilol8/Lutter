package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Layout mapping shared by every widget emitter: alignment and arrangement
 * vocabularies, size constraints, and the wrapper chain that applies
 * padding, margin, background, visibility, opacity, semantics and tap
 * handling uniformly to any node.
 */
public object FlutterLayout {
    /**
     * Dart `MainAxisAlignment` for an arrangement name, accepting both
     * Flutter spellings and the space separated document spellings.
     */
    public fun mainAxisAlignment(name: String?): String? =
        when (normalize(name)) {
            "start", "flexstart" -> "MainAxisAlignment.start"
            "end", "flexend" -> "MainAxisAlignment.end"
            "center" -> "MainAxisAlignment.center"
            "spacebetween" -> "MainAxisAlignment.spaceBetween"
            "spacearound" -> "MainAxisAlignment.spaceAround"
            "spaceevenly" -> "MainAxisAlignment.spaceEvenly"
            else -> null
        }

    /**
     * Dart `CrossAxisAlignment` for an alignment name.
     */
    public fun crossAxisAlignment(name: String?): String? =
        when (normalize(name)) {
            "start", "flexstart", "top", "left" -> "CrossAxisAlignment.start"
            "end", "flexend", "bottom", "right" -> "CrossAxisAlignment.end"
            "center" -> "CrossAxisAlignment.center"
            "stretch" -> "CrossAxisAlignment.stretch"
            "baseline" -> "CrossAxisAlignment.baseline"
            else -> null
        }

    /**
     * Dart `Alignment` for a nine point alignment name such as
     * `bottomRight` or `center`.
     */
    public fun alignment(name: String?): String? =
        when (normalize(name)) {
            "topleft" -> "Alignment.topLeft"
            "topcenter", "top" -> "Alignment.topCenter"
            "topright" -> "Alignment.topRight"
            "centerleft", "left" -> "Alignment.centerLeft"
            "center" -> "Alignment.center"
            "centerright", "right" -> "Alignment.centerRight"
            "bottomleft" -> "Alignment.bottomLeft"
            "bottomcenter", "bottom" -> "Alignment.bottomCenter"
            "bottomright" -> "Alignment.bottomRight"
            else -> null
        }

    /**
     * Dart `WrapAlignment` for an arrangement name.
     */
    public fun wrapAlignment(name: String?): String? =
        when (normalize(name)) {
            "start" -> "WrapAlignment.start"
            "end" -> "WrapAlignment.end"
            "center" -> "WrapAlignment.center"
            "spacebetween" -> "WrapAlignment.spaceBetween"
            "spacearound" -> "WrapAlignment.spaceAround"
            "spaceevenly" -> "WrapAlignment.spaceEvenly"
            else -> null
        }

    /**
     * Dart `BoxFit` for an image fit name.
     */
    public fun boxFit(name: String?): String? =
        when (normalize(name)) {
            "fill" -> "BoxFit.fill"
            "contain" -> "BoxFit.contain"
            "cover" -> "BoxFit.cover"
            "fitwidth" -> "BoxFit.fitWidth"
            "fitheight" -> "BoxFit.fitHeight"
            "none" -> "BoxFit.none"
            "scaledown" -> "BoxFit.scaleDown"
            else -> null
        }

    /**
     * Dart `Axis` for a scroll direction name.
     */
    public fun axis(name: String?): String? =
        when (normalize(name)) {
            "vertical", "column" -> "Axis.vertical"
            "horizontal", "row" -> "Axis.horizontal"
            else -> null
        }

    private fun normalize(name: String?): String = name?.lowercase()?.filter { it.isLetterOrDigit() } ?: ""

    /**
     * Applies the common wrapper chain to [expr] for [node].
     *
     * [handledProps] names props the kind emitter already consumed, so for
     * example a card that applied its own background is not wrapped again.
     * [depth] is the indentation depth the expression sits at, used to keep
     * multi line output aligned.
     */
    public fun wrapCommon(
        node: MtNode,
        expr: DartExpr,
        scope: FlutterScope,
        depth: Int,
        handledProps: Set<String> = emptySet(),
    ): DartExpr {
        var current = expr
        current = wrapBackground(node, current, scope, depth, handledProps)
        current = wrapSize(node, current, depth, handledProps)
        current = wrapInsets(node, current, depth, "padding", "Padding", handledProps)
        current = wrapInsets(node, current, depth, "margin", "Padding", handledProps)
        current = wrapOpacity(node, current, depth, handledProps)
        current = wrapEnabled(node, current, depth, handledProps)
        current = wrapTap(node, current, scope, depth, handledProps)
        current = wrapTooltip(node, current, depth, handledProps)
        current = wrapSemantics(node, current, scope, depth, handledProps)
        current = wrapVisible(node, current, scope, depth, handledProps)
        current = wrapFlex(node, current, depth, handledProps)
        current = wrapKey(node, current, depth, handledProps)
        return current
    }

    private fun wrapBackground(
        node: MtNode,
        expr: DartExpr,
        scope: FlutterScope,
        depth: Int,
        handledProps: Set<String>,
    ): DartExpr {
        val background = if ("background" in handledProps) null else node.prop("background")
        val radius = if ("cornerRadius" in handledProps) null else node.prop("cornerRadius")
        val elevation = if ("elevation" in handledProps) null else node.numberPropOrNull("elevation")
        if (background == null && radius == null && elevation == null) return expr
        val decoration =
            boxDecoration(node, scope, background, radius, elevation)
                ?: return expr
        val call =
            DartCall("DecoratedBox")
                .named("decoration", decoration)
                .named("child", expr)
        return call.render(depth)
    }

    /**
     * Dart `BoxDecoration` expression from background, corner radius and
     * elevation props, or null when none of them is usable. Elevation
     * becomes a soft shadow because `DecoratedBox` has no elevation slot;
     * that approximation is declared as a loss by the loss pass.
     */
    public fun boxDecoration(
        node: MtNode,
        scope: FlutterScope,
        background: MtValue?,
        radius: MtValue?,
        elevation: Double?,
    ): DartExpr? {
        val call = DartCall("BoxDecoration")
        var used = false
        if (background != null) {
            val color = scope.context.colorExpression(background, node)
            if (color != null) {
                call.named("color", color)
                used = true
            }
        }
        val parsedRadius = FlutterRadius.parse(radius)
        if (parsedRadius != null && !parsedRadius.isZero) {
            call.named("borderRadius", parsedRadius.toDart(), isConst = true)
            used = true
        }
        if (elevation != null && elevation > 0.0) {
            val blur = DartLiteral.number(elevation * 2)
            val offset = DartLiteral.number(elevation / 2)
            call.named(
                "boxShadow",
                "[BoxShadow(color: Color(0x1F000000), blurRadius: $blur, " +
                    "offset: Offset(0.0, $offset))]",
                isConst = true,
            )
            used = true
        }
        if (!used) return null
        return call.render()
    }

    private fun wrapSize(
        node: MtNode,
        expr: DartExpr,
        depth: Int,
        handledProps: Set<String>,
    ): DartExpr {
        val width = if ("width" in handledProps) null else node.numberPropOrNull("width")
        val height = if ("height" in handledProps) null else node.numberPropOrNull("height")
        val fillWidth = "fillMaxWidth" !in handledProps && node.boolPropOrNull("fillMaxWidth") == true
        val fillHeight = "fillMaxHeight" !in handledProps && node.boolPropOrNull("fillMaxHeight") == true
        if (width == null && height == null && !fillWidth && !fillHeight) return expr
        val call = DartCall("SizedBox")
        when {
            width != null -> call.named("width", DartLiteral.number(width), isConst = true)
            fillWidth -> call.named("width", "double.infinity", isConst = true)
        }
        when {
            height != null -> call.named("height", DartLiteral.number(height), isConst = true)
            fillHeight -> call.named("height", "double.infinity", isConst = true)
        }
        call.named("child", expr)
        return call.render(depth)
    }

    private fun wrapInsets(
        node: MtNode,
        expr: DartExpr,
        depth: Int,
        propName: String,
        widget: String,
        handledProps: Set<String>,
    ): DartExpr {
        if (propName in handledProps) return expr
        val insets = node.insetsProp(propName) ?: return expr
        if (insets.isZero) return expr
        val call =
            DartCall(widget)
                .named("padding", insets.toDart(), isConst = true)
                .named("child", expr)
        return call.render(depth)
    }

    private fun wrapOpacity(
        node: MtNode,
        expr: DartExpr,
        depth: Int,
        handledProps: Set<String>,
    ): DartExpr {
        if ("opacity" in handledProps) return expr
        val opacity = node.numberPropOrNull("opacity") ?: return expr
        if (opacity >= 1.0) return expr
        val clamped = opacity.coerceIn(0.0, 1.0)
        val call =
            DartCall("Opacity")
                .named("opacity", DartLiteral.number(clamped), isConst = true)
                .named("child", expr)
        return call.render(depth)
    }

    private fun wrapEnabled(
        node: MtNode,
        expr: DartExpr,
        depth: Int,
        handledProps: Set<String>,
    ): DartExpr {
        if ("enabled" in handledProps) return expr
        if (node.boolPropOrNull("enabled") != false) return expr
        val faded =
            DartCall("Opacity")
                .named("opacity", "0.38", isConst = true)
                .named("child", expr)
                .render(depth + 1)
        return DartCall("IgnorePointer")
            .named("child", faded)
            .render(depth)
    }

    private fun wrapTap(
        node: MtNode,
        expr: DartExpr,
        scope: FlutterScope,
        depth: Int,
        handledProps: Set<String>,
    ): DartExpr {
        if ("onClick" in handledProps) return expr
        val action = node.textOrNull("onClick") ?: return expr
        val callback = FlutterActions.callback(action, scope, node)
        return DartCall("GestureDetector")
            .named("onTap", callback)
            .named("child", expr)
            .render(depth)
    }

    private fun wrapTooltip(
        node: MtNode,
        expr: DartExpr,
        depth: Int,
        handledProps: Set<String>,
    ): DartExpr {
        if ("tooltip" in handledProps) return expr
        val tooltip = node.textOrNull("tooltip") ?: return expr
        return DartCall("Tooltip")
            .named("message", DartLiteral.string(tooltip), isConst = true)
            .named("child", expr)
            .render(depth)
    }

    private fun wrapSemantics(
        node: MtNode,
        expr: DartExpr,
        scope: FlutterScope,
        depth: Int,
        handledProps: Set<String>,
    ): DartExpr {
        if (!scope.context.options.emitSemantics) return expr
        if (!scopeOptionsEmitSemantics(node, handledProps)) return expr
        val label =
            node.textOrNull("contentDescription")
                ?: node.textOrNull("semanticsLabel")
        val exclude = node.boolPropOrNull("excludeSemantics") == true
        if (label == null && !exclude) return expr
        if (exclude) {
            return DartCall("ExcludeSemantics")
                .named("child", expr)
                .render(depth)
        }
        return DartCall("Semantics")
            .named("label", DartLiteral.string(label ?: ""), isConst = true)
            .named("child", expr)
            .render(depth)
    }

    private fun scopeOptionsEmitSemantics(
        node: MtNode,
        handledProps: Set<String>,
    ): Boolean = "contentDescription" !in handledProps && "semanticsLabel" !in handledProps

    private fun wrapVisible(
        node: MtNode,
        expr: DartExpr,
        scope: FlutterScope,
        depth: Int,
        handledProps: Set<String>,
    ): DartExpr {
        if ("visible" in handledProps) return expr
        val visible = node.prop("visible") ?: return expr
        return when (visible) {
            is MtValue.Bool -> {
                if (visible.value) {
                    expr
                } else {
                    DartExpr.const("SizedBox.shrink()")
                }
            }

            is MtValue.Binding -> {
                val condition = scope.bindingExpression(visible.path, node)
                DartCall("Visibility")
                    .named("visible", condition)
                    .named("child", expr)
                    .render(depth)
            }

            else -> {
                expr
            }
        }
    }

    private fun wrapFlex(
        node: MtNode,
        expr: DartExpr,
        depth: Int,
        handledProps: Set<String>,
    ): DartExpr {
        if ("flex" in handledProps) return expr
        val flex = node.numberPropOrNull("flex") ?: return expr
        if (flex <= 0.0) return expr
        return DartCall("Expanded")
            .named("flex", flex.toInt().toString(), isConst = true)
            .named("child", expr)
            .render(depth)
    }

    private fun wrapKey(
        node: MtNode,
        expr: DartExpr,
        depth: Int,
        handledProps: Set<String>,
    ): DartExpr {
        if ("key" in handledProps) return expr
        val key = node.textOrNull("key") ?: return expr
        return DartCall("KeyedSubtree")
            .named("key", "ValueKey(${DartLiteral.string(key)})", isConst = true)
            .named("child", expr)
            .render(depth)
    }

    /**
     * Gap widget between flex children: a `SizedBox` with width or height
     * depending on [horizontal].
     */
    public fun gap(
        size: Double,
        horizontal: Boolean,
    ): DartExpr {
        if (size <= 0.0) return DartExpr.const("SizedBox.shrink()")
        val dimension = if (horizontal) "width" else "height"
        return DartExpr.const("SizedBox($dimension: ${DartLiteral.number(size)})")
    }

    /**
     * Interleaves [children] with gap widgets of [gapSize] when the gap is
     * positive. Flutter flex widgets have no gap parameter, so the gap is
     * materialised as fixed size boxes.
     */
    public fun withGaps(
        children: List<DartExpr>,
        gapSize: Double?,
        horizontal: Boolean,
    ): List<DartExpr> {
        if (gapSize == null || gapSize <= 0.0 || children.size < 2) return children
        val out = mutableListOf<DartExpr>()
        children.forEachIndexed { index, child ->
            if (index > 0) out += gap(gapSize, horizontal)
            out += child
        }
        return out
    }
}
