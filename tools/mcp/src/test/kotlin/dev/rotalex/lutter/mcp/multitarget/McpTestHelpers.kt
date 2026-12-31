package dev.rotalex.lutter.mcp.multitarget

import dev.rotalex.lutter.model.multitarget.MtBackend
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtGenerationResult
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.MtValue

/** Fake backend emitting one file per screen. */
class McpFakeBackend(
    override val target: MtTarget,
) : MtBackend {
    override fun generate(document: MtDocument): MtGenerationResult =
        MtGenerationResult(
            target = target,
            files =
                document.screens.map { screen ->
                    MtGeneratedFile(
                        path = screen.name.lowercase() + ".out",
                        content = "generated ${McpTargets.idOf(target)} ${screen.name}\n",
                    )
                },
            losses = listOf("sample loss"),
        )
}

/** Small valid document used across MCP tests. */
fun sampleDocument(name: String = "shop"): MtDocument =
    MtDocument(
        id = MtId("doc"),
        name = name,
        screens =
            listOf(
                MtScreen(
                    id = MtId("home"),
                    name = "Home",
                    route = "/home",
                    root =
                        MtNode(
                            id = MtId("root"),
                            kind = "Column",
                            props = listOf(MtProp("padding", MtValue.Number(16.0))),
                            children =
                                listOf(
                                    MtNode(
                                        id = MtId("title"),
                                        kind = "Text",
                                        props = listOf(MtProp("text", MtValue.Text("Welcome"))),
                                    ),
                                    MtNode(
                                        id = MtId("go"),
                                        kind = "Button",
                                        props =
                                            listOf(
                                                MtProp("label", MtValue.Text("Go")),
                                                MtProp("route", MtValue.Text("/home")),
                                            ),
                                    ),
                                ),
                        ),
                ),
            ),
    )

/** Server with the sample document and every fake backend, initialized. */
fun testServer(
    allowlist: McpAllowlist = McpAllowlist(),
    targets: List<MtTarget> = MtTarget.entries,
    initialize: Boolean = true,
): MtMcpServer {
    val store = InMemoryMcpDocumentStore()
    store.putDocument("shop", sampleDocument())
    store.putDocument("blog", sampleDocument("blog"))
    val server =
        MtMcpServer(
            store = store,
            backends = McpBackendRegistry(targets.map { McpFakeBackend(it) }),
            allowlist = allowlist,
        )
    if (initialize) {
        server.handle(
            """{"jsonrpc":"2.0","id":1,"method":"initialize","params":{"protocolVersion":"2025-03-26","clientInfo":{"name":"test","version":"1"}}}""",
        )
    }
    return server
}

/** Sends one request and parses the response envelope. */
fun MtMcpServer.call(
    method: String,
    params: String = "{}",
    id: Int = 2,
): McpJson {
    val response =
        handle(
            """{"jsonrpc":"2.0","id":$id,"method":"$method","params":$params}""",
        )
    return McpJsonParser.parse(response!!)
}

/** Calls one tool and returns structuredContent. */
fun MtMcpServer.callTool(
    name: String,
    arguments: String = "{}",
): McpJson {
    val envelope =
        call(
            "tools/call",
            """{"name":"$name","arguments":$arguments}""",
        )
    val result = envelope.field("result")
    return result?.field("structuredContent") ?: envelope
}

/** True when a tools/call envelope is an error result. */
fun MtMcpServer.toolIsError(
    name: String,
    arguments: String = "{}",
): Boolean {
    val envelope =
        call(
            "tools/call",
            """{"name":"$name","arguments":$arguments}""",
        )
    return envelope.field("result")?.field("isError")?.asBoolOrNull() == true
}
