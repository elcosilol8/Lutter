package dev.rotalex.lutter.runtime.multitarget.deepening

/**
 * URI percent-encoding helpers for deep links and serialization.
 */
public object DpUri {
    private const val HEX = "0123456789ABCDEF"

    /**
     * Percent-encodes everything except unreserved characters.
     */
    public fun encodeComponent(raw: String): String {
        val out = StringBuilder()
        for (byte in raw.encodeToByteArray()) {
            val value = byte.toInt() and 0xFF
            val char = value.toChar()
            if (char.isLetterOrDigit() || char in "-._~") {
                out.append(char)
            } else {
                out.append('%')
                out.append(HEX[value shr 4])
                out.append(HEX[value and 0xF])
            }
        }
        return out.toString()
    }

    /**
     * Decodes percent-escapes and plus-as-space in query strings.
     * Invalid escapes pass through unchanged.
     */
    public fun decodeComponent(
        raw: String,
        plusAsSpace: Boolean = true,
    ): String {
        val bytes = mutableListOf<Byte>()
        var i = 0
        while (i < raw.length) {
            val char = raw[i]
            when {
                char == '%' && i + 2 < raw.length -> {
                    val value = raw.substring(i + 1, i + 3).toIntOrNull(16)
                    if (value != null) {
                        bytes += value.toByte()
                        i += 3
                    } else {
                        bytes += char.code.toByte()
                        i += 1
                    }
                }

                char == '+' && plusAsSpace -> {
                    bytes += ' '.code.toByte()
                    i += 1
                }

                else -> {
                    for (byte in char.toString().encodeToByteArray()) bytes += byte
                    i += 1
                }
            }
        }
        return bytes.toByteArray().decodeToString()
    }

    /**
     * Builds a query string from parameters, skipping empty values
     * when [skipEmpty] holds.
     */
    public fun buildQuery(
        params: Map<String, String>,
        skipEmpty: Boolean = false,
    ): String =
        params.entries
            .filter { !skipEmpty || it.value.isNotEmpty() }
            .sortedBy { it.key }
            .joinToString("&") { encodeComponent(it.key) + "=" + encodeComponent(it.value) }

    /**
     * Parses a query string; repeated keys keep the last value,
     * [parseQueryMulti] keeps all.
     */
    public fun parseQuery(query: String): Map<String, String> = parseQueryMulti(query).mapValues { it.value.last() }

    /**
     * Parses a query string keeping repeated keys as lists.
     */
    public fun parseQueryMulti(query: String): Map<String, List<String>> {
        if (query.isBlank()) return emptyMap()
        val result = mutableMapOf<String, MutableList<String>>()
        for (pair in query.split("&")) {
            if (pair.isEmpty()) continue
            val key = decodeComponent(pair.substringBefore("="))
            val value = decodeComponent(pair.substringAfter("=", ""))
            result.getOrPut(key) { mutableListOf() } += value
        }
        return result
    }
}

/**
 * Parsed URI broken into the parts deep-link matching needs.
 */
public data class DpParsedUri(
    public val scheme: String?,
    public val host: String?,
    public val pathSegments: List<String>,
    public val query: Map<String, String>,
    public val fragment: String?,
    public val raw: String,
) {
    /**
     * Path rejoined with slashes.
     */
    public val path: String get() = pathSegments.joinToString("/", prefix = "/")
}

/**
 * URI parser tolerant of app links (myapp://), web links and bare
 * paths. Never throws; malformed input yields best-effort parts.
 */
public object DpUriParser {
    /**
     * Parses [raw] into scheme, host, path segments, query, fragment.
     */
    public fun parse(raw: String): DpParsedUri {
        var rest = raw.trim()
        val fragment =
            if ('#' in rest) {
                val value = rest.substringAfter("#")
                rest = rest.substringBefore("#")
                DpUri.decodeComponent(value, plusAsSpace = false)
            } else {
                null
            }
        val query =
            if ('?' in rest) {
                val value = rest.substringAfter("?")
                rest = rest.substringBefore("?")
                DpUri.parseQuery(value)
            } else {
                emptyMap()
            }
        var scheme: String? = null
        var host: String? = null
        val schemeEnd = rest.indexOf("://")
        if (schemeEnd > 0) {
            scheme = rest.substring(0, schemeEnd).lowercase()
            rest = rest.substring(schemeEnd + 3)
            val slash = rest.indexOf('/')
            if (slash >= 0) {
                host = rest.substring(0, slash).lowercase()
                rest = rest.substring(slash)
            } else {
                host = rest.lowercase()
                rest = ""
            }
        }
        val segments =
            rest
                .split("/")
                .filter { it.isNotEmpty() }
                .map { DpUri.decodeComponent(it, plusAsSpace = false) }
        return DpParsedUri(scheme, host, segments, query, fragment, raw)
    }
}

/**
 * Argument type a route pattern expects; matching validates and
 * converts, so /user/abc does not match /user/{id:int}.
 */
public enum class DpArgType {
    Text,
    Int,
    Long,
    Double,
    Bool,
    Slug,
    Uuid,
}

/**
 * One compiled route pattern such as user/{id:int}/posts/{slug}.
 * A trailing {path...} captures the remaining segments.
 */
public class DpRoutePattern2(
    public val pattern: String,
) {
    private sealed interface Segment {
        data class Literal(
            val value: String,
        ) : Segment

        data class Arg(
            val name: String,
            val type: DpArgType,
        ) : Segment

        data class Wildcard(
            val name: String,
        ) : Segment
    }

    private val segments: List<Segment> =
        pattern
            .trim('/')
            .split('/')
            .filter { it.isNotEmpty() }
            .map { part ->
                when {
                    part.startsWith("{") && part.endsWith("...}") -> {
                        Segment.Wildcard(part.substring(1, part.length - 4))
                    }

                    part.startsWith("{") && part.endsWith("}") -> {
                        val inner = part.substring(1, part.length - 1)
                        val name = inner.substringBefore(":")
                        val type =
                            when (inner.substringAfter(":", "text").lowercase()) {
                                "int" -> DpArgType.Int
                                "long" -> DpArgType.Long
                                "double", "float" -> DpArgType.Double
                                "bool", "boolean" -> DpArgType.Bool
                                "slug" -> DpArgType.Slug
                                "uuid" -> DpArgType.Uuid
                                else -> DpArgType.Text
                            }
                        Segment.Arg(name, type)
                    }

                    part == "*" -> {
                        Segment.Wildcard("wildcard")
                    }

                    else -> {
                        Segment.Literal(part)
                    }
                }
            }

    /**
     * Argument names in order.
     */
    public val argNames: List<String>
        get() =
            segments.mapNotNull {
                when (it) {
                    is Segment.Arg -> it.name
                    is Segment.Wildcard -> it.name
                    is Segment.Literal -> null
                }
            }

    /**
     * Specificity score for ranking matches: literals beat typed
     * args beat text args beat wildcards.
     */
    public val specificity: Int
        get() =
            segments.fold(0) { total, segment ->
                total +
                    when (segment) {
                        is Segment.Literal -> 4
                        is Segment.Arg -> if (segment.type == DpArgType.Text) 2 else 3
                        is Segment.Wildcard -> 1
                    }
            }

    /**
     * Matches [pathSegments], returning captured args or null.
     */
    public fun match(pathSegments: List<String>): Map<String, String>? {
        val args = mutableMapOf<String, String>()
        var index = 0
        for (segment in segments) {
            when (segment) {
                is Segment.Literal -> {
                    if (index >= pathSegments.size || pathSegments[index] != segment.value) {
                        return null
                    }
                    index += 1
                }

                is Segment.Arg -> {
                    if (index >= pathSegments.size) return null
                    val value = pathSegments[index]
                    if (!validArg(value, segment.type)) return null
                    args[segment.name] = value
                    index += 1
                }

                is Segment.Wildcard -> {
                    args[segment.name] = pathSegments.drop(index).joinToString("/")
                    index = pathSegments.size
                }
            }
        }
        return if (index == pathSegments.size) args else null
    }

    /**
     * Builds a path from argument values, encoding each segment.
     */
    public fun build(args: Map<String, String>): String {
        val parts =
            segments.map { segment ->
                when (segment) {
                    is Segment.Literal -> {
                        segment.value
                    }

                    is Segment.Arg -> {
                        DpUri.encodeComponent(args[segment.name] ?: "")
                    }

                    is Segment.Wildcard -> {
                        (args[segment.name] ?: "")
                            .split("/")
                            .filter { it.isNotEmpty() }
                            .joinToString("/") { DpUri.encodeComponent(it) }
                    }
                }
            }
        return parts.filter { it.isNotEmpty() }.joinToString("/", prefix = "/")
    }

    private fun validArg(
        value: String,
        type: DpArgType,
    ): Boolean {
        val typeName = type
        return when (typeName) {
            DpArgType.Text -> {
                value.isNotEmpty()
            }

            DpArgType.Int -> {
                value.toIntOrNull() != null
            }

            DpArgType.Long -> {
                value.toLongOrNull() != null
            }

            DpArgType.Double -> {
                value.toDoubleOrNull() != null
            }

            DpArgType.Bool -> {
                value == "true" || value == "false"
            }

            DpArgType.Slug -> {
                value.isNotEmpty() &&
                    value.all { it.isLowerCase() || it.isDigit() || it == '-' }
            }

            DpArgType.Uuid -> {
                value.length == 36 &&
                    value.count { it == '-' } == 4 &&
                    value.all { it.isDigit() || it in 'a'..'f' || it in 'A'..'F' || it == '-' }
            }
        }
    }
}

/**
 * A registered deep-link route.
 */
public data class DpDeepLinkRoute(
    public val route: String,
    public val pattern: DpRoutePattern2,
    public val schemes: Set<String> = emptySet(),
    public val hosts: Set<String> = emptySet(),
    public val priority: Int = 0,
)

/**
 * Successful deep-link match.
 */
public data class DpDeepLinkMatch(
    public val route: String,
    public val args: Map<String, String>,
    public val query: Map<String, String>,
    public val fragment: String?,
)

/**
 * Deep-link router: registers patterns, matches incoming URIs by
 * scheme/host filters then specificity then priority, and can push
 * the result onto a navigator with a synthetic back stack.
 */
public class DpDeepLinkRouter {
    private val routes = mutableListOf<DpDeepLinkRoute>()

    /**
     * Registers [pattern] for [route].
     */
    public fun register(
        route: String,
        pattern: String,
        schemes: Set<String> = emptySet(),
        hosts: Set<String> = emptySet(),
        priority: Int = 0,
    ) {
        routes += DpDeepLinkRoute(route, DpRoutePattern2(pattern), schemes, hosts, priority)
    }

    /**
     * Matches [uri] against registered routes, best first.
     */
    public fun match(uri: String): DpDeepLinkMatch? {
        val parsed = DpUriParser.parse(uri)
        val candidates =
            routes
                .filter { route ->
                    (route.schemes.isEmpty() || parsed.scheme in route.schemes) &&
                        (route.hosts.isEmpty() || parsed.host in route.hosts)
                }.sortedWith(
                    compareByDescending<DpDeepLinkRoute> { it.priority }
                        .thenByDescending { it.pattern.specificity },
                )
        for (candidate in candidates) {
            val args =
                candidate.pattern.match(parsed.pathSegments)
                    ?: parsed.host?.takeIf { it.isNotEmpty() }?.let { host ->
                        candidate.pattern.match(listOf(host) + parsed.pathSegments)
                    }
                    ?: continue
            return DpDeepLinkMatch(
                route = candidate.route,
                args = args + parsed.query.filterKeys { it !in args },
                query = parsed.query,
                fragment = parsed.fragment,
            )
        }
        return null
    }

    /**
     * Matches and pushes onto [navigator]. When [syntheticParents]
     * are given they are pushed first so back navigation lands
     * somewhere sensible. Returns the match, or null.
     */
    public fun handle(
        uri: String,
        navigator: DpNavigator,
        syntheticParents: List<String> = emptyList(),
    ): DpDeepLinkMatch? {
        val match = match(uri) ?: return null
        for (parent in syntheticParents) {
            if (!navigator.contains(parent)) navigator.push(parent)
        }
        navigator.push(match.route, match.args)
        return match
    }

    /**
     * Registered route count.
     */
    public val routeCount: Int get() = routes.size

    /**
     * Builds a deep link URI for [route] from its first pattern.
     */
    public fun buildLink(
        route: String,
        args: Map<String, String>,
        scheme: String = "app",
        host: String = "",
        query: Map<String, String> = emptyMap(),
    ): String? {
        val registered = routes.firstOrNull { it.route == route } ?: return null
        val path = registered.pattern.build(args)
        val base = if (host.isEmpty()) scheme + ":/" + path else scheme + "://" + host + path
        val queryString = DpUri.buildQuery(query, skipEmpty = true)
        return if (queryString.isEmpty()) base else base + "?" + queryString
    }
}
