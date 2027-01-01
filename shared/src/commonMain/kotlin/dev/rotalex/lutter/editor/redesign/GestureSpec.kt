package dev.rotalex.lutter.editor.redesign

/**
 * Gesture model.
 *
 * Gestures mirror the action model: the row is the affordance, overflow
 * is one long-press or right-click away, and no gesture performs a
 * destructive action directly. Destructive always confirms through the
 * overflow item, on both form factors.
 *
 * One gesture and its effect.
 */
public data class RdGesture(
    val gesture: String,
    val effect: String,
    val formFactor: String,
) {
    /** Whether this gesture applies on [factor]. */
    public fun appliesTo(factor: RdFormFactor): Boolean = formFactor == "both" || formFactor == factor.name.lowercase()

    /** Whether the effect is destructive; must always be false. */
    public fun destructive(): Boolean = RdActionPolicy.looksDestructive(effect)
}

/** The gesture catalogue. */
public object RdGestures {
    /** All gestures. */
    public val all: List<RdGesture> =
        listOf(
            RdGesture(
                gesture = "tap row",
                effect = "select or open the row",
                formFactor = "both",
            ),
            RdGesture(
                gesture = "long press row",
                effect = "open overflow for the row",
                formFactor = "mobile",
            ),
            RdGesture(
                gesture = "drag layer row",
                effect = "reorder in the tree",
                formFactor = "both",
            ),
            RdGesture(
                gesture = "pinch canvas",
                effect = "zoom",
                formFactor = "mobile",
            ),
            RdGesture(
                gesture = "two-finger drag canvas",
                effect = "pan",
                formFactor = "mobile",
            ),
            RdGesture(
                gesture = "scroll wheel canvas",
                effect = "zoom at pointer",
                formFactor = "desktop",
            ),
            RdGesture(
                gesture = "space drag canvas",
                effect = "pan",
                formFactor = "desktop",
            ),
            RdGesture(
                gesture = "drag handle",
                effect = "resize selection",
                formFactor = "both",
            ),
            RdGesture(
                gesture = "swipe sheet down",
                effect = "collapse inspector sheet",
                formFactor = "mobile",
            ),
            RdGesture(
                gesture = "swipe sheet up",
                effect = "expand inspector sheet",
                formFactor = "mobile",
            ),
            RdGesture(
                gesture = "double tap canvas",
                effect = "zoom to fit",
                formFactor = "mobile",
            ),
            RdGesture(
                gesture = "right click row",
                effect = "open overflow for the row",
                formFactor = "desktop",
            ),
            RdGesture(
                gesture = "drag palette tile",
                effect = "arm insertion at drop point",
                formFactor = "both",
            ),
            RdGesture(
                gesture = "tap canvas empty area",
                effect = "deselect all",
                formFactor = "both",
            ),
        )

    /** Gestures available on [factor]. */
    public fun forFormFactor(factor: RdFormFactor): List<RdGesture> = all.filter { it.appliesTo(factor) }

    /** Gestures breaking the no-direct-destruction rule. */
    public fun ruleBreakers(): List<RdGesture> = all.filter { it.destructive() }
}
