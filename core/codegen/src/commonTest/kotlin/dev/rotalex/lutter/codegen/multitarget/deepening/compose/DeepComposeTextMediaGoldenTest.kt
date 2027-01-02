
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Golden tests for deepening Compose textmedia emitters.
 *
 * Golden and validation tests for the Text emitter.
 */
class TextDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = TextDeepEmitter.emit(TextDeepEmitter.sampleProps())
        assertEquals(
            """
Text(text = "Hello world")
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf("androidx.compose.material3.Text"),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = TextDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"Text\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = TextDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = TextDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = TextDeepEmitter.sampleProps()
        assertEquals(TextDeepEmitter.emit(sample).code, TextDeepEmitter.emit(sample).code)
        assertEquals("", TextDeepEmitter.semanticsSpec(sample).role)
        assertTrue(TextDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the Icon emitter. */
class IconDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = IconDeepEmitter.emit(IconDeepEmitter.sampleProps())
        assertEquals(
            """
Icon(
    contentDescription = "Add item",
    modifier = Modifier
        .size(24.dp)
        .semantics() {
            role = Role.Image
        },
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.Image",
                "androidx.compose.foundation.layout.size",
                "androidx.compose.material3.Icon",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
                "androidx.compose.ui.semantics.contentDescription",
                "androidx.compose.ui.semantics.semantics",
                "androidx.compose.ui.unit.dp",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = IconDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"Icon\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = IconDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = IconDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = IconDeepEmitter.sampleProps()
        assertEquals(IconDeepEmitter.emit(sample).code, IconDeepEmitter.emit(sample).code)
        assertEquals("image", IconDeepEmitter.semanticsSpec(sample).role)
        assertTrue(IconDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the Image emitter. */
class ImageDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = ImageDeepEmitter.emit(ImageDeepEmitter.sampleProps())
        assertEquals(
            """
Image(
    contentDescription = "App logo",
    modifier = Modifier
        .semantics() {
            role = Role.Image
        },
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.Image",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
                "androidx.compose.ui.semantics.contentDescription",
                "androidx.compose.ui.semantics.semantics",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = ImageDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"Image\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ImageDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = ImageDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = ImageDeepEmitter.sampleProps()
        assertEquals(ImageDeepEmitter.emit(sample).code, ImageDeepEmitter.emit(sample).code)
        assertEquals("image", ImageDeepEmitter.semanticsSpec(sample).role)
        assertTrue(ImageDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the AsyncImage emitter. */
class AsyncImageDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = AsyncImageDeepEmitter.emit(AsyncImageDeepEmitter.sampleProps())
        assertEquals(
            """
AsyncImage(
    model = "https://example.com/photo.jpg",
    contentDescription = "Profile photo",
    modifier = Modifier
        .semantics() {
            role = Role.Image
        },
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.Image",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
                "androidx.compose.ui.semantics.contentDescription",
                "androidx.compose.ui.semantics.semantics",
                "coil.compose.AsyncImage",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = AsyncImageDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"AsyncImage\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = AsyncImageDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = AsyncImageDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = AsyncImageDeepEmitter.sampleProps()
        assertEquals(AsyncImageDeepEmitter.emit(sample).code, AsyncImageDeepEmitter.emit(sample).code)
        assertEquals("image", AsyncImageDeepEmitter.semanticsSpec(sample).role)
        assertTrue(AsyncImageDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the Avatar emitter. */
class AvatarDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = AvatarDeepEmitter.emit(AvatarDeepEmitter.sampleProps())
        assertEquals(
            """
Box(
    modifier = Modifier
        .size(40.dp)
        .background(MaterialTheme.colorScheme.primaryContainer)
        .clip(CircleShape)
        .semantics(mergeDescendants = true) {
            role = Role.Image
            contentDescription = "Jessica profile"
        },
) {
    Text("JR", color = MaterialTheme.colorScheme.onPrimaryContainer)
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.Image",
                "androidx.compose.foundation.background",
                "androidx.compose.foundation.layout.Box",
                "androidx.compose.foundation.layout.size",
                "androidx.compose.foundation.shape.CircleShape",
                "androidx.compose.material3.MaterialTheme",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.draw.clip",
                "androidx.compose.ui.semantics.Role",
                "androidx.compose.ui.semantics.contentDescription",
                "androidx.compose.ui.semantics.semantics",
                "androidx.compose.ui.unit.dp",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = AvatarDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"Avatar\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = AvatarDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = AvatarDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = AvatarDeepEmitter.sampleProps()
        assertEquals(AvatarDeepEmitter.emit(sample).code, AvatarDeepEmitter.emit(sample).code)
        assertEquals("image", AvatarDeepEmitter.semanticsSpec(sample).role)
        assertTrue(AvatarDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the Badge emitter. */
class BadgeDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = BadgeDeepEmitter.emit(BadgeDeepEmitter.sampleProps())
        assertEquals(
            """
Badge(
    modifier = Modifier
        .semantics() {
            stateDescription = "3 unread"
        },
) {
    Text("3")
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.material3.Badge",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.semantics",
                "androidx.compose.ui.semantics.stateDescription",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = BadgeDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"Badge\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = BadgeDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = BadgeDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = BadgeDeepEmitter.sampleProps()
        assertEquals(BadgeDeepEmitter.emit(sample).code, BadgeDeepEmitter.emit(sample).code)
        assertEquals("", BadgeDeepEmitter.semanticsSpec(sample).role)
        assertTrue(BadgeDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the BadgedBox emitter. */
class BadgedBoxDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = BadgedBoxDeepEmitter.emit(BadgedBoxDeepEmitter.sampleProps())
        assertEquals(
            """
BadgedBox(
    badge = { Badge { Text("2") } },
    modifier = Modifier.semantics(mergeDescendants = true) { },
) {
    Icon(Icons.Filled.Mail, contentDescription = null)
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.material.icons.Icons",
                "androidx.compose.material3.Badge",
                "androidx.compose.material3.BadgedBox",
                "androidx.compose.material3.Icon",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.contentDescription",
                "androidx.compose.ui.semantics.semantics",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = BadgedBoxDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"BadgedBox\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = BadgedBoxDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = BadgedBoxDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = BadgedBoxDeepEmitter.sampleProps()
        assertEquals(BadgedBoxDeepEmitter.emit(sample).code, BadgedBoxDeepEmitter.emit(sample).code)
        assertEquals("", BadgedBoxDeepEmitter.semanticsSpec(sample).role)
        assertTrue(BadgedBoxDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the HorizontalDivider emitter. */
class HorizontalDividerDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = HorizontalDividerDeepEmitter.emit(HorizontalDividerDeepEmitter.sampleProps())
        assertEquals(
            """
HorizontalDivider(modifier = Modifier.fillMaxWidth())
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.material3.HorizontalDivider",
                "androidx.compose.ui.Modifier",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = HorizontalDividerDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"HorizontalDivider\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = HorizontalDividerDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = HorizontalDividerDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = HorizontalDividerDeepEmitter.sampleProps()
        assertEquals(HorizontalDividerDeepEmitter.emit(sample).code, HorizontalDividerDeepEmitter.emit(sample).code)
        assertEquals("", HorizontalDividerDeepEmitter.semanticsSpec(sample).role)
        assertTrue(HorizontalDividerDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the VerticalDivider emitter. */
class VerticalDividerDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = VerticalDividerDeepEmitter.emit(VerticalDividerDeepEmitter.sampleProps())
        assertEquals(
            """
VerticalDivider(modifier = Modifier.fillMaxHeight())
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxHeight",
                "androidx.compose.material3.VerticalDivider",
                "androidx.compose.ui.Modifier",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = VerticalDividerDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"VerticalDivider\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = VerticalDividerDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = VerticalDividerDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = VerticalDividerDeepEmitter.sampleProps()
        assertEquals(VerticalDividerDeepEmitter.emit(sample).code, VerticalDividerDeepEmitter.emit(sample).code)
        assertEquals("", VerticalDividerDeepEmitter.semanticsSpec(sample).role)
        assertTrue(VerticalDividerDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the Spacer emitter. */
class SpacerDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = SpacerDeepEmitter.emit(SpacerDeepEmitter.sampleProps())
        assertEquals(
            """
Spacer(modifier = Modifier.height(16.dp))
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.Spacer",
                "androidx.compose.foundation.layout.height",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.unit.dp",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = SpacerDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"Spacer\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = SpacerDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = SpacerDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = SpacerDeepEmitter.sampleProps()
        assertEquals(SpacerDeepEmitter.emit(sample).code, SpacerDeepEmitter.emit(sample).code)
        assertEquals("", SpacerDeepEmitter.semanticsSpec(sample).role)
        assertTrue(SpacerDeepEmitter.propNames.isNotEmpty())
    }
}
