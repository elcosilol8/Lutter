package dev.rotalex.lutter.editing.multitarget.deepening

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Catalog integrity tests: every property editor, node template and
 * editor command is present and behaves under its declared context.
 */
class EditCatalogTest {
    @Test
    fun editorText() {
        val spec = EdPropEditors.spec("text")
        assertEquals(EdEditorKind.TEXT, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("text"))
    }

    @Test
    fun editorLabel() {
        val spec = EdPropEditors.spec("label")
        assertEquals(EdEditorKind.TEXT, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("label"))
    }

    @Test
    fun editorPlaceholder() {
        val spec = EdPropEditors.spec("placeholder")
        assertEquals(EdEditorKind.TEXT, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("placeholder"))
    }

    @Test
    fun editorContentdescription() {
        val spec = EdPropEditors.spec("contentDescription")
        assertEquals(EdEditorKind.TEXT, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("contentDescription"))
    }

    @Test
    fun editorTitle() {
        val spec = EdPropEditors.spec("title")
        assertEquals(EdEditorKind.TEXT, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("title"))
    }

    @Test
    fun editorSrc() {
        val spec = EdPropEditors.spec("src")
        assertEquals(EdEditorKind.RESOURCE, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("src"))
    }

    @Test
    fun editorIcon() {
        val spec = EdPropEditors.spec("icon")
        assertEquals(EdEditorKind.RESOURCE, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("icon"))
    }

    @Test
    fun editorRoute() {
        val spec = EdPropEditors.spec("route")
        assertEquals(EdEditorKind.TEXT, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("route"))
    }

    @Test
    fun editorTesttag() {
        val spec = EdPropEditors.spec("testTag")
        assertEquals(EdEditorKind.TEXT, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("testTag"))
    }

    @Test
    fun editorComponent() {
        val spec = EdPropEditors.spec("component")
        assertEquals(EdEditorKind.TEXT, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("component"))
    }

    @Test
    fun editorFontfamily() {
        val spec = EdPropEditors.spec("fontFamily")
        assertEquals(EdEditorKind.TEXT, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("fontFamily"))
    }

    @Test
    fun editorColor() {
        val spec = EdPropEditors.spec("color")
        assertEquals(EdEditorKind.COLOR, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("color"))
    }

    @Test
    fun editorBackground() {
        val spec = EdPropEditors.spec("background")
        assertEquals(EdEditorKind.COLOR, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("background"))
    }

    @Test
    fun editorBordercolor() {
        val spec = EdPropEditors.spec("borderColor")
        assertEquals(EdEditorKind.COLOR, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("borderColor"))
    }

    @Test
    fun editorShadowcolor() {
        val spec = EdPropEditors.spec("shadowColor")
        assertEquals(EdEditorKind.COLOR, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("shadowColor"))
    }

    @Test
    fun editorFontsize() {
        val spec = EdPropEditors.spec("fontSize")
        assertEquals(EdEditorKind.DIMENSION, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("fontSize"))
    }

    @Test
    fun editorPadding() {
        val spec = EdPropEditors.spec("padding")
        assertEquals(EdEditorKind.DIMENSION, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("padding"))
    }

    @Test
    fun editorMargin() {
        val spec = EdPropEditors.spec("margin")
        assertEquals(EdEditorKind.DIMENSION, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("margin"))
    }

    @Test
    fun editorGap() {
        val spec = EdPropEditors.spec("gap")
        assertEquals(EdEditorKind.DIMENSION, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("gap"))
    }

    @Test
    fun editorWidth() {
        val spec = EdPropEditors.spec("width")
        assertEquals(EdEditorKind.DIMENSION, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("width"))
    }

    @Test
    fun editorHeight() {
        val spec = EdPropEditors.spec("height")
        assertEquals(EdEditorKind.DIMENSION, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("height"))
    }

    @Test
    fun editorMinwidth() {
        val spec = EdPropEditors.spec("minWidth")
        assertEquals(EdEditorKind.DIMENSION, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("minWidth"))
    }

    @Test
    fun editorMinheight() {
        val spec = EdPropEditors.spec("minHeight")
        assertEquals(EdEditorKind.DIMENSION, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("minHeight"))
    }

    @Test
    fun editorMaxwidth() {
        val spec = EdPropEditors.spec("maxWidth")
        assertEquals(EdEditorKind.DIMENSION, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("maxWidth"))
    }

    @Test
    fun editorMaxheight() {
        val spec = EdPropEditors.spec("maxHeight")
        assertEquals(EdEditorKind.DIMENSION, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("maxHeight"))
    }

    @Test
    fun editorCornerradius() {
        val spec = EdPropEditors.spec("cornerRadius")
        assertEquals(EdEditorKind.DIMENSION, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("cornerRadius"))
    }

    @Test
    fun editorElevation() {
        val spec = EdPropEditors.spec("elevation")
        assertEquals(EdEditorKind.DIMENSION, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("elevation"))
    }

    @Test
    fun editorBorderwidth() {
        val spec = EdPropEditors.spec("borderWidth")
        assertEquals(EdEditorKind.DIMENSION, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("borderWidth"))
    }

    @Test
    fun editorLetterspacing() {
        val spec = EdPropEditors.spec("letterSpacing")
        assertEquals(EdEditorKind.DIMENSION, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("letterSpacing"))
    }

    @Test
    fun editorLineheight() {
        val spec = EdPropEditors.spec("lineHeight")
        assertEquals(EdEditorKind.DIMENSION, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("lineHeight"))
    }

    @Test
    fun editorOffsetx() {
        val spec = EdPropEditors.spec("offsetX")
        assertEquals(EdEditorKind.DIMENSION, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("offsetX"))
    }

    @Test
    fun editorOffsety() {
        val spec = EdPropEditors.spec("offsetY")
        assertEquals(EdEditorKind.DIMENSION, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("offsetY"))
    }

    @Test
    fun editorOpacity() {
        val spec = EdPropEditors.spec("opacity")
        assertEquals(EdEditorKind.SLIDER, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("opacity"))
    }

    @Test
    fun editorRotation() {
        val spec = EdPropEditors.spec("rotation")
        assertEquals(EdEditorKind.SLIDER, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("rotation"))
    }

    @Test
    fun editorScale() {
        val spec = EdPropEditors.spec("scale")
        assertEquals(EdEditorKind.SLIDER, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("scale"))
    }

    @Test
    fun editorWeight() {
        val spec = EdPropEditors.spec("weight")
        assertEquals(EdEditorKind.SLIDER, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("weight"))
    }

    @Test
    fun editorAspectratio() {
        val spec = EdPropEditors.spec("aspectRatio")
        assertEquals(EdEditorKind.NUMBER, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("aspectRatio"))
    }

    @Test
    fun editorValue() {
        val spec = EdPropEditors.spec("value")
        assertEquals(EdEditorKind.NUMBER, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("value"))
    }

    @Test
    fun editorMin() {
        val spec = EdPropEditors.spec("min")
        assertEquals(EdEditorKind.NUMBER, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("min"))
    }

    @Test
    fun editorMax() {
        val spec = EdPropEditors.spec("max")
        assertEquals(EdEditorKind.NUMBER, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("max"))
    }

    @Test
    fun editorMaxlines() {
        val spec = EdPropEditors.spec("maxLines")
        assertEquals(EdEditorKind.STEPPER, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("maxLines"))
    }

    @Test
    fun editorColumns() {
        val spec = EdPropEditors.spec("columns")
        assertEquals(EdEditorKind.STEPPER, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("columns"))
    }

    @Test
    fun editorRows() {
        val spec = EdPropEditors.spec("rows")
        assertEquals(EdEditorKind.STEPPER, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("rows"))
    }

    @Test
    fun editorZindex() {
        val spec = EdPropEditors.spec("zIndex")
        assertEquals(EdEditorKind.STEPPER, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("zIndex"))
    }

    @Test
    fun editorHeadinglevel() {
        val spec = EdPropEditors.spec("headingLevel")
        assertEquals(EdEditorKind.STEPPER, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("headingLevel"))
    }

    @Test
    fun editorEnabled() {
        val spec = EdPropEditors.spec("enabled")
        assertEquals(EdEditorKind.TOGGLE, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("enabled"))
    }

    @Test
    fun editorVisible() {
        val spec = EdPropEditors.spec("visible")
        assertEquals(EdEditorKind.TOGGLE, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("visible"))
    }

    @Test
    fun editorChecked() {
        val spec = EdPropEditors.spec("checked")
        assertEquals(EdEditorKind.TOGGLE, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("checked"))
    }

    @Test
    fun editorFillmaxwidth() {
        val spec = EdPropEditors.spec("fillMaxWidth")
        assertEquals(EdEditorKind.TOGGLE, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("fillMaxWidth"))
    }

    @Test
    fun editorFillmaxheight() {
        val spec = EdPropEditors.spec("fillMaxHeight")
        assertEquals(EdEditorKind.TOGGLE, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("fillMaxHeight"))
    }

    @Test
    fun editorClip() {
        val spec = EdPropEditors.spec("clip")
        assertEquals(EdEditorKind.TOGGLE, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("clip"))
    }

    @Test
    fun editorScrollable() {
        val spec = EdPropEditors.spec("scrollable")
        assertEquals(EdEditorKind.TOGGLE, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("scrollable"))
    }

    @Test
    fun editorFocusable() {
        val spec = EdPropEditors.spec("focusable")
        assertEquals(EdEditorKind.TOGGLE, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("focusable"))
    }

    @Test
    fun editorAlignment() {
        val spec = EdPropEditors.spec("alignment")
        assertEquals(EdEditorKind.CHOICE, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("alignment"))
    }

    @Test
    fun editorArrangement() {
        val spec = EdPropEditors.spec("arrangement")
        assertEquals(EdEditorKind.CHOICE, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("arrangement"))
    }

    @Test
    fun editorTextalign() {
        val spec = EdPropEditors.spec("textAlign")
        assertEquals(EdEditorKind.CHOICE, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("textAlign"))
    }

    @Test
    fun editorFontweight() {
        val spec = EdPropEditors.spec("fontWeight")
        assertEquals(EdEditorKind.CHOICE, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("fontWeight"))
    }

    @Test
    fun editorOrientation() {
        val spec = EdPropEditors.spec("orientation")
        assertEquals(EdEditorKind.CHOICE, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("orientation"))
    }

    @Test
    fun editorRole() {
        val spec = EdPropEditors.spec("role")
        assertEquals(EdEditorKind.CHOICE, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("role"))
    }

    @Test
    fun editorLiveregion() {
        val spec = EdPropEditors.spec("liveRegion")
        assertEquals(EdEditorKind.CHOICE, spec.editorKind)
        assertTrue(EdPropEditors.isKnown("liveRegion"))
    }

    @Test
    fun templateTextHeading() {
        val template = EdNodeTemplates.template("text-heading")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-text-heading", emptySet())
        assertEquals("Text", node.kind)
        assertEquals(0, node.children.size)
    }

    @Test
    fun templateTextTitle() {
        val template = EdNodeTemplates.template("text-title")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-text-title", emptySet())
        assertEquals("Text", node.kind)
        assertEquals(0, node.children.size)
    }

    @Test
    fun templateTextBody() {
        val template = EdNodeTemplates.template("text-body")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-text-body", emptySet())
        assertEquals("Text", node.kind)
        assertEquals(0, node.children.size)
    }

    @Test
    fun templateTextCaption() {
        val template = EdNodeTemplates.template("text-caption")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-text-caption", emptySet())
        assertEquals("Text", node.kind)
        assertEquals(0, node.children.size)
    }

    @Test
    fun templateTextLabel() {
        val template = EdNodeTemplates.template("text-label")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-text-label", emptySet())
        assertEquals("Text", node.kind)
        assertEquals(0, node.children.size)
    }

    @Test
    fun templateButtonPrimary() {
        val template = EdNodeTemplates.template("button-primary")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-button-primary", emptySet())
        assertEquals("Button", node.kind)
        assertEquals(0, node.children.size)
    }

    @Test
    fun templateButtonSecondary() {
        val template = EdNodeTemplates.template("button-secondary")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-button-secondary", emptySet())
        assertEquals("Button", node.kind)
        assertEquals(0, node.children.size)
    }

    @Test
    fun templateButtonIcon() {
        val template = EdNodeTemplates.template("button-icon")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-button-icon", emptySet())
        assertEquals("Fab", node.kind)
        assertEquals(0, node.children.size)
    }

    @Test
    fun templateChipFilter() {
        val template = EdNodeTemplates.template("chip-filter")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-chip-filter", emptySet())
        assertEquals("Chip", node.kind)
        assertEquals(0, node.children.size)
    }

    @Test
    fun templateTextField() {
        val template = EdNodeTemplates.template("text-field")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-text-field", emptySet())
        assertEquals("TextField", node.kind)
        assertEquals(0, node.children.size)
    }

    @Test
    fun templateTextFieldEmail() {
        val template = EdNodeTemplates.template("text-field-email")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-text-field-email", emptySet())
        assertEquals("TextField", node.kind)
        assertEquals(0, node.children.size)
    }

    @Test
    fun templateTextFieldPassword() {
        val template = EdNodeTemplates.template("text-field-password")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-text-field-password", emptySet())
        assertEquals("TextField", node.kind)
        assertEquals(0, node.children.size)
    }

    @Test
    fun templateSwitchRow() {
        val template = EdNodeTemplates.template("switch-row")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-switch-row", emptySet())
        assertEquals("Row", node.kind)
        assertEquals(2, node.children.size)
    }

    @Test
    fun templateCheckboxRow() {
        val template = EdNodeTemplates.template("checkbox-row")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-checkbox-row", emptySet())
        assertEquals("Row", node.kind)
        assertEquals(2, node.children.size)
    }

    @Test
    fun templateSliderLabeled() {
        val template = EdNodeTemplates.template("slider-labeled")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-slider-labeled", emptySet())
        assertEquals("Column", node.kind)
        assertEquals(2, node.children.size)
    }

    @Test
    fun templateCardBasic() {
        val template = EdNodeTemplates.template("card-basic")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-card-basic", emptySet())
        assertEquals("Card", node.kind)
        assertEquals(1, node.children.size)
    }

    @Test
    fun templateCardMedia() {
        val template = EdNodeTemplates.template("card-media")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-card-media", emptySet())
        assertEquals("Card", node.kind)
        assertEquals(1, node.children.size)
    }

    @Test
    fun templateListBasic() {
        val template = EdNodeTemplates.template("list-basic")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-list-basic", emptySet())
        assertEquals("List", node.kind)
        assertEquals(3, node.children.size)
    }

    @Test
    fun templateListItem() {
        val template = EdNodeTemplates.template("list-item")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-list-item", emptySet())
        assertEquals("ListItem", node.kind)
        assertEquals(0, node.children.size)
    }

    @Test
    fun templateGridBasic() {
        val template = EdNodeTemplates.template("grid-basic")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-grid-basic", emptySet())
        assertEquals("Grid", node.kind)
        assertEquals(4, node.children.size)
    }

    @Test
    fun templateRowActions() {
        val template = EdNodeTemplates.template("row-actions")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-row-actions", emptySet())
        assertEquals("Row", node.kind)
        assertEquals(2, node.children.size)
    }

    @Test
    fun templateColumnForm() {
        val template = EdNodeTemplates.template("column-form")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-column-form", emptySet())
        assertEquals("Column", node.kind)
        assertEquals(3, node.children.size)
    }

    @Test
    fun templateBoxCentered() {
        val template = EdNodeTemplates.template("box-centered")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-box-centered", emptySet())
        assertEquals("Box", node.kind)
        assertEquals(1, node.children.size)
    }

    @Test
    fun templateSpacer16() {
        val template = EdNodeTemplates.template("spacer-16")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-spacer-16", emptySet())
        assertEquals("Spacer", node.kind)
        assertEquals(0, node.children.size)
    }

    @Test
    fun templateDivider() {
        val template = EdNodeTemplates.template("divider")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-divider", emptySet())
        assertEquals("Divider", node.kind)
        assertEquals(0, node.children.size)
    }

    @Test
    fun templateImageHero() {
        val template = EdNodeTemplates.template("image-hero")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-image-hero", emptySet())
        assertEquals("Image", node.kind)
        assertEquals(0, node.children.size)
    }

    @Test
    fun templateAvatar() {
        val template = EdNodeTemplates.template("avatar")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-avatar", emptySet())
        assertEquals("Avatar", node.kind)
        assertEquals(0, node.children.size)
    }

    @Test
    fun templateIcon() {
        val template = EdNodeTemplates.template("icon")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-icon", emptySet())
        assertEquals("Icon", node.kind)
        assertEquals(0, node.children.size)
    }

    @Test
    fun templateBadge() {
        val template = EdNodeTemplates.template("badge")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-badge", emptySet())
        assertEquals("Badge", node.kind)
        assertEquals(0, node.children.size)
    }

    @Test
    fun templateProgress() {
        val template = EdNodeTemplates.template("progress")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-progress", emptySet())
        assertEquals("Progress", node.kind)
        assertEquals(0, node.children.size)
    }

    @Test
    fun templateTopBar() {
        val template = EdNodeTemplates.template("top-bar")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-top-bar", emptySet())
        assertEquals("TopBar", node.kind)
        assertEquals(0, node.children.size)
    }

    @Test
    fun templateBottomBar() {
        val template = EdNodeTemplates.template("bottom-bar")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-bottom-bar", emptySet())
        assertEquals("BottomBar", node.kind)
        assertEquals(3, node.children.size)
    }

    @Test
    fun templateTabs() {
        val template = EdNodeTemplates.template("tabs")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-tabs", emptySet())
        assertEquals("Tabs", node.kind)
        assertEquals(3, node.children.size)
    }

    @Test
    fun templateDialogConfirm() {
        val template = EdNodeTemplates.template("dialog-confirm")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-dialog-confirm", emptySet())
        assertEquals("Dialog", node.kind)
        assertEquals(1, node.children.size)
    }

    @Test
    fun templateScaffoldBasic() {
        val template = EdNodeTemplates.template("scaffold-basic")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-scaffold-basic", emptySet())
        assertEquals("Scaffold", node.kind)
        assertEquals(2, node.children.size)
    }

    @Test
    fun templateScrollColumn() {
        val template = EdNodeTemplates.template("scroll-column")
        assertNotNull(template)
        val node = EdNodeTemplates.instantiate(template, "n-scroll-column", emptySet())
        assertEquals("Scroll", node.kind)
        assertEquals(1, node.children.size)
    }

    @Test
    fun commandUndo() {
        val command = EdCommands.command("undo")
        assertNotNull(command)
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                ),
            ),
        )
    }

    @Test
    fun commandRedo() {
        val command = EdCommands.command("redo")
        assertNotNull(command)
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                ),
            ),
        )
    }

    @Test
    fun commandCut() {
        val command = EdCommands.command("cut")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 1,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandCopy() {
        val command = EdCommands.command("copy")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 1,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandPaste() {
        val command = EdCommands.command("paste")
        assertNotNull(command)
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                ),
            ),
        )
    }

    @Test
    fun commandDuplicate() {
        val command = EdCommands.command("duplicate")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 1,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandDelete() {
        val command = EdCommands.command("delete")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 1,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandSelectAll() {
        val command = EdCommands.command("select-all")
        assertNotNull(command)
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                ),
            ),
        )
    }

    @Test
    fun commandSelectNone() {
        val command = EdCommands.command("select-none")
        assertNotNull(command)
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                ),
            ),
        )
    }

    @Test
    fun commandSelectSiblings() {
        val command = EdCommands.command("select-siblings")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 1,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandExpandSelection() {
        val command = EdCommands.command("expand-selection")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 1,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandGroup() {
        val command = EdCommands.command("group")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 2,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandUngroup() {
        val command = EdCommands.command("ungroup")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 1,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandWrapColumn() {
        val command = EdCommands.command("wrap-column")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 1,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandWrapRow() {
        val command = EdCommands.command("wrap-row")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 1,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandWrapBox() {
        val command = EdCommands.command("wrap-box")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 1,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandPromote() {
        val command = EdCommands.command("promote")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 1,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandDemote() {
        val command = EdCommands.command("demote")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 1,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandBringForward() {
        val command = EdCommands.command("bring-forward")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 1,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandSendBackward() {
        val command = EdCommands.command("send-backward")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 1,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandBringToFront() {
        val command = EdCommands.command("bring-to-front")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 1,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandSendToBack() {
        val command = EdCommands.command("send-to-back")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 1,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandAlignLeft() {
        val command = EdCommands.command("align-left")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 2,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandAlignCenterH() {
        val command = EdCommands.command("align-center-h")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 2,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandAlignRight() {
        val command = EdCommands.command("align-right")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 2,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandAlignTop() {
        val command = EdCommands.command("align-top")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 2,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandAlignCenterV() {
        val command = EdCommands.command("align-center-v")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 2,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandAlignBottom() {
        val command = EdCommands.command("align-bottom")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 2,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandDistributeH() {
        val command = EdCommands.command("distribute-h")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 3,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandDistributeV() {
        val command = EdCommands.command("distribute-v")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 3,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandEqualizeWidth() {
        val command = EdCommands.command("equalize-width")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 2,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandEqualizeHeight() {
        val command = EdCommands.command("equalize-height")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 2,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandZoomIn() {
        val command = EdCommands.command("zoom-in")
        assertNotNull(command)
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                ),
            ),
        )
    }

    @Test
    fun commandZoomOut() {
        val command = EdCommands.command("zoom-out")
        assertNotNull(command)
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                ),
            ),
        )
    }

    @Test
    fun commandZoomFit() {
        val command = EdCommands.command("zoom-fit")
        assertNotNull(command)
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                ),
            ),
        )
    }

    @Test
    fun commandZoomSelection() {
        val command = EdCommands.command("zoom-selection")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 1,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandToggleGrid() {
        val command = EdCommands.command("toggle-grid")
        assertNotNull(command)
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                ),
            ),
        )
    }

    @Test
    fun commandToggleRulers() {
        val command = EdCommands.command("toggle-rulers")
        assertNotNull(command)
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                ),
            ),
        )
    }

    @Test
    fun commandFind() {
        val command = EdCommands.command("find")
        assertNotNull(command)
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                ),
            ),
        )
    }

    @Test
    fun commandReplace() {
        val command = EdCommands.command("replace")
        assertNotNull(command)
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                ),
            ),
        )
    }

    @Test
    fun commandRename() {
        val command = EdCommands.command("rename")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 1,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandExtractComponent() {
        val command = EdCommands.command("extract-component")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 1,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandInlineComponent() {
        val command = EdCommands.command("inline-component")
        assertNotNull(command)
        assertFalse(EdCommands.isEnabled(command, EdCommandContext()))
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    selectionSize = 1,
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                    focusIsContainer = true,
                    focusIsInstance = true,
                ),
            ),
        )
    }

    @Test
    fun commandCheckpoint() {
        val command = EdCommands.command("checkpoint")
        assertNotNull(command)
        assertTrue(
            EdCommands.isEnabled(
                command,
                EdCommandContext(
                    clipboardEmpty = false,
                    canUndo = true,
                    canRedo = true,
                ),
            ),
        )
    }

    @Test
    fun geometryTranslateCase0() {
        val rect =
            EdRect(0.0, 0.0, 10.0, 10.0)
                .translated(5.0, 5.0)
        assertEquals(5.0, rect.left)
        assertEquals(5.0, rect.top)
        assertEquals(100.0, rect.area)
    }

    @Test
    fun geometryTranslateCase1() {
        val rect =
            EdRect(10.0, 20.0, 100.0, 50.0)
                .translated(-10.0, -20.0)
        assertEquals(0.0, rect.left)
        assertEquals(0.0, rect.top)
        assertEquals(5000.0, rect.area)
    }

    @Test
    fun geometryTranslateCase2() {
        val rect =
            EdRect(5.0, 5.0, 30.0, 40.0)
                .translated(15.0, 25.0)
        assertEquals(20.0, rect.left)
        assertEquals(30.0, rect.top)
        assertEquals(1200.0, rect.area)
    }

    @Test
    fun geometryTranslateCase3() {
        val rect =
            EdRect(-20.0, -30.0, 60.0, 60.0)
                .translated(20.0, 30.0)
        assertEquals(0.0, rect.left)
        assertEquals(0.0, rect.top)
        assertEquals(3600.0, rect.area)
    }

    @Test
    fun geometryTranslateCase4() {
        val rect =
            EdRect(100.0, 100.0, 1.0, 1.0)
                .translated(1.0, 1.0)
        assertEquals(101.0, rect.left)
        assertEquals(101.0, rect.top)
        assertEquals(1.0, rect.area)
    }

    @Test
    fun geometryTranslateCase5() {
        val rect =
            EdRect(3.0, 7.0, 11.0, 13.0)
                .translated(17.0, 19.0)
        assertEquals(20.0, rect.left)
        assertEquals(26.0, rect.top)
        assertEquals(143.0, rect.area)
    }

    @Test
    fun viewportConvertCase0() {
        val viewport = EdViewport(panX = 10.0, panY = 10.0, zoom = 0.5)
        val canvas = viewport.toCanvas(EdPoint(200.0, 200.0))
        assertTrue(kotlin.math.abs(canvas.x - 380.0) < 1e-9)
        val back = viewport.toScreen(canvas)
        assertTrue(kotlin.math.abs(back.x - 200.0) < 1e-9)
    }

    @Test
    fun viewportConvertCase1() {
        val viewport = EdViewport(panX = 0.0, panY = 0.0, zoom = 1.0)
        val canvas = viewport.toCanvas(EdPoint(200.0, 200.0))
        assertTrue(kotlin.math.abs(canvas.x - 200.0) < 1e-9)
        val back = viewport.toScreen(canvas)
        assertTrue(kotlin.math.abs(back.x - 200.0) < 1e-9)
    }

    @Test
    fun viewportConvertCase2() {
        val viewport = EdViewport(panX = -30.0, panY = -30.0, zoom = 2.0)
        val canvas = viewport.toCanvas(EdPoint(200.0, 200.0))
        assertTrue(kotlin.math.abs(canvas.x - 115.0) < 1e-9)
        val back = viewport.toScreen(canvas)
        assertTrue(kotlin.math.abs(back.x - 200.0) < 1e-9)
    }

    @Test
    fun viewportConvertCase3() {
        val viewport = EdViewport(panX = 100.0, panY = 100.0, zoom = 4.0)
        val canvas = viewport.toCanvas(EdPoint(200.0, 200.0))
        assertTrue(kotlin.math.abs(canvas.x - 25.0) < 1e-9)
        val back = viewport.toScreen(canvas)
        assertTrue(kotlin.math.abs(back.x - 200.0) < 1e-9)
    }

    @Test
    fun viewportConvertCase4() {
        val viewport = EdViewport(panX = 7.0, panY = 7.0, zoom = 0.25)
        val canvas = viewport.toCanvas(EdPoint(200.0, 200.0))
        assertTrue(kotlin.math.abs(canvas.x - 772.0) < 1e-9)
        val back = viewport.toScreen(canvas)
        assertTrue(kotlin.math.abs(back.x - 200.0) < 1e-9)
    }
}
