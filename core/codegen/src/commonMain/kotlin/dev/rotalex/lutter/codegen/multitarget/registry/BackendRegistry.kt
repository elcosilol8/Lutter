package dev.rotalex.lutter.codegen.multitarget.registry

import dev.rotalex.lutter.codegen.multitarget.androidxml.AndroidXmlBackend
import dev.rotalex.lutter.codegen.multitarget.compose.ComposeMpBackend
import dev.rotalex.lutter.codegen.multitarget.flutter.FlutterBackend
import dev.rotalex.lutter.codegen.multitarget.html.HtmlCssBackend
import dev.rotalex.lutter.codegen.multitarget.reactnative.ReactNativeBackend
import dev.rotalex.lutter.codegen.multitarget.reactweb.ReactWebBackend
import dev.rotalex.lutter.codegen.multitarget.swiftui.SwiftUiBackend
import dev.rotalex.lutter.model.multitarget.MtBackend
import dev.rotalex.lutter.model.multitarget.MtDiagnostic
import dev.rotalex.lutter.model.multitarget.MtTarget

/**
 * Static description of one registered backend.
 *
 * The descriptor carries only facts that are true regardless of the document
 * being generated: identity, output language, the default export directory
 * and the file extensions the backend is known to emit. Anything that depends
 * on an actual generation run belongs to the consistency report and the
 * capability matrix, which are derived from real results.
 */
public data class MtBackendDescriptor(
    val target: MtTarget,
    val displayName: String,
    val language: String,
    val defaultOutputDirectory: String,
    val knownExtensions: List<String>,
    val summary: String,
) {
    /**
     * Stable lowercase identifier, identical to the target slug.
     */
    val slug: String get() = target.slug

    /**
     * Primary source extension of the target.
     */
    val primaryExtension: String get() = target.primaryExtension

    /**
     * True when the target renders on a native mobile runtime.
     */
    val isNativeMobile: Boolean get() = target.isNativeMobile

    /**
     * True when the target renders in a browser document.
     */
    val isWeb: Boolean get() = target.isWeb

    /**
     * True when [extension] is one of the extensions this backend emits.
     */
    public fun emitsExtension(extension: String): Boolean = extension.lowercase().removePrefix(".") in knownExtensions

    /**
     * One line human readable description for listings and doctor output.
     */
    public fun describe(): String = slug + " (" + displayName + ", " + language + ") -> " + defaultOutputDirectory
}

/**
 * Canonical descriptors for every target, in [MtTarget] declaration order.
 */
public object MtBackendCatalog {
    /**
     * Descriptor for each of the seven targets.
     */
    public val descriptors: List<MtBackendDescriptor> =
        listOf(
            MtBackendDescriptor(
                target = MtTarget.COMPOSE_MP,
                displayName = "Compose Multiplatform",
                language = "Kotlin",
                defaultOutputDirectory = "compose-mp",
                knownExtensions = listOf("kt", "md"),
                summary = "Material 3 composables, theme, state, callbacks and navigation.",
            ),
            MtBackendDescriptor(
                target = MtTarget.FLUTTER,
                displayName = "Flutter",
                language = "Dart",
                defaultOutputDirectory = "flutter",
                knownExtensions = listOf("dart", "yaml", "md"),
                summary = "Complete Flutter project with pubspec, theme, state and router.",
            ),
            MtBackendDescriptor(
                target = MtTarget.REACT_NATIVE,
                displayName = "React Native",
                language = "TypeScript",
                defaultOutputDirectory = "react-native",
                knownExtensions = listOf("tsx", "ts", "js", "json", "md"),
                summary = "Bare React Native TypeScript project with a typed stack navigator.",
            ),
            MtBackendDescriptor(
                target = MtTarget.REACT_WEB,
                displayName = "React Web",
                language = "TypeScript",
                defaultOutputDirectory = "react-web",
                knownExtensions = listOf("tsx", "ts", "css", "html", "json", "md"),
                summary = "Vite React TypeScript project with CSS modules and React Router.",
            ),
            MtBackendDescriptor(
                target = MtTarget.HTML_CSS,
                displayName = "HTML and CSS",
                language = "HTML",
                defaultOutputDirectory = "html-css",
                knownExtensions = listOf("html", "css", "js", "json"),
                summary = "Semantic static site with custom property theming and plain links.",
            ),
            MtBackendDescriptor(
                target = MtTarget.SWIFTUI,
                displayName = "SwiftUI",
                language = "Swift",
                defaultOutputDirectory = "swiftui",
                knownExtensions = listOf("swift", "json", "md"),
                summary = "SwiftUI app with observable models, palette theme and NavigationStack.",
            ),
            MtBackendDescriptor(
                target = MtTarget.ANDROID_XML,
                displayName = "Android XML",
                language = "XML",
                defaultOutputDirectory = "android-xml",
                knownExtensions = listOf("xml", "kt", "md"),
                summary = "Material Components layouts, values resources and Kotlin bindings.",
            ),
        )

    private val byTarget: Map<MtTarget, MtBackendDescriptor> =
        descriptors.associateBy { it.target }

    /**
     * Descriptor for [target]; every target has exactly one.
     */
    public fun descriptor(target: MtTarget): MtBackendDescriptor = byTarget.getValue(target)

    /**
     * Descriptor for a slug such as "react-native", or null when unknown.
     */
    public fun descriptorForSlug(slug: String): MtBackendDescriptor? = MtTarget.parse(slug)?.let { byTarget[it] }

    /**
     * Every target in canonical order.
     */
    public val targets: List<MtTarget> get() = descriptors.map { it.target }

    /**
     * Every slug in canonical order.
     */
    public val slugs: List<String> get() = descriptors.map { it.slug }

    /**
     * Descriptors of the native mobile targets.
     */
    public fun nativeMobile(): List<MtBackendDescriptor> = descriptors.filter { it.isNativeMobile }

    /**
     * Descriptors of the browser targets.
     */
    public fun web(): List<MtBackendDescriptor> = descriptors.filter { it.isWeb }

    /**
     * Descriptors whose backend emits files with [extension].
     */
    public fun emitting(extension: String): List<MtBackendDescriptor> =
        descriptors.filter { it.emitsExtension(extension) }

    /**
     * Parses a comma or whitespace separated target selection.
     *
     * The token "all" selects every target. Unknown tokens are reported in
     * [MtTargetSelection.unknown] instead of throwing, so callers can show
     * every mistake at once. The result is deduplicated and returned in
     * canonical target order regardless of input order.
     */
    public fun parseSelection(raw: String): MtTargetSelection {
        val tokens =
            raw
                .split(',', ' ', '\t', '\n', ';')
                .map { it.trim() }
                .filter { it.isNotEmpty() }
        val selected = mutableSetOf<MtTarget>()
        val unknown = mutableListOf<String>()
        for (token in tokens) {
            if (token.equals("all", ignoreCase = true)) {
                selected.addAll(targets)
            } else {
                val parsed = MtTarget.parse(token)
                if (parsed == null) unknown.add(token) else selected.add(parsed)
            }
        }
        return MtTargetSelection(
            targets = targets.filter { it in selected },
            unknown = unknown.distinct(),
        )
    }
}

/**
 * Result of parsing a user supplied target selection.
 */
public data class MtTargetSelection(
    val targets: List<MtTarget>,
    val unknown: List<String>,
) {
    /**
     * True when every token named a known target and at least one was picked.
     */
    val isValid: Boolean get() = unknown.isEmpty() && targets.isNotEmpty()

    /**
     * True when the selection covers every target.
     */
    val isAll: Boolean get() = targets.size == MtTarget.entries.size

    /**
     * Diagnostics describing unknown tokens, empty when the selection is clean.
     */
    public fun diagnostics(): List<MtDiagnostic> =
        unknown.map { token ->
            MtDiagnostic.error(
                code = "registry.unknown-target",
                message =
                    "Unknown target '" + token + "'. Expected one of: " +
                        MtBackendCatalog.slugs.joinToString(", ") + ", all.",
            )
        }
}

/**
 * Thrown when a registry operation cannot be honoured, for example when a
 * target is registered twice or required but absent.
 */
public class MtRegistryException(
    message: String,
) : IllegalStateException(message)

/**
 * Registry of generation backends keyed by [MtTarget].
 *
 * A registry is immutable once built: [register] and [without] return new
 * registries, which keeps multi-target generation free of shared mutable
 * state and makes results reproducible. Iteration always follows canonical
 * [MtTarget] order, never registration order, so two registries holding the
 * same backends behave identically however they were assembled.
 */
public class MtBackendRegistry private constructor(
    private val backends: Map<MtTarget, MtBackend>,
) {
    /**
     * Targets present in this registry, in canonical order.
     */
    public val targets: List<MtTarget> get() = MtTarget.entries.filter { it in backends }

    /**
     * Number of registered backends.
     */
    public val size: Int get() = backends.size

    /**
     * True when no backend is registered.
     */
    public val isEmpty: Boolean get() = backends.isEmpty()

    /**
     * True when every target has a backend.
     */
    public val isComplete: Boolean get() = backends.size == MtTarget.entries.size

    /**
     * Targets without a backend, in canonical order.
     */
    public val missingTargets: List<MtTarget> get() = MtTarget.entries.filter { it !in backends }

    /**
     * True when [target] has a registered backend.
     */
    public operator fun contains(target: MtTarget): Boolean = target in backends

    /**
     * Backend for [target], or null when absent.
     */
    public fun backend(target: MtTarget): MtBackend? = backends[target]

    /**
     * Backend for [target], throwing [MtRegistryException] when absent.
     */
    public fun requireBackend(target: MtTarget): MtBackend =
        backends[target] ?: throw MtRegistryException(
            "No backend registered for target '" + target.slug + "'. Registered: " +
                targets.joinToString(", ") { it.slug } + ".",
        )

    /**
     * Backend for a slug such as "flutter", or null when unknown or absent.
     */
    public fun backendForSlug(slug: String): MtBackend? = MtTarget.parse(slug)?.let { backends[it] }

    /**
     * Descriptor paired with its backend, in canonical order.
     */
    public fun entries(): List<Pair<MtBackendDescriptor, MtBackend>> =
        targets.map { MtBackendCatalog.descriptor(it) to backends.getValue(it) }

    /**
     * Descriptors of the registered backends, in canonical order.
     */
    public fun descriptors(): List<MtBackendDescriptor> = targets.map { MtBackendCatalog.descriptor(it) }

    /**
     * New registry with [backend] added.
     *
     * Registering a second backend for the same target throws unless
     * [replace] is true, which makes accidental shadowing impossible while
     * still allowing deliberate substitution, for example in tests.
     */
    public fun register(
        backend: MtBackend,
        replace: Boolean = false,
    ): MtBackendRegistry {
        if (backend.target in backends && !replace) {
            throw MtRegistryException(
                "A backend is already registered for target '" + backend.target.slug +
                    "'. Pass replace = true to substitute it deliberately.",
            )
        }
        return MtBackendRegistry(backends + (backend.target to backend))
    }

    /**
     * New registry with every backend in [others] added, in list order.
     */
    public fun registerAll(
        others: List<MtBackend>,
        replace: Boolean = false,
    ): MtBackendRegistry = others.fold(this) { registry, backend -> registry.register(backend, replace) }

    /**
     * New registry without the backend for [target]; absent targets are a no-op.
     */
    public fun without(target: MtTarget): MtBackendRegistry =
        if (target in backends) MtBackendRegistry(backends - target) else this

    /**
     * New registry holding only the backends for [selection].
     *
     * Targets in the selection that are not registered stay absent; use
     * [missingFrom] to report them before generating.
     */
    public fun subset(selection: Collection<MtTarget>): MtBackendRegistry =
        MtBackendRegistry(backends.filterKeys { it in selection })

    /**
     * Selected targets that have no backend in this registry.
     */
    public fun missingFrom(selection: Collection<MtTarget>): List<MtTarget> =
        MtTarget.entries.filter { it in selection && it !in backends }

    /**
     * Diagnostics describing registry health: one error per missing target
     * when [requireComplete] is set, otherwise one info line per gap.
     */
    public fun healthDiagnostics(requireComplete: Boolean = false): List<MtDiagnostic> {
        if (isComplete) {
            return listOf(
                MtDiagnostic.info(
                    code = "registry.complete",
                    message = "All " + MtTarget.entries.size + " targets have a registered backend.",
                ),
            )
        }
        return missingTargets.map { target ->
            val message = "No backend registered for target '" + target.slug + "'."
            if (requireComplete) {
                MtDiagnostic.error("registry.missing-backend", message)
            } else {
                MtDiagnostic.info("registry.missing-backend", message)
            }
        }
    }

    /**
     * Deterministic one line summary, safe to embed in reports and manifests.
     */
    public fun summaryLine(): String =
        "backends=" + size + "/" + MtTarget.entries.size +
            " targets=" + targets.joinToString(",") { it.slug }

    override fun equals(other: Any?): Boolean =
        other is MtBackendRegistry &&
            backends.keys == other.backends.keys &&
            backends.all { (target, backend) -> other.backends[target] === backend }

    override fun hashCode(): Int = targets.hashCode()

    override fun toString(): String = "MtBackendRegistry(" + summaryLine() + ")"

    public companion object {
        /**
         * Registry with no backends.
         */
        public fun empty(): MtBackendRegistry = MtBackendRegistry(emptyMap())

        /**
         * Registry built from [backends]; duplicate targets throw.
         */
        public fun of(backends: List<MtBackend>): MtBackendRegistry = empty().registerAll(backends)

        /**
         * Registry built from [backends]; duplicate targets throw.
         */
        public fun of(vararg backends: MtBackend): MtBackendRegistry = of(backends.toList())

        /**
         * Registry holding the seven production backends with default options.
         */
        public fun defaults(): MtBackendRegistry =
            of(
                ComposeMpBackend(),
                FlutterBackend(),
                ReactNativeBackend(),
                ReactWebBackend(),
                HtmlCssBackend(),
                SwiftUiBackend(),
                AndroidXmlBackend(),
            )
    }
}
