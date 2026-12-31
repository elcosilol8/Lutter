/**
 * Golden tests for deepening Android XML buttons emitters.
 */
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden and validation tests for the Button emitter. */
class ButtonDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = ButtonDeepEmitter.emit(ButtonDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.Button
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:focusable="true"
    android:text="Save"
    android:onClick="onSaveClicked" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = ButtonDeepEmitter.emitStyle(ButtonDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.Button\""))
        assertTrue(style.code.contains("parent=\"Widget.Material3.Button\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ButtonDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = ButtonDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = ButtonDeepEmitter.sampleProps()
        val bound = ButtonDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, ButtonDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@{viewModel.text}"))
        assertTrue(ButtonDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the MaterialButton emitter. */
class MaterialButtonDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = MaterialButtonDeepEmitter.emit(MaterialButtonDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.button.MaterialButton
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:focusable="true"
    android:text="Save"
    app:icon="@drawable/ic_check" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = MaterialButtonDeepEmitter.emitStyle(MaterialButtonDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.MaterialButton\""))
        assertTrue(style.code.contains("parent=\"Widget.Material3.Button\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = MaterialButtonDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = MaterialButtonDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = MaterialButtonDeepEmitter.sampleProps()
        val bound = MaterialButtonDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, MaterialButtonDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@{viewModel.text}"))
        assertTrue(MaterialButtonDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the MaterialButtonToggleGroup emitter. */
class MaterialButtonToggleGroupDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = MaterialButtonToggleGroupDeepEmitter.emit(MaterialButtonToggleGroupDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.button.MaterialButtonToggleGroup
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    app:checkedButton="@id/button_day">
    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Child" />
</com.google.android.material.button.MaterialButtonToggleGroup>
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = MaterialButtonToggleGroupDeepEmitter.emitStyle(MaterialButtonToggleGroupDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.MaterialButtonToggleGroup\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = MaterialButtonToggleGroupDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = MaterialButtonToggleGroupDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = MaterialButtonToggleGroupDeepEmitter.sampleProps()
        val bound = MaterialButtonToggleGroupDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, MaterialButtonToggleGroupDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("com.google.android.material.button.MaterialButtonToggleGroup"))
        assertTrue(MaterialButtonToggleGroupDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the ImageButton emitter. */
class ImageButtonDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = ImageButtonDeepEmitter.emit(ImageButtonDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.ImageButton
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:focusable="true"
    android:contentDescription="Close"
    android:src="@drawable/ic_close" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = ImageButtonDeepEmitter.emitStyle(ImageButtonDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.ImageButton\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ImageButtonDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = ImageButtonDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = ImageButtonDeepEmitter.sampleProps()
        val bound = ImageButtonDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, ImageButtonDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("android.widget.ImageButton"))
        assertTrue(ImageButtonDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the FloatingActionButton emitter. */
class FloatingActionButtonDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = FloatingActionButtonDeepEmitter.emit(FloatingActionButtonDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.floatingactionbutton.FloatingActionButton
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:focusable="true"
    android:contentDescription="Create"
    android:src="@drawable/ic_add" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = FloatingActionButtonDeepEmitter.emitStyle(FloatingActionButtonDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.FloatingActionButton\""))
        assertTrue(style.code.contains("parent=\"Widget.Material3.FloatingActionButton.Primary\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = FloatingActionButtonDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = FloatingActionButtonDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = FloatingActionButtonDeepEmitter.sampleProps()
        val bound = FloatingActionButtonDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, FloatingActionButtonDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("com.google.android.material.floatingactionbutton.FloatingActionButton"))
        assertTrue(FloatingActionButtonDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the ExtendedFloatingActionButton emitter. */
class ExtendedFloatingActionButtonDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted =
            ExtendedFloatingActionButtonDeepEmitter.emit(
                ExtendedFloatingActionButtonDeepEmitter
                    .sampleProps(),
            )
        assertEquals(
            """
<com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:focusable="true"
    android:text="Compose"
    app:icon="@drawable/ic_edit" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style =
            ExtendedFloatingActionButtonDeepEmitter.emitStyle(
                ExtendedFloatingActionButtonDeepEmitter
                    .sampleProps(),
            )
        assertTrue(style.code.contains("name=\"Widget.App.ExtendedFloatingActionButton\""))
        assertTrue(style.code.contains("parent=\"Widget.Material3.ExtendedFloatingActionButton.Primary\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ExtendedFloatingActionButtonDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = ExtendedFloatingActionButtonDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = ExtendedFloatingActionButtonDeepEmitter.sampleProps()
        val bound = ExtendedFloatingActionButtonDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, ExtendedFloatingActionButtonDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@{viewModel.text}"))
        assertTrue(ExtendedFloatingActionButtonDeepEmitter.attrMap(sample).isNotEmpty())
    }
}
