package dev.rotalex.lutter.codegen.multitarget.flutter

import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtResource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Localisation generation tests.
 */
class FlutterLocalizationTest {
    @Test
    fun arbGeneratedFromStringResources() {
        val result = FlutterBackend().generate(FlutterFixtures.resourcesDocument())
        val arb = result.fileContent("lib/l10n/app_en.arb")
        assertTrue(arb.contains("\"@@locale\": \"en\""))
        assertTrue(arb.contains("\"appTitle\": \"My App\""))
        assertTrue(arb.contains("\"welcomeMessage\": \"Welcome!\""))
        assertTrue(arb.contains("\"@appTitle\""))
        val yaml = result.fileContent("l10n.yaml")
        assertTrue(yaml.contains("arb-dir: lib/l10n"))
        assertTrue(yaml.contains("template-arb-file: app_en.arb"))
        assertTrue(yaml.contains("output-localization-file: app_localizations.dart"))
    }

    @Test
    fun pubspecAndAppWiring() {
        val result = FlutterBackend().generate(FlutterFixtures.resourcesDocument())
        val pubspec = result.fileContent("pubspec.yaml")
        assertTrue(pubspec.contains("flutter_localizations:"))
        assertTrue(pubspec.contains("generate: true"))
        val app = result.fileContent("lib/app.dart")
        assertTrue(app.contains("import 'l10n/app_localizations.dart';"))
        assertTrue(app.contains("localizationsDelegates: AppLocalizations.localizationsDelegates"))
        assertTrue(app.contains("supportedLocales: AppLocalizations.supportedLocales"))
    }

    @Test
    fun noLocalizationWithoutStrings() {
        val result = FlutterBackend().generate(FlutterFixtures.helloDocument())
        assertFalse(result.paths().contains("l10n.yaml"))
        assertFalse(result.paths().contains("lib/l10n/app_en.arb"))
        assertFalse(result.fileContent("pubspec.yaml").contains("flutter_localizations"))
        assertFalse(result.fileContent("lib/app.dart").contains("AppLocalizations"))
    }

    @Test
    fun jsonEscaping() {
        assertEquals("\"plain\"", FlutterLocalization.jsonString("plain"))
        assertEquals("\"a\\\"b\"", FlutterLocalization.jsonString("a\"b"))
        assertEquals("\"a\\nb\"", FlutterLocalization.jsonString("a\nb"))
        assertEquals("\"\\u0001\"", FlutterLocalization.jsonString("\u0001"))
    }

    @Test
    fun placeholdersExtracted() {
        assertEquals(
            listOf("name", "count"),
            FlutterLocalization.placeholders("Hello {name}, you have {count} messages"),
        )
        assertEquals(
            listOf("name"),
            FlutterLocalization.placeholders("{name} and {name} again"),
        )
        assertTrue(FlutterLocalization.placeholders("No placeholders").isEmpty())
        assertTrue(FlutterLocalization.placeholders("{not valid}").isEmpty())
    }

    @Test
    fun unbalancedPlaceholdersWarned() {
        val document =
            FlutterFixtures.document(
                resources =
                    listOf(
                        MtResource(MtId("r1"), "string", "greeting", "Hello {name"),
                    ),
                screens = FlutterFixtures.helloDocument().screens,
            )
        val result = FlutterBackend().generate(document)
        assertTrue(
            result.diagnostics.any {
                it.message.contains("unbalanced placeholder")
            },
        )
    }

    @Test
    fun needsLocalizationCheck() {
        assertTrue(
            FlutterLocalization.needsLocalization(FlutterFixtures.resourcesDocument()),
        )
        assertFalse(
            FlutterLocalization.needsLocalization(FlutterFixtures.helloDocument()),
        )
    }
}
