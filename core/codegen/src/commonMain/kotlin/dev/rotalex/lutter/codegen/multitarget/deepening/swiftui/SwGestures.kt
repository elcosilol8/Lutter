package dev.rotalex.lutter.codegen.multitarget.deepening.swiftui

import dev.rotalex.lutter.model.multitarget.MtNode

/** Gesture, animation and transition modifier generation. */
public object SwGestures {
    /** Animation expression for an IR easing and duration. */
    public fun animation(
        easing: String,
        durationMillis: Double,
    ): String {
        val seconds = SwValues.number(durationMillis / 1000.0)
        return when (easing) {
            "linear" -> ".linear(duration: " + seconds + ")"
            "easeIn" -> ".easeIn(duration: " + seconds + ")"
            "easeOut" -> ".easeOut(duration: " + seconds + ")"
            "easeInOut" -> ".easeInOut(duration: " + seconds + ")"
            "spring" -> ".spring(response: " + seconds + ", dampingFraction: 0.8)"
            "bouncy" -> ".bouncy(duration: " + seconds + ")"
            "snappy" -> ".snappy(duration: " + seconds + ")"
            "smooth" -> ".smooth(duration: " + seconds + ")"
            else -> ".easeInOut(duration: " + seconds + ")"
        }
    }

    /** Animation modifier for a node with animation props. */
    public fun animationModifier(node: MtNode): SwModifier? {
        val duration = SwProps.num(node, "animationDuration", 0.0)
        if (duration <= 0.0) return null
        val easing = SwProps.text(node, "easing", "standard")
        val value = SwProps.text(node, "animatedValue", "isPresented")
        return SwModifier(
            "animation",
            animation(easing, duration) + ", value: " + SwNames.valueName(value),
            SwModifiers.Rank.INTERACTION,
        )
    }

    /** Transition modifier for a conditional node. */
    public fun transitionModifier(node: MtNode): SwModifier {
        val transition = SwProps.text(node, "transition", "opacity")
        val expression =
            when (transition) {
                "slide" -> ".slide"
                "scale" -> ".scale"
                "moveBottom" -> ".move(edge: .bottom)"
                "moveTop" -> ".move(edge: .top)"
                "moveLeading" -> ".move(edge: .leading)"
                "moveTrailing" -> ".move(edge: .trailing)"
                "opacityScale" -> ".opacity.combined(with: .scale)"
                else -> ".opacity"
            }
        return SwModifier("transition", expression, SwModifiers.Rank.INTERACTION)
    }

    /** Gesture modifiers declared by gesture props. */
    public fun gestureModifiers(node: MtNode): List<SwModifier> {
        val out = mutableListOf<SwModifier>()
        val longPress = SwProps.text(node, "onLongPress")
        if (longPress.isNotBlank()) {
            out +=
                SwModifier(
                    "onLongPressGesture",
                    "",
                    SwModifiers.Rank.INTERACTION,
                )
        }
        val doubleTap = SwProps.text(node, "onDoubleTap")
        if (doubleTap.isNotBlank()) {
            out +=
                SwModifier(
                    "onTapGesture",
                    "count: 2",
                    SwModifiers.Rank.INTERACTION,
                )
        }
        val swipe = SwProps.text(node, "onSwipe")
        if (swipe.isNotBlank()) {
            out +=
                SwModifier(
                    "gesture",
                    "DragGesture(minimumDistance: 24)",
                    SwModifiers.Rank.INTERACTION,
                )
        }
        if (SwProps.bool(node, "draggable")) {
            out +=
                SwModifier(
                    "draggable",
                    SwNames.stringLiteral(node.id.value),
                    SwModifiers.Rank.INTERACTION,
                )
        }
        if (SwProps.bool(node, "zoomable")) {
            out +=
                SwModifier(
                    "gesture",
                    "MagnifyGesture()",
                    SwModifiers.Rank.INTERACTION,
                )
        }
        return out
    }

    /** Context menu lines for a node with menu actions. */
    public fun contextMenuLines(
        node: MtNode,
        indent: String,
    ): List<String> {
        val actions =
            listOf("onEdit" to "Edit", "onShare" to "Share", "onDelete" to "Delete")
                .filter { SwProps.text(node, it.first).isNotBlank() }
        if (actions.isEmpty()) return emptyList()
        val lines = mutableListOf<String>()
        lines += indent + ".contextMenu {"
        for ((prop, label) in actions) {
            val role = if (prop == "onDelete") ", role: .destructive" else ""
            lines += indent + "    Button(" + SwNames.stringLiteral(label) + role + ") { " +
                SwExpr.actionBody(SwProps.text(node, prop)) + " }"
        }
        lines += indent + "}"
        return lines
    }

    /** Matched geometry effect modifier for shared transitions. */
    public fun matchedGeometryModifier(node: MtNode): SwModifier? {
        val name = SwProps.text(node, "transitionName")
        if (name.isBlank()) return null
        return SwModifier(
            "matchedGeometryEffect",
            "id: " + SwNames.stringLiteral(name) + ", in: namespace",
            SwModifiers.Rank.INTERACTION,
        )
    }
}
