package dev.rotalex.lutter.codegen.multitarget.deepening.reactweb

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
class DrwInfraTest {
    @Test
    fun typeMappingScalars() {
        assertEquals("string", DrwTypes.map("string"))
        assertEquals("number", DrwTypes.map("int"))
        assertEquals("boolean", DrwTypes.map("bool"))
        assertEquals("string", DrwTypes.map("color"))
    }

    @Test
    fun typeMappingGenerics() {
        assertEquals("string[]", DrwTypes.map("list<string>"))
        assertEquals("number[]", DrwTypes.map("int[]"))
        assertEquals("Record<string, number>", DrwTypes.map("map<string, int>"))
        assertEquals("string?", DrwTypes.map("string?"))
    }

    @Test
    fun typeMappingFunction() {
        assertEquals("(string) => void", DrwTypes.map("(string) -> void"))
        assertTrue(DrwTypes.isNullable("int?"))
        assertFalse(DrwTypes.isNullable("int"))
        assertEquals("string", DrwTypes.elementType("list<string>"))
    }

    @Test
    fun typeDefaults() {
        assertEquals("''", DrwTypes.defaultLiteral("string"))
        assertEquals("0", DrwTypes.defaultLiteral("int"))
        assertEquals("false", DrwTypes.defaultLiteral("bool"))
        assertTrue(DrwTypes.isConstCapable("string"))
        assertFalse(DrwTypes.isConstCapable("date"))
    }

    @Test
    fun namesCaseTransforms() {
        assertEquals("ProfileCard", DrwNames.pascalCase("profile-card"))
        assertEquals("profileCard", DrwNames.camelCase("profile_card"))
        assertEquals("profile_card", DrwNames.snakeCase("ProfileCard"))
        assertEquals("profile-card", DrwNames.kebabCase("ProfileCard"))
        assertEquals("PROFILE_CARD", DrwNames.constantCase("profileCard"))
    }

    @Test
    fun namesReservedAndFiles() {
        assertTrue(DrwNames.isReserved("class"))
        assertFalse(DrwNames.isReserved("profile"))
        assertEquals("ProfileCard.tsx", DrwNames.fileName("ProfileCard"))
        assertEquals("/", DrwNames.routePath("Home"))
        assertEquals("/profile-card", DrwNames.routePath("Profile Card"))
    }

    @Test
    fun valuesLiterals() {
        val ctx = DrwContext()
        assertEquals("'hello'", DrwValues.text(MtValue.Text("hello"), ctx))
        assertEquals("8", DrwValues.number(MtValue.Number(8.0), ctx))
        assertEquals("true", DrwValues.bool(MtValue.Bool(true), ctx))
        assertEquals("'#6750A4'", DrwValues.color(MtValue.Color(0xFF6750A4L), ctx))
    }

    @Test
    fun valuesBindingsAndTokens() {
        val ctx = DrwContext()
        assertEquals("user?.name", DrwValues.text(MtValue.Binding("user.name"), ctx))
        assertEquals("theme.primary", DrwValues.token("primary", ctx))
        assertTrue(DrwValues.isBinding(MtValue.Binding("state.count")))
        assertEquals(1.0, DrwValues.alpha(MtValue.Color(0xFF000000L)))
    }

    @Test
    fun exprOperators() {
        assertEquals("(count > 0)", DrwExpr.transpile("count > 0"))
        assertEquals("(name === 'Ada')", DrwExpr.transpile("name == 'Ada'"))
        assertEquals("(a && b)", DrwExpr.transpile("a && b"))
        assertEquals("!(visible)", DrwExpr.transpile("!visible"))
    }

    @Test
    fun exprFunctions() {
        assertEquals("name.toUpperCase()", DrwExpr.transpile("upper(name)"))
        assertEquals("items.length", DrwExpr.transpile("length(items)"))
        assertEquals("Math.min(a, b)", DrwExpr.transpile("min(a, b)"))
        assertEquals(listOf("upper"), DrwExpr.calledFunctions("upper(name)"))
    }

    @Test
    fun exprTernaryAndCoalesce() {
        assertEquals("(ready ? 'yes' : 'no')", DrwExpr.transpile("ready ? 'yes' : 'no'"))
        assertEquals("(nickname ?? name)", DrwExpr.transpile("nickname ?? name"))
        assertEquals(listOf("count"), DrwExpr.references("count + 1"))
        assertTrue(DrwExpr.isConstant("1 + 2"))
    }

    @Test
    fun a11yRoles() {
        assertEquals("button", DrwA11y.role("button"))
        assertEquals("slider", DrwA11y.role("slider"))
        assertEquals(null, DrwA11y.role("presentation"))
        assertEquals(null, DrwA11y.role("not-a-role"))
    }

    @Test
    fun a11yContrastAndTouch() {
        assertTrue(DrwA11y.passesContrast(0xFF000000L, 0xFFFFFFFFL))
        assertFalse(DrwA11y.passesContrast(0xFFEEEEEEEL, 0xFFFFFFFFL))
        assertTrue(DrwA11y.meetsTouchTarget(48.0, 48.0))
        assertFalse(DrwA11y.meetsTouchTarget(24.0, 48.0))
    }

    @Test
    fun importsFeatures() {
        assertTrue(DrwImports.featuresForKinds(setOf("Slider")).isNotEmpty())
        assertTrue(DrwImports.knownFeatures().isNotEmpty())
        assertTrue(DrwImports.knownPackages().isNotEmpty())
        assertEquals(DrwImports.dependenciesFor(setOf("unknown-feature")), emptyList())
    }

    @Test
    fun manifestFragment() {
        val manifest = DrwImports.packageJsonFragment("My App", DrwImports.featuresForKinds(setOf("Slider", "Tabs")))
        assertTrue(manifest.contains("\"dependencies\""))
        assertTrue(manifest.contains("my-app"))
    }

    @Test
    fun themeTokens() {
        assertEquals("#6750A4", DrwTheme.hexOf("primary"))
        assertEquals(16.0, DrwTheme.spacingOf("lg"))
        assertEquals("lg", DrwTheme.nearestSpacing(15.0))
        assertEquals("compact", DrwTheme.sizeClass(390.0))
        assertEquals("expanded", DrwTheme.sizeClass(900.0))
    }

    @Test
    fun themeEmission() {
        val ctx = DrwContext()
        assertTrue(DrwTheme.themeObject().contains("theme = {"))
        assertTrue(DrwTheme.colorTokens().contains("primary"))
        assertTrue(DrwTheme.typeSteps().contains("bodyMedium"))
    }

    @Test
    fun stateAndConstDecisions() {
        val leaf = MtNode(MtId("t"), "Text", listOf(MtProp("text", MtValue.Text("Hi"))))
        assertFalse(DrwState.needsState(leaf))
        assertTrue(DrwConst.isConstNode(leaf))
        val toggle = MtNode(MtId("s"), "Switch", listOf(MtProp("value", MtValue.Binding("state.on"))))
        assertTrue(DrwState.needsState(toggle))
        assertFalse(DrwConst.isConstNode(toggle))
        assertEquals(listOf("state.on"), DrwState.bindingPaths(toggle))
    }

    @Test
    fun keysManagement() {
        val node = MtNode(MtId("row-1"), "Row")
        assertEquals("row-1", DrwKeys.rawKey(node, DrwOptions()))
        assertEquals(null, DrwKeys.rawKey(node, DrwOptions(useKeys = false)))
        assertEquals("row-1-2", DrwKeys.deduplicate("row-1", setOf("row-1")))
        assertEquals("item.id", DrwKeys.repeatKeyExpression("id", "item"))
    }

    @Test
    fun catalogCoverage() {
        assertEquals(31, DrwCatalog.kinds().size)
        assertEquals("Layout", DrwCatalog.category("Column"))
        assertEquals("Input", DrwCatalog.category("Button"))
        assertTrue(DrwCatalog.lossSummary("Button").isNotEmpty())
        assertTrue(DrwDeepening.supports("TextField"))
        assertFalse(DrwDeepening.supports("Nope"))
    }

    @Test
    fun unknownKindDeclaresLoss() {
        val result = DrwDeepening.emit(MtNode(MtId("x"), "Mystery"))
        assertTrue(result.hasLosses)
        assertEquals("reactweb.unknown.kind", result.losses.first().code)
    }
}
