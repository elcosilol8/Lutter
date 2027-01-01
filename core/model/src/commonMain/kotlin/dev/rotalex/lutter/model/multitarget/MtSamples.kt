package dev.rotalex.lutter.model.multitarget

/**
 * Ready made documents used as fixtures by backends, editor and tests.
 * Every sample validates cleanly and exercises a different surface.
 */
public object MtSamples {
    /**
     * Minimal one screen hello document.
     */
    public fun hello(): MtDocument =
        MtBuilders.document(
            id = "hello",
            name = "Hello",
            screens =
                listOf(
                    MtBuilders.screen(
                        id = "home",
                        name = "Home",
                        route = "/",
                        root =
                            MtBuilders.column(
                                id = "root",
                                gap = 16.0,
                                padding = 24.0,
                                children =
                                    listOf(
                                        MtBuilders.text("title", "Hello", fontSize = 28.0, fontWeight = "bold"),
                                        MtBuilders.text("body", "Welcome to the multi-target editor."),
                                        MtBuilders.button("cta", "Get started", onClick = "navigate:/login"),
                                    ),
                            ),
                    ),
                ),
            theme = MtTokens.defaultLight(),
        )

    /**
     * Login form with bound fields and a primary action.
     */
    public fun login(): MtDocument =
        MtBuilders.document(
            id = "login-app",
            name = "Login",
            screens =
                listOf(
                    MtBuilders.screen(
                        id = "login",
                        name = "Login",
                        route = "/login",
                        root =
                            MtBuilders.scaffold(
                                id = "scaffold",
                                children =
                                    listOf(
                                        MtBuilders.topBar("bar", "Sign in", slot = "topBar"),
                                        MtBuilders.column(
                                            id = "form",
                                            gap = 16.0,
                                            padding = 24.0,
                                            slot = "content",
                                            children =
                                                listOf(
                                                    MtBuilders.text(
                                                        "heading",
                                                        "Welcome back",
                                                        fontSize = 24.0,
                                                        fontWeight = "bold",
                                                    ),
                                                    MtBuilders.textField(
                                                        "email",
                                                        label = "Email",
                                                        placeholder = "you@example.com",
                                                        value = MtValue.Binding("form.email"),
                                                        keyboardType = "email",
                                                    ),
                                                    MtBuilders.textField(
                                                        "password",
                                                        label = "Password",
                                                        placeholder = "Your password",
                                                        value = MtValue.Binding("form.password"),
                                                        keyboardType = "password",
                                                    ),
                                                    MtBuilders.row(
                                                        id = "remember-row",
                                                        gap = 8.0,
                                                        alignment = "center",
                                                        children =
                                                            listOf(
                                                                MtBuilders.checkbox(
                                                                    "remember",
                                                                    checked = MtValue.Binding("form.remember"),
                                                                    label = "Remember me",
                                                                    onClick = "toggle:form.remember",
                                                                ),
                                                            ),
                                                    ),
                                                    MtBuilders.button(
                                                        "submit",
                                                        "Sign in",
                                                        onClick = "submit",
                                                        extraProps =
                                                            listOf(
                                                                MtProp(MtProps.FILL_MAX_WIDTH, MtValue.Bool(true)),
                                                            ),
                                                    ),
                                                    MtBuilders.button(
                                                        "forgot",
                                                        "Forgot password",
                                                        onClick = "navigate:/recover",
                                                        variant = "text",
                                                    ),
                                                ),
                                        ),
                                    ),
                            ),
                    ),
                    MtBuilders.screen(
                        id = "recover",
                        name = "Recover",
                        route = "/recover",
                        root =
                            MtBuilders.column(
                                id = "recover-root",
                                gap = 16.0,
                                padding = 24.0,
                                children =
                                    listOf(
                                        MtBuilders.text("recover-title", "Recover account", fontSize = 24.0),
                                        MtBuilders.textField("recover-email", label = "Email", keyboardType = "email"),
                                        MtBuilders.button("recover-send", "Send link", onClick = "submit"),
                                        MtBuilders.button("recover-back", "Back", onClick = "back", variant = "text"),
                                    ),
                            ),
                    ),
                ),
            theme = MtTokens.defaultLight(),
        )

    /**
     * Feed screen with list, cards, chips and a floating action.
     */
    public fun feed(): MtDocument {
        val posts =
            listOf(
                Triple("post-1", "Ana", "Shipping the new editor today."),
                Triple("post-2", "Bruno", "Benchmarks are green across targets."),
                Triple("post-3", "Carla", "Design tokens finally in one place."),
            )
        val cards =
            posts.map { (id, author, body) ->
                MtBuilders.card(
                    id = id,
                    padding = 16.0,
                    cornerRadius = 12.0,
                    elevation = 2.0,
                    children =
                        listOf(
                            MtBuilders.column(
                                id = id + "-body",
                                gap = 8.0,
                                children =
                                    listOf(
                                        MtBuilders.row(
                                            id = id + "-head",
                                            gap = 12.0,
                                            alignment = "center",
                                            children =
                                                listOf(
                                                    MtBuilders.avatar(id + "-avatar", label = author),
                                                    MtBuilders.text(id + "-author", author, fontWeight = "semibold"),
                                                ),
                                        ),
                                        MtBuilders.text(id + "-text", body),
                                        MtBuilders.row(
                                            id = id + "-actions",
                                            gap = 8.0,
                                            children =
                                                listOf(
                                                    MtBuilders.chip(
                                                        id + "-like",
                                                        "Like",
                                                        icon = "favorite",
                                                        onClick = "emit:like",
                                                    ),
                                                    MtBuilders.chip(
                                                        id + "-share",
                                                        "Share",
                                                        icon = "share",
                                                        onClick = "emit:share",
                                                    ),
                                                ),
                                        ),
                                    ),
                            ),
                        ),
                )
            }
        return MtBuilders.document(
            id = "feed-app",
            name = "Feed",
            screens =
                listOf(
                    MtBuilders.screen(
                        id = "feed",
                        name = "Feed",
                        route = "/feed",
                        root =
                            MtBuilders.scaffold(
                                id = "feed-scaffold",
                                children =
                                    listOf(
                                        MtBuilders.topBar("feed-bar", "Feed", slot = "topBar"),
                                        MtBuilders.scroll(
                                            id = "feed-scroll",
                                            slot = "content",
                                            children =
                                                listOf(
                                                    MtBuilders.column(
                                                        id = "feed-column",
                                                        gap = 16.0,
                                                        padding = 16.0,
                                                        children = cards,
                                                    ),
                                                ),
                                        ),
                                        MtBuilders.fab(
                                            "compose",
                                            icon = "add",
                                            label = "New post",
                                            onClick = "navigate:/compose",
                                            contentDescription = "Create a new post",
                                            slot = "fab",
                                        ),
                                        MtBuilders.bottomBar(
                                            id = "feed-bottom",
                                            slot = "bottomBar",
                                            children =
                                                listOf(
                                                    MtBuilders.button(
                                                        "tab-home",
                                                        "Home",
                                                        onClick = "navigate:/feed",
                                                        variant = "text",
                                                    ),
                                                    MtBuilders.button(
                                                        "tab-search",
                                                        "Search",
                                                        onClick = "navigate:/search",
                                                        variant = "text",
                                                    ),
                                                    MtBuilders.button(
                                                        "tab-profile",
                                                        "Profile",
                                                        onClick = "navigate:/profile",
                                                        variant = "text",
                                                    ),
                                                ),
                                        ),
                                    ),
                            ),
                    ),
                ),
            theme = MtTokens.defaultLight(),
        )
    }

    /**
     * Settings screen with toggles, slider and list rows.
     */
    public fun settings(): MtDocument =
        MtBuilders.document(
            id = "settings-app",
            name = "Settings",
            screens =
                listOf(
                    MtBuilders.screen(
                        id = "settings",
                        name = "Settings",
                        route = "/settings",
                        root =
                            MtBuilders.column(
                                id = "settings-root",
                                gap = 8.0,
                                padding = 16.0,
                                children =
                                    listOf(
                                        MtBuilders.text(
                                            "settings-title",
                                            "Settings",
                                            fontSize = 24.0,
                                            fontWeight = "bold",
                                        ),
                                        MtBuilders.list(
                                            id = "settings-list",
                                            children =
                                                listOf(
                                                    MtBuilders.listItem(
                                                        "row-notifications",
                                                        label = "Notifications",
                                                        subtitle = "Push and email",
                                                        icon = "notifications",
                                                        children =
                                                            listOf(
                                                                MtBuilders.switch(
                                                                    "switch-notifications",
                                                                    checked = MtValue.Binding("settings.notifications"),
                                                                    label = "Notifications",
                                                                    onClick = "toggle:settings.notifications",
                                                                    slot = "trailing",
                                                                ),
                                                            ),
                                                    ),
                                                    MtBuilders.divider("divider-1"),
                                                    MtBuilders.listItem(
                                                        "row-dark",
                                                        label = "Dark theme",
                                                        subtitle = "Follow system by default",
                                                        icon = "dark_mode",
                                                        children =
                                                            listOf(
                                                                MtBuilders.switch(
                                                                    "switch-dark",
                                                                    checked = MtValue.Binding("settings.dark"),
                                                                    label = "Dark theme",
                                                                    onClick = "toggle:settings.dark",
                                                                    slot = "trailing",
                                                                ),
                                                            ),
                                                    ),
                                                    MtBuilders.divider("divider-2"),
                                                    MtBuilders.listItem(
                                                        "row-account",
                                                        label = "Account",
                                                        subtitle = "Profile and security",
                                                        icon = "person",
                                                        onClick = "navigate:/account",
                                                    ),
                                                ),
                                        ),
                                        MtBuilders.text("volume-label", "Volume"),
                                        MtBuilders.slider(
                                            "volume",
                                            value = MtValue.Binding("settings.volume"),
                                            min = 0.0,
                                            max = 100.0,
                                            label = "Volume",
                                        ),
                                        MtBuilders.progress(
                                            "storage",
                                            value = MtValue.Number(72.0),
                                            min = 0.0,
                                            max = 100.0,
                                            label = "Storage used",
                                        ),
                                    ),
                            ),
                    ),
                ),
            theme = MtTokens.defaultDark(),
        )

    /**
     * Profile screen built from a reusable component.
     */
    public fun profile(): MtDocument {
        val statComponent =
            MtBuilders.component(
                id = "stat",
                name = "StatBlock",
                root =
                    MtBuilders.column(
                        id = "stat-root",
                        gap = 4.0,
                        alignment = "center",
                        children =
                            listOf(
                                MtBuilders.text(
                                    "stat-value",
                                    "",
                                    fontSize = 20.0,
                                    fontWeight = "bold",
                                    extraProps = listOf(MtProp(MtProps.TEXT, MtValue.Binding("value"))),
                                ),
                                MtBuilders.text(
                                    "stat-label",
                                    "",
                                    fontSize = 12.0,
                                    extraProps = listOf(MtProp(MtProps.TEXT, MtValue.Binding("label"))),
                                ),
                            ),
                    ),
                params =
                    listOf(
                        MtParam("value", "text", required = true),
                        MtParam("label", "text", required = true),
                    ),
            )
        return MtBuilders.document(
            id = "profile-app",
            name = "Profile",
            screens =
                listOf(
                    MtBuilders.screen(
                        id = "profile",
                        name = "Profile",
                        route = "/profile",
                        root =
                            MtBuilders.column(
                                id = "profile-root",
                                gap = 16.0,
                                padding = 24.0,
                                alignment = "center",
                                children =
                                    listOf(
                                        MtBuilders.avatar(
                                            "profile-avatar",
                                            label = "Jessica",
                                            width = 96.0,
                                            height = 96.0,
                                        ),
                                        MtBuilders.text(
                                            "profile-name",
                                            "Jessica",
                                            fontSize = 24.0,
                                            fontWeight = "bold",
                                        ),
                                        MtBuilders.text("profile-bio", "Mobile developer, Kotlin and C."),
                                        MtBuilders.row(
                                            id = "profile-stats",
                                            gap = 24.0,
                                            children =
                                                listOf(
                                                    MtBuilders.instance(
                                                        "stat-posts",
                                                        "StatBlock",
                                                        mapOf(
                                                            "value" to MtValue.Text("128"),
                                                            "label" to MtValue.Text("Posts"),
                                                        ),
                                                    ),
                                                    MtBuilders.instance(
                                                        "stat-followers",
                                                        "StatBlock",
                                                        mapOf(
                                                            "value" to MtValue.Text("4.2k"),
                                                            "label" to MtValue.Text("Followers"),
                                                        ),
                                                    ),
                                                    MtBuilders.instance(
                                                        "stat-following",
                                                        "StatBlock",
                                                        mapOf(
                                                            "value" to MtValue.Text("310"),
                                                            "label" to MtValue.Text("Following"),
                                                        ),
                                                    ),
                                                ),
                                        ),
                                        MtBuilders.button(
                                            "edit-profile",
                                            "Edit profile",
                                            onClick = "navigate:/profile/edit",
                                        ),
                                    ),
                            ),
                    ),
                ),
            theme = MtTokens.defaultLight(),
            components = listOf(statComponent),
        )
    }

    /**
     * Checkout flow with grid, conditional summary and dialog.
     */
    public fun checkout(): MtDocument =
        MtBuilders.document(
            id = "checkout-app",
            name = "Checkout",
            screens =
                listOf(
                    MtBuilders.screen(
                        id = "checkout",
                        name = "Checkout",
                        route = "/checkout",
                        root =
                            MtBuilders.column(
                                id = "checkout-root",
                                gap = 16.0,
                                padding = 16.0,
                                children =
                                    listOf(
                                        MtBuilders.text(
                                            "checkout-title",
                                            "Checkout",
                                            fontSize = 24.0,
                                            fontWeight = "bold",
                                        ),
                                        MtBuilders.grid(
                                            id = "products",
                                            columns = 2.0,
                                            gap = 12.0,
                                            children =
                                                listOf(
                                                    MtBuilders.card(
                                                        "product-1",
                                                        padding = 12.0,
                                                        children =
                                                            listOf(
                                                                MtBuilders.column(
                                                                    "product-1-body",
                                                                    gap = 8.0,
                                                                    children =
                                                                        listOf(
                                                                            MtBuilders.image(
                                                                                "product-1-img",
                                                                                "keyboard.png",
                                                                                contentDescription = "Keyboard",
                                                                            ),
                                                                            MtBuilders.text(
                                                                                "product-1-name",
                                                                                "Keyboard",
                                                                            ),
                                                                            MtBuilders.badge("product-1-badge", "New"),
                                                                        ),
                                                                ),
                                                            ),
                                                    ),
                                                    MtBuilders.card(
                                                        "product-2",
                                                        padding = 12.0,
                                                        children =
                                                            listOf(
                                                                MtBuilders.column(
                                                                    "product-2-body",
                                                                    gap = 8.0,
                                                                    children =
                                                                        listOf(
                                                                            MtBuilders.image(
                                                                                "product-2-img",
                                                                                "mouse.png",
                                                                                contentDescription = "Mouse",
                                                                            ),
                                                                            MtBuilders.text("product-2-name", "Mouse"),
                                                                            MtBuilders.badge("product-2-badge", "-10%"),
                                                                        ),
                                                                ),
                                                            ),
                                                    ),
                                                ),
                                        ),
                                        MtBuilders.conditional(
                                            id = "discount-note",
                                            condition = "cart.discount > 0",
                                            children =
                                                listOf(
                                                    MtBuilders.text("discount-text", "Discount applied", slot = "then"),
                                                    MtBuilders.text("discount-empty", "No discount", slot = "else"),
                                                ),
                                        ),
                                        MtBuilders.repeat(
                                            id = "cart-lines",
                                            items = "cart.items",
                                            children =
                                                listOf(
                                                    MtBuilders.listItem(
                                                        "cart-line",
                                                        label = "Item",
                                                        extraProps =
                                                            listOf(
                                                                MtProp(MtProps.LABEL, MtValue.Binding("item.name")),
                                                            ),
                                                        slot = "item",
                                                    ),
                                                ),
                                        ),
                                        MtBuilders.button("pay", "Pay now", onClick = "submit"),
                                        MtBuilders.dialog(
                                            id = "confirm-dialog",
                                            label = "Confirm payment",
                                            text = "Charge the saved card?",
                                            children =
                                                listOf(
                                                    MtBuilders.button(
                                                        "confirm-yes",
                                                        "Confirm",
                                                        onClick = "submit",
                                                        slot = "actions",
                                                    ),
                                                    MtBuilders.button(
                                                        "confirm-no",
                                                        "Cancel",
                                                        onClick = "close:confirm-dialog",
                                                        variant = "text",
                                                        slot = "actions",
                                                    ),
                                                ),
                                        ),
                                    ),
                            ),
                    ),
                ),
            theme = MtTokens.defaultLight(),
            resources =
                listOf(
                    MtResource(MtId("res-keyboard"), "image", "keyboard.png", "assets/keyboard.png"),
                    MtResource(MtId("res-mouse"), "image", "mouse.png", "assets/mouse.png"),
                ),
        )

    /**
     * Every sample document, keyed by a stable name.
     */
    public fun all(): Map<String, MtDocument> =
        mapOf(
            "hello" to hello(),
            "login" to login(),
            "feed" to feed(),
            "settings" to settings(),
            "profile" to profile(),
            "checkout" to checkout(),
        )
}
