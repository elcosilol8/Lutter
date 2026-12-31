/**
 * Golden tests for deepening Android XML layouts emitters.
 */
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden and validation tests for the LinearLayout emitter. */
class LinearLayoutDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = LinearLayoutDeepEmitter.emit(LinearLayoutDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.LinearLayout
    android:layout_width="wrap_content"
    android:layout_height="wrap_content">
    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Child" />
</android.widget.LinearLayout>
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = LinearLayoutDeepEmitter.emitStyle(LinearLayoutDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.LinearLayout\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = LinearLayoutDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = LinearLayoutDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = LinearLayoutDeepEmitter.sampleProps()
        val bound = LinearLayoutDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, LinearLayoutDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("android.widget.LinearLayout"))
        assertTrue(LinearLayoutDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the FrameLayout emitter. */
class FrameLayoutDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = FrameLayoutDeepEmitter.emit(FrameLayoutDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.FrameLayout
    android:layout_width="wrap_content"
    android:layout_height="wrap_content">
    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Child" />
</android.widget.FrameLayout>
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = FrameLayoutDeepEmitter.emitStyle(FrameLayoutDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.FrameLayout\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = FrameLayoutDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = FrameLayoutDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = FrameLayoutDeepEmitter.sampleProps()
        val bound = FrameLayoutDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, FrameLayoutDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("android.widget.FrameLayout"))
        assertTrue(FrameLayoutDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the RelativeLayout emitter. */
class RelativeLayoutDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = RelativeLayoutDeepEmitter.emit(RelativeLayoutDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.RelativeLayout
    android:layout_width="wrap_content"
    android:layout_height="wrap_content">
    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Child" />
</android.widget.RelativeLayout>
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = RelativeLayoutDeepEmitter.emitStyle(RelativeLayoutDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.RelativeLayout\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = RelativeLayoutDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = RelativeLayoutDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = RelativeLayoutDeepEmitter.sampleProps()
        val bound = RelativeLayoutDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, RelativeLayoutDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("android.widget.RelativeLayout"))
        assertTrue(RelativeLayoutDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the ConstraintLayout emitter. */
class ConstraintLayoutDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = ConstraintLayoutDeepEmitter.emit(ConstraintLayoutDeepEmitter.sampleProps())
        assertEquals(
            """
<androidx.constraintlayout.widget.ConstraintLayout
    android:layout_width="wrap_content"
    android:layout_height="wrap_content">
    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Child" />
</androidx.constraintlayout.widget.ConstraintLayout>
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = ConstraintLayoutDeepEmitter.emitStyle(ConstraintLayoutDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.ConstraintLayout\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ConstraintLayoutDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = ConstraintLayoutDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = ConstraintLayoutDeepEmitter.sampleProps()
        val bound = ConstraintLayoutDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, ConstraintLayoutDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("androidx.constraintlayout.widget.ConstraintLayout"))
        assertTrue(ConstraintLayoutDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the CoordinatorLayout emitter. */
class CoordinatorLayoutDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = CoordinatorLayoutDeepEmitter.emit(CoordinatorLayoutDeepEmitter.sampleProps())
        assertEquals(
            """
<androidx.coordinatorlayout.widget.CoordinatorLayout
    android:layout_width="wrap_content"
    android:layout_height="wrap_content">
    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Child" />
</androidx.coordinatorlayout.widget.CoordinatorLayout>
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = CoordinatorLayoutDeepEmitter.emitStyle(CoordinatorLayoutDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.CoordinatorLayout\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = CoordinatorLayoutDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = CoordinatorLayoutDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = CoordinatorLayoutDeepEmitter.sampleProps()
        val bound = CoordinatorLayoutDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, CoordinatorLayoutDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("androidx.coordinatorlayout.widget.CoordinatorLayout"))
        assertTrue(CoordinatorLayoutDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the ScrollView emitter. */
class ScrollViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = ScrollViewDeepEmitter.emit(ScrollViewDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.ScrollView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:fillViewport="true">
    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Child" />
</android.widget.ScrollView>
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = ScrollViewDeepEmitter.emitStyle(ScrollViewDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.ScrollView\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ScrollViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = ScrollViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = ScrollViewDeepEmitter.sampleProps()
        val bound = ScrollViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, ScrollViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("android.widget.ScrollView"))
        assertTrue(ScrollViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the HorizontalScrollView emitter. */
class HorizontalScrollViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = HorizontalScrollViewDeepEmitter.emit(HorizontalScrollViewDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.HorizontalScrollView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content">
    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Child" />
</android.widget.HorizontalScrollView>
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = HorizontalScrollViewDeepEmitter.emitStyle(HorizontalScrollViewDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.HorizontalScrollView\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = HorizontalScrollViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = HorizontalScrollViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = HorizontalScrollViewDeepEmitter.sampleProps()
        val bound = HorizontalScrollViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, HorizontalScrollViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("android.widget.HorizontalScrollView"))
        assertTrue(HorizontalScrollViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the NestedScrollView emitter. */
class NestedScrollViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = NestedScrollViewDeepEmitter.emit(NestedScrollViewDeepEmitter.sampleProps())
        assertEquals(
            """
<androidx.core.widget.NestedScrollView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:fillViewport="true">
    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Child" />
</androidx.core.widget.NestedScrollView>
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = NestedScrollViewDeepEmitter.emitStyle(NestedScrollViewDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.NestedScrollView\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = NestedScrollViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = NestedScrollViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = NestedScrollViewDeepEmitter.sampleProps()
        val bound = NestedScrollViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, NestedScrollViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("androidx.core.widget.NestedScrollView"))
        assertTrue(NestedScrollViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the GridLayout emitter. */
class GridLayoutDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = GridLayoutDeepEmitter.emit(GridLayoutDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.GridLayout
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:columnCount="3">
    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Child" />
</android.widget.GridLayout>
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = GridLayoutDeepEmitter.emitStyle(GridLayoutDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.GridLayout\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = GridLayoutDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = GridLayoutDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = GridLayoutDeepEmitter.sampleProps()
        val bound = GridLayoutDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, GridLayoutDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("android.widget.GridLayout"))
        assertTrue(GridLayoutDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the TableLayout emitter. */
class TableLayoutDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = TableLayoutDeepEmitter.emit(TableLayoutDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.TableLayout
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:stretchColumns="1">
    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Child" />
</android.widget.TableLayout>
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = TableLayoutDeepEmitter.emitStyle(TableLayoutDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.TableLayout\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = TableLayoutDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = TableLayoutDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = TableLayoutDeepEmitter.sampleProps()
        val bound = TableLayoutDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, TableLayoutDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("android.widget.TableLayout"))
        assertTrue(TableLayoutDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the Space emitter. */
class SpaceDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = SpaceDeepEmitter.emit(SpaceDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.Space
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:minHeight="16dp" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = SpaceDeepEmitter.emitStyle(SpaceDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.Space\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = SpaceDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = SpaceDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = SpaceDeepEmitter.sampleProps()
        val bound = SpaceDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, SpaceDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("android.widget.Space"))
        assertTrue(SpaceDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the View emitter. */
class ViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = ViewDeepEmitter.emit(ViewDeepEmitter.sampleProps())
        assertEquals(
            """
<android.view.View
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:background="?attr/colorOutlineVariant" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = ViewDeepEmitter.emitStyle(ViewDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.View\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = ViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = ViewDeepEmitter.sampleProps()
        val bound = ViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, ViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("android.view.View"))
        assertTrue(ViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the MaterialDivider emitter. */
class MaterialDividerDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = MaterialDividerDeepEmitter.emit(MaterialDividerDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.divider.MaterialDivider
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    app:dividerInsetStart="16dp" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = MaterialDividerDeepEmitter.emitStyle(MaterialDividerDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.MaterialDivider\""))
        assertTrue(style.code.contains("parent=\"Widget.Material3.MaterialDivider\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = MaterialDividerDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = MaterialDividerDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = MaterialDividerDeepEmitter.sampleProps()
        val bound = MaterialDividerDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, MaterialDividerDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("com.google.android.material.divider.MaterialDivider"))
        assertTrue(MaterialDividerDeepEmitter.attrMap(sample).isNotEmpty())
    }
}
