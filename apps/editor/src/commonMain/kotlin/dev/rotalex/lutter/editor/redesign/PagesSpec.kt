package dev.rotalex.lutter.editor.redesign

/**
 * Pages section model.
 *
 * Lane note: pages and code are in-course lanes 15/16. This file is the
 * redesign's visual model only; it does not modify those surfaces, their
 * state, or their navigation. Integration reads this spec, it is not
 * wired into the in-course work.
 *
 * Rows, not buttons: tapping a page row opens it, the one primary action
 * creates a page, duplicate/rename/delete sit in overflow.
 *
 * One page in the project.
 */
public data class RdPageSpec(
    val id: String,
    val name: String,
    val route: String,
    val isStart: Boolean,
    val nodeCount: Int,
) {
    /** Secondary line for the row: route and size, sentence case. */
    public fun subtitle(): String = route + " · " + nodeCount + " nodes"
}

/** A named flow grouping pages in sequence. */
public data class RdFlowSpec(
    val name: String,
    val pageIds: List<String>,
) {
    /** Whether every referenced page exists in [pages]. */
    public fun resolves(pages: List<RdPageSpec>): Boolean = pageIds.all { id -> pages.any { it.id == id } }
}

/** Pages model and ordering rules. */
public object RdPages {
    /** Sample pages used by the rendered assets and tests. */
    public val sample: List<RdPageSpec> =
        listOf(
            RdPageSpec(
                id = "home",
                name = "Home",
                route = "/home",
                isStart = true,
                nodeCount = 42,
            ),
            RdPageSpec(
                id = "detail",
                name = "Detail",
                route = "/detail/:id",
                isStart = false,
                nodeCount = 28,
            ),
            RdPageSpec(
                id = "settings",
                name = "Settings",
                route = "/settings",
                isStart = false,
                nodeCount = 19,
            ),
            RdPageSpec(
                id = "checkout",
                name = "Checkout",
                route = "/checkout",
                isStart = false,
                nodeCount = 24,
            ),
            RdPageSpec(
                id = "profile",
                name = "Profile",
                route = "/profile",
                isStart = false,
                nodeCount = 16,
            ),
            RdPageSpec(
                id = "search",
                name = "Search",
                route = "/search",
                isStart = false,
                nodeCount = 12,
            ),
        )

    /** Sample flows. */
    public val sampleFlows: List<RdFlowSpec> =
        listOf(
            RdFlowSpec("Onboarding", listOf("home", "profile")),
            RdFlowSpec("Purchase", listOf("detail", "checkout")),
        )

    /** Start page first, then alphabetical; the start page never moves. */
    public fun ordered(pages: List<RdPageSpec>): List<RdPageSpec> =
        pages.sortedWith(compareByDescending<RdPageSpec> { it.isStart }.thenBy { it.name })

    /** Exactly one start page is a project invariant. */
    public fun startPageViolations(pages: List<RdPageSpec>): List<String> {
        val starts = pages.count { it.isStart }
        return if (starts == 1) {
            emptyList()
        } else {
            listOf("expected exactly one start page, found " + starts)
        }
    }

    /** Duplicate routes, which would collide at export. */
    public fun duplicateRoutes(pages: List<RdPageSpec>): List<String> =
        pages
            .groupingBy { it.route }
            .eachCount()
            .filterValues { it > 1 }
            .keys
            .sorted()
}
