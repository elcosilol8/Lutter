package dev.rotalex.lutter.cli.multitarget

import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** JSON parser and writer tests. */
class CliJsonTest {
    /** Scalars parse and round-trip. */
    @Test
    fun scalars() {
        assertEquals(CliJson.Str("hi"), CliJsonParser.parse("\"hi\""))
        assertEquals(CliJson.Bool(true), CliJsonParser.parse("true"))
        assertEquals(CliJson.Null, CliJsonParser.parse("null"))
        assertEquals(42L, CliJsonParser.parse("42").asLongOrNull())
        assertEquals(-1.5, CliJsonParser.parse("-1.5").asDoubleOrNull())
        assertEquals(1000.0, CliJsonParser.parse("1e3").asDoubleOrNull())
    }

    /** Nested structures round-trip through the writer. */
    @Test
    fun roundTrip() {
        val text = """{"a":[1,2,{"b":"c"}],"d":null,"e":true}"""
        val parsed = CliJsonParser.parse(text)
        assertEquals(text, CliJsonWriter.write(parsed))
        val pretty = CliJsonWriter.write(parsed, pretty = true)
        assertTrue(parsed.deepEquals(CliJsonParser.parse(pretty)))
    }

    /** String escapes including surrogate pairs round-trip. */
    @Test
    fun escapes() {
        val parsed = CliJsonParser.parse("\"a\\nb\\u0041\\ud83d\\ude00\"")
        assertEquals("a\nbA\uD83D\uDE00", parsed.asStringOrNull())
        val written = CliJsonWriter.write(CliJson.Str("quote \" backslash \\ tab\t"))
        assertEquals("quote \" backslash \\ tab\t", CliJsonParser.parse(written).asStringOrNull())
    }

    /** Duplicate keys are rejected. */
    @Test
    fun duplicateKeys() {
        assertFailsWith<CliJsonException> { CliJsonParser.parse("""{"a":1,"a":2}""") }
    }

    /** Trailing content and trailing commas are rejected. */
    @Test
    fun trailing() {
        assertFailsWith<CliJsonException> { CliJsonParser.parse("{} extra") }
        assertFailsWith<CliJsonException> { CliJsonParser.parse("[1,]") }
        assertFailsWith<CliJsonException> { CliJsonParser.parse("""{"a":1,}""") }
    }

    /** Malformed numbers are rejected. */
    @Test
    fun badNumbers() {
        assertFailsWith<CliJsonException> { CliJsonParser.parse("01") }
        assertFailsWith<CliJsonException> { CliJsonParser.parse("1.") }
        assertFailsWith<CliJsonException> { CliJsonParser.parse("-") }
        assertFailsWith<CliJsonException> { CliJsonParser.parse("1e") }
    }

    /** Error positions are reported. */
    @Test
    fun errorPosition() {
        val error =
            assertFailsWith<CliJsonException> {
                CliJsonParser.parse("{\n  \"a\": tru\n}")
            }
        assertEquals(2, error.line)
        assertTrue(error.column > 1)
    }

    /** Deep nesting is bounded. */
    @Test
    fun depthLimit() {
        val deep = "[".repeat(300) + "]".repeat(300)
        assertFailsWith<CliJsonException> { CliJsonParser.parse(deep) }
    }

    /** Sorted keys produce canonical output. */
    @Test
    fun canonical() {
        val parsed = CliJsonParser.parse("""{"b":1,"a":{"d":4,"c":3}}""")
        assertEquals(
            """{"a":{"c":3,"d":4},"b":1}""",
            CliJsonWriter.write(parsed.canonical()),
        )
    }
}

/** Document codec tests. */
class MtDocumentCodecTest {
    /** Sample document round-trips exactly. */
    @Test
    fun sampleRoundTrip() {
        val document = MtSampleDocument.create("shop")
        val decoded = MtDocumentCodec.decodeText(MtDocumentCodec.encodeText(document))
        assertEquals(document, decoded)
    }

    /** Shorthand scalars decode as text, number and bool. */
    @Test
    fun shorthandValues() {
        val document =
            MtDocumentCodec.decodeText(
                """
                {"id":"d","name":"D","screens":[{"id":"s","name":"S","route":"/s",
                "root":{"id":"r","kind":"Column","props":{"padding":8,"visible":true},
                "children":[{"id":"t","kind":"Text","props":{"text":"hi"}}]}}]}
                """.trimIndent(),
            )
        val root = document.screens[0].root
        assertEquals(MtValue.Number(8.0), root.prop("padding"))
        assertEquals(MtValue.Bool(true), root.prop("visible"))
        assertEquals("hi", root.children[0].textProp("text"))
    }

    /** Tagged color, token and binding values decode. */
    @Test
    fun taggedValues() {
        val document =
            MtDocumentCodec.decodeText(
                """
                {"id":"d","name":"D","screens":[{"id":"s","name":"S",
                "root":{"id":"t","kind":"Text","props":{
                  "text":{"type":"binding","path":"user.name"},
                  "color":{"type":"color","value":"#FF112233"},
                  "background":{"type":"token","name":"color.surface"}}}}]}
                """.trimIndent(),
            )
        val root = document.screens[0].root
        assertEquals(MtValue.Binding("user.name"), root.prop("text"))
        assertEquals(MtValue.Color(0xFF112233), root.prop("color"))
        assertEquals(MtValue.TokenRef("color.surface"), root.prop("background"))
    }

    /** Unknown fields fail with a path. */
    @Test
    fun unknownField() {
        val error =
            assertFailsWith<MtDocumentDecodeException> {
                MtDocumentCodec.decodeText("""{"id":"d","name":"D","banana":1}""")
            }
        assertTrue(error.message!!.contains("banana"))
    }

    /** Missing required fields fail. */
    @Test
    fun missingField() {
        assertFailsWith<MtDocumentDecodeException> {
            MtDocumentCodec.decodeText("""{"name":"D"}""")
        }
    }

    /** Unsupported schema version fails. */
    @Test
    fun schemaVersion() {
        assertFailsWith<MtDocumentDecodeException> {
            MtDocumentCodec.decodeText("""{"id":"d","name":"D","schemaVersion":99}""")
        }
    }

    /** Color parsing covers short, rgb and argb forms. */
    @Test
    fun colors() {
        assertEquals(0xFFAABBCC, MtDocumentCodec.parseColorString("#abc"))
        assertEquals(0xFF112233, MtDocumentCodec.parseColorString("#112233"))
        assertEquals(0x80112233, MtDocumentCodec.parseColorString("#80112233"))
        assertNull(MtDocumentCodec.parseColorString("red"))
        assertNull(MtDocumentCodec.parseColorString("#12345"))
        assertEquals("#FF112233", MtDocumentCodec.formatColor(0xFF112233))
    }
}

/** Argument parser tests. */
class CliArgParserTest {
    private fun parse(vararg tokens: String): CliParsedArgs {
        val spec = MtCliCommands.GENERATE
        return CliArgParser.parse(spec, tokens.toList())
    }

    /** Long options with separate and inline values. */
    @Test
    fun longOptions() {
        val parsed = parse("app.json", "--target", "flutter", "--out=build", "--dry-run")
        assertEquals(listOf("flutter"), parsed.values("target"))
        assertEquals("build", parsed.value("out"))
        assertTrue(parsed.flag("dry-run"))
        assertEquals("app.json", parsed.positional(0))
    }

    /** CSV and repeated target options accumulate. */
    @Test
    fun csvTargets() {
        val parsed = parse("--target", "flutter,html-css", "--target", "swiftui")
        assertEquals(
            listOf("flutter", "html-css", "swiftui"),
            parsed.values("target").flatMap { it.split(',') },
        )
    }

    /** Short flags combine and short values attach. */
    @Test
    fun shortOptions() {
        val parsed = parse("-fq", "-tflutter")
        assertTrue(parsed.flag("force"))
        assertTrue(parsed.flag("quiet"))
        assertEquals(listOf("flutter"), parsed.values("target"))
    }

    /** Double dash stops option parsing. */
    @Test
    fun doubleDash() {
        val parsed = parse("--", "--not-an-option")
        assertEquals("--not-an-option", parsed.positional(0))
    }

    /** Unknown option suggests the closest name. */
    @Test
    fun unknownOptionSuggestion() {
        val error = assertFailsWith<CliUsageException> { parse("--taget", "flutter") }
        assertTrue(error.hint!!.contains("--target"))
    }

    /** Choice validation rejects bad format values. */
    @Test
    fun choiceValidation() {
        assertFailsWith<CliUsageException> { parse("--format", "yaml") }
    }

    /** Duplicate single-value options are rejected. */
    @Test
    fun duplicateSingle() {
        assertFailsWith<CliUsageException> { parse("--out", "a", "--out", "b") }
    }

    /** Missing option value is rejected. */
    @Test
    fun missingValue() {
        assertFailsWith<CliUsageException> { parse("--out") }
    }

    /** Environment provides defaults, flags override them. */
    @Test
    fun envDefaults() {
        val spec = MtCliCommands.VALIDATE
        val fromEnv =
            CliArgParser.parse(
                spec,
                listOf("app.json"),
                mapOf("LUTTER_FORMAT" to "json"),
            )
        assertEquals("json", fromEnv.value("format"))
        val overridden =
            CliArgParser.parse(
                spec,
                listOf("app.json", "--format", "human"),
                mapOf("LUTTER_FORMAT" to "json"),
            )
        assertEquals("human", overridden.value("format"))
    }

    /** Command resolution handles aliases and suggestions. */
    @Test
    fun resolveCommand() {
        val (spec, rest) =
            CliArgParser.resolveCommand(
                listOf("codegen", "app.json"),
                MtCliCommands.all,
            )
        assertEquals("generate", spec.name)
        assertEquals(listOf("app.json"), rest)
        val error =
            assertFailsWith<CliUsageException> {
                CliArgParser.resolveCommand(listOf("genrate"), MtCliCommands.all)
            }
        assertTrue(error.hint!!.contains("generate"))
    }

    /** Edit distance basics. */
    @Test
    fun editDistance() {
        assertEquals(0, CliArgParser.editDistance("same", "same"))
        assertEquals(1, CliArgParser.editDistance("cat", "bat"))
        assertEquals(3, CliArgParser.editDistance("", "abc"))
    }
}

/** Project configuration tests. */
class MtProjectConfigTest {
    /** Configuration round-trips through JSON. */
    @Test
    fun roundTrip() {
        val config =
            MtProjectConfig(
                name = "shop",
                document = "app.json",
                outputDir = "out",
                targets = listOf(MtTarget.FLUTTER, MtTarget.SWIFTUI),
                strict = true,
                format = "json",
                documents = listOf("extra.json"),
                targetOptions = mapOf(MtTarget.FLUTTER to mapOf("package" to "shop")),
            )
        val decoded = MtProjectConfig.decodeText(config.toText(), root = "/p")
        assertEquals(config.copy(root = "/p"), decoded)
    }

    /** Unknown fields and targets are rejected. */
    @Test
    fun rejectsUnknown() {
        assertFailsWith<CliException> {
            MtProjectConfig.decodeText("""{"banana":1}""")
        }
        assertFailsWith<CliException> {
            MtProjectConfig.decodeText("""{"targets":["banana"]}""")
        }
    }

    /** Unsafe document paths are problems. */
    @Test
    fun unsafePaths() {
        val config = MtProjectConfig(document = "../escape.json")
        assertTrue(config.problems().isNotEmpty())
    }

    /** Target parsing accepts ids, aliases and enum names. */
    @Test
    fun targetParsing() {
        assertEquals(MtTarget.COMPOSE_MP, MtTargets.parse("compose"))
        assertEquals(MtTarget.COMPOSE_MP, MtTargets.parse("COMPOSE_MP"))
        assertEquals(MtTarget.HTML_CSS, MtTargets.parse("html"))
        assertEquals(
            listOf(MtTarget.FLUTTER, MtTarget.SWIFTUI),
            MtTargets.parseList("flutter, swiftui"),
        )
        assertFailsWith<CliUsageException> { MtTargets.parse("banana") }
        assertFailsWith<CliUsageException> { MtTargets.parseList("flutter,flutter") }
    }
}

/** Engine command tests against the in-memory file system. */
class MtCliEngineTest {
    /** Help and version succeed. */
    @Test
    fun helpAndVersion() {
        val engine = testEngine()
        assertEquals(0, engine.run(emptyList()).exitCode)
        assertTrue(engine.run(listOf("help")).human.contains("generate"))
        assertTrue(engine.run(listOf("help", "generate")).human.contains("--target"))
        assertTrue(engine.run(listOf("version")).human.contains(MtCliCommands.CLI_VERSION))
        assertEquals(CliExitCodes.USAGE, engine.run(listOf("banana")).exitCode)
    }

    /** Project init writes config and a valid document, refusing overwrite. */
    @Test
    fun projectInit() {
        val fs = InMemoryMtFileSystem()
        val engine = testEngine(fs)
        val result =
            engine.run(
                listOf("project", "init", "--name", "shop", "--target", "flutter,html-css"),
            )
        assertEquals(0, result.exitCode, result.renderHuman())
        assertTrue(fs.exists("/project/lutter.json"))
        assertTrue(fs.exists("/project/document.json"))
        val validate = engine.run(listOf("validate"))
        assertEquals(0, validate.exitCode, validate.renderHuman())
        val again = engine.run(listOf("project", "init"))
        assertEquals(CliExitCodes.IO, again.exitCode)
        val forced = engine.run(listOf("project", "init", "--force"))
        assertEquals(0, forced.exitCode)
    }

    /** Generate writes namespaced files plus a manifest; check detects staleness. */
    @Test
    fun generateAndCheck() {
        val fs = InMemoryMtFileSystem()
        seedProject(fs)
        val engine = testEngine(fs)
        val result = engine.run(listOf("generate"))
        assertEquals(0, result.exitCode, result.renderHuman())
        assertTrue(fs.exists("/project/generated/flutter/home.dart"))
        assertTrue(fs.exists("/project/generated/html-css/home.html"))
        assertTrue(fs.exists("/project/generated/lutter-manifest.json"))
        val check = engine.run(listOf("generate", "--check"))
        assertEquals(0, check.exitCode, check.renderHuman())
        fs.writeText("/project/generated/flutter/home.dart", "tampered")
        val stale = engine.run(listOf("generate", "--check"))
        assertEquals(CliExitCodes.VALIDATION, stale.exitCode)
    }

    /** Dry run writes nothing. */
    @Test
    fun generateDryRun() {
        val fs = InMemoryMtFileSystem()
        seedProject(fs)
        val engine = testEngine(fs)
        val result = engine.run(listOf("generate", "--dry-run"))
        assertEquals(0, result.exitCode)
        assertFalse(fs.exists("/project/generated/flutter/home.dart"))
        assertTrue(result.human.contains("Dry run"))
    }

    /** Missing backend exits with the backend code. */
    @Test
    fun generateMissingBackend() {
        val fs = InMemoryMtFileSystem()
        seedProject(fs)
        val engine = testEngine(fs, targets = listOf(MtTarget.FLUTTER))
        val result = engine.run(listOf("generate", "--target", "swiftui"))
        assertEquals(CliExitCodes.BACKEND, result.exitCode)
        assertEquals("backend-unavailable", result.errorCode)
    }

    /** Unsafe backend paths are rejected before writing. */
    @Test
    fun generateUnsafeBackendPath() {
        val fs = InMemoryMtFileSystem()
        seedProject(fs)
        val engine =
            MtCliEngine(
                backends =
                    MtBackendRegistry(
                        listOf(FakeBackend(MtTarget.FLUTTER, unsafePath = true)),
                    ),
                fs = fs,
                cwd = "/project",
            )
        val result = engine.run(listOf("generate", "--target", "flutter"))
        assertEquals(CliExitCodes.BACKEND, result.exitCode)
        assertFalse(fs.exists("/project/escape.txt"))
    }

    /** Validation failure blocks generation with exit 1. */
    @Test
    fun generateInvalidDocument() {
        val fs = InMemoryMtFileSystem()
        seedProject(fs)
        fs.writeText(
            "/project/document.json",
            """{"id":"d","name":"D","screens":[{"id":"s","name":"S",
               "root":{"id":"r","kind":"Banana"}}]}""",
        )
        val engine = testEngine(fs)
        assertEquals(CliExitCodes.VALIDATION, engine.run(listOf("validate")).exitCode)
        assertEquals(CliExitCodes.VALIDATION, engine.run(listOf("generate")).exitCode)
    }

    /** JSON output is a single envelope with ok and exitCode. */
    @Test
    fun jsonEnvelope() {
        val fs = InMemoryMtFileSystem()
        seedProject(fs)
        val engine = testEngine(fs)
        val (exitCode, output) = engine.runRendered(listOf("validate", "--format", "json"))
        assertEquals(0, exitCode)
        val parsed = CliJsonParser.parse(output)
        assertEquals(true, parsed.field("ok")?.asBoolOrNull())
        assertEquals(0, parsed.field("exitCode")?.asIntOrNull())
        assertEquals("validate", parsed.field("command")?.asStringOrNull())
        assertNotNull(parsed.field("data"))
    }

    /** Export writes a zip bundle and a directory bundle. */
    @Test
    fun exportBundles() {
        val fs = InMemoryMtFileSystem()
        seedProject(fs)
        val engine = testEngine(fs)
        val zip = engine.run(listOf("export", "--out", "bundle.zip"))
        assertEquals(0, zip.exitCode, zip.renderHuman())
        assertTrue(fs.exists("/project/bundle.zip"))
        assertTrue(fs.size("/project/bundle.zip") > 100)
        val dir = engine.run(listOf("export", "--out", "bundle"))
        assertEquals(0, dir.exitCode, dir.renderHuman())
        assertTrue(fs.exists("/project/bundle/document.json"))
        assertTrue(fs.exists("/project/bundle/manifest.json"))
        assertTrue(fs.exists("/project/bundle/generated/flutter/home.dart"))
    }

    /** Doctor passes on a seeded project and fails without a document. */
    @Test
    fun doctor() {
        val fs = InMemoryMtFileSystem()
        seedProject(fs)
        val engine = testEngine(fs)
        val ok = engine.run(listOf("doctor"))
        assertEquals(0, ok.exitCode, ok.renderHuman())
        assertTrue(ok.human.contains("check(s)"))
        val empty = testEngine(InMemoryMtFileSystem())
        val failing = empty.run(listOf("doctor"))
        assertEquals(CliExitCodes.VALIDATION, failing.exitCode)
    }

    /** Document commands report screens, stats and tree. */
    @Test
    fun documentCommands() {
        val fs = InMemoryMtFileSystem()
        seedProject(fs)
        val engine = testEngine(fs)
        assertTrue(engine.run(listOf("document", "list")).human.contains("document.json"))
        assertTrue(engine.run(listOf("document", "show")).human.contains("shop"))
        assertTrue(engine.run(listOf("document", "screens")).human.contains("/home"))
        assertTrue(engine.run(listOf("document", "stats")).human.contains("nodes"))
        val tree = engine.run(listOf("document", "tree", "--screen", "Home"))
        assertTrue(tree.human.contains("Scaffold"))
        assertTrue(tree.human.contains("Button"))
        assertEquals(
            CliExitCodes.IO,
            engine.run(listOf("document", "tree", "--screen", "Nope")).exitCode,
        )
    }

    /** Config get and set round-trip through the file. */
    @Test
    fun configCommands() {
        val fs = InMemoryMtFileSystem()
        seedProject(fs)
        val engine = testEngine(fs)
        assertEquals("shop", engine.run(listOf("config", "get", "name")).human)
        assertEquals(0, engine.run(listOf("config", "set", "strict", "true")).exitCode)
        assertEquals("true", engine.run(listOf("config", "get", "strict")).human)
        assertEquals(
            CliExitCodes.USAGE,
            engine.run(listOf("config", "set", "strict", "maybe")).exitCode,
        )
        assertEquals(0, engine.run(listOf("config", "validate")).exitCode)
        assertTrue(engine.run(listOf("config", "show")).human.contains("\"shop\""))
        assertTrue(engine.run(listOf("project", "info")).human.contains("flutter"))
    }

    /** Targets, kinds, props, diagnostics and schema commands. */
    @Test
    fun catalogCommands() {
        val engine = testEngine()
        assertTrue(engine.run(listOf("targets", "list")).human.contains("flutter"))
        assertTrue(engine.run(listOf("targets", "show", "flutter")).human.contains("Dart"))
        assertTrue(engine.run(listOf("kinds", "list")).human.contains("Column"))
        assertTrue(
            engine.run(listOf("kinds", "list", "--category", "input")).human.contains("Slider"),
        )
        assertTrue(engine.run(listOf("kinds", "show", "Button")).human.contains("label"))
        assertTrue(engine.run(listOf("props", "list")).human.contains("fontSize"))
        assertTrue(engine.run(listOf("diagnostics", "list")).human.contains("MT1003"))
        assertTrue(
            engine.run(listOf("diagnostics", "show", "MT1003")).human.contains("Fix:"),
        )
        assertTrue(engine.run(listOf("schema", "document")).human.contains("MtDocument"))
        assertTrue(engine.run(listOf("schema", "config")).human.contains("MtProjectConfig"))
        assertTrue(engine.run(listOf("schema", "generate")).human.contains("target"))
    }

    /** Diff reports identical and changed documents. */
    @Test
    fun diffCommand() {
        val fs = InMemoryMtFileSystem()
        seedProject(fs)
        fs.writeText(
            "/project/other.json",
            MtDocumentCodec.encodeText(MtSampleDocument.create("other")),
        )
        val engine = testEngine(fs)
        val same = engine.run(listOf("diff", "document.json", "document.json"))
        assertEquals(0, same.exitCode)
        val changed = engine.run(listOf("diff", "document.json", "other.json"))
        assertEquals(CliExitCodes.VALIDATION, changed.exitCode)
        assertTrue(changed.human.contains("name"))
    }

    /** Completion scripts mention commands for each shell. */
    @Test
    fun completion() {
        val engine = testEngine()
        for (shell in listOf("bash", "zsh", "fish")) {
            val result = engine.run(listOf("completion", shell))
            assertEquals(0, result.exitCode)
            assertTrue(result.human.contains("generate"), shell)
        }
        assertEquals(
            CliExitCodes.USAGE,
            engine.run(listOf("completion", "powershell")).exitCode,
        )
    }

    /** Missing document exits with the io code. */
    @Test
    fun missingDocument() {
        val engine = testEngine()
        val result = engine.run(listOf("validate", "nope.json"))
        assertEquals(CliExitCodes.IO, result.exitCode)
        assertEquals("document-not-found", result.errorCode)
    }
}

/** Validator behavior beyond per-kind and per-prop rules. */
class MtValidatorTest {
    /** Duplicate node ids, unknown tokens and bad bindings are errors. */
    @Test
    fun references() {
        val root =
            node(
                "root",
                "Column",
                children =
                    listOf(
                        node("dup", "Text", "text" to MtValue.Text("a")),
                        node("dup", "Text", "text" to MtValue.TokenRef("color.missing")),
                        node("b", "Text", "text" to MtValue.Binding("not a path")),
                    ),
            )
        val found = codes(docWith(root))
        assertTrue("MT3052" in found)
        assertTrue("MT3060" in found)
        assertTrue("MT3061" in found)
    }

    /** Sample document validates clean for every target. */
    @Test
    fun sampleValidEverywhere() {
        val document = MtSampleDocument.create("shop")
        for (target in MtTarget.entries) {
            val report =
                MtValidator.validate(
                    document,
                    MtValidationOptions(target = target),
                )
            assertEquals(0, report.errors, "$target: ${report.diagnostics}")
        }
    }

    /** Strict mode fails on warnings. */
    @Test
    fun strictWarnings() {
        val document = docWith(node("root", "Column"))
        val report = MtValidator.validate(document)
        assertTrue(report.passes(strict = false))
        assertFalse(report.passes(strict = true))
    }

    /** Zip writer produces a readable local header and crc. */
    @Test
    fun zipWriter() {
        val bytes = MtZipWriter.write(listOf("a.txt" to "hello", "dir/b.txt" to "world"))
        assertEquals(0x50, bytes[0].toInt() and 0xFF)
        assertEquals(0x4B, bytes[1].toInt() and 0xFF)
        assertEquals(0x3610A686L, MtZipWriter.crc32("hello".toByteArray(Charsets.UTF_8)))
    }

    /** Path normalization and safety. */
    @Test
    fun paths() {
        assertEquals("a/c", MtPaths.normalize("a/b/../c"))
        assertEquals("/a", MtPaths.normalize("/../a"))
        assertTrue(MtPaths.isSafeRelative("a/b.txt"))
        assertFalse(MtPaths.isSafeRelative("../escape"))
        assertFalse(MtPaths.isSafeRelative("/absolute"))
        assertEquals("b.txt", MtPaths.relativize("/a", "/a/b.txt"))
    }
}
