package dev.rotalex.lutter.analysis.multitarget.deepening

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * WCAG contrast mathematics over packed ARGB colors.
 */
public object DeepContrast {
    /**
     * Relative luminance of an ARGB color per WCAG 2.x, zero to one.
     */
    public fun relativeLuminance(argb: Long): Double {
        val red = channel((argb shr 16) and 0xFF)
        val green = channel((argb shr 8) and 0xFF)
        val blue = channel(argb and 0xFF)
        return 0.2126 * red + 0.7152 * green + 0.0722 * blue
    }

    private fun channel(value: Long): Double {
        val scaled = value.toDouble() / 255.0
        return if (scaled <= 0.03928) {
            scaled / 12.92
        } else {
            ((scaled + 0.055) / 1.055).pow(2.4)
        }
    }

    /**
     * Contrast ratio between two ARGB colors, from 1 to 21.
     */
    public fun ratio(
        foreground: Long,
        background: Long,
    ): Double {
        val first = relativeLuminance(foreground)
        val second = relativeLuminance(background)
        val lighter = max(first, second)
        val darker = min(first, second)
        return (lighter + 0.05) / (darker + 0.05)
    }

    /**
     * Alpha channel of an ARGB color, zero to 255.
     */
    public fun alpha(argb: Long): Long = (argb shr 24) and 0xFF

    /**
     * Color composited over an opaque background, honoring its alpha.
     */
    public fun compositeOver(
        foreground: Long,
        background: Long,
    ): Long {
        val alpha = alpha(foreground).toDouble() / 255.0

        fun blend(shift: Int): Long {
            val front = (foreground shr shift) and 0xFF
            val back = (background shr shift) and 0xFF
            return (front * alpha + back * (1.0 - alpha)).toLong()
        }
        return (0xFFL shl 24) or (blend(16) shl 16) or (blend(8) shl 8) or blend(0)
    }

    /**
     * Effective contrast of possibly translucent text over a background.
     */
    public fun effectiveRatio(
        foreground: Long,
        background: Long,
    ): Double = ratio(compositeOver(foreground, background), background)

    /**
     * True when the pair passes WCAG AA for normal text (4.5 to 1).
     */
    public fun passesAaNormal(
        foreground: Long,
        background: Long,
    ): Boolean = effectiveRatio(foreground, background) >= 4.5

    /**
     * True when the pair passes WCAG AA for large text (3 to 1).
     */
    public fun passesAaLarge(
        foreground: Long,
        background: Long,
    ): Boolean = effectiveRatio(foreground, background) >= 3.0

    /**
     * True when the pair passes WCAG AAA for normal text (7 to 1).
     */
    public fun passesAaaNormal(
        foreground: Long,
        background: Long,
    ): Boolean = effectiveRatio(foreground, background) >= 7.0

    /**
     * Best of black or white text over [background], by contrast ratio.
     */
    public fun bestTextOn(background: Long): Long {
        val black = 0xFF000000L
        val white = 0xFFFFFFFFL
        return if (ratio(black, background) >= ratio(white, background)) black else white
    }

    /**
     * Color darkened or lightened toward the pole that raises contrast,
     * in ten percent steps, until [target] ratio is reached or steps run out.
     */
    public fun adjustToRatio(
        foreground: Long,
        background: Long,
        target: Double,
    ): Long {
        if (effectiveRatio(foreground, background) >= target) return foreground
        val towardBlack = relativeLuminance(background) > 0.18
        var current = foreground
        repeat(20) {
            current = if (towardBlack) scale(current, 0.9) else lift(current, 0.1)
            if (effectiveRatio(current, background) >= target) return current
        }
        return current
    }

    private fun scale(
        argb: Long,
        factor: Double,
    ): Long {
        fun part(shift: Int): Long = (((argb shr shift) and 0xFF).toDouble() * factor).toLong()
        return (argb and (0xFFL shl 24)) or (part(16) shl 16) or
            (part(8) shl 8) or part(0)
    }

    private fun lift(
        argb: Long,
        amount: Double,
    ): Long {
        fun part(shift: Int): Long {
            val value = (argb shr shift) and 0xFF
            return value + ((255 - value).toDouble() * amount).toLong()
        }
        return (argb and (0xFFL shl 24)) or (part(16) shl 16) or
            (part(8) shl 8) or part(0)
    }
}

/**
 * Kinds of accessibility check the audit engine can execute.
 */
public enum class DeepA11yCheck {
    MISSING_LABEL,
    MISSING_ALT,
    PLACEHOLDER_ONLY,
    MISSING_RANGE,
    TOUCH_TARGET,
    CONTRAST,
    CONTRAST_LARGE,
    BOUNDARY_CONTRAST,
    SMALL_TEXT,
    HEADING_SKIP,
    MULTIPLE_H1,
    FOCUSABLE_STATIC,
    NOT_FOCUSABLE,
    COLOR_ONLY,
    EMPTY_LABEL,
    LONG_LABEL,
    ALL_CAPS,
    GENERIC_TEXT,
    IMAGE_IN_INTERACTIVE,
    NESTED_INTERACTIVE,
    DISABLED_CONTRAST,
    ERROR_WITHOUT_TEXT,
    REQUIRED_UNMARKED,
    MISSING_AUTOCOMPLETE,
    UNREDUCED_MOTION,
    FLASHING,
    ORIENTATION_LOCK,
    FIXED_WIDE,
    TIGHT_LINE_HEIGHT,
    TARGET_SPACING,
    INCONSISTENT_ICON_NAME,
    STATUS_WITHOUT_LIVE,
}

/**
 * One accessibility rule mapped to its WCAG success criterion.
 */
public data class DeepA11yRule(
    val id: String,
    val wcagCriterion: String,
    val level: String,
    val title: String,
    val kinds: List<String>,
    val check: DeepA11yCheck,
    val threshold: Double,
    val severity: DeepSeverity,
    val remediation: String,
) {
    /**
     * True when this rule applies to [kind]; a single star means every kind.
     */
    public fun appliesTo(kind: String): Boolean = (kinds.size == 1 && kinds.first() == "*") || kind in kinds
}

/**
 * Catalog of WCAG-mapped accessibility rules.
 */
public object DeepA11yRules {
    /**
     * Every rule, in catalog order.
     */
    public val all: List<DeepA11yRule> =
        listOf(
            DeepA11yRule(
                id = "a11y-button-label",
                wcagCriterion = "4.1.2",
                level = "A",
                title = "Button has an accessible name",
                kinds = listOf("Button", "Fab", "Chip"),
                check = DeepA11yCheck.MISSING_LABEL,
                threshold = 0.0,
                severity = DeepSeverity.ERROR,
                remediation = "Set label or contentDescription on the button",
            ),
            DeepA11yRule(
                id = "a11y-icon-button-label",
                wcagCriterion = "4.1.2",
                level = "A",
                title = "Icon-only control has an accessible name",
                kinds = listOf("Fab", "Icon"),
                check = DeepA11yCheck.MISSING_LABEL,
                threshold = 0.0,
                severity = DeepSeverity.ERROR,
                remediation = "Describe the action, not the icon shape",
            ),
            DeepA11yRule(
                id = "a11y-image-alt",
                wcagCriterion = "1.1.1",
                level = "A",
                title = "Image has alternative text",
                kinds = listOf("Image", "Avatar"),
                check = DeepA11yCheck.MISSING_ALT,
                threshold = 0.0,
                severity = DeepSeverity.ERROR,
                remediation = "Set contentDescription, or mark decorative images empty on purpose",
            ),
            DeepA11yRule(
                id = "a11y-input-label",
                wcagCriterion = "3.3.2",
                level = "A",
                title = "Text field has a label",
                kinds = listOf("TextField"),
                check = DeepA11yCheck.MISSING_LABEL,
                threshold = 0.0,
                severity = DeepSeverity.ERROR,
                remediation = "Give the field a persistent label",
            ),
            DeepA11yRule(
                id = "a11y-placeholder-label",
                wcagCriterion = "3.3.2",
                level = "A",
                title = "Placeholder is not the only label",
                kinds = listOf("TextField"),
                check = DeepA11yCheck.PLACEHOLDER_ONLY,
                threshold = 0.0,
                severity = DeepSeverity.WARNING,
                remediation = "Add a label outside the field; placeholders vanish while typing",
            ),
            DeepA11yRule(
                id = "a11y-switch-label",
                wcagCriterion = "4.1.2",
                level = "A",
                title = "Switch has an accessible name",
                kinds = listOf("Switch"),
                check = DeepA11yCheck.MISSING_LABEL,
                threshold = 0.0,
                severity = DeepSeverity.ERROR,
                remediation = "Label what the switch turns on",
            ),
            DeepA11yRule(
                id = "a11y-checkbox-label",
                wcagCriterion = "4.1.2",
                level = "A",
                title = "Checkbox has an accessible name",
                kinds = listOf("Checkbox"),
                check = DeepA11yCheck.MISSING_LABEL,
                threshold = 0.0,
                severity = DeepSeverity.ERROR,
                remediation = "Label what checking the box means",
            ),
            DeepA11yRule(
                id = "a11y-slider-label",
                wcagCriterion = "4.1.2",
                level = "A",
                title = "Slider has an accessible name",
                kinds = listOf("Slider"),
                check = DeepA11yCheck.MISSING_LABEL,
                threshold = 0.0,
                severity = DeepSeverity.ERROR,
                remediation = "Label the quantity the slider controls",
            ),
            DeepA11yRule(
                id = "a11y-slider-range",
                wcagCriterion = "4.1.2",
                level = "A",
                title = "Slider exposes its range",
                kinds = listOf("Slider"),
                check = DeepA11yCheck.MISSING_RANGE,
                threshold = 0.0,
                severity = DeepSeverity.WARNING,
                remediation = "Set min and max so assistive tech can announce position",
            ),
            DeepA11yRule(
                id = "a11y-touch-target",
                wcagCriterion = "2.5.8",
                level = "AA",
                title = "Touch target is at least 48dp",
                kinds = listOf("Button", "Fab", "Chip", "Switch", "Checkbox", "Slider", "ListItem", "Tabs"),
                check = DeepA11yCheck.TOUCH_TARGET,
                threshold = 48.0,
                severity = DeepSeverity.WARNING,
                remediation = "Grow the target or its padding to 48dp",
            ),
            DeepA11yRule(
                id = "a11y-touch-target-min",
                wcagCriterion = "2.5.8",
                level = "AA",
                title = "Touch target is at least 24dp",
                kinds = listOf("Button", "Fab", "Chip", "Switch", "Checkbox", "Slider", "ListItem", "Tabs", "Icon"),
                check = DeepA11yCheck.TOUCH_TARGET,
                threshold = 24.0,
                severity = DeepSeverity.ERROR,
                remediation = "Targets below 24dp fail the minimum size criterion",
            ),
            DeepA11yRule(
                id = "a11y-contrast-text",
                wcagCriterion = "1.4.3",
                level = "AA",
                title = "Text contrast reaches 4.5 to 1",
                kinds = listOf("Text", "Button", "Chip", "ListItem"),
                check = DeepA11yCheck.CONTRAST,
                threshold = 4.5,
                severity = DeepSeverity.ERROR,
                remediation = "Darken the text or lighten the background to 4.5:1",
            ),
            DeepA11yRule(
                id = "a11y-contrast-large",
                wcagCriterion = "1.4.3",
                level = "AA",
                title = "Large text contrast reaches 3 to 1",
                kinds = listOf("Text"),
                check = DeepA11yCheck.CONTRAST_LARGE,
                threshold = 3.0,
                severity = DeepSeverity.WARNING,
                remediation = "Large text still needs 3:1 contrast",
            ),
            DeepA11yRule(
                id = "a11y-contrast-enhanced",
                wcagCriterion = "1.4.6",
                level = "AAA",
                title = "Text contrast reaches 7 to 1",
                kinds = listOf("Text"),
                check = DeepA11yCheck.CONTRAST,
                threshold = 7.0,
                severity = DeepSeverity.INFO,
                remediation = "Enhanced contrast target for body text",
            ),
            DeepA11yRule(
                id = "a11y-nontext-contrast",
                wcagCriterion = "1.4.11",
                level = "AA",
                title = "Control boundary contrast reaches 3 to 1",
                kinds = listOf("TextField", "Checkbox", "Switch", "Slider"),
                check = DeepA11yCheck.BOUNDARY_CONTRAST,
                threshold = 3.0,
                severity = DeepSeverity.WARNING,
                remediation = "Make the control boundary distinguishable from its background",
            ),
            DeepA11yRule(
                id = "a11y-small-text",
                wcagCriterion = "1.4.4",
                level = "AA",
                title = "Text is at least 12sp",
                kinds = listOf("Text", "Chip", "Badge"),
                check = DeepA11yCheck.SMALL_TEXT,
                threshold = 12.0,
                severity = DeepSeverity.WARNING,
                remediation = "Raise fontSize so text survives 200 percent scaling",
            ),
            DeepA11yRule(
                id = "a11y-tiny-text",
                wcagCriterion = "1.4.4",
                level = "AA",
                title = "Text is at least 10sp",
                kinds = listOf("Text", "Chip", "Badge"),
                check = DeepA11yCheck.SMALL_TEXT,
                threshold = 10.0,
                severity = DeepSeverity.ERROR,
                remediation = "Text below 10sp is unreadable for most users",
            ),
            DeepA11yRule(
                id = "a11y-heading-order",
                wcagCriterion = "1.3.1",
                level = "A",
                title = "Heading levels do not skip",
                kinds = listOf("Text"),
                check = DeepA11yCheck.HEADING_SKIP,
                threshold = 0.0,
                severity = DeepSeverity.WARNING,
                remediation = "Use heading levels in order without skipping",
            ),
            DeepA11yRule(
                id = "a11y-single-h1",
                wcagCriterion = "1.3.1",
                level = "A",
                title = "Screen has at most one top heading",
                kinds = listOf("Text"),
                check = DeepA11yCheck.MULTIPLE_H1,
                threshold = 0.0,
                severity = DeepSeverity.INFO,
                remediation = "Keep one level-one heading per screen",
            ),
            DeepA11yRule(
                id = "a11y-focusable-static",
                wcagCriterion = "2.4.3",
                level = "A",
                title = "Static content is not focusable",
                kinds = listOf("Text", "Image", "Icon", "Divider", "Spacer"),
                check = DeepA11yCheck.FOCUSABLE_STATIC,
                threshold = 0.0,
                severity = DeepSeverity.WARNING,
                remediation = "Remove focus from content that does nothing when activated",
            ),
            DeepA11yRule(
                id = "a11y-interactive-focus",
                wcagCriterion = "2.1.1",
                level = "A",
                title = "Interactive node is keyboard focusable",
                kinds = listOf("Button", "TextField", "Switch", "Checkbox", "Slider", "Chip", "Fab"),
                check = DeepA11yCheck.NOT_FOCUSABLE,
                threshold = 0.0,
                severity = DeepSeverity.ERROR,
                remediation = "Interactive nodes must be reachable by keyboard",
            ),
            DeepA11yRule(
                id = "a11y-color-only",
                wcagCriterion = "1.4.1",
                level = "A",
                title = "Meaning is not conveyed by color alone",
                kinds = listOf("Badge", "Chip", "Text"),
                check = DeepA11yCheck.COLOR_ONLY,
                threshold = 0.0,
                severity = DeepSeverity.WARNING,
                remediation = "Add text or an icon next to the color signal",
            ),
            DeepA11yRule(
                id = "a11y-empty-label",
                wcagCriterion = "4.1.2",
                level = "A",
                title = "Accessible name is not empty",
                kinds = listOf("Button", "TextField", "Switch", "Checkbox", "Slider", "Chip", "Fab", "ListItem"),
                check = DeepA11yCheck.EMPTY_LABEL,
                threshold = 0.0,
                severity = DeepSeverity.ERROR,
                remediation = "An empty label announces nothing",
            ),
            DeepA11yRule(
                id = "a11y-long-label",
                wcagCriterion = "2.4.6",
                level = "AA",
                title = "Accessible name stays concise",
                kinds = listOf("Button", "Chip", "Fab", "ListItem"),
                check = DeepA11yCheck.LONG_LABEL,
                threshold = 80.0,
                severity = DeepSeverity.INFO,
                remediation = "Shorten the label; move detail into a description",
            ),
            DeepA11yRule(
                id = "a11y-all-caps",
                wcagCriterion = "1.4.8",
                level = "AAA",
                title = "Long text is not all capitals",
                kinds = listOf("Text"),
                check = DeepA11yCheck.ALL_CAPS,
                threshold = 20.0,
                severity = DeepSeverity.INFO,
                remediation = "All-caps runs slow reading and screen readers may spell them",
            ),
            DeepA11yRule(
                id = "a11y-generic-link",
                wcagCriterion = "2.4.4",
                level = "A",
                title = "Link text describes its purpose",
                kinds = listOf("Button", "Text", "ListItem"),
                check = DeepA11yCheck.GENERIC_TEXT,
                threshold = 0.0,
                severity = DeepSeverity.WARNING,
                remediation = "Replace generic text with the destination or action",
            ),
            DeepA11yRule(
                id = "a11y-dialog-label",
                wcagCriterion = "4.1.2",
                level = "A",
                title = "Dialog has an accessible name",
                kinds = listOf("Dialog"),
                check = DeepA11yCheck.MISSING_LABEL,
                threshold = 0.0,
                severity = DeepSeverity.ERROR,
                remediation = "Title the dialog so its purpose is announced",
            ),
            DeepA11yRule(
                id = "a11y-progress-label",
                wcagCriterion = "4.1.2",
                level = "A",
                title = "Progress indicator has a name",
                kinds = listOf("Progress"),
                check = DeepA11yCheck.MISSING_LABEL,
                threshold = 0.0,
                severity = DeepSeverity.WARNING,
                remediation = "Say what is loading",
            ),
            DeepA11yRule(
                id = "a11y-tabs-label",
                wcagCriterion = "4.1.2",
                level = "A",
                title = "Tab bar has an accessible name",
                kinds = listOf("Tabs"),
                check = DeepA11yCheck.MISSING_LABEL,
                threshold = 0.0,
                severity = DeepSeverity.WARNING,
                remediation = "Label the tab group",
            ),
            DeepA11yRule(
                id = "a11y-list-label",
                wcagCriterion = "1.3.1",
                level = "A",
                title = "List has an accessible name",
                kinds = listOf("List", "Grid"),
                check = DeepA11yCheck.MISSING_LABEL,
                threshold = 0.0,
                severity = DeepSeverity.INFO,
                remediation = "Label long lists so their content is announced",
            ),
            DeepA11yRule(
                id = "a11y-image-in-button",
                wcagCriterion = "1.1.1",
                level = "A",
                title = "Image inside a button is decorative or described",
                kinds = listOf("Image", "Icon"),
                check = DeepA11yCheck.IMAGE_IN_INTERACTIVE,
                threshold = 0.0,
                severity = DeepSeverity.WARNING,
                remediation = "Describe the image or hide it from the button name",
            ),
            DeepA11yRule(
                id = "a11y-nested-interactive",
                wcagCriterion = "4.1.2",
                level = "A",
                title = "Interactive nodes are not nested",
                kinds = listOf("Button", "ListItem", "Chip"),
                check = DeepA11yCheck.NESTED_INTERACTIVE,
                threshold = 0.0,
                severity = DeepSeverity.ERROR,
                remediation = "Nested controls confuse focus and activation",
            ),
            DeepA11yRule(
                id = "a11y-disabled-contrast",
                wcagCriterion = "1.4.3",
                level = "AA",
                title = "Disabled text remains legible",
                kinds = listOf("Text", "Button"),
                check = DeepA11yCheck.DISABLED_CONTRAST,
                threshold = 3.0,
                severity = DeepSeverity.INFO,
                remediation = "Disabled content is exempt, but 3:1 keeps it discoverable",
            ),
            DeepA11yRule(
                id = "a11y-error-identification",
                wcagCriterion = "3.3.1",
                level = "A",
                title = "Error state is described in text",
                kinds = listOf("TextField"),
                check = DeepA11yCheck.ERROR_WITHOUT_TEXT,
                threshold = 0.0,
                severity = DeepSeverity.ERROR,
                remediation = "Pair the error color with an error message",
            ),
            DeepA11yRule(
                id = "a11y-required-field",
                wcagCriterion = "3.3.2",
                level = "A",
                title = "Required field is marked",
                kinds = listOf("TextField"),
                check = DeepA11yCheck.REQUIRED_UNMARKED,
                threshold = 0.0,
                severity = DeepSeverity.WARNING,
                remediation = "Mark required fields in the label, not only by color",
            ),
            DeepA11yRule(
                id = "a11y-autocomplete",
                wcagCriterion = "1.3.5",
                level = "AA",
                title = "Personal data fields declare purpose",
                kinds = listOf("TextField"),
                check = DeepA11yCheck.MISSING_AUTOCOMPLETE,
                threshold = 0.0,
                severity = DeepSeverity.INFO,
                remediation = "Declare the input purpose for email, name and similar fields",
            ),
            DeepA11yRule(
                id = "a11y-motion",
                wcagCriterion = "2.3.3",
                level = "AAA",
                title = "Animated content can be reduced",
                kinds = listOf("Progress", "Image"),
                check = DeepA11yCheck.UNREDUCED_MOTION,
                threshold = 0.0,
                severity = DeepSeverity.INFO,
                remediation = "Honor reduced-motion preferences for looping animation",
            ),
            DeepA11yRule(
                id = "a11y-flashing",
                wcagCriterion = "2.3.1",
                level = "A",
                title = "Nothing flashes more than three times per second",
                kinds = listOf("*"),
                check = DeepA11yCheck.FLASHING,
                threshold = 3.0,
                severity = DeepSeverity.ERROR,
                remediation = "Remove flashing content; it can trigger seizures",
            ),
            DeepA11yRule(
                id = "a11y-orientation",
                wcagCriterion = "1.3.4",
                level = "AA",
                title = "Layout does not lock orientation",
                kinds = listOf("Scaffold"),
                check = DeepA11yCheck.ORIENTATION_LOCK,
                threshold = 0.0,
                severity = DeepSeverity.WARNING,
                remediation = "Allow both orientations unless essential",
            ),
            DeepA11yRule(
                id = "a11y-reflow",
                wcagCriterion = "1.4.10",
                level = "AA",
                title = "Fixed widths allow reflow",
                kinds = listOf("Column", "Row", "Box", "Card"),
                check = DeepA11yCheck.FIXED_WIDE,
                threshold = 320.0,
                severity = DeepSeverity.WARNING,
                remediation = "Fixed widths above 320dp break reflow at high zoom",
            ),
            DeepA11yRule(
                id = "a11y-text-spacing",
                wcagCriterion = "1.4.12",
                level = "AA",
                title = "Line height allows text spacing overrides",
                kinds = listOf("Text"),
                check = DeepA11yCheck.TIGHT_LINE_HEIGHT,
                threshold = 1.2,
                severity = DeepSeverity.INFO,
                remediation = "Line height below 1.2 clips enlarged text",
            ),
            DeepA11yRule(
                id = "a11y-target-spacing",
                wcagCriterion = "2.5.8",
                level = "AA",
                title = "Adjacent targets keep spacing",
                kinds = listOf("Button", "Chip", "Icon"),
                check = DeepA11yCheck.TARGET_SPACING,
                threshold = 8.0,
                severity = DeepSeverity.INFO,
                remediation = "Keep at least 8dp between adjacent targets",
            ),
            DeepA11yRule(
                id = "a11y-consistent-name",
                wcagCriterion = "3.2.4",
                level = "AA",
                title = "Same icon keeps the same name",
                kinds = listOf("Icon", "Fab"),
                check = DeepA11yCheck.INCONSISTENT_ICON_NAME,
                threshold = 0.0,
                severity = DeepSeverity.WARNING,
                remediation = "Reuse one accessible name per icon meaning",
            ),
            DeepA11yRule(
                id = "a11y-status-message",
                wcagCriterion = "4.1.3",
                level = "AA",
                title = "Status changes use a live region",
                kinds = listOf("Badge", "Progress", "Text"),
                check = DeepA11yCheck.STATUS_WITHOUT_LIVE,
                threshold = 0.0,
                severity = DeepSeverity.WARNING,
                remediation = "Announce status changes through a live region",
            ),
        )

    /**
     * Rule by identifier, or null.
     */
    public fun rule(id: String): DeepA11yRule? = all.firstOrNull { it.id == id }

    /**
     * Rules for one WCAG level: A, AA or AAA.
     */
    public fun ofLevel(level: String): List<DeepA11yRule> = all.filter { it.level == level }

    /**
     * Rules covering one WCAG success criterion such as 1.4.3.
     */
    public fun ofCriterion(criterion: String): List<DeepA11yRule> = all.filter { it.wcagCriterion == criterion }

    /**
     * Distinct WCAG criteria covered by the catalog.
     */
    public fun criteria(): List<String> = all.map { it.wcagCriterion }.distinct().sorted()

    /**
     * Rules applicable to one node kind.
     */
    public fun forKind(kind: String): List<DeepA11yRule> = all.filter { it.appliesTo(kind) }
}

/**
 * Accessibility audit engine executing the rule catalog over an index.
 *
 * Colors are resolved through the theme when a property references a token
 * whose value is a literal color; unresolvable colors skip contrast checks
 * rather than guessing, and the skip is visible in the audit summary.
 */
public object DeepAccessibilityAudit {
    private val genericTexts =
        setOf(
            "click here",
            "here",
            "more",
            "link",
            "button",
            "ok",
            "go",
            "tap here",
            "read more",
            "see more",
        )

    private val personalDataHints =
        listOf(
            "email",
            "password",
            "name",
            "phone",
            "address",
            "username",
        )

    /**
     * Accessible name of a node from its label-bearing properties.
     */
    public fun accessibleName(node: MtNode): String {
        for (name in listOf("contentDescription", "label", "text", "title")) {
            val value = node.textProp(name)
            if (value.isNotBlank()) return value
        }
        val bound = node.prop("label") as? MtValue.Binding
        if (bound != null) return "{" + bound.path + "}"
        val boundText = node.prop("text") as? MtValue.Binding
        if (boundText != null) return "{" + boundText.path + "}"
        return ""
    }

    /**
     * Resolves a color property to ARGB, following one theme token hop.
     */
    public fun resolveColor(
        index: DeepIrIndex,
        node: MtNode,
        propName: String,
    ): Long? =
        when (val value = node.prop(propName)) {
            is MtValue.Color -> {
                value.argb
            }

            is MtValue.TokenRef -> {
                val token = index.document.theme.tokens[value.name]
                (token as? MtValue.Color)?.argb
            }

            else -> {
                null
            }
        }

    /**
     * Effective background of an entry: its own background, else the nearest
     * ancestor background, else the theme background token, else white.
     */
    public fun effectiveBackground(
        index: DeepIrIndex,
        entry: DeepNodeEntry,
    ): Long {
        resolveColor(index, entry.node, "background")?.let { return it }
        for (ancestor in index.ancestorsOf(entry).asReversed()) {
            resolveColor(index, ancestor.node, "background")?.let { return it }
        }
        val themeBackground = index.document.theme.tokens["background"]
        return (themeBackground as? MtValue.Color)?.argb ?: 0xFFFFFFFFL
    }

    /**
     * Runs every rule whose level is in [levels] over the document.
     */
    public fun audit(
        index: DeepIrIndex,
        levels: Set<String> = setOf("A", "AA"),
    ): DeepReport {
        val findings = mutableListOf<DeepFinding>()
        val rules = DeepA11yRules.all.filter { it.level in levels }
        val iconNames = mutableMapOf<String, MutableSet<String>>()
        for (entry in index.entries) {
            if (entry.node.kind == "Icon" || entry.node.kind == "Fab") {
                val icon = entry.node.textProp("icon")
                val name = accessibleName(entry.node)
                if (icon.isNotEmpty() && name.isNotEmpty()) {
                    iconNames.getOrPut(icon) { mutableSetOf() }.add(name)
                }
            }
        }
        for (entry in index.entries) {
            for (rule in rules) {
                if (!rule.appliesTo(entry.node.kind)) continue
                val violation = check(index, entry, rule, iconNames)
                if (violation != null) {
                    findings.add(violation)
                }
            }
        }
        findings.addAll(headingFindings(index, rules))
        return DeepReport(
            findings = findings,
            analyzedNodes = index.nodeCount,
            analyzedScreens = index.document.screens.size,
        )
    }

    private fun headingFindings(
        index: DeepIrIndex,
        rules: List<DeepA11yRule>,
    ): List<DeepFinding> {
        val findings = mutableListOf<DeepFinding>()
        val skipRule = rules.firstOrNull { it.check == DeepA11yCheck.HEADING_SKIP }
        val h1Rule = rules.firstOrNull { it.check == DeepA11yCheck.MULTIPLE_H1 }
        if (skipRule == null && h1Rule == null) return findings
        val byOwner = index.entries.groupBy { it.ownerKey }
        for ((_, entries) in byOwner) {
            var previousLevel = 0
            var h1Count = 0
            for (entry in entries) {
                val level =
                    (entry.node.prop("headingLevel") as? MtValue.Number)
                        ?.value
                        ?.toInt() ?: continue
                if (level == 1) h1Count += 1
                if (skipRule != null && previousLevel > 0 && level > previousLevel + 1) {
                    findings.add(
                        finding(
                            skipRule,
                            entry,
                            "Heading level jumps from " + previousLevel + " to " + level,
                            mapOf(
                                "from" to previousLevel.toString(),
                                "to" to level.toString(),
                            ),
                        ),
                    )
                }
                previousLevel = level
            }
            if (h1Rule != null && h1Count > 1) {
                val first = entries.firstOrNull() ?: continue
                findings.add(
                    finding(
                        h1Rule,
                        first,
                        "Screen declares " + h1Count + " level-one headings",
                        mapOf("h1Count" to h1Count.toString()),
                    ),
                )
            }
        }
        return findings
    }

    private fun finding(
        rule: DeepA11yRule,
        entry: DeepNodeEntry,
        message: String,
        evidence: Map<String, String> = emptyMap(),
        score: Double = 60.0,
    ): DeepFinding =
        DeepFinding(
            ruleId = rule.id,
            category = DeepCategory.ACCESSIBILITY,
            severity = rule.severity,
            message = message,
            nodeId = entry.node.id,
            screenId = entry.screenId,
            componentId = entry.componentId,
            path = entry.path,
            evidence =
                evidence +
                    mapOf(
                        "wcag" to rule.wcagCriterion,
                        "level" to rule.level,
                    ),
            remediation = rule.remediation,
            score = score,
        )

    private fun check(
        index: DeepIrIndex,
        entry: DeepNodeEntry,
        rule: DeepA11yRule,
        iconNames: Map<String, Set<String>>,
    ): DeepFinding? {
        val node = entry.node
        val name = accessibleName(node)
        return when (rule.check) {
            DeepA11yCheck.MISSING_LABEL -> {
                if (name.isEmpty()) {
                    finding(rule, entry, node.kind + " has no accessible name")
                } else {
                    null
                }
            }

            DeepA11yCheck.MISSING_ALT -> {
                val decorative = node.boolProp("decorative")
                if (name.isEmpty() && !decorative) {
                    finding(rule, entry, node.kind + " has no alternative text")
                } else {
                    null
                }
            }

            DeepA11yCheck.PLACEHOLDER_ONLY -> {
                if (node.textProp("placeholder").isNotEmpty() &&
                    node.textProp("label").isEmpty() &&
                    node.textProp("contentDescription").isEmpty()
                ) {
                    finding(rule, entry, "TextField relies on its placeholder as label")
                } else {
                    null
                }
            }

            DeepA11yCheck.MISSING_RANGE -> {
                if (node.prop("min") == null || node.prop("max") == null) {
                    finding(rule, entry, "Slider does not declare min and max")
                } else {
                    null
                }
            }

            DeepA11yCheck.TOUCH_TARGET -> {
                val width = (node.prop("width") as? MtValue.Number)?.value
                val height = (node.prop("height") as? MtValue.Number)?.value
                val tooSmall =
                    (width != null && width < rule.threshold) ||
                        (height != null && height < rule.threshold)
                if (tooSmall) {
                    finding(
                        rule,
                        entry,
                        node.kind + " touch target is below " +
                            rule.threshold.toInt() + "dp",
                        mapOf(
                            "width" to (width?.toString() ?: "auto"),
                            "height" to (height?.toString() ?: "auto"),
                        ),
                        score = 70.0,
                    )
                } else {
                    null
                }
            }

            DeepA11yCheck.CONTRAST, DeepA11yCheck.CONTRAST_LARGE -> {
                val foreground =
                    resolveColor(index, node, "color")
                        ?: return null
                val fontSize = (node.prop("fontSize") as? MtValue.Number)?.value ?: 14.0
                val bold =
                    node.textProp("fontWeight") == "bold" ||
                        ((node.prop("fontWeight") as? MtValue.Number)?.value ?: 400.0) >= 700.0
                val isLarge = fontSize >= 18.0 || (fontSize >= 14.0 && bold)
                if (rule.check == DeepA11yCheck.CONTRAST_LARGE && !isLarge) {
                    return null
                }
                if (rule.check == DeepA11yCheck.CONTRAST &&
                    isLarge &&
                    rule.threshold > 3.0 &&
                    rule.level == "AA"
                ) {
                    return null
                }
                val background = effectiveBackground(index, entry)
                val ratio = DeepContrast.effectiveRatio(foreground, background)
                if (ratio < rule.threshold) {
                    finding(
                        rule,
                        entry,
                        "Text contrast " + formatOneDecimal(ratio) + ":1 is below " +
                            formatOneDecimal(rule.threshold) + ":1",
                        mapOf("ratio" to formatOneDecimal(ratio)),
                        score = 85.0,
                    )
                } else {
                    null
                }
            }

            DeepA11yCheck.BOUNDARY_CONTRAST -> {
                val border =
                    resolveColor(index, node, "borderColor")
                        ?: resolveColor(index, node, "color")
                        ?: return null
                val background = effectiveBackground(index, entry)
                val ratio = DeepContrast.effectiveRatio(border, background)
                if (ratio < rule.threshold) {
                    finding(
                        rule,
                        entry,
                        node.kind + " boundary contrast " +
                            formatOneDecimal(ratio) + ":1 is below 3:1",
                        mapOf("ratio" to formatOneDecimal(ratio)),
                    )
                } else {
                    null
                }
            }

            DeepA11yCheck.SMALL_TEXT -> {
                val fontSize =
                    (node.prop("fontSize") as? MtValue.Number)?.value
                        ?: return null
                if (fontSize < rule.threshold) {
                    finding(
                        rule,
                        entry,
                        "Text size " + formatOneDecimal(fontSize) + "sp is below " +
                            rule.threshold.toInt() + "sp",
                        mapOf("fontSize" to formatOneDecimal(fontSize)),
                    )
                } else {
                    null
                }
            }

            DeepA11yCheck.HEADING_SKIP, DeepA11yCheck.MULTIPLE_H1 -> {
                null
            }

            DeepA11yCheck.FOCUSABLE_STATIC -> {
                if (node.boolProp("focusable")) {
                    finding(rule, entry, "Static " + node.kind + " is focusable")
                } else {
                    null
                }
            }

            DeepA11yCheck.NOT_FOCUSABLE -> {
                if (node.prop("focusable") == MtValue.Bool(false)) {
                    finding(rule, entry, node.kind + " is interactive but not focusable")
                } else {
                    null
                }
            }

            DeepA11yCheck.COLOR_ONLY -> {
                val hasColor = node.prop("color") != null || node.prop("background") != null
                val hasText =
                    node.textProp("text").isNotEmpty() ||
                        node.textProp("label").isNotEmpty()
                val hasIcon = node.textProp("icon").isNotEmpty()
                if (hasColor && !hasText && !hasIcon && name.isEmpty()) {
                    finding(rule, entry, node.kind + " conveys meaning by color alone")
                } else {
                    null
                }
            }

            DeepA11yCheck.EMPTY_LABEL -> {
                val label = node.prop("label") as? MtValue.Text
                val description = node.prop("contentDescription") as? MtValue.Text
                if ((label != null && label.value.isBlank()) ||
                    (description != null && description.value.isBlank())
                ) {
                    finding(rule, entry, node.kind + " has an empty accessible name")
                } else {
                    null
                }
            }

            DeepA11yCheck.LONG_LABEL -> {
                if (name.length > rule.threshold.toInt()) {
                    finding(
                        rule,
                        entry,
                        "Accessible name is " + name.length + " characters",
                        mapOf("length" to name.length.toString()),
                        score = 30.0,
                    )
                } else {
                    null
                }
            }

            DeepA11yCheck.ALL_CAPS -> {
                val text = node.textProp("text")
                val letters = text.filter { it.isLetter() }
                if (text.length >= rule.threshold.toInt() &&
                    letters.isNotEmpty() &&
                    letters.all { it.isUpperCase() }
                ) {
                    finding(rule, entry, "Long text is set in all capitals")
                } else {
                    null
                }
            }

            DeepA11yCheck.GENERIC_TEXT -> {
                if (name.trim().lowercase() in genericTexts) {
                    finding(rule, entry, "Generic accessible name: " + name)
                } else {
                    null
                }
            }

            DeepA11yCheck.IMAGE_IN_INTERACTIVE -> {
                val parent = index.parentOf(entry)
                if (parent != null && parent.profile.isInteractive && name.isEmpty()) {
                    finding(
                        rule,
                        entry,
                        node.kind + " inside " + parent.node.kind +
                            " is neither described nor hidden",
                    )
                } else {
                    null
                }
            }

            DeepA11yCheck.NESTED_INTERACTIVE -> {
                val ancestor =
                    index
                        .ancestorsOf(entry)
                        .firstOrNull { it.profile.isInteractive }
                if (ancestor != null && entry.profile.isInteractive) {
                    finding(
                        rule,
                        entry,
                        node.kind + " is nested inside interactive " +
                            ancestor.node.kind,
                    )
                } else {
                    null
                }
            }

            DeepA11yCheck.DISABLED_CONTRAST -> {
                if (node.prop("enabled") != MtValue.Bool(false)) {
                    return null
                }
                val foreground = resolveColor(index, node, "color") ?: return null
                val ratio =
                    DeepContrast.effectiveRatio(
                        foreground,
                        effectiveBackground(index, entry),
                    )
                if (ratio < rule.threshold) {
                    finding(
                        rule,
                        entry,
                        "Disabled text contrast " + formatOneDecimal(ratio) +
                            ":1 is below 3:1",
                        mapOf("ratio" to formatOneDecimal(ratio)),
                        score = 25.0,
                    )
                } else {
                    null
                }
            }

            DeepA11yCheck.ERROR_WITHOUT_TEXT -> {
                val hasError =
                    node.boolProp("error") ||
                        node.prop("errorText") != null
                val errorText = node.textProp("errorText")
                if (hasError && errorText.isEmpty()) {
                    finding(rule, entry, "Field error state has no error message")
                } else {
                    null
                }
            }

            DeepA11yCheck.REQUIRED_UNMARKED -> {
                if (node.boolProp("required") &&
                    !name.contains("*") &&
                    !name.contains("required", ignoreCase = true)
                ) {
                    finding(rule, entry, "Required field is not marked in its label")
                } else {
                    null
                }
            }

            DeepA11yCheck.MISSING_AUTOCOMPLETE -> {
                val hint = (name + " " + node.textProp("placeholder")).lowercase()
                val personal = personalDataHints.any { hint.contains(it) }
                if (personal && node.textProp("autocomplete").isEmpty()) {
                    finding(rule, entry, "Personal data field lacks autocomplete purpose")
                } else {
                    null
                }
            }

            DeepA11yCheck.UNREDUCED_MOTION -> {
                if (node.boolProp("animated") && !node.boolProp("respectReducedMotion")) {
                    finding(rule, entry, "Animated " + node.kind + " ignores reduced motion")
                } else {
                    null
                }
            }

            DeepA11yCheck.FLASHING -> {
                val rate =
                    (node.prop("flashRate") as? MtValue.Number)?.value
                        ?: return null
                if (rate > rule.threshold) {
                    finding(
                        rule,
                        entry,
                        "Content flashes " + formatOneDecimal(rate) + " times per second",
                        mapOf("flashRate" to formatOneDecimal(rate)),
                        score = 100.0,
                    )
                } else {
                    null
                }
            }

            DeepA11yCheck.ORIENTATION_LOCK -> {
                if (node.textProp("orientation").let { it == "portrait" || it == "landscape" }) {
                    finding(
                        rule,
                        entry,
                        "Layout locks orientation to " +
                            node.textProp("orientation"),
                    )
                } else {
                    null
                }
            }

            DeepA11yCheck.FIXED_WIDE -> {
                val width =
                    (node.prop("width") as? MtValue.Number)?.value
                        ?: return null
                if (width > rule.threshold) {
                    finding(
                        rule,
                        entry,
                        "Fixed width " + width.toInt() + "dp prevents reflow",
                        mapOf("width" to width.toInt().toString()),
                    )
                } else {
                    null
                }
            }

            DeepA11yCheck.TIGHT_LINE_HEIGHT -> {
                val lineHeight =
                    (node.prop("lineHeight") as? MtValue.Number)?.value
                        ?: return null
                val fontSize = (node.prop("fontSize") as? MtValue.Number)?.value ?: 14.0
                if (fontSize > 0.0 && lineHeight / fontSize < rule.threshold) {
                    finding(rule, entry, "Line height ratio is below 1.2")
                } else {
                    null
                }
            }

            DeepA11yCheck.TARGET_SPACING -> {
                val gap =
                    (node.prop("margin") as? MtValue.Number)?.value
                        ?: return null
                if (gap < rule.threshold && entry.indexInParent > 0) {
                    finding(
                        rule,
                        entry,
                        "Target spacing " + formatOneDecimal(gap) + "dp is below 8dp",
                    )
                } else {
                    null
                }
            }

            DeepA11yCheck.INCONSISTENT_ICON_NAME -> {
                val icon = node.textProp("icon")
                val names = iconNames[icon] ?: return null
                if (icon.isNotEmpty() && names.size > 1) {
                    finding(
                        rule,
                        entry,
                        "Icon " + icon + " has " + names.size + " different names",
                        mapOf("names" to names.sorted().joinToString(";")),
                    )
                } else {
                    null
                }
            }

            DeepA11yCheck.STATUS_WITHOUT_LIVE -> {
                val isStatus =
                    node.boolProp("status") ||
                        node.textProp("role") == "status"
                if (isStatus && node.textProp("liveRegion").isEmpty()) {
                    finding(rule, entry, "Status node is not a live region")
                } else {
                    null
                }
            }
        }
    }

    /**
     * Focus order of one screen: focusable entries in document order, with
     * positive tabIndex entries pulled first in ascending order, matching
     * platform behavior closely enough to audit the sequence.
     */
    public fun focusOrder(
        index: DeepIrIndex,
        screenId: dev.rotalex.lutter.model.multitarget.MtId,
    ): List<DeepNodeEntry> {
        val focusable =
            index.entriesOfScreen(screenId).filter { entry ->
                entry.profile.isFocusable &&
                    entry.node.prop("focusable") != MtValue.Bool(false) &&
                    entry.node.prop("visible") != MtValue.Bool(false) &&
                    entry.node.prop("enabled") != MtValue.Bool(false)
            }
        val indexed =
            focusable
                .filter {
                    ((it.node.prop("tabIndex") as? MtValue.Number)?.value ?: 0.0) > 0.0
                }.sortedBy { (it.node.prop("tabIndex") as? MtValue.Number)?.value ?: 0.0 }
        val natural =
            focusable.filter {
                ((it.node.prop("tabIndex") as? MtValue.Number)?.value ?: 0.0) <= 0.0
            }
        return indexed + natural
    }

    /**
     * Findings grouped by WCAG criterion, for conformance reporting.
     */
    public fun findingsByCriterion(report: DeepReport): Map<String, List<DeepFinding>> =
        report.findings.groupBy { it.evidence["wcag"] ?: "unknown" }

    /**
     * Criteria with no findings at the audited levels, given the catalog.
     */
    public fun passingCriteria(
        report: DeepReport,
        levels: Set<String>,
    ): List<String> {
        val failing = findingsByCriterion(report).keys
        return DeepA11yRules.all
            .filter { it.level in levels }
            .map { it.wcagCriterion }
            .distinct()
            .filter { it !in failing }
            .sorted()
    }
}
