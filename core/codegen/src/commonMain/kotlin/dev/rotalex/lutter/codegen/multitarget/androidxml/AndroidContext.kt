
package dev.rotalex.lutter.codegen.multitarget.androidxml

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Emission context and resource collection for Android XML generation.
 *
 * One generated view that the Kotlin binding needs to reference.
 */
internal data class AndroidViewRef(
    val id: String,
    val viewClass: String,
    val node: MtNode,
    val owner: String,
)

/** One extra generated file produced while emitting a layout. */
internal data class AndroidExtraFile(
    val path: String,
    val content: String,
)

/**
 * Collects string, color and dimension resources referenced by layouts.
 *
 * Identical string values share one resource. Literal colors and theme
 * tokens become named color resources so layouts never hard code hex values
 * except through the values files.
 */
internal class AndroidResourceCollector(
    private val extractStrings: Boolean,
) {
    /** String resources by resource name. */
    val strings = linkedMapOf<String, String>()

    /** Color resources by resource name. */
    val colors = linkedMapOf<String, Long>()

    /** Dimension resources by resource name, in density pixels. */
    val dimens = linkedMapOf<String, Double>()

    /** Drawable names referenced by layouts. */
    val drawables = linkedSetOf<String>()

    /** Icon drawable names referenced by layouts. */
    val icons = linkedSetOf<String>()

    private val stringNamesByValue = mutableMapOf<String, String>()
    private val allocator = AndroidNameAllocator()

    /** Registers theme tokens as color and dimension resources. */
    fun registerTheme(document: MtDocument) {
        for ((name, value) in document.theme.tokens) {
            val unscoped = androidUnscopedTokenName(name)
            val resource = androidResourceName(unscoped, "token")
            when (value) {
                is MtValue.Color -> {
                    if (!androidIsDarkToken(name)) colors.putIfAbsent(resource, value.argb)
                }

                is MtValue.Number -> {
                    dimens.putIfAbsent(resource, value.value)
                }

                else -> {
                    Unit
                }
            }
        }
        for (resource in document.resources) {
            when (resource.kind) {
                "string", "text", "label" -> {
                    val name = allocator.claim(androidResourceName(resource.name, "string"))
                    strings.putIfAbsent(name, resource.value)
                    stringNamesByValue.putIfAbsent(resource.value, name)
                }

                "image", "drawable" -> {
                    drawables.add(androidResourceName(resource.name, "image"))
                }

                "icon" -> {
                    icons.add(androidIconDrawableName(resource.name))
                }
            }
        }
    }

    /** Returns a string resource reference for a literal, registering it. */
    fun stringRef(
        text: String,
        hint: String,
    ): String {
        if (!extractStrings) return text
        stringNamesByValue[text]?.let { return "@string/$it" }
        val name = allocator.claim(androidResourceName(hint, "text"))
        strings[name] = text
        stringNamesByValue[text] = name
        return "@string/$name"
    }

    /** Returns a color resource reference for an ARGB value. */
    fun colorRef(argb: Long): String {
        val hex = (argb and 0xFFFFFFFFL).toString(16).uppercase().padStart(8, '0')
        val name = "lutter_color_" + hex.lowercase()
        colors.putIfAbsent(name, argb)
        return "@color/$name"
    }

    /** Returns a color reference for a theme token. */
    fun tokenColorRef(tokenName: String): String {
        val attribute = androidThemeAttribute(androidUnscopedTokenName(tokenName))
        if (attribute != null) return "?attr/$attribute"
        return "@color/" + androidResourceName(androidUnscopedTokenName(tokenName), "token")
    }

    /** Returns a dimension reference for a theme token. */
    fun tokenDimenRef(tokenName: String): String =
        "@dimen/" + androidResourceName(androidUnscopedTokenName(tokenName), "token")

    /** Registers a drawable reference and returns it. */
    fun drawableRef(src: String): String {
        val leaf = src.substringAfterLast('/').substringBeforeLast('.')
        val name = androidResourceName(leaf, "image")
        drawables.add(name)
        return "@drawable/$name"
    }

    /** Registers an icon drawable reference and returns it. */
    fun iconRef(icon: String): String {
        val name = androidIconDrawableName(icon)
        icons.add(name)
        return "@drawable/$name"
    }
}

/**
 * Mutable context for emitting Android layouts for one document.
 *
 * Layout emission registers resources, views for the Kotlin binding, and
 * extra files such as menus, dialog layouts and item layouts.
 */
internal class AndroidEmitContext(
    val document: MtDocument,
    val options: AndroidXmlBackendOptions,
) {
    /** Resources referenced by every emitted layout. */
    val resources = AndroidResourceCollector(options.extractStrings)

    /** Views of the layout currently being emitted. */
    var views: MutableList<AndroidViewRef> = mutableListOf()

    /** Extra files produced during layout emission, keyed by path. */
    val extraFiles = linkedMapOf<String, AndroidExtraFile>()

    /** Identifier allocator for the layout currently being emitted. */
    var ids = AndroidNameAllocator()

    /** Owner name of the layout currently being emitted. */
    var owner: String = ""

    /** Parent orientation stack used for gap and weight handling. */
    val orientationStack = mutableListOf<String>()

    /** Gap of the parent stack currently being emitted. */
    var parentGap: Double = 0.0

    /** Extra top margin injected for gap spacing. */
    var pendingMarginTop: Double = 0.0

    /** Extra start margin injected for gap spacing. */
    var pendingMarginStart: Double = 0.0

    /** Whether the next emitted view is a layout root needing namespaces. */
    var rootPending: Boolean = false

    init {
        resources.registerTheme(document)
    }

    /** Starts emitting a layout for one screen or component. */
    fun beginLayout(ownerName: String) {
        owner = ownerName
        views = mutableListOf()
        ids = AndroidNameAllocator()
        orientationStack.clear()
        parentGap = 0.0
        pendingMarginTop = 0.0
        pendingMarginStart = 0.0
    }

    /** Allocates a unique view identifier for a node. */
    fun viewId(node: MtNode): String {
        val base = androidResourceName(node.id.value, androidResourceName(node.kind, "view"))
        return ids.claim(base)
    }

    /** Registers a view for the generated Kotlin binding. */
    fun registerView(
        id: String,
        viewClass: String,
        node: MtNode,
    ) {
        views.add(AndroidViewRef(id, viewClass, node, owner))
    }

    /** Adds an extra generated file when its path is still free. */
    fun addExtraFile(
        path: String,
        content: String,
    ) {
        extraFiles.putIfAbsent(path, AndroidExtraFile(path, content))
    }

    /** Finds a document component by name or identifier. */
    fun findComponent(reference: String): MtComponent? =
        document.components.firstOrNull { it.name == reference || it.id.value == reference }
}

/** Returns a numeric property value, accepting numeric text as well. */
internal fun MtNode.androidNumberProp(name: String): Double? =
    when (val value = prop(name)) {
        is MtValue.Number -> {
            value.value
        }

        is MtValue.Text -> {
            value.value
                .removeSuffix("dp")
                .removeSuffix("sp")
                .trim()
                .toDoubleOrNull()
        }

        else -> {
            null
        }
    }

/** Returns a boolean property value, accepting boolean text as well. */
internal fun MtNode.androidBoolProp(name: String): Boolean? =
    when (val value = prop(name)) {
        is MtValue.Bool -> {
            value.value
        }

        is MtValue.Text -> {
            when (value.value.lowercase()) {
                "true", "yes", "1" -> true
                "false", "no", "0" -> false
                else -> null
            }
        }

        else -> {
            null
        }
    }

/** Returns the first present text property among the given names. */
internal fun MtNode.androidFirstText(vararg names: String): String? {
    for (name in names) {
        val value = prop(name)
        if (value is MtValue.Text && value.value.isNotEmpty()) return value.value
    }
    return null
}

/** Returns children assigned to a slot, or unslotted children for content. */
internal fun MtNode.androidSlotChildren(slot: String): List<MtNode> =
    if (slot == "content") {
        children.filter { it.slot == null || it.slot == "content" }
    } else {
        children.filter { it.slot == slot }
    }

/** Whether an image source points at a remote address. */
internal fun androidIsRemoteSource(src: String): Boolean =
    src.startsWith("http:") || src.startsWith("https:") || src.startsWith("data:")
