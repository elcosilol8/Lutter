package dev.rotalex.lutter.codegen.multitarget.registry

import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtTarget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Export path safety, collisions and manifest behaviour.
 */
class ExportPlanTest {
    @Test
    fun safePathsPass() {
        for (path in listOf(
            "lib/main.dart",
            "src/commonMain/kotlin/App.kt",
            "index.html",
            ".gitignore",
            ".storybook/main.ts",
            "a/./b.txt",
            "a/" + "/b.txt",
        )) {
            val verdict = MtExportPaths.validate(path)
            assertTrue(verdict.isSafe, path + " -> " + verdict.problems)
            assertNotNull(verdict.normalized)
        }
        assertEquals("a/b.txt", MtExportPaths.validate("a/./b.txt").normalized)
        assertEquals("a/b.txt", MtExportPaths.validate("a/" + "/b.txt").normalized)
    }

    @Test
    fun unsafePathsAreRejected() {
        val unsafe =
            listOf(
                "",
                "   ",
                "/etc/passwd",
                "../escape.txt",
                "a/../../escape.txt",
                "C:/windows/evil.txt",
                "a\\b.txt",
                "a/b:c.txt",
                "a/b?.txt",
                "CON.txt",
                "aux",
                "name.",
                "name ",
                "a\u0001b.txt",
            )
        for (path in unsafe) {
            val verdict = MtExportPaths.validate(path)
            assertFalse(verdict.isSafe, "expected unsafe: '" + path + "'")
            assertNull(verdict.normalized)
            assertTrue(verdict.problems.isNotEmpty())
        }
    }

    @Test
    fun pathHelpers() {
        assertEquals("a/b/c.txt", MtExportPaths.join("a/", "/b", "c.txt"))
        assertEquals("a.txt", MtExportPaths.join("", "a.txt"))
        assertEquals("a/b", MtExportPaths.parentOf("a/b/c.txt"))
        assertEquals("", MtExportPaths.parentOf("c.txt"))
        assertEquals(
            listOf("a", "a/b"),
            MtExportPaths.ancestorsOf("a/b/c.txt"),
        )
        assertTrue(MtExportPaths.ancestorsOf("c.txt").isEmpty())
        assertEquals("a/b.txt", MtExportPaths.caseFolded("A/B.TXT"))
        assertTrue(MtExportPaths.isSafe("ok/path.txt"))
        assertFalse(MtExportPaths.isSafe("../no.txt"))
    }

    @Test
    fun planOverRealBackends() {
        val bundle =
            MtMultiTargetGenerator.generate(
                MtBackendRegistry.defaults(),
                RegistryFixtures.shopDocument(),
            )
        val plan = MtExportPlans.of(bundle)
        assertTrue(plan.isExecutable, plan.diagnostics().joinToString { it.message })
        assertTrue(plan.rejected.isEmpty())
        assertTrue(plan.entries.size > 7)
        assertNotNull(plan.manifestEntry)
        assertEquals(
            "generated/lutter-export-manifest.json",
            plan.manifestEntry?.destinationPath,
        )
        for (entry in plan.entries) {
            assertTrue(entry.destinationPath.startsWith("generated/"), entry.destinationPath)
            assertEquals(64, entry.contentHash.length)
            assertEquals(
                MtFingerprints.sha256Hex(entry.content),
                entry.contentHash,
            )
        }
        for (target in MtTarget.entries) {
            val entries = plan.entriesFor(target)
            assertTrue(entries.isNotEmpty(), target.slug)
            val directory = MtBackendCatalog.descriptor(target).defaultOutputDirectory
            assertTrue(
                entries.all { it.destinationPath.startsWith("generated/" + directory + "/") },
                target.slug,
            )
        }
        assertTrue(plan.directories.contains("generated"))
        assertTrue(plan.totalChars > 0)
        assertTrue(plan.summaryLine().contains("executable=true"))
        val manifest = plan.manifestEntry!!.content
        assertTrue(manifest.contains("\"document\": \"Shop\""))
        assertTrue(manifest.contains("\"sha256\""))
        assertTrue(manifest.contains("\"flutter\""))
    }

    @Test
    fun planWithoutPerTargetDirectoriesCollides() {
        val registry =
            MtBackendRegistry.of(
                RegistryFixtures.FakeBackend(
                    MtTarget.FLUTTER,
                    listOf(MtGeneratedFile("README.md", "flutter readme\n")),
                ),
                RegistryFixtures.FakeBackend(
                    MtTarget.SWIFTUI,
                    listOf(MtGeneratedFile("README.md", "swiftui readme\n")),
                ),
            )
        val bundle =
            MtMultiTargetGenerator.generate(
                registry,
                RegistryFixtures.shopDocument(),
                MtMultiTargetOptions(targets = listOf(MtTarget.FLUTTER, MtTarget.SWIFTUI)),
            )
        val flat =
            MtExportPlans.of(
                bundle,
                MtExportOptions(perTargetDirectory = false, includeManifest = false),
            )
        assertEquals(1, flat.collisions.size)
        val collision = flat.collisions.first()
        assertEquals("generated/README.md", collision.destinationPath)
        assertFalse(collision.identicalContent)
        assertFalse(collision.caseInsensitiveOnly)
        assertEquals(listOf(MtTarget.FLUTTER, MtTarget.SWIFTUI), collision.targets)
        assertFalse(flat.isExecutable)
        assertTrue(flat.diagnostics().any { it.isError })
        val separated = MtExportPlans.of(bundle)
        assertTrue(separated.collisions.isEmpty())
        assertTrue(separated.isExecutable)
    }

    @Test
    fun identicalContentCollisionIsInformational() {
        val registry =
            MtBackendRegistry.of(
                RegistryFixtures.FakeBackend(
                    MtTarget.FLUTTER,
                    listOf(MtGeneratedFile("LICENSE", "same\n")),
                ),
                RegistryFixtures.FakeBackend(
                    MtTarget.SWIFTUI,
                    listOf(MtGeneratedFile("LICENSE", "same\n")),
                ),
            )
        val bundle =
            MtMultiTargetGenerator.generate(
                registry,
                RegistryFixtures.shopDocument(),
                MtMultiTargetOptions(targets = listOf(MtTarget.FLUTTER, MtTarget.SWIFTUI)),
            )
        val plan =
            MtExportPlans.of(
                bundle,
                MtExportOptions(perTargetDirectory = false, includeManifest = false),
            )
        assertEquals(1, plan.collisions.size)
        assertTrue(plan.collisions.first().identicalContent)
        assertTrue(plan.isExecutable)
        assertTrue(plan.diagnostics().none { it.isError })
    }

    @Test
    fun caseInsensitiveCollisionIsDetected() {
        val registry =
            MtBackendRegistry.of(
                RegistryFixtures.FakeBackend(
                    MtTarget.FLUTTER,
                    listOf(MtGeneratedFile("App.txt", "one\n")),
                ),
                RegistryFixtures.FakeBackend(
                    MtTarget.SWIFTUI,
                    listOf(MtGeneratedFile("app.txt", "two\n")),
                ),
            )
        val bundle =
            MtMultiTargetGenerator.generate(
                registry,
                RegistryFixtures.shopDocument(),
                MtMultiTargetOptions(targets = listOf(MtTarget.FLUTTER, MtTarget.SWIFTUI)),
            )
        val plan =
            MtExportPlans.of(
                bundle,
                MtExportOptions(perTargetDirectory = false, includeManifest = false),
            )
        assertEquals(1, plan.collisions.size)
        assertTrue(plan.collisions.first().caseInsensitiveOnly)
        assertFalse(plan.isExecutable)
    }

    @Test
    fun unsafeGeneratedPathsAreRejectedNotWritten() {
        val registry =
            MtBackendRegistry.of(
                RegistryFixtures.FakeBackend(
                    MtTarget.FLUTTER,
                    listOf(
                        MtGeneratedFile("../escape.dart", "evil\n"),
                        MtGeneratedFile("/absolute.dart", "evil\n"),
                        MtGeneratedFile("lib/ok.dart", "ok\n"),
                    ),
                ),
            )
        val bundle =
            MtMultiTargetGenerator.generate(
                registry,
                RegistryFixtures.shopDocument(),
                MtMultiTargetOptions(targets = listOf(MtTarget.FLUTTER)),
            )
        val plan = MtExportPlans.of(bundle, MtExportOptions(includeManifest = false))
        assertEquals(1, plan.entries.size)
        assertEquals(2, plan.rejected.size)
        assertFalse(plan.isExecutable)
        assertEquals(2, plan.diagnostics().count { it.code == "registry.unsafe-path" })
    }

    @Test
    fun hostileRootIsRejected() {
        val bundle =
            MtMultiTargetGenerator.generate(
                RegistryFixtures.fakeRegistry(),
                RegistryFixtures.shopDocument(),
                MtMultiTargetOptions(targets = listOf(MtTarget.FLUTTER)),
            )
        val plan =
            MtExportPlans.of(
                bundle,
                MtExportOptions(rootDirectory = "../outside"),
            )
        assertTrue(plan.entries.isEmpty())
        assertTrue(plan.rejected.isNotEmpty())
        assertFalse(plan.isExecutable)
        assertNull(plan.manifestEntry)
    }

    @Test
    fun customTargetDirectoriesAndPolicy() {
        val bundle =
            MtMultiTargetGenerator.generate(
                RegistryFixtures.fakeRegistry(),
                RegistryFixtures.shopDocument(),
                MtMultiTargetOptions(targets = listOf(MtTarget.FLUTTER)),
            )
        val options =
            MtExportOptions(
                rootDirectory = "out",
                targetDirectories = mapOf(MtTarget.FLUTTER to "mobile/flutter-app"),
                overwritePolicy = MtOverwritePolicy.FAIL,
            )
        val plan = MtExportPlans.of(bundle, options)
        assertTrue(
            plan
                .entriesFor(MtTarget.FLUTTER)
                .all { it.destinationPath.startsWith("out/mobile/flutter-app/") },
        )
        assertTrue(plan.manifestEntry!!.content.contains("\"FAIL\""))
        assertTrue(plan.directories.contains("out/mobile"))
        val text = MtReportRendering.exportPlanText(plan)
        assertTrue(text.contains("Overwrite policy: FAIL"))
    }

    @Test
    fun manifestIsDeterministic() {
        val bundle =
            MtMultiTargetGenerator.generate(
                MtBackendRegistry.defaults(),
                RegistryFixtures.shopDocument(),
            )
        val first = MtExportPlans.of(bundle).manifestEntry!!.content
        val second = MtExportPlans.of(bundle).manifestEntry!!.content
        assertEquals(first, second)
    }

    @Test
    fun jsonQuoting() {
        assertEquals("\"plain\"", MtJsonText.quote("plain"))
        assertEquals("\"a\\\"b\"", MtJsonText.quote("a\"b"))
        assertEquals("\"a\\\\b\"", MtJsonText.quote("a\\b"))
        assertEquals("\"a\\nb\"", MtJsonText.quote("a\nb"))
        assertEquals("\"\\u0001\"", MtJsonText.quote("\u0001"))
    }
}
