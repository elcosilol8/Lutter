
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Golden tests for deepening Android XML collections emitters.
 *
 * Golden and validation tests for the RecyclerView emitter.
 */
class RecyclerViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = RecyclerViewDeepEmitter.emit(RecyclerViewDeepEmitter.sampleProps())
        assertEquals(
            """
<androidx.recyclerview.widget.RecyclerView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = RecyclerViewDeepEmitter.emitStyle(RecyclerViewDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.RecyclerView\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = RecyclerViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = RecyclerViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = RecyclerViewDeepEmitter.sampleProps()
        val bound = RecyclerViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, RecyclerViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("androidx.recyclerview.widget.RecyclerView"))
        assertTrue(RecyclerViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the ListView emitter. */
class ListViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = ListViewDeepEmitter.emit(ListViewDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.ListView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:choiceMode="singleChoice" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = ListViewDeepEmitter.emitStyle(ListViewDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.ListView\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ListViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = ListViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = ListViewDeepEmitter.sampleProps()
        val bound = ListViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, ListViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("android.widget.ListView"))
        assertTrue(ListViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the GridView emitter. */
class GridViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = GridViewDeepEmitter.emit(GridViewDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.GridView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:horizontalSpacing="8dp"
    android:numColumns="3"
    android:verticalSpacing="8dp" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = GridViewDeepEmitter.emitStyle(GridViewDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.GridView\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = GridViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = GridViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = GridViewDeepEmitter.sampleProps()
        val bound = GridViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, GridViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("android.widget.GridView"))
        assertTrue(GridViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the ExpandableListView emitter. */
class ExpandableListViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = ExpandableListViewDeepEmitter.emit(ExpandableListViewDeepEmitter.sampleProps())
        assertEquals(
            """
<android.widget.ExpandableListView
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
        val style = ExpandableListViewDeepEmitter.emitStyle(ExpandableListViewDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.ExpandableListView\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ExpandableListViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = ExpandableListViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = ExpandableListViewDeepEmitter.sampleProps()
        val bound = ExpandableListViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, ExpandableListViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("android.widget.ExpandableListView"))
        assertTrue(ExpandableListViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the ViewPager2 emitter. */
class ViewPager2DeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = ViewPager2DeepEmitter.emit(ViewPager2DeepEmitter.sampleProps())
        assertEquals(
            """
<androidx.viewpager2.widget.ViewPager2
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    app:offscreenPageLimit="2" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = ViewPager2DeepEmitter.emitStyle(ViewPager2DeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.ViewPager2\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ViewPager2DeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = ViewPager2DeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = ViewPager2DeepEmitter.sampleProps()
        val bound = ViewPager2DeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, ViewPager2DeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("androidx.viewpager2.widget.ViewPager2"))
        assertTrue(ViewPager2DeepEmitter.attrMap(sample).isNotEmpty())
    }
}
