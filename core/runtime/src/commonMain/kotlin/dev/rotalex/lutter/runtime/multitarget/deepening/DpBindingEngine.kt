package dev.rotalex.lutter.runtime.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtValue
import dev.rotalex.lutter.runtime.multitarget.MtColor

/**
 * Result of converting a value across a binding: either a converted
 * value or an error message explaining why conversion failed.
 */
public sealed interface DpConversion<out T> {
    /**
     * Successful conversion carrying [value].
     */
    public data class Ok<T>(
        public val value: T,
    ) : DpConversion<T>

    /**
     * Failed conversion with a user-presentable [message].
     */
    public data class Error(
        public val message: String,
    ) : DpConversion<Nothing>

    /**
     * True when conversion succeeded.
     */
    public val isOk: Boolean get() = this is Ok

    /**
     * Value or null on error.
     */
    public fun valueOrNull(): T? = (this as? Ok)?.value

    /**
     * Value or [fallback] on error.
     */
    public fun valueOr(fallback: @UnsafeVariance T): T = valueOrNull() ?: fallback

    /**
     * Maps the success value.
     */
    public fun <R> map(transform: (T) -> R): DpConversion<R> =
        when (this) {
            is Ok -> Ok(transform(value))
            is Error -> this
        }
}

/**
 * Bidirectional converter between a model type and a view type.
 */
public interface DpConverter<A, B> {
    /**
     * Model to view.
     */
    public fun forward(value: A): DpConversion<B>

    /**
     * View back to model.
     */
    public fun backward(value: B): DpConversion<A>
}

/**
 * Converter built from two lambdas.
 */
public class DpLambdaConverter<A, B>(
    private val forwardFn: (A) -> DpConversion<B>,
    private val backwardFn: (B) -> DpConversion<A>,
) : DpConverter<A, B> {
    override fun forward(value: A): DpConversion<B> = forwardFn(value)

    override fun backward(value: B): DpConversion<A> = backwardFn(value)
}

/**
 * Chains two converters: A to B to C.
 */
public class DpChainedConverter<A, B, C>(
    private val first: DpConverter<A, B>,
    private val second: DpConverter<B, C>,
) : DpConverter<A, C> {
    override fun forward(value: A): DpConversion<C> =
        when (val mid = first.forward(value)) {
            is DpConversion.Ok -> second.forward(mid.value)
            is DpConversion.Error -> mid
        }

    override fun backward(value: C): DpConversion<A> =
        when (val mid = second.backward(value)) {
            is DpConversion.Ok -> first.backward(mid.value)
            is DpConversion.Error -> mid
        }
}

/**
 * Direction a binding propagates.
 */
public enum class DpBindingMode {
    OneWay,
    TwoWay,
    OneWayToSource,
    OneTime,
}

/**
 * When a two-way binding pushes view edits back to the source.
 */
public enum class DpUpdateTrigger {
    OnChange,
    OnCommit,
    OnFocusLost,
    Explicit,
}

/**
 * A live binding between a source cell and a target cell through a
 * converter, with validation and error state. Two-way bindings
 * guard against feedback loops with a reentrancy flag, and failed
 * backward conversions leave the source untouched while exposing
 * [error] for the view to display.
 */
public class DpBinding<A, B>(
    public val source: DpCell<A>,
    public val target: DpCell<B>,
    public val converter: DpConverter<A, B>,
    public val mode: DpBindingMode = DpBindingMode.TwoWay,
    public val trigger: DpUpdateTrigger = DpUpdateTrigger.OnChange,
    public val validators: List<DpValidator<B>> = emptyList(),
) {
    private var updating = false
    private var sourceSubscription: DpSubscription? = null
    private var targetSubscription: DpSubscription? = null
    private var pendingTarget: B? = null

    /**
     * Last conversion or validation error, null when healthy.
     */
    public var error: String? = null
        private set

    /**
     * True while the binding is attached.
     */
    public var isAttached: Boolean = false
        private set

    /**
     * How many times the target was written from the source.
     */
    public var forwardCount: Int = 0
        private set

    /**
     * How many times the source was written from the target.
     */
    public var backwardCount: Int = 0
        private set

    /**
     * Attaches subscriptions and performs the initial sync.
     */
    public fun attach() {
        if (isAttached) return
        isAttached = true
        if (mode != DpBindingMode.OneWayToSource) pushToTarget(source.peek())
        if (mode == DpBindingMode.OneWay || mode == DpBindingMode.TwoWay) {
            sourceSubscription =
                source.subscribe { _, new ->
                    if (!updating) pushToTarget(new)
                }
        }
        if (mode == DpBindingMode.TwoWay || mode == DpBindingMode.OneWayToSource) {
            targetSubscription =
                target.subscribe { _, new ->
                    if (updating) return@subscribe
                    if (trigger == DpUpdateTrigger.OnChange) {
                        pullFromTarget(new)
                    } else {
                        pendingTarget = new
                    }
                }
        }
        if (mode == DpBindingMode.OneTime) detach()
    }

    /**
     * Detaches subscriptions; cells keep their values.
     */
    public fun detach() {
        sourceSubscription?.close()
        targetSubscription?.close()
        sourceSubscription = null
        targetSubscription = null
        isAttached = false
    }

    /**
     * Commits a pending target edit (commit/focus/explicit triggers).
     */
    public fun commit(): Boolean {
        val pending = pendingTarget ?: target.peek()
        pendingTarget = null
        return pullFromTarget(pending)
    }

    /**
     * Discards a pending edit and re-syncs the target from source.
     */
    public fun revert() {
        pendingTarget = null
        pushToTarget(source.peek())
    }

    /**
     * True when an uncommitted target edit is waiting.
     */
    public val hasPendingEdit: Boolean get() = pendingTarget != null

    private fun pushToTarget(value: A) {
        when (val converted = converter.forward(value)) {
            is DpConversion.Ok -> {
                error = validate(converted.value)
                updating = true
                try {
                    target.write(converted.value)
                } finally {
                    updating = false
                }
                forwardCount += 1
            }

            is DpConversion.Error -> {
                error = converted.message
            }
        }
    }

    private fun pullFromTarget(value: B): Boolean {
        val validationError = validate(value)
        if (validationError != null) {
            error = validationError
            return false
        }
        return when (val converted = converter.backward(value)) {
            is DpConversion.Ok -> {
                error = null
                updating = true
                try {
                    source.write(converted.value)
                } finally {
                    updating = false
                }
                backwardCount += 1
                true
            }

            is DpConversion.Error -> {
                error = converted.message
                false
            }
        }
    }

    private fun validate(value: B): String? {
        for (validator in validators) {
            validator.validate(value)?.let { return it }
        }
        return null
    }
}

/**
 * Validates a view value; returns an error message or null.
 */
public fun interface DpValidator<T> {
    /**
     * Error message for [value], or null when valid.
     */
    public fun validate(value: T): String?
}

/**
 * Path-based state tree over [MtValue], the bridge between the
 * document model and cells. Reads and writes use dotted paths with
 * bracket indices, writes are immutable (the tree is rebuilt along
 * the path), and subscribers observe path prefixes.
 */
public class DpPathStore(
    initial: MtValue = MtValue.MapValue(emptyMap()),
) {
    private var root: MtValue = initial
    private val listeners = mutableListOf<Pair<String, (String, MtValue, MtValue) -> Unit>>()
    private val cells = mutableMapOf<String, DpCell<MtValue>>()

    /**
     * Whole tree snapshot.
     */
    public fun snapshot(): MtValue = root

    /**
     * Value at [path], or Null when absent.
     */
    public fun read(path: String): MtValue {
        var current: MtValue = root
        for (segment in parsePath(path)) {
            current =
                when (segment) {
                    is Segment.Key -> {
                        (current as? MtValue.MapValue)?.entries?.get(segment.name)
                            ?: return MtValue.Null
                    }

                    is Segment.Index -> {
                        (current as? MtValue.ListValue)
                            ?.items
                            ?.getOrNull(segment.index) ?: return MtValue.Null
                    }
                }
        }
        return current
    }

    /**
     * True when [path] exists (even if its value is Null).
     */
    public fun exists(path: String): Boolean {
        var current: MtValue = root
        for (segment in parsePath(path)) {
            current =
                when (segment) {
                    is Segment.Key -> {
                        val map = current as? MtValue.MapValue ?: return false
                        if (segment.name !in map.entries) return false
                        map.entries.getValue(segment.name)
                    }

                    is Segment.Index -> {
                        val list = current as? MtValue.ListValue ?: return false
                        list.items.getOrNull(segment.index) ?: return false
                    }
                }
        }
        return true
    }

    /**
     * Writes [value] at [path], creating intermediate maps. Notifies
     * listeners whose prefix overlaps the path and syncs bound cells.
     */
    public fun write(
        path: String,
        value: MtValue,
    ) {
        val old = read(path)
        if (old == value && exists(path)) return
        root = writeAt(root, parsePath(path), value)
        for ((prefix, listener) in listeners.toList()) {
            if (pathsOverlap(prefix, path)) listener(path, old, value)
        }
        for ((cellPath, cell) in cells) {
            if (pathsOverlap(cellPath, path)) cell.write(read(cellPath))
        }
    }

    /**
     * Removes the value at [path]; returns true when something went.
     */
    public fun remove(path: String): Boolean {
        if (!exists(path)) return false
        val old = read(path)
        root = removeAt(root, parsePath(path))
        for ((prefix, listener) in listeners.toList()) {
            if (pathsOverlap(prefix, path)) listener(path, old, MtValue.Null)
        }
        for ((cellPath, cell) in cells) {
            if (pathsOverlap(cellPath, path)) cell.write(read(cellPath))
        }
        return true
    }

    /**
     * Subscribes to changes at or below [prefix] (empty means all).
     */
    public fun subscribe(
        prefix: String,
        listener: (String, MtValue, MtValue) -> Unit,
    ): DpSubscription {
        val entry = prefix to listener
        listeners += entry
        return DpSubscription { listeners -= entry }
    }

    /**
     * A cell bound two-ways to [path]: store writes update the cell,
     * cell writes update the store.
     */
    public fun cellAt(
        path: String,
        scope: DpReactiveScope = DpReactiveScope.Default,
    ): DpCell<MtValue> {
        cells[path]?.let { return it }
        val cell = DpCell(read(path), name = path, scope = scope)
        cells[path] = cell
        cell.subscribe { _, new ->
            if (read(path) != new) write(path, new)
        }
        return cell
    }

    /**
     * All leaf paths in the tree, sorted.
     */
    public fun leafPaths(): List<String> {
        val result = mutableListOf<String>()

        fun walk(
            value: MtValue,
            prefix: String,
        ) {
            when (value) {
                is MtValue.MapValue -> {
                    if (value.entries.isEmpty()) {
                        if (prefix.isNotEmpty()) result += prefix
                    } else {
                        for ((key, child) in value.entries) {
                            walk(child, if (prefix.isEmpty()) key else "$prefix.$key")
                        }
                    }
                }

                is MtValue.ListValue -> {
                    if (value.items.isEmpty()) {
                        if (prefix.isNotEmpty()) result += prefix
                    } else {
                        value.items.forEachIndexed { index, child ->
                            walk(child, "$prefix[$index]")
                        }
                    }
                }

                else -> {
                    result += prefix
                }
            }
        }
        walk(root, "")
        return result.sorted()
    }

    private sealed interface Segment {
        data class Key(
            val name: String,
        ) : Segment

        data class Index(
            val index: Int,
        ) : Segment
    }

    private fun parsePath(path: String): List<Segment> {
        if (path.isBlank()) return emptyList()
        val segments = mutableListOf<Segment>()
        var i = 0
        val current = StringBuilder()

        fun flushKey() {
            if (current.isNotEmpty()) {
                segments += Segment.Key(current.toString())
                current.clear()
            }
        }
        while (i < path.length) {
            when (val char = path[i]) {
                '.' -> {
                    flushKey()
                    i += 1
                }

                '[' -> {
                    flushKey()
                    val close = path.indexOf(']', i)
                    if (close < 0) {
                        i = path.length
                    } else {
                        val index = path.substring(i + 1, close).toIntOrNull()
                        if (index != null) segments += Segment.Index(index)
                        i = close + 1
                        if (i < path.length && path[i] == '.') i += 1
                    }
                }

                else -> {
                    current.append(char)
                    i += 1
                }
            }
        }
        flushKey()
        return segments
    }

    private fun writeAt(
        current: MtValue,
        segments: List<Segment>,
        value: MtValue,
    ): MtValue {
        if (segments.isEmpty()) return value
        return when (val head = segments.first()) {
            is Segment.Key -> {
                val map = (current as? MtValue.MapValue)?.entries ?: emptyMap()
                val child = map[head.name] ?: MtValue.MapValue(emptyMap())
                MtValue.MapValue(map + (head.name to writeAt(child, segments.drop(1), value)))
            }

            is Segment.Index -> {
                val list = (current as? MtValue.ListValue)?.items ?: emptyList()
                val padded =
                    if (head.index < list.size) {
                        list
                    } else {
                        list + List(head.index - list.size + 1) { MtValue.Null }
                    }
                val child = padded[head.index]
                val updated = padded.toMutableList()
                updated[head.index] = writeAt(child, segments.drop(1), value)
                MtValue.ListValue(updated)
            }
        }
    }

    private fun removeAt(
        current: MtValue,
        segments: List<Segment>,
    ): MtValue {
        if (segments.isEmpty()) return MtValue.Null
        return when (val head = segments.first()) {
            is Segment.Key -> {
                val map = (current as? MtValue.MapValue)?.entries ?: return current
                if (segments.size == 1) {
                    MtValue.MapValue(map - head.name)
                } else {
                    val child = map[head.name] ?: return current
                    MtValue.MapValue(map + (head.name to removeAt(child, segments.drop(1))))
                }
            }

            is Segment.Index -> {
                val list = (current as? MtValue.ListValue)?.items ?: return current
                if (head.index !in list.indices) return current
                if (segments.size == 1) {
                    MtValue.ListValue(list.filterIndexed { index, _ -> index != head.index })
                } else {
                    val updated = list.toMutableList()
                    updated[head.index] = removeAt(list[head.index], segments.drop(1))
                    MtValue.ListValue(updated)
                }
            }
        }
    }

    public companion object {
        /**
         * True when one path is a prefix of the other (segment-wise),
         * meaning a change at one can affect reads at the other.
         */
        public fun pathsOverlap(
            first: String,
            second: String,
        ): Boolean {
            if (first.isEmpty() || second.isEmpty()) return true
            return first == second ||
                first.startsWith("$second.") ||
                first.startsWith("$second[") ||
                second.startsWith("$first.") ||
                second.startsWith("$first[")
        }
    }
}

/**
 * Built-in converters for common model/view type pairs. Each has
 * its own parse and format logic and reports errors as values.
 */
public object DpConverters {
    /**
     * DoubleToText converter (Double to String).
     */
    public val doubleToText: DpConverter<Double, String> =
        DpLambdaConverter(
            { value -> DpConversion.Ok(formatNumber(value)) },
            { value ->
                value.trim().toDoubleOrNull()?.let { DpConversion.Ok(it) } ?: DpConversion
                    .Error("Not a number: " + value)
            },
        )

    /**
     * IntToText converter (Int to String).
     */
    public val intToText: DpConverter<Int, String> =
        DpLambdaConverter(
            { value -> DpConversion.Ok(value.toString()) },
            { value ->
                value.trim().toIntOrNull()?.let { DpConversion.Ok(it) } ?: DpConversion
                    .Error("Not an integer: " + value)
            },
        )

    /**
     * BoolToText converter (Boolean to String).
     */
    public val boolToText: DpConverter<Boolean, String> =
        DpLambdaConverter(
            { value -> DpConversion.Ok(if (value) "true" else "false") },
            { value ->
                when (value.trim().lowercase()) {
                    "true", "yes", "on",
                    "1",
                    -> DpConversion.Ok(true)

                    "false", "no", "off",
                    "0",
                    -> DpConversion.Ok(false)

                    else -> DpConversion.Error("Not a boolean: " + value)
                }
            },
        )

    /**
     * PercentToText converter (Double to String).
     */
    public val percentToText: DpConverter<Double, String> =
        DpLambdaConverter(
            { value -> DpConversion.Ok(formatNumber(value * 100.0) + "%") },
            { value ->
                value
                    .trim()
                    .removeSuffix("%")
                    .toDoubleOrNull()
                    ?.let { DpConversion.Ok(it / 100.0) }
                    ?: DpConversion.Error("Not a percent: " + value)
            },
        )

    /**
     * DegreesToRadians converter (Double to Double).
     */
    public val degreesToRadians: DpConverter<Double, Double> =
        DpLambdaConverter(
            { value -> DpConversion.Ok(DpMath.degreesToRadians(value)) },
            { value -> DpConversion.Ok(DpMath.radiansToDegrees(value)) },
        )

    /**
     * CelsiusToFahrenheit converter (Double to Double).
     */
    public val celsiusToFahrenheit: DpConverter<Double, Double> =
        DpLambdaConverter(
            { value -> DpConversion.Ok(value * 9.0 / 5.0 + 32.0) },
            { value -> DpConversion.Ok((value - 32.0) * 5.0 / 9.0) },
        )

    /**
     * BytesToKilobytes converter (Double to Double).
     */
    public val bytesToKilobytes: DpConverter<Double, Double> =
        DpLambdaConverter({ value -> DpConversion.Ok(value / 1024.0) }, { value -> DpConversion.Ok(value * 1024.0) })

    /**
     * MillisToSeconds converter (Long to Double).
     */
    public val millisToSeconds: DpConverter<Long, Double> =
        DpLambdaConverter(
            { value -> DpConversion.Ok(value / 1000.0) },
            { value -> DpConversion.Ok(kotlin.math.round(value * 1000.0).toLong()) },
        )

    /**
     * TrimmedText converter (String to String).
     */
    public val trimmedText: DpConverter<String, String> =
        DpLambdaConverter({ value -> DpConversion.Ok(value) }, { value -> DpConversion.Ok(value.trim()) })

    /**
     * UpperCaseText converter (String to String).
     */
    public val upperCaseText: DpConverter<String, String> =
        DpLambdaConverter(
            { value -> DpConversion.Ok(value.uppercase()) },
            { value -> DpConversion.Ok(value.lowercase()) },
        )

    /**
     * NegatedBool converter (Boolean to Boolean).
     */
    public val negatedBool: DpConverter<Boolean, Boolean> =
        DpLambdaConverter({ value -> DpConversion.Ok(!value) }, { value -> DpConversion.Ok(!value) })

    /**
     * Reciprocal converter (Double to Double).
     */
    public val reciprocal: DpConverter<Double, Double> =
        DpLambdaConverter(
            { value ->
                if (value == 0.0) {
                    DpConversion
                        .Error("Zero has no reciprocal")
                } else {
                    DpConversion.Ok(1.0 / value)
                }
            },
            { value ->
                if (value == 0.0) {
                    DpConversion.Error("Zero has no reciprocal")
                } else {
                    DpConversion
                        .Ok(1.0 / value)
                }
            },
        )

    /**
     * SquareRoot converter (Double to Double).
     */
    public val squareRoot: DpConverter<Double, Double> =
        DpLambdaConverter(
            { value ->
                if (value < 0.0) {
                    DpConversion
                        .Error("Negative has no real square root")
                } else {
                    DpConversion.Ok(kotlin.math.sqrt(value))
                }
            },
            { value -> DpConversion.Ok(value * value) },
        )

    /**
     * LogScale converter (Double to Double).
     */
    public val logScale: DpConverter<Double, Double> =
        DpLambdaConverter(
            { value ->
                if (value <= 0.0) {
                    DpConversion
                        .Error("Log of non-positive")
                } else {
                    DpConversion.Ok(kotlin.math.ln(value))
                }
            },
            { value -> DpConversion.Ok(kotlin.math.exp(value)) },
        )

    /**
     * CommaList converter (List<String> to String).
     */
    public val commaList: DpConverter<List<String>, String> =
        DpLambdaConverter(
            { value -> DpConversion.Ok(value.joinToString(", ")) },
            { value -> DpConversion.Ok(if (value.isBlank()) emptyList() else value.split(",").map { it.trim() }) },
        )

    /**
     * SpaceList converter (List<String> to String).
     */
    public val spaceList: DpConverter<List<String>, String> =
        DpLambdaConverter(
            { value -> DpConversion.Ok(value.joinToString(" ")) },
            { value -> DpConversion.Ok(value.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }) },
        )

    /**
     * HexColorText converter (MtColor to String).
     */
    public val hexColorText: DpConverter<MtColor, String> =
        DpLambdaConverter({ value ->
            DpConversion.Ok(
                "#" +
                    value.toArgb().toString(16).uppercase().padStart(
                        8,
                        '0',
                    ),
            )
        }, { value -> parseHexColor(value) })

    /**
     * AlphaPercent converter (MtColor to Double).
     */
    public val alphaPercent: DpConverter<MtColor, Double> =
        DpLambdaConverter(
            { value -> DpConversion.Ok(value.alpha / 255.0) },
            { value -> DpConversion.Error("Alpha alone cannot rebuild a color") },
        )

    /**
     * OpacityToVisibility converter (Double to Boolean).
     */
    public val opacityToVisibility: DpConverter<Double, Boolean> =
        DpLambdaConverter(
            { value -> DpConversion.Ok(value > 0.0) },
            { value -> DpConversion.Ok(if (value) 1.0 else 0.0) },
        )

    /**
     * CountToLabel converter (Int to String).
     */
    public val countToLabel: DpConverter<Int, String> =
        DpLambdaConverter(
            { value ->
                DpConversion.Ok(
                    when {
                        value == 0 -> "None"

                        value
                            == 1 -> "One"

                        value < 1000 -> value.toString()

                        else -> formatNumber(value / 1000.0) + "k"
                    },
                )
            },
            { value ->
                value.trim().removeSuffix("k").toDoubleOrNull()?.let {
                    DpConversion.Ok(
                        if (value
                                .endsWith("k")
                        ) {
                            (it * 1000).toInt()
                        } else {
                            it.toInt()
                        },
                    )
                } ?: DpConversion
                    .Error("Not a count: " + value)
            },
        )

    /**
     * RatioToAspectText converter (Double to String).
     */
    public val ratioToAspectText: DpConverter<Double, String> =
        DpLambdaConverter(
            { value -> DpConversion.Ok(formatNumber(value) + ":1") },
            { value ->
                value.split(":").let { parts ->
                    val w = parts.getOrNull(0)?.toDoubleOrNull()
                    val h =
                        parts.getOrNull(1)?.toDoubleOrNull()
                    if (w != null && h != null && h != 0.0) {
                        DpConversion
                            .Ok(w / h)
                    } else {
                        DpConversion.Error("Not an aspect ratio: " + value)
                    }
                }
            },
        )

    /**
     * DurationText converter (Long to String).
     */
    public val durationText: DpConverter<Long, String> =
        DpLambdaConverter({ value -> DpConversion.Ok(formatDuration(value)) }, { value -> parseDuration(value) })

    /**
     * FileSizeText converter (Long to String).
     */
    public val fileSizeText: DpConverter<Long, String> =
        DpLambdaConverter({ value -> DpConversion.Ok(formatFileSize(value)) }, { value -> parseFileSize(value) })

    /**
     * SlugText converter (String to String).
     */
    public val slugText: DpConverter<String, String> =
        DpLambdaConverter(
            { value -> DpConversion.Ok(slugify(value)) },
            { value -> DpConversion.Ok(value.replace("-", " ")) },
        )

    /**
     * Number formatting without trailing zeros.
     */
    public fun formatNumber(value: Double): String =
        if (value == kotlin.math.floor(value) && kotlin.math.abs(value) < 1.0e15) {
            value.toLong().toString()
        } else {
            val rounded = kotlin.math.round(value * 10000.0) / 10000.0
            rounded.toString()
        }

    /**
     * Parses #RGB, #RRGGBB or #AARRGGBB hex colors.
     */
    public fun parseHexColor(raw: String): DpConversion<MtColor> {
        val text = raw.trim().removePrefix("#")
        val expanded =
            when (text.length) {
                3 -> text.map { "$it$it" }.joinToString("")
                6 -> "FF" + text
                8 -> text
                else -> return DpConversion.Error("Not a hex color: " + raw)
            }
        val packed =
            expanded.toLongOrNull(16)
                ?: return DpConversion.Error("Not a hex color: " + raw)
        return DpConversion.Ok(
            MtColor(
                alpha = ((packed shr 24) and 0xFF).toInt(),
                red = ((packed shr 16) and 0xFF).toInt(),
                green = ((packed shr 8) and 0xFF).toInt(),
                blue = (packed and 0xFF).toInt(),
            ),
        )
    }

    /**
     * Formats milliseconds as m:ss or h:mm:ss.
     */
    public fun formatDuration(millis: Long): String {
        val totalSeconds = millis / 1000
        val seconds = totalSeconds % 60
        val minutes = (totalSeconds / 60) % 60
        val hours = totalSeconds / 3600

        fun pad(value: Long): String = value.toString().padStart(2, '0')
        return if (hours > 0) {
            hours.toString() + ":" + pad(minutes) + ":" + pad(seconds)
        } else {
            minutes.toString() + ":" + pad(seconds)
        }
    }

    /**
     * Parses m:ss, h:mm:ss or plain seconds.
     */
    public fun parseDuration(raw: String): DpConversion<Long> {
        val parts = raw.trim().split(":")
        val numbers = parts.map { it.toLongOrNull() }
        if (numbers.any { it == null }) return DpConversion.Error("Not a duration: " + raw)
        val values = numbers.filterNotNull()
        val seconds =
            when (values.size) {
                1 -> values[0]
                2 -> values[0] * 60 + values[1]
                3 -> values[0] * 3600 + values[1] * 60 + values[2]
                else -> return DpConversion.Error("Not a duration: " + raw)
            }
        return DpConversion.Ok(seconds * 1000)
    }

    /**
     * Formats bytes with binary units.
     */
    public fun formatFileSize(bytes: Long): String {
        val units = listOf("B", "KB", "MB", "GB", "TB")
        var value = bytes.toDouble()
        var unit = 0
        while (value >= 1024.0 && unit < units.size - 1) {
            value /= 1024.0
            unit += 1
        }
        return formatNumber(kotlin.math.round(value * 10.0) / 10.0) + " " + units[unit]
    }

    /**
     * Parses a file size with optional unit suffix.
     */
    public fun parseFileSize(raw: String): DpConversion<Long> {
        val text = raw.trim().uppercase()
        val units = listOf("TB" to 4, "GB" to 3, "MB" to 2, "KB" to 1, "B" to 0)
        for ((suffix, power) in units) {
            if (text.endsWith(suffix)) {
                val number =
                    text.removeSuffix(suffix).trim().toDoubleOrNull()
                        ?: return DpConversion.Error("Not a file size: " + raw)
                var multiplier = 1.0
                repeat(power) { multiplier *= 1024.0 }
                return DpConversion.Ok((number * multiplier).toLong())
            }
        }
        return text.toLongOrNull()?.let { DpConversion.Ok(it) }
            ?: DpConversion.Error("Not a file size: " + raw)
    }

    /**
     * Lowercase hyphenated slug from arbitrary text.
     */
    public fun slugify(raw: String): String =
        raw
            .lowercase()
            .map { if (it.isLetterOrDigit()) it else '-' }
            .joinToString("")
            .split("-")
            .filter { it.isNotEmpty() }
            .joinToString("-")
            .ifEmpty { "item" }
}

/**
 * Built-in validators. Each returns a message when invalid.
 */
public object DpValidators {
    /**
     * Validator: requiredText.
     */
    public val requiredText: DpValidator<String> =
        DpValidator { value -> if (value.isBlank()) "This field is required" else null }

    /**
     * Validator: minLength3.
     */
    public val minLength3: DpValidator<String> =
        DpValidator { value -> if (value.length < 3) "At least 3 characters" else null }

    /**
     * Validator: maxLength50.
     */
    public val maxLength50: DpValidator<String> =
        DpValidator { value -> if (value.length > 50) "At most 50 characters" else null }

    /**
     * Validator: emailLike.
     */
    public val emailLike: DpValidator<String> =
        DpValidator { value ->
            if (!value.contains("@") ||
                !value
                    .substringAfter("@")
                    .contains(".")
            ) {
                "Enter a valid email"
            } else {
                null
            }
        }

    /**
     * Validator: urlLike.
     */
    public val urlLike: DpValidator<String> =
        DpValidator { value ->
            if (!value.startsWith("http://") &&
                !value
                    .startsWith("https://")
            ) {
                "Enter a valid URL"
            } else {
                null
            }
        }

    /**
     * Validator: alphaNumeric.
     */
    public val alphaNumeric: DpValidator<String> =
        DpValidator { value -> if (value.any { !it.isLetterOrDigit() }) "Letters and digits only" else null }

    /**
     * Validator: noSpaces.
     */
    public val noSpaces: DpValidator<String> =
        DpValidator { value -> if (value.any { it.isWhitespace() }) "Spaces are not allowed" else null }

    /**
     * Validator: slugLike.
     */
    public val slugLike: DpValidator<String> =
        DpValidator { value ->
            if (value.any {
                    !(
                        it.isLowerCase() ||
                            it.isDigit() ||
                            it
                            == '-'
                    )
                }
            ) {
                "Lowercase slug characters only"
            } else {
                null
            }
        }

    /**
     * Validator: hexColorLike.
     */
    public val hexColorLike: DpValidator<String> =
        DpValidator { value ->
            if (!value.startsWith("#") ||
                value.length !in
                listOf(
                    4,
                    7,
                    9,
                )
            ) {
                "Enter a hex color"
            } else {
                null
            }
        }

    /**
     * Validator: positiveNumber.
     */
    public val positiveNumber: DpValidator<Double> =
        DpValidator { value -> if (value <= 0.0) "Must be positive" else null }

    /**
     * Validator: nonNegative.
     */
    public val nonNegative: DpValidator<Double> =
        DpValidator { value -> if (value < 0.0) "Must not be negative" else null }

    /**
     * Validator: unitInterval.
     */
    public val unitInterval: DpValidator<Double> =
        DpValidator { value -> if (value < 0.0 || value > 1.0) "Must be between 0 and 1" else null }

    /**
     * Validator: percentRange.
     */
    public val percentRange: DpValidator<Double> =
        DpValidator { value -> if (value < 0.0 || value > 100.0) "Must be a percent" else null }

    /**
     * Validator: finiteNumber.
     */
    public val finiteNumber: DpValidator<Double> =
        DpValidator { value -> if (!value.isFinite()) "Must be finite" else null }

    /**
     * Validator: wholeNumber.
     */
    public val wholeNumber: DpValidator<Double> =
        DpValidator { value -> if (value != kotlin.math.floor(value)) "Must be a whole number" else null }

    /**
     * Validator: positiveInt.
     */
    public val positiveInt: DpValidator<Int> =
        DpValidator { value -> if (value <= 0) "Must be positive" else null }

    /**
     * Validator: ageRange.
     */
    public val ageRange: DpValidator<Int> =
        DpValidator { value -> if (value < 0 || value > 150) "Enter a plausible age" else null }

    /**
     * Validator: portRange.
     */
    public val portRange: DpValidator<Int> =
        DpValidator { value -> if (value < 1 || value > 65535) "Enter a valid port" else null }

    /**
     * Validator: mustBeTrue.
     */
    public val mustBeTrue: DpValidator<Boolean> =
        DpValidator { value -> if (!value) "This must be accepted" else null }

    /**
     * Validator: nonEmptyList.
     */
    public val nonEmptyList: DpValidator<List<String>> =
        DpValidator { value -> if (value.isEmpty()) "At least one item" else null }

    /**
     * Validator: maxItems10.
     */
    public val maxItems10: DpValidator<List<String>> =
        DpValidator { value -> if (value.size > 10) "At most 10 items" else null }

    /**
     * Validator: uniqueItems.
     */
    public val uniqueItems: DpValidator<List<String>> =
        DpValidator { value -> if (value.size != value.toSet().size) "Items must be unique" else null }

    /**
     * Range validator factory for doubles.
     */
    public fun inRange(
        min: Double,
        max: Double,
    ): DpValidator<Double> =
        DpValidator { value ->
            if (value < min || value > max) {
                "Must be between " + DpConverters.formatNumber(min) +
                    " and " + DpConverters.formatNumber(max)
            } else {
                null
            }
        }

    /**
     * Length validator factory for text.
     */
    public fun lengthBetween(
        min: Int,
        max: Int,
    ): DpValidator<String> =
        DpValidator { value ->
            when {
                value.length < min -> "At least $min characters"
                value.length > max -> "At most $max characters"
                else -> null
            }
        }

    /**
     * Pattern validator factory.
     */
    public fun matches(
        pattern: Regex,
        message: String,
    ): DpValidator<String> = DpValidator { value -> if (pattern.matches(value)) null else message }

    /**
     * Combines validators; first failure wins.
     */
    public fun <T> allOf(validators: List<DpValidator<T>>): DpValidator<T> =
        DpValidator { value ->
            var error: String? = null
            for (validator in validators) {
                error = validator.validate(value)
                if (error != null) break
            }
            error
        }

    /**
     * Runs every validator and collects all messages.
     */
    public fun <T> validateAll(
        value: T,
        validators: List<DpValidator<T>>,
    ): List<String> = validators.mapNotNull { it.validate(value) }
}
