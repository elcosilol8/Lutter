
package dev.rotalex.lutter.codegen.multitarget.compose

import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Text, button, image, icon and feedback node emission for Compose.
 *
 * Emits a text node with style, alignment and overflow handling.
 */
internal fun emitComposeText(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    ctx.imports.add("androidx.compose.material3.Text")
    val arguments = mutableListOf<String>()
    arguments.add("text = " + composeTextExpr(node, ctx, "text", "label", "value"))
    arguments.addAll(composeModifierArgument(node, ctx, includeClick = true))
    arguments.addAll(composeTextStyleArguments(node, ctx))
    val maxLines = node.composeNumberProp("maxLines")?.toInt()
    if (maxLines != null && maxLines > 0) arguments.add("maxLines = $maxLines")
    val minLines = node.composeNumberProp("minLines")?.toInt()
    if (minLines != null && minLines > 0) arguments.add("minLines = $minLines")
    composeOverflowArgument(node, ctx)?.let { arguments.add(it) }
    return composeCallLines(level, "Text", arguments)
}

/** Emits a button in the requested Material variant. */
internal fun emitComposeButton(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    val variant = composeCatalogKey(node.composeFirstText("variant") ?: "filled")
    val composable =
        when (variant) {
            "outlined" -> "OutlinedButton"
            "text" -> "TextButton"
            "elevated" -> "ElevatedButton"
            "tonal", "filledtonal" -> "FilledTonalButton"
            else -> "Button"
        }
    ctx.imports.add("androidx.compose.material3.$composable")
    val arguments = mutableListOf<String>()
    val click = composeClickLambda(node, ctx) ?: "{ }"
    arguments.add("onClick = $click")
    arguments.addAll(composeModifierArgument(node, ctx))
    if (node.prop("enabled") != null) {
        arguments.add("enabled = " + composeBoolExpr(node, ctx, "enabled", true))
    }
    composeShapeExpr(node, ctx)?.let { arguments.add("shape = $it") }
    val background = composeColorExpr(node, ctx, "background")
    val contentColor = composeColorExpr(node, ctx, "color")
    if (background != null || contentColor != null) {
        ctx.imports.add("androidx.compose.material3.ButtonDefaults")
        val factory =
            when (composable) {
                "OutlinedButton" -> "outlinedButtonColors"
                "TextButton" -> "textButtonColors"
                "ElevatedButton" -> "elevatedButtonColors"
                "FilledTonalButton" -> "filledTonalButtonColors"
                else -> "buttonColors"
            }
        val colorArguments = mutableListOf<String>()
        if (background != null) colorArguments.add("containerColor = $background")
        if (contentColor != null) colorArguments.add("contentColor = $contentColor")
        arguments.add("colors = ButtonDefaults.$factory(" + colorArguments.joinToString(", ") + ")")
    }
    val elevation = node.composeNumberProp("elevation")
    if (elevation != null && composable in setOf("Button", "ElevatedButton", "FilledTonalButton")) {
        ctx.imports.add("androidx.compose.material3.ButtonDefaults")
        ctx.imports.add("androidx.compose.ui.unit.dp")
        arguments.add(
            "elevation = ButtonDefaults.buttonElevation(defaultElevation = " +
                composeFormatNumber(elevation) + ".dp)",
        )
    }
    val content = mutableListOf<String>()
    val icon = node.composeFirstText("icon", "leadingIcon")
    if (icon != null) {
        content.addAll(composeIconLines(icon, null, ctx, level + 1))
        ctx.imports.add("androidx.compose.foundation.layout.Spacer")
        ctx.imports.add("androidx.compose.foundation.layout.size")
        ctx.imports.add("androidx.compose.material3.ButtonDefaults")
        ctx.imports.add("androidx.compose.ui.Modifier")
        content.addAll(
            composeCallLines(
                level + 1,
                "Spacer",
                listOf("modifier = Modifier.size(ButtonDefaults.IconSpacing)"),
            ),
        )
    }
    val children = node.composeSlotChildren("content")
    if (children.isNotEmpty()) {
        content.addAll(emitComposeChildList(children, ctx, level + 1))
    } else {
        ctx.imports.add("androidx.compose.material3.Text")
        val textArguments =
            mutableListOf(
                "text = " + composeTextExpr(node, ctx, "text", "label", default = "Button"),
            )
        val fontSize = composeSpExpr(node, ctx, "fontSize")
        if (fontSize != null) textArguments.add("fontSize = $fontSize")
        composeFontWeightExpr(node, ctx)?.let { textArguments.add("fontWeight = $it") }
        content.addAll(composeCallLines(level + 1, "Text", textArguments))
    }
    return composeCallLines(level, composable, arguments, content)
}

/** Emits an image from a drawable resource, binding or remote placeholder. */
internal fun emitComposeImage(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    val src = node.composeFirstText("src", "image")
    val binding = node.prop("src") as? MtValue.Binding
    val description = node.composeFirstText("contentDescription", "label")
    val descriptionExpr =
        if (description == null) {
            "null"
        } else {
            composeKotlinStringLiteral(description)
        }
    if (src != null && composeIsRemoteSource(src)) {
        return emitComposeRemoteImagePlaceholder(node, ctx, level, description)
    }
    ctx.imports.add("androidx.compose.foundation.Image")
    val arguments = mutableListOf<String>()
    when {
        binding != null -> {
            ctx.imports.add("androidx.compose.ui.graphics.painter.Painter")
            arguments.add("painter = " + composeBindingExpr(binding.path, ctx))
        }

        src != null -> {
            val drawable = composeDrawableName(src)
            ctx.imports.add(ctx.options.packageName + ".generated.resources.Res")
            ctx.imports.add("org.jetbrains.compose.resources.painterResource")
            arguments.add("painter = painterResource(Res.drawable.$drawable)")
        }

        else -> {
            ctx.imports.add("androidx.compose.material.icons.Icons")
            ctx.imports.add("androidx.compose.material.icons.filled.Image")
            arguments.add("imageVector = Icons.Filled.Image")
        }
    }
    arguments.add("contentDescription = $descriptionExpr")
    arguments.addAll(composeModifierArgument(node, ctx, includeClick = true))
    val scale = composeCatalogKey(node.composeFirstText("contentScale", "scaleType") ?: "crop")
    val scaleExpr =
        when (scale) {
            "fit", "inside" -> "ContentScale.Fit"
            "fillbounds", "fill" -> "ContentScale.FillBounds"
            "fillwidth" -> "ContentScale.FillWidth"
            "fillheight" -> "ContentScale.FillHeight"
            "none" -> "ContentScale.None"
            else -> "ContentScale.Crop"
        }
    ctx.imports.add("androidx.compose.ui.layout.ContentScale")
    arguments.add("contentScale = $scaleExpr")
    val tint = composeColorExpr(node, ctx, "tint", "color")
    if (tint != null) {
        ctx.imports.add("androidx.compose.ui.graphics.ColorFilter")
        arguments.add("colorFilter = ColorFilter.tint($tint)")
    }
    return composeCallLines(level, "Image", arguments)
}

/** Placeholder box for remote images, which need an image loading library. */
internal fun emitComposeRemoteImagePlaceholder(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
    description: String?,
): List<String> {
    ctx.imports.add("androidx.compose.foundation.background")
    ctx.imports.add("androidx.compose.foundation.layout.Box")
    ctx.imports.add("androidx.compose.material3.MaterialTheme")
    ctx.imports.add("androidx.compose.material3.Text")
    val base = listOf("background(MaterialTheme.colorScheme.surfaceVariant)")
    val arguments = mutableListOf<String>()
    arguments.addAll(composeModifierArgument(node, ctx, base))
    composeBoxAlignmentExpr(node, ctx)?.let { arguments.add("contentAlignment = $it") }
    val label = description ?: node.composeFirstText("label") ?: "Image"
    val content =
        composeCallLines(
            level + 1,
            "Text",
            listOf("text = " + composeKotlinStringLiteral(label)),
        )
    return composeCallLines(level, "Box", arguments, content)
}

/** Emits a Material icon, optionally as an icon button. */
internal fun emitComposeIcon(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    val icon = node.composeFirstText("icon", "name", "src") ?: "info"
    val description = node.composeFirstText("contentDescription", "label")
    val tint = composeColorExpr(node, ctx, "tint", "color")
    val click = composeClickLambda(node, ctx)
    if (click != null) {
        ctx.imports.add("androidx.compose.material3.IconButton")
        val arguments = mutableListOf<String>()
        arguments.add("onClick = $click")
        arguments.addAll(composeModifierArgument(node, ctx))
        if (node.prop("enabled") != null) {
            arguments.add("enabled = " + composeBoolExpr(node, ctx, "enabled", true))
        }
        val content = composeIconLines(icon, description, ctx, level + 1, tint)
        return composeCallLines(level, "IconButton", arguments, content)
    }
    val lines = composeIconLines(icon, description, ctx, level, tint)
    val modifier = composeModifierExpr(node, ctx) ?: return lines
    return composeIconWithModifier(icon, description, tint, modifier, ctx, level)
}

/** Icon lines carrying an explicit modifier argument. */
internal fun composeIconWithModifier(
    icon: String,
    description: String?,
    tint: String?,
    modifier: String,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    ctx.imports.add("androidx.compose.material3.Icon")
    val expression = composeIconExpression(icon)
    val arguments = mutableListOf<String>()
    if (expression != null) {
        ctx.imports.add("androidx.compose.material.icons.Icons")
        ctx.imports.add("androidx.compose.material.icons.filled." + expression.substringAfterLast('.'))
        arguments.add("imageVector = $expression")
    } else {
        ctx.imports.add("androidx.compose.material.icons.Icons")
        ctx.imports.add("androidx.compose.material.icons.filled.Info")
        arguments.add("imageVector = Icons.Filled.Info")
    }
    val descriptionExpr = if (description == null) "null" else composeKotlinStringLiteral(description)
    arguments.add("contentDescription = $descriptionExpr")
    arguments.add("modifier = $modifier")
    if (tint != null) arguments.add("tint = $tint")
    return composeCallLines(level, "Icon", arguments)
}

/** Emits a circular avatar with an image or initials. */
internal fun emitComposeAvatar(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    val src = node.composeFirstText("src", "image")
    val size = node.composeNumberProp("size") ?: node.composeNumberProp("width") ?: 40.0
    ctx.imports.add("androidx.compose.foundation.background")
    ctx.imports.add("androidx.compose.foundation.layout.Box")
    ctx.imports.add("androidx.compose.foundation.layout.size")
    ctx.imports.add("androidx.compose.foundation.shape.CircleShape")
    ctx.imports.add("androidx.compose.material3.MaterialTheme")
    ctx.imports.add("androidx.compose.ui.Alignment")
    ctx.imports.add("androidx.compose.ui.Modifier")
    ctx.imports.add("androidx.compose.ui.draw.clip")
    ctx.imports.add("androidx.compose.ui.unit.dp")
    val background = composeColorExpr(node, ctx, "background") ?: "MaterialTheme.colorScheme.primaryContainer"
    val base =
        listOf(
            "size(" + composeFormatNumber(size) + ".dp)",
            "clip(CircleShape)",
            "background($background)",
        )
    val arguments = mutableListOf<String>()
    arguments.addAll(composeModifierArgument(node, ctx, base, includeClick = true))
    arguments.add("contentAlignment = Alignment.Center")
    val content = mutableListOf<String>()
    if (src != null && !composeIsRemoteSource(src)) {
        val imageNode =
            MtNode(
                node.id,
                "Image",
                node.props.filter { it.name in setOf("src", "contentDescription") } +
                    MtProp("fillMaxWidth", MtValue.Bool(true)) +
                    MtProp("fillMaxHeight", MtValue.Bool(true)),
            )
        content.addAll(emitComposeImage(imageNode, ctx, level + 1))
    } else {
        ctx.imports.add("androidx.compose.material3.Text")
        val initials = composeAvatarInitials(node)
        val color = composeColorExpr(node, ctx, "color") ?: "MaterialTheme.colorScheme.onPrimaryContainer"
        val fontSize = composeSpExpr(node, ctx, "fontSize")
        val textArguments =
            mutableListOf(
                "text = " + composeKotlinStringLiteral(initials),
                "color = $color",
            )
        if (fontSize != null) textArguments.add("fontSize = $fontSize")
        content.addAll(composeCallLines(level + 1, "Text", textArguments))
    }
    return composeCallLines(level, "Box", arguments, content)
}

/** Initials shown inside an avatar without an image. */
internal fun composeAvatarInitials(node: MtNode): String {
    val text = node.composeFirstText("text", "label", "name", "contentDescription") ?: return "?"
    val words = composeNameWords(text)
    if (words.isEmpty()) return "?"
    return words.take(2).joinToString("") { it.first().uppercase() }
}

/** Emits a badge, optionally overlaid on slotted content. */
internal fun emitComposeBadge(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    val children = node.composeSlotChildren("content")
    val count = node.composeNumberProp("count")?.toInt()
    val text = node.composeFirstText("text", "label")
    val badgeArguments = mutableListOf<String>()
    val background = composeColorExpr(node, ctx, "background")
    if (background != null) {
        ctx.imports.add("androidx.compose.material3.BadgeDefaults")
        badgeArguments.add("containerColor = $background")
    }
    val contentColor = composeColorExpr(node, ctx, "color")
    if (contentColor != null) {
        ctx.imports.add("androidx.compose.material3.BadgeDefaults")
        badgeArguments.add("contentColor = $contentColor")
    }
    ctx.imports.add("androidx.compose.material3.Badge")
    val badgeContent =
        when {
            count != null && count > 0 -> {
                ctx.imports.add("androidx.compose.material3.Text")
                val shown = if (count > 99) "99+" else count.toString()
                composeCallLines(
                    level + if (children.isEmpty()) 1 else 2,
                    "Text",
                    listOf(
                        "text = " + composeKotlinStringLiteral(shown),
                    ),
                )
            }

            text != null -> {
                ctx.imports.add("androidx.compose.material3.Text")
                composeCallLines(
                    level + if (children.isEmpty()) 1 else 2,
                    "Text",
                    listOf("text = " + composeTextExpr(node, ctx, "text", "label")),
                )
            }

            else -> {
                emptyList()
            }
        }
    if (children.isEmpty()) {
        val arguments = badgeArguments + composeModifierArgument(node, ctx)
        return composeCallLines(level, "Badge", arguments, badgeContent)
    }
    ctx.imports.add("androidx.compose.material3.BadgedBox")
    val arguments = mutableListOf<String>()
    arguments.add("badge = {")
    arguments.addAll(composeCallLines(level + 2, "Badge", badgeArguments, badgeContent).map { "    $it" })
    arguments.add("}")
    arguments.addAll(composeModifierArgument(node, ctx))
    return composeCallLines(
        level,
        "BadgedBox",
        arguments,
        emitComposeChildList(children, ctx, level + 1),
    )
}

/** Emits linear or circular progress, determinate or indeterminate. */
internal fun emitComposeProgress(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    val circular = composeCatalogKey(node.composeFirstText("variant", "shape") ?: "") == "circular"
    val composable = if (circular) "CircularProgressIndicator" else "LinearProgressIndicator"
    ctx.imports.add("androidx.compose.material3.$composable")
    val arguments = mutableListOf<String>()
    val indeterminate = node.composeBoolProp("indeterminate") == true || node.prop("value") == null
    if (!indeterminate) {
        val value = node.composeNumberProp("value")
        val min = node.composeNumberProp("min") ?: 0.0
        val max = node.composeNumberProp("max") ?: 1.0
        val binding = node.prop("value") as? MtValue.Binding
        val progress =
            when {
                binding != null -> {
                    val raw = composeBindingExpr(binding.path, ctx)
                    if (min == 0.0 && max == 1.0) {
                        raw
                    } else {
                        "(($raw - " + composeFloatLiteral(min) + ") / " +
                            composeFloatLiteral(max - min) + ").coerceIn(0f, 1f)"
                    }
                }

                value != null -> {
                    val fraction = if (max > min) (value - min) / (max - min) else 0.0
                    composeFloatLiteral(fraction.coerceIn(0.0, 1.0))
                }

                else -> {
                    "0f"
                }
            }
        arguments.add("progress = { $progress }")
    }
    arguments.addAll(composeModifierArgument(node, ctx))
    val color = composeColorExpr(node, ctx, "color")
    if (color != null) arguments.add("color = $color")
    val track = composeColorExpr(node, ctx, "background")
    if (track != null) arguments.add("trackColor = $track")
    val stroke = composeDpExpr(node, ctx, "strokeWidth", "thickness")
    if (stroke != null && circular) arguments.add("strokeWidth = $stroke")
    return composeCallLines(level, composable, arguments)
}

/** Emits a chip in the requested variant and selection state. */
internal fun emitComposeChip(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    val variant = composeCatalogKey(node.composeFirstText("variant") ?: "filter")
    val composable =
        when (variant) {
            "assist" -> "AssistChip"
            "input" -> "InputChip"
            "suggestion" -> "SuggestionChip"
            else -> "FilterChip"
        }
    ctx.imports.add("androidx.compose.material3.$composable")
    ctx.imports.add("androidx.compose.material3.Text")
    val lines = mutableListOf<String>()
    val binding =
        node.prop("checked") as? MtValue.Binding
            ?: node.prop("selected") as? MtValue.Binding
    val selectedExpr: String
    val onClickExpr: String
    val click = composeClickLambda(node, ctx)
    when {
        binding != null -> {
            selectedExpr = composeBindingExpr(binding.path, ctx)
            val callback = composeChangeCallbackName(node, "selected")
            onClickExpr =
                if (ctx.hasCallbacks) {
                    "{ callbacks.$callback(!$selectedExpr) }"
                } else {
                    click ?: "{ }"
                }
        }

        composable == "FilterChip" || composable == "InputChip" -> {
            val initial = node.composeBoolProp("checked") ?: node.composeBoolProp("selected") ?: false
            val local = composeLocalState(node, ctx, level, "selected", initial.toString(), lines)
            selectedExpr = local
            onClickExpr = click ?: "{ $local = !$local }"
        }

        else -> {
            selectedExpr = "false"
            onClickExpr = click ?: "{ }"
        }
    }
    val arguments = mutableListOf<String>()
    if (composable == "FilterChip" || composable == "InputChip") {
        arguments.add("selected = $selectedExpr")
    }
    arguments.add("onClick = $onClickExpr")
    val labelExpr = composeTextExpr(node, ctx, "label", "text", default = "Chip")
    arguments.add("label = { Text(text = $labelExpr) }")
    arguments.addAll(composeModifierArgument(node, ctx))
    if (node.prop("enabled") != null) {
        arguments.add("enabled = " + composeBoolExpr(node, ctx, "enabled", true))
    }
    composeShapeExpr(node, ctx)?.let { arguments.add("shape = $it") }
    val icon = node.composeFirstText("icon", "leadingIcon")
    if (icon != null) {
        val iconLines = composeIconLines(icon, null, ctx, 0)
        val parameter = if (composable == "InputChip") "avatar" else "leadingIcon"
        arguments.add(parameter + " = { " + iconLines.joinToString(" ") { it.trim() } + " }")
    }
    val trailing = node.composeFirstText("trailingIcon")
    if (trailing != null && composable in setOf("InputChip", "FilterChip")) {
        val iconLines = composeIconLines(trailing, null, ctx, 0)
        arguments.add("trailingIcon = { " + iconLines.joinToString(" ") { it.trim() } + " }")
    }
    lines.addAll(composeCallLines(level, composable, arguments))
    return lines
}

/** Emits a floating action button, extended when it carries a label. */
internal fun emitComposeFab(
    node: MtNode,
    ctx: ComposeEmitContext,
    level: Int,
): List<String> {
    val label = node.composeFirstText("label", "text")
    val variant = composeCatalogKey(node.composeFirstText("variant") ?: "")
    val composable =
        when {
            label != null -> "ExtendedFloatingActionButton"
            variant == "small" -> "SmallFloatingActionButton"
            variant == "large" -> "LargeFloatingActionButton"
            else -> "FloatingActionButton"
        }
    ctx.imports.add("androidx.compose.material3.$composable")
    val arguments = mutableListOf<String>()
    val click = composeClickLambda(node, ctx) ?: "{ }"
    if (composable == "ExtendedFloatingActionButton") {
        val icon = node.composeFirstText("icon") ?: "add"
        val iconLines = composeIconLines(icon, null, ctx, 0)
        arguments.add("icon = { " + iconLines.joinToString(" ") { it.trim() } + " }")
        ctx.imports.add("androidx.compose.material3.Text")
        arguments.add(
            "text = { Text(text = " + composeTextExpr(node, ctx, "label", "text") + ") }",
        )
        arguments.add("onClick = $click")
        arguments.addAll(composeModifierArgument(node, ctx))
        composeShapeExpr(node, ctx)?.let { arguments.add("shape = $it") }
        val background = composeColorExpr(node, ctx, "background")
        if (background != null) arguments.add("containerColor = $background")
        val contentColor = composeColorExpr(node, ctx, "color")
        if (contentColor != null) arguments.add("contentColor = $contentColor")
        return composeCallLines(level, composable, arguments)
    }
    arguments.add("onClick = $click")
    arguments.addAll(composeModifierArgument(node, ctx))
    composeShapeExpr(node, ctx)?.let { arguments.add("shape = $it") }
    val background = composeColorExpr(node, ctx, "background")
    if (background != null) arguments.add("containerColor = $background")
    val contentColor = composeColorExpr(node, ctx, "color")
    if (contentColor != null) arguments.add("contentColor = $contentColor")
    val elevation = node.composeNumberProp("elevation")
    if (elevation != null) {
        ctx.imports.add("androidx.compose.material3.FloatingActionButtonDefaults")
        ctx.imports.add("androidx.compose.ui.unit.dp")
        arguments.add(
            "elevation = FloatingActionButtonDefaults.elevation(defaultElevation = " +
                composeFormatNumber(elevation) + ".dp)",
        )
    }
    val children = node.composeSlotChildren("content")
    val content =
        if (children.isNotEmpty()) {
            emitComposeChildList(children, ctx, level + 1)
        } else {
            val icon = node.composeFirstText("icon") ?: "add"
            composeIconLines(
                icon,
                node.composeFirstText("contentDescription", "label"),
                ctx,
                level + 1,
            )
        }
    return composeCallLines(level, composable, arguments, content)
}
