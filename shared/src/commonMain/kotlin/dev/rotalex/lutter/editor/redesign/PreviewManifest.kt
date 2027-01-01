package dev.rotalex.lutter.editor.redesign

/**
 * Manifest of rendered redesign assets.
 *
 * Assets live under assets/redesign/desktop and assets/redesign/mobile in
 * the package root, rendered with Fast Compose from the preview source in
 * the preview subpackage. Desktop renders at 1600x900dp, mobile at
 * 720x1280 render-dp (a 360x640dp phone at 2x design scale), density 1. This manifest is the contract the index
 * document and the tests check the files against.
 *
 * One rendered asset.
 */
public data class RdAssetSpec(
    val screenId: String,
    val formFactor: RdFormFactor,
    val widthDp: Int,
    val heightDp: Int,
    val density: Int,
) {
    /** Expected PNG width in pixels. */
    public fun widthPx(): Int = widthDp * density

    /** Expected PNG height in pixels. */
    public fun heightPx(): Int = heightDp * density

    /** File name, matching [RdScreenSpec.assetFileName]. */
    public fun fileName(): String = screenId + "-" + formFactor.name.lowercase() + ".png"

    /** Path relative to the package root. */
    public fun relativePath(): String = "assets/redesign/" + formFactor.name.lowercase() + "/" + fileName()
}

/** The full asset manifest: every screen, both form factors. */
public object RdPreviewManifest {
    /** Desktop preview size in dp. */
    public const val DESKTOP_WIDTH_DP: Int = 1600

    /** Desktop preview height in dp. */
    public const val DESKTOP_HEIGHT_DP: Int = 900

    /** Mobile preview width in dp. */
    public const val MOBILE_WIDTH_DP: Int = 720

    /** Mobile preview height in dp. */
    public const val MOBILE_HEIGHT_DP: Int = 1280

    /** Render density for both form factors. */
    public const val DENSITY: Int = 1

    /** Every expected asset. */
    public fun all(): List<RdAssetSpec> =
        RdScreens.all.flatMap { screen ->
            listOf(
                RdAssetSpec(
                    screen.id,
                    RdFormFactor.DESKTOP,
                    DESKTOP_WIDTH_DP,
                    DESKTOP_HEIGHT_DP,
                    DENSITY,
                ),
                RdAssetSpec(
                    screen.id,
                    RdFormFactor.MOBILE,
                    MOBILE_WIDTH_DP,
                    MOBILE_HEIGHT_DP,
                    DENSITY,
                ),
            )
        }

    /** Assets for one form factor. */
    public fun forFormFactor(formFactor: RdFormFactor): List<RdAssetSpec> = all().filter { it.formFactor == formFactor }

    /** Expected asset count. */
    public fun expectedCount(): Int = RdScreens.all.size * 2
}
