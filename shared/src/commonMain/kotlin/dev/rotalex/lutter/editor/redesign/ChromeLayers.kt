package dev.rotalex.lutter.editor.redesign

/**
 * Chrome layering and elevation.
 *
 * Flat panels separated by hairlines, not shadows: elevation is reserved
 * for transient surfaces (sheet, menu, dialog, tooltip) so depth always
 * means temporary. Z-order is declared once here.
 *
 * One chrome layer.
 */
public data class RdChromeLayer(
    val name: String,
    val zOrder: Int,
) {
    /** Whether this layer is transient and may cast a shadow. */
    public fun transient(): Boolean = zOrder >= 6
}

/** Layering rules. */
public object RdChromeLayers {
    /** Shadow blur for transient surfaces, in dp. */
    public const val TRANSIENT_SHADOW_DP: Double = 16.0

    /** All layers, back to front. */
    public val layers: List<RdChromeLayer> =
        listOf(
            RdChromeLayer(
                name = "canvas",
                zOrder = 0,
            ),
            RdChromeLayer(
                name = "artboard",
                zOrder = 1,
            ),
            RdChromeLayer(
                name = "guides",
                zOrder = 2,
            ),
            RdChromeLayer(
                name = "selection",
                zOrder = 3,
            ),
            RdChromeLayer(
                name = "panels",
                zOrder = 4,
            ),
            RdChromeLayer(
                name = "top-bar",
                zOrder = 5,
            ),
            RdChromeLayer(
                name = "rail",
                zOrder = 5,
            ),
            RdChromeLayer(
                name = "bottom-bar",
                zOrder = 5,
            ),
            RdChromeLayer(
                name = "sheet",
                zOrder = 6,
            ),
            RdChromeLayer(
                name = "menu",
                zOrder = 7,
            ),
            RdChromeLayer(
                name = "dialog",
                zOrder = 8,
            ),
            RdChromeLayer(
                name = "tooltip",
                zOrder = 9,
            ),
            RdChromeLayer(
                name = "drag-preview",
                zOrder = 10,
            ),
        )

    /** Layer by name, or null. */
    public fun byName(name: String): RdChromeLayer? = layers.firstOrNull { it.name == name }

    /** Whether [upper] renders above [lower]. */
    public fun above(
        upper: String,
        lower: String,
    ): Boolean {
        val u = byName(upper) ?: return false
        val l = byName(lower) ?: return false
        return u.zOrder > l.zOrder
    }

    /** Layers in render order. */
    public fun renderOrder(): List<RdChromeLayer> = layers.sortedBy { it.zOrder }
}
