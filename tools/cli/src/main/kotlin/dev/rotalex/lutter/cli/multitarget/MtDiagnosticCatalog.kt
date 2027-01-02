package dev.rotalex.lutter.cli.multitarget

/** Explanation of one diagnostic code. */
public data class MtDiagnosticInfo(
    /** Stable code such as MT1003. */
    val code: String,
    /** Default severity label. */
    val severity: String,
    /** Short title. */
    val title: String,
    /** Why the diagnostic is emitted. */
    val explanation: String,
    /** How to fix it. */
    val remediation: String,
) {
    /** JSON form of this explanation. */
    public fun toJson(): CliJson =
        cliJsonObj(
            "code" to code.toCliJson(),
            "severity" to severity.toCliJson(),
            "title" to title.toCliJson(),
            "explanation" to explanation.toCliJson(),
            "remediation" to remediation.toCliJson(),
        )

    /** Human rendering with explanation and remediation. */
    public fun renderHuman(): String =
        buildString {
            appendLine("$code $severity: $title")
            appendLine(CliHelp.wrap(explanation, 78))
            append("Fix: ")
            append(CliHelp.wrap(remediation, 73))
        }
}

/** Catalog of every diagnostic code the validator can emit. */
public object MtDiagnosticCatalog {
    /** Every diagnostic explanation in code order. */
    public val all: List<MtDiagnosticInfo> =
        listOf(
            MtDiagnosticInfo(
                code = "MT1001",
                severity = "error",
                title = "Unknown node kind",
                explanation = "The node kind is not one of the known kinds, so no backend can render it.",
                remediation = "Use a known kind from kinds list, or model it as a component.",
            ),
            MtDiagnosticInfo(
                code = "MT1002",
                severity = "warning",
                title = "Prop not used by kind",
                explanation = "The prop is known in general but this kind ignores it.",
                remediation = "Remove the prop or move it to a kind that uses it.",
            ),
            MtDiagnosticInfo(
                code = "MT1003",
                severity = "error",
                title = "Missing required prop",
                explanation = "The kind cannot render without this prop.",
                remediation = "Add the prop with a literal, token or binding value.",
            ),
            MtDiagnosticInfo(
                code = "MT1004",
                severity = "error",
                title = "Leaf kind has children",
                explanation = "Leaf kinds render no children; nested nodes would be dropped.",
                remediation = "Move children to a container kind.",
            ),
            MtDiagnosticInfo(
                code = "MT1005",
                severity = "error",
                title = "Too few children",
                explanation = "The container needs a minimum number of children to be meaningful.",
                remediation = "Add children or remove the container.",
            ),
            MtDiagnosticInfo(
                code = "MT1006",
                severity = "error",
                title = "Too many children",
                explanation = "The container has an upper bound, for example tabs or a bottom bar.",
                remediation = "Split the content or use a list.",
            ),
            MtDiagnosticInfo(
                code = "MT1007",
                severity = "warning",
                title = "Empty container",
                explanation = "An empty container renders as empty space on every target.",
                remediation = "Add children or delete the node.",
            ),
            MtDiagnosticInfo(
                code = "MT1008",
                severity = "warning",
                title = "Blank visible text",
                explanation = "The visible text prop is present but blank.",
                remediation = "Provide text or bind it to state.",
            ),
            MtDiagnosticInfo(
                code = "MT1009",
                severity = "warning",
                title = "Interactive node without label",
                explanation = "Screen readers cannot describe the control.",
                remediation = "Add a label or contentDescription.",
            ),
            MtDiagnosticInfo(
                code = "MT1010",
                severity = "warning",
                title = "Image without description",
                explanation = "Images need a content description for accessibility.",
                remediation = "Add contentDescription, or an empty label for decorative images.",
            ),
            MtDiagnosticInfo(
                code = "MT1011",
                severity = "error",
                title = "Min greater than max",
                explanation = "The numeric range is inverted.",
                remediation = "Swap or fix min and max.",
            ),
            MtDiagnosticInfo(
                code = "MT1012",
                severity = "error",
                title = "Value outside range",
                explanation = "The value lies outside min..max and will be clamped differently per target.",
                remediation = "Clamp the value into range.",
            ),
            MtDiagnosticInfo(
                code = "MT1013",
                severity = "error",
                title = "Component instance without name",
                explanation = "The instance does not name which component to render.",
                remediation = "Set label to a declared component name.",
            ),
            MtDiagnosticInfo(
                code = "MT1014",
                severity = "warning",
                title = "Logic node without binding",
                explanation = "Conditional or Repeat without a value always uses the default branch.",
                remediation = "Bind value to state.",
            ),
            MtDiagnosticInfo(
                code = "MT2001",
                severity = "error",
                title = "Duplicate prop",
                explanation = "The same prop appears twice on one node; backends disagree on which wins.",
                remediation = "Keep one occurrence.",
            ),
            MtDiagnosticInfo(
                code = "MT2002",
                severity = "warning",
                title = "Unknown prop",
                explanation = "The prop name is not a common prop.",
                remediation = "Check props list for the intended name.",
            ),
            MtDiagnosticInfo(
                code = "MT2003",
                severity = "error",
                title = "Prop type mismatch",
                explanation = "The value variant does not match the prop type.",
                remediation = "Use a literal of the expected type, a token or a binding.",
            ),
            MtDiagnosticInfo(
                code = "MT2004",
                severity = "error",
                title = "Blank token or binding",
                explanation = "A token reference or binding has an empty name.",
                remediation = "Name the token or binding path.",
            ),
            MtDiagnosticInfo(
                code = "MT2005",
                severity = "error",
                title = "Enum prop value not allowed",
                explanation = "The text value is outside the allowed set.",
                remediation = "Use one of the listed values.",
            ),
            MtDiagnosticInfo(
                code = "MT2006",
                severity = "error",
                title = "Action name is not an identifier",
                explanation = "Action names become function names in generated code.",
                remediation = "Rename to an identifier such as onSaveTap.",
            ),
            MtDiagnosticInfo(
                code = "MT2007",
                severity = "error",
                title = "Malformed route",
                explanation = "Routes must start with / and contain no spaces.",
                remediation = "Fix the route spelling.",
            ),
            MtDiagnosticInfo(
                code = "MT2008",
                severity = "error",
                title = "Blank source or icon",
                explanation = "The src or icon prop is blank.",
                remediation = "Name a resource or icon.",
            ),
            MtDiagnosticInfo(
                code = "MT2009",
                severity = "warning",
                title = "Long content description",
                explanation = "Very long descriptions hurt screen reader flow.",
                remediation = "Shorten to under 200 characters.",
            ),
            MtDiagnosticInfo(
                code = "MT2010",
                severity = "error",
                title = "Non-finite number",
                explanation = "NaN or infinity cannot be represented in generated code.",
                remediation = "Use a finite number.",
            ),
            MtDiagnosticInfo(
                code = "MT2011",
                severity = "error",
                title = "Number below minimum",
                explanation = "The value is below the prop minimum.",
                remediation = "Raise the value into range.",
            ),
            MtDiagnosticInfo(
                code = "MT2012",
                severity = "error",
                title = "Number above maximum",
                explanation = "The value exceeds the prop maximum.",
                remediation = "Lower the value into range.",
            ),
            MtDiagnosticInfo(
                code = "MT2013",
                severity = "error",
                title = "Color outside ARGB range",
                explanation = "The color long is not a 32-bit ARGB value.",
                remediation = "Use a value between 0 and 0xFFFFFFFF.",
            ),
            MtDiagnosticInfo(
                code = "MT2014",
                severity = "error",
                title = "Malformed color text",
                explanation = "The color text is not #RRGGBB or #AARRGGBB.",
                remediation = "Fix the hex color.",
            ),
            MtDiagnosticInfo(
                code = "MT3001",
                severity = "error",
                title = "Duplicate screen id",
                explanation = "Screen ids must be unique for navigation and diffing.",
                remediation = "Rename one screen id.",
            ),
            MtDiagnosticInfo(
                code = "MT3002",
                severity = "error",
                title = "Blank screen name",
                explanation = "Screens need a display name.",
                remediation = "Name the screen.",
            ),
            MtDiagnosticInfo(
                code = "MT3003",
                severity = "error",
                title = "Malformed screen route",
                explanation = "Screen routes must start with / and contain no spaces.",
                remediation = "Fix the route.",
            ),
            MtDiagnosticInfo(
                code = "MT3004",
                severity = "error",
                title = "Duplicate route",
                explanation = "Two screens claim the same route; navigation is ambiguous.",
                remediation = "Give each screen its own route.",
            ),
            MtDiagnosticInfo(
                code = "MT3005",
                severity = "error",
                title = "Document too large",
                explanation = "The node count exceeds the configured limit.",
                remediation = "Split the document or raise --max-nodes.",
            ),
            MtDiagnosticInfo(
                code = "MT3010",
                severity = "error",
                title = "Blank document id",
                explanation = "Documents need a stable id.",
                remediation = "Set the document id.",
            ),
            MtDiagnosticInfo(
                code = "MT3011",
                severity = "error",
                title = "Blank document name",
                explanation = "Documents need a display name.",
                remediation = "Set the document name.",
            ),
            MtDiagnosticInfo(
                code = "MT3012",
                severity = "error",
                title = "Bad schema version",
                explanation = "Schema version must be at least 1.",
                remediation = "Set schemaVersion to a supported value.",
            ),
            MtDiagnosticInfo(
                code = "MT3013",
                severity = "error",
                title = "No screens",
                explanation = "A document without screens generates nothing.",
                remediation = "Add at least one screen.",
            ),
            MtDiagnosticInfo(
                code = "MT3014",
                severity = "warning",
                title = "Duplicate screen name",
                explanation = "Screen names collide case-insensitively.",
                remediation = "Rename one screen.",
            ),
            MtDiagnosticInfo(
                code = "MT3020",
                severity = "warning",
                title = "Blank theme name",
                explanation = "The theme has no name.",
                remediation = "Name the theme.",
            ),
            MtDiagnosticInfo(
                code = "MT3021",
                severity = "error",
                title = "Bad token name",
                explanation = "Token names are dotted camelCase segments.",
                remediation = "Rename such as color.onSurface.",
            ),
            MtDiagnosticInfo(
                code = "MT3022",
                severity = "error",
                title = "Token references unknown token",
                explanation = "A token aliases a token that does not exist.",
                remediation = "Define the referenced token.",
            ),
            MtDiagnosticInfo(
                code = "MT3023",
                severity = "error",
                title = "Token color out of range",
                explanation = "A color token is outside the ARGB range.",
                remediation = "Fix the color value.",
            ),
            MtDiagnosticInfo(
                code = "MT3024",
                severity = "info",
                title = "Unused theme token",
                explanation = "The token is defined but never referenced.",
                remediation = "Reference it or remove it.",
            ),
            MtDiagnosticInfo(
                code = "MT3030",
                severity = "error",
                title = "Duplicate resource id",
                explanation = "Resource ids must be unique.",
                remediation = "Rename one resource id.",
            ),
            MtDiagnosticInfo(
                code = "MT3031",
                severity = "warning",
                title = "Duplicate resource name",
                explanation = "Resource names collide.",
                remediation = "Rename one resource.",
            ),
            MtDiagnosticInfo(
                code = "MT3032",
                severity = "error",
                title = "Blank resource kind",
                explanation = "Resources need a kind such as image or string.",
                remediation = "Set the resource kind.",
            ),
            MtDiagnosticInfo(
                code = "MT3033",
                severity = "error",
                title = "Blank resource value",
                explanation = "The resource value is empty.",
                remediation = "Provide the resource value.",
            ),
            MtDiagnosticInfo(
                code = "MT3040",
                severity = "error",
                title = "Duplicate component id",
                explanation = "Component ids must be unique.",
                remediation = "Rename one component id.",
            ),
            MtDiagnosticInfo(
                code = "MT3041",
                severity = "error",
                title = "Duplicate component name",
                explanation = "Component names must be unique for instances to resolve.",
                remediation = "Rename one component.",
            ),
            MtDiagnosticInfo(
                code = "MT3042",
                severity = "warning",
                title = "Component name not identifier",
                explanation = "Backends may rename the generated type.",
                remediation = "Use an identifier name.",
            ),
            MtDiagnosticInfo(
                code = "MT3043",
                severity = "error",
                title = "Duplicate param",
                explanation = "A component declares the same param twice.",
                remediation = "Keep one declaration.",
            ),
            MtDiagnosticInfo(
                code = "MT3044",
                severity = "warning",
                title = "Required param with default",
                explanation = "Required params should not carry defaults.",
                remediation = "Drop required or the default.",
            ),
            MtDiagnosticInfo(
                code = "MT3045",
                severity = "error",
                title = "Blank param type",
                explanation = "Params need a type name.",
                remediation = "Set the param type.",
            ),
            MtDiagnosticInfo(
                code = "MT3050",
                severity = "error",
                title = "Tree too deep",
                explanation = "Nesting exceeds the depth limit and risks stack overflow in backends.",
                remediation = "Flatten the tree.",
            ),
            MtDiagnosticInfo(
                code = "MT3051",
                severity = "error",
                title = "Blank node id",
                explanation = "Node ids anchor diffs, diagnostics and generated keys.",
                remediation = "Give the node an id.",
            ),
            MtDiagnosticInfo(
                code = "MT3052",
                severity = "error",
                title = "Duplicate node id",
                explanation = "Node ids must be unique within a tree.",
                remediation = "Rename one node id.",
            ),
            MtDiagnosticInfo(
                code = "MT3053",
                severity = "error",
                title = "Unknown component reference",
                explanation = "An instance names a component that is not declared.",
                remediation = "Declare the component or fix the name.",
            ),
            MtDiagnosticInfo(
                code = "MT3054",
                severity = "warning",
                title = "Route matches no screen",
                explanation = "Navigation points at a route no screen declares.",
                remediation = "Add the screen or fix the route.",
            ),
            MtDiagnosticInfo(
                code = "MT3060",
                severity = "error",
                title = "Unknown token reference",
                explanation = "A node references a theme token that is not defined.",
                remediation = "Define the token in the theme.",
            ),
            MtDiagnosticInfo(
                code = "MT3061",
                severity = "error",
                title = "Malformed binding path",
                explanation = "Binding paths are dotted identifiers.",
                remediation = "Fix the binding path.",
            ),
            MtDiagnosticInfo(
                code = "MT3070",
                severity = "warning",
                title = "Target fidelity loss",
                explanation = "The target cannot represent a used kind exactly.",
                remediation = "Accept the loss or restructure the screen.",
            ),
        )

    private val byCode: Map<String, MtDiagnosticInfo> = all.associateBy { it.code }

    /** Explanation for a code, or null when unknown. */
    public fun infoOf(code: String): MtDiagnosticInfo? = byCode[code.uppercase()]

    /** Explanations with one severity. */
    public fun bySeverity(severity: String): List<MtDiagnosticInfo> = all.filter { it.severity == severity.lowercase() }

    /** Every known code. */
    public fun codes(): List<String> = all.map { it.code }
}
