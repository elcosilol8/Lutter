
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Golden tests for deepening Android XML text emitters.
 *
 * Golden and validation tests for the TextView emitter.
 */
class TextViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = TextViewDeepEmitter.emit(TextViewDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.TextView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="Hello world"
    android:textSize="16sp" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = TextViewDeepEmitter.emitStyle(TextViewDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.TextView\""))
        assertTrue(style.code.contains("parent=\"TextAppearance.Material3.BodyLarge\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = TextViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = TextViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = TextViewDeepEmitter.sampleProps()
        val bound = TextViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, TextViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@{viewModel.text}"))
        assertTrue(TextViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the MaterialTextView emitter. */
class MaterialTextViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = MaterialTextViewDeepEmitter.emit(MaterialTextViewDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.textview.MaterialTextView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="Material text"
    android:textAppearance="@style/TextAppearance.Material3.TitleMedium" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = MaterialTextViewDeepEmitter.emitStyle(MaterialTextViewDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.MaterialTextView\""))
        assertTrue(style.code.contains("parent=\"TextAppearance.Material3.BodyLarge\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = MaterialTextViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = MaterialTextViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = MaterialTextViewDeepEmitter.sampleProps()
        val bound = MaterialTextViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, MaterialTextViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@{viewModel.text}"))
        assertTrue(MaterialTextViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}
