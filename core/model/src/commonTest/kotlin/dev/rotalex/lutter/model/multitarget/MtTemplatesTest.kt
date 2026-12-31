package dev.rotalex.lutter.model.multitarget

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MtTemplatesTest {
    @Test
    fun everyTemplateBuildsAndValidates() {
        assertEquals(6, MtTemplates.names.size)
        for (name in MtTemplates.names) {
            val document = MtTemplates.create(name)
            assertNotNull(document, name)
            assertTrue(document.screens.isNotEmpty(), name)
            val result = MtValidator.validate(document)
            assertTrue(result.isValid, name + ": " + result.errors.joinToString { it.message })
            assertTrue(MtDocumentOps.duplicateNodeIds(document).isEmpty(), name)
        }
        assertNull(MtTemplates.create("banana"))
    }

    @Test
    fun templateShapes() {
        assertEquals(2, MtTemplates.listDetail().screens.size)
        assertEquals(3, MtTemplates.onboarding().screens.size)
        assertTrue(MtStateSchema.infer(MtTemplates.form()).isNotEmpty())
        assertTrue(
            MtQueries.selectInDocument(MtTemplates.dashboard(), "Card").size == 4,
        )
        val roundTrip =
            MtJsonCodec.documentFromJson(
                MtJsonCodec.documentToJson(MtTemplates.dashboard()),
            )
        assertEquals(MtTemplates.dashboard(), roundTrip)
    }
}
