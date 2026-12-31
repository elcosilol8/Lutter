package dev.rotalex.lutter.cli.multitarget

import dev.rotalex.lutter.model.multitarget.MtBackend
import dev.rotalex.lutter.model.multitarget.MtDiagnostic
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtGenerationResult
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue

/** Fake backend emitting one deterministic file per screen. */
class FakeBackend(
    override val target: MtTarget,
    private val losses: List<String> = emptyList(),
    private val diagnostics: List<MtDiagnostic> = emptyList(),
    private val unsafePath: Boolean = false,
) : MtBackend {
    override fun generate(document: MtDocument): MtGenerationResult {
        val files =
            if (unsafePath) {
                listOf(MtGeneratedFile("../escape.txt", "bad"))
            } else {
                document.screens.map { screen ->
                    MtGeneratedFile(
                        path = screen.name.lowercase() + "." + MtTargets.infoOf(target).extensions.first(),
                        content = "generated ${MtTargets.idOf(target)} for ${screen.name}\n",
                    )
                }
            }
        return MtGenerationResult(target, files, diagnostics, losses)
    }
}

/** Builds a one-screen document around a root node. */
fun docWith(
    root: MtNode,
    theme: MtTheme = MtTheme("default"),
): MtDocument =
    MtDocument(
        id = MtId("doc"),
        name = "Doc",
        screens = listOf(MtScreen(MtId("home"), "Home", root, "/home")),
        theme = theme,
    )

/** Builds a node with text props. */
fun node(
    id: String,
    kind: String,
    vararg props: Pair<String, MtValue>,
    children: List<MtNode> = emptyList(),
): MtNode =
    MtNode(
        id = MtId(id),
        kind = kind,
        props = props.map { MtProp(it.first, it.second) },
        children = children,
    )

/** Diagnostic codes produced for a document. */
fun codes(
    document: MtDocument,
    target: MtTarget? = null,
): List<String> = MtValidator.validate(document, MtValidationOptions(target = target)).diagnostics.map { it.code }

/** Engine wired to memory with every fake backend registered. */
fun testEngine(
    fs: InMemoryMtFileSystem = InMemoryMtFileSystem(),
    env: Map<String, String> = emptyMap(),
    targets: List<MtTarget> = MtTarget.entries,
): MtCliEngine =
    MtCliEngine(
        backends = MtBackendRegistry(targets.map { FakeBackend(it) }),
        fs = fs,
        env = env,
        cwd = "/project",
    )

/** Writes the sample document and a config into memory. */
fun seedProject(fs: InMemoryMtFileSystem) {
    fs.writeText(
        "/project/lutter.json",
        MtProjectConfig(
            name = "shop",
            document = "document.json",
            targets = listOf(MtTarget.FLUTTER, MtTarget.HTML_CSS),
            root = "/project",
        ).toText(),
    )
    fs.writeText(
        "/project/document.json",
        MtDocumentCodec.encodeText(MtSampleDocument.create("shop")),
    )
}
