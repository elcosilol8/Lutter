package dev.rotalex.lutter.codegen.multitarget

import dev.rotalex.lutter.codegen.multitarget.reactnative.RnAccessibility
import dev.rotalex.lutter.codegen.multitarget.reactnative.RnAttrs
import dev.rotalex.lutter.codegen.multitarget.reactnative.RnFormat
import dev.rotalex.lutter.codegen.multitarget.reactnative.RnImports
import dev.rotalex.lutter.codegen.multitarget.reactnative.RnLosses
import dev.rotalex.lutter.codegen.multitarget.reactnative.RnNameRegistry
import dev.rotalex.lutter.codegen.multitarget.reactnative.RnNames
import dev.rotalex.lutter.codegen.multitarget.reactnative.RnStyle
import dev.rotalex.lutter.codegen.multitarget.reactnative.RnStyleRegistry
import dev.rotalex.lutter.codegen.multitarget.reactnative.RnTheme
import dev.rotalex.lutter.codegen.multitarget.reactnative.RnTypes
import dev.rotalex.lutter.codegen.multitarget.reactnative.RnValue
import dev.rotalex.lutter.codegen.multitarget.reactnative.avatarInitials
import dev.rotalex.lutter.codegen.multitarget.reactnative.imageSourceExpr
import dev.rotalex.lutter.codegen.multitarget.reactnative.rnIconName
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Unit tests for React Native naming, values, types, styles and theme.
 */
class ReactNativeUnitsTest {
    /** Pascal, camel, kebab and snake conversions. */
    @Test
    fun nameConversions() {
        assertEquals("ProfileCard", RnNames.pascal("profile-card"))
        assertEquals("ProfileCard", RnNames.pascal("profileCard"))
        assertEquals("profileCard", RnNames.camel("Profile Card"))
        assertEquals("profile-card", RnNames.kebab("ProfileCard"))
        assertEquals("profile_card", RnNames.snake("ProfileCard"))
        assertEquals("PROFILE_CARD", RnNames.upperSnake("ProfileCard"))
        assertEquals("Configuracion", RnNames.pascal("Configuración"))
        assertEquals("N2faScreen", RnNames.pascal("2fa screen"))
        assertEquals("classValue", RnNames.camel("class"))
        assertEquals("HomeScreen", RnNames.screenComponent("home"))
        assertEquals("HomeScreen", RnNames.screenComponent("HomeScreen"))
        assertEquals("handleSaveProfile", RnNames.handlerName("saveProfile"))
        assertEquals("onSaveProfile", RnNames.callbackProp("saveProfile"))
        assertEquals("setEmailText", RnNames.setterName("emailText"))
    }

    /** Name registry suffixes collisions deterministically. */
    @Test
    fun nameRegistryCollisions() {
        val registry = RnNameRegistry(listOf("props"))
        assertEquals("title", registry.claim("title"))
        assertEquals("title2", registry.claim("title"))
        assertEquals("title3", registry.claim("title"))
        assertEquals("props2", registry.claim("props"))
        assertTrue(registry.isUsed("title2"))
        assertFalse(registry.isUsed("missing"))
    }

    /** String escaping for TypeScript and JSX. */
    @Test
    fun escaping() {
        assertEquals("'it\\'s'", RnFormat.stringLiteral("it's"))
        assertEquals("'a\\nb'", RnFormat.stringLiteral("a\nb"))
        assertEquals("&lt;tag&gt; &amp;", RnFormat.escapeJsxText("<tag> &"))
        assertEquals("{'{'}x{'}'}", RnFormat.escapeJsxText("{x}"))
        assertEquals("a &quot;b&quot;", RnFormat.escapeJsxAttribute("a \"b\""))
        assertEquals("42", RnFormat.number(42.0))
        assertEquals("4.25", RnFormat.number(4.25))
        assertEquals("0", RnFormat.number(Double.NaN))
    }

    /** Attribute builder deduplicates and renders shorthand booleans. */
    @Test
    fun attrsBuilder() {
        val attrs = RnAttrs()
        attrs.string("accessibilityLabel", "Save")
        attrs.string("accessibilityLabel", "Ignored")
        attrs.bool("disabled", true)
        attrs.expr("onPress", "handleSave")
        assertEquals(
            " accessibilityLabel=\"Save\" disabled onPress={handleSave}",
            attrs.render(),
        )
    }

    /** Color conversion including alpha. */
    @Test
    fun colorConversion() {
        assertEquals("#112233", RnValue.colorString(0xFF112233))
        assertEquals("rgba(17, 34, 51, 0.502)", RnValue.colorString(0x80112233))
        assertEquals("#AABBCC", RnValue.normalizeHexColor("#abc"))
        assertTrue(RnValue.isHexColor("#abcd"))
        assertFalse(RnValue.isHexColor("red"))
        assertEquals(1.0, RnValue.colorAlpha(0xFF000000))
    }

    /** Binding sanitization roots params at props. */
    @Test
    fun bindingExpressions() {
        assertEquals("props.title", RnValue.bindingExpr("title", setOf("title")))
        assertEquals("props.user.name", RnValue.bindingExpr("user.name", setOf("user")))
        assertEquals("item.title", RnValue.bindingExpr("item.title"))
        assertEquals("props.items[0].id", RnValue.bindingExpr("items.0.id", setOf("items")))
        assertEquals("undefined", RnValue.bindingExpr(""))
        assertTrue(RnValue.isSimpleBinding("user.profile.name"))
        assertFalse(RnValue.isSimpleBinding("user-name"))
    }

    /** Value expressions for every IR value shape. */
    @Test
    fun valueExpressions() {
        assertEquals("'hi'", RnValue.expr(MtValue.Text("hi")))
        assertEquals("3.5", RnValue.expr(MtValue.Number(3.5)))
        assertEquals("true", RnValue.expr(MtValue.Bool(true)))
        assertEquals("null", RnValue.expr(MtValue.Null))
        assertEquals(
            "theme.colors.primary",
            RnValue.expr(MtValue.TokenRef("primary")),
        )
        assertEquals(
            "theme.spacing.spacingLg",
            RnValue.expr(MtValue.TokenRef("spacingLg")),
        )
        assertEquals(
            "['a', 1]",
            RnValue.expr(
                MtValue.ListValue(listOf(MtValue.Text("a"), MtValue.Number(1.0))),
            ),
        )
        assertEquals(
            "{ a: 1, b: 'x' }",
            RnValue.expr(
                MtValue.MapValue(
                    mapOf("b" to MtValue.Text("x"), "a" to MtValue.Number(1.0)),
                ),
            ),
        )
    }

    /** Condition expressions sanitize comparisons. */
    @Test
    fun conditionExpressions() {
        assertEquals(
            "props.count === 3",
            RnValue.conditionExpr(MtValue.Text("count == 3"), setOf("count")),
        )
        assertEquals(
            "!props.hidden",
            RnValue.conditionExpr(MtValue.Text("!hidden"), setOf("hidden")),
        )
        assertEquals("true", RnValue.conditionExpr(null))
        assertEquals(
            "props.ready",
            RnValue.conditionExpr(MtValue.Binding("props.ready")),
        )
    }

    /** Type mapping for scalars, generics, unions and functions. */
    @Test
    fun typeMapping() {
        assertEquals("string", RnTypes.tsType("String"))
        assertEquals("number", RnTypes.tsType("Int"))
        assertEquals("boolean", RnTypes.tsType("Boolean"))
        assertEquals("string | null", RnTypes.tsType("String?"))
        assertEquals("ReadonlyArray<string>", RnTypes.tsType("List<String>"))
        assertEquals("Record<string, number>", RnTypes.tsType("Map<String, Int>"))
        assertEquals("string | number", RnTypes.tsType("String|Int"))
        assertEquals(
            "(arg0: string) => void",
            RnTypes.tsType("(String) -> Unit"),
        )
        assertEquals("unknown", RnTypes.tsType(""))
        assertEquals("Profile", RnTypes.tsType("Profile"))
    }

    /** Route parameter parsing. */
    @Test
    fun routeParams() {
        assertEquals(
            listOf("userId", "tab"),
            RnTypes.routeParams("/profile/:userId/:tab"),
        )
        assertEquals("{ id: string }", RnTypes.routeParamType("/item/{id}"))
        assertEquals("undefined", RnTypes.routeParamType("/home"))
    }

    /** Spacing, radius and elevation style entries. */
    @Test
    fun styleEntries() {
        val padding =
            RnStyle.spacingEntries(
                "padding",
                MtValue.ListValue(listOf(MtValue.Number(8.0), MtValue.Number(16.0))),
                emptySet(),
            )
        assertEquals(
            listOf("paddingVertical" to "8", "paddingHorizontal" to "16"),
            padding.map { it.key to it.expression },
        )
        val radius = RnStyle.radiusEntries(MtValue.Number(12.0), emptySet())
        assertEquals("borderRadius", radius.single().key)
        val elevation = RnStyle.elevationEntries(4.0)
        assertTrue(elevation.any { it.key == "shadowOpacity" })
        assertTrue(RnStyle.elevationEntries(0.0).isEmpty())
        assertEquals("'600'", RnStyle.fontWeightExpr(MtValue.Text("semibold")))
        assertEquals("'700'", RnStyle.fontWeightExpr(MtValue.Number(7.0)))
    }

    /** Style registry deduplicates and renders StyleSheet.create. */
    @Test
    fun styleRegistry() {
        val registry = RnStyleRegistry()
        val node = RnRwTestFixtures.everyKindNode("Chip")
        val first = registry.register(node)
        val second =
            registry.register(
                node.copy(
                    id =
                        dev.rotalex.lutter.model.multitarget
                            .MtId("chip-2"),
                ),
            )
        assertEquals(first, second)
        assertEquals(1, registry.size())
        val rendered = registry.render()
        assertTrue(rendered.startsWith("const styles = StyleSheet.create({"))
        assertTrue(rendered.contains("borderRadius: 999"))
    }

    /** Accessibility roles and labels. */
    @Test
    fun accessibilityMapping() {
        assertEquals("button", RnAccessibility.roleFor("Button"))
        assertEquals("switch", RnAccessibility.roleFor("Switch"))
        assertEquals("progressbar", RnAccessibility.roleFor("Progress"))
        assertNull(RnAccessibility.roleFor("Column"))
        val image = RnRwTestFixtures.everyKindNode("Image")
        assertEquals("A cat", RnAccessibility.labelFor(image))
        val fab = RnRwTestFixtures.everyKindNode("Fab")
        assertEquals("Create item", RnAccessibility.labelFor(fab))
    }

    /** Import analysis finds components, actions and packages. */
    @Test
    fun importAnalysis() {
        val root =
            RnRwTestFixtures.node(
                "root",
                "Column",
                children =
                    listOf(
                        RnRwTestFixtures.everyKindNode("ComponentInstance"),
                        RnRwTestFixtures.everyKindNode("Button"),
                        RnRwTestFixtures.everyKindNode("Slider"),
                    ),
            )
        assertEquals(listOf("ProfileCard"), RnImports.referencedComponents(root))
        assertEquals(listOf("save"), RnImports.referencedActions(root))
        assertTrue(RnImports.containsKind(root, "Slider"))
        assertEquals(
            "react-native-vector-icons/MaterialIcons",
            RnImports.iconImportPath("material"),
        )
    }

    /** Icon name mapping and avatar initials. */
    @Test
    fun iconAndAvatarHelpers() {
        assertEquals("favorite", rnIconName("heart"))
        assertEquals("arrow-back", rnIconName("arrowBack"))
        assertEquals("shopping-cart", rnIconName("cart"))
        assertEquals("AL", avatarInitials("Ada Lovelace"))
        assertEquals("?", avatarInitials(""))
        assertEquals(
            "{ uri: 'https://example.com/a.png' }",
            imageSourceExpr("https://example.com/a.png"),
        )
        assertEquals("require('./assets/a.png')", imageSourceExpr("./assets/a.png"))
    }

    /** Theme token grouping and missing token detection. */
    @Test
    fun themeTokens() {
        assertEquals(
            RnValue.TokenGroup.COLORS,
            RnValue.tokenGroup("primary", MtValue.Color(0xFF000000)),
        )
        assertEquals(
            RnValue.TokenGroup.SPACING,
            RnValue.tokenGroup("spacingLg", MtValue.Number(24.0)),
        )
        val missing =
            RnTheme.missingTokens(
                MtTheme("default"),
                setOf("primary", "brandAccent", "spacingMd"),
            )
        assertEquals(listOf("brandAccent"), missing)
    }

    /** Loss tables cover every kind. */
    @Test
    fun lossTablesCoverKinds() {
        for (kind in RnLosses.knownKinds) {
            val loss = RnLosses.lossForKind(kind)
            assertTrue(!loss.isNullOrBlank(), "Missing loss for $kind")
        }
        assertEquals(31, RnLosses.knownKinds.size)
    }
}
