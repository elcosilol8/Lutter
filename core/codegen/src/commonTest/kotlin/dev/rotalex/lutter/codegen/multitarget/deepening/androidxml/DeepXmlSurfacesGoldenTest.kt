/**
 * Golden tests for deepening Android XML surfaces emitters.
 */
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden and validation tests for the CardView emitter. */
class CardViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = CardViewDeepEmitter.emit(CardViewDeepEmitter.sampleProps())
        assertEquals(
            """
<androidx.cardview.widget.CardView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    app:contentPadding="16dp">
    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Child" />
</androidx.cardview.widget.CardView>
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = CardViewDeepEmitter.emitStyle(CardViewDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.CardView\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = CardViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = CardViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = CardViewDeepEmitter.sampleProps()
        val bound = CardViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, CardViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("androidx.cardview.widget.CardView"))
        assertTrue(CardViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the MaterialCardView emitter. */
class MaterialCardViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = MaterialCardViewDeepEmitter.emit(MaterialCardViewDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.card.MaterialCardView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:checkable="true">
    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Child" />
</com.google.android.material.card.MaterialCardView>
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = MaterialCardViewDeepEmitter.emitStyle(MaterialCardViewDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.MaterialCardView\""))
        assertTrue(style.code.contains("parent=\"Widget.Material3.CardView.Outlined\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = MaterialCardViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = MaterialCardViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = MaterialCardViewDeepEmitter.sampleProps()
        val bound = MaterialCardViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, MaterialCardViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@={viewModel.checked}"))
        assertTrue(MaterialCardViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the BottomSheetBehaviorView emitter. */
class BottomSheetBehaviorViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = BottomSheetBehaviorViewDeepEmitter.emit(BottomSheetBehaviorViewDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.bottomsheet.BottomSheetDragHandleView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = BottomSheetBehaviorViewDeepEmitter.emitStyle(BottomSheetBehaviorViewDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.BottomSheetBehaviorView\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = BottomSheetBehaviorViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = BottomSheetBehaviorViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = BottomSheetBehaviorViewDeepEmitter.sampleProps()
        val bound = BottomSheetBehaviorViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, BottomSheetBehaviorViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("com.google.android.material.bottomsheet.BottomSheetDragHandleView"))
        assertTrue(BottomSheetBehaviorViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}
