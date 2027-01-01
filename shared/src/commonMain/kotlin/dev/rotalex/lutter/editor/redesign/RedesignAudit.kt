package dev.rotalex.lutter.editor.redesign

/**
 * Cross-screen audit of the redesign against its own rules.
 *
 * The Hallmark sweep, translated: tokens only, one primary per surface,
 * contrast commitments, one labelled-button component, touch targets.
 * The audit runs on specs, so it catches drift before pixels do.
 *
 * One audit finding.
 */
public data class RdAuditFinding(
    val rule: String,
    val subject: String,
    val detail: String,
)

/** The audit. */
public object RdRedesignAudit {
    /** Runs every rule and returns all findings; empty means clean. */
    public fun run(): List<RdAuditFinding> {
        val findings = mutableListOf<RdAuditFinding>()
        for (violation in RdActionPolicy.auditAllScreens()) {
            findings += RdAuditFinding("action-policy", violation.surfaceId, violation.detail)
        }
        for (component in RdComponents.withUndeclaredTokens()) {
            findings +=
                RdAuditFinding(
                    "tokens-only",
                    component.id,
                    component.surfaceToken + "/" + component.contentToken,
                )
        }
        val labelled = RdComponents.labelledButtons()
        if (labelled.size != 1) {
            findings +=
                RdAuditFinding(
                    "one-labelled-button",
                    "components",
                    labelled.joinToString(", ") { it.id },
                )
        }
        for (mode in RdThemeMode.entries) {
            for (pair in RdContrastCommitments.failures(mode)) {
                findings +=
                    RdAuditFinding(
                        "contrast",
                        pair.foreground + " on " + pair.background,
                        mode.name + " ratio " + (pair.ratio(mode) ?: 0.0),
                    )
            }
        }
        for (name in RdTokens.duplicateNames()) {
            findings += RdAuditFinding("token-names", name, "duplicate token name")
        }
        for (component in RdAccessibility.touchTargetViolations()) {
            findings += RdAuditFinding("touch-target", component.id, "below 44dp on mobile")
        }
        for (screen in RdScreens.all) {
            if (screen.oneIdea.isBlank()) {
                findings += RdAuditFinding("one-idea", screen.id, "missing one-idea statement")
            }
            if (RdActionPolicy.looksDestructive(screen.primaryAction.label)) {
                findings +=
                    RdAuditFinding(
                        "destructive-primary",
                        screen.id,
                        screen.primaryAction.label,
                    )
            }
        }
        return findings
    }

    /** Whether the redesign passes its own audit. */
    public fun passes(): Boolean = run().isEmpty()

    /** Human-readable audit report, one finding per line. */
    public fun report(): String {
        val findings = run()
        if (findings.isEmpty()) return "redesign audit: clean"
        return findings.joinToString("\n") {
            it.rule + " [" + it.subject + "] " + it.detail
        }
    }
}
