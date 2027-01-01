package dev.rotalex.lutter.editing.multitarget

import kotlin.math.max
import kotlin.math.min

/**
 * Pure shortcut and command-palette models: key chords with platform
 * rendering, scopes and context expressions, conflict detection, chord
 * sequences, keymap import and export, and fuzzy palette ranking with
 * frecency.
 *
 * Host platform for shortcut rendering and reserved keys.
 */
public enum class ShortcutPlatform { MACOS, WINDOWS, LINUX, ANDROID }

/**
 * Keyboard modifier.
 */
public enum class KeyModifier { CONTROL, ALT, SHIFT, META }

/**
 * One key chord: modifiers plus a key name.
 */
public data class KeyChord(
    val modifiers: Set<KeyModifier> = emptySet(),
    val key: String,
) {
    /**
     * Canonical key name: single letters uppercased, known names normalized.
     */
    val normalizedKey: String get() = normalizeKey(key)

    /**
     * Whether this chord uses the platform command modifier.
     */
    public fun hasCommand(platform: ShortcutPlatform): Boolean =
        if (platform == ShortcutPlatform.MACOS) {
            KeyModifier.META in modifiers
        } else {
            KeyModifier.CONTROL in modifiers
        }

    /**
     * Display string for [platform], for example Cmd+Shift+S or Ctrl+Shift+S.
     */
    public fun display(platform: ShortcutPlatform): String {
        val parts = mutableListOf<String>()
        val order =
            listOf(
                KeyModifier.CONTROL,
                KeyModifier.ALT,
                KeyModifier.SHIFT,
                KeyModifier.META,
            )
        for (modifier in order) {
            if (modifier !in modifiers) continue
            parts +=
                when (modifier) {
                    KeyModifier.CONTROL -> if (platform == ShortcutPlatform.MACOS) "Ctrl" else "Ctrl"
                    KeyModifier.ALT -> if (platform == ShortcutPlatform.MACOS) "Option" else "Alt"
                    KeyModifier.SHIFT -> "Shift"
                    KeyModifier.META -> if (platform == ShortcutPlatform.MACOS) "Cmd" else "Meta"
                }
        }
        parts += displayKey(normalizedKey)
        return parts.joinToString("+")
    }

    /**
     * Compact symbol display for macOS menus.
     */
    public fun symbolDisplay(): String {
        val builder = StringBuilder()
        if (KeyModifier.CONTROL in modifiers) builder.append("⌃")
        if (KeyModifier.ALT in modifiers) builder.append("⌥")
        if (KeyModifier.SHIFT in modifiers) builder.append("⇧")
        if (KeyModifier.META in modifiers) builder.append("⌘")
        builder.append(displayKey(normalizedKey))
        return builder.toString()
    }

    /**
     * Spoken label for accessibility.
     */
    public fun spoken(platform: ShortcutPlatform): String = display(platform).replace("+", " plus ")

    public companion object {
        /**
         * Parse a chord such as "Mod+Shift+S", "Ctrl+Alt+Delete" or "F6".
         * Mod means Cmd on macOS and Ctrl elsewhere; resolved by [platform].
         */
        public fun parse(
            text: String,
            platform: ShortcutPlatform = ShortcutPlatform.WINDOWS,
        ): KeyChord? {
            val parts =
                text
                    .trim()
                    .split("+")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
            if (parts.isEmpty()) return null
            val modifiers = mutableSetOf<KeyModifier>()
            for (part in parts.dropLast(1)) {
                when (part.lowercase()) {
                    "ctrl", "control" -> {
                        modifiers += KeyModifier.CONTROL
                    }

                    "alt", "option" -> {
                        modifiers += KeyModifier.ALT
                    }

                    "shift" -> {
                        modifiers += KeyModifier.SHIFT
                    }

                    "cmd", "command", "meta", "super", "win" -> {
                        modifiers += KeyModifier.META
                    }

                    "mod" -> {
                        modifiers +=
                            if (platform == ShortcutPlatform.MACOS) {
                                KeyModifier.META
                            } else {
                                KeyModifier.CONTROL
                            }
                    }

                    else -> {
                        return null
                    }
                }
            }
            val key = normalizeKey(parts.last())
            if (key.isEmpty()) return null
            return KeyChord(modifiers, key)
        }

        /**
         * Normalize a key name.
         */
        public fun normalizeKey(key: String): String {
            val trimmed = key.trim()
            if (trimmed.length == 1) return trimmed.uppercase()
            return when (trimmed.lowercase()) {
                "esc", "escape" -> "Escape"
                "enter", "return" -> "Enter"
                "space", "spacebar" -> "Space"
                "del", "delete" -> "Delete"
                "backspace" -> "Backspace"
                "tab" -> "Tab"
                "left", "arrowleft" -> "ArrowLeft"
                "right", "arrowright" -> "ArrowRight"
                "up", "arrowup" -> "ArrowUp"
                "down", "arrowdown" -> "ArrowDown"
                "pageup" -> "PageUp"
                "pagedown" -> "PageDown"
                "home" -> "Home"
                "end" -> "End"
                else -> trimmed.replaceFirstChar { it.uppercase() }
            }
        }

        /**
         * Short display name for a normalized key.
         */
        public fun displayKey(key: String): String =
            when (key) {
                "ArrowLeft" -> "Left"
                "ArrowRight" -> "Right"
                "ArrowUp" -> "Up"
                "ArrowDown" -> "Down"
                "Escape" -> "Esc"
                else -> key
            }
    }
}

/**
 * Ordered sequence of chords, such as Ctrl+K then Ctrl+S.
 */
public data class ChordSequence(
    val chords: List<KeyChord>,
) {
    /**
     * Display string joining chords with a space.
     */
    public fun display(platform: ShortcutPlatform): String = chords.joinToString(" ") { it.display(platform) }

    public companion object {
        /**
         * Parse a space separated chord sequence.
         */
        public fun parse(
            text: String,
            platform: ShortcutPlatform = ShortcutPlatform.WINDOWS,
        ): ChordSequence? {
            val chords =
                text
                    .trim()
                    .split(Regex("\\s+"))
                    .filter { it.isNotEmpty() }
                    .map { KeyChord.parse(it, platform) ?: return null }
            return if (chords.isEmpty()) null else ChordSequence(chords)
        }
    }
}

/**
 * Editor command definition.
 */
public data class CommandDef(
    val id: String,
    val title: String,
    val category: String,
    val defaultChord: KeyChord? = null,
    val context: String = "",
    val keywords: List<String> = emptyList(),
    val scope: String = "global",
) {
    /**
     * Whether the command is enabled under [contextKeys].
     */
    public fun isEnabled(contextKeys: Set<String>): Boolean = ContextExpression.evaluate(context, contextKeys)
}

/**
 * Boolean context expressions over editor state keys.
 * Grammar: expr := or; or := and ("||" and)*; and := unary ("&&" unary)*;
 * unary := "!" unary | "(" expr ")" | identifier. Empty means always true.
 */
public object ContextExpression {
    /**
     * Evaluate [expression] against [keys]; malformed expressions are false.
     */
    public fun evaluate(
        expression: String,
        keys: Set<String>,
    ): Boolean {
        val trimmed = expression.trim()
        if (trimmed.isEmpty()) return true
        val parser = Parser(tokenize(trimmed), keys)
        val result = parser.parseOr() ?: return false
        return result && parser.atEnd()
    }

    /**
     * Identifiers referenced by [expression].
     */
    public fun identifiers(expression: String): Set<String> =
        tokenize(expression)
            .filter { token ->
                token.isNotEmpty() && token.first().isLetter()
            }.toSet()

    /**
     * Whether [expression] parses cleanly.
     */
    public fun isValid(expression: String): Boolean {
        if (expression.isBlank()) return true
        val parser = Parser(tokenize(expression), emptySet())
        return parser.parseOr() != null && parser.atEnd()
    }

    private fun tokenize(expression: String): List<String> {
        val tokens = mutableListOf<String>()
        var index = 0
        while (index < expression.length) {
            val ch = expression[index]
            when {
                ch.isWhitespace() -> {
                    index++
                }

                expression.startsWith("&&", index) -> {
                    tokens += "&&"
                    index += 2
                }

                expression.startsWith("||", index) -> {
                    tokens += "||"
                    index += 2
                }

                ch == '!' || ch == '(' || ch == ')' -> {
                    tokens += ch.toString()
                    index++
                }

                ch.isLetterOrDigit() || ch == '_' -> {
                    val start = index
                    while (index < expression.length &&
                        (expression[index].isLetterOrDigit() || expression[index] == '_')
                    ) {
                        index++
                    }
                    tokens += expression.substring(start, index)
                }

                else -> {
                    index++
                }
            }
        }
        return tokens
    }

    private class Parser(
        private val tokens: List<String>,
        private val keys: Set<String>,
    ) {
        private var index: Int = 0

        fun atEnd(): Boolean = index >= tokens.size

        fun parseOr(): Boolean? {
            var left = parseAnd() ?: return null
            while (index < tokens.size && tokens[index] == "||") {
                index++
                val right = parseAnd() ?: return null
                left = left || right
            }
            return left
        }

        private fun parseAnd(): Boolean? {
            var left = parseUnary() ?: return null
            while (index < tokens.size && tokens[index] == "&&") {
                index++
                val right = parseUnary() ?: return null
                left = left && right
            }
            return left
        }

        private fun parseUnary(): Boolean? {
            if (index >= tokens.size) return null
            return when (tokens[index]) {
                "!" -> {
                    index++
                    val inner = parseUnary() ?: return null
                    !inner
                }

                "(" -> {
                    index++
                    val inner = parseOr() ?: return null
                    if (index >= tokens.size || tokens[index] != ")") return null
                    index++
                    inner
                }

                else -> {
                    val name = tokens[index]
                    if (name == "&&" || name == "||" || name == ")") return null
                    index++
                    name in keys
                }
            }
        }
    }
}

/**
 * Shortcut binding conflict between two commands.
 */
public data class ShortcutConflict(
    val chord: KeyChord,
    val scope: String,
    val commandIds: List<String>,
)

/**
 * Command registry with user remapping and conflict detection.
 */
public class CommandRegistry(
    commands: List<CommandDef> = DefaultCommands.commands,
) {
    private val byId = LinkedHashMap<String, CommandDef>()
    private val overrides = mutableMapOf<String, KeyChord?>()

    init {
        for (command in commands) byId[command.id] = command
    }

    /**
     * All registered commands.
     */
    public fun all(): List<CommandDef> = byId.values.toList()

    /**
     * Command by [id], or null.
     */
    public fun byId(id: String): CommandDef? = byId[id]

    /**
     * Register or replace a command.
     */
    public fun register(command: CommandDef) {
        byId[command.id] = command
    }

    /**
     * Effective chord for [commandId] after user overrides.
     */
    public fun chordFor(commandId: String): KeyChord? {
        if (commandId in overrides) return overrides[commandId]
        return byId[commandId]?.defaultChord
    }

    /**
     * Remap [commandId] to [chord]; null unbinds it.
     */
    public fun remap(
        commandId: String,
        chord: KeyChord?,
    ) {
        overrides[commandId] = chord
    }

    /**
     * Restore the default binding of [commandId].
     */
    public fun resetBinding(commandId: String) {
        overrides.remove(commandId)
    }

    /**
     * Restore every default binding.
     */
    public fun resetAllBindings() {
        overrides.clear()
    }

    /**
     * Whether [commandId] has a user override.
     */
    public fun isRemapped(commandId: String): Boolean = commandId in overrides

    /**
     * Commands bound to [chord] in [scope] or the global scope.
     */
    public fun commandsForChord(
        chord: KeyChord,
        scope: String = "global",
    ): List<CommandDef> =
        byId.values.filter { command ->
            (command.scope == scope || command.scope == "global") &&
                chordFor(command.id) == chord
        }

    /**
     * Resolve a chord press under [contextKeys]; scoped enabled commands win.
     */
    public fun resolve(
        chord: KeyChord,
        contextKeys: Set<String>,
        scope: String = "global",
    ): CommandDef? {
        val candidates =
            commandsForChord(chord, scope)
                .filter { it.isEnabled(contextKeys) }
        return candidates.firstOrNull { it.scope == scope } ?: candidates.firstOrNull()
    }

    /**
     * All binding conflicts: same chord and scope on multiple commands
     * whose contexts can hold at the same time.
     */
    public fun conflicts(): List<ShortcutConflict> {
        val groups = mutableMapOf<Pair<KeyChord, String>, MutableList<CommandDef>>()
        for (command in byId.values) {
            val chord = chordFor(command.id) ?: continue
            groups.getOrPut(chord to command.scope) { mutableListOf() } += command
        }
        val conflicts = mutableListOf<ShortcutConflict>()
        for ((key, commands) in groups) {
            if (commands.size < 2) continue
            val overlapping =
                commands.filter { command ->
                    commands.any { other ->
                        other.id != command.id && contextsCanOverlap(command.context, other.context)
                    }
                }
            if (overlapping.size >= 2) {
                conflicts +=
                    ShortcutConflict(
                        chord = key.first,
                        scope = key.second,
                        commandIds = overlapping.map { it.id }.sorted(),
                    )
            }
        }
        return conflicts.sortedBy { it.chord.display(ShortcutPlatform.WINDOWS) }
    }

    private fun contextsCanOverlap(
        first: String,
        second: String,
    ): Boolean {
        if (first.isBlank() || second.isBlank()) return true
        val firstIds = ContextExpression.identifiers(first)
        val secondIds = ContextExpression.identifiers(second)
        val negatedInFirst = negatedIdentifiers(first)
        val negatedInSecond = negatedIdentifiers(second)
        if (firstIds.any { it in negatedInSecond && it !in negatedInFirst }) return false
        if (secondIds.any { it in negatedInFirst && it !in negatedInSecond }) return false
        return true
    }

    private fun negatedIdentifiers(expression: String): Set<String> {
        val result = mutableSetOf<String>()
        val compact = expression.replace(" ", "")
        var index = 0
        while (index < compact.length) {
            if (compact[index] == '!' &&
                index + 1 < compact.length &&
                compact[index + 1].isLetter()
            ) {
                var end = index + 1
                while (end < compact.length &&
                    (compact[end].isLetterOrDigit() || compact[end] == '_')
                ) {
                    end++
                }
                result += compact.substring(index + 1, end)
                index = end
            } else {
                index++
            }
        }
        return result
    }

    /**
     * Commands grouped by category for the cheat sheet.
     */
    public fun byCategory(): Map<String, List<CommandDef>> =
        byId.values
            .groupBy { it.category }
            .mapValues { (_, commands) -> commands.sortedBy { it.title } }

    /**
     * Plain text cheat sheet for [platform].
     */
    public fun cheatSheet(platform: ShortcutPlatform): String {
        val builder = StringBuilder()
        for ((category, commands) in byCategory().entries.sortedBy { it.key }) {
            builder.append(category).append("\n")
            for (command in commands) {
                val chord = chordFor(command.id)
                builder.append("  ").append(command.title)
                if (chord != null) {
                    builder.append(" — ").append(chord.display(platform))
                }
                builder.append("\n")
            }
        }
        return builder.toString().trimEnd()
    }

    /**
     * Export user overrides as "commandId = Chord" lines.
     */
    public fun exportKeymap(platform: ShortcutPlatform): String =
        overrides.entries.sortedBy { it.key }.joinToString("\n") { (id, chord) ->
            id + " = " + (chord?.display(platform) ?: "none")
        }

    /**
     * Import keymap lines; returns problems for unknown ids or bad chords.
     */
    public fun importKeymap(
        text: String,
        platform: ShortcutPlatform,
    ): List<String> {
        val problems = mutableListOf<String>()
        for (rawLine in text.lines()) {
            val line = rawLine.trim()
            if (line.isEmpty() || line.startsWith("#")) continue
            val parts = line.split("=", limit = 2).map { it.trim() }
            if (parts.size != 2) {
                problems += "malformed line: " + line
                continue
            }
            val id = parts[0]
            if (id !in byId) {
                problems += "unknown command: " + id
                continue
            }
            if (parts[1].equals("none", ignoreCase = true)) {
                remap(id, null)
            } else {
                val chord = KeyChord.parse(parts[1], platform)
                if (chord == null) {
                    problems += "bad chord for " + id + ": " + parts[1]
                } else {
                    remap(id, chord)
                }
            }
        }
        return problems
    }

    /**
     * Difference between current bindings and defaults.
     */
    public fun keymapDiff(): List<String> =
        overrides.entries.sortedBy { it.key }.map { (id, chord) ->
            val default = byId[id]?.defaultChord
            id + ": " + (default?.display(ShortcutPlatform.WINDOWS) ?: "none") +
                " -> " + (chord?.display(ShortcutPlatform.WINDOWS) ?: "none")
        }
}

/**
 * Reserved system shortcuts that must not be remapped onto commands.
 */
public object ReservedShortcuts {
    /**
     * Whether [chord] is reserved by [platform].
     */
    public fun isReserved(
        chord: KeyChord,
        platform: ShortcutPlatform,
    ): Boolean {
        val key = chord.normalizedKey
        return when (platform) {
            ShortcutPlatform.MACOS -> {
                when {
                    KeyModifier.META in chord.modifiers && key in setOf("Q", "H", "M", "Tab", "Space") -> true

                    KeyModifier.META in chord.modifiers &&
                        KeyModifier.ALT in chord.modifiers &&
                        key == "Escape" -> true

                    else -> false
                }
            }

            ShortcutPlatform.WINDOWS -> {
                when {
                    KeyModifier.META in chord.modifiers && key in setOf("L", "D", "E", "Tab") -> true

                    KeyModifier.CONTROL in chord.modifiers &&
                        KeyModifier.ALT in chord.modifiers &&
                        key == "Delete" -> true

                    KeyModifier.ALT in chord.modifiers && key == "Tab" -> true

                    KeyModifier.ALT in chord.modifiers && key == "F4" -> true

                    else -> false
                }
            }

            ShortcutPlatform.LINUX -> {
                when {
                    KeyModifier.ALT in chord.modifiers && key == "Tab" -> true

                    KeyModifier.CONTROL in chord.modifiers &&
                        KeyModifier.ALT in chord.modifiers &&
                        key in setOf("Delete", "Backspace") -> true

                    else -> false
                }
            }

            ShortcutPlatform.ANDROID -> {
                false
            }
        }
    }

    /**
     * Validation problem for assigning [chord] on [platform], or null.
     */
    public fun validateAssignment(
        chord: KeyChord,
        platform: ShortcutPlatform,
    ): String? =
        when {
            isReserved(chord, platform) -> {
                "reserved by the operating system"
            }

            chord.modifiers.isEmpty() && chord.normalizedKey.length == 1 -> {
                "single key bindings only work outside text editing"
            }

            else -> {
                null
            }
        }
}

/**
 * Stateful matcher for chord sequences with a timeout.
 */
public class SequenceMatcher(
    private val sequences: Map<ChordSequence, String>,
    private val timeoutMs: Long = 1_200L,
) {
    private val pending = mutableListOf<KeyChord>()
    private var lastChordAtMs: Long = 0L

    /**
     * Outcome of feeding one chord.
     */
    public sealed interface Result {
        /**
         * Sequence completed for [commandId].
         */
        public data class Matched(
            val commandId: String,
        ) : Result

        /**
         * Prefix matched; waiting for more chords.
         */
        public data object Pending : Result

        /**
         * No sequence starts this way.
         */
        public data object NoMatch : Result
    }

    /**
     * Feed [chord] pressed at [nowMs].
     */
    public fun feed(
        chord: KeyChord,
        nowMs: Long,
    ): Result {
        if (pending.isNotEmpty() && nowMs - lastChordAtMs > timeoutMs) pending.clear()
        pending += chord
        lastChordAtMs = nowMs
        val exact = sequences.entries.firstOrNull { it.key.chords == pending }
        if (exact != null) {
            pending.clear()
            return Result.Matched(exact.value)
        }
        val isPrefix =
            sequences.keys.any { sequence ->
                sequence.chords.size > pending.size &&
                    sequence.chords.subList(0, pending.size) == pending
            }
        if (isPrefix) return Result.Pending
        pending.clear()
        val restart = sequences.entries.firstOrNull { it.key.chords == listOf(chord) }
        return if (restart != null) Result.Matched(restart.value) else Result.NoMatch
    }

    /**
     * Whether a partial sequence is waiting.
     */
    public fun isPending(): Boolean = pending.isNotEmpty()

    /**
     * Abandon the partial sequence.
     */
    public fun reset() {
        pending.clear()
    }
}

/**
 * Command usage history for palette frecency.
 */
public class CommandUsage {
    private val counts = mutableMapOf<String, Int>()
    private val lastUsedAtMs = mutableMapOf<String, Long>()
    private val recent = mutableListOf<String>()

    /**
     * Record running [commandId] at [nowMs].
     */
    public fun record(
        commandId: String,
        nowMs: Long,
    ) {
        counts[commandId] = (counts[commandId] ?: 0) + 1
        lastUsedAtMs[commandId] = nowMs
        recent.remove(commandId)
        recent.add(0, commandId)
        while (recent.size > 30) recent.removeAt(recent.lastIndex)
    }

    /**
     * Run count for [commandId].
     */
    public fun count(commandId: String): Int = counts[commandId] ?: 0

    /**
     * Recently run command ids, most recent first.
     */
    public fun recentIds(limit: Int = 10): List<String> = recent.take(max(0, limit))

    /**
     * Frecency score: frequency weighted by recency decay over days.
     */
    public fun frecency(
        commandId: String,
        nowMs: Long,
    ): Double {
        val count = count(commandId)
        if (count == 0) return 0.0
        val last = lastUsedAtMs[commandId] ?: return 0.0
        val ageDays = max(0L, nowMs - last).toDouble() / 86_400_000.0
        val decay = 1.0 / (1.0 + ageDays)
        return count * decay
    }
}

/**
 * One ranked palette row.
 */
public data class PaletteResult(
    val command: CommandDef,
    val score: Int,
    val matchedIndices: List<Int>,
    val enabled: Boolean,
)

/**
 * Fuzzy command palette search and ranking.
 */
public object CommandPalette {
    /**
     * Fuzzy score of [query] against [text]; null when not a subsequence match.
     * Word starts, camel humps and consecutive runs score higher.
     */
    public fun fuzzyScore(
        query: String,
        text: String,
    ): Pair<Int, List<Int>>? {
        if (query.isEmpty()) return 0 to emptyList()
        val lowerQuery = query.lowercase()
        val lowerText = text.lowercase()
        var score = 0
        var queryIndex = 0
        var previousMatched = false
        val indices = mutableListOf<Int>()
        for (index in text.indices) {
            if (queryIndex >= lowerQuery.length) break
            if (lowerText[index] == lowerQuery[queryIndex]) {
                var points = 10
                if (index == 0) {
                    points += 15
                } else if (!text[index - 1].isLetterOrDigit()) {
                    points += 12
                } else if (text[index].isUpperCase() && text[index - 1].isLowerCase()) {
                    points += 8
                }
                if (previousMatched) points += 6
                score += points
                indices += index
                queryIndex++
                previousMatched = true
            } else {
                previousMatched = false
            }
        }
        if (queryIndex < lowerQuery.length) return null
        score -= min(20, text.length - query.length)
        return score to indices
    }

    /**
     * Ranked palette results for [query]. Empty query shows recent then
     * frequent commands. Disabled commands sink but stay visible.
     */
    public fun search(
        registry: CommandRegistry,
        query: String,
        contextKeys: Set<String>,
        usage: CommandUsage = CommandUsage(),
        nowMs: Long = 0L,
        limit: Int = 30,
    ): List<PaletteResult> {
        val trimmed = query.trim()
        val results = mutableListOf<PaletteResult>()
        for (command in registry.all()) {
            val enabled = command.isEnabled(contextKeys)
            if (trimmed.isEmpty()) {
                val recentBoost = if (command.id in usage.recentIds(10)) 50 else 0
                val score = recentBoost + (usage.frecency(command.id, nowMs) * 5).toInt()
                results += PaletteResult(command, score, emptyList(), enabled)
                continue
            }
            val titleMatch = fuzzyScore(trimmed, command.title)
            val keywordMatch =
                command.keywords
                    .mapNotNull { fuzzyScore(trimmed, it) }
                    .maxByOrNull { it.first }
            val categoryMatch = fuzzyScore(trimmed, command.category)
            val idMatch = fuzzyScore(trimmed, command.id)
            val best =
                listOfNotNull(
                    titleMatch?.let { it.first + 30 to it.second },
                    keywordMatch?.let { it.first to emptyList<Int>() },
                    categoryMatch?.let { it.first - 10 to emptyList<Int>() },
                    idMatch?.let { it.first - 5 to emptyList<Int>() },
                ).maxByOrNull { it.first } ?: continue
            var score = best.first
            score += (usage.frecency(command.id, nowMs) * 2).toInt().coerceAtMost(20)
            if (!enabled) score -= 40
            results += PaletteResult(command, score, best.second, enabled)
        }
        return results
            .sortedWith(
                compareByDescending<PaletteResult> { it.score }
                    .thenBy { it.command.category }
                    .thenBy { it.command.title },
            ).take(max(0, limit))
    }

    /**
     * Palette results grouped by category, preserving rank inside groups.
     */
    public fun grouped(results: List<PaletteResult>): Map<String, List<PaletteResult>> =
        results.groupBy { it.command.category }

    /**
     * Highlight segments of [title] for [matchedIndices] as (text, highlighted).
     */
    public fun highlight(
        title: String,
        matchedIndices: List<Int>,
    ): List<Pair<String, Boolean>> {
        if (matchedIndices.isEmpty()) return listOf(title to false)
        val matched = matchedIndices.toSet()
        val segments = mutableListOf<Pair<String, Boolean>>()
        val builder = StringBuilder()
        var currentHighlighted: Boolean? = null
        for (index in title.indices) {
            val highlighted = index in matched
            if (currentHighlighted != null && highlighted != currentHighlighted) {
                segments += builder.toString() to currentHighlighted
                builder.clear()
            }
            builder.append(title[index])
            currentHighlighted = highlighted
        }
        if (builder.isNotEmpty()) {
            segments += builder.toString() to (currentHighlighted ?: false)
        }
        return segments
    }
}

/**
 * Palette session state: query, selection and navigation.
 */
public class PaletteSession(
    private val registry: CommandRegistry,
    private val usage: CommandUsage = CommandUsage(),
) {
    /**
     * Current query text.
     */
    public var query: String = ""
        private set

    /**
     * Selected result index.
     */
    public var selectedIndex: Int = 0
        private set

    private var results: List<PaletteResult> = emptyList()

    /**
     * Update the query and recompute results.
     */
    public fun updateQuery(
        newQuery: String,
        contextKeys: Set<String>,
        nowMs: Long = 0L,
    ): List<PaletteResult> {
        query = newQuery
        results = CommandPalette.search(registry, newQuery, contextKeys, usage, nowMs)
        selectedIndex = 0
        return results
    }

    /**
     * Current results.
     */
    public fun currentResults(): List<PaletteResult> = results

    /**
     * Move selection by [delta], wrapping around.
     */
    public fun moveSelection(delta: Int): Int {
        if (results.isEmpty()) {
            selectedIndex = 0
            return selectedIndex
        }
        selectedIndex = (selectedIndex + delta).mod(results.size)
        return selectedIndex
    }

    /**
     * Selected result, or null.
     */
    public fun selected(): PaletteResult? = results.getOrNull(selectedIndex)

    /**
     * Confirm selection; records usage and returns the command when enabled.
     */
    public fun confirm(nowMs: Long): CommandDef? {
        val result = selected() ?: return null
        if (!result.enabled) return null
        usage.record(result.command.id, nowMs)
        return result.command
    }
}

/**
 * Built-in command catalog with default bindings.
 */
public object DefaultCommands {
    /**
     * All default commands.
     */
    public val commands: List<CommandDef> =
        listOf(
            CommandDef(
                id = "file.new",
                title = "New Document",
                category = "File",
                defaultChord = KeyChord.parse("Mod+N"),
                context = "",
                keywords = listOf("create", "blank"),
            ),
            CommandDef(
                id = "file.open",
                title = "Open Document",
                category = "File",
                defaultChord = KeyChord.parse("Mod+O"),
                context = "",
                keywords = listOf("load"),
            ),
            CommandDef(
                id = "file.save",
                title = "Save",
                category = "File",
                defaultChord = KeyChord.parse("Mod+S"),
                context = "documentOpen",
                keywords = listOf("write"),
            ),
            CommandDef(
                id = "file.saveAll",
                title = "Save All",
                category = "File",
                defaultChord = KeyChord.parse("Mod+Shift+S"),
                context = "documentOpen",
                keywords = listOf("write", "everything"),
            ),
            CommandDef(
                id = "file.duplicate",
                title = "Duplicate Document",
                category = "File",
                defaultChord = KeyChord.parse("Mod+Shift+D"),
                context = "documentOpen",
                keywords = listOf("copy"),
            ),
            CommandDef(
                id = "file.rename",
                title = "Rename Document",
                category = "File",
                defaultChord = KeyChord.parse("F2"),
                context = "documentOpen",
                keywords = listOf("name"),
            ),
            CommandDef(
                id = "file.trash",
                title = "Move to Trash",
                category = "File",
                defaultChord = KeyChord.parse("Mod+Backspace"),
                context = "documentOpen",
                keywords = listOf("delete"),
            ),
            CommandDef(
                id = "file.export",
                title = "Export",
                category = "File",
                defaultChord = KeyChord.parse("Mod+E"),
                context = "documentOpen",
                keywords = listOf("generate", "code"),
            ),
            CommandDef(
                id = "file.exportAll",
                title = "Export All Targets",
                category = "File",
                defaultChord = KeyChord.parse("Mod+Shift+E"),
                context = "documentOpen",
                keywords = listOf("generate", "everything"),
            ),
            CommandDef(
                id = "file.import",
                title = "Import",
                category = "File",
                defaultChord = KeyChord.parse("Mod+Shift+O"),
                context = "",
                keywords = listOf("load", "file"),
            ),
            CommandDef(
                id = "file.closeTab",
                title = "Close Tab",
                category = "File",
                defaultChord = KeyChord.parse("Mod+W"),
                context = "documentOpen",
                keywords = listOf("close"),
            ),
            CommandDef(
                id = "file.reopenTab",
                title = "Reopen Closed Tab",
                category = "File",
                defaultChord = KeyChord.parse("Mod+Shift+T"),
                context = "",
                keywords = listOf("restore", "tab"),
            ),
            CommandDef(
                id = "file.nextTab",
                title = "Next Tab",
                category = "File",
                defaultChord = KeyChord.parse("Mod+Tab"),
                context = "documentOpen",
                keywords = listOf("switch"),
            ),
            CommandDef(
                id = "file.prevTab",
                title = "Previous Tab",
                category = "File",
                defaultChord = KeyChord.parse("Mod+Shift+Tab"),
                context = "documentOpen",
                keywords = listOf("switch", "back"),
            ),
            CommandDef(
                id = "edit.undo",
                title = "Undo",
                category = "Edit",
                defaultChord = KeyChord.parse("Mod+Z"),
                context = "canUndo",
                keywords = listOf("revert"),
            ),
            CommandDef(
                id = "edit.redo",
                title = "Redo",
                category = "Edit",
                defaultChord = KeyChord.parse("Mod+Shift+Z"),
                context = "canRedo",
                keywords = listOf("reapply"),
            ),
            CommandDef(
                id = "edit.cut",
                title = "Cut",
                category = "Edit",
                defaultChord = KeyChord.parse("Mod+X"),
                context = "hasSelection",
                keywords = listOf("clipboard"),
            ),
            CommandDef(
                id = "edit.copy",
                title = "Copy",
                category = "Edit",
                defaultChord = KeyChord.parse("Mod+C"),
                context = "hasSelection",
                keywords = listOf("clipboard", "duplicate"),
            ),
            CommandDef(
                id = "edit.paste",
                title = "Paste",
                category = "Edit",
                defaultChord = KeyChord.parse("Mod+V"),
                context = "documentOpen",
                keywords = listOf("clipboard", "insert"),
            ),
            CommandDef(
                id = "edit.pasteStyle",
                title = "Paste Style",
                category = "Edit",
                defaultChord = KeyChord.parse("Mod+Alt+V"),
                context = "hasSelection",
                keywords = listOf("appearance"),
            ),
            CommandDef(
                id = "edit.delete",
                title = "Delete Selection",
                category = "Edit",
                defaultChord = KeyChord.parse("Delete"),
                context = "hasSelection",
                keywords = listOf("remove"),
            ),
            CommandDef(
                id = "edit.selectAll",
                title = "Select All",
                category = "Edit",
                defaultChord = KeyChord.parse("Mod+A"),
                context = "documentOpen",
                keywords = listOf("everything"),
            ),
            CommandDef(
                id = "edit.selectNone",
                title = "Select None",
                category = "Edit",
                defaultChord = KeyChord.parse("Mod+Shift+A"),
                context = "hasSelection",
                keywords = listOf("deselect"),
            ),
            CommandDef(
                id = "edit.selectParent",
                title = "Select Parent",
                category = "Edit",
                defaultChord = KeyChord.parse("Escape"),
                context = "hasSelection",
                keywords = listOf("up", "level"),
            ),
            CommandDef(
                id = "edit.selectChildren",
                title = "Select Children",
                category = "Edit",
                defaultChord = KeyChord.parse("Mod+Alt+Enter"),
                context = "hasSelection",
                keywords = listOf("down", "level"),
            ),
            CommandDef(
                id = "edit.duplicateNode",
                title = "Duplicate Node",
                category = "Edit",
                defaultChord = KeyChord.parse("Mod+D"),
                context = "hasSelection",
                keywords = listOf("clone"),
            ),
            CommandDef(
                id = "edit.group",
                title = "Group Selection",
                category = "Edit",
                defaultChord = KeyChord.parse("Mod+G"),
                context = "hasSelection",
                keywords = listOf("container"),
            ),
            CommandDef(
                id = "edit.ungroup",
                title = "Ungroup",
                category = "Edit",
                defaultChord = KeyChord.parse("Mod+Shift+G"),
                context = "hasSelection",
                keywords = listOf("explode"),
            ),
            CommandDef(
                id = "edit.bringForward",
                title = "Bring Forward",
                category = "Edit",
                defaultChord = KeyChord.parse("Mod+]"),
                context = "hasSelection",
                keywords = listOf("z", "order", "up"),
            ),
            CommandDef(
                id = "edit.sendBackward",
                title = "Send Backward",
                category = "Edit",
                defaultChord = KeyChord.parse("Mod+["),
                context = "hasSelection",
                keywords = listOf("z", "order", "down"),
            ),
            CommandDef(
                id = "edit.bringToFront",
                title = "Bring to Front",
                category = "Edit",
                defaultChord = KeyChord.parse("Mod+Shift+]"),
                context = "hasSelection",
                keywords = listOf("z", "order", "top"),
            ),
            CommandDef(
                id = "edit.sendToBack",
                title = "Send to Back",
                category = "Edit",
                defaultChord = KeyChord.parse("Mod+Shift+["),
                context = "hasSelection",
                keywords = listOf("z", "order", "bottom"),
            ),
            CommandDef(
                id = "edit.renameNode",
                title = "Rename Node",
                category = "Edit",
                defaultChord = KeyChord.parse("Mod+R"),
                context = "hasSelection",
                keywords = listOf("label"),
            ),
            CommandDef(
                id = "edit.lockNode",
                title = "Lock Node",
                category = "Edit",
                defaultChord = KeyChord.parse("Mod+L"),
                context = "hasSelection",
                keywords = listOf("protect"),
            ),
            CommandDef(
                id = "edit.hideNode",
                title = "Hide Node",
                category = "Edit",
                defaultChord = KeyChord.parse("Mod+H"),
                context = "hasSelection",
                keywords = listOf("visibility"),
            ),
            CommandDef(
                id = "edit.showAll",
                title = "Show All Nodes",
                category = "Edit",
                defaultChord = KeyChord.parse("Mod+Shift+H"),
                context = "documentOpen",
                keywords = listOf("visibility"),
            ),
            CommandDef(
                id = "view.zoomIn",
                title = "Zoom In",
                category = "View",
                defaultChord = KeyChord.parse("Mod+="),
                context = "documentOpen",
                keywords = listOf("magnify"),
            ),
            CommandDef(
                id = "view.zoomOut",
                title = "Zoom Out",
                category = "View",
                defaultChord = KeyChord.parse("Mod+-"),
                context = "documentOpen",
                keywords = listOf("shrink"),
            ),
            CommandDef(
                id = "view.zoomFit",
                title = "Zoom to Fit",
                category = "View",
                defaultChord = KeyChord.parse("Mod+0"),
                context = "documentOpen",
                keywords = listOf("fit", "screen"),
            ),
            CommandDef(
                id = "view.zoomSelection",
                title = "Zoom to Selection",
                category = "View",
                defaultChord = KeyChord.parse("Mod+2"),
                context = "hasSelection",
                keywords = listOf("frame", "selection"),
            ),
            CommandDef(
                id = "view.zoom100",
                title = "Zoom to 100 Percent",
                category = "View",
                defaultChord = KeyChord.parse("Mod+1"),
                context = "documentOpen",
                keywords = listOf("actual", "size"),
            ),
            CommandDef(
                id = "view.toggleGrid",
                title = "Toggle Grid",
                category = "View",
                defaultChord = KeyChord.parse("Mod+'"),
                context = "documentOpen",
                keywords = listOf("guides"),
            ),
            CommandDef(
                id = "view.toggleRulers",
                title = "Toggle Rulers",
                category = "View",
                defaultChord = KeyChord.parse("Mod+Shift+R"),
                context = "documentOpen",
                keywords = listOf("measure"),
            ),
            CommandDef(
                id = "view.toggleGuides",
                title = "Toggle Guides",
                category = "View",
                defaultChord = KeyChord.parse("Mod+;"),
                context = "documentOpen",
                keywords = listOf("snap", "lines"),
            ),
            CommandDef(
                id = "view.toggleLayers",
                title = "Toggle Layers Panel",
                category = "View",
                defaultChord = KeyChord.parse("Mod+Alt+1"),
                context = "",
                keywords = listOf("panel"),
            ),
            CommandDef(
                id = "view.toggleInspector",
                title = "Toggle Inspector",
                category = "View",
                defaultChord = KeyChord.parse("Mod+Alt+2"),
                context = "",
                keywords = listOf("panel", "props"),
            ),
            CommandDef(
                id = "view.toggleCode",
                title = "Toggle Code Panel",
                category = "View",
                defaultChord = KeyChord.parse("Mod+Alt+3"),
                context = "",
                keywords = listOf("panel", "generated"),
            ),
            CommandDef(
                id = "view.togglePreview",
                title = "Toggle Preview",
                category = "View",
                defaultChord = KeyChord.parse("Mod+Alt+P"),
                context = "documentOpen",
                keywords = listOf("device"),
            ),
            CommandDef(
                id = "view.darkMode",
                title = "Toggle Dark Mode",
                category = "View",
                defaultChord = KeyChord.parse("Mod+Shift+L"),
                context = "",
                keywords = listOf("theme"),
            ),
            CommandDef(
                id = "view.fullscreen",
                title = "Toggle Fullscreen",
                category = "View",
                defaultChord = KeyChord.parse("F11"),
                context = "",
                keywords = listOf("window"),
            ),
            CommandDef(
                id = "view.focusMode",
                title = "Focus Mode",
                category = "View",
                defaultChord = KeyChord.parse("Mod+."),
                context = "",
                keywords = listOf("distraction", "free"),
            ),
            CommandDef(
                id = "nav.palette",
                title = "Command Palette",
                category = "Navigation",
                defaultChord = KeyChord.parse("Mod+K"),
                context = "",
                keywords = listOf("commands", "search"),
            ),
            CommandDef(
                id = "nav.quickOpen",
                title = "Quick Open",
                category = "Navigation",
                defaultChord = KeyChord.parse("Mod+P"),
                context = "",
                keywords = listOf("documents", "files"),
            ),
            CommandDef(
                id = "nav.findNode",
                title = "Find Node",
                category = "Navigation",
                defaultChord = KeyChord.parse("Mod+F"),
                context = "documentOpen",
                keywords = listOf("search", "canvas"),
            ),
            CommandDef(
                id = "nav.findReplace",
                title = "Find and Replace",
                category = "Navigation",
                defaultChord = KeyChord.parse("Mod+Shift+F"),
                context = "documentOpen",
                keywords = listOf("text"),
            ),
            CommandDef(
                id = "nav.goToScreen",
                title = "Go to Screen",
                category = "Navigation",
                defaultChord = KeyChord.parse("Mod+Shift+P"),
                context = "documentOpen",
                keywords = listOf("jump", "page"),
            ),
            CommandDef(
                id = "nav.back",
                title = "Go Back",
                category = "Navigation",
                defaultChord = KeyChord.parse("Mod+Alt+Left"),
                context = "",
                keywords = listOf("history"),
            ),
            CommandDef(
                id = "nav.forward",
                title = "Go Forward",
                category = "Navigation",
                defaultChord = KeyChord.parse("Mod+Alt+Right"),
                context = "",
                keywords = listOf("history"),
            ),
            CommandDef(
                id = "nav.nextScreen",
                title = "Next Screen",
                category = "Navigation",
                defaultChord = KeyChord.parse("PageDown"),
                context = "documentOpen",
                keywords = listOf("page"),
            ),
            CommandDef(
                id = "nav.prevScreen",
                title = "Previous Screen",
                category = "Navigation",
                defaultChord = KeyChord.parse("PageUp"),
                context = "documentOpen",
                keywords = listOf("page"),
            ),
            CommandDef(
                id = "insert.text",
                title = "Insert Text",
                category = "Insert",
                defaultChord = KeyChord.parse("T"),
                context = "documentOpen && !textEditing",
                keywords = listOf("label"),
            ),
            CommandDef(
                id = "insert.button",
                title = "Insert Button",
                category = "Insert",
                defaultChord = KeyChord.parse("B"),
                context = "documentOpen && !textEditing",
                keywords = listOf("cta"),
            ),
            CommandDef(
                id = "insert.image",
                title = "Insert Image",
                category = "Insert",
                defaultChord = KeyChord.parse("I"),
                context = "documentOpen && !textEditing",
                keywords = listOf("picture"),
            ),
            CommandDef(
                id = "insert.column",
                title = "Insert Column",
                category = "Insert",
                defaultChord = KeyChord.parse("C"),
                context = "documentOpen && !textEditing",
                keywords = listOf("stack", "vertical"),
            ),
            CommandDef(
                id = "insert.row",
                title = "Insert Row",
                category = "Insert",
                defaultChord = KeyChord.parse("R"),
                context = "documentOpen && !textEditing",
                keywords = listOf("stack", "horizontal"),
            ),
            CommandDef(
                id = "insert.card",
                title = "Insert Card",
                category = "Insert",
                defaultChord = KeyChord.parse("Shift+C"),
                context = "documentOpen && !textEditing",
                keywords = listOf("surface"),
            ),
            CommandDef(
                id = "insert.list",
                title = "Insert List",
                category = "Insert",
                defaultChord = KeyChord.parse("Shift+L"),
                context = "documentOpen && !textEditing",
                keywords = listOf("rows"),
            ),
            CommandDef(
                id = "insert.textField",
                title = "Insert Text Field",
                category = "Insert",
                defaultChord = KeyChord.parse("Shift+T"),
                context = "documentOpen && !textEditing",
                keywords = listOf("input"),
            ),
            CommandDef(
                id = "insert.component",
                title = "Insert Component",
                category = "Insert",
                defaultChord = KeyChord.parse("Shift+K"),
                context = "documentOpen && !textEditing",
                keywords = listOf("instance"),
            ),
            CommandDef(
                id = "insert.frame",
                title = "Insert Screen",
                category = "Insert",
                defaultChord = KeyChord.parse("F"),
                context = "documentOpen && !textEditing",
                keywords = listOf("page", "frame"),
            ),
            CommandDef(
                id = "align.left",
                title = "Align Left",
                category = "Arrange",
                defaultChord = KeyChord.parse("Alt+A"),
                context = "hasSelection",
                keywords = listOf("edges"),
            ),
            CommandDef(
                id = "align.centerH",
                title = "Align Center Horizontally",
                category = "Arrange",
                defaultChord = KeyChord.parse("Alt+H"),
                context = "hasSelection",
                keywords = listOf("middle"),
            ),
            CommandDef(
                id = "align.right",
                title = "Align Right",
                category = "Arrange",
                defaultChord = KeyChord.parse("Alt+D"),
                context = "hasSelection",
                keywords = listOf("edges"),
            ),
            CommandDef(
                id = "align.top",
                title = "Align Top",
                category = "Arrange",
                defaultChord = KeyChord.parse("Alt+W"),
                context = "hasSelection",
                keywords = listOf("edges"),
            ),
            CommandDef(
                id = "align.centerV",
                title = "Align Center Vertically",
                category = "Arrange",
                defaultChord = KeyChord.parse("Alt+V"),
                context = "hasSelection",
                keywords = listOf("middle"),
            ),
            CommandDef(
                id = "align.bottom",
                title = "Align Bottom",
                category = "Arrange",
                defaultChord = KeyChord.parse("Alt+S"),
                context = "hasSelection",
                keywords = listOf("edges"),
            ),
            CommandDef(
                id = "align.distributeH",
                title = "Distribute Horizontally",
                category = "Arrange",
                defaultChord = KeyChord.parse("Alt+Shift+H"),
                context = "hasSelection",
                keywords = listOf("spacing"),
            ),
            CommandDef(
                id = "align.distributeV",
                title = "Distribute Vertically",
                category = "Arrange",
                defaultChord = KeyChord.parse("Alt+Shift+V"),
                context = "hasSelection",
                keywords = listOf("spacing"),
            ),
            CommandDef(
                id = "arrange.nudgeLeft",
                title = "Nudge Left",
                category = "Arrange",
                defaultChord = KeyChord.parse("ArrowLeft"),
                context = "hasSelection",
                keywords = listOf("move"),
            ),
            CommandDef(
                id = "arrange.nudgeRight",
                title = "Nudge Right",
                category = "Arrange",
                defaultChord = KeyChord.parse("ArrowRight"),
                context = "hasSelection",
                keywords = listOf("move"),
            ),
            CommandDef(
                id = "arrange.nudgeUp",
                title = "Nudge Up",
                category = "Arrange",
                defaultChord = KeyChord.parse("ArrowUp"),
                context = "hasSelection",
                keywords = listOf("move"),
            ),
            CommandDef(
                id = "arrange.nudgeDown",
                title = "Nudge Down",
                category = "Arrange",
                defaultChord = KeyChord.parse("ArrowDown"),
                context = "hasSelection",
                keywords = listOf("move"),
            ),
            CommandDef(
                id = "arrange.nudgeBigLeft",
                title = "Nudge Left 10",
                category = "Arrange",
                defaultChord = KeyChord.parse("Shift+ArrowLeft"),
                context = "hasSelection",
                keywords = listOf("move", "fast"),
            ),
            CommandDef(
                id = "arrange.nudgeBigRight",
                title = "Nudge Right 10",
                category = "Arrange",
                defaultChord = KeyChord.parse("Shift+ArrowRight"),
                context = "hasSelection",
                keywords = listOf("move", "fast"),
            ),
            CommandDef(
                id = "arrange.nudgeBigUp",
                title = "Nudge Up 10",
                category = "Arrange",
                defaultChord = KeyChord.parse("Shift+ArrowUp"),
                context = "hasSelection",
                keywords = listOf("move", "fast"),
            ),
            CommandDef(
                id = "arrange.nudgeBigDown",
                title = "Nudge Down 10",
                category = "Arrange",
                defaultChord = KeyChord.parse("Shift+ArrowDown"),
                context = "hasSelection",
                keywords = listOf("move", "fast"),
            ),
            CommandDef(
                id = "target.compose",
                title = "Preview Compose",
                category = "Target",
                defaultChord = KeyChord.parse("Mod+Alt+C"),
                context = "documentOpen",
                keywords = listOf("kotlin", "multiplatform"),
            ),
            CommandDef(
                id = "target.flutter",
                title = "Preview Flutter",
                category = "Target",
                defaultChord = KeyChord.parse("Mod+Alt+F"),
                context = "documentOpen",
                keywords = listOf("dart"),
            ),
            CommandDef(
                id = "target.reactNative",
                title = "Preview React Native",
                category = "Target",
                defaultChord = KeyChord.parse("Mod+Alt+N"),
                context = "documentOpen",
                keywords = listOf("tsx", "mobile"),
            ),
            CommandDef(
                id = "target.reactWeb",
                title = "Preview React Web",
                category = "Target",
                defaultChord = KeyChord.parse("Mod+Alt+W"),
                context = "documentOpen",
                keywords = listOf("tsx", "browser"),
            ),
            CommandDef(
                id = "target.html",
                title = "Preview HTML CSS",
                category = "Target",
                defaultChord = KeyChord.parse("Mod+Alt+H"),
                context = "documentOpen",
                keywords = listOf("web", "page"),
            ),
            CommandDef(
                id = "target.swiftui",
                title = "Preview SwiftUI",
                category = "Target",
                defaultChord = KeyChord.parse("Mod+Alt+S"),
                context = "documentOpen",
                keywords = listOf("ios"),
            ),
            CommandDef(
                id = "target.androidXml",
                title = "Preview Android XML",
                category = "Target",
                defaultChord = KeyChord.parse("Mod+Alt+X"),
                context = "documentOpen",
                keywords = listOf("views"),
            ),
            CommandDef(
                id = "target.cycle",
                title = "Cycle Target",
                category = "Target",
                defaultChord = KeyChord.parse("Mod+Alt+T"),
                context = "documentOpen",
                keywords = listOf("switch", "platform"),
            ),
            CommandDef(
                id = "target.losses",
                title = "Show Target Losses",
                category = "Target",
                defaultChord = KeyChord.parse("Mod+Alt+L"),
                context = "documentOpen",
                keywords = listOf("support", "warnings"),
            ),
            CommandDef(
                id = "prototype.play",
                title = "Play Prototype",
                category = "Prototype",
                defaultChord = KeyChord.parse("Mod+Enter"),
                context = "documentOpen",
                keywords = listOf("run", "preview"),
            ),
            CommandDef(
                id = "prototype.stop",
                title = "Stop Prototype",
                category = "Prototype",
                defaultChord = KeyChord.parse("Mod+Shift+Enter"),
                context = "prototyping",
                keywords = listOf("stop"),
            ),
            CommandDef(
                id = "prototype.restart",
                title = "Restart Prototype",
                category = "Prototype",
                defaultChord = KeyChord.parse("Mod+Alt+R"),
                context = "prototyping",
                keywords = listOf("reload"),
            ),
            CommandDef(
                id = "history.snapshot",
                title = "Create Snapshot",
                category = "History",
                defaultChord = KeyChord.parse("Mod+Shift+M"),
                context = "documentOpen",
                keywords = listOf("version", "save", "point"),
            ),
            CommandDef(
                id = "history.panel",
                title = "Open History",
                category = "History",
                defaultChord = KeyChord.parse("Mod+Alt+Y"),
                context = "documentOpen",
                keywords = listOf("versions"),
            ),
            CommandDef(
                id = "share.link",
                title = "Copy Share Link",
                category = "Share",
                defaultChord = KeyChord.parse("Mod+Shift+C"),
                context = "documentOpen",
                keywords = listOf("collaborate"),
            ),
            CommandDef(
                id = "share.comment",
                title = "Add Comment",
                category = "Share",
                defaultChord = KeyChord.parse("Mod+Alt+M"),
                context = "hasSelection",
                keywords = listOf("review"),
            ),
            CommandDef(
                id = "help.shortcuts",
                title = "Keyboard Shortcuts",
                category = "Help",
                defaultChord = KeyChord.parse("Mod+/"),
                context = "",
                keywords = listOf("cheat", "sheet"),
            ),
            CommandDef(
                id = "help.docs",
                title = "Documentation",
                category = "Help",
                defaultChord = KeyChord.parse("F1"),
                context = "",
                keywords = listOf("manual"),
            ),
            CommandDef(
                id = "app.settings",
                title = "Settings",
                category = "App",
                defaultChord = KeyChord.parse("Mod+,"),
                context = "",
                keywords = listOf("preferences"),
            ),
            CommandDef(
                id = "app.quit",
                title = "Quit",
                category = "App",
                defaultChord = KeyChord.parse("Mod+Q"),
                context = "",
                keywords = listOf("exit"),
            ),
            CommandDef(
                id = "panel.focusNext",
                title = "Focus Next Panel",
                category = "Panels",
                defaultChord = KeyChord.parse("F6"),
                context = "",
                keywords = listOf("traversal"),
            ),
            CommandDef(
                id = "panel.focusPrev",
                title = "Focus Previous Panel",
                category = "Panels",
                defaultChord = KeyChord.parse("Shift+F6"),
                context = "",
                keywords = listOf("traversal"),
            ),
            CommandDef(
                id = "panel.collapseLeft",
                title = "Collapse Left Panels",
                category = "Panels",
                defaultChord = KeyChord.parse("Mod+Alt+["),
                context = "",
                keywords = listOf("sidebar"),
            ),
            CommandDef(
                id = "panel.collapseRight",
                title = "Collapse Right Panels",
                category = "Panels",
                defaultChord = KeyChord.parse("Mod+Alt+]"),
                context = "",
                keywords = listOf("sidebar"),
            ),
            CommandDef(
                id = "panel.collapseBottom",
                title = "Collapse Bottom Panels",
                category = "Panels",
                defaultChord = KeyChord.parse("Mod+Alt+J"),
                context = "",
                keywords = listOf("console"),
            ),
            CommandDef(
                id = "panel.presetDesign",
                title = "Layout Preset Design",
                category = "Panels",
                defaultChord = null,
                context = "",
                keywords = listOf("workspace"),
            ),
            CommandDef(
                id = "panel.presetCode",
                title = "Layout Preset Code",
                category = "Panels",
                defaultChord = null,
                context = "",
                keywords = listOf("workspace"),
            ),
            CommandDef(
                id = "panel.presetFocus",
                title = "Layout Preset Focus",
                category = "Panels",
                defaultChord = null,
                context = "",
                keywords = listOf("workspace"),
            ),
            CommandDef(
                id = "text.bold",
                title = "Bold",
                category = "Text",
                defaultChord = KeyChord.parse("Mod+B"),
                context = "textEditing",
                keywords = listOf("weight"),
            ),
            CommandDef(
                id = "text.italic",
                title = "Italic",
                category = "Text",
                defaultChord = KeyChord.parse("Mod+I"),
                context = "textEditing",
                keywords = listOf("slant"),
            ),
            CommandDef(
                id = "text.underline",
                title = "Underline",
                category = "Text",
                defaultChord = KeyChord.parse("Mod+U"),
                context = "textEditing",
                keywords = listOf("decoration"),
            ),
            CommandDef(
                id = "text.alignLeft",
                title = "Text Align Left",
                category = "Text",
                defaultChord = KeyChord.parse("Mod+Shift+{"),
                context = "textEditing",
                keywords = listOf("paragraph"),
            ),
            CommandDef(
                id = "text.alignCenter",
                title = "Text Align Center",
                category = "Text",
                defaultChord = KeyChord.parse("Mod+Shift+|"),
                context = "textEditing",
                keywords = listOf("paragraph"),
            ),
            CommandDef(
                id = "text.alignRight",
                title = "Text Align Right",
                category = "Text",
                defaultChord = KeyChord.parse("Mod+Shift+}"),
                context = "textEditing",
                keywords = listOf("paragraph"),
            ),
            CommandDef(
                id = "text.increaseSize",
                title = "Increase Font Size",
                category = "Text",
                defaultChord = KeyChord.parse("Mod+Shift+."),
                context = "hasSelection",
                keywords = listOf("typography"),
            ),
            CommandDef(
                id = "text.decreaseSize",
                title = "Decrease Font Size",
                category = "Text",
                defaultChord = KeyChord.parse("Mod+Shift+,"),
                context = "hasSelection",
                keywords = listOf("typography"),
            ),
        )

    /**
     * Command by [id], or null.
     */
    public fun byId(id: String): CommandDef? = commands.firstOrNull { it.id == id }

    /**
     * Distinct categories, sorted.
     */
    public fun categories(): List<String> = commands.map { it.category }.distinct().sorted()

    /**
     * Self-audit: duplicate ids, invalid contexts, unbound count.
     */
    public fun audit(): List<String> {
        val issues = mutableListOf<String>()
        val seen = mutableSetOf<String>()
        for (command in commands) {
            if (!seen.add(command.id)) issues += "duplicate command " + command.id
            if (!ContextExpression.isValid(command.context)) {
                issues += command.id + " has invalid context " + command.context
            }
            if (command.title.isBlank()) issues += command.id + " has no title"
        }
        return issues
    }
}

/**
 * Raw key event as delivered by a desktop toolkit.
 */
public data class RawKeyEvent(
    val keyCode: Int,
    val character: Char? = null,
    val control: Boolean = false,
    val alt: Boolean = false,
    val shift: Boolean = false,
    val meta: Boolean = false,
    val repeat: Boolean = false,
)

/**
 * Normalizes raw key events into chords.
 */
public object KeyEventNormalizer {
    private val codeNames =
        mapOf(
            27 to "Escape",
            13 to "Enter",
            9 to "Tab",
            8 to "Backspace",
            46 to "Delete",
            32 to "Space",
            37 to "ArrowLeft",
            38 to "ArrowUp",
            39 to "ArrowRight",
            40 to "ArrowDown",
            33 to "PageUp",
            34 to "PageDown",
            36 to "Home",
            35 to "End",
        )

    /**
     * Chord for [event], or null for modifier-only or unknown keys.
     */
    public fun chordOf(event: RawKeyEvent): KeyChord? {
        val key = keyName(event) ?: return null
        val modifiers = mutableSetOf<KeyModifier>()
        if (event.control) modifiers += KeyModifier.CONTROL
        if (event.alt) modifiers += KeyModifier.ALT
        if (event.shift) modifiers += KeyModifier.SHIFT
        if (event.meta) modifiers += KeyModifier.META
        if (key.length == 1 && key.first().isLetter() && !event.shift) {
            modifiers -= KeyModifier.SHIFT
        }
        return KeyChord(modifiers, key)
    }

    /**
     * Key name for [event].
     */
    public fun keyName(event: RawKeyEvent): String? {
        codeNames[event.keyCode]?.let { return it }
        if (event.keyCode in 112..123) return "F" + (event.keyCode - 111)
        if (event.keyCode in 65..90) return ('A' + (event.keyCode - 65)).toString()
        if (event.keyCode in 48..57) return ('0' + (event.keyCode - 48)).toString()
        val character = event.character ?: return null
        if (character.isISOControl()) return null
        return character.uppercase()
    }

    /**
     * Whether [event] is a modifier key press by itself.
     */
    public fun isModifierOnly(event: RawKeyEvent): Boolean = event.keyCode in setOf(16, 17, 18, 91, 92, 93)
}

/**
 * Keyboard layout remapping for positional bindings.
 */
public object KeyboardLayouts {
    private val azertyToQwerty =
        mapOf(
            'A' to 'Q',
            'Q' to 'A',
            'Z' to 'W',
            'W' to 'Z',
            'M' to ';',
        )

    private val qwertzToQwerty =
        mapOf(
            'Y' to 'Z',
            'Z' to 'Y',
        )

    /**
     * Translate a chord typed on [layout] to its QWERTY positional twin.
     */
    public fun toPositional(
        chord: KeyChord,
        layout: String,
    ): KeyChord {
        val map =
            when (layout.lowercase()) {
                "azerty" -> azertyToQwerty
                "qwertz" -> qwertzToQwerty
                else -> return chord
            }
        val key = chord.normalizedKey
        if (key.length != 1) return chord
        val mapped = map[key.first()] ?: return chord
        return chord.copy(key = mapped.toString())
    }

    /**
     * Layouts with positional translation support.
     */
    public fun supportedLayouts(): List<String> = listOf("qwerty", "azerty", "qwertz")
}

/**
 * Shortcut recording session for the keymap editor.
 */
public class ChordCapture(
    private val platform: ShortcutPlatform,
) {
    /**
     * Captured chord, once a non-modifier key was pressed.
     */
    public var captured: KeyChord? = null
        private set

    /**
     * Feed a raw event; returns true when capture completed.
     */
    public fun feed(event: RawKeyEvent): Boolean {
        if (KeyEventNormalizer.isModifierOnly(event)) return false
        val chord = KeyEventNormalizer.chordOf(event) ?: return false
        if (chord.normalizedKey == "Escape" && chord.modifiers.isEmpty()) {
            captured = null
            return true
        }
        captured = chord
        return true
    }

    /**
     * Validation problem for the captured chord, or null.
     */
    public fun problem(
        registry: CommandRegistry,
        forCommandId: String,
    ): String? {
        val chord = captured ?: return "no chord captured"
        ReservedShortcuts.validateAssignment(chord, platform)?.let { return it }
        val clash =
            registry
                .commandsForChord(chord)
                .firstOrNull { it.id != forCommandId }
        if (clash != null) return "already bound to " + clash.title
        return null
    }

    /**
     * Reset capture state.
     */
    public fun reset() {
        captured = null
    }
}

/**
 * Suggestions for resolving a binding conflict.
 */
public object ConflictResolver {
    /**
     * Free chord variants near [chord]: adding Shift, then Alt, then both.
     */
    public fun alternatives(
        chord: KeyChord,
        registry: CommandRegistry,
    ): List<KeyChord> {
        val candidates =
            listOf(
                chord.copy(modifiers = chord.modifiers + KeyModifier.SHIFT),
                chord.copy(modifiers = chord.modifiers + KeyModifier.ALT),
                chord.copy(
                    modifiers = chord.modifiers + KeyModifier.SHIFT + KeyModifier.ALT,
                ),
            )
        return candidates.filter { candidate ->
            candidate != chord && registry.commandsForChord(candidate).isEmpty()
        }
    }

    /**
     * Commands that would conflict if [commandId] took [chord].
     */
    public fun conflictingCommands(
        registry: CommandRegistry,
        commandId: String,
        chord: KeyChord,
    ): List<CommandDef> = registry.commandsForChord(chord).filter { it.id != commandId }
}

/**
 * Command enablement snapshot for menus and toolbars.
 */
public object CommandEnablement {
    /**
     * Ids of commands enabled under [contextKeys].
     */
    public fun enabledIds(
        registry: CommandRegistry,
        contextKeys: Set<String>,
    ): Set<String> =
        registry
            .all()
            .filter { it.isEnabled(contextKeys) }
            .map { it.id }
            .toSet()

    /**
     * Context keys referenced by any command but missing from [knownKeys].
     */
    public fun unknownContextKeys(
        registry: CommandRegistry,
        knownKeys: Set<String>,
    ): Set<String> {
        val referenced =
            registry
                .all()
                .flatMap { ContextExpression.identifiers(it.context) }
                .toSet()
        return referenced - knownKeys
    }

    /**
     * Known editor context keys.
     */
    public val knownContextKeys: Set<String> =
        setOf(
            "documentOpen",
            "hasSelection",
            "textEditing",
            "canUndo",
            "canRedo",
            "prototyping",
            "modalOpen",
            "dragging",
            "multiSelection",
        )
}
