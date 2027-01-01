package dev.rotalex.lutter.editor.redesign

/**
 * Export and targets section model.
 *
 * One target at a time: selecting a target row shows its readiness, the
 * one primary action exports it. Settings and the loss report are
 * overflow, because reading them is not the job of this screen; shipping
 * is.
 *
 * One export target.
 */
public data class RdExportTarget(
    val id: String,
    val name: String,
    val language: String,
    val ready: Boolean,
    val lossCount: Int,
) {
    /** Row subtitle: language and loss summary, sentence case. */
    public fun subtitle(): String = language + if (lossCount == 0) " · no losses" else " · " + lossCount + " losses"

    /** Whether exporting needs a confirmation about losses first. */
    public fun needsLossConfirmation(): Boolean = lossCount > 0
}

/** One readiness check line. */
public data class RdReadinessCheck(
    val label: String,
    val passed: Boolean,
    val detail: String,
)

/** Export section model. */
public object RdExport {
    /** Targets in display order, ready ones first. */
    public val targets: List<RdExportTarget> =
        listOf(
            RdExportTarget(
                id = "compose",
                name = "Compose Multiplatform",
                language = "Kotlin",
                ready = true,
                lossCount = 0,
            ),
            RdExportTarget(
                id = "flutter",
                name = "Flutter",
                language = "Dart",
                ready = true,
                lossCount = 2,
            ),
            RdExportTarget(
                id = "react-native",
                name = "React Native",
                language = "TypeScript",
                ready = true,
                lossCount = 5,
            ),
            RdExportTarget(
                id = "web",
                name = "Web",
                language = "TypeScript",
                ready = false,
                lossCount = 11,
            ),
            RdExportTarget(
                id = "swiftui",
                name = "SwiftUI",
                language = "Swift",
                ready = false,
                lossCount = 14,
            ),
            RdExportTarget(
                id = "android-views",
                name = "Android Views",
                language = "XML",
                ready = false,
                lossCount = 19,
            ),
        )

    /** Targets ready to export now. */
    public fun readyTargets(): List<RdExportTarget> = targets.filter { it.ready }

    /** Readiness checks for [target]. */
    public fun readiness(target: RdExportTarget): List<RdReadinessCheck> =
        listOf(
            RdReadinessCheck("All nodes mapped", target.ready, target.name),
            RdReadinessCheck("Tokens resolved", true, "theme applied"),
            RdReadinessCheck(
                "No blocking losses",
                target.lossCount == 0,
                if (target.lossCount == 0) "clean" else target.lossCount.toString() + " to review",
            ),
        )

    /** Whether the primary export action is enabled for [target]. */
    public fun exportEnabled(target: RdExportTarget): Boolean =
        target.ready && readiness(target).all { it.passed || it.label != "All nodes mapped" }
}
