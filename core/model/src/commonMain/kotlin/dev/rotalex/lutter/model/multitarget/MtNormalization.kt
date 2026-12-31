package dev.rotalex.lutter.model.multitarget

/**
 * Options controlling document normalization.
 */
public data class MtNormalizationOptions(
    val sortProps: Boolean = true,
    val dropDefaultProps: Boolean = false,
    val fillDefaultProps: Boolean = false,
    val trimText: Boolean = true,
    val canonicalKindCase: Boolean = true,
    val clampNumbers: Boolean = true,
    val roundNumbers: Int = -1,
    val dedupeProps: Boolean = true,
    val dropNullProps: Boolean = true,
)

/**
 * Canonicalization producing stable documents for diffing and storage.
 */
public object MtNormalization {
    /**
     * Normalizes one node recursively.
     */
    public fun normalizeNode(
        node: MtNode,
        options: MtNormalizationOptions = MtNormalizationOptions(),
    ): MtNode {
        var props = node.props
        if (options.dedupeProps) {
            val byName = LinkedHashMap<String, MtProp>()
            for (prop in props) byName[prop.name] = prop
            props = byName.values.toList()
        }
        if (options.dropNullProps) props = props.filter { it.value != MtValue.Null }
        props = props.map { prop -> MtProp(prop.name, normalizeValue(prop, options)) }
        if (options.fillDefaultProps) {
            val present = props.map { it.name }.toSet()
            val relevant = MtPropCatalog.relevantFor(node.kind)
            val filled =
                relevant
                    .filter { it.name !in present && it.defaultValue != null }
                    .map { MtProp(it.name, it.defaultValue!!) }
            props = props + filled
        }
        if (options.dropDefaultProps) {
            props =
                props.filter { prop ->
                    val default = MtPropCatalog.defaultOf(prop.name)
                    default == null || prop.value != default
                }
        }
        if (options.sortProps) props = props.sortedBy { it.name }
        val kind =
            if (options.canonicalKindCase) {
                MtNodeKinds.canonical(node.kind) ?: node.kind.trim()
            } else {
                node.kind
            }
        return node.copy(
            kind = kind,
            props = props,
            children = node.children.map { normalizeNode(it, options) },
            slot = node.slot?.trim()?.ifEmpty { null },
        )
    }

    private fun normalizeValue(
        prop: MtProp,
        options: MtNormalizationOptions,
    ): MtValue {
        var value = prop.value
        val spec = MtPropCatalog.spec(prop.name)
        if (options.trimText && value is MtValue.Text && prop.name != MtProps.TEXT) {
            value = MtValue.Text(value.value.trim())
        }
        if (value is MtValue.Text && spec?.valueType == "color") {
            MtColors.parse(value.value)?.let { value = MtValue.Color(it) }
        }
        if (value is MtValue.Number) {
            var number = value.value
            if (number == 0.0) number = 0.0
            if (options.roundNumbers >= 0) {
                number = MtNumbers.parse(MtNumbers.formatFixed(number, options.roundNumbers)) ?: number
            }
            value = MtValue.Number(number)
            if (options.clampNumbers && spec != null) value = spec.clamped(value)
        }
        if (value is MtValue.ListValue) {
            value = MtValue.ListValue(value.items.map { normalizeValue(MtProp(prop.name, it), options) })
        }
        if (value is MtValue.MapValue) {
            value =
                MtValue.MapValue(
                    value.entries.entries
                        .sortedBy { it.key }
                        .associate { it.key to normalizeValue(MtProp(prop.name, it.value), options) },
                )
        }
        return value
    }

    /**
     * Normalizes a whole document, including theme token order.
     */
    public fun normalizeDocument(
        document: MtDocument,
        options: MtNormalizationOptions = MtNormalizationOptions(),
    ): MtDocument =
        document.copy(
            name = document.name.trim(),
            screens =
                document.screens.map { screen ->
                    screen.copy(
                        name = screen.name.trim(),
                        route = normalizeRoute(screen.route),
                        root = normalizeNode(screen.root, options),
                    )
                },
            theme =
                document.theme.copy(
                    tokens =
                        document.theme.tokens.entries
                            .sortedBy { it.key }
                            .associate { it.key to it.value },
                ),
            components =
                document.components.map { component ->
                    component.copy(root = normalizeNode(component.root, options))
                },
        )

    /**
     * Normalizes a route: leading slash, no trailing slash except root.
     */
    public fun normalizeRoute(route: String): String {
        val trimmed = route.trim()
        if (trimmed.isEmpty()) return ""
        var result = if (trimmed.startsWith("/")) trimmed else "/" + trimmed
        while (result.length > 1 && result.endsWith("/")) result = result.dropLast(1)
        result = result.replace(Regex("/{2,}"), "/")
        return result
    }

    /**
     * True when two documents are equal after normalization.
     */
    public fun equivalent(
        a: MtDocument,
        b: MtDocument,
    ): Boolean = normalizeDocument(a) == normalizeDocument(b)

    /**
     * True when two nodes are equal after normalization.
     */
    public fun equivalentNodes(
        a: MtNode,
        b: MtNode,
    ): Boolean = normalizeNode(a) == normalizeNode(b)
}

/**
 * Structural hashing for change detection and caching.
 */
public object MtHashing {
    private const val OFFSET: Long = -3750763034362895579L
    private const val PRIME: Long = 1099511628211L

    /**
     * FNV-1a hash of a string.
     */
    public fun hashString(text: String): Long {
        var hash = OFFSET
        for (ch in text) {
            hash = hash xor ch.code.toLong()
            hash *= PRIME
            hash = hash xor (ch.code.toLong() shr 8)
            hash *= PRIME
        }
        return hash
    }

    /**
     * Hex fingerprint of a string.
     */
    public fun fingerprint(text: String): String = toHex(hashString(text))

    /**
     * Sixteen digit lowercase hex form of a hash.
     */
    public fun toHex(hash: Long): String {
        val digits = "0123456789abcdef"
        val builder = StringBuilder()
        var shift = 60
        while (shift >= 0) {
            builder.append(digits[((hash shr shift) and 0xF).toInt()])
            shift -= 4
        }
        return builder.toString()
    }

    /**
     * Structural hash of a value.
     */
    public fun hashValue(value: MtValue): Long =
        when (value) {
            is MtValue.Text -> {
                hashString("text:" + value.value)
            }

            is MtValue.Number -> {
                hashString("number:" + MtNumbers.format(value.value))
            }

            is MtValue.Bool -> {
                hashString("bool:" + value.value)
            }

            is MtValue.Color -> {
                hashString("color:" + value.argb)
            }

            is MtValue.TokenRef -> {
                hashString("token:" + value.name)
            }

            is MtValue.Binding -> {
                hashString("binding:" + value.path)
            }

            is MtValue.ListValue -> {
                value.items.fold(hashString("list")) { acc, item ->
                    acc * 31 + hashValue(item)
                }
            }

            is MtValue.MapValue -> {
                value.entries.entries
                    .sortedBy { it.key }
                    .fold(hashString("map")) { acc, entry ->
                        acc * 31 + hashString(entry.key) + hashValue(entry.value)
                    }
            }

            MtValue.Null -> {
                hashString("null")
            }
        }

    /**
     * Structural hash of a node, optionally ignoring ids.
     */
    public fun hashNode(
        node: MtNode,
        includeIds: Boolean = true,
    ): Long {
        var hash = hashString(node.kind)
        if (includeIds) hash = hash * 31 + hashString(node.id.value)
        node.slot?.let { hash = hash * 31 + hashString("slot:" + it) }
        for (prop in node.props.sortedBy { it.name }) {
            hash = hash * 31 + hashString(prop.name)
            hash = hash * 31 + hashValue(prop.value)
        }
        for (child in node.children) {
            hash = hash * 31 + hashNode(child, includeIds)
        }
        return hash
    }

    /**
     * Structural hash of a document.
     */
    public fun hashDocument(
        document: MtDocument,
        includeIds: Boolean = true,
    ): Long {
        var hash = hashString(document.name + ":" + document.schemaVersion)
        for (screen in document.screens) {
            hash = hash * 31 + hashString(screen.name + screen.route)
            hash = hash * 31 + hashNode(screen.root, includeIds)
        }
        for (component in document.components) {
            hash = hash * 31 + hashString(component.name)
            hash = hash * 31 + hashNode(component.root, includeIds)
        }
        for ((name, value) in document.theme.tokens.entries
            .sortedBy { it.key }) {
            hash = hash * 31 + hashString(name) + hashValue(value)
        }
        return hash
    }

    /**
     * Hex fingerprint of a document.
     */
    public fun documentFingerprint(document: MtDocument): String = toHex(hashDocument(document))

    /**
     * Hex fingerprint of a node subtree.
     */
    public fun nodeFingerprint(
        node: MtNode,
        includeIds: Boolean = true,
    ): String = toHex(hashNode(node, includeIds))

    /**
     * True when two subtrees are structurally identical ignoring ids.
     */
    public fun sameShape(
        a: MtNode,
        b: MtNode,
    ): Boolean =
        (
            hashNode(a, includeIds = false) == hashNode(b, includeIds = false) &&
                MtNormalization.normalizeNode(a).copy(id = b.id) ==
                MtNormalization.normalizeNode(b).copy(id = b.id)
        ) ||
            shapeEquals(a, b)

    private fun shapeEquals(
        a: MtNode,
        b: MtNode,
    ): Boolean {
        if (a.kind != b.kind || a.slot != b.slot) return false
        val aProps = a.props.associate { it.name to it.value }
        val bProps = b.props.associate { it.name to it.value }
        if (aProps != bProps) return false
        if (a.children.size != b.children.size) return false
        return a.children.zip(b.children).all { (x, y) -> shapeEquals(x, y) }
    }
}
