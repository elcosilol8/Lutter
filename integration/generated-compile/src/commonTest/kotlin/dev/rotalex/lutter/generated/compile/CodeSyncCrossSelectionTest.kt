package dev.rotalex.lutter.generated.compile

import dev.rotalex.lutter.codegen.CodegenOptions
import dev.rotalex.lutter.codegen.ComposeResourceStrategy
import dev.rotalex.lutter.codegen.KotlinGenerator
import dev.rotalex.lutter.codegen.TracedFile
import dev.rotalex.lutter.editing.codesync.CodeNodeRange
import dev.rotalex.lutter.editing.codesync.CodeSyncIndex
import dev.rotalex.lutter.model.diagnostic.Severity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Cross-selection between the canvas and the generated code, over real traced fixtures.
 *
 * The two halves exist separately and nothing joins them in the editor yet: the code pane
 * follows the canvas selection through `TracedFile.spanOf`, and `CodeSyncIndex` answers the
 * reverse question for a code offset. This suite pins the contract the join must keep, so
 * wiring a code click to a canvas selection cannot quietly highlight a different node than
 * the one whose call was clicked:
 *
 * 1. Canvas to code: a node's range is its traced span, in the file that emitted it, and the
 *    characters inside the range are that node's call.
 * 2. Code to canvas: an offset resolves to the innermost node owning it, agreeing with
 *    `TracedFile.nodeAt` on every span boundary of every fixture.
 * 3. A selection range resolves by its start offset; a caret is an empty selection and the
 *    half-open rule decides boundaries, so a caret at a child's end belongs to its parent.
 * 4. Unknown nodes, unknown paths and offsets past the end resolve to nothing, never to a
 *    neighbouring node.
 */
class CodeSyncCrossSelectionTest {
    @Test
    fun `every fixture round trips canvas selection and code offset through the index`() {
        val ids: List<String> = (FixtureDocuments.ids + NavigatingFixtureDocuments.ids).sorted()
        assertTrue(ids.isNotEmpty(), "No fixtures: this test would pass by covering nothing")
        var nestedPairs: Int = 0
        var spansChecked: Int = 0
        for (id in ids) {
            val files: List<TracedFile> = tracedFiles(id)
            val index: CodeSyncIndex = files.toCodeSyncIndex()
            val spanCount: Int = files.sumOf { it.spans.size }
            val distinctNodes: Int =
                files
                    .flatMap { it.spans }
                    .map { it.nodeId }
                    .distinct()
                    .size
            assertEquals(
                spanCount,
                distinctNodes,
                "fixture '$id': a node traced twice makes rangeForNode ambiguous",
            )
            for (file in files) {
                for (span in file.spans) {
                    spansChecked++
                    val range: CodeNodeRange =
                        assertNotNull(
                            index.rangeForNode(span.nodeId.value),
                            "fixture '$id': '${span.nodeId}' has a span but no code range",
                        )
                    assertEquals(file.path, range.path, "fixture '$id': '${span.nodeId}' file")
                    assertEquals(span.start, range.start, "fixture '$id': '${span.nodeId}' start")
                    assertEquals(span.end, range.end, "fixture '$id': '${span.nodeId}' end")
                    assertTrue(
                        file.text.substring(range.start, range.end).isNotEmpty(),
                        "fixture '$id': '${span.nodeId}' range covers no code",
                    )
                    assertEquals(
                        file.nodeAt(span.start)?.value,
                        index.nodeAt(file.path, span.start)?.nodeId,
                        "fixture '$id': '${file.path}' disagrees at offset ${span.start}",
                    )
                    assertEquals(
                        file.nodeAt(span.end - 1)?.value,
                        index.nodeAt(file.path, span.end - 1)?.nodeId,
                        "fixture '$id': '${file.path}' disagrees at offset ${span.end - 1}",
                    )
                    val strictlyInsideAnother: Boolean =
                        file.spans.any { other ->
                            other.nodeId != span.nodeId &&
                                other.start <= span.start &&
                                span.end <= other.end &&
                                other.end - other.start > span.end - span.start
                        }
                    if (strictlyInsideAnother) nestedPairs++
                }
                assertNull(
                    index.nodeAt(file.path, file.text.length),
                    "fixture '$id': offset past the end of '${file.path}' resolved to a node",
                )
            }
            assertNull(index.rangeForNode("node_that_was_never_emitted"), "fixture '$id'")
            assertNull(index.nodeAt("screens/NeverGenerated.kt", 0), "fixture '$id'")
        }
        assertTrue(spansChecked > 0, "No spans checked: the fixtures traced nothing")
        assertTrue(
            nestedPairs > 0,
            "No fixture span nests inside another: innermost resolution went unproven",
        )
    }

    @Test
    fun `code selection resolves to the innermost node and boundaries are half open`() {
        val index =
            CodeSyncIndex(
                listOf(
                    CodeNodeRange("root", "Home.kt", 0, 200),
                    CodeNodeRange("card", "Home.kt", 40, 120),
                    CodeNodeRange("title", "Home.kt", 60, 90),
                    CodeNodeRange("sibling", "Home.kt", 120, 160),
                ),
            )
        assertEquals("title", nodeForSelection(index, "Home.kt", 60, 90))
        assertEquals("title", nodeForSelection(index, "Home.kt", 70, 200))
        assertEquals("card", nodeForSelection(index, "Home.kt", 40, 60))
        assertEquals("sibling", nodeForSelection(index, "Home.kt", 120, 120))
        assertEquals("card", nodeForSelection(index, "Home.kt", 90, 90))
        assertEquals("root", nodeForSelection(index, "Home.kt", 199, 200))
        assertNull(nodeForSelection(index, "Home.kt", 200, 200))
        assertNull(nodeForSelection(index, "Settings.kt", 60, 90))
        assertEquals("title", index.rangeForNode("title")?.nodeId)
        assertNull(index.rangeForNode("missing"))
    }

    @Test
    fun `an empty index resolves nothing in either direction`() {
        val index = CodeSyncIndex(emptyList())
        assertNull(index.rangeForNode("root"))
        assertNull(index.nodeAt("Home.kt", 0))
        assertNull(nodeForSelection(index, "Home.kt", 0, 10))
    }

    private fun tracedFiles(id: String): List<TracedFile> {
        val schema = ConformanceHarness.schema()
        val documents: (String) -> String =
            if (id in NavigatingFixtureDocuments.ids) {
                NavigatingFixtureDocuments::json
            } else {
                FixtureDocuments::json
            }
        val analysis = ConformanceHarness.analyze(schema, id, documents)
        assertTrue(analysis.diagnostics.isEmpty(), "fixture '$id': ${analysis.diagnostics}")
        val resolved = assertNotNull(analysis.resolved, "fixture '$id' resolved nothing")
        val generator =
            KotlinGenerator(
                schema,
                CodegenOptions(
                    basePackage = "dev.rotalex.lutter.generated.$id",
                    resources = ComposeResourceStrategy("dev.rotalex.lutter.generated.resources"),
                ),
            )
        val traced = generator.generateTraced(resolved, analysis.diagnostics)
        assertTrue(
            traced.result.diagnostics.none { it.severity == Severity.Error },
            "fixture '$id' refused to generate: ${traced.result.diagnostics}",
        )
        return traced.files
    }
}

/**
 * The bridge the editor wiring needs: traced spans become the code-sync index unchanged.
 *
 * Path, offsets and node identity are copied, never recomputed from the text, so the index
 * cannot disagree with the pane that highlights through the same spans.
 */
private fun List<TracedFile>.toCodeSyncIndex(): CodeSyncIndex =
    CodeSyncIndex(
        flatMap { file ->
            file.spans.map { span ->
                CodeNodeRange(span.nodeId.value, file.path, span.start, span.end)
            }
        },
    )

/**
 * The canvas node a code selection names: the innermost node owning its start offset.
 *
 * A selection spanning several nodes names the node it starts in, matching how a click
 * places a caret before a drag extends it; an empty selection is that caret.
 */
private fun nodeForSelection(
    index: CodeSyncIndex,
    path: String,
    start: Int,
    end: Int,
): String? {
    require(end >= start) { "selection end must not precede its start" }
    return index.nodeAt(path, start)?.nodeId
}
