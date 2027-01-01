package dev.rotalex.lutter.editor.redesign

/**
 * Sheets, menus, dialogs and the command palette.
 *
 * Transient surfaces obey the same criterion as screens: at most one
 * primary action, everything else a plain row or a quiet cancel. A
 * confirmation dialog's primary is the destructive verb itself, in the
 * danger token, never a vague OK.
 *
 * One transient surface.
 */
public data class RdTransientSurface(
    val id: String,
    val name: String,
    val kind: String,
    val primaryLabel: String,
    val secondaryLabels: List<String>,
) {
    /** Whether this surface has a primary action. */
    public fun hasPrimary(): Boolean = primaryLabel.isNotBlank()

    /** Whether the primary is destructive and takes the danger token. */
    public fun primaryIsDestructive(): Boolean = RdActionPolicy.looksDestructive(primaryLabel)

    /** Content token for the primary label. */
    public fun primaryToken(): String = if (primaryIsDestructive()) "danger" else "textOnAccent"
}

/** The transient surface catalogue. */
public object RdTransientSurfaces {
    /** All transient surfaces. */
    public val all: List<RdTransientSurface> =
        listOf(
            RdTransientSurface(
                id = "inspector-sheet",
                name = "Inspector sheet",
                kind = "sheet",
                primaryLabel = "Apply to selection",
                secondaryLabels =
                    listOf(
                        "Duplicate selection",
                        "Delete selection",
                    ),
            ),
            RdTransientSurface(
                id = "overflow-menu",
                name = "Overflow menu",
                kind = "menu",
                primaryLabel = "",
                secondaryLabels =
                    listOf(
                        "Close",
                    ),
            ),
            RdTransientSurface(
                id = "confirm-delete",
                name = "Confirm delete",
                kind = "dialog",
                primaryLabel = "Delete",
                secondaryLabels =
                    listOf(
                        "Cancel",
                    ),
            ),
            RdTransientSurface(
                id = "confirm-restore",
                name = "Confirm restore",
                kind = "dialog",
                primaryLabel = "Restore version",
                secondaryLabels =
                    listOf(
                        "Cancel",
                    ),
            ),
            RdTransientSurface(
                id = "export-loss-confirm",
                name = "Export with losses",
                kind = "dialog",
                primaryLabel = "Export anyway",
                secondaryLabels =
                    listOf(
                        "View loss report",
                        "Cancel",
                    ),
            ),
            RdTransientSurface(
                id = "rename-dialog",
                name = "Rename",
                kind = "dialog",
                primaryLabel = "Rename",
                secondaryLabels =
                    listOf(
                        "Cancel",
                    ),
            ),
            RdTransientSurface(
                id = "new-page-dialog",
                name = "New page",
                kind = "dialog",
                primaryLabel = "Create page",
                secondaryLabels =
                    listOf(
                        "Cancel",
                    ),
            ),
            RdTransientSurface(
                id = "command-palette",
                name = "Command palette",
                kind = "palette",
                primaryLabel = "",
                secondaryLabels =
                    listOf(
                        "Close",
                    ),
            ),
            RdTransientSurface(
                id = "device-menu",
                name = "Device preset menu",
                kind = "menu",
                primaryLabel = "",
                secondaryLabels =
                    listOf(
                        "Close",
                    ),
            ),
            RdTransientSurface(
                id = "target-menu",
                name = "Target menu",
                kind = "menu",
                primaryLabel = "",
                secondaryLabels =
                    listOf(
                        "Close",
                    ),
            ),
        )

    /** Surface by id, or null. */
    public fun byId(id: String): RdTransientSurface? = all.firstOrNull { it.id == id }

    /** Surfaces of one kind. */
    public fun kind(name: String): List<RdTransientSurface> = all.filter { it.kind == name }

    /** Dialogs whose primary label is a vague confirmation. */
    public fun vagueDialogs(): List<RdTransientSurface> =
        all.filter {
            it.kind == "dialog" &&
                it.primaryLabel.lowercase() in setOf("ok", "yes", "confirm", "done")
        }
}
