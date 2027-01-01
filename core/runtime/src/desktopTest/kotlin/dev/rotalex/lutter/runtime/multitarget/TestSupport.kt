package dev.rotalex.lutter.runtime.multitarget

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.assertTrue

/**
 * Builds an IR node with props from pairs.
 */
public fun mtNode(
    id: String,
    kind: String,
    vararg props: Pair<String, MtValue>,
    children: List<MtNode> = emptyList(),
    slot: String? = null,
): MtNode =
    MtNode(
        id = MtId(id),
        kind = kind,
        props = props.map { MtProp(it.first, it.second) },
        children = children,
        slot = slot,
    )

/**
 * Text value shorthand.
 */
public fun txt(value: String): MtValue = MtValue.Text(value)

/**
 * Number value shorthand.
 */
public fun num(value: Double): MtValue = MtValue.Number(value)

/**
 * Bool value shorthand.
 */
public fun bool(value: Boolean): MtValue = MtValue.Bool(value)

/**
 * Binding value shorthand.
 */
public fun bind(path: String): MtValue = MtValue.Binding(path)

/**
 * Resolved node shorthand for layout tests.
 */
public fun resolved(
    id: String,
    kind: String,
    props: Map<String, MtValue> = emptyMap(),
    children: List<MtResolvedNode> = emptyList(),
    slot: String? = null,
): MtResolvedNode = MtResolvedNode(MtId(id), kind, props, children, slot)

/**
 * Sample two-screen document used across runtime tests.
 */
public fun sampleDocument(): MtDocument {
    val home =
        MtScreen(
            id = MtId("home"),
            name = "Home",
            route = "home",
            root =
                mtNode(
                    "root",
                    "Column",
                    "padding" to num(16.0),
                    "gap" to num(12.0),
                    children =
                        listOf(
                            mtNode("title", "Text", "text" to txt("Hello \${user.name}"), "fontSize" to num(24.0)),
                            mtNode("count", "Text", "text" to txt("Count: \${counter}")),
                            mtNode(
                                "inc",
                                "Button",
                                "text" to txt("Increment"),
                                "onClick" to txt("increment:counter"),
                            ),
                            mtNode(
                                "go",
                                "Button",
                                "text" to txt("Details"),
                                "onClick" to txt("navigate:detail/42"),
                            ),
                            mtNode(
                                "sw",
                                "Switch",
                                "checked" to bind("notifications"),
                                "bind" to txt("notifications"),
                                "label" to txt("Notifications"),
                            ),
                        ),
                ),
        )
    val detail =
        MtScreen(
            id = MtId("detail"),
            name = "Detail",
            route = "detail/{id}",
            root =
                mtNode(
                    "detailRoot",
                    "Column",
                    "padding" to num(16.0),
                    children =
                        listOf(
                            mtNode("detailTitle", "Text", "text" to txt("Item \${route.id}")),
                            mtNode(
                                "backBtn",
                                "Button",
                                "text" to txt("Back"),
                                "onClick" to txt("back"),
                            ),
                        ),
                ),
        )
    return MtDocument(
        id = MtId("doc"),
        name = "Sample",
        screens = listOf(home, detail),
        theme = MtTheme("sample"),
        components =
            listOf(
                MtComponent(
                    id = MtId("greeting"),
                    name = "Greeting",
                    root = mtNode("greetingText", "Text", "text" to txt("Hi \${name}")),
                    params = listOf(MtParam("name", "text", MtValue.Text("there"))),
                ),
            ),
    )
}

/**
 * Approximate double assertion with a readable message.
 */
public fun assertNear(
    expected: Double,
    actual: Double,
    tolerance: Double = 0.001,
) {
    assertTrue(
        kotlin.math.abs(expected - actual) <= tolerance,
        "Expected " + expected + " but was " + actual,
    )
}
