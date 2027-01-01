package dev.rotalex.lutter.runtime.multitarget

import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Smoke tests: every contract kind lays out, paints and exposes semantics.
 */
public class KindSmokeTest {
    @Test
    public fun kindColumnLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Column",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Column"))
    }

    @Test
    public fun kindRowLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Row",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Row"))
    }

    @Test
    public fun kindBoxLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Box",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Box"))
    }

    @Test
    public fun kindTextLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Text",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Text"))
    }

    @Test
    public fun kindButtonLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Button",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Button"))
    }

    @Test
    public fun kindImageLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Image",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Image"))
    }

    @Test
    public fun kindIconLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Icon",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Icon"))
    }

    @Test
    public fun kindTextFieldLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "TextField",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("TextField"))
    }

    @Test
    public fun kindSwitchLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Switch",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Switch"))
    }

    @Test
    public fun kindCheckboxLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Checkbox",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Checkbox"))
    }

    @Test
    public fun kindSliderLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Slider",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Slider"))
    }

    @Test
    public fun kindCardLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Card",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Card"))
    }

    @Test
    public fun kindListLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "List",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("List"))
    }

    @Test
    public fun kindListItemLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "ListItem",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("ListItem"))
    }

    @Test
    public fun kindTopBarLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "TopBar",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("TopBar"))
    }

    @Test
    public fun kindBottomBarLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "BottomBar",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("BottomBar"))
    }

    @Test
    public fun kindTabsLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Tabs",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Tabs"))
    }

    @Test
    public fun kindChipLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Chip",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Chip"))
    }

    @Test
    public fun kindFabLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Fab",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Fab"))
    }

    @Test
    public fun kindDialogLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Dialog",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Dialog"))
    }

    @Test
    public fun kindSpacerLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Spacer",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Spacer"))
    }

    @Test
    public fun kindDividerLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Divider",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Divider"))
    }

    @Test
    public fun kindProgressLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Progress",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Progress"))
    }

    @Test
    public fun kindAvatarLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Avatar",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Avatar"))
    }

    @Test
    public fun kindBadgeLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Badge",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Badge"))
    }

    @Test
    public fun kindScaffoldLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Scaffold",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Scaffold"))
    }

    @Test
    public fun kindScrollLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Scroll",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Scroll"))
    }

    @Test
    public fun kindGridLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Grid",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Grid"))
    }

    @Test
    public fun kindComponentInstanceLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "ComponentInstance",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("ComponentInstance"))
    }

    @Test
    public fun kindConditionalLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Conditional",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Conditional"))
    }

    @Test
    public fun kindRepeatLaysOutPaintsAndDescribes() {
        val node =
            resolved(
                "node",
                "Repeat",
                mapOf(
                    "text" to txt("Label"),
                    "label" to txt("Label"),
                    "contentDescription" to txt("Label"),
                    "src" to txt("image.png"),
                    "icon" to txt("star"),
                    "value" to num(0.5),
                    "checked" to bool(true),
                    "background" to MtValue.Color(0xFFEEEEEE),
                ),
                listOf(resolved("child", "Text", mapOf("text" to txt("Child")))),
            )
        val root = resolved("root", "Column", children = listOf(node))
        val placed = MtLayoutEngine().layoutIn(root, MtSize(360.0, 640.0)).root
        assertTrue(placed.rect.width >= 0.0)
        val display = MtPainter(MtThemeResolver.light()).paint(placed)
        assertTrue(display.commands.isNotEmpty())
        val semantics = MtA11yBuilder().buildOrEmpty(placed)
        assertTrue(semantics.flatten().isNotEmpty())
        assertTrue(MtKinds.isKnown("Repeat"))
    }

    @Test
    public fun everyKindHasSpecAndRole() {
        for (kind in MtKinds.all) {
            val spec = MtKinds.spec(kind)
            assertTrue(spec.role.isNotEmpty(), kind)
            assertTrue(spec.category.isNotEmpty(), kind)
        }
        assertTrue(MtKinds.interactiveKinds().contains("Button"))
        assertTrue(MtKinds.containerKinds().contains("Column"))
    }

    @Test
    public fun commonPropsRegistered() {
        for (name in listOf("text", "padding", "onClick", "fillMaxWidth", "contentDescription")) {
            assertTrue(MtProps.isCommon(name), name)
        }
        assertFalseLayoutAffecting()
    }

    private fun assertFalseLayoutAffecting() {
        assertTrue(!MtProps.affectsLayout("color"))
        assertTrue(MtProps.affectsLayout("padding"))
    }

    @Test
    public fun typographyScaleComplete() {
        assertTrue(MtTypography.styles.size == 15)
        assertTrue(MtTypography.style("bodyLarge").fontSize == 16.0)
        assertTrue(MtTypography.nearestName(15.0).isNotEmpty())
    }

    @Test
    public fun imageSizingModes() {
        val intrinsic = MtSize(400.0, 200.0)
        val bounds = MtRect(0.0, 0.0, 100.0, 100.0)
        val fit = MtImageSizing.destinationRect(intrinsic, bounds, MtContentScale.Fit)
        assertTrue(fit.width == 100.0 && fit.height == 50.0)
        val crop = MtImageSizing.destinationRect(intrinsic, bounds, MtContentScale.Crop)
        assertTrue(crop.width == 200.0 && crop.height == 100.0)
        val source = MtImageSizing.sourceRect(intrinsic, bounds, MtContentScale.Crop)
        assertTrue(source.width == 200.0)
        assertTrue(MtImageSizing.sampleSize(MtSize(2000.0, 2000.0), MtSize(100.0, 100.0)) >= 8)
    }

    @Test
    public fun layoutCacheHits() {
        val cache = MtLayoutCache()
        val root =
            resolved(
                "root",
                "Column",
                children = listOf(resolved("a", "Text", mapOf("text" to txt("Hi")))),
            )
        cache.layout(root, MtSize(200.0, 200.0))
        cache.layout(root, MtSize(200.0, 200.0))
        assertTrue(cache.hits == 1)
        assertTrue(cache.misses == 1)
        val changed =
            resolved(
                "root",
                "Column",
                children = listOf(resolved("a", "Text", mapOf("text" to txt("Bye")))),
            )
        cache.layout(changed, MtSize(200.0, 200.0))
        assertTrue(cache.misses == 2)
    }

    @Test
    public fun textMeasureCacheHits() {
        val cache = MtTextMeasureCache()
        val style = MtTextStyle(16.0)
        val first = cache.measureWidth("hello", style)
        val second = cache.measureWidth("hello", style)
        assertTrue(first == second)
        assertTrue(cache.hits == 1)
    }

    @Test
    public fun structuralHashStableAndSensitive() {
        val a = resolved("x", "Text", mapOf("text" to txt("Hi")))
        val b = resolved("x", "Text", mapOf("text" to txt("Hi")))
        val c = resolved("x", "Text", mapOf("text" to txt("Bye")))
        assertTrue(a.structuralHash() == b.structuralHash())
        assertTrue(a.structuralHash() != c.structuralHash())
    }
}
