package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtDocument
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Strategy matrix tests: every combination of state, action and
 * navigation strategy over every representative document must produce a
 * complete project whose Dart passes the internal source check. This is
 * the defect net for interactions between strategies, such as value
 * notifier state with callback actions.
 */
class FlutterStrategyMatrixTest {
    private fun documents(): List<MtDocument> =
        listOf(
            FlutterFixtures.helloDocument(),
            FlutterFixtures.counterDocument(),
            FlutterFixtures.loginDocument(),
            FlutterFixtures.listNavigationDocument(),
            FlutterFixtures.settingsDocument(),
            FlutterFixtures.componentsDocument(),
            FlutterFixtures.themedDocument(),
            FlutterFixtures.resourcesDocument(),
            FlutterFixtures.tabsDocument(),
            FlutterFixtures.conditionalDocument(),
            FlutterFixtures.gridDocument(),
            FlutterFixtures.lossyDocument(),
        )

    @Test
    fun everyStrategyCombinationGeneratesCleanDart() {
        var combinations = 0
        for (state in FlutterStateStrategy.entries) {
            for (action in FlutterActionStrategy.entries) {
                for (navigation in FlutterNavigationStrategy.entries) {
                    val backend =
                        FlutterBackend(
                            FlutterOptions(
                                stateStrategy = state,
                                actionStrategy = action,
                                navigationStrategy = navigation,
                            ),
                        )
                    for (document in documents()) {
                        val result = backend.generate(document)
                        combinations++
                        assertTrue(
                            result.paths().contains("pubspec.yaml"),
                            "$state/$action/$navigation ${document.name}",
                        )
                        assertTrue(
                            result.paths().contains("lib/app.dart"),
                            "$state/$action/$navigation ${document.name}",
                        )
                        for (file in result.files) {
                            if (!file.path.endsWith(".dart")) continue
                            val problems = DartSourceCheck.check(file.content)
                            assertTrue(
                                problems.isEmpty(),
                                "$state/$action/$navigation ${document.name} " +
                                    "${file.path}: $problems",
                            )
                        }
                        assertFalse(
                            result.diagnostics.any {
                                it.code ==
                                    FlutterDiagnosticCode.GENERATED_SOURCE_INVALID
                            },
                            "$state/$action/$navigation ${document.name}: " +
                                result.diagnostics.filter {
                                    it.code ==
                                        FlutterDiagnosticCode.GENERATED_SOURCE_INVALID
                                },
                        )
                    }
                }
            }
        }
        assertEquals(4 * 3 * 3 * 12, combinations)
    }

    @Test
    fun providerDependencyOnlyWhenNeeded() {
        for (state in FlutterStateStrategy.entries) {
            val backend = FlutterBackend(FlutterOptions(stateStrategy = state))
            val counter = backend.generate(FlutterFixtures.counterDocument())
            val hello = backend.generate(FlutterFixtures.helloDocument())
            val counterPubspec = counter.fileContent("pubspec.yaml")
            val helloPubspec = hello.fileContent("pubspec.yaml")
            if (state == FlutterStateStrategy.PROVIDER) {
                assertTrue(counterPubspec.contains("provider:"))
            } else {
                assertFalse(counterPubspec.contains("provider:"))
            }
            assertFalse(helloPubspec.contains("provider:"))
        }
    }

    @Test
    fun stateFilePresenceByStrategy() {
        val expectations =
            mapOf(
                FlutterStateStrategy.PROVIDER to true,
                FlutterStateStrategy.VALUE_NOTIFIER to true,
                FlutterStateStrategy.STATEFUL to false,
                FlutterStateStrategy.NONE to false,
            )
        for ((state, expected) in expectations) {
            val result =
                FlutterBackend(FlutterOptions(stateStrategy = state))
                    .generate(FlutterFixtures.counterDocument())
            assertEquals(
                expected,
                result.paths().contains("lib/state/app_state.dart"),
                state.name,
            )
        }
    }

    @Test
    fun navigationFilesByStrategy() {
        val named =
            FlutterBackend(
                FlutterOptions(
                    navigationStrategy = FlutterNavigationStrategy.NAMED_ROUTES,
                ),
            ).generate(FlutterFixtures.loginDocument())
        assertTrue(named.paths().contains("lib/navigation/app_router.dart"))
        assertTrue(named.paths().contains("lib/navigation/app_routes.dart"))

        val table =
            FlutterBackend(
                FlutterOptions(
                    navigationStrategy = FlutterNavigationStrategy.ROUTES_TABLE,
                ),
            ).generate(FlutterFixtures.loginDocument())
        assertFalse(table.paths().contains("lib/navigation/app_router.dart"))

        val none =
            FlutterBackend(
                FlutterOptions(navigationStrategy = FlutterNavigationStrategy.NONE),
            ).generate(FlutterFixtures.loginDocument())
        assertFalse(none.paths().any { it.startsWith("lib/navigation/") })
    }

    @Test
    fun material2Option() {
        val result =
            FlutterBackend(FlutterOptions(useMaterial3 = false))
                .generate(FlutterFixtures.themedDocument())
        val theme = result.fileContent("lib/theme/app_theme.dart")
        assertTrue(theme.contains("useMaterial3: false"))
        assertTrue(result.losses.any { it.contains("Material 2") })
    }

    @Test
    fun semanticsCanBeDisabled() {
        val document =
            FlutterFixtures.document(
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "home",
                            "Home",
                            FlutterFixtures.node(
                                "root",
                                "Text",
                                "text" to FlutterFixtures.text("Hi"),
                                "contentDescription" to FlutterFixtures.text("Greeting"),
                            ),
                            route = "/",
                        ),
                    ),
            )
        val withSemantics =
            FlutterBackend()
                .generate(document)
                .fileContent("lib/screens/home_screen.dart")
        assertTrue(withSemantics.contains("Semantics("))
        val without =
            FlutterBackend(FlutterOptions(emitSemantics = false))
                .generate(document)
                .fileContent("lib/screens/home_screen.dart")
        assertFalse(without.contains("Semantics("))
    }

    @Test
    fun constEmissionCanBeDisabled() {
        val screen =
            FlutterBackend(FlutterOptions(emitConstConstructors = false))
                .generate(FlutterFixtures.helloDocument())
                .fileContent("lib/screens/home_screen.dart")
        assertFalse(screen.contains("const Text('Hello, Flutter')"))
        assertTrue(screen.contains("Text('Hello, Flutter')"))
    }

    @Test
    fun customLineLengthAccepted() {
        val result =
            FlutterBackend(FlutterOptions(lineLength = 100))
                .generate(FlutterFixtures.loginDocument())
        val options = result.fileContent("analysis_options.yaml")
        assertTrue(options.contains("page_width: 100"))
        for (file in result.files) {
            if (file.path.endsWith(".dart")) {
                assertTrue(DartSourceCheck.check(file.content, 100).isEmpty(), file.path)
            }
        }
    }

    @Test
    fun initialRouteOverride() {
        val result =
            FlutterBackend(FlutterOptions(initialRoute = "/reset"))
                .generate(FlutterFixtures.loginDocument())
        val app = result.fileContent("lib/app.dart")
        assertTrue(app.contains("initialRoute: AppRoutes.reset"))
    }

    @Test
    fun unknownInitialRouteFallsBack() {
        val result =
            FlutterBackend(FlutterOptions(initialRoute = "/missing"))
                .generate(FlutterFixtures.loginDocument())
        assertTrue(
            result.diagnostics.any {
                it.code == FlutterDiagnosticCode.UNKNOWN_ROUTE
            },
        )
        val app = result.fileContent("lib/app.dart")
        assertTrue(app.contains("initialRoute: AppRoutes.login"))
    }
}
