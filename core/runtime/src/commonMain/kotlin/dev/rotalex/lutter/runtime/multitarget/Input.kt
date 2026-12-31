package dev.rotalex.lutter.runtime.multitarget

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Text input editing, form validation, focus management and
 * keyboard shortcuts. The editing model is the same one every target
 * needs: text plus selection plus IME composition range, with word
 * operations and undo.
 *
 * Selection range in a text field, anchor and active end.
 */
public data class MtTextSelection(
    public val start: Int,
    public val end: Int,
) {
    /**
     * True when the selection is just a caret.
     */
    public val isCollapsed: Boolean get() = start == end

    /**
     * Smaller endpoint.
     */
    public val min: Int get() = min(start, end)

    /**
     * Larger endpoint.
     */
    public val max: Int get() = max(start, end)

    /**
     * Selected character count.
     */
    public val length: Int get() = abs(end - start)

    public companion object {
        /**
         * Collapsed selection at [index].
         */
        public fun caret(index: Int): MtTextSelection = MtTextSelection(index, index)
    }
}

/**
 * Editable text model. Every mutation records undo history
 * and keeps the selection inside the text bounds.
 */
public class MtTextFieldModel(
    initialText: String = "",
    public val maxLength: Int = Int.MAX_VALUE,
    public val singleLine: Boolean = true,
) {
    /**
     * Current text.
     */
    public var text: String = initialText
        private set

    /**
     * Current selection.
     */
    public var selection: MtTextSelection =
        MtTextSelection.caret(initialText.length)
        private set

    /**
     * IME composition range, or null when not composing.
     */
    public var composing: MtTextSelection? = null
        private set

    private val undoStack = mutableListOf<Pair<String, MtTextSelection>>()
    private val redoStack = mutableListOf<Pair<String, MtTextSelection>>()

    /**
     * Selected text, empty for a caret.
     */
    public val selectedText: String
        get() = text.substring(selection.min, selection.max)

    /**
     * True when undo history exists.
     */
    public val canUndo: Boolean get() = undoStack.isNotEmpty()

    /**
     * True when redo history exists.
     */
    public val canRedo: Boolean get() = redoStack.isNotEmpty()

    private fun record() {
        undoStack += text to selection
        if (undoStack.size > 100) undoStack.removeAt(0)
        redoStack.clear()
    }

    private fun clampSelection(value: MtTextSelection): MtTextSelection =
        MtTextSelection(
            value.start.coerceIn(0, text.length),
            value.end.coerceIn(0, text.length),
        )

    /**
     * Replaces the whole text and moves the caret to the end.
     */
    public fun setText(value: String) {
        record()
        text = sanitize(value)
        selection = MtTextSelection.caret(text.length)
        composing = null
    }

    private fun sanitize(value: String): String {
        var result = value
        if (singleLine) result = result.replace("\n", " ").replace("\r", "")
        if (result.length > maxLength) result = result.substring(0, maxLength)
        return result
    }

    /**
     * Inserts text at the selection, replacing it.
     */
    public fun insert(value: String) {
        val insertion = sanitize(value)
        if (insertion.isEmpty() && selection.isCollapsed) return
        record()
        val room = maxLength - (text.length - selection.length)
        val clipped = if (insertion.length > room) insertion.substring(0, max(0, room)) else insertion
        text = text.substring(0, selection.min) + clipped + text.substring(selection.max)
        val caret = selection.min + clipped.length
        selection = MtTextSelection.caret(caret)
        composing = null
    }

    /**
     * Deletes the selection or the character before the caret.
     */
    public fun backspace() {
        if (!selection.isCollapsed) {
            insert("")
            return
        }
        if (selection.start == 0) return
        record()
        val index = selection.start
        text = text.substring(0, index - 1) + text.substring(index)
        selection = MtTextSelection.caret(index - 1)
    }

    /**
     * Deletes the selection or the character after the caret.
     */
    public fun deleteForward() {
        if (!selection.isCollapsed) {
            insert("")
            return
        }
        if (selection.start >= text.length) return
        record()
        val index = selection.start
        text = text.substring(0, index) + text.substring(index + 1)
        selection = MtTextSelection.caret(index)
    }

    /**
     * Deletes the word before the caret.
     */
    public fun deleteWordBack() {
        if (!selection.isCollapsed) {
            insert("")
            return
        }
        val target = wordBoundaryBefore(selection.start)
        if (target == selection.start) return
        record()
        text = text.substring(0, target) + text.substring(selection.start)
        selection = MtTextSelection.caret(target)
    }

    /**
     * Moves the caret by [delta] characters, optionally extending.
     */
    public fun moveCaret(
        delta: Int,
        extendSelection: Boolean = false,
    ) {
        val anchor = if (extendSelection) selection.start else selection.end + delta
        val active = (selection.end + delta).coerceIn(0, text.length)
        selection =
            if (extendSelection) {
                MtTextSelection(anchor.coerceIn(0, text.length), active)
            } else {
                MtTextSelection.caret(active)
            }
    }

    /**
     * Moves the caret to the previous word boundary.
     */
    public fun moveWordBack(extendSelection: Boolean = false) {
        val target = wordBoundaryBefore(selection.end)
        selection =
            if (extendSelection) {
                MtTextSelection(selection.start, target)
            } else {
                MtTextSelection.caret(target)
            }
    }

    /**
     * Moves the caret to the next word boundary.
     */
    public fun moveWordForward(extendSelection: Boolean = false) {
        val target = wordBoundaryAfter(selection.end)
        selection =
            if (extendSelection) {
                MtTextSelection(selection.start, target)
            } else {
                MtTextSelection.caret(target)
            }
    }

    /**
     * Moves the caret to the start of the text or line.
     */
    public fun moveToStart(extendSelection: Boolean = false) {
        val lineStart = text.lastIndexOf('\n', selection.end - 1) + 1
        selection =
            if (extendSelection) {
                MtTextSelection(selection.start, lineStart)
            } else {
                MtTextSelection.caret(lineStart)
            }
    }

    /**
     * Moves the caret to the end of the text or line.
     */
    public fun moveToEnd(extendSelection: Boolean = false) {
        val newline = text.indexOf('\n', selection.end)
        val lineEnd = if (newline < 0) text.length else newline
        selection =
            if (extendSelection) {
                MtTextSelection(selection.start, lineEnd)
            } else {
                MtTextSelection.caret(lineEnd)
            }
    }

    /**
     * Selects the whole text.
     */
    public fun selectAll() {
        selection = MtTextSelection(0, text.length)
    }

    /**
     * Selects the word around [index], for double tap.
     */
    public fun selectWordAt(index: Int) {
        if (text.isEmpty()) return
        val clamped = index.coerceIn(0, text.length - 1)
        if (!text[clamped].isLetterOrDigit()) {
            selection = MtTextSelection.caret(clamped)
            return
        }
        var start = clamped
        while (start > 0 && text[start - 1].isLetterOrDigit()) start--
        var end = clamped
        while (end < text.length && text[end].isLetterOrDigit()) end++
        selection = MtTextSelection(start, end)
    }

    /**
     * Sets the selection directly, clamped to the text.
     */
    public fun setSelection(value: MtTextSelection) {
        selection = clampSelection(value)
    }

    /**
     * Starts or updates IME composition text.
     */
    public fun setComposing(value: String) {
        val range = composing ?: selection
        text = text.substring(0, range.min) + value + text.substring(range.max)
        val end = range.min + value.length
        composing = MtTextSelection(range.min, end)
        selection = MtTextSelection.caret(end)
    }

    /**
     * Commits the composition as final text.
     */
    public fun commitComposing() {
        composing = null
    }

    /**
     * Undoes the last edit.
     */
    public fun undo(): Boolean {
        if (undoStack.isEmpty()) return false
        redoStack += text to selection
        val (previousText, previousSelection) = undoStack.removeAt(undoStack.size - 1)
        text = previousText
        selection = clampSelection(previousSelection)
        composing = null
        return true
    }

    /**
     * Redoes the last undone edit.
     */
    public fun redo(): Boolean {
        if (redoStack.isEmpty()) return false
        undoStack += text to selection
        val (nextText, nextSelection) = redoStack.removeAt(redoStack.size - 1)
        text = nextText
        selection = clampSelection(nextSelection)
        composing = null
        return true
    }

    /**
     * Handles a key event; returns true when consumed.
     */
    public fun onKey(event: MtKeyEvent): Boolean {
        if (!event.pressed) return false
        val word = event.modifiers.control || event.modifiers.alt
        return when (event.key) {
            "Backspace" -> {
                if (word) deleteWordBack() else backspace()
                true
            }

            "Delete" -> {
                deleteForward()
                true
            }

            "ArrowLeft" -> {
                if (word) {
                    moveWordBack(event.modifiers.shift)
                } else {
                    moveCaret(-1, event.modifiers.shift)
                }
                true
            }

            "ArrowRight" -> {
                if (word) {
                    moveWordForward(event.modifiers.shift)
                } else {
                    moveCaret(1, event.modifiers.shift)
                }
                true
            }

            "Home" -> {
                moveToStart(event.modifiers.shift)
                true
            }

            "End" -> {
                moveToEnd(event.modifiers.shift)
                true
            }

            "Enter" -> {
                if (singleLine) {
                    false
                } else {
                    insert("\n")
                    true
                }
            }

            "a", "A" -> {
                if (event.modifiers.command) {
                    selectAll()
                    true
                } else {
                    insert(event.key)
                    true
                }
            }

            "z", "Z" -> {
                if (event.modifiers.command) {
                    if (event.modifiers.shift) redo() else undo()
                    true
                } else {
                    insert(event.key)
                    true
                }
            }

            else -> {
                if (event.isTextKey) {
                    insert(event.key)
                    true
                } else {
                    false
                }
            }
        }
    }

    private fun wordBoundaryBefore(index: Int): Int {
        var i = index.coerceIn(0, text.length)
        while (i > 0 && text[i - 1] == ' ') i--
        while (i > 0 && text[i - 1] != ' ' && text[i - 1] != '\n') i--
        return i
    }

    private fun wordBoundaryAfter(index: Int): Int {
        var i = index.coerceIn(0, text.length)
        while (i < text.length && text[i] != ' ' && text[i] != '\n') i++
        while (i < text.length && text[i] == ' ') i++
        return i
    }
}

/**
 * One validation rule. Parameterized rules read their bound
 * from the rule argument, for example minLength:8.
 */
public data class MtValidationRule(
    public val name: String,
    public val argument: String = "",
    public val message: String = "",
) {
    public companion object {
        /**
         * Parses rule text such as required or minLength:8.
         */
        public fun parse(raw: String): MtValidationRule {
            val parts = raw.split(':', limit = 2)
            return MtValidationRule(parts[0].trim(), parts.getOrNull(1)?.trim() ?: "")
        }

        /**
         * Parses a comma-separated rule list.
         */
        public fun parseAll(raw: String): List<MtValidationRule> =
            raw
                .split(',')
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .map { parse(it) }
    }
}

/**
 * Outcome of validating one field.
 */
public data class MtValidationResult(
    public val valid: Boolean,
    public val errors: List<String> = emptyList(),
) {
    /**
     * First error message, or empty when valid.
     */
    public val firstError: String get() = errors.firstOrNull() ?: ""
}

/**
 * Field validator. Unknown rules are reported as errors so
 * typos in documents surface instead of silently passing.
 */
public object MtValidator {
    /**
     * Rule names without arguments.
     */
    public val simpleRules: Set<String> =
        setOf(
            "required",
            "email",
            "url",
            "numeric",
            "integer",
            "positive",
            "nonNegative",
            "alpha",
            "alphanumeric",
            "noSpaces",
            "phone",
            "date",
        )

    /**
     * Rule names taking a numeric or text argument.
     */
    public val parameterizedRules: Set<String> =
        setOf(
            "minLength",
            "maxLength",
            "min",
            "max",
            "pattern",
            "equalsField",
            "oneOf",
        )

    /**
     * Validates [value] against [rules].
     */
    public fun validate(
        value: MtValue,
        rules: List<MtValidationRule>,
        formValues: Map<String, MtValue> = emptyMap(),
    ): MtValidationResult {
        val errors = mutableListOf<String>()
        for (rule in rules) {
            val passed = check(rule, value, formValues)
            if (passed == null) {
                errors += "Unknown validation rule: " + rule.name
            } else if (!passed) {
                errors += rule.message.ifEmpty { defaultMessage(rule) }
            }
        }
        return MtValidationResult(errors.isEmpty(), errors)
    }

    private fun check(
        rule: MtValidationRule,
        value: MtValue,
        formValues: Map<String, MtValue>,
    ): Boolean? {
        val text = value.asDisplayText()
        return when (rule.name) {
            "required" -> {
                value.asDisplayText().isNotBlank()
            }

            "email" -> {
                isEmailLike(value.asDisplayText())
            }

            "url" -> {
                isUrlLike(value.asDisplayText())
            }

            "numeric" -> {
                value.asDisplayText().trim().toDoubleOrNull() != null
            }

            "integer" -> {
                value.asDisplayText().trim().toLongOrNull() != null
            }

            "positive" -> {
                value.asDouble() > 0.0
            }

            "nonNegative" -> {
                value.asDouble() >= 0.0
            }

            "alpha" -> {
                value.asDisplayText().all { it.isLetter() }
            }

            "alphanumeric" -> {
                value.asDisplayText().all { it.isLetterOrDigit() }
            }

            "noSpaces" -> {
                !value.asDisplayText().contains(' ')
            }

            "phone" -> {
                value.asDisplayText().count { it.isDigit() } >= 7
            }

            "date" -> {
                isIsoDate(value.asDisplayText())
            }

            "minLength" -> {
                text.length >= (rule.argument.toIntOrNull() ?: 0)
            }

            "maxLength" -> {
                text.length <= (rule.argument.toIntOrNull() ?: Int.MAX_VALUE)
            }

            "min" -> {
                value.asDouble() >= (rule.argument.toDoubleOrNull() ?: Double.NEGATIVE_INFINITY)
            }

            "max" -> {
                value.asDouble() <= (rule.argument.toDoubleOrNull() ?: Double.POSITIVE_INFINITY)
            }

            "pattern" -> {
                matchesSimplePattern(text, rule.argument)
            }

            "equalsField" -> {
                val other = formValues[rule.argument]
                other != null && mtValuesEqual(value, other)
            }

            "oneOf" -> {
                rule.argument.split('|').any { it.trim() == text }
            }

            else -> {
                null
            }
        }
    }

    private fun defaultMessage(rule: MtValidationRule): String =
        when (rule.name) {
            "required" -> "Value must not be empty."
            "email" -> "Value must look like an email address."
            "url" -> "Value must look like a URL."
            "numeric" -> "Value must be a number."
            "integer" -> "Value must be a whole number."
            "positive" -> "Value must be greater than zero."
            "nonNegative" -> "Value must not be negative."
            "alpha" -> "Value must contain letters only."
            "alphanumeric" -> "Value must contain letters and digits only."
            "noSpaces" -> "Value must not contain spaces."
            "phone" -> "Value must look like a phone number."
            "date" -> "Value must be an ISO date."
            "minLength" -> "Must be at least " + rule.argument + " characters"
            "maxLength" -> "Must be at most " + rule.argument + " characters"
            "min" -> "Must be at least " + rule.argument
            "max" -> "Must be at most " + rule.argument
            "pattern" -> "Does not match the required format"
            "equalsField" -> "Must match " + rule.argument
            "oneOf" -> "Must be one of " + rule.argument.replace('|', ',')
            else -> "Invalid value"
        }

    /**
     * Loose email shape check: one at sign, dotted domain.
     */
    public fun isEmailLike(text: String): Boolean {
        val trimmed = text.trim()
        val at = trimmed.indexOf('@')
        if (at <= 0 || at != trimmed.lastIndexOf('@')) return false
        val domain = trimmed.substring(at + 1)
        return domain.contains('.') &&
            !domain.startsWith(".") &&
            !domain.endsWith(".") &&
            !trimmed.contains(' ')
    }

    /**
     * Loose URL shape check with scheme and host.
     */
    public fun isUrlLike(text: String): Boolean {
        val trimmed = text.trim()
        val schemeEnd = trimmed.indexOf("://")
        if (schemeEnd <= 0) return false
        val host = trimmed.substring(schemeEnd + 3).substringBefore('/').substringBefore('?')
        return host.contains('.') && !host.contains(' ')
    }

    /**
     * ISO date shape check, year-month-day with sane ranges.
     */
    public fun isIsoDate(text: String): Boolean {
        val parts = text.trim().split('-')
        if (parts.size != 3) return false
        val year = parts[0].toIntOrNull() ?: return false
        val month = parts[1].toIntOrNull() ?: return false
        val day = parts[2].toIntOrNull() ?: return false
        return year in 1..9999 && month in 1..12 && day in 1..31
    }

    /**
     * Simple glob pattern: star matches any run, question
     *     matches one character. Avoids a regex dependency.
     */
    public fun matchesSimplePattern(
        text: String,
        pattern: String,
    ): Boolean {
        var t = 0
        var p = 0
        var starIndex = -1
        var starMatch = 0
        while (t < text.length) {
            when {
                p < pattern.length && (pattern[p] == '?' || pattern[p] == text[t]) -> {
                    t++
                    p++
                }

                p < pattern.length && pattern[p] == '*' -> {
                    starIndex = p
                    starMatch = t
                    p++
                }

                starIndex >= 0 -> {
                    p = starIndex + 1
                    starMatch++
                    t = starMatch
                }

                else -> {
                    return false
                }
            }
        }
        while (p < pattern.length && pattern[p] == '*') p++
        return p == pattern.length
    }
}

/**
 * Form state: field values, touched flags and validation
 * results aggregated from the fields of one screen.
 */
public class MtFormState(
    private val state: MtStateStore,
    public val formPath: String = "form",
) {
    private val fieldRules = mutableMapOf<String, List<MtValidationRule>>()
    private val touched = mutableSetOf<String>()

    /**
     * Registers validation rules for a field.
     */
    public fun registerField(
        name: String,
        rules: List<MtValidationRule>,
    ) {
        fieldRules[name] = rules
    }

    /**
     * Field value from state.
     */
    public fun value(name: String): MtValue = state.get(formPath + "." + name)

    /**
     * Writes a field value and marks it touched.
     */
    public fun setValue(
        name: String,
        value: MtValue,
    ) {
        touched += name
        state.set(formPath + "." + name, value, "form")
    }

    /**
     * True when the user edited the field.
     */
    public fun isTouched(name: String): Boolean = name in touched

    /**
     * Validation result for one field.
     */
    public fun validateField(name: String): MtValidationResult {
        val rules = fieldRules[name] ?: return MtValidationResult(true)
        val values = fieldRules.keys.associateWith { value(it) }
        return MtValidator.validate(value(name), rules, values)
    }

    /**
     * Errors per field, only for invalid fields.
     */
    public fun errors(): Map<String, List<String>> =
        fieldRules.keys
            .map { it to validateField(it) }
            .filter { !it.second.valid }
            .associate { it.first to it.second.errors }

    /**
     * True when every registered field validates.
     */
    public val isValid: Boolean get() = errors().isEmpty()

    /**
     * Marks every field touched, as on submit, and returns
     *     whether the form may proceed.
     */
    public fun submit(): Boolean {
        touched += fieldRules.keys
        val valid = isValid
        state.set(formPath + ".submitted", MtValue.Bool(true), "form")
        state.set(formPath + ".valid", MtValue.Bool(valid), "form")
        return valid
    }

    /**
     * Clears values and touched flags.
     */
    public fun reset() {
        touched.clear()
        state.set(formPath, MtValue.MapValue(emptyMap()), "form")
    }
}

/**
 * Directions for spatial focus navigation.
 */
public enum class MtFocusDirection { Left, Right, Up, Down, Next, Previous }

/**
 * Focus manager over a placed tree. Tab order follows
 * reading order; arrow keys move spatially to the nearest candidate
 * in that direction.
 */
public class MtFocusManager {
    /**
     * Currently focused node id.
     */
    public var focusedId: MtId? = null
        private set

    /**
     * Focusable placed nodes in reading order.
     */
    public fun focusable(root: MtPlacedNode): List<MtPlacedNode> = root.interactiveInReadingOrder()

    /**
     * Focuses a node by id when it is focusable.
     */
    public fun focus(
        root: MtPlacedNode,
        id: MtId,
    ): Boolean {
        val target = focusable(root).firstOrNull { it.id == id } ?: return false
        focusedId = target.id
        return true
    }

    /**
     * Clears focus.
     */
    public fun clear() {
        focusedId = null
    }

    /**
     * Moves focus in reading order, wrapping.
     */
    public fun move(
        root: MtPlacedNode,
        direction: MtFocusDirection,
    ): MtPlacedNode? {
        val nodes = focusable(root)
        if (nodes.isEmpty()) return null
        val currentIndex = nodes.indexOfFirst { it.id == focusedId }
        val next =
            when (direction) {
                MtFocusDirection.Next -> {
                    nodes[(currentIndex + 1).mod(nodes.size)]
                }

                MtFocusDirection.Previous -> {
                    nodes[(if (currentIndex <= 0) nodes.size else currentIndex) - 1]
                }

                else -> {
                    spatialTarget(nodes, direction) ?: return currentNode(nodes)
                }
            }
        focusedId = next.id
        return next
    }

    private fun currentNode(nodes: List<MtPlacedNode>): MtPlacedNode? = nodes.firstOrNull { it.id == focusedId }

    private fun spatialTarget(
        nodes: List<MtPlacedNode>,
        direction: MtFocusDirection,
    ): MtPlacedNode? {
        val current = currentNode(nodes) ?: return nodes.firstOrNull()
        val center = current.rect.center
        var best: MtPlacedNode? = null
        var bestScore = Double.POSITIVE_INFINITY
        for (candidate in nodes) {
            if (candidate.id == current.id) continue
            val c = candidate.rect.center
            val dx = c.x - center.x
            val dy = c.y - center.y
            val inDirection =
                when (direction) {
                    MtFocusDirection.Left -> dx < -1.0
                    MtFocusDirection.Right -> dx > 1.0
                    MtFocusDirection.Up -> dy < -1.0
                    MtFocusDirection.Down -> dy > 1.0
                    else -> false
                }
            if (!inDirection) continue
            val primary =
                if (direction == MtFocusDirection.Left ||
                    direction == MtFocusDirection.Right
                ) {
                    abs(dx)
                } else {
                    abs(dy)
                }
            val secondary =
                if (direction == MtFocusDirection.Left ||
                    direction == MtFocusDirection.Right
                ) {
                    abs(dy)
                } else {
                    abs(dx)
                }
            val score = primary + secondary * 2.0
            if (score < bestScore) {
                bestScore = score
                best = candidate
            }
        }
        return best
    }

    /**
     * Handles Tab and arrow keys. Returns true when focus
     *     moved and the key is consumed.
     */
    public fun onKey(
        root: MtPlacedNode,
        event: MtKeyEvent,
    ): Boolean {
        if (!event.pressed) return false
        val direction =
            when (event.key) {
                "Tab" -> {
                    if (event.modifiers.shift) {
                        MtFocusDirection.Previous
                    } else {
                        MtFocusDirection.Next
                    }
                }

                "ArrowLeft" -> {
                    MtFocusDirection.Left
                }

                "ArrowRight" -> {
                    MtFocusDirection.Right
                }

                "ArrowUp" -> {
                    MtFocusDirection.Up
                }

                "ArrowDown" -> {
                    MtFocusDirection.Down
                }

                else -> {
                    return false
                }
            }
        if (event.key != "Tab" && focusedId == null) return false
        return move(root, direction) != null
    }
}

/**
 * Keyboard shortcut registry mapping key combinations to
 * action strings, for example control+s to submit.
 */
public class MtShortcutRegistry {
    private val shortcuts = mutableMapOf<String, String>()

    /**
     * Registers a shortcut such as ctrl+shift+p.
     */
    public fun register(
        combination: String,
        action: String,
    ) {
        shortcuts[normalize(combination)] = action
    }

    /**
     * Removes a shortcut.
     */
    public fun unregister(combination: String) {
        shortcuts.remove(normalize(combination))
    }

    /**
     * Action for a key event, or null.
     */
    public fun actionFor(event: MtKeyEvent): String? {
        if (!event.pressed) return null
        val parts = mutableListOf<String>()
        if (event.modifiers.control) parts += "ctrl"
        if (event.modifiers.meta) parts += "meta"
        if (event.modifiers.alt) parts += "alt"
        if (event.modifiers.shift) parts += "shift"
        parts += event.key.lowercase()
        return shortcuts[parts.joinToString("+")]
    }

    /**
     * All registered combinations.
     */
    public fun combinations(): Set<String> = shortcuts.keys.toSet()

    private fun normalize(combination: String): String {
        val parts = combination.lowercase().split('+').map { it.trim() }
        val modifiers =
            listOf("ctrl", "meta", "alt", "shift")
                .filter {
                    it in parts ||
                        (it == "ctrl" && "control" in parts) ||
                        (it == "meta" && "cmd" in parts)
                }
        val key = parts.lastOrNull { it !in modifiers && it != "control" && it != "cmd" } ?: ""
        return (modifiers + key).joinToString("+")
    }
}
