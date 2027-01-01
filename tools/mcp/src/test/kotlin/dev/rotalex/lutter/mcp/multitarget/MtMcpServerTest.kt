package dev.rotalex.lutter.mcp.multitarget

import dev.rotalex.lutter.model.multitarget.MtTarget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Protocol envelope and session tests. */
class McpProtocolTest {
    /** Initialize negotiates the protocol version and advertises tools. */
    @Test
    fun initialize() {
        val server = testServer(initialize = false)
        val envelope =
            server.call(
                "initialize",
                """{"protocolVersion":"2024-11-05","clientInfo":{"name":"agent","version":"2"}}""",
            )
        val result = envelope.field("result")!!
        assertEquals("2024-11-05", result.field("protocolVersion")?.asStringOrNull())
        assertNotNull(result.field("capabilities")?.field("tools"))
        assertEquals(
            "lutter-multitarget",
            result.field("serverInfo")?.field("name")?.asStringOrNull(),
        )
        assertTrue(server.session.initialized)
        assertEquals("agent", server.session.clientName)
    }

    /** Unknown client protocol falls back to the newest server version. */
    @Test
    fun initializeFallback() {
        val server = testServer(initialize = false)
        val envelope =
            server.call(
                "initialize",
                """{"protocolVersion":"1999-01-01"}""",
            )
        assertEquals(
            "2025-03-26",
            envelope.field("result")?.field("protocolVersion")?.asStringOrNull(),
        )
    }

    /** Calls before initialize fail with a typed error, ping still works. */
    @Test
    fun notInitialized() {
        val server = testServer(initialize = false)
        val envelope = server.call("tools/list")
        val error = envelope.field("error")!!
        assertEquals(
            McpErrorKind.NOT_INITIALIZED.rpcCode,
            error.field("code")?.asIntOrNull(),
        )
        assertEquals(
            "not-initialized",
            error.field("data")?.field("kind")?.asStringOrNull(),
        )
        assertNotNull(server.call("ping").field("result"))
    }

    /** Malformed JSON returns a parse error with null id. */
    @Test
    fun parseError() {
        val server = testServer()
        val envelope = McpJsonParser.parse(server.handle("{not json")!!)
        assertEquals(McpJson.Null, envelope.field("id"))
        assertEquals(
            McpErrorKind.PARSE_ERROR.rpcCode,
            envelope.field("error")?.field("code")?.asIntOrNull(),
        )
    }

    /** Bad envelope shapes return invalid request. */
    @Test
    fun invalidRequest() {
        val server = testServer()
        val envelope =
            McpJsonParser.parse(
                server.handle("""{"id":1,"method":"ping"}""")!!,
            )
        assertEquals(
            McpErrorKind.INVALID_REQUEST.rpcCode,
            envelope.field("error")?.field("code")?.asIntOrNull(),
        )
    }

    /** Unknown method returns method not found with known methods. */
    @Test
    fun unknownMethod() {
        val server = testServer()
        val envelope = server.call("banana/split")
        val error = envelope.field("error")!!
        assertEquals(McpErrorKind.METHOD_NOT_FOUND.rpcCode, error.field("code")?.asIntOrNull())
        assertTrue(
            error
                .field("data")
                ?.field("detail")
                ?.field("knownMethods")
                ?.asArrayOrEmpty()
                ?.isNotEmpty() == true,
        )
    }

    /** Notifications produce no response; cancellation is recorded. */
    @Test
    fun notifications() {
        val server = testServer()
        assertNull(
            server.handle(
                """{"jsonrpc":"2.0","method":"notifications/initialized"}""",
            ),
        )
        assertNull(
            server.handle(
                """{"jsonrpc":"2.0","method":"notifications/cancelled","params":{"requestId":7}}""",
            ),
        )
        assertTrue(server.session.isCancelled("n:7"))
    }

    /** Batch requests return a batch of responses, skipping notifications. */
    @Test
    fun batch() {
        val server = testServer()
        val response =
            server.handle(
                """[
              {"jsonrpc":"2.0","id":1,"method":"ping"},
              {"jsonrpc":"2.0","method":"notifications/initialized"},
              {"jsonrpc":"2.0","id":2,"method":"tools/list"}
            ]""",
            )
        val parsed = McpJsonParser.parse(response!!)
        assertEquals(2, parsed.asArrayOrEmpty().size)
    }

    /** Empty batch is an invalid request. */
    @Test
    fun emptyBatch() {
        val server = testServer()
        val envelope = McpJsonParser.parse(server.handle("[]")!!)
        assertEquals(
            McpErrorKind.INVALID_REQUEST.rpcCode,
            envelope.field("error")?.field("code")?.asIntOrNull(),
        )
    }

    /** Logging level validates against the known levels. */
    @Test
    fun logLevel() {
        val server = testServer()
        assertNotNull(server.call("logging/setLevel", """{"level":"debug"}""").field("result"))
        assertEquals("debug", server.session.logLevel)
        val bad = server.call("logging/setLevel", """{"level":"loud"}""")
        assertEquals(
            McpErrorKind.INVALID_PARAMS.rpcCode,
            bad.field("error")?.field("code")?.asIntOrNull(),
        )
    }
}

/** Tool behavior tests. */
class McpToolsTest {
    /** tools/list advertises every catalog tool with schemas. */
    @Test
    fun toolsList() {
        val server = testServer()
        val result = server.call("tools/list").field("result")!!
        val tools = result.field("tools")?.asArrayOrEmpty() ?: emptyList()
        assertEquals(McpToolCatalog.all.size, tools.size)
        val generate =
            tools.first {
                it.field("name")?.asStringOrNull() == "generate_code"
            }
        val schema = generate.field("inputSchema")!!
        assertNotNull(schema.field("properties")?.field("target"))
        assertEquals(
            true,
            generate.field("annotations")?.field("readOnlyHint")?.asBoolOrNull(),
        )
    }

    /** list_documents and read_document round-trip the sample. */
    @Test
    fun listAndRead() {
        val server = testServer()
        val listed = server.callTool("list_documents")
        assertEquals(2, listed.field("total")?.asIntOrNull())
        val read = server.callTool("read_document", """{"document":"shop"}""")
        assertEquals("shop", read.field("document")?.field("name")?.asStringOrNull())
        assertEquals(3, read.field("stats")?.field("nodes")?.asIntOrNull())
    }

    /** validate_document passes the sample and reports target losses. */
    @Test
    fun validate() {
        val server = testServer()
        val result =
            server.callTool(
                "validate_document",
                """{"document":"shop","target":"html-css"}""",
            )
        assertEquals(true, result.field("valid")?.asBoolOrNull())
        assertEquals(0, result.field("summary")?.field("errors")?.asIntOrNull())
    }

    /** generate_code returns files inline with checksums and losses. */
    @Test
    fun generate() {
        val server = testServer()
        val result =
            server.callTool(
                "generate_code",
                """{"document":"shop","target":"flutter"}""",
            )
        val files = result.field("files")?.asArrayOrEmpty() ?: emptyList()
        assertEquals(1, files.size)
        assertEquals("home.out", files[0].field("path")?.asStringOrNull())
        assertTrue(files[0].field("content")?.asStringOrNull()!!.contains("flutter"))
        assertEquals(16, files[0].field("checksum")?.asStringOrNull()?.length)
        assertEquals(1, result.field("losses")?.asArrayOrEmpty()?.size)
        val withoutContent =
            server.callTool(
                "generate_code",
                """{"document":"shop","target":"flutter","includeContent":false}""",
            )
        assertNull(
            withoutContent
                .field("files")
                ?.asArrayOrEmpty()
                ?.get(0)
                ?.field("content"),
        )
    }

    /** Missing backend is a typed tool error, not a protocol error. */
    @Test
    fun generateMissingBackend() {
        val server = testServer(targets = listOf(MtTarget.FLUTTER))
        assertTrue(
            server.toolIsError(
                "generate_code",
                """{"document":"shop","target":"swiftui"}""",
            ),
        )
        val result =
            server.callTool(
                "generate_code",
                """{"document":"shop","target":"swiftui"}""",
            )
        assertEquals(
            "backend-unavailable",
            result.field("error")?.field("kind")?.asStringOrNull(),
        )
    }

    /** diagnose_document combines validation, a11y and target readiness. */
    @Test
    fun diagnose() {
        val server = testServer()
        val result = server.callTool("diagnose_document", """{"document":"shop"}""")
        assertEquals(true, result.field("valid")?.asBoolOrNull())
        assertEquals(
            1,
            result.field("accessibility")?.field("interactive")?.asIntOrNull(),
        )
        assertEquals(0, result.field("accessibility")?.field("unlabeled")?.asIntOrNull())
        assertEquals(7, result.field("targets")?.asArrayOrEmpty()?.size)
    }

    /** Target tools describe registration state. */
    @Test
    fun targets() {
        val server = testServer(targets = listOf(MtTarget.FLUTTER))
        val listed = server.callTool("list_targets")
        val targets = listed.field("targets")?.asArrayOrEmpty() ?: emptyList()
        assertEquals(7, targets.size)
        val flutter = targets.first { it.field("id")?.asStringOrNull() == "flutter" }
        assertEquals(true, flutter.field("backendRegistered")?.asBoolOrNull())
        val described = server.callTool("describe_target", """{"target":"dart"}""")
        assertEquals("Flutter", described.field("name")?.asStringOrNull())
        assertTrue(server.toolIsError("describe_target", """{"target":"banana"}"""))
    }

    /** Stats, screens and search agree with the sample. */
    @Test
    fun statsScreensSearch() {
        val server = testServer()
        val stats = server.callTool("document_stats", """{"document":"shop"}""")
        assertEquals(1, stats.field("stats")?.field("screens")?.asIntOrNull())
        val screens = server.callTool("list_screens", """{"document":"shop"}""")
        assertEquals(
            "/home",
            screens
                .field("screens")
                ?.asArrayOrEmpty()
                ?.get(0)
                ?.field("route")
                ?.asStringOrNull(),
        )
        val byKind =
            server.callTool(
                "search_nodes",
                """{"document":"shop","kind":"Button"}""",
            )
        assertEquals(1, byKind.field("total")?.asIntOrNull())
        val byText =
            server.callTool(
                "search_nodes",
                """{"document":"shop","text":"welc"}""",
            )
        assertEquals(1, byText.field("total")?.asIntOrNull())
        val byProp =
            server.callTool(
                "search_nodes",
                """{"document":"shop","prop":"padding"}""",
            )
        assertEquals(1, byProp.field("total")?.asIntOrNull())
        assertTrue(server.toolIsError("search_nodes", """{"document":"shop"}"""))
    }

    /** Kind catalog and diagnostic explanations. */
    @Test
    fun kindsAndDiagnostics() {
        val server = testServer()
        val kinds = server.callTool("list_kinds", """{"category":"input"}""")
        val names =
            kinds
                .field("kinds")
                ?.asArrayOrEmpty()
                ?.mapNotNull { it.field("kind")?.asStringOrNull() } ?: emptyList()
        assertTrue("Slider" in names)
        assertFalse("Column" in names)
        val explained =
            server.callTool(
                "explain_diagnostic",
                """{"code":"MT1003"}""",
            )
        assertEquals("error", explained.field("severity")?.asStringOrNull())
        assertTrue(server.toolIsError("explain_diagnostic", """{"code":"MT9999"}"""))
    }

    /** Unknown tool and bad arguments are typed errors. */
    @Test
    fun toolErrors() {
        val server = testServer()
        val unknown =
            server.call(
                "tools/call",
                """{"name":"delete_everything","arguments":{}}""",
            )
        assertEquals(
            McpErrorKind.TOOL_NOT_FOUND.rpcCode,
            unknown.field("error")?.field("code")?.asIntOrNull(),
        )
        val missing =
            server.call(
                "tools/call",
                """{"name":"read_document","arguments":{}}""",
            )
        assertEquals(
            McpErrorKind.INVALID_PARAMS.rpcCode,
            missing.field("error")?.field("code")?.asIntOrNull(),
        )
        val wrongType =
            server.call(
                "tools/call",
                """{"name":"read_document","arguments":{"document":42}}""",
            )
        assertEquals(
            McpErrorKind.INVALID_PARAMS.rpcCode,
            wrongType.field("error")?.field("code")?.asIntOrNull(),
        )
        val unknownArg =
            server.call(
                "tools/call",
                """{"name":"read_document","arguments":{"document":"shop","banana":1}}""",
            )
        assertEquals(
            McpErrorKind.INVALID_PARAMS.rpcCode,
            unknownArg.field("error")?.field("code")?.asIntOrNull(),
        )
    }

    /** Missing document is a typed tool error listing known ids. */
    @Test
    fun documentNotFound() {
        val server = testServer()
        val result = server.callTool("read_document", """{"document":"nope"}""")
        assertEquals(
            "document-not-found",
            result.field("error")?.field("kind")?.asStringOrNull(),
        )
    }
}

/** Allowlist, resources, prompts and transport tests. */
class McpAllowlistTest {
    /** Tool allowlist hides and blocks non-listed tools. */
    @Test
    fun toolAllowlist() {
        val server =
            testServer(
                allowlist = McpAllowlist(allowedTools = setOf("list_documents")),
            )
        val tools =
            server
                .call("tools/list")
                .field("result")
                ?.field("tools")
                ?.asArrayOrEmpty() ?: emptyList()
        assertEquals(1, tools.size)
        val blocked =
            server.call(
                "tools/call",
                """{"name":"generate_code","arguments":{"document":"shop","target":"flutter"}}""",
            )
        assertEquals(
            McpErrorKind.TOOL_NOT_FOUND.rpcCode,
            blocked.field("error")?.field("code")?.asIntOrNull(),
        )
    }

    /** Method allowlist blocks non-listed methods. */
    @Test
    fun methodAllowlist() {
        val server =
            testServer(
                allowlist =
                    McpAllowlist(
                        allowedMethods = setOf("initialize", "ping", "tools/list"),
                    ),
            )
        val blocked = server.call("resources/list")
        assertEquals(
            McpErrorKind.METHOD_NOT_FOUND.rpcCode,
            blocked.field("error")?.field("code")?.asIntOrNull(),
        )
    }

    /** Path allowlist rejects traversal outside roots. */
    @Test
    fun pathAllowlist() {
        val allowlist = McpAllowlist(allowedRoots = listOf("docs"))
        assertTrue(allowlist.allowsPath("docs/app.json"))
        assertFalse(allowlist.allowsPath("docs/../secret.json"))
        assertFalse(allowlist.allowsPath("../secret.json"))
        assertFalse(allowlist.allowsPath("other/app.json"))
        val server = testServer(allowlist = allowlist)
        val result =
            server.callTool(
                "read_document",
                """{"document":"../secret"}""",
            )
        assertEquals(
            "path-not-allowed",
            result.field("error")?.field("kind")?.asStringOrNull(),
        )
    }

    /** Request size limit is enforced. */
    @Test
    fun requestLimit() {
        val server = testServer(allowlist = McpAllowlist(maxRequestChars = 10))
        val envelope =
            McpJsonParser.parse(
                server.handle("""{"jsonrpc":"2.0","id":1,"method":"ping"}""")!!,
            )
        assertEquals(
            McpErrorKind.LIMIT_EXCEEDED.rpcCode,
            envelope.field("error")?.field("code")?.asIntOrNull(),
        )
    }

    /** Pagination cursors page through documents. */
    @Test
    fun pagination() {
        val server = testServer(allowlist = McpAllowlist(pageSize = 1))
        val first = server.callTool("list_documents")
        assertEquals(1, first.field("documents")?.asArrayOrEmpty()?.size)
        val cursor = first.field("nextCursor")?.asStringOrNull()
        assertNotNull(cursor)
        val second =
            server.callTool(
                "list_documents",
                """{"cursor":"$cursor"}""",
            )
        assertEquals(1, second.field("documents")?.asArrayOrEmpty()?.size)
        assertNull(second.field("nextCursor"))
        assertFailsWith<McpException> { McpCursor.decode("banana") }
    }

    /** Resources list, read and templates. */
    @Test
    fun resources() {
        val server = testServer()
        val listed = server.call("resources/list").field("result")!!
        val resources = listed.field("resources")?.asArrayOrEmpty() ?: emptyList()
        assertEquals(2, resources.size)
        val uri = resources[0].field("uri")?.asStringOrNull()!!
        val read =
            server
                .call(
                    "resources/read",
                    """{"uri":"$uri"}""",
                ).field("result")!!
        val text =
            read
                .field("contents")
                ?.asArrayOrEmpty()
                ?.get(0)
                ?.field("text")
                ?.asStringOrNull()
        assertNotNull(text)
        assertTrue(text.contains("\"screens\""))
        val missing =
            server.call(
                "resources/read",
                """{"uri":"lutter://documents/nope"}""",
            )
        assertEquals(
            McpErrorKind.RESOURCE_NOT_FOUND.rpcCode,
            missing.field("error")?.field("code")?.asIntOrNull(),
        )
        val templates = server.call("resources/templates/list").field("result")!!
        assertEquals(
            1,
            templates.field("resourceTemplates")?.asArrayOrEmpty()?.size,
        )
    }

    /** Prompts list and render with arguments. */
    @Test
    fun prompts() {
        val server = testServer()
        val listed = server.call("prompts/list").field("result")!!
        assertEquals(3, listed.field("prompts")?.asArrayOrEmpty()?.size)
        val got =
            server
                .call(
                    "prompts/get",
                    """{"name":"validate_and_generate","arguments":{"document":"shop","target":"flutter"}}""",
                ).field("result")!!
        val text =
            got
                .field("messages")
                ?.asArrayOrEmpty()
                ?.get(0)
                ?.field("content")
                ?.field("text")
                ?.asStringOrNull()
        assertTrue(text!!.contains("shop"))
        assertTrue(text.contains("flutter"))
        val missing =
            server.call(
                "prompts/get",
                """{"name":"validate_and_generate","arguments":{}}""",
            )
        assertEquals(
            McpErrorKind.INVALID_PARAMS.rpcCode,
            missing.field("error")?.field("code")?.asIntOrNull(),
        )
    }

    /** Stdio transport serves lines until EOF, skipping blanks. */
    @Test
    fun stdioTransport() {
        val server = testServer(initialize = false)
        val input =
            ArrayDeque(
                listOf(
                    """{"jsonrpc":"2.0","id":1,"method":"initialize","params":{}}""",
                    "",
                    """{"jsonrpc":"2.0","method":"notifications/initialized"}""",
                    """{"jsonrpc":"2.0","id":2,"method":"ping"}""",
                ),
            )
        val output = mutableListOf<String>()
        val transport =
            McpStdioTransport(
                server = server,
                readLine = { input.removeFirstOrNull() },
                writeLine = { output += it },
            )
        assertEquals(3, transport.serve())
        assertEquals(2, output.size)
    }

    /** Framed transport reassembles split chunks. */
    @Test
    fun framedTransport() {
        val framed =
            McpFramedTransport.frame("""{"jsonrpc":"2.0"}""") +
                McpFramedTransport.frame("""{"jsonrpc":"2.0","id":1}""")
        val transport = McpFramedTransport()
        val first = transport.feed(framed.substring(0, 10))
        assertTrue(first.isEmpty())
        val rest = transport.feed(framed.substring(10))
        assertEquals(2, rest.size)
        assertEquals(0, transport.pendingChars())
    }

    /** Validator flags defect-injected documents. */
    @Test
    fun validatorDefects() {
        val broken =
            sampleDocument().copy(
                screens =
                    listOf(
                        sampleDocument().screens[0].copy(
                            root =
                                sampleDocument().screens[0].root.copy(
                                    children =
                                        listOf(
                                            dev.rotalex.lutter.model.multitarget.MtNode(
                                                id =
                                                    dev.rotalex.lutter.model.multitarget
                                                        .MtId("x"),
                                                kind = "Banana",
                                            ),
                                            dev.rotalex.lutter.model.multitarget.MtNode(
                                                id =
                                                    dev.rotalex.lutter.model.multitarget
                                                        .MtId("x"),
                                                kind = "Button",
                                            ),
                                        ),
                                ),
                        ),
                    ),
            )
        val report = McpValidator.validate(broken)
        val codes = report.diagnostics.map { it.code }
        assertTrue("MT1001" in codes)
        assertTrue("MT1003" in codes)
        assertTrue("MT3052" in codes)
        assertFalse(report.passes(strict = false))
    }
}
