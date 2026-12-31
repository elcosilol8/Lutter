package dev.rotalex.lutter.analysis.multitarget

/**
 * Builder for API surfaces in tests and code generation.
 */
public class ApiSurfaceBuilder(
    private val module: String,
    private val version: SemVer,
) {
    private val declarations = mutableListOf<ApiDeclaration>()

    /**
     * Adds a class declaration.
     */
    public fun clazz(
        qualifiedName: String,
        supertypes: List<String> = emptyList(),
        isFinal: Boolean = false,
        isAbstract: Boolean = false,
    ): ApiSurfaceBuilder {
        declarations +=
            ApiDeclaration(
                qualifiedName = qualifiedName,
                kind = ApiDeclKind.CLASS,
                supertypes = supertypes,
                isFinal = isFinal,
                isAbstract = isAbstract,
            )
        return this
    }

    /**
     * Adds an interface declaration.
     */
    public fun iface(
        qualifiedName: String,
        supertypes: List<String> = emptyList(),
    ): ApiSurfaceBuilder {
        declarations +=
            ApiDeclaration(
                qualifiedName = qualifiedName,
                kind = ApiDeclKind.INTERFACE,
                supertypes = supertypes,
                isAbstract = true,
            )
        return this
    }

    /**
     * Adds a function declaration.
     */
    public fun function(
        qualifiedName: String,
        parameters: List<ApiParameter> = emptyList(),
        returnType: String = "Unit",
        stability: ApiStability = ApiStability.STABLE,
    ): ApiSurfaceBuilder {
        declarations +=
            ApiDeclaration(
                qualifiedName = qualifiedName,
                kind = ApiDeclKind.FUNCTION,
                parameters = parameters,
                returnType = returnType,
                stability = stability,
            )
        return this
    }

    /**
     * Adds a property declaration.
     */
    public fun property(
        qualifiedName: String,
        type: String,
    ): ApiSurfaceBuilder {
        declarations +=
            ApiDeclaration(
                qualifiedName = qualifiedName,
                kind = ApiDeclKind.PROPERTY,
                returnType = type,
            )
        return this
    }

    /**
     * Adds an enum with its entries.
     */
    public fun enum(
        qualifiedName: String,
        entries: List<String>,
    ): ApiSurfaceBuilder {
        declarations += ApiDeclaration(qualifiedName = qualifiedName, kind = ApiDeclKind.ENUM)
        for (entry in entries) {
            declarations +=
                ApiDeclaration(
                    qualifiedName = qualifiedName + "." + entry,
                    kind = ApiDeclKind.ENUM_ENTRY,
                )
        }
        return this
    }

    /**
     * Adds a raw declaration.
     */
    public fun add(declaration: ApiDeclaration): ApiSurfaceBuilder {
        declarations += declaration
        return this
    }

    /**
     * Builds the surface.
     */
    public fun build(): ApiSurface = ApiSurface(module, version, declarations.toList())
}

/**
 * Generates markdown API reference grouped by container.
 */
public fun ApiSurface.toReferenceMarkdown(): String {
    val builder = StringBuilder()
    builder
        .append("# ")
        .append(module)
        .append(" API ")
        .append(version)
        .append("\n\n")
    for ((container, declarations) in byContainer().entries.sortedBy { it.key }) {
        builder.append("## ").append(container.ifEmpty { module }).append("\n\n")
        for (declaration in declarations) {
            builder.append("### ").append(declaration.simpleName()).append("\n\n")
            builder.append("`").append(declaration.signature()).append("`\n\n")
            if (declaration.stability == ApiStability.DEPRECATED) {
                builder.append("Deprecated")
                if (declaration.deprecatedSince.isNotEmpty()) {
                    builder.append(" since ").append(declaration.deprecatedSince)
                }
                if (declaration.replacedBy.isNotEmpty()) {
                    builder.append("; use `").append(declaration.replacedBy).append("`")
                }
                builder.append(".\n\n")
            }
            if (declaration.sinceVersion.isNotEmpty()) {
                builder.append("Since ").append(declaration.sinceVersion).append(".\n\n")
            }
        }
    }
    return builder.toString()
}

/**
 * Stability summary counts for a surface.
 */
public fun ApiSurface.stabilitySummary(): Map<ApiStability, Int> =
    publicDeclarations().groupingBy { it.stability }.eachCount()

/**
 * Declarations introduced in a version, by since marker.
 */
public fun ApiSurface.introducedIn(version: SemVer): List<ApiDeclaration> =
    publicDeclarations().filter { SemVer.parse(it.sinceVersion) == version }

/**
 * Experimental declarations that block a stable freeze.
 */
public fun ApiSurface.experimentalDeclarations(): List<ApiDeclaration> =
    publicDeclarations().filter { it.stability == ApiStability.EXPERIMENTAL }

/**
 * Returns true when a surface is ready to freeze as stable.
 */
public fun ApiSurface.readyToFreeze(): Boolean =
    experimentalDeclarations().isEmpty() &&
        publicDeclarations().none { it.sinceVersion.isEmpty() && it.stability == ApiStability.DEPRECATED }
