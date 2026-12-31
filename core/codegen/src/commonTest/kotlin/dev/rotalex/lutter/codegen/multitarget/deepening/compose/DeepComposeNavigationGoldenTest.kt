
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Golden tests for deepening Compose navigation emitters.
 *
 * Golden and validation tests for the Scaffold emitter.
 */
class ScaffoldDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = ScaffoldDeepEmitter.emit(ScaffoldDeepEmitter.sampleProps())
        assertEquals(
            """
Scaffold(topBar = { TopAppBar(title = { Text("Home") }) }, modifier = Modifier.fillMaxSize()) { innerPadding ->
    Text("Body", Modifier.padding(innerPadding))
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxSize",
                "androidx.compose.foundation.layout.padding",
                "androidx.compose.material3.Scaffold",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = ScaffoldDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"Scaffold\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ScaffoldDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = ScaffoldDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = ScaffoldDeepEmitter.sampleProps()
        assertEquals(ScaffoldDeepEmitter.emit(sample).code, ScaffoldDeepEmitter.emit(sample).code)
        assertEquals("", ScaffoldDeepEmitter.semanticsSpec(sample).role)
        assertTrue(ScaffoldDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the TopAppBar emitter. */
class TopAppBarDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = TopAppBarDeepEmitter.emit(TopAppBarDeepEmitter.sampleProps())
        assertEquals(
            """
TopAppBar(
    title = { Text("Home") },
    navigationIcon = { IconButton(onClick = onMenuClick) { Icon(Icons.Filled.Menu, contentDescription = null) } },
    actions = { IconButton(onClick = {}) { Icon(Icons.Filled.Search, contentDescription = "Search") } IconButton(onClick = {}) { Icon(Icons.Filled.MoreVert, contentDescription = "MoreVert") } },
    modifier = Modifier.fillMaxWidth(),
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.material.icons.Icons",
                "androidx.compose.material.icons.filled.Menu",
                "androidx.compose.material3.Icon",
                "androidx.compose.material3.IconButton",
                "androidx.compose.material3.Text",
                "androidx.compose.material3.TopAppBar",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.contentDescription",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = TopAppBarDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"TopAppBar\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = TopAppBarDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = TopAppBarDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = TopAppBarDeepEmitter.sampleProps()
        assertEquals(TopAppBarDeepEmitter.emit(sample).code, TopAppBarDeepEmitter.emit(sample).code)
        assertEquals("", TopAppBarDeepEmitter.semanticsSpec(sample).role)
        assertTrue(TopAppBarDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the CenterAlignedTopAppBar emitter. */
class CenterAlignedTopAppBarDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = CenterAlignedTopAppBarDeepEmitter.emit(CenterAlignedTopAppBarDeepEmitter.sampleProps())
        assertEquals(
            """
CenterAlignedTopAppBar(
    title = { Text("Profile") },
    navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.Filled.ArrowBack, contentDescription = null) } },
    modifier = Modifier.fillMaxWidth(),
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.material.icons.Icons",
                "androidx.compose.material.icons.filled.ArrowBack",
                "androidx.compose.material3.CenterAlignedTopAppBar",
                "androidx.compose.material3.Icon",
                "androidx.compose.material3.IconButton",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.contentDescription",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = CenterAlignedTopAppBarDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"CenterAlignedTopAppBar\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = CenterAlignedTopAppBarDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = CenterAlignedTopAppBarDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = CenterAlignedTopAppBarDeepEmitter.sampleProps()
        assertEquals(
            CenterAlignedTopAppBarDeepEmitter.emit(sample).code,
            CenterAlignedTopAppBarDeepEmitter.emit(sample).code,
        )
        assertEquals("", CenterAlignedTopAppBarDeepEmitter.semanticsSpec(sample).role)
        assertTrue(CenterAlignedTopAppBarDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the MediumTopAppBar emitter. */
class MediumTopAppBarDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = MediumTopAppBarDeepEmitter.emit(MediumTopAppBarDeepEmitter.sampleProps())
        assertEquals(
            """
MediumTopAppBar(
    title = { Text("Library") },
    actions = { IconButton(onClick = {}) { Icon(Icons.Filled.Search, contentDescription = "Search") } },
    modifier = Modifier.fillMaxWidth(),
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.material.icons.Icons",
                "androidx.compose.material3.Icon",
                "androidx.compose.material3.IconButton",
                "androidx.compose.material3.MediumTopAppBar",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.contentDescription",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = MediumTopAppBarDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"MediumTopAppBar\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = MediumTopAppBarDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = MediumTopAppBarDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = MediumTopAppBarDeepEmitter.sampleProps()
        assertEquals(MediumTopAppBarDeepEmitter.emit(sample).code, MediumTopAppBarDeepEmitter.emit(sample).code)
        assertEquals("", MediumTopAppBarDeepEmitter.semanticsSpec(sample).role)
        assertTrue(MediumTopAppBarDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the LargeTopAppBar emitter. */
class LargeTopAppBarDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = LargeTopAppBarDeepEmitter.emit(LargeTopAppBarDeepEmitter.sampleProps())
        assertEquals(
            """
LargeTopAppBar(title = { Text("Discover") }, modifier = Modifier.fillMaxWidth())
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.material3.LargeTopAppBar",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = LargeTopAppBarDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"LargeTopAppBar\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = LargeTopAppBarDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = LargeTopAppBarDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = LargeTopAppBarDeepEmitter.sampleProps()
        assertEquals(LargeTopAppBarDeepEmitter.emit(sample).code, LargeTopAppBarDeepEmitter.emit(sample).code)
        assertEquals("", LargeTopAppBarDeepEmitter.semanticsSpec(sample).role)
        assertTrue(LargeTopAppBarDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the NavigationBar emitter. */
class NavigationBarDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = NavigationBarDeepEmitter.emit(NavigationBarDeepEmitter.sampleProps())
        assertEquals(
            """
NavigationBar(modifier = Modifier.fillMaxWidth()) {
    NavigationBarItem(selected = 0 == 0, onClick = { onDestinationSelected(0) }, icon = { Icon(Icons.Filled.Home, contentDescription = null) }, label = { Text("Home") })
    NavigationBarItem(selected = 1 == 0, onClick = { onDestinationSelected(1) }, icon = { Icon(Icons.Filled.Search, contentDescription = null) }, label = { Text("Search") })
    NavigationBarItem(selected = 2 == 0, onClick = { onDestinationSelected(2) }, icon = { Icon(Icons.Filled.Person, contentDescription = null) }, label = { Text("Profile") })
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.material.icons.Icons",
                "androidx.compose.material3.Icon",
                "androidx.compose.material3.NavigationBar",
                "androidx.compose.material3.NavigationBarItem",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.contentDescription",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Hoisted emission declares local state before the component. */
    @Test
    fun hoistedEmit() {
        val hoisted = NavigationBarDeepEmitter.emitHoisted(NavigationBarDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var selectedIndex by rememberSaveable { mutableIntStateOf(0)"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = NavigationBarDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = NavigationBarDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = NavigationBarDeepEmitter.sampleProps()
        assertEquals(NavigationBarDeepEmitter.emit(sample).code, NavigationBarDeepEmitter.emit(sample).code)
        assertEquals("", NavigationBarDeepEmitter.semanticsSpec(sample).role)
        assertTrue(NavigationBarDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the NavigationBarItem emitter. */
class NavigationBarItemDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = NavigationBarItemDeepEmitter.emit(NavigationBarItemDeepEmitter.sampleProps())
        assertEquals(
            """
NavigationBarItem(
    selected = true,
    onClick = onHomeClick,
    icon = { Icon(Icons.Filled.Home, contentDescription = null) },
    label = { Text("Home") },
    modifier = Modifier
        .semantics(mergeDescendants = true) {
            role = Role.Tab
            stateDescription = "Selected"
        },
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.material.icons.Icons",
                "androidx.compose.material.icons.filled.Home",
                "androidx.compose.material3.Icon",
                "androidx.compose.material3.NavigationBarItem",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
                "androidx.compose.ui.semantics.contentDescription",
                "androidx.compose.ui.semantics.semantics",
                "androidx.compose.ui.semantics.stateDescription",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Hoisted emission declares local state before the component. */
    @Test
    fun hoistedEmit() {
        val hoisted = NavigationBarItemDeepEmitter.emitHoisted(NavigationBarItemDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var selected by rememberSaveable { mutableStateOf(true) }"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = NavigationBarItemDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = NavigationBarItemDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = NavigationBarItemDeepEmitter.sampleProps()
        assertEquals(NavigationBarItemDeepEmitter.emit(sample).code, NavigationBarItemDeepEmitter.emit(sample).code)
        assertEquals("tab", NavigationBarItemDeepEmitter.semanticsSpec(sample).role)
        assertTrue(NavigationBarItemDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the NavigationRail emitter. */
class NavigationRailDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = NavigationRailDeepEmitter.emit(NavigationRailDeepEmitter.sampleProps())
        assertEquals(
            """
NavigationRail(modifier = Modifier.fillMaxHeight()) {
    NavigationRailItem(selected = 0 == 0, onClick = { onDestinationSelected(0) }, icon = { Icon(Icons.Filled.Home, contentDescription = null) }, label = { Text("Home") })
    NavigationRailItem(selected = 1 == 0, onClick = { onDestinationSelected(1) }, icon = { Icon(Icons.Filled.Mail, contentDescription = null) }, label = { Text("Mail") })
    NavigationRailItem(selected = 2 == 0, onClick = { onDestinationSelected(2) }, icon = { Icon(Icons.Filled.Settings, contentDescription = null) }, label = { Text("Settings") })
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxHeight",
                "androidx.compose.material.icons.Icons",
                "androidx.compose.material3.Icon",
                "androidx.compose.material3.NavigationRail",
                "androidx.compose.material3.NavigationRailItem",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.contentDescription",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Hoisted emission declares local state before the component. */
    @Test
    fun hoistedEmit() {
        val hoisted = NavigationRailDeepEmitter.emitHoisted(NavigationRailDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var selectedIndex by rememberSaveable { mutableIntStateOf(0)"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = NavigationRailDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = NavigationRailDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = NavigationRailDeepEmitter.sampleProps()
        assertEquals(NavigationRailDeepEmitter.emit(sample).code, NavigationRailDeepEmitter.emit(sample).code)
        assertEquals("", NavigationRailDeepEmitter.semanticsSpec(sample).role)
        assertTrue(NavigationRailDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the NavigationRailItem emitter. */
class NavigationRailItemDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = NavigationRailItemDeepEmitter.emit(NavigationRailItemDeepEmitter.sampleProps())
        assertEquals(
            """
NavigationRailItem(
    selected = false,
    onClick = onMailClick,
    icon = { Icon(Icons.Filled.Mail, contentDescription = null) },
    label = { Text("Mail") },
    badge = { Badge { Text("4") } },
    modifier = Modifier
        .semantics(mergeDescendants = true) {
            role = Role.Tab
            stateDescription = "Not selected"
        },
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.material.icons.Icons",
                "androidx.compose.material.icons.filled.Mail",
                "androidx.compose.material3.Badge",
                "androidx.compose.material3.Icon",
                "androidx.compose.material3.NavigationRailItem",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
                "androidx.compose.ui.semantics.contentDescription",
                "androidx.compose.ui.semantics.semantics",
                "androidx.compose.ui.semantics.stateDescription",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Hoisted emission declares local state before the component. */
    @Test
    fun hoistedEmit() {
        val hoisted = NavigationRailItemDeepEmitter.emitHoisted(NavigationRailItemDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var selected by rememberSaveable { mutableStateOf(false) }"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = NavigationRailItemDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = NavigationRailItemDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = NavigationRailItemDeepEmitter.sampleProps()
        assertEquals(NavigationRailItemDeepEmitter.emit(sample).code, NavigationRailItemDeepEmitter.emit(sample).code)
        assertEquals("tab", NavigationRailItemDeepEmitter.semanticsSpec(sample).role)
        assertTrue(NavigationRailItemDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the ModalNavigationDrawer emitter. */
class ModalNavigationDrawerDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = ModalNavigationDrawerDeepEmitter.emit(ModalNavigationDrawerDeepEmitter.sampleProps())
        assertEquals(
            """
ModalNavigationDrawer(
    drawerContent = { ModalDrawerSheet { Text("Drawer") } },
    modifier = Modifier.fillMaxSize(),
) {
    Text("Content")
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxSize",
                "androidx.compose.material3.ModalNavigationDrawer",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = ModalNavigationDrawerDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"ModalNavigationDrawer\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ModalNavigationDrawerDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = ModalNavigationDrawerDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = ModalNavigationDrawerDeepEmitter.sampleProps()
        assertEquals(
            ModalNavigationDrawerDeepEmitter.emit(sample).code,
            ModalNavigationDrawerDeepEmitter.emit(sample).code,
        )
        assertEquals("", ModalNavigationDrawerDeepEmitter.semanticsSpec(sample).role)
        assertTrue(ModalNavigationDrawerDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the NavigationDrawerItem emitter. */
class NavigationDrawerItemDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = NavigationDrawerItemDeepEmitter.emit(NavigationDrawerItemDeepEmitter.sampleProps())
        assertEquals(
            """
NavigationDrawerItem(
    label = { Text("Inbox") },
    selected = true,
    onClick = onInboxClick,
    icon = { Icon(Icons.Filled.Inbox, contentDescription = null) },
    badge = { Text("24") },
    modifier = Modifier
        .padding(horizontal = 12.dp)
        .semantics(mergeDescendants = true) {
            role = Role.Button
            stateDescription = "Selected"
        },
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.padding",
                "androidx.compose.material.icons.Icons",
                "androidx.compose.material.icons.filled.Inbox",
                "androidx.compose.material3.Icon",
                "androidx.compose.material3.NavigationDrawerItem",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
                "androidx.compose.ui.semantics.contentDescription",
                "androidx.compose.ui.semantics.semantics",
                "androidx.compose.ui.semantics.stateDescription",
                "androidx.compose.ui.unit.dp",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Hoisted emission declares local state before the component. */
    @Test
    fun hoistedEmit() {
        val hoisted = NavigationDrawerItemDeepEmitter.emitHoisted(NavigationDrawerItemDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var selected by rememberSaveable { mutableStateOf(true) }"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = NavigationDrawerItemDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = NavigationDrawerItemDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = NavigationDrawerItemDeepEmitter.sampleProps()
        assertEquals(
            NavigationDrawerItemDeepEmitter.emit(sample).code,
            NavigationDrawerItemDeepEmitter.emit(sample).code,
        )
        assertEquals("button", NavigationDrawerItemDeepEmitter.semanticsSpec(sample).role)
        assertTrue(NavigationDrawerItemDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the TabRow emitter. */
class TabRowDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = TabRowDeepEmitter.emit(TabRowDeepEmitter.sampleProps())
        assertEquals(
            """
TabRow(modifier = Modifier.fillMaxWidth()) {
    Tab(selected = 0 == 1, onClick = { onTabSelected(0) }, text = { Text("Overview") })
    Tab(selected = 1 == 1, onClick = { onTabSelected(1) }, text = { Text("Details") })
    Tab(selected = 2 == 1, onClick = { onTabSelected(2) }, text = { Text("Reviews") })
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.material3.Tab",
                "androidx.compose.material3.TabRow",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Hoisted emission declares local state before the component. */
    @Test
    fun hoistedEmit() {
        val hoisted = TabRowDeepEmitter.emitHoisted(TabRowDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var selectedTabIndex by rememberSaveable { mutableIntStateOf"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = TabRowDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = TabRowDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = TabRowDeepEmitter.sampleProps()
        assertEquals(TabRowDeepEmitter.emit(sample).code, TabRowDeepEmitter.emit(sample).code)
        assertEquals("", TabRowDeepEmitter.semanticsSpec(sample).role)
        assertTrue(TabRowDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the ScrollableTabRow emitter. */
class ScrollableTabRowDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = ScrollableTabRowDeepEmitter.emit(ScrollableTabRowDeepEmitter.sampleProps())
        assertEquals(
            """
ScrollableTabRow(modifier = Modifier.fillMaxWidth()) {
    Tab(selected = 0 == 0, onClick = { onTabSelected(0) }, text = { Text("All") })
    Tab(selected = 1 == 0, onClick = { onTabSelected(1) }, text = { Text("Music") })
    Tab(selected = 2 == 0, onClick = { onTabSelected(2) }, text = { Text("Podcasts") })
    Tab(selected = 3 == 0, onClick = { onTabSelected(3) }, text = { Text("Live") })
    Tab(selected = 4 == 0, onClick = { onTabSelected(4) }, text = { Text("News") })
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.material3.ScrollableTabRow",
                "androidx.compose.material3.Tab",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Hoisted emission declares local state before the component. */
    @Test
    fun hoistedEmit() {
        val hoisted = ScrollableTabRowDeepEmitter.emitHoisted(ScrollableTabRowDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var selectedTabIndex by rememberSaveable { mutableIntStateOf"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ScrollableTabRowDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = ScrollableTabRowDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = ScrollableTabRowDeepEmitter.sampleProps()
        assertEquals(ScrollableTabRowDeepEmitter.emit(sample).code, ScrollableTabRowDeepEmitter.emit(sample).code)
        assertEquals("", ScrollableTabRowDeepEmitter.semanticsSpec(sample).role)
        assertTrue(ScrollableTabRowDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the PrimaryTabRow emitter. */
class PrimaryTabRowDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = PrimaryTabRowDeepEmitter.emit(PrimaryTabRowDeepEmitter.sampleProps())
        assertEquals(
            """
PrimaryTabRow(modifier = Modifier.fillMaxWidth()) {
    Tab(selected = 0 == 0, onClick = { onTabSelected(0) }, text = { Text("Flights") })
    Tab(selected = 1 == 0, onClick = { onTabSelected(1) }, text = { Text("Hotels") })
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.material3.PrimaryTabRow",
                "androidx.compose.material3.Tab",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Hoisted emission declares local state before the component. */
    @Test
    fun hoistedEmit() {
        val hoisted = PrimaryTabRowDeepEmitter.emitHoisted(PrimaryTabRowDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var selectedTabIndex by rememberSaveable { mutableIntStateOf"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = PrimaryTabRowDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = PrimaryTabRowDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = PrimaryTabRowDeepEmitter.sampleProps()
        assertEquals(PrimaryTabRowDeepEmitter.emit(sample).code, PrimaryTabRowDeepEmitter.emit(sample).code)
        assertEquals("", PrimaryTabRowDeepEmitter.semanticsSpec(sample).role)
        assertTrue(PrimaryTabRowDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the SecondaryTabRow emitter. */
class SecondaryTabRowDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = SecondaryTabRowDeepEmitter.emit(SecondaryTabRowDeepEmitter.sampleProps())
        assertEquals(
            """
SecondaryTabRow(modifier = Modifier.fillMaxWidth()) {
    Tab(selected = 0 == 2, onClick = { onTabSelected(0) }, text = { Text("Songs") })
    Tab(selected = 1 == 2, onClick = { onTabSelected(1) }, text = { Text("Albums") })
    Tab(selected = 2 == 2, onClick = { onTabSelected(2) }, text = { Text("Artists") })
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.material3.SecondaryTabRow",
                "androidx.compose.material3.Tab",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Hoisted emission declares local state before the component. */
    @Test
    fun hoistedEmit() {
        val hoisted = SecondaryTabRowDeepEmitter.emitHoisted(SecondaryTabRowDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var selectedTabIndex by rememberSaveable { mutableIntStateOf"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = SecondaryTabRowDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = SecondaryTabRowDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = SecondaryTabRowDeepEmitter.sampleProps()
        assertEquals(SecondaryTabRowDeepEmitter.emit(sample).code, SecondaryTabRowDeepEmitter.emit(sample).code)
        assertEquals("", SecondaryTabRowDeepEmitter.semanticsSpec(sample).role)
        assertTrue(SecondaryTabRowDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the Tab emitter. */
class TabDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = TabDeepEmitter.emit(TabDeepEmitter.sampleProps())
        assertEquals(
            """
Tab(
    selected = true,
    onClick = onOverviewClick,
    text = { Text("Overview") },
    modifier = Modifier
        .sizeIn(minHeight = 48.dp)
        .semantics(mergeDescendants = true) {
            role = Role.Tab
            stateDescription = "Selected"
        },
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.material3.Tab",
                "androidx.compose.material3.Text",
                "androidx.compose.ui.Modifier",
                "androidx.compose.ui.semantics.Role",
                "androidx.compose.ui.semantics.semantics",
                "androidx.compose.ui.semantics.stateDescription",
                "androidx.compose.ui.unit.dp",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Hoisted emission declares local state before the component. */
    @Test
    fun hoistedEmit() {
        val hoisted = TabDeepEmitter.emitHoisted(TabDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var selected by rememberSaveable { mutableStateOf(true) }"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = TabDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = TabDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = TabDeepEmitter.sampleProps()
        assertEquals(TabDeepEmitter.emit(sample).code, TabDeepEmitter.emit(sample).code)
        assertEquals("tab", TabDeepEmitter.semanticsSpec(sample).role)
        assertTrue(TabDeepEmitter.propNames.isNotEmpty())
    }
}
