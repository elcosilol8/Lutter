package dev.rotalex.lutter.codegen.multitarget.registry

import dev.rotalex.lutter.model.multitarget.MtTarget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Registry and catalog behaviour.
 */
class BackendRegistryTest {
    @Test
    fun catalogCoversEveryTargetOnce() {
        assertEquals(MtTarget.entries.size, MtBackendCatalog.descriptors.size)
        assertEquals(MtTarget.entries.toSet(), MtBackendCatalog.targets.toSet())
        assertEquals(
            MtBackendCatalog.descriptors.size,
            MtBackendCatalog.slugs.distinct().size,
        )
        for (descriptor in MtBackendCatalog.descriptors) {
            assertEquals(descriptor.target.slug, descriptor.slug)
            assertTrue(descriptor.defaultOutputDirectory.isNotBlank())
            assertTrue(descriptor.knownExtensions.isNotEmpty())
            assertTrue(descriptor.summary.isNotBlank())
        }
    }

    @Test
    fun catalogLookups() {
        assertEquals(
            MtTarget.FLUTTER,
            MtBackendCatalog.descriptor(MtTarget.FLUTTER).target,
        )
        assertEquals(
            MtTarget.REACT_NATIVE,
            MtBackendCatalog.descriptorForSlug("react-native")?.target,
        )
        assertNull(MtBackendCatalog.descriptorForSlug("cobol"))
        assertTrue(MtBackendCatalog.nativeMobile().isNotEmpty())
        assertTrue(MtBackendCatalog.web().isNotEmpty())
        assertTrue(
            MtBackendCatalog.emitting("dart").any { it.target == MtTarget.FLUTTER },
        )
        assertTrue(
            MtBackendCatalog.descriptor(MtTarget.SWIFTUI).emitsExtension(".swift"),
        )
        assertFalse(
            MtBackendCatalog.descriptor(MtTarget.SWIFTUI).emitsExtension("dart"),
        )
    }

    @Test
    fun parseSelectionAll() {
        val selection = MtBackendCatalog.parseSelection("all")
        assertTrue(selection.isValid)
        assertTrue(selection.isAll)
        assertEquals(MtTarget.entries, selection.targets)
    }

    @Test
    fun parseSelectionCanonicalOrderAndDedup() {
        val selection = MtBackendCatalog.parseSelection("swiftui, flutter flutter;html-css")
        assertTrue(selection.isValid)
        assertEquals(
            listOf(MtTarget.FLUTTER, MtTarget.HTML_CSS, MtTarget.SWIFTUI),
            selection.targets,
        )
    }

    @Test
    fun parseSelectionReportsUnknown() {
        val selection = MtBackendCatalog.parseSelection("flutter, cobol, fortran")
        assertFalse(selection.isValid)
        assertEquals(listOf(MtTarget.FLUTTER), selection.targets)
        assertEquals(listOf("cobol", "fortran"), selection.unknown)
        assertEquals(2, selection.diagnostics().size)
        assertTrue(selection.diagnostics().all { it.isError })
    }

    @Test
    fun parseSelectionEmpty() {
        val selection = MtBackendCatalog.parseSelection("  ")
        assertFalse(selection.isValid)
        assertTrue(selection.targets.isEmpty())
        assertTrue(selection.unknown.isEmpty())
    }

    @Test
    fun defaultsRegistryIsComplete() {
        val registry = MtBackendRegistry.defaults()
        assertTrue(registry.isComplete)
        assertEquals(7, registry.size)
        assertEquals(MtTarget.entries, registry.targets)
        assertTrue(registry.missingTargets.isEmpty())
        for (target in MtTarget.entries) {
            val backend = registry.requireBackend(target)
            assertEquals(target, backend.target)
            assertTrue(target in registry)
        }
        assertNotNull(registry.backendForSlug("android-xml"))
        assertNull(registry.backendForSlug("nope"))
        val health = registry.healthDiagnostics(requireComplete = true)
        assertEquals(1, health.size)
        assertFalse(health.first().isError)
    }

    @Test
    fun duplicateRegistrationThrowsUnlessReplace() {
        val first = RegistryFixtures.FakeBackend(MtTarget.FLUTTER, emptyList())
        val second = RegistryFixtures.FakeBackend(MtTarget.FLUTTER, emptyList())
        val registry = MtBackendRegistry.of(first)
        assertFailsWith<MtRegistryException> { registry.register(second) }
        val replaced = registry.register(second, replace = true)
        assertTrue(replaced.backend(MtTarget.FLUTTER) === second)
        assertTrue(registry.backend(MtTarget.FLUTTER) === first)
    }

    @Test
    fun registerAndWithoutAreImmutable() {
        val empty = MtBackendRegistry.empty()
        assertTrue(empty.isEmpty)
        val one =
            empty.register(
                RegistryFixtures.FakeBackend(MtTarget.HTML_CSS, emptyList()),
            )
        assertTrue(empty.isEmpty)
        assertEquals(listOf(MtTarget.HTML_CSS), one.targets)
        val backToEmpty = one.without(MtTarget.HTML_CSS)
        assertTrue(backToEmpty.isEmpty)
        assertEquals(1, one.size)
        assertTrue(one.without(MtTarget.FLUTTER) === one)
    }

    @Test
    fun subsetAndMissing() {
        val registry =
            MtBackendRegistry
                .defaults()
                .subset(listOf(MtTarget.FLUTTER, MtTarget.SWIFTUI))
        assertEquals(listOf(MtTarget.FLUTTER, MtTarget.SWIFTUI), registry.targets)
        assertEquals(
            listOf(MtTarget.REACT_WEB),
            registry.missingFrom(listOf(MtTarget.FLUTTER, MtTarget.REACT_WEB)),
        )
        assertFailsWith<MtRegistryException> {
            registry.requireBackend(MtTarget.REACT_WEB)
        }
        val health = registry.healthDiagnostics(requireComplete = true)
        assertEquals(5, health.size)
        assertTrue(health.all { it.isError })
        val softHealth = registry.healthDiagnostics()
        assertTrue(softHealth.none { it.isError })
    }

    @Test
    fun entriesPairDescriptorsWithBackends() {
        val registry = RegistryFixtures.fakeRegistry()
        val entries = registry.entries()
        assertEquals(7, entries.size)
        for ((descriptor, backend) in entries) {
            assertEquals(descriptor.target, backend.target)
        }
        assertEquals(7, registry.descriptors().size)
        assertTrue(registry.summaryLine().contains("backends=7/7"))
    }

    @Test
    fun registryEqualityByBackendIdentity() {
        val backend = RegistryFixtures.FakeBackend(MtTarget.FLUTTER, emptyList())
        val first = MtBackendRegistry.of(backend)
        val second = MtBackendRegistry.of(backend)
        val third =
            MtBackendRegistry.of(
                RegistryFixtures.FakeBackend(MtTarget.FLUTTER, emptyList()),
            )
        assertEquals(first, second)
        assertEquals(first.hashCode(), second.hashCode())
        assertFalse(first == third)
    }
}
