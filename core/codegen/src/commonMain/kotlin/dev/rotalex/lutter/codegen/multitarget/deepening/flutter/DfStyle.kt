package dev.rotalex.lutter.codegen.multitarget.deepening.flutter

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Decoration and layout value emission: insets, radii, borders,
 * shadows and gradients from node properties.
 */
public object DfStyle {
    /**
     * EdgeInsets expression from uniform, axis or per side properties.
     */
    public fun insets(
        node: MtNode,
        ctx: DfContext,
        prefix: String,
    ): String? {
        val all = node.prop(prefix)
        val horizontal = node.prop(prefix + "Horizontal")
        val vertical = node.prop(prefix + "Vertical")
        val left = node.prop(prefix + "Left")
        val top = node.prop(prefix + "Top")
        val right = node.prop(prefix + "Right")
        val bottom = node.prop(prefix + "Bottom")
        return when {
            left != null || top != null || right != null || bottom != null -> {
                "EdgeInsets.fromLTRB(" +
                    DfValues.number(left ?: all ?: MtValue.Number(0.0), ctx) + ", " +
                    DfValues.number(top ?: all ?: MtValue.Number(0.0), ctx) + ", " +
                    DfValues.number(right ?: all ?: MtValue.Number(0.0), ctx) + ", " +
                    DfValues.number(bottom ?: all ?: MtValue.Number(0.0), ctx) + ")"
            }

            horizontal != null || vertical != null -> {
                "EdgeInsets.symmetric(horizontal: " +
                    DfValues.number(horizontal ?: MtValue.Number(0.0), ctx) +
                    ", vertical: " +
                    DfValues.number(vertical ?: MtValue.Number(0.0), ctx) + ")"
            }

            all != null -> {
                "EdgeInsets.all(" + DfValues.number(all, ctx) + ")"
            }

            else -> {
                null
            }
        }
    }

    /**
     * BorderRadius expression from a uniform radius property.
     */
    public fun radius(
        node: MtNode,
        ctx: DfContext,
    ): String? {
        val value = node.prop("borderRadius") ?: return null
        return "BorderRadius.circular(" + DfValues.number(value, ctx) + ")"
    }

    /**
     * BoxDecoration expression combining background, radius, border
     * and shadow properties present on the node.
     */
    public fun decoration(
        node: MtNode,
        ctx: DfContext,
    ): String? {
        val parts = mutableListOf<String>()
        node.prop("background")?.let { parts += "color: " + DfValues.color(it, ctx) }
        radius(node, ctx)?.let { parts += "borderRadius: " + it }
        val borderWidth = node.prop("borderWidth")
        val borderColor = node.prop("borderColor")
        if (borderWidth != null || borderColor != null) {
            parts += "border: Border.all(color: " +
                DfValues.color(borderColor ?: MtValue.Color(0xFF79747EL), ctx) +
                ", width: " + DfValues.number(borderWidth ?: MtValue.Number(1.0), ctx) + ")"
        }
        node.prop("elevation")?.let {
            val elevation = DfValues.numberValue(it)
            if (elevation > 0) {
                parts += "boxShadow: [BoxShadow(color: Colors.black26, blurRadius: " +
                    (elevation * 2).toString() + ", offset: Offset(0, " +
                    elevation.toString() + "))]"
            }
        }
        node.prop("gradientStart")?.let { start ->
            val end = node.prop("gradientEnd") ?: start
            parts += "gradient: LinearGradient(colors: [" +
                DfValues.color(start, ctx) + ", " + DfValues.color(end, ctx) + "])"
        }
        if (parts.isEmpty()) return null
        return "BoxDecoration(" + parts.joinToString(", ") + ")"
    }

    /**
     * Alignment expression for a neutral alignment name.
     */
    public fun alignment(name: String): String =
        when (name.lowercase().replace("-", "").replace("_", "")) {
            "topleft", "topstart" -> "Alignment.topLeft"
            "topcenter" -> "Alignment.topCenter"
            "topright", "topend" -> "Alignment.topRight"
            "centerleft", "centerstart" -> "Alignment.centerLeft"
            "center" -> "Alignment.center"
            "centerright", "centerend" -> "Alignment.centerRight"
            "bottomleft", "bottomstart" -> "Alignment.bottomLeft"
            "bottomcenter" -> "Alignment.bottomCenter"
            "bottomright", "bottomend" -> "Alignment.bottomRight"
            else -> "Alignment.center"
        }

    /**
     * Main axis alignment expression for an arrangement name.
     */
    public fun mainAxis(name: String): String =
        when (name.lowercase().replace("-", "").replace("_", "")) {
            "start" -> "MainAxisAlignment.start"
            "center" -> "MainAxisAlignment.center"
            "end" -> "MainAxisAlignment.end"
            "spacebetween" -> "MainAxisAlignment.spaceBetween"
            "spacearound" -> "MainAxisAlignment.spaceAround"
            "spaceevenly" -> "MainAxisAlignment.spaceEvenly"
            else -> "MainAxisAlignment.start"
        }

    /**
     * Cross axis alignment expression for an alignment name.
     */
    public fun crossAxis(name: String): String =
        when (name.lowercase().replace("-", "").replace("_", "")) {
            "start" -> "CrossAxisAlignment.start"
            "center" -> "CrossAxisAlignment.center"
            "end" -> "CrossAxisAlignment.end"
            "stretch" -> "CrossAxisAlignment.stretch"
            "baseline" -> "CrossAxisAlignment.baseline"
            else -> "CrossAxisAlignment.center"
        }

    /**
     * Curve expression for an easing name.
     */
    public fun curve(name: String): String =
        when (name.lowercase().replace("-", "").replace("_", "")) {
            "linear" -> "Curves.linear"
            "easein" -> "Curves.easeIn"
            "easeout" -> "Curves.easeOut"
            "easeinout" -> "Curves.easeInOut"
            "bounce" -> "Curves.bounceOut"
            "elastic" -> "Curves.elasticOut"
            "decelerate" -> "Curves.decelerate"
            "fastoutslowin" -> "Curves.fastOutSlowIn"
            else -> "Curves.easeInOut"
        }

    /**
     * Duration expression from milliseconds.
     */
    public fun duration(milliseconds: Double): String = "Duration(milliseconds: " + milliseconds.toLong() + ")"
}
