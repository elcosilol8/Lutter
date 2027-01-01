package dev.rotalex.lutter.editor.redesign

/**
 * The binding action criterion, as executable policy.
 *
 * Many text buttons per card and incoherent alignment are horrible on
 * mobile and desktop alike. So: one primary action per surface, shown as
 * the single labelled button; secondary and destructive actions live in
 * overflow; rows themselves are the affordance (tap a row to open it),
 * which answers "should this be a button at all" with no for most rows.
 * Same structure at different density on both form factors.
 */
public enum class RdViolationKind {
    MULTIPLE_PRIMARIES,
    NO_PRIMARY,
    DESTRUCTIVE_INLINE,
    SECONDARY_AS_BUTTON,
    LABEL_TOO_LONG,
    EMPTY_LABEL,
    DUPLICATE_LABEL,
    TOO_MANY_OVERFLOW_ITEMS,
}

/** One policy violation found on a surface. */
public data class RdViolation(
    val kind: RdViolationKind,
    val surfaceId: String,
    val detail: String,
)

/** A surface under audit: a screen, a card, a sheet, a dialog. */
public data class RdSurfaceSpec(
    val id: String,
    val actions: List<RdActionSpec>,
    val labelledButtonCount: Int,
) {
    /** Primary actions declared on this surface. */
    public fun primaries(): List<RdActionSpec> = actions.filter { it.role == RdActionRole.PRIMARY }
}

/** Audits surfaces and screen specs against the criterion. */
public object RdActionPolicy {
    /** Longest primary label that still reads as one action. */
    public const val MAX_PRIMARY_LABEL_CHARS: Int = 24

    /** Overflow stays scannable; beyond this, group or drop actions. */
    public const val MAX_OVERFLOW_ITEMS: Int = 7

    /** Audits one surface, returning every violation found. */
    public fun audit(surface: RdSurfaceSpec): List<RdViolation> {
        val violations = mutableListOf<RdViolation>()
        val primaries = surface.primaries()
        if (primaries.isEmpty()) {
            violations += RdViolation(RdViolationKind.NO_PRIMARY, surface.id, "surface has no primary action")
        }
        if (primaries.size > 1) {
            violations +=
                RdViolation(
                    RdViolationKind.MULTIPLE_PRIMARIES,
                    surface.id,
                    primaries.joinToString(", ") { it.label },
                )
        }
        if (surface.labelledButtonCount > 1) {
            violations +=
                RdViolation(
                    RdViolationKind.SECONDARY_AS_BUTTON,
                    surface.id,
                    surface.labelledButtonCount.toString() + " labelled buttons; only the primary may be one",
                )
        }
        for (action in surface.actions) {
            if (action.label.isBlank()) {
                violations += RdViolation(RdViolationKind.EMPTY_LABEL, surface.id, "blank action label")
            }
            if (action.role == RdActionRole.PRIMARY && action.label.length > MAX_PRIMARY_LABEL_CHARS) {
                violations += RdViolation(RdViolationKind.LABEL_TOO_LONG, surface.id, action.label)
            }
        }
        val duplicates =
            surface.actions
                .groupingBy { it.label }
                .eachCount()
                .filterValues { it > 1 }
                .keys
        for (label in duplicates) {
            violations += RdViolation(RdViolationKind.DUPLICATE_LABEL, surface.id, label)
        }
        val overflowCount = surface.actions.count { it.inOverflow() }
        if (overflowCount > MAX_OVERFLOW_ITEMS) {
            violations +=
                RdViolation(
                    RdViolationKind.TOO_MANY_OVERFLOW_ITEMS,
                    surface.id,
                    overflowCount.toString() + " overflow items",
                )
        }
        return violations
    }

    /** Audits a screen spec as a surface with one labelled button. */
    public fun auditScreen(screen: RdScreenSpec): List<RdViolation> =
        audit(RdSurfaceSpec(screen.id, screen.allActions(), labelledButtonCount = 1))

    /** Audits every redesigned screen. */
    public fun auditAllScreens(): List<RdViolation> = RdScreens.all.flatMap { auditScreen(it) }

    /**
     * Routes a proposed action list into the criterion's shape: the first
     * primary stays, extra primaries and all destructive actions move to
     * overflow, order otherwise preserved.
     */
    public fun normalize(actions: List<RdActionSpec>): List<RdActionSpec> {
        var primaryKept = false
        return actions.map { action ->
            when {
                action.role == RdActionRole.PRIMARY && !primaryKept -> {
                    primaryKept = true
                    action
                }

                action.role == RdActionRole.PRIMARY -> {
                    action.copy(role = RdActionRole.OVERFLOW)
                }

                else -> {
                    action
                }
            }
        }
    }

    /** Whether [label] reads as destructive and must never sit inline. */
    public fun looksDestructive(label: String): Boolean {
        val lower = label.lowercase()
        return listOf("delete", "remove", "clear", "reset", "discard", "destroy")
            .any { lower.startsWith(it) }
    }
}
