package dev.rotalex.lutter.editor.redesign

/**
 * Accessibility commitments for the redesign.
 *
 * Focus is always visible, touch targets never shrink below 44dp on
 * mobile, motion respects reduced-motion, and contrast commitments live
 * in [RdContrastCommitments]. Focus order follows the one alignment:
 * top bar, rail or bottom bar, content rows top to bottom, primary
 * action, overflow last.
 *
 * Focusable regions in traversal order.
 */
public enum class RdFocusRegion { TOP_BAR, NAVIGATION, CONTENT, PRIMARY_ACTION, OVERFLOW }

/** Accessibility rules and checks. */
public object RdAccessibility {
    /** Minimum touch target in dp. */
    public const val MIN_TOUCH_TARGET_DP: Double = 44.0

    /** Focus ring thickness in dp. */
    public const val FOCUS_RING_DP: Double = 2.0

    /** Whether a target of [heightDp] is acceptable on [formFactor]. */
    public fun targetAcceptable(
        heightDp: Double,
        formFactor: RdFormFactor,
    ): Boolean = formFactor == RdFormFactor.DESKTOP || heightDp >= MIN_TOUCH_TARGET_DP

    /** Focus traversal order for a screen; identical on both form factors. */
    public fun focusOrder(): List<RdFocusRegion> =
        listOf(
            RdFocusRegion.TOP_BAR,
            RdFocusRegion.NAVIGATION,
            RdFocusRegion.CONTENT,
            RdFocusRegion.PRIMARY_ACTION,
            RdFocusRegion.OVERFLOW,
        )

    /** Motion duration honouring reduced-motion preference. */
    public fun motionMillis(
        motion: RdMotion,
        reducedMotion: Boolean,
    ): Int = if (reducedMotion) 0 else motion.millis

    /** Content description for a row: label, value, state, in that order. */
    public fun rowDescription(
        label: String,
        value: String?,
        selected: Boolean,
    ): String {
        val parts = mutableListOf(label)
        if (!value.isNullOrBlank()) parts += value
        if (selected) parts += "selected"
        return parts.joinToString(", ")
    }

    /** Components whose mobile height breaks the touch target rule. */
    public fun touchTargetViolations(): List<RdComponentSpec> = RdComponents.all.filterNot { it.meetsTouchTarget() }
}
