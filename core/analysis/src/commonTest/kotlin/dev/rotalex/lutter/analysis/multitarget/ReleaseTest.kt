package dev.rotalex.lutter.analysis.multitarget

import dev.rotalex.lutter.model.multitarget.MtTarget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Tests for semver, API freeze and diff, changelog and release gates.
 */
class ReleaseTest {
    @Test
    fun semVerParsingAndOrdering() {
        assertEquals(SemVer(1, 2, 3), SemVer.parse("v1.2.3"))
        assertEquals(SemVer(1, 2, 0), SemVer.parse("1.2"))
        assertNull(SemVer.parse("1.2.x"))
        assertNull(SemVer.parse(""))
        assertTrue(SemVer.parseOrThrow("1.0.0-alpha") < SemVer.parseOrThrow("1.0.0-alpha.1"))
        assertTrue(SemVer.parseOrThrow("1.0.0-alpha.1") < SemVer.parseOrThrow("1.0.0-alpha.beta"))
        assertTrue(SemVer.parseOrThrow("1.0.0-beta") < SemVer.parseOrThrow("1.0.0"))
        assertTrue(SemVer.parseOrThrow("2.1.1") > SemVer.parseOrThrow("2.1.0"))
        assertEquals("1.2.3-rc.1+build5", SemVer(1, 2, 3, listOf("rc", "1"), "build5").toString())
        assertEquals(SemVer(2, 0, 0), SemVer(1, 9, 9).bumpMajor())
        assertTrue(SemVer(1, 2, 0).isCompatibleWith(SemVer(1, 5, 0)))
        assertFalse(SemVer(1, 2, 0).isCompatibleWith(SemVer(2, 0, 0)))
        assertFalse(SemVer(0, 2, 0).isCompatibleWith(SemVer(0, 3, 0)))
    }

    @Test
    fun versionRanges() {
        val caret = parseVersionRange("^1.2.3")!!
        assertTrue(caret.contains(SemVer(1, 9, 0)))
        assertFalse(caret.contains(SemVer(2, 0, 0)))
        assertFalse(caret.contains(SemVer(1, 2, 2)))
        val caretZero = parseVersionRange("^0.2.3")!!
        assertTrue(caretZero.contains(SemVer(0, 2, 9)))
        assertFalse(caretZero.contains(SemVer(0, 3, 0)))
        val tilde = parseVersionRange("~1.2.3")!!
        assertTrue(tilde.contains(SemVer(1, 2, 9)))
        assertFalse(tilde.contains(SemVer(1, 3, 0)))
        val compound = parseVersionRange(">=1.0.0 <2.0.0")!!
        assertTrue(compound.contains(SemVer(1, 5, 0)))
        assertFalse(compound.contains(SemVer(2, 0, 0)))
        val either = parseVersionRange("^1.0.0 || ^3.0.0")!!
        assertTrue(either.contains(SemVer(3, 1, 0)))
        assertFalse(either.contains(SemVer(2, 0, 0)))
        val wildcard = parseVersionRange("1.2.x")!!
        assertTrue(wildcard.contains(SemVer(1, 2, 7)))
        assertFalse(wildcard.contains(SemVer(1, 3, 0)))
        val hyphen = parseVersionRange("1.0.0 - 1.5.0")!!
        assertTrue(hyphen.contains(SemVer(1, 5, 0)))
        assertEquals(
            SemVer(1, 4, 0),
            maxSatisfying(listOf(SemVer(1, 0, 0), SemVer(1, 4, 0), SemVer(2, 0, 0)), caret),
        )
    }

    @Test
    fun channels() {
        assertEquals(ReleaseChannel.STABLE, channelOf(SemVer(1, 0, 0)))
        assertEquals(ReleaseChannel.BETA, channelOf(SemVer.parseOrThrow("1.0.0-beta.1")))
        assertEquals(ReleaseChannel.ALPHA, channelOf(SemVer.parseOrThrow("1.0.0-alpha")))
        assertFalse(channelAccepts(ReleaseChannel.STABLE, SemVer.parseOrThrow("1.0.0-beta")))
        assertTrue(channelAccepts(ReleaseChannel.BETA, SemVer.parseOrThrow("1.0.0-beta")))
        assertTrue(channelAccepts(ReleaseChannel.NIGHTLY, SemVer(1, 0, 0)))
    }

    private fun surface(
        version: String,
        declarations: List<ApiDeclaration>,
    ): ApiSurface = ApiSurface("core", SemVer.parseOrThrow(version), declarations)

    private fun function(
        name: String,
        parameters: List<ApiParameter> = emptyList(),
        returnType: String = "Unit",
    ): ApiDeclaration =
        ApiDeclaration(
            qualifiedName = name,
            kind = ApiDeclKind.FUNCTION,
            parameters = parameters,
            returnType = returnType,
        )

    @Test
    fun apiFreezeHashIsStableAndSensitive() {
        val declarations =
            listOf(
                function("dev.example.render", listOf(ApiParameter("document", "MtDocument"))),
                ApiDeclaration("dev.example.Widget", ApiDeclKind.CLASS),
            )
        val first = surface("1.0.0", declarations)
        val reordered = surface("1.0.0", declarations.reversed())
        assertEquals(first.freezeHash(), reordered.freezeHash())
        val changed = surface("1.0.0", declarations + function("dev.example.extra"))
        assertFalse(first.freezeHash() == changed.freezeHash())
        assertTrue(checkFreeze(first, reordered).isFrozen())
    }

    @Test
    fun apiDiffClassifiesBreakingAndCompatible() {
        val old =
            surface(
                "1.0.0",
                listOf(
                    function("dev.example.render", listOf(ApiParameter("document", "MtDocument"))),
                    function("dev.example.legacy"),
                    ApiDeclaration("dev.example.Widget", ApiDeclKind.CLASS),
                ),
            )
        val new =
            surface(
                "1.1.0",
                listOf(
                    function(
                        "dev.example.render",
                        listOf(
                            ApiParameter("document", "MtDocument"),
                            ApiParameter("options", "Options", hasDefault = true),
                        ),
                    ),
                    ApiDeclaration("dev.example.Widget", ApiDeclKind.CLASS, isFinal = true),
                    function("dev.example.fresh"),
                ),
            )
        val diff = ApiDiffer.diff(old, new)
        val byKind = diff.changes.groupBy { it.kind }
        assertTrue(byKind.containsKey(ApiChangeKind.REMOVED))
        assertTrue(byKind.containsKey(ApiChangeKind.ADDED))
        assertTrue(byKind.containsKey(ApiChangeKind.PARAMETER_ADDED_OPTIONAL))
        assertTrue(byKind.containsKey(ApiChangeKind.BECAME_FINAL))
        assertTrue(diff.hasBreaking())
        assertEquals(BumpKind.MAJOR, diff.requiredBump())
        assertFalse(diff.versionSatisfiesBump())
        assertTrue(diff.toMarkdown().contains("Breaking"))
    }

    @Test
    fun apiDiffCompatibleOnlyNeedsMinor() {
        val old = surface("1.0.0", listOf(function("dev.example.render")))
        val new =
            surface(
                "1.1.0",
                listOf(function("dev.example.render"), function("dev.example.extra")),
            )
        val diff = ApiDiffer.diff(old, new)
        assertFalse(diff.hasBreaking())
        assertEquals(BumpKind.MINOR, diff.requiredBump())
        assertTrue(diff.versionSatisfiesBump())
        val identical = ApiDiffer.diff(old, surface("1.0.1", listOf(function("dev.example.render"))))
        assertEquals(BumpKind.NONE, identical.requiredBump())
    }

    @Test
    fun apiDiffParameterRenameAndTypeChange() {
        val old =
            surface(
                "1.0.0",
                listOf(function("dev.example.draw", listOf(ApiParameter("width", "Int")))),
            )
        val renamed =
            surface(
                "2.0.0",
                listOf(function("dev.example.draw", listOf(ApiParameter("w", "Int")))),
            )
        assertTrue(
            ApiDiffer.diff(old, renamed).changes.any { it.kind == ApiChangeKind.PARAMETER_RENAMED && it.breaking },
        )
        val widened =
            surface(
                "1.1.0",
                listOf(function("dev.example.draw", listOf(ApiParameter("width", "Number")))),
            )
        val widenedDiff = ApiDiffer.diff(old, widened)
        assertTrue(widenedDiff.changes.any { it.kind == ApiChangeKind.PARAMETER_TYPE_CHANGED && !it.breaking })
    }

    @Test
    fun conventionalCommitsAndNextVersion() {
        val feature = parseConventionalCommit("feat(editor): add tabs")
        assertEquals(CommitType.FEAT, feature.type)
        assertEquals("editor", feature.scope)
        assertEquals(BumpKind.MINOR, feature.impliedBump())
        val breaking = parseConventionalCommit("fix!: drop old route\n\nBREAKING CHANGE: routes moved")
        assertTrue(breaking.breaking)
        assertEquals("routes moved", breaking.breakingNote)
        assertEquals(BumpKind.MAJOR, breaking.impliedBump())
        val commits = listOf(feature, parseConventionalCommit("fix: crash on empty"))
        assertEquals(SemVer(1, 3, 0), nextVersion(SemVer(1, 2, 3), commits))
        assertEquals(SemVer(0, 3, 0), nextVersion(SemVer(0, 2, 0), listOf(breaking)))
        assertEquals(CommitType.UNKNOWN, parseConventionalCommit("random message").type)
    }

    @Test
    fun changelogGenerationAndPrepend() {
        val commits =
            listOf(
                parseConventionalCommit("feat: add tabs", "abcdef123"),
                parseConventionalCommit("fix(editor): crash", "123456789"),
                parseConventionalCommit("chore: tidy"),
                parseConventionalCommit("feat!: new engine"),
            )
        val changelog = generateChangelog(SemVer(2, 0, 0), "2026-12-29", commits)
        val markdown = changelog.toMarkdown()
        assertTrue(markdown.contains("## [2.0.0] - 2026-12-29"))
        assertTrue(markdown.contains("### Added"))
        assertTrue(markdown.contains("add tabs (abcdef1)"))
        assertTrue(markdown.contains("### Breaking changes"))
        assertFalse(markdown.contains("tidy"))
        val full = prependChangelog("# Changelog\n\n## [Unreleased]\n\n## [1.0.0]\n\n- old\n", changelog)
        assertTrue(full.indexOf("[2.0.0]") < full.indexOf("[1.0.0]"))
        val parsed = parseChangelog(full)
        assertNotNull(parsed.section("2.0.0"))
        assertNotNull(parsed.section("1.0.0"))
    }

    @Test
    fun migrationGuideFromDiff() {
        val old = surface("1.0.0", listOf(function("dev.example.legacy")))
        val new = surface("2.0.0", emptyList())
        val guide = generateMigrationGuide(SemVer(1, 0, 0), SemVer(2, 0, 0), ApiDiffer.diff(old, new))
        assertTrue(guide.contains("dev.example.legacy"))
        assertTrue(guide.contains("breaking"))
        val calm = generateMigrationGuide(SemVer(1, 0, 0), SemVer(1, 1, 0), ApiDiffer.diff(old, old))
        assertTrue(calm.contains("No breaking changes"))
    }

    @Test
    fun deprecationLifecycle() {
        val deprecation =
            Deprecation(
                qualifiedName = "dev.example.legacy",
                deprecatedIn = SemVer(1, 2, 0),
                removalIn = SemVer(2, 0, 0),
                replacedBy = "dev.example.fresh",
            )
        assertEquals(DeprecationStage.ANNOUNCED, deprecation.stageAt(SemVer(1, 1, 0)))
        assertEquals(DeprecationStage.REMOVAL_SCHEDULED, deprecation.stageAt(SemVer(1, 5, 0)))
        assertEquals(DeprecationStage.REMOVED, deprecation.stageAt(SemVer(2, 0, 0)))
        assertTrue(deprecation.warningAt(SemVer(1, 5, 0))!!.contains("dev.example.fresh"))
        assertTrue(deprecation.hasGracePeriod())
        val rushed = deprecation.copy(removalIn = SemVer(1, 2, 1))
        assertFalse(rushed.hasGracePeriod())
    }

    @Test
    fun releaseGates() {
        val old = surface("1.0.0", listOf(function("dev.example.render")))
        val new = surface("1.1.0", listOf(function("dev.example.render"), function("dev.example.extra")))
        val changelog =
            generateChangelog(
                SemVer(1, 1, 0),
                "2026-12-29",
                listOf(parseConventionalCommit("feat: extra")),
            )
        val artifact = artifactFromContent("core.jar", "bytes", MtTarget.COMPOSE_MP)
        assertTrue(artifact.hasValidChecksum())
        val inputs =
            ReleaseInputs(
                version = SemVer(1, 1, 0),
                previousVersion = SemVer(1, 0, 0),
                testsGreen = true,
                apiDiff = ApiDiffer.diff(old, new),
                changelog = changelog,
                artifacts = listOf(artifact),
                signature = "sig",
                matrixUpdated = true,
            )
        val plan = buildReleasePlan(inputs)
        assertTrue(plan.isPublishable(), plan.failingGates().joinToString { it.gate.name })
        assertTrue(plan.checklistMarkdown().contains("Release 1.1.0"))
        val broken = buildReleasePlan(inputs.copy(testsGreen = false, signature = ""))
        assertFalse(broken.isPublishable())
        assertEquals(2, broken.failingGates().size)
    }

    @Test
    fun provenanceSigning() {
        val artifacts = listOf(artifactFromContent("a.jar", "aaa"), artifactFromContent("b.jar", "bbb"))
        val provenance = signProvenance(SemVer(1, 0, 0), artifacts, "ci-1", "release-key")
        assertTrue(verifyProvenance(provenance, "release-key"))
        assertFalse(verifyProvenance(provenance, "wrong-key"))
        val tampered = provenance.copy(artifactHashes = provenance.artifactHashes + ("a.jar" to "0".repeat(64)))
        assertFalse(verifyProvenance(tampered, "release-key"))
    }

    @Test
    fun upgradePathPrefersFewerBreakingChanges() {
        val steps =
            listOf(
                UpgradeStep(SemVer(1, 0, 0), SemVer(3, 0, 0), breakingChanges = 20),
                UpgradeStep(SemVer(1, 0, 0), SemVer(2, 0, 0), breakingChanges = 2),
                UpgradeStep(SemVer(2, 0, 0), SemVer(3, 0, 0), breakingChanges = 3),
            )
        val path = findUpgradePath(SemVer(1, 0, 0), SemVer(3, 0, 0), steps)
        assertEquals(2, path.size)
        assertEquals(SemVer(2, 0, 0), path.first().to)
        assertTrue(findUpgradePath(SemVer(3, 0, 0), SemVer(1, 0, 0), steps).isEmpty())
    }

    @Test
    fun compatibilityMatrixAndSupportPolicy() {
        val matrix =
            CompatibilityMatrix(
                listOf(
                    CompatibilityCell(MtTarget.COMPOSE_MP, SemVer(1, 0, 0), true),
                    CompatibilityCell(MtTarget.FLUTTER, SemVer(1, 0, 0), false),
                    CompatibilityCell(MtTarget.FLUTTER, SemVer(1, 1, 0), true),
                ),
            )
        assertTrue(matrix.isSupported(MtTarget.COMPOSE_MP, SemVer(1, 0, 0)))
        assertEquals(SemVer(1, 1, 0), matrix.sinceVersion(MtTarget.FLUTTER))
        assertTrue(matrix.toMarkdown().contains("COMPOSE_MP"))
        val policy = SupportPolicy(activeMinorLines = 2, maintenanceMinorLines = 2)
        assertEquals(SupportState.ACTIVE, policy.stateOf(SemVer(1, 4, 0), SemVer(1, 5, 0)))
        assertEquals(SupportState.MAINTENANCE, policy.stateOf(SemVer(1, 2, 0), SemVer(1, 5, 0)))
        assertEquals(SupportState.END_OF_LIFE, policy.stateOf(SemVer(1, 0, 0), SemVer(1, 5, 0)))
    }

    @Test
    fun usageScannerAndImpact() {
        val oldSurface =
            surface(
                "1.0.0",
                listOf(function("dev.example.render"), function("dev.example.legacy")),
            )
        val source =
            """
            import dev.example.render
            import dev.example.legacy
            fun main() {
                render()
                legacy()
                val text = "legacy() in a string"
            }
            """.trimIndent()
        val sites = ApiUsageScanner.scan("Main.kt", source, oldSurface)
        assertEquals(2, sites.size)
        val newSurface = surface("2.0.0", listOf(function("dev.example.render")))
        val impact = usageImpact(sites, ApiDiffer.diff(oldSurface, newSurface))
        assertTrue(impact.isBreaking())
        assertEquals(1, impact.affectedSites.size)
        assertEquals("dev.example.legacy", impact.affectedSites.first().qualifiedName)
    }

    @Test
    fun versionCatalogRoundTrip() {
        val entries =
            listOf(
                CatalogEntry("lutter-core", SemVer(1, 2, 0), ReleaseChannel.STABLE),
                CatalogEntry("lutter-editor", SemVer.parseOrThrow("1.3.0-beta.1"), ReleaseChannel.BETA),
            )
        val parsed = parseVersionCatalog(renderVersionCatalog(entries))
        assertEquals(2, parsed.size)
        assertEquals(SemVer(1, 2, 0), parsed.first { it.name == "lutter-core" }.version)
        assertEquals(ReleaseChannel.BETA, parsed.first { it.name == "lutter-editor" }.channel)
    }

    @Test
    fun usageChecksAgainstSurface() {
        val old = surface("1.0.0", listOf(function("dev.example.a"), function("dev.example.b")))
        val new =
            surface(
                "1.1.0",
                listOf(
                    function("dev.example.a"),
                    ApiDeclaration(
                        "dev.example.b",
                        ApiDeclKind.FUNCTION,
                        stability = ApiStability.DEPRECATED,
                        replacedBy = "dev.example.a",
                    ),
                ),
            )
        val checks =
            checkUsages(listOf("dev.example.a", "dev.example.b", "dev.example.ghost"), new, ApiDiffer.diff(old, new))
        assertFalse(checks.first { it.qualifiedName == "dev.example.a" }.breaking)
        assertTrue(checks.first { it.qualifiedName == "dev.example.b" }.deprecated)
        assertTrue(checks.first { it.qualifiedName == "dev.example.ghost" }.breaking)
    }
}
