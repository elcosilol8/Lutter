package dev.rotalex.lutter.editor.redesign

/**
 * Status line: one quiet line at the bottom of the panel.
 *
 * Feedback lands here instead of in toasts stacked over the canvas or
 * dialogs that steal focus. One message at a time, sentence case, tone
 * carried by a token, never by an emoji or a coloured dot alone.
 *
 * One status message.
 */
public data class RdStatusMessage(
    val id: String,
    val text: String,
    val toneToken: String,
) {
    /** Whether the tone token is declared. */
    public fun toneDeclared(): Boolean = RdTokens.hasColor(toneToken)
}

/** The status message catalogue. */
public object RdStatusLine {
    /** How long a transient message stays, in milliseconds. */
    public const val TRANSIENT_MILLIS: Int = 4000

    /** All messages. */
    public val messages: List<RdStatusMessage> =
        listOf(
            RdStatusMessage(
                id = "saved",
                text = "Saved",
                toneToken = "success",
            ),
            RdStatusMessage(
                id = "saving",
                text = "Saving",
                toneToken = "info",
            ),
            RdStatusMessage(
                id = "offline",
                text = "Offline, changes kept on device",
                toneToken = "warning",
            ),
            RdStatusMessage(
                id = "export-ready",
                text = "Ready to export",
                toneToken = "success",
            ),
            RdStatusMessage(
                id = "export-losses",
                text = "Losses to review before export",
                toneToken = "warning",
            ),
            RdStatusMessage(
                id = "code-copied",
                text = "Code copied",
                toneToken = "success",
            ),
            RdStatusMessage(
                id = "theme-applied",
                text = "Theme applied",
                toneToken = "success",
            ),
            RdStatusMessage(
                id = "version-restored",
                text = "Version restored",
                toneToken = "success",
            ),
            RdStatusMessage(
                id = "node-locked",
                text = "Node is locked",
                toneToken = "warning",
            ),
            RdStatusMessage(
                id = "field-error",
                text = "Value outside the allowed range",
                toneToken = "danger",
            ),
            RdStatusMessage(
                id = "search-empty",
                text = "No rows match the search",
                toneToken = "info",
            ),
            RdStatusMessage(
                id = "selection-none",
                text = "Nothing selected",
                toneToken = "info",
            ),
        )

    /** Message by id, or null. */
    public fun byId(id: String): RdStatusMessage? = messages.firstOrNull { it.id == id }

    /** Messages naming an undeclared tone token. */
    public fun undeclared(): List<RdStatusMessage> = messages.filterNot { it.toneDeclared() }
}
