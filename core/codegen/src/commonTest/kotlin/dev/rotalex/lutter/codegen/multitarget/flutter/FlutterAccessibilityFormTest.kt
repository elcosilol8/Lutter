package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Accessibility audit, form validation and responsive helper tests.
 */
class FlutterAccessibilityFormTest {
    @Test
    fun iconWithoutLabelWarned() {
        val document =
            FlutterFixtures.document(
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "home",
                            "Home",
                            FlutterFixtures.node(
                                "root",
                                "Icon",
                                "icon" to FlutterFixtures.text("delete"),
                                "onClick" to FlutterFixtures.text("deleteItem"),
                            ),
                            route = "/",
                        ),
                    ),
            )
        val result = FlutterBackend().generate(document)
        assertTrue(
            result.diagnostics.any {
                it.code == FlutterAccessibility.MISSING_LABEL
            },
        )
    }

    @Test
    fun labelledIconNotWarned() {
        val document =
            FlutterFixtures.document(
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "home",
                            "Home",
                            FlutterFixtures.node(
                                "root",
                                "Icon",
                                "icon" to FlutterFixtures.text("delete"),
                                "onClick" to FlutterFixtures.text("deleteItem"),
                                "contentDescription" to FlutterFixtures.text("Delete item"),
                            ),
                            route = "/",
                        ),
                    ),
            )
        val result = FlutterBackend().generate(document)
        assertFalse(
            result.diagnostics.any {
                it.code == FlutterAccessibility.MISSING_LABEL
            },
        )
        val screen = result.fileContent("lib/screens/home_screen.dart")
        assertTrue(screen.contains("semanticLabel: 'Delete item'"))
    }

    @Test
    fun imageWithoutDescriptionWarned() {
        val document =
            FlutterFixtures.document(
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "home",
                            "Home",
                            FlutterFixtures.node(
                                "root",
                                "Image",
                                "src" to FlutterFixtures.text("assets/images/a.png"),
                            ),
                            route = "/",
                        ),
                    ),
            )
        val summary = FlutterAccessibility.summarize(document)
        assertEquals(1, summary[FlutterAccessibility.MISSING_LABEL])
    }

    @Test
    fun decorativeImageNotWarned() {
        val document =
            FlutterFixtures.document(
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "home",
                            "Home",
                            FlutterFixtures.node(
                                "root",
                                "Image",
                                "src" to FlutterFixtures.text("assets/images/a.png"),
                                "excludeSemantics" to FlutterFixtures.bool(true),
                            ),
                            route = "/",
                        ),
                    ),
            )
        assertTrue(FlutterAccessibility.summarize(document).isEmpty())
    }

    @Test
    fun smallTapTargetWarned() {
        val document =
            FlutterFixtures.document(
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "home",
                            "Home",
                            FlutterFixtures.node(
                                "root",
                                "Button",
                                "text" to FlutterFixtures.text("Tiny"),
                                "width" to FlutterFixtures.number(32.0),
                                "height" to FlutterFixtures.number(32.0),
                            ),
                            route = "/",
                        ),
                    ),
            )
        val result = FlutterBackend().generate(document)
        assertTrue(
            result.diagnostics.any {
                it.code == FlutterAccessibility.SMALL_TAP_TARGET
            },
        )
    }

    @Test
    fun smallTextWarned() {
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
                                "text" to FlutterFixtures.text("Fine print"),
                                "fontSize" to FlutterFixtures.number(9.0),
                            ),
                            route = "/",
                        ),
                    ),
            )
        assertTrue(
            FlutterAccessibility
                .summarize(document)
                .containsKey(FlutterAccessibility.SMALL_TEXT),
        )
    }

    @Test
    fun lowContrastWarned() {
        val document =
            FlutterFixtures.document(
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "home",
                            "Home",
                            FlutterFixtures.node(
                                "root",
                                "Box",
                                "background" to MtValue.Color(0xFFFFFFFF),
                                children =
                                    listOf(
                                        FlutterFixtures.node(
                                            "label",
                                            "Text",
                                            "text" to FlutterFixtures.text("Pale"),
                                            "color" to MtValue.Color(0xFFCCCCCC),
                                        ),
                                    ),
                            ),
                            route = "/",
                        ),
                    ),
            )
        val result = FlutterBackend().generate(document)
        assertTrue(
            result.diagnostics.any {
                it.code == FlutterAccessibility.LOW_CONTRAST
            },
        )
    }

    @Test
    fun goodContrastNotWarned() {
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
                                "text" to FlutterFixtures.text("Readable"),
                                "color" to MtValue.Color(0xFF111111),
                            ),
                            route = "/",
                        ),
                    ),
            )
        assertFalse(
            FlutterAccessibility
                .summarize(document)
                .containsKey(FlutterAccessibility.LOW_CONTRAST),
        )
        assertEquals("4.5", FlutterAccessibility.formatRatio(4.54))
        assertEquals("21.0", FlutterAccessibility.formatRatio(21.0))
    }

    private fun validatedFormDocument() =
        FlutterFixtures.document(
            name = "Signup",
            screens =
                listOf(
                    FlutterFixtures.screen(
                        "signup",
                        "Signup",
                        FlutterFixtures.node(
                            "root",
                            "Column",
                            "padding" to FlutterFixtures.number(24.0),
                            "gap" to FlutterFixtures.number(16.0),
                            children =
                                listOf(
                                    FlutterFixtures.node(
                                        "email",
                                        "TextField",
                                        "label" to FlutterFixtures.text("Email"),
                                        "value" to FlutterFixtures.binding("email"),
                                        "keyboardType" to FlutterFixtures.text("email"),
                                        "validation" to FlutterFixtures.text("required|email"),
                                    ),
                                    FlutterFixtures.node(
                                        "password",
                                        "TextField",
                                        "label" to FlutterFixtures.text("Password"),
                                        "value" to FlutterFixtures.binding("password"),
                                        "obscureText" to FlutterFixtures.bool(true),
                                        "validation" to FlutterFixtures.text("required|minLength:8"),
                                    ),
                                    FlutterFixtures.node(
                                        "confirm",
                                        "TextField",
                                        "label" to FlutterFixtures.text("Confirm password"),
                                        "obscureText" to FlutterFixtures.bool(true),
                                        "validation" to FlutterFixtures.text("required|match:password"),
                                    ),
                                    FlutterFixtures.node(
                                        "submit",
                                        "Button",
                                        "text" to FlutterFixtures.text("Create account"),
                                        "onClick" to FlutterFixtures.text("submit:signup"),
                                    ),
                                ),
                        ),
                        route = "/signup",
                    ),
                ),
        )

    @Test
    fun validatedFieldsBecomeTextFormFields() {
        val result = FlutterBackend().generate(validatedFormDocument())
        val screen = result.fileContent("lib/screens/signup_screen.dart")
        assertTrue(screen.contains("TextFormField("))
        assertTrue(screen.contains("AppValidators.compose(["))
        assertTrue(screen.contains("AppValidators.required('Email is required')"))
        assertTrue(screen.contains("AppValidators.email()"))
        assertTrue(screen.contains("AppValidators.minLength(8)"))
        assertTrue(screen.contains("AppValidators.matchController(passwordController"))
        assertTrue(screen.contains("AutovalidateMode.onUserInteraction"))
        assertTrue(screen.contains("import '../forms/app_validators.dart';"))
    }

    @Test
    fun formWrapperAndSubmitValidation() {
        val result = FlutterBackend().generate(validatedFormDocument())
        val screen = result.fileContent("lib/screens/signup_screen.dart")
        assertTrue(screen.contains("final GlobalKey<FormState> formKey = GlobalKey<FormState>();"))
        assertTrue(screen.contains("Form("))
        assertTrue(screen.contains("key: formKey"))
        assertTrue(screen.contains("if (!(formKey.currentState?.validate() ?? false)) return;"))
        assertTrue(screen.contains("appActions.submitSignup(context);"))
    }

    @Test
    fun validatorsFileGenerated() {
        val result = FlutterBackend().generate(validatedFormDocument())
        val validators = result.fileContent("lib/forms/app_validators.dart")
        assertTrue(validators.contains("abstract final class AppValidators"))
        assertTrue(validators.contains("static FormFieldValidator<String> compose("))
        assertTrue(validators.contains("static FormFieldValidator<String> required("))
        assertTrue(validators.contains("static FormFieldValidator<String> email("))
        assertTrue(validators.contains("static FormFieldValidator<String> minLength("))
        assertTrue(validators.contains("static FormFieldValidator<String> matchController("))
        assertTrue(DartSourceCheck.isClean(validators))
    }

    @Test
    fun noValidatorsWithoutValidation() {
        val result = FlutterBackend().generate(FlutterFixtures.loginDocument())
        assertFalse(result.paths().contains("lib/forms/app_validators.dart"))
        val screen = result.fileContent("lib/screens/login_screen.dart")
        assertFalse(screen.contains("TextFormField"))
        assertFalse(screen.contains("formKey"))
    }

    @Test
    fun validationRuleParsing() {
        val node =
            FlutterFixtures.node(
                "f",
                "TextField",
                "validation" to FlutterFixtures.text("required|minLength:8|email"),
            )
        val rules = FlutterFormValidation.rulesOf(node)
        assertEquals(listOf("required", "minLength", "email"), rules.map { it.name })
        assertEquals("8", rules[1].argument)
        val listNode =
            FlutterFixtures.node(
                "f",
                "TextField",
                "validation" to
                    MtValue.ListValue(
                        listOf(FlutterFixtures.text("required"), FlutterFixtures.text("url")),
                    ),
            )
        assertEquals(
            listOf("required", "url"),
            FlutterFormValidation.rulesOf(listNode).map { it.name },
        )
        assertTrue(FlutterFormValidation.isValidatedField(node))
        assertFalse(
            FlutterFormValidation.isValidatedField(
                FlutterFixtures.node("t", "Text", "text" to FlutterFixtures.text("x")),
            ),
        )
    }

    @Test
    fun unknownValidationRuleWarned() {
        val document =
            FlutterFixtures.document(
                screens =
                    listOf(
                        FlutterFixtures.screen(
                            "home",
                            "Home",
                            FlutterFixtures.node(
                                "root",
                                "TextField",
                                "label" to FlutterFixtures.text("Code"),
                                "validation" to FlutterFixtures.text("required|telepathy"),
                            ),
                            route = "/",
                        ),
                    ),
            )
        val result = FlutterBackend().generate(document)
        assertTrue(result.diagnostics.any { it.message.contains("telepathy") })
    }

    @Test
    fun responsiveHelpersGenerated() {
        val result = FlutterBackend().generate(FlutterFixtures.helloDocument())
        val responsive = result.fileContent("lib/theme/responsive.dart")
        assertTrue(responsive.contains("abstract final class Breakpoints"))
        assertTrue(responsive.contains("static const double medium = 600.0;"))
        assertTrue(responsive.contains("static const double expanded = 840.0;"))
        assertTrue(responsive.contains("class ResponsiveBuilder extends StatelessWidget"))
        assertTrue(responsive.contains("enum WindowSizeClass"))
        assertTrue(responsive.contains("extension ResponsiveContext on BuildContext"))
        assertTrue(DartSourceCheck.isClean(responsive))
    }

    @Test
    fun breakpointMath() {
        assertEquals("compact", FlutterResponsive.sizeClassForWidth(360.0))
        assertEquals("medium", FlutterResponsive.sizeClassForWidth(700.0))
        assertEquals("expanded", FlutterResponsive.sizeClassForWidth(1000.0))
        assertEquals("large", FlutterResponsive.sizeClassForWidth(1300.0))
        assertEquals("extraLarge", FlutterResponsive.sizeClassForWidth(1920.0))
        assertEquals(16.0, FlutterResponsive.pagePaddingForWidth(360.0))
        assertEquals(24.0, FlutterResponsive.pagePaddingForWidth(700.0))
        assertEquals(32.0, FlutterResponsive.pagePaddingForWidth(1200.0))
        assertEquals(2, FlutterResponsive.gridColumnsForWidth(360.0))
        assertEquals(3, FlutterResponsive.gridColumnsForWidth(700.0))
        assertEquals(4, FlutterResponsive.gridColumnsForWidth(1000.0))
        assertEquals(6, FlutterResponsive.gridColumnsForWidth(1600.0))
    }
}
