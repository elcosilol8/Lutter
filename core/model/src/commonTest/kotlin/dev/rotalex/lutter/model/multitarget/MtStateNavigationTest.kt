package dev.rotalex.lutter.model.multitarget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MtStateNavigationTest {
    @Test
    fun inferLoginState() {
        val fields = MtStateSchema.infer(MtSamples.login())
        val paths = fields.map { it.path }
        assertTrue("form.email" in paths)
        assertTrue("form.password" in paths)
        assertTrue("form.remember" in paths)
        val remember = fields.first { it.path == "form.remember" }
        assertTrue(remember.writtenByActions)
        assertTrue(remember.usedBy.isNotEmpty())
    }

    @Test
    fun inferSettingsAndCheckout() {
        val settings = MtStateSchema.infer(MtSamples.settings())
        assertTrue(settings.any { it.path == "settings.volume" })
        val checkout = MtStateSchema.infer(MtSamples.checkout())
        assertTrue(checkout.any { it.path == "cart.items" && it.inferredType == "list" })
        assertTrue(checkout.any { it.path == "cart.discount" })
    }

    @Test
    fun sampleContextResolvesBindings() {
        val document = MtSamples.login()
        val context = MtStateSchema.sampleContext(document)
        assertEquals(
            MtValue.Text("you@example.com"),
            MtBindings.resolve("form.email", context),
        )
        assertEquals(
            MtValue.Bool(false),
            MtBindings.resolve("form.remember", context),
        )
        val resolved = MtBindings.resolveNode(document.screens[0].root, context)
        val email = MtTree.find(resolved, MtId("email"))!!
        assertEquals(MtValue.Text("you@example.com"), email.prop("value"))
    }

    @Test
    fun kotlinSketchAndReadOnly() {
        val sketch = MtStateSchema.kotlinSketch(MtSamples.login(), "LoginState")
        assertTrue(sketch.contains("data class LoginState"))
        assertTrue(sketch.contains("form"))
        assertTrue(MtStateSchema.readOnlyFields(MtSamples.login()).isNotEmpty())
        assertTrue(MtStateSchema.writeOnlyPaths(MtSamples.login()).isEmpty())
    }

    @Test
    fun navigationEdges() {
        val document = MtSamples.login()
        val edges = MtNavigation.edges(document)
        assertTrue(edges.any { it.toRoute == "/recover" })
        assertTrue(edges.any { it.fromRoute == "/login" })
        assertTrue(MtNavigation.danglingEdges(document).isEmpty())
    }

    @Test
    fun reachableAndUnreachable() {
        val document = MtSamples.login()
        val reachable = MtNavigation.reachableRoutes(document, "/login")
        assertTrue("/recover" in reachable)
        assertTrue(MtNavigation.unreachableScreens(document, "/login").isEmpty())
        val withOrphan =
            MtDocumentOps.upsertScreen(
                document,
                MtBuilders.screen(
                    "orphan",
                    "Orphan",
                    "/orphan",
                    MtBuilders.text("t", "Orphan"),
                ),
            )
        val unreachable = MtNavigation.unreachableScreens(withOrphan, "/login")
        assertEquals(listOf("orphan"), unreachable.map { it.id.value })
    }

    @Test
    fun shortestPath() {
        val document = MtSamples.login()
        assertEquals(
            listOf("/login", "/recover"),
            MtNavigation.shortestPath(document, "/login", "/recover"),
        )
        assertEquals(
            listOf("/login"),
            MtNavigation.shortestPath(document, "/login", "/login"),
        )
        assertTrue(
            MtNavigation.shortestPath(document, "/recover", "/login").isEmpty(),
        )
    }

    @Test
    fun danglingEdgesDetected() {
        val document =
            MtDocumentOps.updateNode(MtSamples.hello(), MtId("cta")) {
                it.withProp("onClick", MtValue.Text("navigate:/missing"))
            }
        val dangling = MtNavigation.danglingEdges(document)
        assertEquals(1, dangling.size)
        assertEquals("/missing", dangling[0].toRoute)
    }
}
