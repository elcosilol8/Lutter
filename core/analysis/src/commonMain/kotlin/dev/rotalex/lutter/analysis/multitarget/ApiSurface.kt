package dev.rotalex.lutter.analysis.multitarget

/**
 * Kind of public API declaration.
 */
public enum class ApiDeclKind {
    CLASS,
    INTERFACE,
    OBJECT,
    FUNCTION,
    PROPERTY,
    ENUM,
    ENUM_ENTRY,
    TYPEALIAS,
    CONSTRUCTOR,
    ANNOTATION,
}

/**
 * Visibility of an API declaration.
 */
public enum class ApiVisibility {
    PUBLIC,
    INTERNAL,
    PROTECTED,
    PRIVATE,
}

/**
 * Stability promise attached to a declaration.
 */
public enum class ApiStability {
    STABLE,
    EXPERIMENTAL,
    DEPRECATED,
    INTERNAL,
}

/**
 * One parameter of an API function or constructor.
 */
public data class ApiParameter(
    val name: String,
    val type: String,
    val hasDefault: Boolean = false,
    val isVararg: Boolean = false,
) {
    /**
     * Canonical signature fragment.
     */
    public fun signature(): String =
        (if (isVararg) "vararg " else "") + name + ": " + type + if (hasDefault) " = default" else ""
}

/**
 * One public API declaration in a frozen surface.
 */
public data class ApiDeclaration(
    val qualifiedName: String,
    val kind: ApiDeclKind,
    val visibility: ApiVisibility = ApiVisibility.PUBLIC,
    val stability: ApiStability = ApiStability.STABLE,
    val parameters: List<ApiParameter> = emptyList(),
    val returnType: String = "",
    val supertypes: List<String> = emptyList(),
    val isFinal: Boolean = false,
    val isAbstract: Boolean = false,
    val isSuspend: Boolean = false,
    val sinceVersion: String = "",
    val deprecatedSince: String = "",
    val replacedBy: String = "",
) {
    /**
     * Simple name after the last dot.
     */
    public fun simpleName(): String = qualifiedName.substringAfterLast('.')

    /**
     * Package or containing type prefix.
     */
    public fun container(): String = qualifiedName.substringBeforeLast('.', "")

    /**
     * Canonical one line signature used for freezing and diffing.
     */
    public fun signature(): String {
        val builder = StringBuilder()
        builder.append(visibility.name.lowercase()).append(' ')
        if (isAbstract) builder.append("abstract ")
        if (isFinal) builder.append("final ")
        if (isSuspend) builder.append("suspend ")
        builder.append(kind.name.lowercase()).append(' ').append(qualifiedName)
        if (parameters.isNotEmpty() || kind == ApiDeclKind.FUNCTION || kind == ApiDeclKind.CONSTRUCTOR) {
            builder.append('(').append(parameters.joinToString(", ") { it.signature() }).append(')')
        }
        if (returnType.isNotEmpty()) builder.append(": ").append(returnType)
        if (supertypes.isNotEmpty()) builder.append(" : ").append(supertypes.sorted().joinToString(", "))
        if (stability != ApiStability.STABLE) builder.append(" [").append(stability.name.lowercase()).append(']')
        return builder.toString()
    }

    /**
     * Returns true when consumers may rely on this declaration.
     */
    public fun isPublicApi(): Boolean = visibility == ApiVisibility.PUBLIC && stability != ApiStability.INTERNAL
}

/**
 * Frozen snapshot of a public API surface at one version.
 */
public data class ApiSurface(
    val module: String,
    val version: SemVer,
    val declarations: List<ApiDeclaration>,
) {
    /**
     * Public declarations only, sorted by qualified name.
     */
    public fun publicDeclarations(): List<ApiDeclaration> =
        declarations.filter { it.isPublicApi() }.sortedBy { it.qualifiedName }

    /**
     * Canonical freeze text: one signature per line, sorted.
     */
    public fun freezeText(): String = publicDeclarations().joinToString("\n") { it.signature() }

    /**
     * Content hash of the frozen surface.
     */
    public fun freezeHash(): String = MtHashing.sha256Hex(module + "@" + version + "\n" + freezeText())

    /**
     * Looks up a declaration by qualified name.
     */
    public fun declaration(name: String): ApiDeclaration? = declarations.firstOrNull { it.qualifiedName == name }

    /**
     * Declarations grouped by container.
     */
    public fun byContainer(): Map<String, List<ApiDeclaration>> = publicDeclarations().groupBy { it.container() }
}

/**
 * Parses freeze text back into a surface for comparison tooling.
 *
 * Only the qualified name, kind and full signature are recovered; parameter
 * structure is re-derived best effort from the signature text.
 */
public fun parseFreezeText(
    module: String,
    version: SemVer,
    text: String,
): ApiSurface {
    val declarations =
        text.lines().filter { it.isNotBlank() }.map { line ->
            val kind =
                ApiDeclKind.entries.firstOrNull { line.contains(" " + it.name.lowercase() + " ") }
                    ?: ApiDeclKind.CLASS
            val afterKind = line.substringAfter(kind.name.lowercase() + " ", line)
            val name =
                afterKind
                    .substringBefore('(')
                    .substringBefore(':')
                    .substringBefore(' ')
                    .trim()
            ApiDeclaration(qualifiedName = name, kind = kind, returnType = line)
        }
    return ApiSurface(module, version, declarations)
}

/**
 * Category of an API change.
 */
public enum class ApiChangeKind {
    ADDED,
    REMOVED,
    SIGNATURE_CHANGED,
    RETURN_TYPE_CHANGED,
    PARAMETER_ADDED_REQUIRED,
    PARAMETER_ADDED_OPTIONAL,
    PARAMETER_REMOVED,
    PARAMETER_TYPE_CHANGED,
    PARAMETER_RENAMED,
    VISIBILITY_NARROWED,
    VISIBILITY_WIDENED,
    BECAME_FINAL,
    BECAME_ABSTRACT,
    SUPERTYPE_REMOVED,
    SUPERTYPE_ADDED,
    DEPRECATED,
    UNDEPRECATED,
    STABILITY_CHANGED,
    KIND_CHANGED,
}

/**
 * One classified API change.
 */
public data class ApiChange(
    val qualifiedName: String,
    val kind: ApiChangeKind,
    val breaking: Boolean,
    val detail: String = "",
) {
    /**
     * Suggested migration note for consumers.
     */
    public fun migrationNote(): String =
        when (kind) {
            ApiChangeKind.REMOVED -> {
                "Remove usages of " + qualifiedName + " or migrate to its replacement."
            }

            ApiChangeKind.PARAMETER_ADDED_REQUIRED -> {
                "Pass the new required parameter when calling " + qualifiedName +
                    "."
            }

            ApiChangeKind.PARAMETER_REMOVED -> {
                "Drop the removed argument at call sites of " + qualifiedName + "."
            }

            ApiChangeKind.PARAMETER_TYPE_CHANGED -> {
                "Convert arguments of " + qualifiedName + " to the new type."
            }

            ApiChangeKind.RETURN_TYPE_CHANGED -> {
                "Adapt code consuming the result of " + qualifiedName + "."
            }

            ApiChangeKind.VISIBILITY_NARROWED -> {
                qualifiedName + " is no longer accessible; use a public alternative."
            }

            ApiChangeKind.BECAME_FINAL -> {
                "Stop subclassing or overriding " + qualifiedName + "."
            }

            ApiChangeKind.BECAME_ABSTRACT -> {
                "Implement the new abstract member of " + qualifiedName + "."
            }

            ApiChangeKind.DEPRECATED -> {
                "Plan migration away from " + qualifiedName + "."
            }

            ApiChangeKind.KIND_CHANGED -> {
                "Rework usages of " + qualifiedName + " for its new kind."
            }

            else -> {
                "Review usages of " + qualifiedName + "."
            }
        }
}

/**
 * Diff between two API surfaces with a derived version bump.
 */
public data class ApiDiff(
    val fromVersion: SemVer,
    val toVersion: SemVer,
    val changes: List<ApiChange>,
) {
    /**
     * Breaking changes only.
     */
    public fun breakingChanges(): List<ApiChange> = changes.filter { it.breaking }

    /**
     * Returns true when any breaking change exists.
     */
    public fun hasBreaking(): Boolean = changes.any { it.breaking }

    /**
     * Minimum semver bump this diff requires.
     */
    public fun requiredBump(): BumpKind =
        when {
            hasBreaking() -> BumpKind.MAJOR

            changes.any {
                it.kind == ApiChangeKind.ADDED || it.kind == ApiChangeKind.PARAMETER_ADDED_OPTIONAL
            } -> BumpKind.MINOR

            changes.isNotEmpty() -> BumpKind.PATCH

            else -> BumpKind.NONE
        }

    /**
     * Returns true when the declared target version satisfies the required bump.
     */
    public fun versionSatisfiesBump(): Boolean {
        val required = fromVersion.bump(requiredBump())
        return toVersion >= required || requiredBump() == BumpKind.NONE
    }

    /**
     * Markdown summary grouped by breaking and compatible changes.
     */
    public fun toMarkdown(): String {
        val builder = StringBuilder()
        builder
            .append("## API changes ")
            .append(fromVersion)
            .append(" -> ")
            .append(toVersion)
            .append("\n\n")
        if (changes.isEmpty()) {
            builder.append("No public API changes.\n")
            return builder.toString()
        }
        val breaking = breakingChanges()
        if (breaking.isNotEmpty()) {
            builder.append("### Breaking\n\n")
            for (change in breaking) {
                builder
                    .append("- `")
                    .append(change.qualifiedName)
                    .append("` ")
                    .append(
                        change.kind.name
                            .lowercase()
                            .replace('_', ' '),
                    )
                if (change.detail.isNotEmpty()) builder.append(": ").append(change.detail)
                builder.append('\n')
            }
            builder.append('\n')
        }
        val compatible = changes.filter { !it.breaking }
        if (compatible.isNotEmpty()) {
            builder.append("### Compatible\n\n")
            for (change in compatible) {
                builder
                    .append("- `")
                    .append(change.qualifiedName)
                    .append("` ")
                    .append(
                        change.kind.name
                            .lowercase()
                            .replace('_', ' '),
                    ).append('\n')
            }
        }
        return builder.toString()
    }
}

/**
 * Diffs two API surfaces declaration by declaration.
 */
public object ApiDiffer {
    /**
     * Computes the classified diff from old to new.
     */
    public fun diff(
        old: ApiSurface,
        new: ApiSurface,
    ): ApiDiff {
        val oldByName = old.publicDeclarations().associateBy { it.qualifiedName }
        val newByName = new.publicDeclarations().associateBy { it.qualifiedName }
        val changes = mutableListOf<ApiChange>()
        for (name in (oldByName.keys - newByName.keys).sorted()) {
            val removed = oldByName.getValue(name)
            val wasExperimental = removed.stability == ApiStability.EXPERIMENTAL
            changes +=
                ApiChange(
                    qualifiedName = name,
                    kind = ApiChangeKind.REMOVED,
                    breaking = !wasExperimental,
                    detail = if (removed.replacedBy.isNotEmpty()) "replaced by " + removed.replacedBy else "",
                )
        }
        for (name in (newByName.keys - oldByName.keys).sorted()) {
            changes += ApiChange(name, ApiChangeKind.ADDED, breaking = false)
        }
        for (name in (oldByName.keys intersect newByName.keys).sorted()) {
            changes += diffDeclaration(oldByName.getValue(name), newByName.getValue(name))
        }
        return ApiDiff(old.version, new.version, changes)
    }

    private fun diffDeclaration(
        old: ApiDeclaration,
        new: ApiDeclaration,
    ): List<ApiChange> {
        val changes = mutableListOf<ApiChange>()
        val name = old.qualifiedName
        if (old.kind != new.kind) {
            changes += ApiChange(name, ApiChangeKind.KIND_CHANGED, true, old.kind.name + " -> " + new.kind.name)
            return changes
        }
        if (visibilityRank(new.visibility) < visibilityRank(old.visibility)) {
            changes += ApiChange(name, ApiChangeKind.VISIBILITY_NARROWED, true)
        } else if (visibilityRank(new.visibility) > visibilityRank(old.visibility)) {
            changes += ApiChange(name, ApiChangeKind.VISIBILITY_WIDENED, false)
        }
        if (!old.isFinal && new.isFinal) {
            changes += ApiChange(name, ApiChangeKind.BECAME_FINAL, true)
        }
        if (!old.isAbstract && new.isAbstract) {
            changes += ApiChange(name, ApiChangeKind.BECAME_ABSTRACT, true)
        }
        if (old.returnType != new.returnType && old.returnType.isNotEmpty() && new.returnType.isNotEmpty()) {
            val widening = isSubtypeName(old.returnType, new.returnType)
            changes +=
                ApiChange(
                    name,
                    ApiChangeKind.RETURN_TYPE_CHANGED,
                    !widening,
                    old.returnType + " -> " + new.returnType,
                )
        }
        changes += diffParameters(old, new)
        for (removed in old.supertypes - new.supertypes.toSet()) {
            changes += ApiChange(name, ApiChangeKind.SUPERTYPE_REMOVED, true, removed)
        }
        for (added in new.supertypes - old.supertypes.toSet()) {
            val breaking = new.kind == ApiDeclKind.INTERFACE && added.isNotEmpty() && old.isAbstract
            changes += ApiChange(name, ApiChangeKind.SUPERTYPE_ADDED, breaking, added)
        }
        if (old.stability != ApiStability.DEPRECATED && new.stability == ApiStability.DEPRECATED) {
            changes += ApiChange(name, ApiChangeKind.DEPRECATED, false, new.replacedBy)
        }
        if (old.stability == ApiStability.DEPRECATED && new.stability != ApiStability.DEPRECATED) {
            changes += ApiChange(name, ApiChangeKind.UNDEPRECATED, false)
        }
        if (old.stability == ApiStability.STABLE && new.stability == ApiStability.EXPERIMENTAL) {
            changes += ApiChange(name, ApiChangeKind.STABILITY_CHANGED, true, "stable -> experimental")
        }
        return changes
    }

    private fun diffParameters(
        old: ApiDeclaration,
        new: ApiDeclaration,
    ): List<ApiChange> {
        val changes = mutableListOf<ApiChange>()
        val name = old.qualifiedName
        val oldByName = old.parameters.associateBy { it.name }
        val newByName = new.parameters.associateBy { it.name }
        for (parameter in new.parameters) {
            val before = oldByName[parameter.name]
            if (before == null) {
                val position = new.parameters.indexOf(parameter)
                val renamed = old.parameters.getOrNull(position)
                when {
                    renamed != null && renamed.name !in newByName && renamed.type == parameter.type -> {
                        changes +=
                            ApiChange(
                                name,
                                ApiChangeKind.PARAMETER_RENAMED,
                                true,
                                renamed.name + " -> " + parameter.name,
                            )
                    }

                    parameter.hasDefault || parameter.isVararg -> {
                        changes += ApiChange(name, ApiChangeKind.PARAMETER_ADDED_OPTIONAL, false, parameter.name)
                    }

                    else -> {
                        changes += ApiChange(name, ApiChangeKind.PARAMETER_ADDED_REQUIRED, true, parameter.name)
                    }
                }
            } else if (before.type != parameter.type) {
                val widening = isSubtypeName(before.type, parameter.type)
                changes +=
                    ApiChange(
                        name,
                        ApiChangeKind.PARAMETER_TYPE_CHANGED,
                        !widening,
                        parameter.name + ": " + before.type + " -> " + parameter.type,
                    )
            }
        }
        for (parameter in old.parameters) {
            if (parameter.name !in newByName) {
                val position = old.parameters.indexOf(parameter)
                val counterpart = new.parameters.getOrNull(position)
                val wasRename =
                    counterpart != null && counterpart.name !in oldByName && counterpart.type == parameter.type
                if (!wasRename) {
                    changes += ApiChange(name, ApiChangeKind.PARAMETER_REMOVED, true, parameter.name)
                }
            }
        }
        return changes
    }

    private fun visibilityRank(visibility: ApiVisibility): Int =
        when (visibility) {
            ApiVisibility.PRIVATE -> 0
            ApiVisibility.PROTECTED -> 1
            ApiVisibility.INTERNAL -> 2
            ApiVisibility.PUBLIC -> 3
        }

    private fun isSubtypeName(
        candidate: String,
        supertype: String,
    ): Boolean {
        if (candidate == supertype) return true
        val hierarchy =
            mapOf(
                "Int" to setOf("Number", "Any"),
                "Long" to setOf("Number", "Any"),
                "Double" to setOf("Number", "Any"),
                "String" to setOf("CharSequence", "Any"),
                "List" to setOf("Collection", "Iterable", "Any"),
                "MutableList" to setOf("List", "Collection", "Iterable", "Any"),
            )
        val baseCandidate = candidate.substringBefore('<').substringAfterLast('.')
        val baseSuper = supertype.substringBefore('<').substringAfterLast('.')
        return baseSuper in (hierarchy[baseCandidate] ?: emptySet())
    }
}

/**
 * Freeze policy check: a surface must not drift inside a frozen version line.
 */
public data class FreezeCheck(
    val frozenHash: String,
    val currentHash: String,
    val diff: ApiDiff,
) {
    /**
     * Returns true when the surface is unchanged.
     */
    public fun isFrozen(): Boolean = frozenHash == currentHash

    /**
     * Returns true when drift is allowed because the version bump covers it.
     */
    public fun driftAllowed(): Boolean = isFrozen() || diff.versionSatisfiesBump()
}

/**
 * Checks a current surface against a frozen baseline.
 */
public fun checkFreeze(
    baseline: ApiSurface,
    current: ApiSurface,
): FreezeCheck =
    FreezeCheck(
        frozenHash = baseline.freezeHash(),
        currentHash = current.freezeHash(),
        diff = ApiDiffer.diff(baseline, current),
    )
