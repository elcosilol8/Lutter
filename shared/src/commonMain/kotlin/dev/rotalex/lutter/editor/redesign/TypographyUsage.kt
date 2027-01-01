package dev.rotalex.lutter.editor.redesign

/**
 * Typography usage: where each type token appears.
 *
 * Two families only, UI sans and mono for code and values. Labels are
 * sentence case at label size, never tracked capitals; hierarchy comes
 * from size and weight, not from colour tricks or italics inside roman
 * headings.
 *
 * Usage of one type token.
 */
public data class RdTypeUsage(
    val tokenName: String,
    val usage: String,
) {
    /** Whether the token exists. */
    public fun tokenDeclared(): Boolean = RdTokens.type(tokenName) != null
}

/** The usage table. */
public object RdTypographyUsage {
    /** Usage per type token. */
    public val all: List<RdTypeUsage> =
        listOf(
            RdTypeUsage(
                tokenName = "caption",
                usage = "row subtitles and timestamps",
            ),
            RdTypeUsage(
                tokenName = "label",
                usage = "section headers and field labels",
            ),
            RdTypeUsage(
                tokenName = "body",
                usage = "row labels and body text",
            ),
            RdTypeUsage(
                tokenName = "bodyStrong",
                usage = "selected row labels",
            ),
            RdTypeUsage(
                tokenName = "title",
                usage = "screen titles in the top bar",
            ),
            RdTypeUsage(
                tokenName = "headline",
                usage = "empty state titles",
            ),
            RdTypeUsage(
                tokenName = "display",
                usage = "artboard hero text in previews",
            ),
            RdTypeUsage(
                tokenName = "mono",
                usage = "code lines",
            ),
            RdTypeUsage(
                tokenName = "monoSmall",
                usage = "gutter line numbers",
            ),
            RdTypeUsage(
                tokenName = "value",
                usage = "numeric and token values",
            ),
        )

    /** Type tokens without a stated usage. */
    public fun undocumentedTokens(): List<String> {
        val documented = all.map { it.tokenName }.toSet()
        return RdTokens.type.map { it.name }.filter { it !in documented }
    }

    /** Whether every usage names a declared token. */
    public fun allDeclared(): Boolean = all.all { it.tokenDeclared() }

    /** Line height sanity: every token between 1.2 and 1.6. */
    public fun lineHeightsSane(): Boolean = RdTokens.type.all { it.lineHeightRatio() in 1.2..1.6 }
}
