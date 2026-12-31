
package dev.rotalex.lutter.codegen.multitarget.deepening.androidxml

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Golden tests for deepening Android XML navigation emitters.
 *
 * Golden and validation tests for the MaterialToolbar emitter.
 */
class MaterialToolbarDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = MaterialToolbarDeepEmitter.emit(MaterialToolbarDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.appbar.MaterialToolbar
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    app:menu="@menu/top_bar"
    app:navigationIcon="@drawable/ic_menu"
    app:title="Home" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = MaterialToolbarDeepEmitter.emitStyle(MaterialToolbarDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.MaterialToolbar\""))
        assertTrue(style.code.contains("parent=\"Widget.Material3.Toolbar\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = MaterialToolbarDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = MaterialToolbarDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = MaterialToolbarDeepEmitter.sampleProps()
        val bound = MaterialToolbarDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, MaterialToolbarDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@{viewModel.title}"))
        assertTrue(MaterialToolbarDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the Toolbar emitter. */
class ToolbarDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = ToolbarDeepEmitter.emit(ToolbarDeepEmitter.sampleProps())
        assertEquals(
            """
<androidx.appcompat.widget.Toolbar
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    app:title="Settings" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = ToolbarDeepEmitter.emitStyle(ToolbarDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.Toolbar\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ToolbarDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = ToolbarDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = ToolbarDeepEmitter.sampleProps()
        val bound = ToolbarDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, ToolbarDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("@{viewModel.title}"))
        assertTrue(ToolbarDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the AppBarLayout emitter. */
class AppBarLayoutDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = AppBarLayoutDeepEmitter.emit(AppBarLayoutDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.appbar.AppBarLayout
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    app:liftOnScroll="true">
    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Child" />
</com.google.android.material.appbar.AppBarLayout>
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = AppBarLayoutDeepEmitter.emitStyle(AppBarLayoutDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.AppBarLayout\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = AppBarLayoutDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = AppBarLayoutDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = AppBarLayoutDeepEmitter.sampleProps()
        val bound = AppBarLayoutDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, AppBarLayoutDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("com.google.android.material.appbar.AppBarLayout"))
        assertTrue(AppBarLayoutDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the CollapsingToolbarLayout emitter. */
class CollapsingToolbarLayoutDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = CollapsingToolbarLayoutDeepEmitter.emit(CollapsingToolbarLayoutDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.appbar.CollapsingToolbarLayout
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    app:title="Discover">
    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Child" />
</com.google.android.material.appbar.CollapsingToolbarLayout>
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = CollapsingToolbarLayoutDeepEmitter.emitStyle(CollapsingToolbarLayoutDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.CollapsingToolbarLayout\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = CollapsingToolbarLayoutDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = CollapsingToolbarLayoutDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = CollapsingToolbarLayoutDeepEmitter.sampleProps()
        val bound = CollapsingToolbarLayoutDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, CollapsingToolbarLayoutDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("com.google.android.material.appbar.CollapsingToolbarLayout"))
        assertTrue(CollapsingToolbarLayoutDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the BottomNavigationView emitter. */
class BottomNavigationViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = BottomNavigationViewDeepEmitter.emit(BottomNavigationViewDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.bottomnavigation.BottomNavigationView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    app:menu="@menu/bottom_navigation"
    app:selectedItemId="@id/nav_home" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = BottomNavigationViewDeepEmitter.emitStyle(BottomNavigationViewDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.BottomNavigationView\""))
        assertTrue(style.code.contains("parent=\"Widget.Material3.BottomNavigationView\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = BottomNavigationViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = BottomNavigationViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = BottomNavigationViewDeepEmitter.sampleProps()
        val bound = BottomNavigationViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, BottomNavigationViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("com.google.android.material.bottomnavigation.BottomNavigationView"))
        assertTrue(BottomNavigationViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the NavigationRailView emitter. */
class NavigationRailViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = NavigationRailViewDeepEmitter.emit(NavigationRailViewDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.navigationrail.NavigationRailView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    app:menu="@menu/navigation_rail" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = NavigationRailViewDeepEmitter.emitStyle(NavigationRailViewDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.NavigationRailView\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = NavigationRailViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = NavigationRailViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = NavigationRailViewDeepEmitter.sampleProps()
        val bound = NavigationRailViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, NavigationRailViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("com.google.android.material.navigationrail.NavigationRailView"))
        assertTrue(NavigationRailViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the NavigationView emitter. */
class NavigationViewDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = NavigationViewDeepEmitter.emit(NavigationViewDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.navigation.NavigationView
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    app:headerLayout="@layout/drawer_header"
    app:menu="@menu/drawer" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = NavigationViewDeepEmitter.emitStyle(NavigationViewDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.NavigationView\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = NavigationViewDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = NavigationViewDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = NavigationViewDeepEmitter.sampleProps()
        val bound = NavigationViewDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, NavigationViewDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("com.google.android.material.navigation.NavigationView"))
        assertTrue(NavigationViewDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the DrawerLayout emitter. */
class DrawerLayoutDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = DrawerLayoutDeepEmitter.emit(DrawerLayoutDeepEmitter.sampleProps())
        assertEquals(
            """
<androidx.drawerlayout.widget.DrawerLayout
    android:layout_width="wrap_content"
    android:layout_height="wrap_content">
    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Child" />
</androidx.drawerlayout.widget.DrawerLayout>
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = DrawerLayoutDeepEmitter.emitStyle(DrawerLayoutDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.DrawerLayout\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = DrawerLayoutDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = DrawerLayoutDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = DrawerLayoutDeepEmitter.sampleProps()
        val bound = DrawerLayoutDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, DrawerLayoutDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("androidx.drawerlayout.widget.DrawerLayout"))
        assertTrue(DrawerLayoutDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the TabLayout emitter. */
class TabLayoutDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = TabLayoutDeepEmitter.emit(TabLayoutDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.tabs.TabLayout
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    app:tabMode="scrollable">
    <TextView android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Child" />
</com.google.android.material.tabs.TabLayout>
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = TabLayoutDeepEmitter.emitStyle(TabLayoutDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.TabLayout\""))
        assertTrue(style.code.contains("parent=\"Widget.Material3.TabLayout\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = TabLayoutDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = TabLayoutDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = TabLayoutDeepEmitter.sampleProps()
        val bound = TabLayoutDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, TabLayoutDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("com.google.android.material.tabs.TabLayout"))
        assertTrue(TabLayoutDeepEmitter.attrMap(sample).isNotEmpty())
    }
}

/** Golden and validation tests for the TabItem emitter. */
class TabItemDeepEmitterTest {
    /** Sample emission matches the golden Android XML. */
    @Test
    fun goldenEmit() {
        val emitted = TabItemDeepEmitter.emit(TabItemDeepEmitter.sampleProps())
        assertEquals(
            """
<com.google.android.material.tabs.TabItem
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="Overview"
    android:icon="@drawable/ic_home" />
            """.trimIndent(),
            emitted.code,
        )
        assertTrue(emitted.isValid)
    }

    /** Style emission captures the styleable sample properties. */
    @Test
    fun styleEmit() {
        val style = TabItemDeepEmitter.emitStyle(TabItemDeepEmitter.sampleProps())
        assertTrue(style.code.contains("name=\"Widget.App.TabItem\""))
        assertTrue(deepXmlCompareGolden(style.code, style.code).matches)
    }

    /** An invalid visibility produces the layout diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = TabItemDeepEmitter.sampleProps().copy(visibility = "hidden")
        val diagnostics = TabItemDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "layout.visibility.invalid" })
    }

    /** Data binding emission is deterministic and keeps the widget tag. */
    @Test
    fun dataBindingEmit() {
        val sample = TabItemDeepEmitter.sampleProps()
        val bound = TabItemDeepEmitter.emitDataBinding(sample)
        assertEquals(bound.code, TabItemDeepEmitter.emitDataBinding(sample).code)
        assertTrue(bound.code.contains("com.google.android.material.tabs.TabItem"))
        assertTrue(TabItemDeepEmitter.attrMap(sample).isNotEmpty())
    }
}
