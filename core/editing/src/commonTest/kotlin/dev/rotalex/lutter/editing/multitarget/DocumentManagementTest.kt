package dev.rotalex.lutter.editing.multitarget

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DocumentManagementTest {
    private fun workspace(): DocWorkspace {
        val ws = DocWorkspace()
        ws.create(MtId("a"), "Alpha", nowMs = 1000L)
        ws.create(MtId("b"), "Beta", nowMs = 2000L)
        ws.create(MtId("c"), "Gamma", nowMs = 3000L)
        return ws
    }

    private fun node(
        id: String,
        kind: String,
        children: List<MtNode> = emptyList(),
    ) = MtNode(MtId(id), kind, children = children)

    private fun document(): MtDocument =
        MtDocument(
            id = MtId("doc"),
            name = "Sample",
            screens =
                listOf(
                    MtScreen(
                        MtId("s1"),
                        "Home",
                        node(
                            "root",
                            "Column",
                            listOf(
                                MtNode(
                                    MtId("t1"),
                                    "Text",
                                    props = listOf(MtProp("text", MtValue.Binding("user.name"))),
                                ),
                                MtNode(
                                    MtId("b1"),
                                    "Button",
                                    props = listOf(MtProp("onClick", MtValue.Text("save"))),
                                ),
                            ),
                        ),
                    ),
                    MtScreen(MtId("s2"), "Settings", node("root2", "Column")),
                ),
            components = listOf(MtComponent(MtId("c1"), "Header", node("h", "Row"))),
        )

    @Test
    fun createUniquifiesName() {
        val ws = workspace()
        val result = ws.create(MtId("d"), "Alpha", nowMs = 4000L)
        assertTrue(result is DocResult.Ok)
        assertEquals("Alpha 2", (result as DocResult.Ok).entry?.name)
        val third = ws.create(MtId("e"), "alpha", nowMs = 5000L)
        assertEquals("alpha 3", (third as DocResult.Ok).entry?.name)
    }

    @Test
    fun createRejectsDuplicateIdAndBadName() {
        val ws = workspace()
        assertTrue(ws.create(MtId("a"), "Other", 1L) is DocResult.Rejected)
        assertTrue(ws.create(MtId("x"), "bad/name", 1L) is DocResult.Rejected)
        assertTrue(ws.create(MtId("y"), "   ", 1L) is DocResult.Rejected)
    }

    @Test
    fun renameRules() {
        val ws = workspace()
        assertTrue(ws.rename(MtId("a"), "Beta", 10L) is DocResult.Rejected)
        assertTrue(ws.rename(MtId("a"), "Alpha Prime", 10L) is DocResult.Ok)
        assertEquals("Alpha Prime", ws.byId(MtId("a"))?.name)
        assertEquals(10L, ws.byId(MtId("a"))?.modifiedAtMs)
        assertTrue(ws.rename(MtId("missing"), "X", 10L) is DocResult.Rejected)
    }

    @Test
    fun duplicateGetsCopyName() {
        val ws = workspace()
        val first = ws.duplicate(MtId("a"), MtId("a2"), 10L)
        assertEquals("Alpha copy", (first as DocResult.Ok).entry?.name)
        val second = ws.duplicate(MtId("a"), MtId("a3"), 11L)
        assertEquals("Alpha copy 2", (second as DocResult.Ok).entry?.name)
    }

    @Test
    fun trashRestoreDeleteFlow() {
        val ws = workspace()
        assertTrue(ws.deletePermanently(MtId("a")) is DocResult.Rejected)
        assertTrue(ws.trash(MtId("a"), 100L) is DocResult.Ok)
        assertEquals(2, ws.liveCount())
        assertTrue(ws.restore(MtId("a"), 200L) is DocResult.Ok)
        assertEquals(3, ws.liveCount())
        ws.trash(MtId("a"), 300L)
        assertTrue(ws.deletePermanently(MtId("a")) is DocResult.Ok)
        assertNull(ws.byId(MtId("a")))
    }

    @Test
    fun restoreUniquifiesOnCollision() {
        val ws = workspace()
        ws.trash(MtId("a"), 100L)
        ws.create(MtId("d"), "Alpha", 200L)
        val restored = ws.restore(MtId("a"), 300L)
        assertEquals("Alpha 2", (restored as DocResult.Ok).entry?.name)
    }

    @Test
    fun favoritesAndTags() {
        val ws = workspace()
        ws.toggleFavorite(MtId("b"))
        assertTrue(ws.byId(MtId("b"))!!.favorite)
        ws.toggleFavorite(MtId("b"))
        assertFalse(ws.byId(MtId("b"))!!.favorite)
        ws.addTag(MtId("a"), "  Client ")
        ws.addTag(MtId("b"), "client")
        assertEquals(listOf("client" to 2), ws.tagCounts())
        ws.removeTag(MtId("a"), "client")
        assertEquals(listOf("client" to 1), ws.tagCounts())
        assertTrue(ws.addTag(MtId("a"), " ") is DocResult.Rejected)
    }

    @Test
    fun queryFiltersAndSorts() {
        val ws = workspace()
        ws.toggleFavorite(MtId("a"))
        val recent = ws.query(sort = DocSort.RECENT).map { it.name }
        assertEquals(listOf("Gamma", "Beta", "Alpha"), recent)
        val favorites = ws.query(DocFilter(onlyFavorites = true)).map { it.name }
        assertEquals(listOf("Alpha"), favorites)
        val byName = ws.query(sort = DocSort.NAME_ASC).map { it.name }
        assertEquals(listOf("Alpha", "Beta", "Gamma"), byName)
    }

    @Test
    fun querySearchTerms() {
        val ws = workspace()
        ws.addTag(MtId("b"), "mobile")
        assertEquals(1, ws.query(DocFilter(query = "alp")).size)
        assertEquals(1, ws.query(DocFilter(query = "tag:mobile")).size)
        assertEquals(0, ws.query(DocFilter(query = "tag:web")).size)
        assertEquals(3, ws.query(DocFilter(query = "")).size)
    }

    @Test
    fun docQueryParsing() {
        val query = DocQuery.parse("login tag:auth fav target:flutter")
        assertEquals(listOf("login"), query.terms)
        assertEquals("auth", query.tag)
        assertEquals(MtTarget.FLUTTER, query.target)
        assertTrue(query.favoritesOnly)
    }

    @Test
    fun locksExpire() {
        val ws = workspace()
        assertTrue(ws.acquireLock(MtId("a"), "jessica", 0L, leaseMs = 1000L) is DocResult.Ok)
        assertTrue(ws.acquireLock(MtId("a"), "other", 500L) is DocResult.Rejected)
        assertTrue(ws.acquireLock(MtId("a"), "jessica", 500L, leaseMs = 1000L) is DocResult.Ok)
        assertTrue(ws.acquireLock(MtId("a"), "other", 2000L) is DocResult.Ok)
        assertTrue(ws.releaseLock(MtId("a"), "jessica") is DocResult.Rejected)
        assertTrue(ws.releaseLock(MtId("a"), "other") is DocResult.Ok)
    }

    @Test
    fun purgeTrashRetention() {
        val ws = workspace()
        ws.trash(MtId("a"), 0L)
        ws.trash(MtId("b"), 9000L)
        assertEquals(1, ws.purgeCandidates(nowMs = 10000L, retentionMs = 5000L).size)
        assertEquals(1, ws.purgeTrash(nowMs = 10000L, retentionMs = 5000L))
        assertNull(ws.byId(MtId("a")))
        assertTrue(ws.byId(MtId("b"))!!.isTrashed)
    }

    @Test
    fun namingValidation() {
        assertNull(DocNaming.validate("My App"))
        assertTrue(DocNaming.validate("") != null)
        assertTrue(DocNaming.validate("a/b") != null)
        assertTrue(DocNaming.validate(".hidden") != null)
        assertTrue(DocNaming.validate("x".repeat(81)) != null)
        assertTrue(DocNaming.validate("con") != null)
    }

    @Test
    fun namingSlugAndPascal() {
        assertEquals("my-cool-app", DocNaming.slugify("My Cool App!"))
        assertEquals("document", DocNaming.slugify("!!!"))
        assertEquals("MyCoolApp", DocNaming.pascalCase("my cool-app"))
        assertEquals("Doc2faLogin", DocNaming.pascalCase("2fa login"))
    }

    @Test
    fun exportFileNamesPerTarget() {
        assertEquals("MyApp.kt", DocNaming.exportFileName("My App", MtTarget.COMPOSE_MP))
        assertEquals("my_app.dart", DocNaming.exportFileName("My App", MtTarget.FLUTTER))
        assertEquals("MyApp.tsx", DocNaming.exportFileName("My App", MtTarget.REACT_WEB))
        assertEquals("my-app.html", DocNaming.exportFileName("My App", MtTarget.HTML_CSS))
        assertEquals("MyApp.swift", DocNaming.exportFileName("My App", MtTarget.SWIFTUI))
        assertEquals("my_app.xml", DocNaming.exportFileName("My App", MtTarget.ANDROID_XML))
    }

    @Test
    fun tabsOpenCloseFallback() {
        val tabs = DocTabs()
        tabs.open(MtId("a"), 0L)
        tabs.open(MtId("b"), 1L)
        tabs.open(MtId("c"), 2L)
        assertEquals(MtId("c"), tabs.activeId)
        tabs.close(MtId("c"))
        assertEquals(MtId("b"), tabs.activeId)
        tabs.open(MtId("a"), 3L)
        assertEquals(2, tabs.all().size)
        assertEquals(MtId("a"), tabs.activeId)
    }

    @Test
    fun tabsDirtyRefusesClose() {
        val tabs = DocTabs()
        tabs.open(MtId("a"), 0L)
        tabs.setDirty(MtId("a"), true)
        tabs.close(MtId("a"))
        assertTrue(tabs.isOpen(MtId("a")))
        assertEquals(1, tabs.dirtyTabs().size)
        tabs.close(MtId("a"), force = true)
        assertFalse(tabs.isOpen(MtId("a")))
        assertNull(tabs.activeId)
    }

    @Test
    fun tabsPinnedSurviveCloseOthers() {
        val tabs = DocTabs()
        tabs.open(MtId("a"), 0L)
        tabs.open(MtId("b"), 1L)
        tabs.open(MtId("c"), 2L)
        tabs.setPinned(MtId("a"), true)
        assertEquals(MtId("a"), tabs.all().first().documentId)
        val closed = tabs.closeOthers(MtId("c"))
        assertEquals(1, closed)
        assertTrue(tabs.isOpen(MtId("a")))
        assertTrue(tabs.isOpen(MtId("c")))
    }

    @Test
    fun tabsCycle() {
        val tabs = DocTabs()
        tabs.open(MtId("a"), 0L)
        tabs.open(MtId("b"), 1L)
        assertEquals(MtId("a"), tabs.activateNext(2L))
        assertEquals(MtId("b"), tabs.activatePrevious(3L))
    }

    @Test
    fun recentsMoveToFrontAndCap() {
        val recents = DocRecents(capacity = 3)
        recents.record(MtId("a"))
        recents.record(MtId("b"))
        recents.record(MtId("a"))
        assertEquals(listOf(MtId("a"), MtId("b")), recents.list())
        recents.record(MtId("c"))
        recents.record(MtId("d"))
        assertEquals(3, recents.list().size)
        assertEquals(MtId("d"), recents.list().first())
    }

    @Test
    fun recentsResolveSkipsTrashed() {
        val ws = workspace()
        val recents = DocRecents()
        recents.record(MtId("a"))
        recents.record(MtId("b"))
        ws.trash(MtId("b"), 10L)
        assertEquals(listOf("Alpha"), recents.resolve(ws).map { it.name })
    }

    @Test
    fun dirtyTrackerRevisions() {
        val tracker = DocDirtyTracker()
        assertFalse(tracker.isDirty)
        tracker.edited(100L)
        tracker.edited(200L)
        assertTrue(tracker.isDirty)
        assertEquals(2L, tracker.unsavedEdits)
        tracker.saved(300L)
        assertFalse(tracker.isDirty)
        assertEquals(200L, tracker.idleMs(400L))
    }

    @Test
    fun autosaveIdleDecision() {
        val tracker = DocDirtyTracker()
        tracker.saved(0L)
        tracker.edited(1000L)
        val early = AutosavePolicy.decide(tracker, nowMs = 1500L)
        assertFalse(early.shouldSave)
        val idle = AutosavePolicy.decide(tracker, nowMs = 4000L)
        assertTrue(idle.shouldSave)
        assertEquals("idle", idle.reason)
    }

    @Test
    fun autosavePauses() {
        val tracker = DocDirtyTracker()
        tracker.edited(0L)
        assertFalse(
            AutosavePolicy.decide(tracker, 100_000L, batterySaver = true).shouldSave,
        )
        assertFalse(
            AutosavePolicy.decide(tracker, 100_000L, dragging = true).shouldSave,
        )
        assertFalse(
            AutosavePolicy
                .decide(
                    tracker,
                    100_000L,
                    config = AutosaveConfig(enabled = false),
                ).shouldSave,
        )
    }

    @Test
    fun autosaveEditCountThreshold() {
        val tracker = DocDirtyTracker()
        repeat(50) { tracker.edited(1000L) }
        val decision = AutosavePolicy.decide(tracker, nowMs = 1100L)
        assertTrue(decision.shouldSave)
        assertEquals("edit count threshold", decision.reason)
    }

    @Test
    fun snapshotPruningKeepsPinnedAndManual() {
        val snapshots =
            (1..6).map { i ->
                DocSnapshot("s$i", MtId("a"), i * 1000L, "auto $i", 100L, automatic = true)
            } +
                listOf(
                    DocSnapshot("pin", MtId("a"), 500L, "pinned", 100L, pinned = true),
                    DocSnapshot("manual", MtId("a"), 600L, "manual", 100L, automatic = false),
                )
        val pruned = SnapshotPolicy.prune(snapshots, keep = 2).map { it.id }
        assertEquals(listOf("s4", "s3", "s2", "s1"), pruned)
    }

    @Test
    fun documentStatistics() {
        val stats = DocStatistics.of(document())
        assertEquals(2, stats.screens)
        assertEquals(1, stats.components)
        assertEquals(5, stats.nodes)
        assertEquals(2, stats.maxDepth)
        assertEquals(2, stats.kinds["Column"])
        assertEquals(1, stats.boundProps)
        assertEquals(1, stats.actionProps)
        assertEquals("Column", stats.dominantKind())
    }

    @Test
    fun documentDiff() {
        val before = document()
        val after =
            before.copy(
                screens =
                    before.screens.drop(1) +
                        MtScreen(MtId("s3"), "Profile", node("r3", "Column")),
                theme = MtTheme("dark", dark = true),
            )
        val diff = DocDiff.between(before, after)
        assertEquals(listOf("Profile"), diff.screensAdded)
        assertEquals(listOf("Home"), diff.screensRemoved)
        assertTrue(diff.themeChanged)
        assertFalse(diff.isEmpty)
        assertTrue(diff.describe().contains("theme changed"))
        assertTrue(DocDiff.between(before, before).isEmpty)
    }

    @Test
    fun conflictClassification() {
        assertEquals(ConflictKind.NONE, DocConflicts.classify(5L, 5L, 5L))
        assertEquals(ConflictKind.LOCAL_AHEAD, DocConflicts.classify(5L, 7L, 5L))
        assertEquals(ConflictKind.REMOTE_AHEAD, DocConflicts.classify(5L, 5L, 8L))
        assertEquals(ConflictKind.DIVERGED, DocConflicts.classify(5L, 7L, 8L))
        assertEquals(
            ConflictStrategy.KEEP_BOTH,
            DocConflicts.recommended(ConflictKind.DIVERGED),
        )
    }

    @Test
    fun conflictMergeScreens() {
        val local = document()
        val remote =
            local.copy(
                screens =
                    listOf(
                        MtScreen(MtId("s9"), "Remote Only", node("r9", "Box")),
                        MtScreen(MtId("s1"), "Home Remote", node("r1", "Box")),
                    ),
            )
        val merged = DocConflicts.mergeScreens(local, remote)
        assertEquals(3, merged.screens.size)
        assertTrue(merged.screens.any { it.name == "Remote Only (remote)" })
        assertTrue(merged.screens.any { it.name == "Home" })
    }

    @Test
    fun importChecks() {
        assertTrue(DocImport.check("app.lutter", 1000L, 1).accepted)
        assertFalse(DocImport.check("app.exe", 1000L, 1).accepted)
        assertFalse(DocImport.check("app.json", 0L, 1).accepted)
        assertFalse(DocImport.check("app.json", 1000L, 99).accepted)
        assertTrue(DocImport.check("app.json", 1000L, 0).warnings.isNotEmpty())
        assertEquals("my app", DocImport.nameFromFile("my_app.lutter"))
    }

    @Test
    fun quotaMath() {
        val quota = DocQuota(usedBytes = 900L, limitBytes = 1000L)
        assertEquals(100L, quota.remainingBytes)
        assertEquals(90, quota.usedPercent)
        assertTrue(quota.canFit(100L))
        assertFalse(quota.canFit(101L))
        assertTrue(quota.isNearLimit())
    }

    @Test
    fun recoverySelection() {
        val entries =
            listOf(
                JournalEntry(MtId("a"), 1L, 100L, 10L, cleanShutdown = false),
                JournalEntry(MtId("a"), 2L, 200L, 10L, cleanShutdown = false),
                JournalEntry(MtId("b"), 1L, 300L, 10L, cleanShutdown = true),
            )
        val recoverable = DocRecovery.recoverable(entries)
        assertEquals(1, recoverable.size)
        assertEquals(2L, recoverable.first().revision)
        assertTrue(DocRecovery.shouldOffer(recoverable.first(), lastDiskSaveAtMs = 150L))
        assertFalse(DocRecovery.shouldOffer(recoverable.first(), lastDiskSaveAtMs = 250L))
    }

    @Test
    fun templatesCatalog() {
        assertTrue(DocTemplates.templates.size >= 20)
        assertEquals("Login", DocTemplates.byId("login")?.name)
        assertTrue(DocTemplates.byCategory("auth").isNotEmpty())
        assertTrue(DocTemplates.search("checkout").any { it.id == "checkout" })
        assertEquals(DocTemplates.templates.size, DocTemplates.search("").size)
        assertTrue(DocTemplates.categories().contains("commerce"))
    }

    @Test
    fun shareLinkExpiry() {
        val link = DocShareLink(MtId("a"), SharePermission.EDIT, expiresAtMs = 1000L)
        assertTrue(link.canEdit(500L))
        assertFalse(link.canEdit(1500L))
        val view = DocShareLink(MtId("a"), SharePermission.VIEW)
        assertTrue(view.isUsable(999_999L))
        assertFalse(view.canEdit(0L))
    }

    @Test
    fun timeAndByteLabels() {
        assertEquals("just now", DocTimeLabels.relative(1000L, 500L))
        assertEquals("5m ago", DocTimeLabels.relative(5 * 60_000L, 0L))
        assertEquals("3h ago", DocTimeLabels.relative(3 * 3_600_000L, 0L))
        assertEquals("2d ago", DocTimeLabels.relative(2 * 86_400_000L, 0L))
        assertEquals("512 B", DocTimeLabels.humanBytes(512L))
        assertEquals("1.5 KB", DocTimeLabels.humanBytes(1536L))
        assertEquals("2 MB", DocTimeLabels.humanBytes(2L * 1024L * 1024L))
    }

    @Test
    fun recordSaveUpdatesEntry() {
        val ws = workspace()
        ws.recordSave(MtId("a"), nowMs = 9999L, sizeBytes = 4096L, screenCount = 4, componentCount = 2)
        val entry = ws.byId(MtId("a"))!!
        assertEquals(4096L, entry.sizeBytes)
        assertEquals(4, entry.screenCount)
        assertEquals(4096L, ws.totalSizeBytes())
    }
}

class DocumentExtensionTest {
    @Test
    fun recencyGrouping() {
        val day = 86_400_000L
        val now = 100L * day
        val startToday = now - 3_600_000L
        assertEquals(
            DocRecencyBucket.TODAY,
            DocGrouping.bucket(now - 1000L, now, startToday),
        )
        assertEquals(
            DocRecencyBucket.YESTERDAY,
            DocGrouping.bucket(startToday - 1000L, now, startToday),
        )
        assertEquals(
            DocRecencyBucket.OLDER,
            DocGrouping.bucket(now - 90L * day, now, startToday),
        )
        assertEquals("This week", DocGrouping.title(DocRecencyBucket.THIS_WEEK))
    }

    @Test
    fun selectionRangeAndToggle() {
        val selection = DocSelection()
        val ids = listOf(MtId("a"), MtId("b"), MtId("c"), MtId("d"))
        selection.selectRange(ids, MtId("b"), MtId("d"))
        assertEquals(3, selection.size)
        selection.toggle(MtId("c"))
        assertFalse(selection.isSelected(MtId("c")))
        selection.clear()
        assertEquals(0, selection.size)
    }

    @Test
    fun batchOperationsReportFailures() {
        val ws = DocWorkspace()
        ws.create(MtId("a"), "Alpha", 0L)
        ws.create(MtId("b"), "Beta", 0L)
        val result = DocBatch.trashAll(ws, listOf(MtId("a"), MtId("missing")), 10L)
        assertEquals(listOf(MtId("a")), result.succeeded)
        assertTrue(result.failed.containsKey(MtId("missing")))
        assertFalse(result.allSucceeded)
        val favorites = DocBatch.favoriteAll(ws, listOf(MtId("b")))
        assertTrue(favorites.allSucceeded)
        assertTrue(ws.byId(MtId("b"))!!.favorite)
    }

    @Test
    fun duplicateDetection() {
        val ws =
            DocWorkspace(
                listOf(
                    DocEntry(MtId("a"), "App", 0L, 100L, sizeBytes = 500L, screenCount = 2),
                    DocEntry(MtId("b"), "App copy", 0L, 200L, sizeBytes = 500L, screenCount = 2),
                    DocEntry(MtId("c"), "Other", 0L, 300L, sizeBytes = 900L, screenCount = 1),
                ),
            )
        assertEquals(1, DocDuplicates.likelyCopies(ws).size)
        assertEquals(500L, DocDuplicates.reclaimableBytes(ws))
    }

    @Test
    fun manifestRoundTrip() {
        val entries =
            listOf(
                DocEntry(
                    MtId("a"),
                    "My, App",
                    100L,
                    200L,
                    sizeBytes = 42L,
                    screenCount = 3,
                    favorite = true,
                    tags = setOf("client", "mobile"),
                ),
                DocEntry(MtId("b"), "Plain", 0L, 0L),
            )
        val decoded = DocManifest.decode(DocManifest.encode(entries))
        assertEquals(2, decoded.size)
        assertEquals("My, App", decoded.first().name)
        assertEquals(setOf("client", "mobile"), decoded.first().tags)
        assertTrue(decoded.first().favorite)
        assertTrue(DocManifest.decode("nonsense").isEmpty())
    }

    @Test
    fun searchHighlightSegments() {
        val segments = DocSearchHighlight.segments("Login Screen", "log")
        assertEquals(listOf("Log" to true, "in Screen" to false), segments)
        assertEquals(
            listOf("Login" to false),
            DocSearchHighlight.segments("Login", "zzz"),
        )
    }
}
