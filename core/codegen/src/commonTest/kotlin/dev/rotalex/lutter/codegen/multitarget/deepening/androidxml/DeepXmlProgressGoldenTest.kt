/**
 * Golden tests for deepening Android XML progress emitters.
 */
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden and validation tests for the ProgressBar emitter. */
class ProgressBarDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = ProgressBarDeepEmitter.emit(ProgressBarDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.ProgressBar
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:indeterminate="false"
    android:progress="65" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = ProgressBarDeepEmitter.emitStyle(ProgressBarDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.ProgressBar\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ProgressBarDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = ProgressBarDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = ProgressBarDeepEmitter.sampleProps()
        val bound = ProgressBarDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, ProgressBarDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@={viewModel.progress}"))
        assertTrue(ProgressBarDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the LinearProgressIndicator emitter. */
class LinearProgressIndicatorDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = LinearProgressIndicatorDeepEmitter.emit(LinearProgressIndicatorDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.progressindicator.LinearProgressIndicator
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:progress="65" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = LinearProgressIndicatorDeepEmitter.emitStyle(LinearProgressIndicatorDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.LinearProgressIndicator\""))
        assertTrue(style.code.contains("parent=\"Widget.Material3.LinearProgressIndicator\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = LinearProgressIndicatorDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = LinearProgressIndicatorDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = LinearProgressIndicatorDeepEmitter.sampleProps()
        val bound = LinearProgressIndicatorDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, LinearProgressIndicatorDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@={viewModel.progress}"))
        assertTrue(LinearProgressIndicatorDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the CircularProgressIndicator emitter. */
class CircularProgressIndicatorDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = CircularProgressIndicatorDeepEmitter.emit(CircularProgressIndicatorDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.progressindicator.CircularProgressIndicator
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:indeterminate="false"
    android:progress="30" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = CircularProgressIndicatorDeepEmitter.emitStyle(CircularProgressIndicatorDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.CircularProgressIndicator\""))
        assertTrue(style.code.contains("parent=\"Widget.Material3.CircularProgressIndicator\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = CircularProgressIndicatorDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = CircularProgressIndicatorDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = CircularProgressIndicatorDeepEmitter.sampleProps()
        val bound = CircularProgressIndicatorDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, CircularProgressIndicatorDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@={viewModel.progress}"))
        assertTrue(CircularProgressIndicatorDeepEmitter.attrMap(sample).isNotEmpty())
    }
}
