/**
 * Infrastructure tests for the deepening Compose emitters.
 */
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Literal, name and formatting infrastructure tests. */
class DeepComposeCoreTest {
    /** String literals escape quotes, dollars and newlines. */
    @Test
    fun stringLiteralEscapes() {
        assertEquals("\"a\\\"b\\\$c\\nd\"", deepStringLiteral("a\"b\$c\nd"))
        assertEquals("\"plain\"", deepStringLiteral("plain"))
    }

    /** Float literals keep the f suffix and avoid scientific notation. */
    @Test
    fun floatLiteralFormats() {
        assertEquals("2f", deepFloatLiteral(2f))
        assertEquals("0.5f", deepFloatLiteral(0.5f))
        assertEquals("Float.NaN", deepFloatLiteral(Float.NaN))
    }

    /** Dp and sp literals trim whole values. */
    @Test
    fun dimensionLiterals() {
        assertEquals("16.dp", deepDpLiteral(16f))
        assertEquals("1.5.dp", deepDpLiteral(1.5f))
        assertEquals("14.sp", deepSpLiteral(14f))
    }

    /** Hex colors expand to ARGB color expressions. */
    @Test
    fun colorLiteralExpands() {
        assertEquals("Color(0xFFFF0000)", deepColorLiteral("#F00"))
        assertEquals("Color(0xFF112233)", deepColorLiteral("#112233"))
        assertEquals("Color(0x80112233)", deepColorLiteral("#80112233"))
        assertEquals("Color.Unspecified", deepColorLiteral("#xyz"))
    }

    /** Short calls stay on one line and long calls wrap. */
    @Test
    fun formatCallWraps() {
        assertEquals("Text(text = \"Hi\")", deepFormatCall("Text", listOf("text = \"Hi\"")))
        val wrapped =
            deepFormatCall(
                "Button",
                listOf("onClick = onSaveClick", "modifier = Modifier.fillMaxWidth().padding(16.dp)"),
                "Text(\"Save\")",
                DeepEmitOptions(maxLineWidth = 40),
            )
        assertTrue(wrapped.contains("onClick = onSaveClick,"))
        assertTrue(wrapped.endsWith("}"))
    }

    /** Indent and dedent round trip. */
    @Test
    fun indentRoundTrip() {
        val code = "Column {\n    Text(\"A\")\n}"
        assertEquals(code, deepDedentLines(deepIndentLines(code, 4)))
    }

    /** Semantics modifiers carry role and descriptions. */
    @Test
    fun semanticsModifierBuilds() {
        val code =
            deepSemanticsModifier(
                mergeDescendants = true,
                role = "Button",
                contentDescription = "Save",
            )
        assertTrue(code.contains("mergeDescendants = true"))
        assertTrue(code.contains("role = Role.Button"))
        assertTrue(code.contains("contentDescription = \"Save\""))
        assertEquals("", deepSemanticsModifier(mergeDescendants = false))
    }

    /** Snippets merge imports and diagnostics. */
    @Test
    fun snippetMerges() {
        val first = DeepSnippet("Text(\"A\")", setOf("a.B"))
        val second = DeepSnippet("Text(\"B\")", setOf("c.D"))
        val merged = first.mergedWith(second)
        assertEquals(setOf("a.B", "c.D"), merged.imports)
        assertTrue(merged.isValid)
    }
}

/** Identifier sanitization tests. */
class DeepComposeNamesTest {
    /** Hard keywords are suffixed or backtick escaped. */
    @Test
    fun keywordsHandled() {
        assertEquals("class_", deepSanitizeIdentifier("class"))
        assertEquals("`class`", deepSanitizeIdentifier("class", escapeKeywords = true))
        assertTrue(deepIsKotlinHardKeyword("when"))
        assertFalse(deepIsValidKotlinIdentifier("when"))
    }

    /** Labels fold to camel, Pascal, snake and kebab case. */
    @Test
    fun caseConversions() {
        assertEquals("userName", deepToCamelCase("user name"))
        assertEquals("UserName", deepToPascalCase("user_name"))
        assertEquals("user_name", deepToSnakeCase("userName"))
        assertEquals("user-name", deepToKebabCase("userName"))
        assertEquals("USER_NAME", deepToScreamingSnakeCase("userName"))
    }

    /** Leading digits and empty labels get safe fallbacks. */
    @Test
    fun sanitizeFallbacks() {
        assertEquals("_2fa", deepSanitizeIdentifier("2fa"))
        assertEquals("value", deepSanitizeIdentifier("!!!"))
        assertEquals("Component", deepSanitizeComposableName(""))
    }

    /** Duplicate names gain numeric suffixes deterministically. */
    @Test
    fun dedupeNames() {
        assertEquals(
            listOf("item", "item2", "other", "item3"),
            deepDedupeNames(listOf("item", "item", "other", "item")),
        )
    }

    /** Callback and test tag names derive from labels. */
    @Test
    fun derivedNames() {
        assertEquals("onCheckedChange", deepChangeCallbackName("checked"))
        assertEquals("onSaveNowClick", deepClickCallbackName("save now"))
        assertEquals("save-button-main", deepTestTag("SaveButton", "main"))
        assertEquals("Icons.Filled.ArrowBack", deepIconExpression("ic_arrow_back"))
    }

    /** Package names sanitize segment by segment. */
    @Test
    fun packageSanitized() {
        assertEquals("com.example.myapp", deepSanitizePackageName("com.example.My App"))
        assertEquals("UserCard.kt", deepComponentFileName("user card"))
    }
}

/** Import optimization tests. */
class DeepComposeImportsTest {
    /** Imports sort by group then path and dedupe. */
    @Test
    fun sortImports() {
        val sorted =
            deepSortImports(
                listOf(
                    "kotlin.math.max",
                    "androidx.compose.material3.Text",
                    "androidx.compose.material3.Text",
                    "androidx.compose.foundation.layout.Column",
                ),
            )
        assertEquals(
            listOf(
                "androidx.compose.foundation.layout.Column",
                "androidx.compose.material3.Text",
                "kotlin.math.max",
            ),
            sorted,
        )
    }

    /** Conflicting simple names gain qualified aliases. */
    @Test
    fun resolveConflicts() {
        val resolved =
            deepResolveImportConflicts(
                listOf(
                    "androidx.compose.material3.Text",
                    "com.example.ui.Text",
                ),
            )
        assertEquals(2, resolved.size)
        assertTrue(resolved.any { it.alias.isNotEmpty() })
        assertEquals(
            setOf("Text"),
            deepFindImportConflicts(
                listOf("androidx.compose.material3.Text", "com.example.ui.Text"),
            ).keys,
        )
    }

    /** Unused imports drop while used and wildcard imports stay. */
    @Test
    fun removeUnused() {
        val kept =
            deepRemoveUnusedImports(
                listOf(
                    "androidx.compose.material3.Text",
                    "androidx.compose.material3.Button",
                    "androidx.compose.foundation.layout.*",
                ),
                "Text(\"Hi\")",
            )
        assertTrue("androidx.compose.material3.Text" in kept)
        assertFalse("androidx.compose.material3.Button" in kept)
        assertTrue("androidx.compose.foundation.layout.*" in kept)
    }

    /** Wildcards expand to the members used in code. */
    @Test
    fun expandWildcards() {
        val expanded =
            deepExpandWildcardImports(
                listOf("androidx.compose.material3.*"),
                "Text(\"Hi\")",
            )
        assertEquals(listOf("androidx.compose.material3.Text"), expanded)
    }

    /** Well known symbols infer their imports. */
    @Test
    fun inferImports() {
        val inferred = deepInferImports("Modifier.padding(16.dp).fillMaxWidth()")
        assertTrue("androidx.compose.ui.Modifier" in inferred)
        assertTrue("androidx.compose.ui.unit.dp" in inferred)
        assertTrue("androidx.compose.foundation.layout.padding" in inferred)
    }

    /** Symbol scanning ignores string literals. */
    @Test
    fun symbolScanIgnoresStrings() {
        assertFalse(deepSymbolUsedInCode("Button", "Text(\"Button\")"))
        assertTrue(deepSymbolUsedInCode("Button", "Button(onClick = {})"))
    }
}

/** Formatter engine tests. */
class DeepComposeFormatterTest {
    /** Reindentation follows bracket depth. */
    @Test
    fun reindent() {
        val code = "Column {\nText(\"A\")\nRow {\nText(\"B\")\n}\n}"
        val formatted = deepReindentKotlin(code)
        assertTrue(formatted.contains("\n    Text(\"A\")"))
        assertTrue(formatted.contains("\n        Text(\"B\")"))
    }

    /** Top level splitting ignores nested commas. */
    @Test
    fun splitTopLevel() {
        val parts = deepSplitTopLevel("a = f(1, 2), b = \"x,y\", c = 3")
        assertEquals(listOf("a = f(1, 2)", "b = \"x,y\"", "c = 3"), parts)
    }

    /** Long calls wrap one argument per line with a trailing comma. */
    @Test
    fun wrapCall() {
        val wrapped =
            deepWrapCall(
                "Button(onClick = onSaveClick, enabled = true, modifier = Modifier.fillMaxWidth())",
                DeepEmitOptions(maxLineWidth = 40),
            )
        assertTrue(wrapped.contains("onClick = onSaveClick,"))
        assertTrue(wrapped.contains("modifier = Modifier.fillMaxWidth(),"))
    }

    /** Blank line runs collapse and trailing spaces trim. */
    @Test
    fun normalizeBlankLines() {
        assertEquals("a\n\nb", deepNormalizeBlankLines("\n\na  \n\n\n\nb\n\n"))
        assertEquals("a\n", deepEnsureFinalNewline("a\n\n"))
    }

    /** Whole files get package, sorted imports and a final newline. */
    @Test
    fun formatFile() {
        val file =
            deepFormatKotlinFile(
                "com.example",
                listOf("androidx.compose.material3.Text"),
                "fun A() {\nText(\"Hi\")\n}",
            )
        assertTrue(file.startsWith("package com.example\n\nimport androidx.compose.material3.Text\n"))
        assertTrue(file.endsWith("\n"))
    }

    /** Composable wrapping adds the annotation and indents the body. */
    @Test
    fun wrapInComposable() {
        val code = deepWrapInComposable("HomeScreen", listOf("title: String"), "Text(title)")
        assertTrue(code.startsWith("@Composable\nfun HomeScreen(title: String) {"))
        assertTrue(code.contains("\n    Text(title)\n}"))
    }
}

/** Resource, ordering and golden infrastructure tests. */
class DeepComposeResourcesOrderingGoldenTest {
    /** Resource references parse in every supported form. */
    @Test
    fun parseResourceRefs() {
        assertEquals("string", deepParseResourceRef("@string/app_name")?.type)
        assertEquals(true, deepParseResourceRef("@+id/button_save")?.createsId)
        assertEquals("logo", deepParseResourceRef("R.drawable.logo")?.name)
        assertEquals(null, deepParseResourceRef("plain text"))
    }

    /** Resource references resolve to Compose resource calls. */
    @Test
    fun resolveResources() {
        assertEquals("stringResource(R.string.app_name)", deepResolveResourceExpression("@string/app_name"))
        assertEquals("painterResource(R.drawable.logo)", deepResolveResourceExpression("@drawable/logo"))
        assertEquals("\"literal\"", deepResolveTextExpression("literal"))
        assertEquals("MaterialTheme.colorScheme.primary", deepResolveColorExpression("primary"))
    }

    /** Malformed references produce diagnostics. */
    @Test
    fun validateResources() {
        val diagnostics = deepValidateResourceRefs(listOf("@string/ok", "@bogus/thing", "@string"))
        assertTrue(diagnostics.any { it.code == "resource.unknownType" })
        assertTrue(diagnostics.any { it.code == "resource.malformed" })
    }

    /** Named arguments sort into canonical property order. */
    @Test
    fun sortNamedArguments() {
        val sorted =
            deepSortNamedArguments(
                listOf("modifier = Modifier", "text = \"Hi\"", "enabled = true"),
            )
        assertEquals("text", sorted.first().substringBefore(" ="))
        assertEquals("modifier", sorted.last().substringBefore(" ="))
    }

    /** Topological order puts dependencies first and breaks cycles. */
    @Test
    fun topologicalOrder() {
        val ordered =
            deepTopologicalOrder(
                mapOf("Screen" to setOf("Card"), "Card" to setOf("Text"), "Text" to emptySet()),
            )
        assertEquals(listOf("Text", "Card", "Screen"), ordered)
        val cyclic = deepTopologicalOrder(mapOf("A" to setOf("B"), "B" to setOf("A")))
        assertEquals(setOf("A", "B"), cyclic.toSet())
    }

    /** Golden comparison reports the first differing line and a diff. */
    @Test
    fun goldenCompare() {
        assertTrue(deepCompareGolden("a\nb", "a\nb\n").matches)
        val result = deepCompareGolden("a\nb\nc", "a\nx\nc")
        assertFalse(result.matches)
        assertEquals(2, result.firstDifferentLine)
        assertTrue(result.diff.contains("-b"))
        assertTrue(result.diff.contains("+x"))
    }

    /** Golden files round trip through render and parse. */
    @Test
    fun goldenFileRoundTrip() {
        val rendered = deepRenderGoldenFile("Button", "Button(onClick = {})")
        assertEquals("Button(onClick = {})", deepParseGoldenFile(rendered))
        assertTrue(deepContainsInOrder("a\nb\nc", "a\nc"))
        assertFalse(deepContainsInOrder("a\nb", "b\na"))
    }
}

/** State, semantics, preview, theme and modifier infrastructure tests. */
class DeepComposeStateThemeTest {
    /** State specs emit saveable declarations and callbacks. */
    @Test
    fun stateSpecDeclaration() {
        val spec = DeepStateSpec("checked", "Boolean", "false")
        assertEquals(
            "var checked by rememberSaveable { mutableStateOf(false) }",
            spec.declaration(),
        )
        assertEquals("onCheckedChange", spec.callbackName)
        assertEquals(
            listOf("checked: Boolean", "onCheckedChange: (Boolean) -> Unit"),
            spec.parameters(),
        )
    }

    /** Effect emitters wrap bodies with their keys. */
    @Test
    fun effectEmitters() {
        assertTrue(deepEmitLaunchedEffect(listOf("id"), "load(id)").code.startsWith("LaunchedEffect(id) {"))
        assertTrue(deepEmitDerivedState("fullName", "String", "first + last").code.contains("derivedStateOf"))
        assertTrue(
            deepEmitStateHolder(
                "FormState",
                listOf(
                    DeepStateSpec(
                        "name",
                        "String",
                        "\"\"",
                    ),
                ),
            ).code.contains("class FormState"),
        )
    }

    /** Semantics specs emit role, merge and test tag modifiers. */
    @Test
    fun semanticsSpecEmits() {
        val spec =
            DeepSemanticsSpec(
                role = "switch",
                stateDescription = "On",
                mergeDescendants = true,
                testTag = "wifi-switch",
            )
        val code = spec.emitModifier()
        assertTrue(code.contains("role = Role.Switch"))
        assertTrue(code.contains("testTag(\"wifi-switch\")"))
        assertTrue(spec.validate("Switch").isEmpty())
        assertEquals("65 percent", deepProgressStateDescription(0.65f))
    }

    /** Preview variants emit annotations and functions. */
    @Test
    fun previewEmits() {
        val variant = DeepPreviewVariant("Dark", darkMode = true, fontScale = 1.3f)
        assertTrue(variant.annotation().contains("UI_MODE_NIGHT_YES"))
        val previews = deepEmitPreviews("Button", "Text(\"Save\")")
        assertTrue(previews.code.contains("ButtonLightPreview"))
        assertTrue(previews.code.contains("ButtonDarkPreview"))
        assertTrue(deepValidatePreviewVariants(listOf(DeepPreviewVariant("X", device = "nope"))).isNotEmpty())
    }

    /** Color schemes emit known roles in canonical order. */
    @Test
    fun colorSchemeEmits() {
        val scheme =
            deepEmitColorScheme(
                "appLight",
                dark = false,
                mapOf("surface" to "#FFFFFF", "primary" to "#6750A4", "bogus" to "#000000"),
            )
        assertTrue(scheme.code.indexOf("primary") < scheme.code.indexOf("surface"))
        assertTrue(scheme.diagnostics.any { it.code == "theme.unknownColorRole" })
        assertEquals("MaterialTheme.colorScheme.primary", deepThemeRoleExpression("primary"))
        assertEquals("MaterialTheme.typography.bodyLarge", deepTypographyExpression("nope"))
    }

    /** Theme wrapper selects schemes and supports dynamic color. */
    @Test
    fun themeWrapperEmits() {
        val wrapper = deepEmitThemeWrapper("AppTheme", "appLight", "appDark", dynamicColor = true)
        assertTrue(wrapper.code.contains("dynamicDarkColorScheme(context)"))
        assertTrue(wrapper.code.contains("fun AppTheme("))
    }

    /** Modifier builder orders layout before draw before input. */
    @Test
    fun modifierBuilderOrders() {
        val chain =
            DeepModifierBuilder()
                .clickable("onSaveClick")
                .background("MaterialTheme.colorScheme.primary")
                .padding(16f)
                .fillMaxWidth()
                .build()
        assertTrue(chain.indexOf("fillMaxWidth") < chain.indexOf("padding"))
        assertTrue(chain.indexOf("padding") < chain.indexOf("background"))
        assertTrue(chain.indexOf("background") < chain.indexOf("clickable"))
        assertEquals(
            listOf("fillMaxWidth()", "padding(16.dp)"),
            deepParseModifierChain("Modifier.fillMaxWidth().padding(16.dp)"),
        )
    }

    /** Modifier validation reports duplicates. */
    @Test
    fun modifierValidation() {
        val builder = DeepModifierBuilder().testTag("a").testTag("b")
        assertTrue(builder.validate("Card").any { it.code == "modifier.duplicateTestTag" })
    }

    /** The catalog covers every emitter with lookup and search. */
    @Test
    fun catalogCovers() {
        assertTrue(deepComposeCatalog.size >= 90)
        assertEquals("Button", deepComposeCatalogEntry("button")?.name)
        assertTrue(deepComposeStatefulComponents().any { it.name == "Switch" })
        assertTrue(deepComposeComponentsWithRole("button").any { it.name == "Button" })
        assertTrue(deepComposeCatalogSearch("checked").any { it.name == "Checkbox" })
        assertTrue(deepComposeCatalogByCategory().containsKey("Buttons"))
    }
}
