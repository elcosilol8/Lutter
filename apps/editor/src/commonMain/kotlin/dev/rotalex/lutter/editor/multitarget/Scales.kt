package dev.rotalex.lutter.editor.multitarget

/** One step of a design scale: token name and value in canvas units. */
public data class MtScaleStep(
    val token: String,
    val value: Double,
)

/**
 * Spacing, radius and elevation scales the auto-layout and inspector
 * logic snap to (pending idea 12 companion). Values follow the common
 * 4-unit grid so generated code reads idiomatically on every target.
 */
public object MtSpacingScale {
    /** Spacing steps from none to section. */
    public val steps: List<MtScaleStep> =
        listOf(
            MtScaleStep("space-none", 0.0),
            MtScaleStep("space-xxs", 2.0),
            MtScaleStep("space-xs", 4.0),
            MtScaleStep("space-sm", 8.0),
            MtScaleStep("space-md", 12.0),
            MtScaleStep("space-lg", 16.0),
            MtScaleStep("space-xl", 20.0),
            MtScaleStep("space-xxl", 24.0),
            MtScaleStep("space-xxxl", 32.0),
            MtScaleStep("space-huge", 40.0),
            MtScaleStep("space-giant", 48.0),
            MtScaleStep("space-section", 64.0),
        )

    /** Corner radius steps; full means pill shape. */
    public val radii: List<MtScaleStep> =
        listOf(
            MtScaleStep("radius-none", 0.0),
            MtScaleStep("radius-xs", 4.0),
            MtScaleStep("radius-sm", 8.0),
            MtScaleStep("radius-md", 12.0),
            MtScaleStep("radius-lg", 16.0),
            MtScaleStep("radius-xl", 20.0),
            MtScaleStep("radius-xxl", 28.0),
            MtScaleStep("radius-full", 999.0),
        )

    /** Elevation steps in density-independent units. */
    public val elevations: List<MtScaleStep> =
        listOf(
            MtScaleStep("elevation-none", 0.0),
            MtScaleStep("elevation-xs", 1.0),
            MtScaleStep("elevation-sm", 2.0),
            MtScaleStep("elevation-md", 4.0),
            MtScaleStep("elevation-lg", 8.0),
            MtScaleStep("elevation-xl", 12.0),
            MtScaleStep("elevation-xxl", 16.0),
            MtScaleStep("elevation-max", 24.0),
        )

    /** Nearest spacing step to [value]. */
    public fun nearestSpacing(value: Double): MtScaleStep =
        steps.minByOrNull { kotlin.math.abs(it.value - value) } ?: steps.first()

    /** Snaps [value] to the spacing scale when within [tolerance]. */
    public fun snapSpacing(
        value: Double,
        tolerance: Double = 2.0,
    ): Double {
        val nearest = nearestSpacing(value)
        return if (kotlin.math.abs(nearest.value - value) <= tolerance) {
            nearest.value
        } else {
            value
        }
    }

    /** Token name for an exact spacing value, null when off-scale. */
    public fun spacingToken(value: Double): String? = steps.firstOrNull { it.value == value }?.token

    /** True when [value] sits exactly on the spacing scale. */
    public fun isOnScale(value: Double): Boolean = spacingToken(value) != null

    /** Next larger spacing step, or the largest. */
    public fun stepUp(value: Double): Double = steps.firstOrNull { it.value > value }?.value ?: steps.last().value

    /** Next smaller spacing step, or zero. */
    public fun stepDown(value: Double): Double = steps.lastOrNull { it.value < value }?.value ?: 0.0

    /** Nearest radius step, treating large values as full. */
    public fun nearestRadius(value: Double): MtScaleStep =
        radii.minByOrNull { kotlin.math.abs(it.value - value) } ?: radii.first()

    /** Nearest elevation step. */
    public fun nearestElevation(value: Double): MtScaleStep =
        elevations.minByOrNull { kotlin.math.abs(it.value - value) }
            ?: elevations.first()
}

/** One typography style: token, font size and line height. */
public data class MtTypeStyle(
    val token: String,
    val fontSize: Double,
    val lineHeight: Double,
) {
    /** Size at a text scale factor, for accessibility preview. */
    public fun scaled(textScale: Double): MtTypeStyle =
        copy(
            fontSize = fontSize * textScale,
            lineHeight = lineHeight * textScale,
        )
}

/** Typography scale used by text measurement defaults. */
public object MtTypeScale {
    /** All styles, display down to label. */
    public val styles: List<MtTypeStyle> =
        listOf(
            MtTypeStyle("displayLarge", 57.0, 64.0),
            MtTypeStyle("displayMedium", 45.0, 52.0),
            MtTypeStyle("displaySmall", 36.0, 44.0),
            MtTypeStyle("headlineLarge", 32.0, 40.0),
            MtTypeStyle("headlineMedium", 28.0, 36.0),
            MtTypeStyle("headlineSmall", 24.0, 32.0),
            MtTypeStyle("titleLarge", 22.0, 28.0),
            MtTypeStyle("titleMedium", 16.0, 24.0),
            MtTypeStyle("titleSmall", 14.0, 20.0),
            MtTypeStyle("bodyLarge", 16.0, 24.0),
            MtTypeStyle("bodyMedium", 14.0, 20.0),
            MtTypeStyle("bodySmall", 12.0, 16.0),
            MtTypeStyle("labelLarge", 14.0, 20.0),
            MtTypeStyle("labelMedium", 12.0, 16.0),
            MtTypeStyle("labelSmall", 11.0, 16.0),
        )

    private val byToken: Map<String, MtTypeStyle> = styles.associateBy { it.token }

    public fun byToken(token: String): MtTypeStyle? = byToken[token]

    /** Style whose font size is closest to [fontSize]. */
    public fun nearest(fontSize: Double): MtTypeStyle =
        styles.minByOrNull { kotlin.math.abs(it.fontSize - fontSize) } ?: styles.first()

    /** Default style for a node kind. */
    public fun defaultForKind(kind: String): MtTypeStyle =
        when (kind) {
            "TopBar" -> byToken.getValue("titleLarge")
            "Button", "Chip" -> byToken.getValue("labelLarge")
            "TextField" -> byToken.getValue("bodyLarge")
            "ListItem" -> byToken.getValue("bodyLarge")
            "Badge" -> byToken.getValue("labelSmall")
            else -> byToken.getValue("bodyMedium")
        }
}
