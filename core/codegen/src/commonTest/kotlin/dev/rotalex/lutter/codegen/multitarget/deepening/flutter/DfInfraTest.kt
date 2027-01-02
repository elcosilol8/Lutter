package dev.rotalex.lutter.codegen.multitarget.deepening.flutter

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Golden and unit tests for the deepening infrastructure of this target.
 */
class DfInfraTest {
    @Test
    fun typeMappingScalars() {
        assertEquals("String", DfTypes.map("string"))
        assertEquals("int", DfTypes.map("int"))
        assertEquals("bool", DfTypes.map("bool"))
        assertEquals("Color", DfTypes.map("color"))
    }

    @Test
    fun typeMappingGenerics() {
        assertEquals("List<String>", DfTypes.map("list<string>"))
        assertEquals("List<int>", DfTypes.map("int[]"))
        assertEquals("Map<String, int>", DfTypes.map("map<string, int>"))
        assertEquals("String?", DfTypes.map("string?"))
    }

    @Test
    fun typeMappingFunction() {
        assertEquals("void Function(String)", DfTypes.map("(string) -> void"))
        assertTrue(DfTypes.isNullable("int?"))
        assertFalse(DfTypes.isNullable("int"))
        assertEquals("string", DfTypes.elementType("list<string>"))
    }

    @Test
    fun typeDefaults() {
        assertEquals("''", DfTypes.defaultLiteral("string"))
        assertEquals("0", DfTypes.defaultLiteral("int"))
        assertEquals("false", DfTypes.defaultLiteral("bool"))
        assertTrue(DfTypes.isConstCapable("string"))
        assertFalse(DfTypes.isConstCapable("date"))
    }

    @Test
    fun namesCaseTransforms() {
        assertEquals("ProfileCard", DfNames.pascalCase("profile-card"))
        assertEquals("profileCard", DfNames.camelCase("profile_card"))
        assertEquals("profile_card", DfNames.snakeCase("ProfileCard"))
        assertEquals("profile-card", DfNames.kebabCase("ProfileCard"))
        assertEquals("PROFILE_CARD", DfNames.constantCase("profileCard"))
    }

    @Test
    fun namesReservedAndFiles() {
        assertTrue(DfNames.isReserved("class"))
        assertFalse(DfNames.isReserved("profile"))
        assertEquals("profile_card.dart", DfNames.fileName("ProfileCard"))
        assertEquals("/", DfNames.routePath("Home"))
        assertEquals("/profile-card", DfNames.routePath("Profile Card"))
    }

    @Test
    fun valuesLiterals() {
        val ctx = DfContext()
        assertEquals("'hello'", DfValues.text(MtValue.Text("hello"), ctx))
        assertEquals("8.0", DfValues.number(MtValue.Number(8.0), ctx))
        assertEquals("true", DfValues.bool(MtValue.Bool(true), ctx))
        assertEquals("Color(0xFF6750A4)", DfValues.color(MtValue.Color(0xFF6750A4L), ctx))
    }

    @Test
    fun valuesBindingsAndTokens() {
        val ctx = DfContext()
        assertEquals("user.name", DfValues.text(MtValue.Binding("user.name"), ctx))
        assertEquals("AppTheme.primary", DfValues.token("primary", ctx))
        assertTrue(DfValues.isBinding(MtValue.Binding("state.count")))
        assertEquals(1.0, DfValues.alpha(MtValue.Color(0xFF000000L)))
    }

    @Test
    fun exprOperators() {
        assertEquals("(count > 0)", DfExpr.transpile("count > 0"))
        assertEquals("(name == 'Ada')", DfExpr.transpile("name == 'Ada'"))
        assertEquals("(a && b)", DfExpr.transpile("a && b"))
        assertEquals("!(visible)", DfExpr.transpile("!visible"))
    }

    @Test
    fun exprFunctions() {
        assertEquals("name.toUpperCase()", DfExpr.transpile("upper(name)"))
        assertEquals("items.length", DfExpr.transpile("length(items)"))
        assertEquals("min(a, b)", DfExpr.transpile("min(a, b)"))
        assertEquals(listOf("upper"), DfExpr.calledFunctions("upper(name)"))
    }

    @Test
    fun exprTernaryAndCoalesce() {
        assertEquals("(ready ? 'yes' : 'no')", DfExpr.transpile("ready ? 'yes' : 'no'"))
        assertEquals("(nickname ?? name)", DfExpr.transpile("nickname ?? name"))
        assertEquals(listOf("count"), DfExpr.references("count + 1"))
        assertTrue(DfExpr.isConstant("1 + 2"))
    }

    @Test
    fun a11yRoles() {
        assertEquals("button", DfA11y.role("button"))
        assertEquals("slider", DfA11y.role("slider"))
        assertEquals(null, DfA11y.role("presentation"))
        assertEquals(null, DfA11y.role("not-a-role"))
    }

    @Test
    fun a11yContrastAndTouch() {
        assertTrue(DfA11y.passesContrast(0xFF000000L, 0xFFFFFFFFL))
        assertFalse(DfA11y.passesContrast(0xFFEEEEEEEL, 0xFFFFFFFFL))
        assertTrue(DfA11y.meetsTouchTarget(48.0, 48.0))
        assertFalse(DfA11y.meetsTouchTarget(24.0, 48.0))
    }

    @Test
    fun importsFeatures() {
        assertTrue(DfImports.featuresForKinds(setOf("Slider")).isNotEmpty())
        assertTrue(DfImports.knownFeatures().isNotEmpty())
        assertTrue(DfImports.knownPackages().isNotEmpty())
        assertEquals(DfImports.dependenciesFor(setOf("unknown-feature")), emptyList())
    }

    @Test
    fun manifestFragment() {
        val manifest = DfImports.pubspecFragment("My App", DfImports.featuresForKinds(setOf("Slider", "Tabs")))
        assertTrue(manifest.contains("dependencies:"))
        assertTrue(manifest.contains("my_app"))
    }

    @Test
    fun themeTokens() {
        assertEquals("#6750A4", DfTheme.hexOf("primary"))
        assertEquals(16.0, DfTheme.spacingOf("lg"))
        assertEquals("lg", DfTheme.nearestSpacing(15.0))
        assertEquals("compact", DfTheme.sizeClass(390.0))
        assertEquals("expanded", DfTheme.sizeClass(900.0))
    }

    @Test
    fun themeEmission() {
        val ctx = DfContext()
        assertTrue(DfTheme.themeData(ctx).contains("ThemeData("))
        assertTrue(DfTheme.colorTokens().contains("primary"))
        assertTrue(DfTheme.typeSteps().contains("bodyMedium"))
    }

    @Test
    fun stateAndConstDecisions() {
        val leaf = MtNode(MtId("t"), "Text", listOf(MtProp("text", MtValue.Text("Hi"))))
        assertFalse(DfState.needsState(leaf))
        assertTrue(DfConst.isConstNode(leaf))
        val toggle = MtNode(MtId("s"), "Switch", listOf(MtProp("value", MtValue.Binding("state.on"))))
        assertTrue(DfState.needsState(toggle))
        assertFalse(DfConst.isConstNode(toggle))
        assertEquals(listOf("state.on"), DfState.bindingPaths(toggle))
    }

    @Test
    fun keysManagement() {
        val node = MtNode(MtId("row-1"), "Row")
        assertEquals("row-1", DfKeys.rawKey(node, DfOptions()))
        assertEquals(null, DfKeys.rawKey(node, DfOptions(useKeys = false)))
        assertEquals("row-1-2", DfKeys.deduplicate("row-1", setOf("row-1")))
        assertEquals("item.id", DfKeys.repeatKeyExpression("id", "item"))
    }

    @Test
    fun catalogCoverage() {
        assertEquals(31, DfCatalog.kinds().size)
        assertEquals("Layout", DfCatalog.category("Column"))
        assertEquals("Input", DfCatalog.category("Button"))
        assertTrue(DfCatalog.lossSummary("Button").isNotEmpty())
        assertTrue(DfDeepening.supports("TextField"))
        assertFalse(DfDeepening.supports("Nope"))
    }

    @Test
    fun unknownKindDeclaresLoss() {
        val result = DfDeepening.emit(MtNode(MtId("x"), "Mystery"))
        assertTrue(result.hasLosses)
        assertEquals("flutter.unknown.kind", result.losses.first().code)
    }
}
