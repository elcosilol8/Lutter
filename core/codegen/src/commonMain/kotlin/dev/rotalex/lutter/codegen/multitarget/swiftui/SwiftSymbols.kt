package dev.rotalex.lutter.codegen.multitarget.swiftui

/**
 * Mapping from IR icon names to SF Symbol names. Unknown names fall back
 * to a question mark symbol and are reported as diagnostics; symbols that
 * already look like SF names (dotted lowercase) pass through unchanged.
 */
public object SwiftSymbols {
    /** SF Symbol name per IR icon name. */
    public val symbols: Map<String, String> =
        linkedMapOf(
            "plus" to "plus",
            "minus" to "minus",
            "check" to "checkmark",
            "close" to "xmark",
            "x" to "xmark",
            "chevron-down" to "chevron.down",
            "chevron-up" to "chevron.up",
            "chevron-left" to "chevron.left",
            "chevron-right" to "chevron.right",
            "arrow-left" to "arrow.left",
            "arrow-right" to "arrow.right",
            "arrow-up" to "arrow.up",
            "arrow-down" to "arrow.down",
            "home" to "house",
            "search" to "magnifyingglass",
            "settings" to "gearshape",
            "user" to "person",
            "users" to "person.2",
            "heart" to "heart",
            "star" to "star",
            "bell" to "bell",
            "calendar" to "calendar",
            "clock" to "clock",
            "mail" to "envelope",
            "phone" to "phone",
            "map-pin" to "mappin.and.ellipse",
            "trash" to "trash",
            "edit" to "pencil",
            "share" to "square.and.arrow.up",
            "download" to "arrow.down.circle",
            "upload" to "arrow.up.circle",
            "play" to "play.fill",
            "pause" to "pause.fill",
            "menu" to "line.3.horizontal",
            "filter" to "line.3.horizontal.decrease.circle",
            "info" to "info.circle",
            "warning" to "exclamationmark.triangle",
            "eye" to "eye",
            "eye-off" to "eye.slash",
            "lock" to "lock",
            "unlock" to "lock.open",
            "camera" to "camera",
            "image" to "photo",
            "folder" to "folder",
            "file" to "doc",
            "link" to "link",
            "bookmark" to "bookmark",
            "tag" to "tag",
            "cart" to "cart",
            "credit-card" to "creditcard",
            "wifi" to "wifi",
            "more-vertical" to "ellipsis",
            "more-horizontal" to "ellipsis",
            "refresh" to "arrow.clockwise",
            "send" to "paperplane",
            "message" to "message",
            "globe" to "globe",
            "sun" to "sun.max",
            "moon" to "moon",
            "music" to "music.note",
            "video" to "video",
            "mic" to "mic",
            "location" to "location",
            "grid" to "square.grid.2x2",
            "list" to "list.bullet",
            "sort" to "arrow.up.arrow.down",
            "external" to "arrow.up.right.square",
            "copy" to "doc.on.doc",
            "save" to "square.and.arrow.down",
            "print" to "printer",
            "help" to "questionmark.circle",
            "logout" to "rectangle.portrait.and.arrow.right",
            "login" to "rectangle.portrait.and.arrow.right",
            "thumbs-up" to "hand.thumbsup",
            "flag" to "flag",
            "shield" to "shield",
            "zap" to "bolt",
            "gift" to "gift",
            "wallet" to "wallet.pass",
            "chart" to "chart.bar",
            "sliders" to "slider.horizontal.3",
            "add" to "plus",
            "remove" to "minus",
            "done" to "checkmark",
            "cancel" to "xmark",
            "back" to "chevron.left",
            "forward" to "chevron.right",
            "delete" to "trash",
            "person" to "person",
            "account" to "person.crop.circle",
            "favorite" to "heart",
            "notifications" to "bell",
            "email" to "envelope",
            "call" to "phone",
            "place" to "mappin",
            "photo" to "photo",
            "more" to "ellipsis",
            "options" to "ellipsis",
            "shopping-cart" to "cart",
            "payment" to "creditcard",
            "dark-mode" to "moon",
            "light-mode" to "sun.max",
            "chat" to "message",
            "language" to "globe",
            "security" to "shield",
            "bolt" to "bolt",
            "analytics" to "chart.bar",
            "tune" to "slider.horizontal.3",
            "visibility" to "eye",
            "visibility-off" to "eye.slash",
            "schedule" to "clock",
            "event" to "calendar",
            "attach" to "paperclip",
            "inbox" to "tray",
            "archive" to "archivebox",
            "cloud" to "cloud",
            "database" to "cylinder",
            "code" to "chevron.left.forwardslash.chevron.right",
            "terminal" to "terminal",
            "battery" to "battery.100",
            "bluetooth" to "antenna.radiowaves.left.and.right",
            "compass" to "safari",
            "map" to "map",
            "ticket" to "ticket",
            "bag" to "bag",
            "shirt" to "tshirt",
            "food" to "fork.knife",
            "car" to "car",
            "bus" to "bus",
            "train" to "tram",
            "plane" to "airplane",
            "bike" to "bicycle",
            "walk" to "figure.walk",
            "run" to "figure.run",
            "health" to "heart.text.square",
            "book" to "book",
            "school" to "graduationcap",
            "work" to "briefcase",
            "money" to "dollarsign.circle",
            "bank" to "building.columns",
            "store" to "storefront",
            "game" to "gamecontroller",
            "movie" to "film",
            "tv" to "tv",
            "radio" to "radio",
            "podcast" to "mic",
            "news" to "newspaper",
        )

    /** Fallback symbol for unknown icon names. */
    public const val FALLBACK: String = "questionmark.circle"

    /** Normalises an icon reference to kebab-case for lookup. */
    public fun normalise(name: String): String {
        var result = name.trim()
        result = result.removePrefix("icon-").removePrefix("ic-").removeSuffix("-icon")
        val out = StringBuilder()
        result.forEachIndexed { index, ch ->
            when {
                ch.isUpperCase() -> {
                    if (index > 0 && out.isNotEmpty() && out.last() != '-') out.append('-')
                    out.append(ch.lowercaseChar())
                }

                ch == '_' || ch == ' ' -> {
                    out.append('-')
                }

                else -> {
                    out.append(ch.lowercaseChar())
                }
            }
        }
        return out.toString()
    }

    /** True when a name already looks like an SF Symbol name. */
    public fun looksLikeSymbol(name: String): Boolean {
        if (!name.contains('.')) return false
        return name.all { it.isLowerCase() || it.isDigit() || it == '.' }
    }

    /** SF Symbol name for an icon reference, or null when unknown. */
    public fun resolve(name: String): String? {
        val trimmed = name.trim()
        if (looksLikeSymbol(trimmed)) return trimmed
        val normalised = normalise(trimmed)
        symbols[normalised]?.let { return it }
        val compact = normalised.replace("-", "")
        return symbols.entries.firstOrNull { it.key.replace("-", "") == compact }?.value
    }

    /** True when the icon reference resolves. */
    public fun has(name: String): Boolean = resolve(name) != null

    /** Symbol name with fallback applied. */
    public fun symbolOrFallback(name: String): String = resolve(name) ?: FALLBACK

    /** Every IR icon name with a known symbol. */
    public fun names(): List<String> = symbols.keys.toList()
}
