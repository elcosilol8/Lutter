package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * Immutable state of the target selector (idea 41).
 *
 * One target is primary: it drives the canvas preview, the palette badges
 * and the inspector dimming. Additional targets can be enabled for side by
 * side preview and for export. Pinned targets stay visible in the picker
 * even when disabled, and recent targets order the picker by last use.
 * Every transition returns a new state so the UI layer can diff cheaply.
 */
public data class MtTargetSelectorState(
    val primary: MtTarget = MtTarget.COMPOSE_MP,
    val enabled: Set<MtTarget> = setOf(MtTarget.COMPOSE_MP),
    val pinned: Set<MtTarget> = emptySet(),
    val recent: List<MtTarget> = listOf(MtTarget.COMPOSE_MP),
    val compareMode: Boolean = false,
) {
    init {
        require(primary in enabled) { "primary target must be enabled" }
        require(enabled.isNotEmpty()) { "at least one target must be enabled" }
    }

    /** Enabled targets in picker order. */
    val enabledInOrder: List<MtTarget>
        get() = MtTarget.entries.filter { it in enabled }

    /** Secondary enabled targets, primary excluded, in picker order. */
    val secondaries: List<MtTarget>
        get() = enabledInOrder.filter { it != primary }

    val enabledCount: Int get() = enabled.size
    val isMultiTarget: Boolean get() = enabled.size > 1

    public fun isEnabled(target: MtTarget): Boolean = target in enabled

    public fun isPrimary(target: MtTarget): Boolean = target == primary

    public fun isPinned(target: MtTarget): Boolean = target in pinned

    /**
     * Makes [target] primary, enabling it if needed, and moves it to the
     * front of the recent list. Selecting the current primary is a no-op
     * that still refreshes recency.
     */
    public fun selectPrimary(target: MtTarget): MtTargetSelectorState =
        copy(
            primary = target,
            enabled = enabled + target,
            recent = touchRecent(target),
        )

    /** Enables [target] for preview and export without changing primary. */
    public fun enable(target: MtTarget): MtTargetSelectorState =
        if (target in enabled) {
            this
        } else {
            copy(enabled = enabled + target, recent = touchRecent(target))
        }

    /**
     * Disables [target]. The primary cannot be disabled directly; when the
     * caller disables the primary while others remain, primary moves to the
     * most recent remaining enabled target. Disabling the last target is
     * rejected by returning the unchanged state.
     */
    public fun disable(target: MtTarget): MtTargetSelectorState {
        if (target !in enabled) return this
        val remaining = enabled - target
        if (remaining.isEmpty()) return this
        val newPrimary =
            if (primary == target) {
                recent.firstOrNull { it in remaining } ?: remaining.first()
            } else {
                primary
            }
        return copy(
            primary = newPrimary,
            enabled = remaining,
            compareMode = compareMode && remaining.size > 1,
        )
    }

    /** Toggles [target]; toggling the only enabled target does nothing. */
    public fun toggle(target: MtTarget): MtTargetSelectorState =
        if (target in enabled) disable(target) else enable(target)

    /** Enables every target, keeping the current primary. */
    public fun enableAll(): MtTargetSelectorState = copy(enabled = MtTarget.entries.toSet())

    /** Keeps only the primary enabled and leaves compare mode. */
    public fun enableOnlyPrimary(): MtTargetSelectorState = copy(enabled = setOf(primary), compareMode = false)

    /** Pins or unpins [target] in the picker. Pinning does not enable. */
    public fun togglePin(target: MtTarget): MtTargetSelectorState =
        copy(pinned = if (target in pinned) pinned - target else pinned + target)

    /**
     * Compare mode shows every enabled target side by side. It needs at
     * least two enabled targets; enabling it with one target first enables
     * the most recent other target so the mode is never empty.
     */
    public fun setCompareMode(on: Boolean): MtTargetSelectorState {
        if (!on) return copy(compareMode = false)
        if (enabled.size >= 2) return copy(compareMode = true)
        val extra =
            recent.firstOrNull { it !in enabled }
                ?: MtTarget.entries.first { it !in enabled }
        return copy(enabled = enabled + extra, compareMode = true)
    }

    public fun toggleCompareMode(): MtTargetSelectorState = setCompareMode(!compareMode)

    /** Cycles primary through enabled targets, wrapping at both ends. */
    public fun cyclePrimary(step: Int = 1): MtTargetSelectorState {
        val order = enabledInOrder
        if (order.size <= 1) return this
        val index = order.indexOf(primary)
        val next = order[((index + step) % order.size + order.size) % order.size]
        return selectPrimary(next)
    }

    /**
     * Picker order: pinned first, then recent, then the rest, each group in
     * catalog order except recents which keep recency order.
     */
    public fun pickerOrder(): List<MtTarget> {
        val pinnedList = MtTarget.entries.filter { it in pinned }
        val recentList = recent.filter { it !in pinned }
        val rest = MtTarget.entries.filter { it !in pinned && it !in recent }
        return pinnedList + recentList + rest
    }

    /** Targets shown as tabs: enabled ones, primary first when comparing. */
    public fun tabOrder(): List<MtTarget> = if (compareMode) listOf(primary) + secondaries else enabledInOrder

    private fun touchRecent(target: MtTarget): List<MtTarget> =
        (listOf(target) + recent.filter { it != target }).take(MtTarget.entries.size)

    /**
     * Encodes the state as a compact stable string for persistence, for
     * example "primary=FLUTTER;enabled=FLUTTER,HTML_CSS;pinned=;compare=1".
     */
    public fun encode(): String {
        val enabledText = enabledInOrder.joinToString(",") { it.name }
        val pinnedText = MtTarget.entries.filter { it in pinned }.joinToString(",") { it.name }
        val recentText = recent.joinToString(",") { it.name }
        return "primary=" + primary.name +
            ";enabled=" + enabledText +
            ";pinned=" + pinnedText +
            ";recent=" + recentText +
            ";compare=" + if (compareMode) "1" else "0"
    }

    public companion object {
        public val DEFAULT: MtTargetSelectorState = MtTargetSelectorState()

        /**
         * Decodes a state written by [encode]. Unknown names are skipped,
         * a missing or disabled primary falls back to the first enabled
         * target, and empty input yields the default state. Decoding never
         * throws: persisted editor state must not crash the editor.
         */
        public fun decode(text: String): MtTargetSelectorState {
            if (text.isBlank()) return DEFAULT
            val fields =
                text
                    .split(";")
                    .mapNotNull { part ->
                        val eq = part.indexOf('=')
                        if (eq <= 0) null else part.substring(0, eq) to part.substring(eq + 1)
                    }.toMap()

            fun parseList(key: String): List<MtTarget> =
                fields[key]
                    .orEmpty()
                    .split(",")
                    .mapNotNull { name -> MtTarget.entries.firstOrNull { it.name == name.trim() } }
                    .distinct()
            val enabled =
                parseList("enabled")
                    .toSet()
                    .ifEmpty { setOf(MtTarget.COMPOSE_MP) }
            val primaryField =
                fields["primary"]?.let { name ->
                    MtTarget.entries.firstOrNull { it.name == name.trim() }
                }
            val primary =
                if (primaryField != null && primaryField in enabled) {
                    primaryField
                } else {
                    MtTarget.entries.first { it in enabled }
                }
            val recent = parseList("recent").ifEmpty { listOf(primary) }
            return MtTargetSelectorState(
                primary = primary,
                enabled = enabled,
                pinned = parseList("pinned").toSet(),
                recent = recent,
                compareMode = fields["compare"] == "1" && enabled.size > 1,
            )
        }
    }
}

/** Why a target switch needs user attention before it is applied. */
public enum class MtSwitchWarning {
    /** The new primary cannot render some kinds used in the document. */
    UNSUPPORTED_KINDS,

    /** The new primary drops or approximates some properties in use. */
    LOSSY_PROPS,

    /** The new primary has no live preview, only a static approximation. */
    STATIC_PREVIEW,

    /** Compare mode will be turned off because only one target remains. */
    COMPARE_DISABLED,
}

/** Result of evaluating a proposed primary switch against a document. */
public data class MtSwitchAssessment(
    val from: MtTarget,
    val to: MtTarget,
    val warnings: List<MtSwitchWarning>,
    val unsupportedKinds: List<String>,
    val lossyKinds: List<String>,
    val lossyProps: List<String>,
) {
    val isClean: Boolean get() = warnings.isEmpty()
    val needsConfirmation: Boolean get() = MtSwitchWarning.UNSUPPORTED_KINDS in warnings

    /** One-line summary for a confirmation dialog or status bar. */
    public fun summary(): String {
        if (isClean) return "Switch to " + MtTargetCatalog.label(to) + " is lossless"
        val parts = mutableListOf<String>()
        if (unsupportedKinds.isNotEmpty()) {
            parts.add(unsupportedKinds.size.toString() + " unsupported kinds")
        }
        if (lossyKinds.isNotEmpty()) parts.add(lossyKinds.size.toString() + " emulated kinds")
        if (lossyProps.isNotEmpty()) parts.add(lossyProps.size.toString() + " lossy props")
        if (MtSwitchWarning.STATIC_PREVIEW in warnings) parts.add("static preview only")
        return "Switch to " + MtTargetCatalog.label(to) + ": " + parts.joinToString(", ")
    }
}

/**
 * Assesses switching the primary target given the kinds and props actually
 * used by the open document, so warnings name real losses instead of the
 * whole matrix.
 */
public fun mtAssessSwitch(
    state: MtTargetSelectorState,
    to: MtTarget,
    usedKinds: Set<String>,
    usedProps: Set<String>,
): MtSwitchAssessment {
    val unsupported =
        usedKinds
            .filter { MtCapabilityMatrix.support(to, it) == MtSupport.UNSUPPORTED }
            .sorted()
    val lossyKinds =
        usedKinds
            .filter {
                val s = MtCapabilityMatrix.support(to, it)
                s == MtSupport.PARTIAL || s == MtSupport.EMULATED
            }.sorted()
    val lossyProps =
        usedProps
            .filter { MtPropMatrix.support(to, it).isLossy }
            .sorted()
    val warnings = mutableListOf<MtSwitchWarning>()
    if (unsupported.isNotEmpty()) warnings.add(MtSwitchWarning.UNSUPPORTED_KINDS)
    if (lossyKinds.isNotEmpty() || lossyProps.isNotEmpty()) {
        warnings.add(MtSwitchWarning.LOSSY_PROPS)
    }
    if (MtTargetCatalog.profile(to).previewKind == MtPreviewKind.STATIC_RENDER) {
        warnings.add(MtSwitchWarning.STATIC_PREVIEW)
    }
    if (state.compareMode && state.enabledCount <= 1) {
        warnings.add(MtSwitchWarning.COMPARE_DISABLED)
    }
    return MtSwitchAssessment(state.primary, to, warnings, unsupported, lossyKinds, lossyProps)
}

/** Badge shown on a palette item for the active target set. */
public enum class MtPaletteBadge { NATIVE, EMULATED, PARTIAL, UNSUPPORTED, MIXED }

/**
 * Palette badge for [kind] across the enabled targets: the worst support
 * wins, except that a mix of native and lossy reads as MIXED so the user
 * sees the kind is fine somewhere and lossy elsewhere.
 */
public fun mtPaletteBadge(
    kind: String,
    state: MtTargetSelectorState,
): MtPaletteBadge {
    val levels = state.enabledInOrder.map { MtCapabilityMatrix.support(it, kind) }
    val worst = levels.maxByOrNull { it.lossRank } ?: MtSupport.FULL
    val best = levels.minByOrNull { it.lossRank } ?: MtSupport.FULL
    if (worst == MtSupport.FULL) return MtPaletteBadge.NATIVE
    if (best == MtSupport.FULL && levels.size > 1) return MtPaletteBadge.MIXED
    return when (worst) {
        MtSupport.FULL -> MtPaletteBadge.NATIVE
        MtSupport.EMULATED -> MtPaletteBadge.EMULATED
        MtSupport.PARTIAL -> MtPaletteBadge.PARTIAL
        MtSupport.UNSUPPORTED -> MtPaletteBadge.UNSUPPORTED
    }
}

/** Tooltip text explaining a palette badge for [kind]. */
public fun mtPaletteBadgeTooltip(
    kind: String,
    state: MtTargetSelectorState,
): String {
    val lines =
        state.enabledInOrder.map { target ->
            MtTargetCatalog.shortLabel(target) + ": " +
                MtCapabilityMatrix.capability(target, kind).summary()
        }
    return lines.joinToString("\n")
}
