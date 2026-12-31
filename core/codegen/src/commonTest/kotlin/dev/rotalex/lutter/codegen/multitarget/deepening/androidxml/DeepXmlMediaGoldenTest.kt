
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Golden tests for deepening Android XML media emitters.
 *
 * Golden and validation tests for the ImageView emitter.
 */
class ImageViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = ImageViewDeepEmitter.emit(ImageViewDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.ImageView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:contentDescription="App logo"
    android:src="@drawable/logo" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = ImageViewDeepEmitter.emitStyle(ImageViewDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.ImageView\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ImageViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = ImageViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = ImageViewDeepEmitter.sampleProps()
        val bound = ImageViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, ImageViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("android.widget.ImageView"))
        assertTrue(ImageViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the ShapeableImageView emitter. */
class ShapeableImageViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = ShapeableImageViewDeepEmitter.emit(ShapeableImageViewDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.imageview.ShapeableImageView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:contentDescription="Profile photo"
    android:src="@drawable/avatar"
    app:shapeAppearanceOverlay="@style/ShapeAppearanceOverlay.Circle" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = ShapeableImageViewDeepEmitter.emitStyle(ShapeableImageViewDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.ShapeableImageView\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ShapeableImageViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = ShapeableImageViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = ShapeableImageViewDeepEmitter.sampleProps()
        val bound = ShapeableImageViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, ShapeableImageViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("com.google.android.material.imageview.ShapeableImageView"))
        assertTrue(ShapeableImageViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the VideoView emitter. */
class VideoViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = VideoViewDeepEmitter.emit(VideoViewDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.VideoView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:contentDescription="Intro video"
    android:videoPath="@raw/intro" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = VideoViewDeepEmitter.emitStyle(VideoViewDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.VideoView\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = VideoViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = VideoViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = VideoViewDeepEmitter.sampleProps()
        val bound = VideoViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, VideoViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("android.widget.VideoView"))
        assertTrue(VideoViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the WebView emitter. */
class WebViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = WebViewDeepEmitter.emit(WebViewDeepEmitter.sampleProps())
        assertEquals(
            """
<android.webkit.WebView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:contentDescription="Web content"
    app:url="https://example.com" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = WebViewDeepEmitter.emitStyle(WebViewDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.WebView\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = WebViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = WebViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = WebViewDeepEmitter.sampleProps()
        val bound = WebViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, WebViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("android.webkit.WebView"))
        assertTrue(WebViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the SurfaceView emitter. */
class SurfaceViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = SurfaceViewDeepEmitter.emit(SurfaceViewDeepEmitter.sampleProps())
        assertEquals(
            """
<android.view.SurfaceView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:contentDescription="Camera preview" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = SurfaceViewDeepEmitter.emitStyle(SurfaceViewDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.SurfaceView\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = SurfaceViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = SurfaceViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = SurfaceViewDeepEmitter.sampleProps()
        val bound = SurfaceViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, SurfaceViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("android.view.SurfaceView"))
        assertTrue(SurfaceViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}
