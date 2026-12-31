package dev.rotalex.lutter.codegen.multitarget.deepening.reactnative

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
class DrnInfraTest {
    @Test
    fun typeMappingScalars() {
        assertEquals("string", DrnTypes.map("string"))
        assertEquals("number", DrnTypes.map("int"))
        assertEquals("boolean", DrnTypes.map("bool"))
        assertEquals("string", DrnTypes.map("color"))
    }

    @Test
    fun typeMappingGenerics() {
        assertEquals("string[]", DrnTypes.map("list<string>"))
        assertEquals("number[]", DrnTypes.map("int[]"))
        assertEquals("Record<string, number>", DrnTypes.map("map<string, int>"))
        assertEquals("string?", DrnTypes.map("string?"))
    }

    @Test
    fun typeMappingFunction() {
        assertEquals("(string) => void", DrnTypes.map("(string) -> void"))
        assertTrue(DrnTypes.isNullable("int?"))
        assertFalse(DrnTypes.isNullable("int"))
        assertEquals("string", DrnTypes.elementType("list<string>"))
    }

    @Test
    fun typeDefaults() {
        assertEquals("''", DrnTypes.defaultLiteral("string"))
        assertEquals("0", DrnTypes.defaultLiteral("int"))
        assertEquals("false", DrnTypes.defaultLiteral("bool"))
        assertTrue(DrnTypes.isConstCapable("string"))
        assertFalse(DrnTypes.isConstCapable("date"))
    }

    @Test
    fun namesCaseTransforms() {
        assertEquals("ProfileCard", DrnNames.pascalCase("profile-card"))
        assertEquals("profileCard", DrnNames.camelCase("profile_card"))
        assertEquals("profile_card", DrnNames.snakeCase("ProfileCard"))
        assertEquals("profile-card", DrnNames.kebabCase("ProfileCard"))
        assertEquals("PROFILE_CARD", DrnNames.constantCase("profileCard"))
    }

    @Test
    fun namesReservedAndFiles() {
        assertTrue(DrnNames.isReserved("class"))
        assertFalse(DrnNames.isReserved("profile"))
        assertEquals("ProfileCard.tsx", DrnNames.fileName("ProfileCard"))
        assertEquals("/", DrnNames.routePath("Home"))
        assertEquals("/profile-card", DrnNames.routePath("Profile Card"))
    }

    @Test
    fun valuesLiterals() {
        val ctx = DrnContext()
        assertEquals("'hello'", DrnValues.text(MtValue.Text("hello"), ctx))
        assertEquals("8", DrnValues.number(MtValue.Number(8.0), ctx))
        assertEquals("true", DrnValues.bool(MtValue.Bool(true), ctx))
        assertEquals("'#6750A4'", DrnValues.color(MtValue.Color(0xFF6750A4L), ctx))
    }

    @Test
    fun valuesBindingsAndTokens() {
        val ctx = DrnContext()
        assertEquals("user?.name", DrnValues.text(MtValue.Binding("user.name"), ctx))
        assertEquals("theme.primary", DrnValues.token("primary", ctx))
        assertTrue(DrnValues.isBinding(MtValue.Binding("state.count")))
        assertEquals(1.0, DrnValues.alpha(MtValue.Color(0xFF000000L)))
    }

    @Test
    fun exprOperators() {
        assertEquals("(count > 0)", DrnExpr.transpile("count > 0"))
        assertEquals("(name === 'Ada')", DrnExpr.transpile("name == 'Ada'"))
        assertEquals("(a && b)", DrnExpr.transpile("a && b"))
        assertEquals("!(visible)", DrnExpr.transpile("!visible"))
    }

    @Test
    fun exprFunctions() {
        assertEquals("name.toUpperCase()", DrnExpr.transpile("upper(name)"))
        assertEquals("items.length", DrnExpr.transpile("length(items)"))
        assertEquals("Math.min(a, b)", DrnExpr.transpile("min(a, b)"))
        assertEquals(listOf("upper"), DrnExpr.calledFunctions("upper(name)"))
    }

    @Test
    fun exprTernaryAndCoalesce() {
        assertEquals("(ready ? 'yes' : 'no')", DrnExpr.transpile("ready ? 'yes' : 'no'"))
        assertEquals("(nickname ?? name)", DrnExpr.transpile("nickname ?? name"))
        assertEquals(listOf("count"), DrnExpr.references("count + 1"))
        assertTrue(DrnExpr.isConstant("1 + 2"))
    }

    @Test
    fun a11yRoles() {
        assertEquals("button", DrnA11y.role("button"))
        assertEquals("adjustable", DrnA11y.role("slider"))
        assertEquals(null, DrnA11y.role("presentation"))
        assertEquals(null, DrnA11y.role("not-a-role"))
    }

    @Test
    fun a11yContrastAndTouch() {
        assertTrue(DrnA11y.passesContrast(0xFF000000L, 0xFFFFFFFFL))
        assertFalse(DrnA11y.passesContrast(0xFFEEEEEEEL, 0xFFFFFFFFL))
        assertTrue(DrnA11y.meetsTouchTarget(48.0, 48.0))
        assertFalse(DrnA11y.meetsTouchTarget(24.0, 48.0))
    }

    @Test
    fun importsFeatures() {
        assertTrue(DrnImports.featuresForKinds(setOf("Slider")).isNotEmpty())
        assertTrue(DrnImports.knownFeatures().isNotEmpty())
        assertTrue(DrnImports.knownPackages().isNotEmpty())
        assertEquals(DrnImports.dependenciesFor(setOf("unknown-feature")), emptyList())
    }

    @Test
    fun manifestFragment() {
        val manifest = DrnImports.packageJsonFragment("My App", DrnImports.featuresForKinds(setOf("Slider", "Tabs")))
        assertTrue(manifest.contains("\"dependencies\""))
        assertTrue(manifest.contains("my-app"))
    }

    @Test
    fun themeTokens() {
        assertEquals("#6750A4", DrnTheme.hexOf("primary"))
        assertEquals(16.0, DrnTheme.spacingOf("lg"))
        assertEquals("lg", DrnTheme.nearestSpacing(15.0))
        assertEquals("compact", DrnTheme.sizeClass(390.0))
        assertEquals("expanded", DrnTheme.sizeClass(900.0))
    }

    @Test
    fun themeEmission() {
        val ctx = DrnContext()
        assertTrue(DrnTheme.themeObject().contains("theme = {"))
        assertTrue(DrnTheme.colorTokens().contains("primary"))
        assertTrue(DrnTheme.typeSteps().contains("bodyMedium"))
    }

    @Test
    fun stateAndConstDecisions() {
        val leaf = MtNode(MtId("t"), "Text", listOf(MtProp("text", MtValue.Text("Hi"))))
        assertFalse(DrnState.needsState(leaf))
        assertTrue(DrnConst.isConstNode(leaf))
        val toggle = MtNode(MtId("s"), "Switch", listOf(MtProp("value", MtValue.Binding("state.on"))))
        assertTrue(DrnState.needsState(toggle))
        assertFalse(DrnConst.isConstNode(toggle))
        assertEquals(listOf("state.on"), DrnState.bindingPaths(toggle))
    }

    @Test
    fun keysManagement() {
        val node = MtNode(MtId("row-1"), "Row")
        assertEquals("row-1", DrnKeys.rawKey(node, DrnOptions()))
        assertEquals(null, DrnKeys.rawKey(node, DrnOptions(useKeys = false)))
        assertEquals("row-1-2", DrnKeys.deduplicate("row-1", setOf("row-1")))
        assertEquals("item.id", DrnKeys.repeatKeyExpression("id", "item"))
    }

    @Test
    fun catalogCoverage() {
        assertEquals(31, DrnCatalog.kinds().size)
        assertEquals("Layout", DrnCatalog.category("Column"))
        assertEquals("Input", DrnCatalog.category("Button"))
        assertTrue(DrnCatalog.lossSummary("Button").isNotEmpty())
        assertTrue(DrnDeepening.supports("TextField"))
        assertFalse(DrnDeepening.supports("Nope"))
    }

    @Test
    fun unknownKindDeclaresLoss() {
        val result = DrnDeepening.emit(MtNode(MtId("x"), "Mystery"))
        assertTrue(result.hasLosses)
        assertEquals("reactnative.unknown.kind", result.losses.first().code)
    }
}
