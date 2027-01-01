package dev.rotalex.lutter.editor

/**
 * Human labels for property and modifier argument keys.
 *
 * The document keeps the programmer spelling (`contentDescription`, `fillMaxWidth`); that
 * spelling is the JSON truth and never changes. What a person reads in the inspector is a
 * different job: known keys get a plain-words label, unknown keys are split at camel-case
 * boundaries so a plugin property still reads as words instead of code. The raw key stays
 * visible as secondary text in the UI, so nothing is hidden from whoever needs the exact name.
 */
internal fun friendlyLabel(key: String): String {
    KNOWN_LABELS[key]?.let { return it }
    val words = splitKeyWords(key)
    if (words.isEmpty()) return key
    return words
        .mapIndexed { index, word ->
            if (index == 0) word.replaceFirstChar { it.uppercaseChar() } else word.lowercase()
        }.joinToString(" ")
}

/**
 * Plain-words label for one choice entry (`FillBounds`, `SpaceBetween`, `TopStart`).
 *
 * The entry name is what the document writes and never changes; this is only what a person
 * reads while picking. Known entries say what they do, unknown ones split at camel-case
 * boundaries, so a plugin enum still reads as words. Callers keep the raw name available
 * beside the label where the exact spelling matters.
 */
internal fun friendlyChoiceLabel(entry: String): String =
    KNOWN_CHOICE_LABELS[entry] ?: friendlyLabel(entry)

private val KNOWN_CHOICE_LABELS: Map<String, String> =
    mapOf(
        "Crop" to "Crop to fill",
        "Fit" to "Fit inside",
        "FillBounds" to "Stretch to fill",
        "FillWidth" to "Fill the width",
        "FillHeight" to "Fill the height",
        "Inside" to "Inside, never larger",
        "None" to "None",
        "Start" to "Start",
        "End" to "End",
        "Center" to "Center",
        "Top" to "Top",
        "Bottom" to "Bottom",
        "TopStart" to "Top start",
        "TopCenter" to "Top center",
        "TopEnd" to "Top end",
        "CenterStart" to "Center start",
        "CenterEnd" to "Center end",
        "BottomStart" to "Bottom start",
        "BottomCenter" to "Bottom center",
        "BottomEnd" to "Bottom end",
        "SpaceBetween" to "Space between",
        "SpaceAround" to "Space around",
        "SpaceEvenly" to "Space evenly",
        "SpaceBetweenOrCenter" to "Space between or center",
        "Justify" to "Justified",
        "Left" to "Left",
        "Right" to "Right",
        "Thin" to "Thin",
        "ExtraLight" to "Extra light",
        "Light" to "Light",
        "Normal" to "Normal",
        "Medium" to "Medium",
        "SemiBold" to "Semi bold",
        "Bold" to "Bold",
        "ExtraBold" to "Extra bold",
        "Black" to "Black",
        "Text" to "Text",
        "Number" to "Number",
        "Decimal" to "Decimal number",
        "Phone" to "Phone",
        "Email" to "Email",
        "Password" to "Password",
        "Uri" to "Link",
        "Unspecified" to "Not specified",
        "Ellipsis" to "Cut with …",
        "Clip" to "Cut off",
        "Visible" to "Shown",
        "Hidden" to "Hidden",
        "Wrap" to "Wrap",
        "NoWrap" to "Do not wrap",
    )

/** Plain-words name for a document type tag; the tag itself stays the JSON spelling. */
internal fun friendlyTypeLabel(serialTag: String): String =
    when (serialTag) {
        "bool" -> "On / off"
        "i32", "i64" -> "Whole number"
        "f32", "f64" -> "Decimal number"
        "str" -> "Text"
        "color" -> "Colour"
        "dp" -> "Size"
        "sp" -> "Text size"
        "url" -> "Link"
        "list" -> "List"
        "map" -> "Named values"
        "enum" -> "One of a set"
        "object" -> "Grouped values"
        "nullable" -> "May be empty"
        else -> friendlyLabel(serialTag)
    }

private fun splitKeyWords(key: String): List<String> {
    val words = mutableListOf<String>()
    val current = StringBuilder()
    for (index in key.indices) {
        val char = key[index]
        when {
            char == '_' || char == '-' || char == '.' -> {
                if (current.isNotEmpty()) words += current.toString()
                current.clear()
            }

            char.isUpperCase() && current.isNotEmpty() -> {
                val previous = key[index - 1]
                val nextIsLower = index + 1 < key.length && key[index + 1].isLowerCase()
                if (previous.isLowerCase() || previous.isDigit() || nextIsLower) {
                    words += current.toString()
                    current.clear()
                }
                current.append(char.lowercaseChar())
            }

            else -> {
                current.append(char)
            }
        }
    }
    if (current.isNotEmpty()) words += current.toString()
    return words.map { word -> ACRONYMS[word.lowercase()] ?: word }
}

private val ACRONYMS: Map<String, String> =
    mapOf(
        "dp" to "size",
        "sp" to "text size",
        "id" to "id",
        "url" to "link",
        "uri" to "link",
    )

private val KNOWN_LABELS: Map<String, String> =
    mapOf(
        "visible" to "Shown",
        "enabled" to "Enabled",
        "checked" to "On",
        "selected" to "Selected",
        "text" to "Text",
        "title" to "Title",
        "message" to "Message",
        "label" to "Label",
        "placeholder" to "Hint text",
        "contentDescription" to "Description for screen readers",
        "maxLines" to "Maximum lines",
        "minLines" to "Minimum lines",
        "fontSize" to "Text size",
        "fontWeight" to "Text weight",
        "textAlign" to "Text alignment",
        "color" to "Colour",
        "backgroundColor" to "Background colour",
        "containerColor" to "Background colour",
        "contentColor" to "Content colour",
        "width" to "Width",
        "height" to "Height",
        "size" to "Size",
        "padding" to "Inner spacing",
        "horizontalPadding" to "Side inner spacing",
        "verticalPadding" to "Top and bottom inner spacing",
        "spacing" to "Space between items",
        "arrangement" to "How items are spread",
        "alignment" to "Alignment",
        "horizontalAlignment" to "Sideways alignment",
        "verticalAlignment" to "Up-down alignment",
        "contentAlignment" to "Content alignment",
        "shape" to "Corner shape",
        "elevation" to "Shadow height",
        "alpha" to "Opacity",
        "rotation" to "Rotation",
        "scale" to "Scale",
        "weight" to "Share of the space",
        "aspectRatio" to "Width-to-height ratio",
        "fillMaxWidth" to "Fill the width",
        "fillMaxHeight" to "Fill the height",
        "fillMaxSize" to "Fill all the space",
        "wrapContentWidth" to "Only as wide as needed",
        "wrapContentHeight" to "Only as tall as needed",
        "clickable" to "Tappable",
        "scrollable" to "Scrollable",
        "focusable" to "Can take focus",
        "semantics" to "Accessibility meaning",
        "testTag" to "Test name",
        "initialValue" to "Starting value",
        "value" to "Value",
        "min" to "Minimum",
        "max" to "Maximum",
        "steps" to "Steps",
        "progress" to "Progress",
        "icon" to "Icon",
        "image" to "Image",
        "route" to "Page",
        "destination" to "Goes to",
        "target" to "What it changes",
        "onClick" to "When tapped",
        "onDismiss" to "When dismissed",
        "onValueChange" to "When the value changes",
        "onCheckedChange" to "When switched",
        "dismissible" to "Can be dismissed",
        "expanded" to "Open",
        "readOnly" to "Read only",
        "singleLine" to "One line only",
        "keyboardType" to "Keyboard kind",
        "visualTransformation" to "How the text is shown",
        "supportingText" to "Helper text",
        "errorText" to "Error text",
        "isError" to "Show as error",
        "leadingIcon" to "Icon at the start",
        "trailingIcon" to "Icon at the end",
        "prefix" to "Text before",
        "suffix" to "Text after",
    )
