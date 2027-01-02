package dev.rotalex.lutter.model.multitarget

/**
 * Screen templates editors offer as starting points.
 */
public object MtTemplates {
    /**
     * Names of available templates.
     */
    public val names: List<String> =
        listOf(
            "blank",
            "list-detail",
            "form",
            "dashboard",
            "onboarding",
            "empty-state",
        )

    /**
     * Builds a template document by name, or null when unknown.
     */
    public fun create(name: String): MtDocument? =
        when (name) {
            "blank" -> blank()
            "list-detail" -> listDetail()
            "form" -> form()
            "dashboard" -> dashboard()
            "onboarding" -> onboarding()
            "empty-state" -> emptyState()
            else -> null
        }

    /**
     * Blank single screen document.
     */
    public fun blank(): MtDocument =
        MtBuilders.document(
            id = "blank",
            name = "Blank",
            screens =
                listOf(
                    MtBuilders.screen(
                        "home",
                        "Home",
                        "/",
                        MtBuilders.column("root", padding = 16.0),
                    ),
                ),
            theme = MtTokens.defaultLight(),
        )

    /**
     * List plus detail navigation pair.
     */
    public fun listDetail(): MtDocument =
        MtBuilders.document(
            id = "list-detail",
            name = "List Detail",
            screens =
                listOf(
                    MtBuilders.screen(
                        "list",
                        "Items",
                        "/items",
                        MtBuilders.scaffold(
                            "list-scaffold",
                            children =
                                listOf(
                                    MtBuilders.topBar("list-bar", "Items", slot = "topBar"),
                                    MtBuilders.list(
                                        "items",
                                        slot = "content",
                                        children =
                                            listOf(
                                                MtBuilders.listItem(
                                                    "item-1",
                                                    label = "First item",
                                                    subtitle = "Tap for details",
                                                    onClick = "navigate:/items/detail",
                                                ),
                                                MtBuilders.divider("items-divider"),
                                                MtBuilders.listItem(
                                                    "item-2",
                                                    label = "Second item",
                                                    subtitle = "Tap for details",
                                                    onClick = "navigate:/items/detail",
                                                ),
                                            ),
                                    ),
                                    MtBuilders.fab(
                                        "add-item",
                                        icon = "add",
                                        contentDescription = "Add item",
                                        onClick = "emit:addItem",
                                        slot = "fab",
                                    ),
                                ),
                        ),
                    ),
                    MtBuilders.screen(
                        "detail",
                        "Detail",
                        "/items/detail",
                        MtBuilders.column(
                            "detail-root",
                            gap = 16.0,
                            padding = 24.0,
                            children =
                                listOf(
                                    MtBuilders.text(
                                        "detail-title",
                                        "Item detail",
                                        fontSize = 24.0,
                                        fontWeight = "bold",
                                    ),
                                    MtBuilders.text("detail-body", "Details of the selected item."),
                                    MtBuilders.button("detail-back", "Back", onClick = "back", variant = "text"),
                                ),
                        ),
                    ),
                ),
            theme = MtTokens.defaultLight(),
        )

    /**
     * Data entry form with validation friendly bindings.
     */
    public fun form(): MtDocument =
        MtBuilders.document(
            id = "form",
            name = "Form",
            screens =
                listOf(
                    MtBuilders.screen(
                        "form",
                        "Form",
                        "/form",
                        MtBuilders.column(
                            "form-root",
                            gap = 16.0,
                            padding = 24.0,
                            children =
                                listOf(
                                    MtBuilders.text("form-title", "New entry", fontSize = 24.0, fontWeight = "bold"),
                                    MtBuilders.textField(
                                        "field-name",
                                        label = "Name",
                                        value = MtValue.Binding("form.name"),
                                    ),
                                    MtBuilders.textField(
                                        "field-email",
                                        label = "Email",
                                        keyboardType = "email",
                                        value = MtValue.Binding("form.email"),
                                    ),
                                    MtBuilders.textField(
                                        "field-notes",
                                        label = "Notes",
                                        placeholder = "Optional details",
                                        value = MtValue.Binding("form.notes"),
                                    ),
                                    MtBuilders.row(
                                        "form-flags",
                                        gap = 8.0,
                                        alignment = "center",
                                        children =
                                            listOf(
                                                MtBuilders.switch(
                                                    "field-active",
                                                    checked = MtValue.Binding("form.active"),
                                                    label = "Active",
                                                    onClick = "toggle:form.active",
                                                ),
                                            ),
                                    ),
                                    MtBuilders.button("form-save", "Save", onClick = "submit"),
                                    MtBuilders.button("form-cancel", "Cancel", onClick = "back", variant = "text"),
                                ),
                        ),
                    ),
                ),
            theme = MtTokens.defaultLight(),
        )

    /**
     * Dashboard with stat cards and progress.
     */
    public fun dashboard(): MtDocument {
        fun stat(
            id: String,
            label: String,
            value: String,
        ): MtNode =
            MtBuilders.card(
                id,
                padding = 16.0,
                cornerRadius = 12.0,
                children =
                    listOf(
                        MtBuilders.column(
                            id + "-body",
                            gap = 4.0,
                            children =
                                listOf(
                                    MtBuilders.text(id + "-value", value, fontSize = 28.0, fontWeight = "bold"),
                                    MtBuilders.text(id + "-label", label, fontSize = 12.0),
                                ),
                        ),
                    ),
            )
        return MtBuilders.document(
            id = "dashboard",
            name = "Dashboard",
            screens =
                listOf(
                    MtBuilders.screen(
                        "dashboard",
                        "Dashboard",
                        "/dashboard",
                        MtBuilders.column(
                            "dashboard-root",
                            gap = 16.0,
                            padding = 16.0,
                            children =
                                listOf(
                                    MtBuilders.text(
                                        "dashboard-title",
                                        "Dashboard",
                                        fontSize = 24.0,
                                        fontWeight = "bold",
                                    ),
                                    MtBuilders.grid(
                                        "stats",
                                        columns = 2.0,
                                        gap = 12.0,
                                        children =
                                            listOf(
                                                stat("stat-users", "Users", "1,240"),
                                                stat("stat-sales", "Sales", "318"),
                                                stat("stat-errors", "Errors", "3"),
                                                stat("stat-uptime", "Uptime", "99.9%"),
                                            ),
                                    ),
                                    MtBuilders.text("goal-label", "Monthly goal"),
                                    MtBuilders.progress(
                                        "goal",
                                        value = MtValue.Number(68.0),
                                        min = 0.0,
                                        max = 100.0,
                                        label = "Monthly goal",
                                    ),
                                ),
                        ),
                    ),
                ),
            theme = MtTokens.defaultLight(),
        )
    }

    /**
     * Three step onboarding flow.
     */
    public fun onboarding(): MtDocument {
        fun step(
            id: String,
            title: String,
            body: String,
            next: String,
        ): MtScreen =
            MtBuilders.screen(
                id,
                title,
                "/onboarding/" + id,
                MtBuilders.column(
                    id + "-root",
                    gap = 16.0,
                    padding = 24.0,
                    alignment = "center",
                    children =
                        listOf(
                            MtBuilders.icon(id + "-icon", "star", contentDescription = title),
                            MtBuilders.text(id + "-title", title, fontSize = 24.0, fontWeight = "bold"),
                            MtBuilders.text(id + "-body", body, alignment = "center"),
                            MtBuilders.button(id + "-next", "Continue", onClick = "navigate:" + next),
                        ),
                ),
            )
        return MtBuilders.document(
            id = "onboarding",
            name = "Onboarding",
            screens =
                listOf(
                    step("welcome", "Welcome", "Design once, generate everywhere.", "/onboarding/design"),
                    step("design", "Design", "Neutral IR for every target.", "/onboarding/ship"),
                    step("ship", "Ship", "Compose, Flutter, React and more.", "/"),
                ),
            theme = MtTokens.defaultLight(),
        )
    }

    /**
     * Empty state with a call to action.
     */
    public fun emptyState(): MtDocument =
        MtBuilders.document(
            id = "empty-state",
            name = "Empty State",
            screens =
                listOf(
                    MtBuilders.screen(
                        "empty",
                        "Empty",
                        "/empty",
                        MtBuilders.column(
                            "empty-root",
                            gap = 16.0,
                            padding = 24.0,
                            alignment = "center",
                            children =
                                listOf(
                                    MtBuilders.icon("empty-icon", "inbox", contentDescription = "Empty"),
                                    MtBuilders.text(
                                        "empty-title",
                                        "Nothing here yet",
                                        fontSize = 20.0,
                                        fontWeight = "bold",
                                    ),
                                    MtBuilders.text("empty-body", "Create your first item to get started."),
                                    MtBuilders.button("empty-cta", "Create item", onClick = "emit:create"),
                                ),
                        ),
                    ),
                ),
            theme = MtTokens.defaultLight(),
        )
}
