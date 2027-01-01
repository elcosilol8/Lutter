package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.runtime.multitarget.MtOffset
import dev.rotalex.lutter.runtime.multitarget.MtRect
import dev.rotalex.lutter.runtime.multitarget.MtSize

/**
 * Keyboard key categories the runtime distinguishes.
 */
public enum class DpKeyKind {
    Character,
    Enter,
    Escape,
    Tab,
    Backspace,
    Delete,
    ArrowLeft,
    ArrowRight,
    ArrowUp,
    ArrowDown,
    Home,
    End,
    PageUp,
    PageDown,
    Space,
    Function,
    Unknown,
}

/**
 * One key event with modifiers.
 */
public data class DpKeyEvent(
    public val kind: DpKeyKind,
    public val character: Char? = null,
    public val ctrl: Boolean = false,
    public val alt: Boolean = false,
    public val shift: Boolean = false,
    public val meta: Boolean = false,
    public val repeat: Boolean = false,
    public val timestampMs: Long = 0L,
) {
    /**
     * Chord string such as "ctrl+shift+k" for shortcut matching.
     */
    public fun chord(): String {
        val parts = mutableListOf<String>()
        if (ctrl) parts += "ctrl"
        if (alt) parts += "alt"
        if (shift) parts += "shift"
        if (meta) parts += "meta"
        parts +=
            when (kind) {
                DpKeyKind.Character -> character?.lowercaseChar()?.toString() ?: ""
                DpKeyKind.Space -> "space"
                else -> kind.name.lowercase()
            }
        return parts.filter { it.isNotEmpty() }.joinToString("+")
    }

    /**
     * True when this is a text-producing key press without
     * command modifiers.
     */
    public val isTextInput: Boolean
        get() = kind == DpKeyKind.Character && !ctrl && !alt && !meta
}

/**
 * Maps key events to editor/navigation actions with platform
 * conventions (ctrl vs meta for word operations).
 */
public object DpKeymap {
    /**
     * Action names understood by hosts.
     */
    public fun actionFor(
        event: DpKeyEvent,
        macStyle: Boolean = false,
    ): String? {
        val command = if (macStyle) event.meta else event.ctrl
        return when (event.kind) {
            DpKeyKind.Enter -> {
                "submit"
            }

            DpKeyKind.Escape -> {
                "dismiss"
            }

            DpKeyKind.Tab -> {
                if (event.shift) "focusPrevious" else "focusNext"
            }

            DpKeyKind.Backspace -> {
                when {
                    command -> "deleteToLineStart"
                    event.alt -> "deleteWordBackward"
                    else -> "deleteBackward"
                }
            }

            DpKeyKind.Delete -> {
                if (event.alt) "deleteWordForward" else "deleteForward"
            }

            DpKeyKind.ArrowLeft -> {
                when {
                    command && macStyle -> "lineStart"
                    event.alt || command -> "wordLeft"
                    else -> "moveLeft"
                }
            }

            DpKeyKind.ArrowRight -> {
                when {
                    command && macStyle -> "lineEnd"
                    event.alt || command -> "wordRight"
                    else -> "moveRight"
                }
            }

            DpKeyKind.ArrowUp -> {
                if (command) "documentStart" else "moveUp"
            }

            DpKeyKind.ArrowDown -> {
                if (command) "documentEnd" else "moveDown"
            }

            DpKeyKind.Home -> {
                "lineStart"
            }

            DpKeyKind.End -> {
                "lineEnd"
            }

            DpKeyKind.PageUp -> {
                "pageUp"
            }

            DpKeyKind.PageDown -> {
                "pageDown"
            }

            DpKeyKind.Character -> {
                when {
                    command && event.character?.lowercaseChar() == 'a' -> {
                        "selectAll"
                    }

                    command && event.character?.lowercaseChar() == 'z' -> {
                        if (event.shift) "redo" else "undo"
                    }

                    command && event.character?.lowercaseChar() == 'y' -> {
                        "redo"
                    }

                    command && event.character?.lowercaseChar() == 'c' -> {
                        "copy"
                    }

                    command && event.character?.lowercaseChar() == 'x' -> {
                        "cut"
                    }

                    command && event.character?.lowercaseChar() == 'v' -> {
                        "paste"
                    }

                    command && event.character?.lowercaseChar() == 'f' -> {
                        "find"
                    }

                    command && event.character?.lowercaseChar() == 's' -> {
                        "save"
                    }

                    else -> {
                        null
                    }
                }
            }

            else -> {
                null
            }
        }
    }
}

/**
 * IME composition state: composing text is shown underlined and
 * only committed into the editor on finish.
 */
public class DpImeComposition {
    /**
     * Text currently being composed.
     */
    public var composingText: String = ""
        private set

    /**
     * Cursor position inside the composition.
     */
    public var cursor: Int = 0
        private set

    /**
     * True while composing.
     */
    public val isComposing: Boolean get() = composingText.isNotEmpty()

    /**
     * Updates the composing region.
     */
    public fun update(
        text: String,
        cursor: Int = text.length,
    ) {
        composingText = text
        this.cursor = cursor.coerceIn(0, text.length)
    }

    /**
     * Commits the composition, returning the text to insert.
     */
    public fun commit(): String {
        val text = composingText
        composingText = ""
        cursor = 0
        return text
    }

    /**
     * Cancels composition without inserting.
     */
    public fun cancel() {
        composingText = ""
        cursor = 0
    }
}

/**
 * Chain layout: items linked head-to-tail along an axis with
 * packed, spread or spread-inside styles and optional weights,
 * as in ConstraintLayout chains.
 */
public object DpChainSolver {
    /**
     * Chain distribution style.
     */
    public enum class Style {
        Spread,
        SpreadInside,
        Packed,
    }

    /**
     * One chain member.
     */
    public data class Member(
        public val id: String,
        public val size: Double,
        public val weight: Double = 0.0,
        public val marginBefore: Double = 0.0,
        public val marginAfter: Double = 0.0,
    )

    /**
     * Placement along the axis.
     */
    public data class Placement(
        public val id: String,
        public val start: Double,
        public val size: Double,
    )

    /**
     * Solves a chain inside [available] space starting at [origin].
     * Weighted members absorb free space before style distribution.
     */
    public fun solve(
        members: List<Member>,
        available: Double,
        style: Style = Style.Spread,
        bias: Double = 0.5,
        origin: Double = 0.0,
    ): List<Placement> {
        if (members.isEmpty()) return emptyList()
        val margins = members.sumOf { it.marginBefore + it.marginAfter }
        val fixedSizes = members.sumOf { it.size }
        val free = available - margins - fixedSizes
        val totalWeight = members.sumOf { maxOf(0.0, it.weight) }
        val sizes =
            members.map { member ->
                if (totalWeight > 0.0 && free > 0.0) {
                    member.size + free * maxOf(0.0, member.weight) / totalWeight
                } else {
                    member.size
                }
            }
        val remaining = if (totalWeight > 0.0 && free > 0.0) 0.0 else maxOf(0.0, free)
        var leading = 0.0
        var between = 0.0
        when (style) {
            Style.Spread -> {
                val unit = remaining / (members.size + 1)
                leading = unit
                between = unit
            }

            Style.SpreadInside -> {
                between = if (members.size > 1) remaining / (members.size - 1) else 0.0
                if (members.size == 1) leading = remaining * bias
            }

            Style.Packed -> {
                leading = remaining * bias.coerceIn(0.0, 1.0)
            }
        }
        val placements = mutableListOf<Placement>()
        var cursor = origin + leading
        members.forEachIndexed { index, member ->
            cursor += member.marginBefore
            placements += Placement(member.id, cursor, sizes[index])
            cursor += sizes[index] + member.marginAfter + between
        }
        return placements
    }
}

/**
 * Percent/relative layout: children positioned and sized as
 * fractions of the parent, the classic RelativeLayout/percent
 * model used by some targets.
 */
public object DpPercentLayout {
    /**
     * One percent-positioned child.
     */
    public data class Child(
        public val id: String,
        public val leftFraction: Double = 0.0,
        public val topFraction: Double = 0.0,
        public val widthFraction: Double? = null,
        public val heightFraction: Double? = null,
        public val fixedSize: MtSize = MtSize.Zero,
        public val centerHorizontally: Boolean = false,
        public val centerVertically: Boolean = false,
    )

    /**
     * Places children inside [parent].
     */
    public fun solve(
        children: List<Child>,
        parent: MtRect,
    ): Map<String, MtRect> {
        val result = mutableMapOf<String, MtRect>()
        for (child in children) {
            val width =
                child.widthFraction?.let { parent.width * it }
                    ?: child.fixedSize.width
            val height =
                child.heightFraction?.let { parent.height * it }
                    ?: child.fixedSize.height
            val left =
                if (child.centerHorizontally) {
                    parent.left + (parent.width - width) / 2.0
                } else {
                    parent.left + parent.width * child.leftFraction
                }
            val top =
                if (child.centerVertically) {
                    parent.top + (parent.height - height) / 2.0
                } else {
                    parent.top + parent.height * child.topFraction
                }
            result[child.id] =
                MtRect.fromOffsetSize(
                    MtOffset(left, top),
                    MtSize(width, height),
                )
        }
        return result
    }
}

/**
 * Linear constraint solver for layout equations of the form
 * variable = coefficient * other + constant, resolved by
 * substitution with cycle detection. Covers the common
 * "width = 0.5 * parent", "left = sibling.right + 8" relations.
 */
public class DpLinearConstraints {
    private data class Equation(
        val coefficient: Double,
        val other: String?,
        val constant: Double,
    )

    private val equations = mutableMapOf<String, Equation>()
    private val constants = mutableMapOf<String, Double>()

    /**
     * Defines [variable] as a constant.
     */
    public fun define(
        variable: String,
        value: Double,
    ) {
        constants[variable] = value
        equations.remove(variable)
    }

    /**
     * Defines [variable] = [coefficient] * [other] + [constant].
     */
    public fun define(
        variable: String,
        coefficient: Double,
        other: String,
        constant: Double = 0.0,
    ) {
        equations[variable] = Equation(coefficient, other, constant)
        constants.remove(variable)
    }

    /**
     * Resolves [variable], or null when undefined or cyclic.
     */
    public fun resolve(variable: String): Double? = resolveInternal(variable, mutableSetOf())

    private fun resolveInternal(
        variable: String,
        visiting: MutableSet<String>,
    ): Double? {
        constants[variable]?.let { return it }
        val equation = equations[variable] ?: return null
        if (!visiting.add(variable)) return null
        val otherValue =
            equation.other?.let { resolveInternal(it, visiting) }
                ?: return null
        visiting.remove(variable)
        return equation.coefficient * otherValue + equation.constant
    }

    /**
     * Resolves every defined variable; cyclic ones are omitted.
     */
    public fun resolveAll(): Map<String, Double> {
        val result = mutableMapOf<String, Double>()
        for (variable in constants.keys + equations.keys) {
            resolve(variable)?.let { result[variable] = it }
        }
        return result
    }

    /**
     * Variables that cannot resolve (cycles or missing inputs).
     */
    public fun unresolved(): List<String> = (constants.keys + equations.keys).filter { resolve(it) == null }.sorted()
}
