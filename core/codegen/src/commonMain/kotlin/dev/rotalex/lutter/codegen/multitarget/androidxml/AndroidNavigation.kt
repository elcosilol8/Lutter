/**
 * Navigation graph, fragment and activity generation for Android.
 */
package dev.rotalex.lutter.codegen.multitarget.androidxml

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtScreen

/** Route pattern for a screen, deriving one from its name when absent. */
internal fun androidScreenRoute(screen: MtScreen): String {
    if (screen.route.isNotBlank()) return screen.route.trim().trim('/')
    return androidResourceName(screen.name, "screen").replace('_', '-')
}

/** Argument names declared inside a route pattern. */
internal fun androidRouteArguments(route: String): List<String> {
    val arguments = mutableListOf<String>()
    var index = 0
    while (index < route.length) {
        val open = route.indexOf('{', index)
        if (open < 0) break
        val close = route.indexOf('}', open)
        if (close < 0) break
        val name = route.substring(open + 1, close).substringBefore(':').trim()
        if (name.isNotEmpty()) arguments.add(name)
        index = close + 1
    }
    return arguments
}

/** Destination identifier for a screen in the navigation graph. */
internal fun androidDestinationId(screen: MtScreen): String =
    androidResourceName(screen.name, "screen") + "_destination"

/** Start screen selected by options or document order. */
internal fun androidStartScreen(
    document: MtDocument,
    options: AndroidXmlBackendOptions,
): MtScreen? {
    val requested = options.startScreenName
    if (requested != null) {
        val match = document.screens.firstOrNull { it.name == requested || it.id.value == requested }
        if (match != null) return match
    }
    return document.screens.firstOrNull()
}

/** Generates the navigation graph XML with destinations and deep links. */
internal fun generateAndroidNavGraphFile(
    document: MtDocument,
    options: AndroidXmlBackendOptions,
): MtGeneratedFile {
    val start = androidStartScreen(document, options)
    val children = mutableListOf<String>()
    for (screen in document.screens) {
        val route = androidScreenRoute(screen)
        val arguments = androidRouteArguments(route)
        val destinationChildren = mutableListOf<String>()
        for (argument in arguments) {
            destinationChildren.addAll(
                androidXmlElement(
                    2,
                    "argument",
                    listOf(
                        androidAttr("android:name", argument),
                        androidAttr("app:argType", "string"),
                        androidAttr("android:defaultValue", ""),
                    ),
                ),
            )
        }
        destinationChildren.addAll(
            androidXmlElement(
                2,
                "deepLink",
                listOf(androidAttr("app:uri", "lutter:" + "/" + "/app/$route")),
            ),
        )
        val attributes = mutableListOf<AndroidXmlAttribute>()
        attributes.add(androidAttr("android:id", "@+id/" + androidDestinationId(screen)))
        attributes.add(
            androidAttr(
                "android:name",
                options.subPackage("ui") + "." + androidFragmentName(screen.name),
            ),
        )
        attributes.add(
            androidAttr(
                "android:label",
                "@string/" + androidResourceName(screen.name, "screen") + "_title",
            ),
        )
        attributes.add(
            androidAttr("tools:layout", "@layout/" + androidScreenLayoutName(screen.name)),
        )
        children.addAll(androidXmlElement(1, "fragment", attributes, destinationChildren))
    }
    val rootAttributes = mutableListOf<AndroidXmlAttribute>()
    rootAttributes.addAll(androidLayoutNamespaces())
    rootAttributes.add(androidAttr("android:id", "@+id/lutter_nav_graph"))
    if (start != null) {
        rootAttributes.add(
            androidAttr("app:startDestination", "@id/" + androidDestinationId(start)),
        )
    }
    val lines = androidXmlElement(0, "navigation", rootAttributes, children)
    return MtGeneratedFile(
        options.resourcePath("navigation", "lutter_nav_graph.xml"),
        androidXmlFile(lines),
    )
}

/** Generates the single activity host layout with a navigation host. */
internal fun generateAndroidMainLayoutFile(options: AndroidXmlBackendOptions): MtGeneratedFile {
    val attributes = mutableListOf<AndroidXmlAttribute>()
    attributes.addAll(androidLayoutNamespaces())
    attributes.add(androidAttr("android:id", "@+id/lutter_nav_host"))
    attributes.add(
        androidAttr("android:name", "androidx.navigation.fragment.NavHostFragment"),
    )
    attributes.add(androidAttr("android:layout_width", "match_parent"))
    attributes.add(androidAttr("android:layout_height", "match_parent"))
    attributes.add(androidAttr("app:defaultNavHost", "true"))
    attributes.add(androidAttr("app:navGraph", "@navigation/lutter_nav_graph"))
    val lines = androidXmlElement(0, "androidx.fragment.app.FragmentContainerView", attributes)
    return MtGeneratedFile(
        options.resourcePath("layout", "activity_main.xml"),
        androidXmlFile(lines),
    )
}

/** Generates the main activity hosting navigation. */
internal fun generateAndroidMainActivityFile(
    document: MtDocument,
    options: AndroidXmlBackendOptions,
): MtGeneratedFile {
    val imports =
        setOf(
            "android.os.Bundle",
            "androidx.appcompat.app.AppCompatActivity",
            "androidx.navigation.fragment.NavHostFragment",
            options.packageName + ".R",
        )
    val body =
        listOf(
            "/** Host activity for the generated navigation graph. */",
            "class MainActivity : AppCompatActivity() {",
            "    override fun onCreate(savedInstanceState: Bundle?) {",
            "        super.onCreate(savedInstanceState)",
            "        setContentView(R.layout.activity_main)",
            "        val host = supportFragmentManager",
            "            .findFragmentById(R.id.lutter_nav_host) as NavHostFragment",
            "        check(host.navController.graph.id == R.id.lutter_nav_graph)",
            "    }",
            "}",
        )
    val content =
        androidKotlinFile(
            options.packageName,
            imports,
            body,
            "Generated main activity for " + document.name + ". Regenerate instead of editing.",
        )
    return MtGeneratedFile(options.kotlinFilePath("", "MainActivity.kt"), content)
}

/** Generates one fragment per screen wired to its binding. */
internal fun generateAndroidFragmentFile(
    document: MtDocument,
    screen: MtScreen,
    options: AndroidXmlBackendOptions,
): MtGeneratedFile {
    val binding = androidBindingName(screen.name)
    val listener = androidListenerName(screen.name)
    val state = androidStateName(screen.name)
    val imports =
        linkedSetOf(
            "android.os.Bundle",
            "android.view.LayoutInflater",
            "android.view.View",
            "android.view.ViewGroup",
            "androidx.fragment.app.Fragment",
            "androidx.navigation.fragment.findNavController",
            options.packageName + ".R",
        )
    if (options.generateBinding) {
        imports.add(options.subPackage("binding") + "." + binding)
        imports.add(options.subPackage("binding") + "." + listener)
        imports.add(options.subPackage("binding") + ".NoOp" + listener)
    }
    if (options.generateState) {
        imports.add(options.subPackage("state") + "." + state)
    }
    val body = mutableListOf<String>()
    body.add("/** Fragment hosting the " + screen.name + " screen. */")
    body.add("class " + androidFragmentName(screen.name) + " : Fragment() {")
    if (options.generateBinding) {
        body.add("    private var binding: $binding? = null")
        body.add("")
        body.add("    /** Listener receiving screen actions; replace with a view model. */")
        body.add("    var listener: $listener = NoOp$listener")
        body.add("")
        body.add("    /** Current immutable state shown by the screen. */")
        body.add("    var state: $state = $state()")
        body.add("        set(value) {")
        body.add("            field = value")
        body.add("            binding?.update(value)")
        body.add("        }")
        body.add("")
    }
    body.add("    override fun onCreateView(")
    body.add("        inflater: LayoutInflater,")
    body.add("        container: ViewGroup?,")
    body.add("        savedInstanceState: Bundle?,")
    body.add("    ): View {")
    if (options.generateBinding) {
        body.add("        val created = $binding.inflate(inflater, container)")
        body.add("        binding = created")
        body.add("        created.bind(state, listener)")
        body.add("        return created.root")
    } else {
        body.add(
            "        return inflater.inflate(R.layout." + androidScreenLayoutName(screen.name) +
                ", container, false)",
        )
    }
    body.add("    }")
    body.add("")
    body.add("    /** Navigates to a generated route or back. */")
    body.add("    fun navigate(route: String) {")
    body.add("        if (route == \"back\") {")
    body.add("            findNavController().popBackStack()")
    body.add("        } else {")
    body.add("            findNavController().navigate(android.net.Uri.parse(\"lutter:" + "/" + "/app/\" + route))")
    body.add("        }")
    body.add("    }")
    body.add("")
    body.add("    override fun onDestroyView() {")
    if (options.generateBinding) body.add("        binding = null")
    body.add("        super.onDestroyView()")
    body.add("    }")
    body.add("}")
    val content =
        androidKotlinFile(
            options.subPackage("ui"),
            imports,
            body,
            "Generated fragment for the " + screen.name + " screen. Regenerate instead of editing.",
        )
    return MtGeneratedFile(
        options.kotlinFilePath("ui", androidFragmentName(screen.name) + ".kt"),
        content,
    )
}

/** Generates one activity per screen for the activity host strategy. */
internal fun generateAndroidActivityFile(
    document: MtDocument,
    screen: MtScreen,
    options: AndroidXmlBackendOptions,
): MtGeneratedFile {
    val binding = androidBindingName(screen.name)
    val listener = androidListenerName(screen.name)
    val state = androidStateName(screen.name)
    val imports =
        linkedSetOf(
            "android.content.Intent",
            "android.os.Bundle",
            "androidx.appcompat.app.AppCompatActivity",
            options.packageName + ".R",
        )
    if (options.generateBinding) {
        imports.add(options.subPackage("binding") + "." + binding)
        imports.add(options.subPackage("binding") + "." + listener)
        imports.add(options.subPackage("binding") + ".NoOp" + listener)
    }
    if (options.generateState) {
        imports.add(options.subPackage("state") + "." + state)
    }
    val body = mutableListOf<String>()
    body.add("/** Activity hosting the " + screen.name + " screen. */")
    body.add("class " + androidActivityName(screen.name) + " : AppCompatActivity() {")
    if (options.generateBinding) {
        body.add("    private lateinit var binding: $binding")
        body.add("")
        body.add("    /** Listener receiving screen actions; replace with a view model. */")
        body.add("    var listener: $listener = NoOp$listener")
        body.add("")
        body.add("    /** Current immutable state shown by the screen. */")
        body.add("    var state: $state = $state()")
        body.add("        set(value) {")
        body.add("            field = value")
        body.add("            if (::binding.isInitialized) binding.update(value)")
        body.add("        }")
        body.add("")
    }
    body.add("    override fun onCreate(savedInstanceState: Bundle?) {")
    body.add("        super.onCreate(savedInstanceState)")
    if (options.generateBinding) {
        body.add("        binding = $binding.inflate(layoutInflater, null)")
        body.add("        setContentView(binding.root)")
        body.add("        binding.bind(state, listener)")
    } else {
        body.add("        setContentView(R.layout." + androidScreenLayoutName(screen.name) + ")")
    }
    body.add("    }")
    body.add("")
    body.add("    /** Navigates to a generated route or back. */")
    body.add("    fun navigate(route: String) {")
    body.add("        if (route == \"back\") {")
    body.add("            finish()")
    body.add("        } else {")
    body.add("            val intent = Intent(android.net.Uri.parse(\"lutter:" + "/" + "/app/\" + route).toString())")
    body.add("            startActivity(intent)")
    body.add("        }")
    body.add("    }")
    body.add("}")
    val content =
        androidKotlinFile(
            options.subPackage("ui"),
            imports,
            body,
            "Generated activity for the " + screen.name + " screen. Regenerate instead of editing.",
        )
    return MtGeneratedFile(
        options.kotlinFilePath("ui", androidActivityName(screen.name) + ".kt"),
        content,
    )
}

/** Generates route constants and builders for Kotlin callers. */
internal fun generateAndroidRoutesFile(
    document: MtDocument,
    options: AndroidXmlBackendOptions,
): MtGeneratedFile {
    val body = mutableListOf<String>()
    body.add("/** Navigation routes for every generated screen. */")
    body.add("object LutterRoutes {")
    if (document.screens.isEmpty()) {
        body.add("    /** Placeholder route for documents without screens. */")
        body.add("    const val HOME: String = \"home\"")
    }
    val allocator = AndroidNameAllocator()
    for (screen in document.screens) {
        val constant =
            allocator.claim(
                androidResourceName(screen.name, "screen").uppercase(),
            )
        body.add("    /** Route of the " + screen.name + " screen. */")
        body.add(
            "    const val $constant: String = " +
                androidKotlinStringLiteral(androidScreenRoute(screen)),
        )
    }
    body.add("}")
    for (screen in document.screens) {
        val route = androidScreenRoute(screen)
        val arguments = androidRouteArguments(route)
        if (arguments.isEmpty()) continue
        val function = androidCamelCase(screen.name, "screen") + "Route"
        val parameters = arguments.joinToString(", ") { androidCamelCase(it) + ": String" }
        var expression = androidKotlinStringLiteral(route)
        for (argument in arguments) {
            expression += ".replace(\"{$argument}\", " + androidCamelCase(argument) + ")"
        }
        body.add("")
        body.add("/** Builds the " + screen.name + " route with argument values. */")
        body.add("fun $function($parameters): String = $expression")
    }
    val content =
        androidKotlinFile(
            options.subPackage("navigation"),
            emptySet(),
            body,
            "Generated routes for " + document.name + ". Regenerate instead of editing.",
        )
    return MtGeneratedFile(options.kotlinFilePath("navigation", "LutterRoutes.kt"), content)
}
