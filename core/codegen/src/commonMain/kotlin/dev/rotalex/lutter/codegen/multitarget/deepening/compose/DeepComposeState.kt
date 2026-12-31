
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

/**
 * State hoisting, remember and effect emission patterns for generated Compose code.
 *
 * How a piece of generated state survives recomposition and configuration changes.
 */
public enum class DeepStateStorage {
    REMEMBER,
    REMEMBER_SAVEABLE,
    VIEW_MODEL,
    STATE_FLOW,
}

/**
 * Description of one hoisted state property in generated code.
 *
 * @property name property name in camel case.
 * @property type Kotlin type of the state value.
 * @property initialValue expression producing the initial value.
 * @property storage where the state lives.
 * @property mutable whether the generated holder exposes a setter callback.
 */
public data class DeepStateSpec(
    val name: String,
    val type: String,
    val initialValue: String,
    val storage: DeepStateStorage = DeepStateStorage.REMEMBER_SAVEABLE,
    val mutable: Boolean = true,
) {
    /** Name of the change callback paired with this state. */
    val callbackName: String
        get() = deepChangeCallbackName(name)

    /** Delegated property declaration for remember based storage. */
    public fun declaration(): String {
        val safeName = deepSanitizeStateName(name)
        val typeName = type
        val factory =
            when (typeName) {
                "Int" -> "mutableIntStateOf"
                "Long" -> "mutableLongStateOf"
                "Float" -> "mutableFloatStateOf"
                "Double" -> "mutableDoubleStateOf"
                else -> "mutableStateOf"
            }
        return when (storage) {
            DeepStateStorage.REMEMBER -> {
                "var $safeName by remember { $factory($initialValue) }"
            }

            DeepStateStorage.REMEMBER_SAVEABLE -> {
                "var $safeName by rememberSaveable { $factory($initialValue) }"
            }

            DeepStateStorage.VIEW_MODEL -> {
                "val $safeName by viewModel.$safeName.collectAsStateWithLifecycle()"
            }

            DeepStateStorage.STATE_FLOW -> {
                "val $safeName by ${safeName}Flow.collectAsStateWithLifecycle()"
            }
        }
    }

    /** Imports required by [declaration]. */
    public fun imports(): Set<String> {
        val imports = mutableSetOf<String>()
        when (storage) {
            DeepStateStorage.REMEMBER -> {
                imports += "androidx.compose.runtime.remember"
            }

            DeepStateStorage.REMEMBER_SAVEABLE -> {
                imports += "androidx.compose.runtime.saveable.rememberSaveable"
            }

            DeepStateStorage.VIEW_MODEL, DeepStateStorage.STATE_FLOW -> {
                imports += "androidx.lifecycle.compose.collectAsStateWithLifecycle"
            }
        }
        if (storage == DeepStateStorage.REMEMBER ||
            storage == DeepStateStorage.REMEMBER_SAVEABLE
        ) {
            imports += "androidx.compose.runtime.getValue"
            imports += "androidx.compose.runtime.setValue"
            val typeName = type
            imports +=
                when (typeName) {
                    "Int" -> "androidx.compose.runtime.mutableIntStateOf"
                    "Long" -> "androidx.compose.runtime.mutableLongStateOf"
                    "Float" -> "androidx.compose.runtime.mutableFloatStateOf"
                    "Double" -> "androidx.compose.runtime.mutableDoubleStateOf"
                    else -> "androidx.compose.runtime.mutableStateOf"
                }
        }
        return imports
    }

    /** Parameter declarations for a stateless composable receiving this state. */
    public fun parameters(): List<String> {
        val safeName = deepSanitizeStateName(name)
        val parameters = mutableListOf("$safeName: $type")
        if (mutable) parameters += "$callbackName: ($type) -> Unit"
        return parameters
    }
}

/** Emits declarations for several state properties in the given order. */
public fun deepEmitStateDeclarations(specs: List<DeepStateSpec>): DeepSnippet {
    val code = specs.joinToString("\n") { it.declaration() }
    val imports = specs.flatMap { it.imports() }.toSet()
    return DeepSnippet(code, imports)
}

/** Emits a derived state declaration computed from other state. */
public fun deepEmitDerivedState(
    name: String,
    type: String,
    computation: String,
): DeepSnippet {
    val safeName = deepSanitizeStateName(name)
    val code =
        "val $safeName: $type by remember {\n" +
            "    derivedStateOf { $computation }\n" +
            "}"
    return DeepSnippet(
        code,
        setOf(
            "androidx.compose.runtime.remember",
            "androidx.compose.runtime.derivedStateOf",
            "androidx.compose.runtime.getValue",
        ),
    )
}

/** Emits a `LaunchedEffect` block keyed by the given expressions. */
public fun deepEmitLaunchedEffect(
    keys: List<String>,
    body: String,
): DeepSnippet {
    val keyText = if (keys.isEmpty()) "Unit" else keys.joinToString(", ")
    val indented = deepIndentLines(body.trim('\n'), 4)
    return DeepSnippet(
        "LaunchedEffect($keyText) {\n$indented\n}",
        setOf("androidx.compose.runtime.LaunchedEffect"),
    )
}

/** Emits a `DisposableEffect` block with an `onDispose` cleanup. */
public fun deepEmitDisposableEffect(
    keys: List<String>,
    setup: String,
    cleanup: String,
): DeepSnippet {
    val keyText = if (keys.isEmpty()) "Unit" else keys.joinToString(", ")
    val code =
        buildString {
            append("DisposableEffect(").append(keyText).append(") {\n")
            append(deepIndentLines(setup.trim('\n'), 4)).append("\n")
            append("    onDispose {\n")
            append(deepIndentLines(cleanup.trim('\n'), 8)).append("\n")
            append("    }\n")
            append("}")
        }
    return DeepSnippet(code, setOf("androidx.compose.runtime.DisposableEffect"))
}

/** Emits a `SideEffect` block publishing state to non Compose code. */
public fun deepEmitSideEffect(body: String): DeepSnippet {
    val indented = deepIndentLines(body.trim('\n'), 4)
    return DeepSnippet(
        "SideEffect {\n$indented\n}",
        setOf("androidx.compose.runtime.SideEffect"),
    )
}

/** Emits a `snapshotFlow` collection inside a `LaunchedEffect`. */
public fun deepEmitSnapshotFlow(
    sourceExpression: String,
    collectorName: String,
    body: String,
): DeepSnippet {
    val safeCollector = deepSanitizeIdentifier(collectorName, "value")
    val code =
        buildString {
            append("LaunchedEffect(Unit) {\n")
            append("    snapshotFlow { ").append(sourceExpression).append(" }\n")
            append("        .collect { ").append(safeCollector).append(" ->\n")
            append(deepIndentLines(body.trim('\n'), 12)).append("\n")
            append("        }\n")
            append("}")
        }
    return DeepSnippet(
        code,
        setOf(
            "androidx.compose.runtime.LaunchedEffect",
            "androidx.compose.runtime.snapshotFlow",
        ),
    )
}

/** Emits a saveable list saver for a custom state type. */
public fun deepEmitListSaver(
    typeName: String,
    fields: List<String>,
): DeepSnippet {
    val safeType = deepSanitizeComposableName(typeName)
    val saves = fields.joinToString(", ") { field -> "it." + deepSanitizeIdentifier(field) }
    val restores = fields.indices.joinToString(", ") { index -> "it[$index]" }
    val code =
        buildString {
            append("val ").append(deepToCamelCase(safeType)).append("Saver = listSaver<")
            append(safeType).append(", Any>(\n")
            append("    save = { listOf(").append(saves).append(") },\n")
            append("    restore = { ")
                .append(safeType)
                .append("(")
                .append(restores)
                .append(") },\n")
            append(")")
        }
    return DeepSnippet(
        code,
        setOf("androidx.compose.runtime.saveable.listSaver"),
    )
}

/** Emits a `rememberCoroutineScope` declaration with a launch helper body. */
public fun deepEmitCoroutineScopeLaunch(
    body: String,
    scopeName: String = "scope",
): DeepSnippet {
    val safeScope = deepSanitizeIdentifier(scopeName, "scope")
    val code =
        buildString {
            append("val ").append(safeScope).append(" = rememberCoroutineScope()\n")
            append(safeScope).append(".launch {\n")
            append(deepIndentLines(body.trim('\n'), 4)).append("\n")
            append("}")
        }
    return DeepSnippet(
        code,
        setOf(
            "androidx.compose.runtime.rememberCoroutineScope",
            "kotlinx.coroutines.launch",
        ),
    )
}

/** Emits a state holder class wrapping several state properties and their events. */
public fun deepEmitStateHolder(
    className: String,
    specs: List<DeepStateSpec>,
): DeepSnippet {
    val safeClass = deepSanitizeComposableName(className)
    val builder = StringBuilder()
    builder.append("class ").append(safeClass).append(" {\n")
    for (spec in specs) {
        val safeName = deepSanitizeStateName(spec.name)
        builder
            .append("    var ")
            .append(safeName)
            .append(" by mutableStateOf(")
            .append(spec.initialValue)
            .append(")\n")
        builder.append("        private set\n")
        if (spec.mutable) {
            builder
                .append("\n    fun ")
                .append(spec.callbackName)
                .append("(value: ")
                .append(spec.type)
                .append(") {\n")
            builder.append("        ").append(safeName).append(" = value\n")
            builder.append("    }\n")
        }
    }
    builder.append("}")
    val imports =
        mutableSetOf(
            "androidx.compose.runtime.getValue",
            "androidx.compose.runtime.setValue",
            "androidx.compose.runtime.mutableStateOf",
        )
    return DeepSnippet(builder.toString(), imports)
}

/** Emits the remember function that creates a state holder from [deepEmitStateHolder]. */
public fun deepEmitRememberStateHolder(className: String): DeepSnippet {
    val safeClass = deepSanitizeComposableName(className)
    val functionName = "remember" + safeClass
    val code =
        "@Composable\nfun $functionName(): $safeClass =\n" +
            "    remember { $safeClass() }"
    return DeepSnippet(
        code,
        setOf(
            "androidx.compose.runtime.Composable",
            "androidx.compose.runtime.remember",
        ),
    )
}

/** Validates state specs for duplicate names and blank initial values. */
public fun deepValidateStateSpecs(specs: List<DeepStateSpec>): List<DeepDiagnostic> {
    val diagnostics = mutableListOf<DeepDiagnostic>()
    val seen = mutableSetOf<String>()
    for (spec in specs) {
        val safeName = deepSanitizeStateName(spec.name)
        if (!seen.add(safeName)) {
            diagnostics +=
                DeepDiagnostic(
                    code = "state.duplicateName",
                    message = "Duplicate state property name: $safeName",
                    prop = spec.name,
                )
        }
        if (spec.initialValue.isBlank()) {
            diagnostics +=
                DeepDiagnostic(
                    code = "state.blankInitialValue",
                    message = "State property $safeName has no initial value",
                    prop = spec.name,
                )
        }
        if (spec.type.isBlank()) {
            diagnostics +=
                DeepDiagnostic(
                    code = "state.blankType",
                    message = "State property $safeName has no type",
                    prop = spec.name,
                )
        }
    }
    return deepSortDiagnostics(diagnostics)
}
