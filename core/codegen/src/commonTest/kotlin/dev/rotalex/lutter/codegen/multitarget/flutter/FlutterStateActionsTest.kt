package dev.rotalex.lutter.codegen.multitarget.flutter

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * State strategies and action parsing tests.
 */
class FlutterStateActionsTest {
    @Test
    fun actionParsing() {
        assertEquals(
            FlutterAction.Navigate("/home"),
            FlutterActions.parse("navigate:/home"),
        )
        assertEquals(
            FlutterAction.Navigate("/home", replace = true),
            FlutterActions.parse("replace:/home"),
        )
        assertEquals(FlutterAction.Navigate("/home"), FlutterActions.parse("/home"))
        assertEquals(FlutterAction.Pop, FlutterActions.parse("pop"))
        assertEquals(FlutterAction.Pop, FlutterActions.parse("back"))
        assertEquals(FlutterAction.PopToRoot, FlutterActions.parse("popToRoot"))
        assertEquals(
            FlutterAction.ShowSnackBar("Saved!"),
            FlutterActions.parse("showSnackbar:Saved!"),
        )
        assertEquals(
            FlutterAction.Increment("counter", 1.0),
            FlutterActions.parse("increment:counter"),
        )
        assertEquals(
            FlutterAction.Increment("score", 5.0),
            FlutterActions.parse("increment:score:5"),
        )
        assertEquals(
            FlutterAction.Toggle("darkMode"),
            FlutterActions.parse("toggle:darkMode"),
        )
        assertEquals(
            FlutterAction.SetValue("tab", "2"),
            FlutterActions.parse("set:tab=2"),
        )
        assertEquals(
            FlutterAction.SetValue("name", "'Ada'"),
            FlutterActions.parse("set:name=Ada"),
        )
        assertEquals(
            FlutterAction.Submit("login"),
            FlutterActions.parse("submit:login"),
        )
        assertEquals(
            FlutterAction.Custom("launchRocket", ""),
            FlutterActions.parse("launchRocket"),
        )
    }

    @Test
    fun literalFromText() {
        assertEquals("true", FlutterActions.literalFromText("true"))
        assertEquals("42", FlutterActions.literalFromText("42"))
        assertEquals("1.5", FlutterActions.literalFromText("1.5"))
        assertEquals("'hello'", FlutterActions.literalFromText("hello"))
        assertEquals("'quoted'", FlutterActions.literalFromText("'quoted'"))
        assertEquals("submitLogin", FlutterActions.submitMethodName("login"))
        assertEquals("submit", FlutterActions.submitMethodName(""))
    }

    @Test
    fun stateEffectsFromActions() {
        val increment = FlutterActions.stateEffects("increment:counter")
        assertEquals(1, increment.size)
        assertEquals("counter", increment.single().field)
        assertEquals(FlutterStateType.INT, increment.single().type)
        val toggle = FlutterActions.stateEffects("toggle:darkMode")
        assertEquals(FlutterStateType.BOOL, toggle.single().type)
        val set = FlutterActions.stateEffects("set:name=Ada")
        assertEquals(FlutterStateType.STRING, set.single().type)
        assertEquals("'Ada'", set.single().initialLiteral)
        assertTrue(FlutterActions.stateEffects("pop").isEmpty())
        assertTrue(FlutterActions.stateEffects("navigate:/home").isEmpty())
    }

    @Test
    fun stateAnalysisInfersTypes() {
        val report = FlutterReport()
        val plan = FlutterStateAnalysis.analyze(FlutterFixtures.settingsDocument(), report)
        assertEquals(FlutterStateType.BOOL, plan.field("darkMode")?.type)
        assertEquals(FlutterStateType.DOUBLE, plan.field("volume")?.type)
        assertEquals(FlutterStateType.BOOL, plan.field("filterAll")?.type)
        assertTrue(plan.hasState)
        val counterPlan =
            FlutterStateAnalysis.analyze(
                FlutterFixtures.counterDocument(),
                FlutterReport(),
            )
        assertEquals(FlutterStateType.INT, counterPlan.field("counter")?.type)
        val loginPlan =
            FlutterStateAnalysis.analyze(
                FlutterFixtures.loginDocument(),
                FlutterReport(),
            )
        assertEquals(FlutterStateType.STRING, loginPlan.field("email")?.type)
        assertEquals(FlutterStateType.BOOL, loginPlan.field("rememberMe")?.type)
        val emptyPlan =
            FlutterStateAnalysis.analyze(
                FlutterFixtures.helloDocument(),
                FlutterReport(),
            )
        assertFalse(emptyPlan.hasState)
    }

    @Test
    fun bindingPathValidation() {
        assertTrue(FlutterStateAnalysis.isValidBindingPath("counter"))
        assertTrue(FlutterStateAnalysis.isValidBindingPath("user.name"))
        assertTrue(FlutterStateAnalysis.isValidBindingPath("items.[0]"))
        assertFalse(FlutterStateAnalysis.isValidBindingPath(""))
        assertFalse(FlutterStateAnalysis.isValidBindingPath("has space"))
        assertFalse(FlutterStateAnalysis.isValidBindingPath("class"))
        assertFalse(FlutterStateAnalysis.isValidBindingPath("a..b"))
    }

    @Test
    fun valueNotifierStrategy() {
        val backend = FlutterBackend.dependencyFree()
        val result = backend.generate(FlutterFixtures.counterDocument())
        val state = result.fileContent("lib/state/app_state.dart")
        assertTrue(state.contains("ValueNotifier<int> counter"))
        assertTrue(state.contains("final AppState appState = AppState();"))
        assertTrue(state.contains("void resetAll()"))
        assertTrue(state.contains("void dispose()"))
        val screen = result.fileContent("lib/screens/counter_screen.dart")
        assertTrue(screen.contains("ValueListenableBuilder<int>("))
        assertTrue(screen.contains("appState.counter.value"))
        assertTrue(screen.contains("appState.counter.value = appState.counter.value + 1;"))
        val pubspec = result.fileContent("pubspec.yaml")
        assertFalse(pubspec.contains("provider:"))
        val main = result.fileContent("lib/main.dart")
        assertFalse(main.contains("ChangeNotifierProvider"))
    }

    @Test
    fun statefulStrategyKeepsStateInScreen() {
        val backend =
            FlutterBackend(
                FlutterOptions(stateStrategy = FlutterStateStrategy.STATEFUL),
            )
        val result = backend.generate(FlutterFixtures.counterDocument())
        assertFalse(result.paths().contains("lib/state/app_state.dart"))
        val screen = result.fileContent("lib/screens/counter_screen.dart")
        assertTrue(screen.contains("class CounterScreen extends StatefulWidget"))
        assertTrue(screen.contains("int counter = 0;"))
        assertTrue(screen.contains("setState(() { counter = counter + 1; });"))
        assertTrue(screen.contains("'\${counter}'"))
        val pubspec = result.fileContent("pubspec.yaml")
        assertFalse(pubspec.contains("provider:"))
    }

    @Test
    fun noneStrategyDeclaresLosses() {
        val backend =
            FlutterBackend(
                FlutterOptions(stateStrategy = FlutterStateStrategy.NONE),
            )
        val result = backend.generate(FlutterFixtures.counterDocument())
        assertFalse(result.paths().contains("lib/state/app_state.dart"))
        assertTrue(result.losses.any { it.contains("none") })
        val screen = result.fileContent("lib/screens/counter_screen.dart")
        assertFalse(screen.contains("state.counter"))
    }

    @Test
    fun inlineActionStrategyDropsCustomActions() {
        val backend =
            FlutterBackend(
                FlutterOptions(actionStrategy = FlutterActionStrategy.INLINE),
            )
        val result = backend.generate(FlutterFixtures.lossyDocument())
        assertFalse(result.paths().contains("lib/actions/app_actions.dart"))
        val screen = result.fileContent("lib/screens/home_screen.dart")
        assertTrue(screen.contains("onPressed: () {}"))
        assertTrue(result.losses.any { it.contains("launchRocket") })
    }

    @Test
    fun callbacksActionStrategyRoutesEverything() {
        val backend =
            FlutterBackend(
                FlutterOptions(actionStrategy = FlutterActionStrategy.CALLBACKS),
            )
        val result = backend.generate(FlutterFixtures.counterDocument())
        val actions = result.fileContent("lib/actions/app_actions.dart")
        assertTrue(actions.contains("void increment(BuildContext context);"))
        val screen = result.fileContent("lib/screens/counter_screen.dart")
        assertTrue(screen.contains("appActions.increment(context);"))
    }

    @Test
    fun routesTableStrategy() {
        val backend =
            FlutterBackend(
                FlutterOptions(navigationStrategy = FlutterNavigationStrategy.ROUTES_TABLE),
            )
        val result = backend.generate(FlutterFixtures.loginDocument())
        assertFalse(result.paths().contains("lib/navigation/app_router.dart"))
        val app = result.fileContent("lib/app.dart")
        assertTrue(app.contains("routes: {"))
        assertTrue(app.contains("'/login': (context) => const LoginScreen(),"))
        assertTrue(app.contains("'/reset': (context) => const ResetScreen(),"))
        assertTrue(app.contains("initialRoute: '/login'"))
    }

    @Test
    fun noNavigationStrategy() {
        val backend =
            FlutterBackend(
                FlutterOptions(navigationStrategy = FlutterNavigationStrategy.NONE),
            )
        val result = backend.generate(FlutterFixtures.loginDocument())
        val app = result.fileContent("lib/app.dart")
        assertTrue(app.contains("home: const LoginScreen(),"))
        assertTrue(result.losses.any { it.contains("navigation is disabled") })
    }

    @Test
    fun optionsValidation() {
        assertTrue(FlutterOptions().validate().isEmpty())
        assertTrue(
            FlutterOptions(packageName = "Bad Name")
                .validate()
                .any { it.contains("packageName") },
        )
        assertTrue(
            FlutterOptions(packageName = "class")
                .validate()
                .any { it.contains("reserved") },
        )
        assertTrue(
            FlutterOptions(version = "banana")
                .validate()
                .any { it.contains("version") },
        )
        assertTrue(
            FlutterOptions(lineLength = 10)
                .validate()
                .any { it.contains("lineLength") },
        )
        assertTrue(
            FlutterOptions(initialRoute = "home")
                .validate()
                .any { it.contains("initialRoute") },
        )
        assertTrue(FlutterOptions.isValidPackageName("my_app2"))
        assertFalse(FlutterOptions.isValidPackageName("2app"))
        assertFalse(FlutterOptions.isValidPackageName("MyApp"))
    }

    @Test
    fun resolvedAppName() {
        assertEquals(
            "Explicit",
            FlutterOptions(appName = "Explicit").resolvedAppName("Doc"),
        )
        assertEquals("Doc", FlutterOptions().resolvedAppName("Doc"))
        assertEquals(
            "Lutter App",
            FlutterOptions().resolvedAppName(""),
        )
    }

    @Test
    fun customActionsCollected() {
        val actions = FlutterActions.customActions(FlutterFixtures.loginDocument())
        assertEquals(listOf("submitLogin"), actions)
        val lossy = FlutterActions.customActions(FlutterFixtures.lossyDocument())
        assertEquals(listOf("launchRocket"), lossy)
        assertTrue(FlutterActions.customActions(FlutterFixtures.helloDocument()).isEmpty())
    }

    @Test
    fun localStateAnalysis() {
        val fields =
            FlutterLocalStateAnalysis.analyze(
                FlutterFixtures
                    .loginDocument()
                    .screens
                    .first()
                    .root,
            )
        val controllers = fields.filter { it.isController }
        assertEquals(2, controllers.size)
        assertEquals(
            listOf("emailController", "passwordController"),
            controllers.map { it.name },
        )
        val settingsFields =
            FlutterLocalStateAnalysis.analyze(
                FlutterFixtures
                    .settingsDocument()
                    .screens
                    .first()
                    .root,
            )
        assertTrue(settingsFields.any { it.name == "notificationsValue" && it.dartType == "bool" })
    }
}
