package dev.rotalex.lutter.editor.redesign

/**
 * Theme and tokens section model.
 *
 * Lane note: theme and resources are in-course lanes 4/5. Design only
 * here; token storage, import and resource generation stay with those
 * lanes.
 *
 * A token row is a swatch, a name and a value in one alignment. Editing
 * the value edits the token; applying the theme is the one primary
 * action; import, export, reset and delete live in overflow.
 *
 * Token families shown in the theme section.
 */
public enum class RdTokenFamily { COLOUR, TYPE, SPACING, RADIUS, MOTION }

/** One editable token row. */
public data class RdTokenRow(
    val name: String,
    val family: RdTokenFamily,
    val valueLabel: String,
) {
    /** Whether this row shows a colour swatch. */
    public fun hasSwatch(): Boolean = family == RdTokenFamily.COLOUR
}

/** Theme section model, derived from the token table. */
public object RdThemeSection {
    /** Colour rows, straight from [RdTokens]. */
    public fun colourRows(): List<RdTokenRow> =
        RdTokens.colors.map { RdTokenRow(it.name, RdTokenFamily.COLOUR, hexLabel(it.darkArgb)) }

    /** Type rows, straight from [RdTokens]. */
    public fun typeRows(): List<RdTokenRow> =
        RdTokens.type.map {
            RdTokenRow(it.name, RdTokenFamily.TYPE, it.sizeSp.toInt().toString() + "sp")
        }

    /** Spacing rows, straight from [RdTokens]. */
    public fun spacingRows(): List<RdTokenRow> =
        RdTokens.spacing.map {
            RdTokenRow(it.name, RdTokenFamily.SPACING, it.dp.toInt().toString() + "dp")
        }

    /** Radius rows. */
    public fun radiusRows(): List<RdTokenRow> =
        RdRadius.entries.map {
            RdTokenRow(it.name.lowercase(), RdTokenFamily.RADIUS, it.dp.toInt().toString() + "dp")
        }

    /** All rows, family by family. */
    public fun allRows(): List<RdTokenRow> = colourRows() + typeRows() + spacingRows() + radiusRows()

    /** Rows in one family. */
    public fun rows(family: RdTokenFamily): List<RdTokenRow> = allRows().filter { it.family == family }

    /** Uppercase hex label for an ARGB value, alpha dropped. */
    public fun hexLabel(argb: Long): String {
        val rgb = argb and 0xFFFFFF
        val digits = "0123456789ABCDEF"
        val builder = StringBuilder("#")
        var shift = 20
        while (shift >= 0) {
            builder.append(digits[((rgb shr shift) and 0xF).toInt()])
            shift -= 4
        }
        return builder.toString()
    }

    /** Swatch columns that fit [paneWidthDp]. */
    public fun swatchColumns(paneWidthDp: Double): Int = maxOf(2, ((paneWidthDp - 32.0) / 72.0).toInt())
}
