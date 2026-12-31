/**
 * Text, button, image, icon and feedback node emission for Android XML.
 */
package dev.rotalex.lutter.codegen.multitarget.androidxml

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/** Emits a text view with typography attributes. */
internal fun emitAndroidText(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val attributes = androidCommonAttrs(node, ctx, "android.widget.TextView").toMutableList()
    val text = androidTextAttr(node, ctx, "text", "label", "value", default = "")
    if (text != null) attributes.add(androidAttr("android:text", text))
    attributes.addAll(androidTextAttrs(node, ctx, "@style/TextAppearance.Material3.BodyLarge"))
    return androidXmlElement(level, "TextView", attributes)
}

/** Emits a Material button in the requested variant. */
internal fun emitAndroidButton(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val variant = androidCatalogKey(node.androidFirstText("variant") ?: "filled")
    val attributes =
        androidCommonAttrs(
            node,
            ctx,
            "com.google.android.material.button.MaterialButton",
        ).toMutableList()
    val style =
        when (variant) {
            "outlined" -> "@style/Widget.Material3.Button.OutlinedButton"
            "text" -> "@style/Widget.Material3.Button.TextButton"
            "elevated" -> "@style/Widget.Material3.Button.ElevatedButton"
            "tonal", "filledtonal" -> "@style/Widget.Material3.Button.TonalButton"
            else -> "@style/Widget.Material3.Button"
        }
    attributes.add(androidAttr("style", style))
    val text = androidTextAttr(node, ctx, "text", "label", default = "Button")
    if (text != null) attributes.add(androidAttr("android:text", text))
    attributes.addAll(androidTextAttrs(node, ctx))
    attributes.addAll(androidTouchTargetAttrs(node))
    val icon = node.androidFirstText("icon", "leadingIcon")
    if (icon != null) {
        attributes.add(androidAttr("app:icon", ctx.resources.iconRef(icon)))
        attributes.add(androidAttr("app:iconGravity", "textStart"))
    }
    val radius = androidDimenAttr(node, ctx, "cornerRadius", "radius")
    if (radius != null) attributes.add(androidAttr("app:cornerRadius", radius))
    val background = androidColorAttr(node, ctx, "background")
    if (background != null) attributes.add(androidAttr("app:backgroundTint", background))
    val borderWidth = androidDimenAttr(node, ctx, "borderWidth")
    if (borderWidth != null) attributes.add(androidAttr("app:strokeWidth", borderWidth))
    val borderColor = androidColorAttr(node, ctx, "borderColor")
    if (borderColor != null) attributes.add(androidAttr("app:strokeColor", borderColor))
    val elevation = node.androidNumberProp("elevation")
    if (elevation != null) attributes.add(androidAttr("android:elevation", androidDp(elevation)))
    return androidXmlElement(
        level,
        "com.google.android.material.button.MaterialButton",
        attributes,
    )
}

/** Emits an image view, or a placeholder for remote sources. */
internal fun emitAndroidImage(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val src = node.androidFirstText("src", "image")
    val attributes = androidCommonAttrs(node, ctx, "android.widget.ImageView").toMutableList()
    if (src != null && !androidIsRemoteSource(src)) {
        attributes.add(androidAttr("android:src", ctx.resources.drawableRef(src)))
    } else {
        ctx.resources.drawables.add("lutter_image_placeholder")
        attributes.add(androidAttr("android:src", "@drawable/lutter_image_placeholder"))
        if (src != null) {
            attributes.add(androidAttr("tools:src", "@drawable/lutter_image_placeholder"))
        }
    }
    val scale = androidCatalogKey(node.androidFirstText("contentScale", "scaleType") ?: "crop")
    attributes.add(
        androidAttr("android:scaleType", androidScaleTypes[scale] ?: "centerCrop"),
    )
    val tint = androidColorAttr(node, ctx, "tint", "color")
    if (tint != null) attributes.add(androidAttr("app:tint", tint))
    attributes.add(androidAttr("android:adjustViewBounds", "true"))
    return androidXmlElement(level, "ImageView", attributes)
}

/** Emits an icon image view with a generated placeholder drawable. */
internal fun emitAndroidIcon(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val icon = node.androidFirstText("icon", "name", "src") ?: "info"
    val sized =
        if (node.androidNumberProp("size") == null &&
            node.androidNumberProp("width") == null
        ) {
            node.copy(props = node.props + MtProp("size", MtValue.Number(24.0)))
        } else {
            node
        }
    val attributes = androidCommonAttrs(sized, ctx, "android.widget.ImageView").toMutableList()
    attributes.add(androidAttr("android:src", ctx.resources.iconRef(icon)))
    val tint = androidColorAttr(node, ctx, "tint", "color") ?: "?attr/colorOnSurfaceVariant"
    attributes.add(androidAttr("app:tint", tint))
    if (node.androidFirstText("contentDescription", "label") == null) {
        attributes.add(androidAttr("android:importantForAccessibility", "no"))
    }
    attributes.addAll(androidTouchTargetAttrs(node))
    return androidXmlElement(level, "ImageView", attributes)
}

/** Emits a circular avatar, or initials text when no image is present. */
internal fun emitAndroidAvatar(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val src = node.androidFirstText("src", "image")
    val size = node.androidNumberProp("size") ?: node.androidNumberProp("width") ?: 40.0
    val sized =
        node.copy(
            props = node.props.filter { it.name != "size" } + MtProp("size", MtValue.Number(size)),
        )
    if (src != null && !androidIsRemoteSource(src)) {
        val attributes =
            androidCommonAttrs(
                sized,
                ctx,
                "com.google.android.material.imageview.ShapeableImageView",
            ).toMutableList()
        attributes.add(androidAttr("android:src", ctx.resources.drawableRef(src)))
        attributes.add(androidAttr("android:scaleType", "centerCrop"))
        attributes.add(
            androidAttr("app:shapeAppearanceOverlay", "@style/LutterShapeAppearance.Circle"),
        )
        val borderWidth = androidDimenAttr(node, ctx, "borderWidth")
        if (borderWidth != null) attributes.add(androidAttr("app:strokeWidth", borderWidth))
        val borderColor = androidColorAttr(node, ctx, "borderColor")
        if (borderColor != null) attributes.add(androidAttr("app:strokeColor", borderColor))
        return androidXmlElement(
            level,
            "com.google.android.material.imageview.ShapeableImageView",
            attributes,
        )
    }
    val attributes = androidCommonAttrs(sized, ctx, "android.widget.TextView").toMutableList()
    attributes.add(androidAttr("android:gravity", "center"))
    attributes.add(
        androidAttr(
            "android:background",
            androidColorAttr(node, ctx, "background") ?: "?attr/colorPrimaryContainer",
        ),
    )
    val initials = androidAvatarInitials(node)
    attributes.add(
        androidAttr(
            "android:text",
            ctx.resources.stringRef(initials, node.id.value + "_initials"),
        ),
    )
    attributes.addAll(androidTextAttrs(node, ctx, "@style/TextAppearance.Material3.TitleMedium"))
    return androidXmlElement(level, "TextView", attributes)
}

/** Initials shown inside an avatar without an image. */
internal fun androidAvatarInitials(node: MtNode): String {
    val text = node.androidFirstText("text", "label", "name", "contentDescription") ?: return "?"
    val words = androidNameWords(text)
    if (words.isEmpty()) return "?"
    return words.take(2).joinToString("") { it.first().uppercase() }
}

/** Emits a badge text, overlaid on slotted content when present. */
internal fun emitAndroidBadge(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val children = node.androidSlotChildren("content")
    val count = node.androidNumberProp("count")?.toInt()
    val text =
        when {
            count != null && count > 99 -> "99+"
            count != null && count > 0 -> count.toString()
            else -> node.androidFirstText("text", "label") ?: ""
        }
    val badgeNode =
        node.copy(
            props =
                node.props.filter { it.name !in setOf("text", "label", "count") } +
                    MtProp("text", MtValue.Text(text)),
        )
    val attributes =
        androidCommonAttrs(badgeNode, ctx, "android.widget.TextView")
            .toMutableList()
    attributes.add(androidAttr("android:gravity", "center"))
    attributes.add(androidAttr("android:minWidth", "16dp"))
    attributes.add(androidAttr("android:minHeight", "16dp"))
    attributes.add(androidAttr("android:paddingStart", "4dp"))
    attributes.add(androidAttr("android:paddingEnd", "4dp"))
    attributes.add(
        androidAttr(
            "android:background",
            androidColorAttr(node, ctx, "background") ?: "@drawable/lutter_badge_background",
        ),
    )
    val textRef = androidTextAttr(badgeNode, ctx, "text", default = "")
    if (textRef != null) attributes.add(androidAttr("android:text", textRef))
    attributes.addAll(androidTextAttrs(node, ctx, "@style/TextAppearance.Material3.LabelSmall"))
    if (attributes.none { it.name == "android:textColor" }) {
        attributes.add(androidAttr("android:textColor", "?attr/colorOnError"))
    }
    if (children.isEmpty()) {
        return androidXmlElement(level, "TextView", attributes)
    }
    val frameNode =
        MtNode(
            MtId(node.id.value + "_frame"),
            "Box",
            listOf(
                MtProp(
                    "contentDescription",
                    MtValue.Text(
                        node.androidFirstText("contentDescription") ?: "Badge",
                    ),
                ),
            ),
        )
    val frameAttributes = androidCommonAttrs(frameNode, ctx, "android.widget.FrameLayout", register = false)
    val inner = mutableListOf<String>()
    inner.addAll(emitAndroidChildList(children, ctx, level + 1))
    val badgeAttributes = attributes.toMutableList()
    badgeAttributes.add(androidAttr("android:layout_gravity", "top|end"))
    inner.addAll(androidXmlElement(level + 1, "TextView", badgeAttributes))
    return androidXmlElement(level, "FrameLayout", frameAttributes, inner)
}

/** Emits linear or circular progress, determinate or indeterminate. */
internal fun emitAndroidProgress(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val circular = androidCatalogKey(node.androidFirstText("variant", "shape") ?: "") == "circular"
    val tag =
        if (circular) {
            "com.google.android.material.progressindicator.CircularProgressIndicator"
        } else {
            "com.google.android.material.progressindicator.LinearProgressIndicator"
        }
    val attributes = androidCommonAttrs(node, ctx, tag).toMutableList()
    val indeterminate = node.androidBoolProp("indeterminate") == true || node.prop("value") == null
    attributes.add(androidAttr("android:indeterminate", indeterminate.toString()))
    val min = node.androidNumberProp("min") ?: 0.0
    val max = node.androidNumberProp("max") ?: 100.0
    val value = node.androidNumberProp("value")
    if (!indeterminate) {
        val normalizedMax = if (max > min) ((max - min) * 100).toInt().coerceAtLeast(1) else 100
        val normalizedValue =
            if (value != null && max > min) {
                (((value - min) / (max - min)) * normalizedMax).toInt().coerceIn(0, normalizedMax)
            } else {
                0
            }
        attributes.add(androidAttr("android:max", normalizedMax.toString()))
        attributes.add(androidAttr("android:progress", normalizedValue.toString()))
    }
    val color = androidColorAttr(node, ctx, "color")
    if (color != null) attributes.add(androidAttr("app:indicatorColor", color))
    val track = androidColorAttr(node, ctx, "background")
    if (track != null) attributes.add(androidAttr("app:trackColor", track))
    val thickness = androidDimenAttr(node, ctx, "thickness", "strokeWidth", "height")
    if (thickness != null) attributes.add(androidAttr("app:trackThickness", thickness))
    val radius = androidDimenAttr(node, ctx, "cornerRadius", "radius")
    if (radius != null && !circular) {
        attributes.add(androidAttr("app:trackCornerRadius", radius))
    }
    return androidXmlElement(level, tag, attributes)
}

/** Emits a Material chip in the requested variant. */
internal fun emitAndroidChip(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val variant = androidCatalogKey(node.androidFirstText("variant") ?: "filter")
    val attributes =
        androidCommonAttrs(
            node,
            ctx,
            "com.google.android.material.chip.Chip",
        ).toMutableList()
    val style =
        when (variant) {
            "assist" -> "@style/Widget.Material3.Chip.Assist"
            "input" -> "@style/Widget.Material3.Chip.Input"
            "suggestion" -> "@style/Widget.Material3.Chip.Suggestion"
            else -> "@style/Widget.Material3.Chip.Filter"
        }
    attributes.add(androidAttr("style", style))
    val text = androidTextAttr(node, ctx, "label", "text", default = "Chip")
    if (text != null) attributes.add(androidAttr("android:text", text))
    attributes.addAll(androidTextAttrs(node, ctx))
    attributes.addAll(androidTouchTargetAttrs(node))
    val checkable =
        variant in setOf("filter", "input") ||
            node.prop("checked") != null ||
            node.prop("selected") != null
    if (checkable) {
        attributes.add(androidAttr("android:checkable", "true"))
        val checked = node.androidBoolProp("checked") ?: node.androidBoolProp("selected") ?: false
        attributes.add(androidAttr("android:checked", checked.toString()))
    }
    val icon = node.androidFirstText("icon", "leadingIcon")
    if (icon != null) {
        attributes.add(androidAttr("app:chipIcon", ctx.resources.iconRef(icon)))
        attributes.add(androidAttr("app:chipIconVisible", "true"))
    }
    val trailing = node.androidFirstText("trailingIcon")
    if (trailing != null) {
        attributes.add(androidAttr("app:closeIcon", ctx.resources.iconRef(trailing)))
        attributes.add(androidAttr("app:closeIconVisible", "true"))
    }
    val background = androidColorAttr(node, ctx, "background")
    if (background != null) attributes.add(androidAttr("app:chipBackgroundColor", background))
    val radius = androidDimenAttr(node, ctx, "cornerRadius", "radius")
    if (radius != null) attributes.add(androidAttr("app:chipCornerRadius", radius))
    val borderWidth = androidDimenAttr(node, ctx, "borderWidth")
    if (borderWidth != null) attributes.add(androidAttr("app:chipStrokeWidth", borderWidth))
    val borderColor = androidColorAttr(node, ctx, "borderColor")
    if (borderColor != null) attributes.add(androidAttr("app:chipStrokeColor", borderColor))
    return androidXmlElement(level, "com.google.android.material.chip.Chip", attributes)
}

/** Emits a floating action button, extended when it carries a label. */
internal fun emitAndroidFab(
    node: MtNode,
    ctx: AndroidEmitContext,
    level: Int,
): List<String> {
    val label = node.androidFirstText("label", "text")
    val variant = androidCatalogKey(node.androidFirstText("variant") ?: "")
    val extended = label != null
    val tag =
        if (extended) {
            "com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton"
        } else {
            "com.google.android.material.floatingactionbutton.FloatingActionButton"
        }
    val attributes = androidCommonAttrs(node, ctx, tag).toMutableList()
    if (!extended) {
        val size =
            when (variant) {
                "small" -> "mini"
                "large" -> "normal"
                else -> "normal"
            }
        attributes.add(androidAttr("app:fabSize", size))
    }
    val icon = node.androidFirstText("icon") ?: "add"
    attributes.add(androidAttr("android:src", ctx.resources.iconRef(icon)))
    if (extended) {
        val text = androidTextAttr(node, ctx, "label", "text")
        if (text != null) attributes.add(androidAttr("android:text", text))
        attributes.add(androidAttr("app:icon", ctx.resources.iconRef(icon)))
    }
    val background = androidColorAttr(node, ctx, "background")
    if (background != null) attributes.add(androidAttr("app:backgroundTint", background))
    val tint = androidColorAttr(node, ctx, "tint", "color")
    if (tint != null) attributes.add(androidAttr("app:tint", tint))
    val elevation = node.androidNumberProp("elevation")
    if (elevation != null) attributes.add(androidAttr("app:elevation", androidDp(elevation)))
    val radius = androidDimenAttr(node, ctx, "cornerRadius", "radius")
    if (radius != null) attributes.add(androidAttr("app:cornerRadius", radius))
    attributes.addAll(androidTouchTargetAttrs(node))
    return androidXmlElement(level, tag, attributes)
}
