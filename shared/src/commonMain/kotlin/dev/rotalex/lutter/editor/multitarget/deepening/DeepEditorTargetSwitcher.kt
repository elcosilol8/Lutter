package dev.rotalex.lutter.editor.multitarget.deepening

/**
 * Target switcher model for the multi-target editor.
 *
 * Switching targets is the most frequent multi-target gesture, so the switcher keeps
 * pinned and recent targets first, exposes loss badges, supports keyboard traversal that
 * skips unavailable targets and persists its state as one line.
 *
 * Badge summarizing a target option state.
 */
public enum class DeepEditorTargetBadge(
    /** Human readable badge label. */
    public val label: String,
) {
    /** Backend available with no declared losses or warnings. */
    READY("Ready"),

    /** Backend available with declared fidelity losses. */
    LOSSES("Losses"),

    /** Backend available with warnings but no losses. */
    WARNINGS("Warnings"),

    /** No backend registered for the target. */
    UNAVAILABLE("Unavailable"),
}

/** One selectable generation target in the switcher. */
public data class DeepEditorTargetOption(
    /** Target slug such as flutter. */
    val slug: String,
    /** Display label. */
    val label: String,
    /** Primary output language. */
    val language: String,
    /** True when a backend is registered. */
    val available: Boolean = true,
    /** Declared fidelity losses for the current document. */
    val lossCount: Int = 0,
    /** Warnings for the current document. */
    val warningCount: Int = 0,
    /** Last selection time in milliseconds; 0 when never selected. */
    val lastUsedMs: Long = 0L,
    /** True when pinned to the top of the switcher. */
    val pinned: Boolean = false,
) {
    /** Badge derived from availability, losses and warnings. */
    public fun badge(): DeepEditorTargetBadge =
        when {
            !available -> DeepEditorTargetBadge.UNAVAILABLE
            lossCount > 0 -> DeepEditorTargetBadge.LOSSES
            warningCount > 0 -> DeepEditorTargetBadge.WARNINGS
            else -> DeepEditorTargetBadge.READY
        }

    /** One line presentation with badge and counts. */
    public fun describe(): String {
        val parts = mutableListOf<String>()
        parts += label + " (" + language + ")"
        parts += badge().label
        if (lossCount > 0) parts += DeepEditorText.pluralize(lossCount, "loss", "losses")
        if (warningCount > 0) parts += DeepEditorText.pluralize(warningCount, "warning")
        if (pinned) parts += "pinned"
        return parts.joinToString(" - ")
    }
}

/**
 * Stateful target switcher with recents, pins and keyboard focus.
 *
 * Ordering is pinned first, then most recently used, then label, which
 * keeps the two targets a user alternates between at the top without
 * hiding the rest. Unavailable targets stay visible but cannot be
 * selected or focused.
 */
public class DeepEditorTargetSwitcher(
    options: List<DeepEditorTargetOption>,
    activeSlug: String,
) {
    private val mutableOptions = options.toMutableList()

    /** Slug of the active target. */
    public var activeSlug: String = activeSlug
        private set

    /** Index into the ordered options that keyboard focus rests on. */
    public var focusIndex: Int = 0
        private set

    /** All options in switcher order. */
    public fun orderedOptions(): List<DeepEditorTargetOption> =
        mutableOptions.sortedWith(
            compareByDescending<DeepEditorTargetOption> { it.pinned }
                .thenByDescending { it.lastUsedMs }
                .thenBy { it.label },
        )

    /** Option by slug, or null when unknown. */
    public fun option(slug: String): DeepEditorTargetOption? = mutableOptions.firstOrNull { it.slug == slug }

    /** Active option, or null when the active slug is unknown. */
    public fun activeOption(): DeepEditorTargetOption? = option(activeSlug)

    /** Badge for a target slug. */
    public fun badgeFor(slug: String): DeepEditorTargetBadge? = option(slug)?.badge()

    /** True when the target exists and can be selected. */
    public fun canSelect(slug: String): Boolean = option(slug)?.available == true

    /**
     * Selects a target and records the use time.
     *
     * Returns false without mutating state for unknown or unavailable
     * targets. Selecting the active target only refreshes recency.
     */
    public fun select(
        slug: String,
        nowMs: Long,
    ): Boolean {
        val index = mutableOptions.indexOfFirst { it.slug == slug }
        if (index < 0) return false
        val current = mutableOptions[index]
        if (!current.available) return false
        mutableOptions[index] = current.copy(lastUsedMs = nowMs)
        activeSlug = slug
        focusIndex =
            orderedOptions()
                .indexOfFirst { it.slug == slug }
                .coerceAtLeast(0)
        return true
    }

    /** Toggles the pinned flag of a target; false when unknown. */
    public fun togglePin(slug: String): Boolean {
        val index = mutableOptions.indexOfFirst { it.slug == slug }
        if (index < 0) return false
        val current = mutableOptions[index]
        mutableOptions[index] = current.copy(pinned = !current.pinned)
        return true
    }

    /** Updates availability, for example when a backend registers. */
    public fun setAvailability(
        slug: String,
        available: Boolean,
    ): Boolean {
        val index = mutableOptions.indexOfFirst { it.slug == slug }
        if (index < 0) return false
        mutableOptions[index] = mutableOptions[index].copy(available = available)
        return true
    }

    /** Records fresh loss and warning counts for a target. */
    public fun recordCounts(
        slug: String,
        lossCount: Int,
        warningCount: Int,
    ): Boolean {
        val index = mutableOptions.indexOfFirst { it.slug == slug }
        if (index < 0) return false
        mutableOptions[index] =
            mutableOptions[index].copy(
                lossCount = lossCount.coerceAtLeast(0),
                warningCount = warningCount.coerceAtLeast(0),
            )
        return true
    }

    /** Recently used available targets, most recent first. */
    public fun recents(limit: Int): List<DeepEditorTargetOption> {
        if (limit <= 0) return emptyList()
        return mutableOptions
            .filter { it.lastUsedMs > 0 && it.slug != activeSlug }
            .sortedByDescending { it.lastUsedMs }
            .take(limit)
    }

    /** Pinned targets in switcher order. */
    public fun pinned(): List<DeepEditorTargetOption> = orderedOptions().filter { it.pinned }

    /** Fuzzy search over labels, slugs and languages, best first. */
    public fun search(query: String): List<DeepEditorTargetOption> {
        if (query.isBlank()) return orderedOptions()
        return orderedOptions()
            .mapNotNull { option ->
                val text = option.label + " " + option.slug + " " + option.language
                DeepEditorText.fuzzyScore(query, text)?.let { option to it }
            }.sortedWith(
                compareByDescending<Pair<DeepEditorTargetOption, Int>> { it.second }
                    .thenBy { it.first.label },
            ).map { it.first }
    }

    /** Option keyboard focus rests on, or null when empty. */
    public fun focusedOption(): DeepEditorTargetOption? = orderedOptions().getOrNull(focusIndex)

    /**
     * Moves keyboard focus by a delta, wrapping and skipping
     * unavailable targets. Returns the newly focused option.
     */
    public fun moveFocus(delta: Int): DeepEditorTargetOption? {
        val ordered = orderedOptions()
        if (ordered.isEmpty() || delta == 0) return focusedOption()
        val step = if (delta > 0) 1 else -1
        var remaining = kotlin.math.abs(delta)
        var index = focusIndex.coerceIn(0, ordered.size - 1)
        var guard = 0
        while (remaining > 0 && guard < ordered.size * 2 + 2) {
            index = ((index + step) % ordered.size + ordered.size) % ordered.size
            guard++
            if (ordered[index].available) remaining--
        }
        focusIndex = index
        return ordered.getOrNull(index)
    }

    /** Selects the focused target. */
    public fun selectFocused(nowMs: Long): Boolean {
        val focused = focusedOption() ?: return false
        return select(focused.slug, nowMs)
    }

    /** Counts of options per badge. */
    public fun badgeCounts(): Map<DeepEditorTargetBadge, Int> =
        DeepEditorTargetBadge.entries.associateWith { badge ->
            mutableOptions.count { it.badge() == badge }
        }

    /** One line summary of switcher state. */
    public fun summary(): String {
        val active = activeOption()
        val available = mutableOptions.count { it.available }
        return "Active: " + (active?.label ?: activeSlug) + " - " +
            available + " of " + mutableOptions.size + " targets available"
    }

    /**
     * Encodes active slug, pins and recency order as one line.
     *
     * Format: active slug, semicolon, pinned slugs, semicolon, slugs by
     * descending last use with their timestamps as slug@time pairs.
     */
    public fun snapshot(): String {
        val pinnedSlugs =
            mutableOptions
                .filter { it.pinned }
                .map { it.slug }
                .sorted()
                .joinToString(",")
        val recency =
            mutableOptions
                .filter { it.lastUsedMs > 0 }
                .sortedByDescending { it.lastUsedMs }
                .joinToString(",") { it.slug + "@" + it.lastUsedMs }
        return activeSlug + ";" + pinnedSlugs + ";" + recency
    }

    /**
     * Restores a snapshot, ignoring slugs that no longer exist.
     *
     * Returns false only when the snapshot is structurally invalid; a
     * snapshot naming an unavailable active target keeps the current
     * active target instead of selecting a dead backend.
     */
    public fun restore(snapshot: String): Boolean {
        val parts = snapshot.split(";")
        if (parts.size != 3) return false
        val pinnedSlugs = parts[1].split(",").filter { it.isNotEmpty() }.toSet()
        val recency = mutableMapOf<String, Long>()
        for (pair in parts[2].split(",").filter { it.isNotEmpty() }) {
            val pieces = pair.split("@")
            if (pieces.size != 2) return false
            recency[pieces[0]] = pieces[1].toLongOrNull() ?: return false
        }
        for (index in mutableOptions.indices) {
            val current = mutableOptions[index]
            mutableOptions[index] =
                current.copy(
                    pinned = current.slug in pinnedSlugs,
                    lastUsedMs = recency[current.slug] ?: 0L,
                )
        }
        val restoredActive = option(parts[0])
        if (restoredActive != null && restoredActive.available) {
            activeSlug = parts[0]
        }
        focusIndex =
            orderedOptions()
                .indexOfFirst { it.slug == activeSlug }
                .coerceAtLeast(0)
        return true
    }
}

/** Default target options for the seven generation targets. */
public object DeepEditorTargetDefaults {
    /** Options in catalog order with no usage history. */
    public fun options(): List<DeepEditorTargetOption> =
        listOf(
            DeepEditorTargetOption("compose-mp", "Compose Multiplatform", "Kotlin"),
            DeepEditorTargetOption("flutter", "Flutter", "Dart"),
            DeepEditorTargetOption("react-native", "React Native", "TypeScript"),
            DeepEditorTargetOption("react-web", "React Web", "TypeScript"),
            DeepEditorTargetOption("html-css", "HTML and CSS", "HTML"),
            DeepEditorTargetOption("swiftui", "SwiftUI", "Swift"),
            DeepEditorTargetOption("android-xml", "Android XML", "XML"),
        )

    /** Switcher starting on Compose Multiplatform. */
    public fun switcher(): DeepEditorTargetSwitcher = DeepEditorTargetSwitcher(options(), "compose-mp")
}
