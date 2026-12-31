package dev.rotalex.lutter.codegen.multitarget.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/**
 * Translation of layout and appearance props into SwiftUI view modifiers,
 * in a stable order: padding, frame, background, corner radius, border,
 * shadow, opacity, visibility and accessibility. Structural layout stays
 * in the stack and grid initialisers emitted by the renderers.
 */
public object SwiftLayout {
    /**
     * Modifier expressions for a node, without the leading dot. Renderers
     * write them after the view expression through the writer.
     */
    public fun modifiers(
        node: MtNode,
        ctx: SwiftRenderContext,
    ): List<String> {
        val out = mutableListOf<String>()
        paddingModifier(node)?.let { out += it }
        out += frameModifiers(node)
        val background = SwiftValues.colorExpr(node.prop("background"))
        if (background != null) {
            val radius = SwiftValues.lengthExpr(node.prop("cornerRadius"))
            if (radius != null && node.kind in setOf("Card", "Box", "Column", "Row", "Button", "Chip")) {
                out += "background($background, in: RoundedRectangle(cornerRadius: $radius))"
            } else {
                out += "background($background)"
            }
        }
        val foreground = SwiftValues.colorExpr(node.prop("color"))
        if (foreground != null) out += "foregroundStyle($foreground)"
        val corner = SwiftValues.lengthExpr(node.prop("cornerRadius"))
        if (corner != null && background == null) {
            out += "clipShape(RoundedRectangle(cornerRadius: $corner))"
        }
        val borderColor = SwiftValues.colorExpr(node.prop("borderColor"))
        val borderWidth = SwiftValues.lengthExpr(node.prop("borderWidth"))
        if (borderColor != null || borderWidth != null) {
            val radius = corner ?: "12"
            out += "overlay(RoundedRectangle(cornerRadius: $radius).stroke(" +
                (borderColor ?: "theme.outlineVariant") +
                ", lineWidth: " + (borderWidth ?: "1") + "))"
        }
        val elevation = SwiftValues.number(node, "elevation")
        if (elevation != null && elevation > 0.0) {
            val radius = SwiftValues.doubleLiteral(elevation * 1.5)
            val y = SwiftValues.doubleLiteral(elevation * 0.5)
            out += "shadow(color: Color.black.opacity(0.18), radius: $radius, x: 0, y: $y)"
            ctx.loss(SwiftLosses.ELEVATION_SHADOW)
        }
        val opacity = SwiftValues.number(node, "opacity")
        if (opacity != null) {
            out += "opacity(" + SwiftValues.doubleLiteral(opacity.coerceIn(0.0, 1.0)) + ")"
        }
        if (!SwiftValues.bool(node, "visible", true)) {
            out += "hidden()"
        }
        if (!SwiftValues.bool(node, "enabled", true) && node.kind in SwiftA11y.interactiveKinds) {
            out += "disabled(true)"
        }
        val zIndex = SwiftValues.number(node, "zIndex")
        if (zIndex != null) out += "zIndex(" + SwiftValues.doubleLiteral(zIndex) + ")"
        out += SwiftA11y.modifiers(node)
        return out
    }

    /** Padding modifier from a padding prop in any supported shape. */
    public fun paddingModifier(node: MtNode): String? {
        val value = node.prop("padding") ?: return null
        if (value is dev.rotalex.lutter.model.multitarget.MtValue.Number) {
            return "padding(" + SwiftValues.doubleLiteral(value.value) + ")"
        }
        val insets = SwiftValues.insetsExpr(value)
        if (insets != null && insets.startsWith("EdgeInsets")) return "padding($insets)"
        val length = SwiftValues.lengthExpr(value)
        if (length != null) return "padding($length)"
        return null
    }

    /** Frame modifiers from size, fill and weight props. */
    public fun frameModifiers(node: MtNode): List<String> {
        val out = mutableListOf<String>()
        val width = SwiftValues.lengthExpr(node.prop("width"))
        val height = SwiftValues.lengthExpr(node.prop("height"))
        val fillWidth = SwiftValues.bool(node, "fillMaxWidth")
        val fillHeight = SwiftValues.bool(node, "fillMaxHeight")
        val weight = SwiftValues.number(node, "weight")
        val alignment = SwiftValues.alignmentExpr(SwiftValues.string(node, "alignment"))
        when {
            width != null && height != null -> out += "frame(width: $width, height: $height)"
            width != null -> out += "frame(width: $width)"
            height != null -> out += "frame(height: $height)"
        }
        val minWidth = SwiftValues.lengthExpr(node.prop("minWidth"))
        val maxWidth = SwiftValues.lengthExpr(node.prop("maxWidth"))
        val minHeight = SwiftValues.lengthExpr(node.prop("minHeight"))
        val maxHeight = SwiftValues.lengthExpr(node.prop("maxHeight"))
        if (fillWidth ||
            fillHeight ||
            weight != null ||
            minWidth != null ||
            maxWidth != null ||
            minHeight != null ||
            maxHeight != null
        ) {
            val args = mutableListOf<String>()
            if (minWidth != null) args += "minWidth: $minWidth"
            if (fillWidth || weight != null) {
                args += "maxWidth: .infinity"
            } else if (maxWidth != null) {
                args += "maxWidth: $maxWidth"
            }
            if (minHeight != null) args += "minHeight: $minHeight"
            if (fillHeight) {
                args += "maxHeight: .infinity"
            } else if (maxHeight != null) {
                args += "maxHeight: $maxHeight"
            }
            if (alignment != null && args.isNotEmpty()) args += "alignment: $alignment"
            if (args.isNotEmpty()) out += "frame(" + args.joinToString(", ") + ")"
        }
        val aspect = SwiftValues.number(node, "aspectRatio")
        if (aspect != null && aspect > 0.0) {
            out += "aspectRatio(" + SwiftValues.doubleLiteral(aspect) + ", contentMode: .fit)"
        }
        val margin = node.prop("margin")
        if (margin != null) {
            val insets = SwiftValues.insetsExpr(margin)
            if (insets != null) out += "padding($insets)"
        }
        return out
    }

    /** Stack spacing argument from a gap prop. */
    public fun spacingArg(node: MtNode): String? = SwiftValues.lengthExpr(node.prop("gap"))?.let { "spacing: $it" }

    /** Grid column definitions for a Grid node. */
    public fun gridColumns(node: MtNode): String {
        val columns = SwiftValues.number(node, "columns")?.toInt()
        val minItem = SwiftValues.lengthExpr(node.prop("minItemWidth"))
        val gap = SwiftValues.lengthExpr(node.prop("gap")) ?: "16"
        return when {
            columns != null && columns > 0 -> {
                "Array(repeating: GridItem(.flexible(), spacing: $gap), count: $columns)"
            }

            minItem != null -> {
                "[GridItem(.adaptive(minimum: $minItem), spacing: $gap)]"
            }

            else -> {
                "[GridItem(.adaptive(minimum: 160), spacing: $gap)]"
            }
        }
    }

    /** Writes the modifier chain for a node at the writer depth. */
    public fun writeModifiers(
        node: MtNode,
        ctx: SwiftRenderContext,
        writer: SwiftWriter,
    ) {
        writer.modifiers(modifiers(node, ctx))
    }

    /**
     * Action closure body for an onClick prop. Actions become model method
     * calls registered for stub generation; route props navigate instead.
     */
    public fun actionClosure(
        node: MtNode,
        ctx: SwiftRenderContext,
    ): String {
        val action = SwiftValues.string(node, "onClick")
        return when {
            action.isNotEmpty() -> {
                val method = SwiftNames.identifier(SwiftNames.camel(action, "performAction"))
                ctx.actions += method
                ctx.loss(SwiftLosses.ACTION_STUB)
                if (ctx.usesModel) "model.$method()" else "$method()"
            }

            else -> {
                ""
            }
        }
    }

    /** True when a node carries a route that resolves to a screen. */
    public fun hasRoute(
        node: MtNode,
        ctx: SwiftRenderContext,
    ): Boolean {
        val route = SwiftValues.string(node, "route")
        if (route.isEmpty()) return false
        return ctx.document.screens.any { it.route.trim('/') == route.trim('/') }
    }

    /** Route case expression for a node route prop. */
    public fun routeCaseExpr(
        node: MtNode,
        ctx: SwiftRenderContext,
    ): String? {
        val route = SwiftValues.string(node, "route")
        if (route.isEmpty()) return null
        val screen = ctx.document.screens.firstOrNull { it.route.trim('/') == route.trim('/') }
        return "." + SwiftNames.routeCase(route, screen?.name ?: route)
    }
}
