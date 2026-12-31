package dev.rotalex.lutter.editing.multitarget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ShortcutsPaletteTest {
    @Test
    fun parseModPerPlatform() {
        val windows = KeyChord.parse("Mod+Shift+S", ShortcutPlatform.WINDOWS)
        assertEquals(setOf(KeyModifier.CONTROL, KeyModifier.SHIFT), windows?.modifiers)
        assertEquals("S", windows?.key)
        val mac = KeyChord.parse("Mod+Shift+S", ShortcutPlatform.MACOS)
        assertEquals(setOf(KeyModifier.META, KeyModifier.SHIFT), mac?.modifiers)
    }

    @Test
    fun parseRejectsBadModifier() {
        assertNull(KeyChord.parse("Hyper+S"))
        assertNull(KeyChord.parse(""))
        assertNull(KeyChord.parse("   "))
    }

    @Test
    fun parseNormalizesKeys() {
        assertEquals("Escape", KeyChord.parse("esc")?.key)
        assertEquals("ArrowLeft", KeyChord.parse("Alt+Left")?.key)
        assertEquals("Enter", KeyChord.parse("return")?.key)
        assertEquals("F6", KeyChord.parse("F6")?.key)
        assertEquals("A", KeyChord.parse("a")?.key)
    }

    @Test
    fun displayPerPlatform() {
        val chord = KeyChord(setOf(KeyModifier.META, KeyModifier.SHIFT), "S")
        assertEquals("Shift+Cmd+S", chord.display(ShortcutPlatform.MACOS))
        val ctrl = KeyChord(setOf(KeyModifier.CONTROL, KeyModifier.ALT), "Delete")
        assertEquals("Ctrl+Alt+Delete", ctrl.display(ShortcutPlatform.WINDOWS))
        assertEquals("Ctrl+Option+Delete", ctrl.display(ShortcutPlatform.MACOS))
    }

    @Test
    fun symbolAndSpokenDisplay() {
        val chord = KeyChord(setOf(KeyModifier.META, KeyModifier.SHIFT), "P")
        assertEquals("⇧⌘P", chord.symbolDisplay())
        assertTrue(chord.spoken(ShortcutPlatform.MACOS).contains("plus"))
    }

    @Test
    fun chordSequenceParse() {
        val sequence = ChordSequence.parse("Mod+K Mod+S", ShortcutPlatform.WINDOWS)
        assertNotNull(sequence)
        assertEquals(2, sequence.chords.size)
        assertEquals("Ctrl+K Ctrl+S", sequence.display(ShortcutPlatform.WINDOWS))
        assertNull(ChordSequence.parse("Hyper+K Mod+S"))
    }

    @Test
    fun contextExpressionBasics() {
        assertTrue(ContextExpression.evaluate("", emptySet()))
        assertTrue(ContextExpression.evaluate("documentOpen", setOf("documentOpen")))
        assertFalse(ContextExpression.evaluate("documentOpen", emptySet()))
        assertTrue(
            ContextExpression.evaluate(
                "documentOpen && !textEditing",
                setOf("documentOpen"),
            ),
        )
        assertFalse(
            ContextExpression.evaluate(
                "documentOpen && !textEditing",
                setOf("documentOpen", "textEditing"),
            ),
        )
    }

    @Test
    fun contextExpressionPrecedenceAndParens() {
        val keys = setOf("a")
        assertTrue(ContextExpression.evaluate("a || b && c", keys))
        assertFalse(ContextExpression.evaluate("(a || b) && c", keys))
        assertTrue(ContextExpression.evaluate("!(b || c)", keys))
    }

    @Test
    fun contextExpressionInvalid() {
        assertFalse(ContextExpression.isValid("a &&"))
        assertFalse(ContextExpression.isValid("(a"))
        assertTrue(ContextExpression.isValid("a && (b || !c)"))
        assertFalse(ContextExpression.evaluate("a &&", setOf("a")))
    }

    @Test
    fun contextIdentifiers() {
        assertEquals(
            setOf("documentOpen", "textEditing"),
            ContextExpression.identifiers("documentOpen && !textEditing"),
        )
    }

    @Test
    fun defaultCommandsAuditClean() {
        assertTrue(DefaultCommands.audit().isEmpty(), DefaultCommands.audit().toString())
        assertTrue(DefaultCommands.commands.size >= 110)
        assertNotNull(DefaultCommands.byId("nav.palette"))
        assertTrue(DefaultCommands.categories().contains("File"))
    }

    @Test
    fun registryResolveRespectsContext() {
        val registry = CommandRegistry()
        val chord = KeyChord.parse("Mod+S", ShortcutPlatform.WINDOWS)!!
        assertNull(registry.resolve(chord, emptySet()))
        val resolved = registry.resolve(chord, setOf("documentOpen"))
        assertEquals("file.save", resolved?.id)
    }

    @Test
    fun registrySingleKeyInsertNeedsContext() {
        val registry = CommandRegistry()
        val chord = KeyChord.parse("T")!!
        assertNull(registry.resolve(chord, setOf("documentOpen", "textEditing")))
        assertEquals(
            "insert.text",
            registry.resolve(chord, setOf("documentOpen"))?.id,
        )
    }

    @Test
    fun registryRemapAndReset() {
        val registry = CommandRegistry()
        val newChord = KeyChord.parse("Mod+Shift+W", ShortcutPlatform.WINDOWS)
        registry.remap("file.save", newChord)
        assertTrue(registry.isRemapped("file.save"))
        assertEquals(newChord, registry.chordFor("file.save"))
        registry.remap("file.save", null)
        assertNull(registry.chordFor("file.save"))
        registry.resetBinding("file.save")
        assertFalse(registry.isRemapped("file.save"))
        assertNotNull(registry.chordFor("file.save"))
    }

    @Test
    fun registryConflictsDetected() {
        val registry =
            CommandRegistry(
                listOf(
                    CommandDef("a.one", "One", "Test", KeyChord.parse("Mod+J")),
                    CommandDef("a.two", "Two", "Test", KeyChord.parse("Mod+J")),
                    CommandDef("a.three", "Three", "Test", KeyChord.parse("Mod+K")),
                ),
            )
        val conflicts = registry.conflicts()
        assertEquals(1, conflicts.size)
        assertEquals(listOf("a.one", "a.two"), conflicts.first().commandIds)
    }

    @Test
    fun registryConflictsIgnoreDisjointContexts() {
        val registry =
            CommandRegistry(
                listOf(
                    CommandDef(
                        "a.one",
                        "One",
                        "Test",
                        KeyChord.parse("Mod+J"),
                        context = "textEditing",
                    ),
                    CommandDef(
                        "a.two",
                        "Two",
                        "Test",
                        KeyChord.parse("Mod+J"),
                        context = "!textEditing",
                    ),
                ),
            )
        assertTrue(registry.conflicts().isEmpty())
    }

    @Test
    fun defaultKeymapHasNoConflicts() {
        val conflicts = CommandRegistry().conflicts()
        assertTrue(conflicts.isEmpty(), conflicts.toString())
    }

    @Test
    fun keymapExportImportRoundTrip() {
        val registry = CommandRegistry()
        registry.remap("file.save", KeyChord.parse("Mod+Shift+W", ShortcutPlatform.WINDOWS))
        registry.remap("edit.undo", null)
        val exported = registry.exportKeymap(ShortcutPlatform.WINDOWS)
        val other = CommandRegistry()
        val problems = other.importKeymap(exported, ShortcutPlatform.WINDOWS)
        assertTrue(problems.isEmpty(), problems.toString())
        assertEquals(registry.chordFor("file.save"), other.chordFor("file.save"))
        assertNull(other.chordFor("edit.undo"))
    }

    @Test
    fun keymapImportReportsProblems() {
        val registry = CommandRegistry()
        val problems =
            registry.importKeymap(
                "nope.command = Ctrl+J\nfile.save = Hyper+J\nmalformed line",
                ShortcutPlatform.WINDOWS,
            )
        assertEquals(3, problems.size)
    }

    @Test
    fun cheatSheetGroupsByCategory() {
        val sheet = CommandRegistry().cheatSheet(ShortcutPlatform.WINDOWS)
        assertTrue(sheet.contains("File"))
        assertTrue(sheet.contains("Save"))
        assertTrue(sheet.contains("Ctrl+S"))
    }

    @Test
    fun reservedShortcutsPerPlatform() {
        val cmdQ = KeyChord(setOf(KeyModifier.META), "Q")
        assertTrue(ReservedShortcuts.isReserved(cmdQ, ShortcutPlatform.MACOS))
        assertFalse(ReservedShortcuts.isReserved(cmdQ, ShortcutPlatform.WINDOWS))
        val altF4 = KeyChord(setOf(KeyModifier.ALT), "F4")
        assertTrue(ReservedShortcuts.isReserved(altF4, ShortcutPlatform.WINDOWS))
        val ctrlS = KeyChord(setOf(KeyModifier.CONTROL), "S")
        assertFalse(ReservedShortcuts.isReserved(ctrlS, ShortcutPlatform.WINDOWS))
    }

    @Test
    fun validateAssignmentWarnsSingleKey() {
        val single = KeyChord(emptySet(), "G")
        assertNotNull(ReservedShortcuts.validateAssignment(single, ShortcutPlatform.WINDOWS))
        val combo = KeyChord(setOf(KeyModifier.CONTROL), "G")
        assertNull(ReservedShortcuts.validateAssignment(combo, ShortcutPlatform.WINDOWS))
    }

    @Test
    fun sequenceMatcherMatches() {
        val sequence = ChordSequence.parse("Mod+K Mod+S", ShortcutPlatform.WINDOWS)!!
        val matcher = SequenceMatcher(mapOf(sequence to "file.saveAll"))
        val first = KeyChord.parse("Mod+K", ShortcutPlatform.WINDOWS)!!
        val second = KeyChord.parse("Mod+S", ShortcutPlatform.WINDOWS)!!
        assertEquals(SequenceMatcher.Result.Pending, matcher.feed(first, 0L))
        assertTrue(matcher.isPending())
        val matched = matcher.feed(second, 200L)
        assertTrue(matched is SequenceMatcher.Result.Matched)
        assertEquals("file.saveAll", (matched as SequenceMatcher.Result.Matched).commandId)
    }

    @Test
    fun sequenceMatcherTimeoutAndNoMatch() {
        val sequence = ChordSequence.parse("Mod+K Mod+S", ShortcutPlatform.WINDOWS)!!
        val matcher = SequenceMatcher(mapOf(sequence to "x"), timeoutMs = 500L)
        val first = KeyChord.parse("Mod+K", ShortcutPlatform.WINDOWS)!!
        val second = KeyChord.parse("Mod+S", ShortcutPlatform.WINDOWS)!!
        matcher.feed(first, 0L)
        assertEquals(SequenceMatcher.Result.NoMatch, matcher.feed(second, 2000L))
        assertEquals(
            SequenceMatcher.Result.NoMatch,
            matcher.feed(KeyChord.parse("Mod+J", ShortcutPlatform.WINDOWS)!!, 3000L),
        )
    }

    @Test
    fun usageFrecencyDecays() {
        val usage = CommandUsage()
        usage.record("file.save", 0L)
        usage.record("file.save", 0L)
        usage.record("edit.undo", 0L)
        assertEquals(2, usage.count("file.save"))
        val fresh = usage.frecency("file.save", 0L)
        val stale = usage.frecency("file.save", 30L * 86_400_000L)
        assertTrue(fresh > stale)
        assertEquals(listOf("edit.undo", "file.save"), usage.recentIds())
    }

    @Test
    fun fuzzyScoreSubsequence() {
        assertNotNull(CommandPalette.fuzzyScore("sv", "Save"))
        assertNull(CommandPalette.fuzzyScore("xyz", "Save"))
        val exact = CommandPalette.fuzzyScore("save", "Save")!!.first
        val scattered = CommandPalette.fuzzyScore("save", "Show All Versions Everywhere")!!.first
        assertTrue(exact > scattered)
    }

    @Test
    fun fuzzyScoreWordBoundaries() {
        val boundary = CommandPalette.fuzzyScore("cp", "Command Palette")!!.first
        val inside = CommandPalette.fuzzyScore("cp", "Escape")!!.first
        assertTrue(boundary > inside)
    }

    @Test
    fun paletteSearchFindsSave() {
        val registry = CommandRegistry()
        val results =
            CommandPalette.search(
                registry,
                "save",
                setOf("documentOpen"),
            )
        assertTrue(results.isNotEmpty())
        assertEquals("file.save", results.first().command.id)
        assertTrue(results.first().enabled)
    }

    @Test
    fun paletteSearchDisabledSinksButVisible() {
        val registry = CommandRegistry()
        val results = CommandPalette.search(registry, "save", emptySet())
        val save = results.firstOrNull { it.command.id == "file.save" }
        assertNotNull(save)
        assertFalse(save.enabled)
    }

    @Test
    fun paletteEmptyQueryShowsRecentFirst() {
        val registry = CommandRegistry()
        val usage = CommandUsage()
        usage.record("target.flutter", 1000L)
        val results =
            CommandPalette.search(
                registry,
                "",
                setOf("documentOpen"),
                usage,
                nowMs = 1000L,
            )
        assertEquals("target.flutter", results.first().command.id)
    }

    @Test
    fun paletteKeywordSearch() {
        val registry = CommandRegistry()
        val results =
            CommandPalette.search(
                registry,
                "dart",
                setOf("documentOpen"),
            )
        assertTrue(results.any { it.command.id == "target.flutter" })
    }

    @Test
    fun paletteHighlightSegments() {
        val segments = CommandPalette.highlight("Save All", listOf(0, 1, 2, 3))
        assertEquals(listOf("Save" to true, " All" to false), segments)
        assertEquals(
            listOf("Save" to false),
            CommandPalette.highlight("Save", emptyList()),
        )
    }

    @Test
    fun paletteSessionNavigationAndConfirm() {
        val registry = CommandRegistry()
        val usage = CommandUsage()
        val session = PaletteSession(registry, usage)
        val results = session.updateQuery("save", setOf("documentOpen"), nowMs = 0L)
        assertTrue(results.size > 1)
        assertEquals(1, session.moveSelection(1))
        assertEquals(0, session.moveSelection(-1))
        val confirmed = session.confirm(nowMs = 10L)
        assertEquals("file.save", confirmed?.id)
        assertEquals(1, usage.count("file.save"))
    }

    @Test
    fun paletteSessionWrapsSelection() {
        val registry = CommandRegistry()
        val session = PaletteSession(registry)
        val results = session.updateQuery("export", setOf("documentOpen"))
        session.moveSelection(-1)
        assertEquals(results.size - 1, session.selectedIndex)
    }

    @Test
    fun paletteSessionConfirmDisabledReturnsNull() {
        val registry = CommandRegistry()
        val session = PaletteSession(registry)
        session.updateQuery("save", emptySet())
        val selected = session.selected()
        if (selected != null && !selected.enabled) {
            assertNull(session.confirm(0L))
        }
    }
}

class ShortcutsExtensionTest {
    @Test
    fun rawKeyEventNormalization() {
        val save = RawKeyEvent(keyCode = 83, control = true)
        assertEquals(
            KeyChord(setOf(KeyModifier.CONTROL), "S"),
            KeyEventNormalizer.chordOf(save),
        )
        assertEquals("Escape", KeyEventNormalizer.keyName(RawKeyEvent(27)))
        assertEquals("F5", KeyEventNormalizer.keyName(RawKeyEvent(116)))
        assertTrue(KeyEventNormalizer.isModifierOnly(RawKeyEvent(16, shift = true)))
    }

    @Test
    fun keyboardLayoutPositionalMapping() {
        val azertyA = KeyChord(setOf(KeyModifier.CONTROL), "A")
        assertEquals("Q", KeyboardLayouts.toPositional(azertyA, "azerty").key)
        assertEquals("A", KeyboardLayouts.toPositional(azertyA, "qwerty").key)
        val qwertzY = KeyChord(setOf(KeyModifier.CONTROL), "Y")
        assertEquals("Z", KeyboardLayouts.toPositional(qwertzY, "qwertz").key)
    }

    @Test
    fun chordCaptureFlow() {
        val capture = ChordCapture(ShortcutPlatform.WINDOWS)
        assertFalse(capture.feed(RawKeyEvent(17, control = true)))
        assertTrue(capture.feed(RawKeyEvent(74, control = true)))
        assertEquals("J", capture.captured?.key)
        val registry = CommandRegistry()
        assertNull(capture.problem(registry, "file.save"))
        capture.reset()
        assertNull(capture.captured)
        assertTrue(capture.feed(RawKeyEvent(27)))
        assertNull(capture.captured)
    }

    @Test
    fun chordCaptureDetectsClash() {
        val capture = ChordCapture(ShortcutPlatform.WINDOWS)
        capture.feed(RawKeyEvent(83, control = true))
        val problem = capture.problem(CommandRegistry(), "edit.undo")
        assertNotNull(problem)
        assertTrue(problem.contains("Save"))
    }

    @Test
    fun conflictAlternativesAreFree() {
        val registry = CommandRegistry()
        val chord = KeyChord.parse("Mod+S", ShortcutPlatform.WINDOWS)!!
        val alternatives = ConflictResolver.alternatives(chord, registry)
        for (alternative in alternatives) {
            assertTrue(registry.commandsForChord(alternative).isEmpty())
        }
        val clashes = ConflictResolver.conflictingCommands(registry, "edit.undo", chord)
        assertEquals(listOf("file.save"), clashes.map { it.id })
    }

    @Test
    fun commandEnablementSnapshot() {
        val registry = CommandRegistry()
        val enabled = CommandEnablement.enabledIds(registry, setOf("documentOpen"))
        assertTrue("file.save" in enabled)
        assertFalse("edit.undo" in enabled)
        val unknown =
            CommandEnablement.unknownContextKeys(
                registry,
                CommandEnablement.knownContextKeys,
            )
        assertTrue(unknown.isEmpty(), unknown.toString())
    }
}
