/**
 * Golden tests for deepening Compose lists emitters.
 */
package dev.rotalex.lutter.codegen.multitarget.deepening.compose

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Golden and validation tests for the LazyColumn emitter. */
class LazyColumnDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = LazyColumnDeepEmitter.emit(LazyColumnDeepEmitter.sampleProps())
        assertEquals(
            """
LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
    modifier = Modifier.fillMaxSize(),
) {
    items(listOf("Alpha", "Beta", "Gamma")) { item -> Text(item) }
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.Arrangement",
                "androidx.compose.foundation.layout.PaddingValues",
                "androidx.compose.foundation.layout.fillMaxSize",
                "androidx.compose.foundation.lazy.LazyColumn",
                "androidx.compose.foundation.lazy.items",
                "androidx.compose.material3.Text",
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
        val preview = LazyColumnDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"LazyColumn\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = LazyColumnDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = LazyColumnDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = LazyColumnDeepEmitter.sampleProps()
        assertEquals(LazyColumnDeepEmitter.emit(sample).code, LazyColumnDeepEmitter.emit(sample).code)
        assertEquals("", LazyColumnDeepEmitter.semanticsSpec(sample).role)
        assertTrue(LazyColumnDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the LazyRow emitter. */
class LazyRowDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = LazyRowDeepEmitter.emit(LazyRowDeepEmitter.sampleProps())
        assertEquals(
            """
LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
    items(listOf("One", "Two", "Three")) { item -> Text(item) }
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.Arrangement",
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.foundation.lazy.LazyRow",
                "androidx.compose.foundation.lazy.items",
                "androidx.compose.material3.Text",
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
        val preview = LazyRowDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"LazyRow\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = LazyRowDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = LazyRowDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = LazyRowDeepEmitter.sampleProps()
        assertEquals(LazyRowDeepEmitter.emit(sample).code, LazyRowDeepEmitter.emit(sample).code)
        assertEquals("", LazyRowDeepEmitter.semanticsSpec(sample).role)
        assertTrue(LazyRowDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the LazyVerticalGrid emitter. */
class LazyVerticalGridDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = LazyVerticalGridDeepEmitter.emit(LazyVerticalGridDeepEmitter.sampleProps())
        assertEquals(
            """
LazyVerticalGrid(columns = GridCells.Fixed(3), modifier = Modifier.fillMaxSize()) {
    items(listOf("A", "B", "C", "D")) { item -> Text(item) }
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxSize",
                "androidx.compose.foundation.lazy.grid.GridCells",
                "androidx.compose.foundation.lazy.grid.LazyVerticalGrid",
                "androidx.compose.foundation.lazy.grid.items",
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
        val preview = LazyVerticalGridDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"LazyVerticalGrid\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = LazyVerticalGridDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = LazyVerticalGridDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = LazyVerticalGridDeepEmitter.sampleProps()
        assertEquals(LazyVerticalGridDeepEmitter.emit(sample).code, LazyVerticalGridDeepEmitter.emit(sample).code)
        assertEquals("", LazyVerticalGridDeepEmitter.semanticsSpec(sample).role)
        assertTrue(LazyVerticalGridDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the LazyHorizontalGrid emitter. */
class LazyHorizontalGridDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = LazyHorizontalGridDeepEmitter.emit(LazyHorizontalGridDeepEmitter.sampleProps())
        assertEquals(
            """
LazyHorizontalGrid(rows = GridCells.Fixed(2)) {
    items(listOf("A", "B", "C")) { item -> Text(item) }
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.lazy.grid.GridCells",
                "androidx.compose.foundation.lazy.grid.LazyHorizontalGrid",
                "androidx.compose.foundation.lazy.grid.items",
                "androidx.compose.material3.Text",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = LazyHorizontalGridDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"LazyHorizontalGrid\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = LazyHorizontalGridDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = LazyHorizontalGridDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = LazyHorizontalGridDeepEmitter.sampleProps()
        assertEquals(LazyHorizontalGridDeepEmitter.emit(sample).code, LazyHorizontalGridDeepEmitter.emit(sample).code)
        assertEquals("", LazyHorizontalGridDeepEmitter.semanticsSpec(sample).role)
        assertTrue(LazyHorizontalGridDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the LazyVerticalStaggeredGrid emitter. */
class LazyVerticalStaggeredGridDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = LazyVerticalStaggeredGridDeepEmitter.emit(LazyVerticalStaggeredGridDeepEmitter.sampleProps())
        assertEquals(
            """
LazyVerticalStaggeredGrid(
    columns = StaggeredGridCells.Fixed(2),
    verticalItemSpacing = 8.dp,
    modifier = Modifier.fillMaxSize(),
) {
    items(listOf("Tall", "Short", "Medium")) { item -> Text(item) }
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxSize",
                "androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid",
                "androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells",
                "androidx.compose.foundation.lazy.staggeredgrid.items",
                "androidx.compose.material3.Text",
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
        val preview = LazyVerticalStaggeredGridDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"LazyVerticalStaggeredGrid\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = LazyVerticalStaggeredGridDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = LazyVerticalStaggeredGridDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = LazyVerticalStaggeredGridDeepEmitter.sampleProps()
        assertEquals(
            LazyVerticalStaggeredGridDeepEmitter.emit(sample).code,
            LazyVerticalStaggeredGridDeepEmitter.emit(sample).code,
        )
        assertEquals("", LazyVerticalStaggeredGridDeepEmitter.semanticsSpec(sample).role)
        assertTrue(LazyVerticalStaggeredGridDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the ListItem emitter. */
class ListItemDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = ListItemDeepEmitter.emit(ListItemDeepEmitter.sampleProps())
        assertEquals(
            """
ListItem(
    headlineContent = { Text("Inbox") },
    supportingContent = { Text("3 unread messages") },
    leadingContent = { Icon(Icons.Filled.Mail, contentDescription = null) },
    trailingContent = { Text("9:41") },
    modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) { },
)
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.material.icons.Icons",
                "androidx.compose.material.icons.filled.Mail",
                "androidx.compose.material3.Icon",
                "androidx.compose.material3.ListItem",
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
        val preview = ListItemDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"ListItem\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = ListItemDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = ListItemDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = ListItemDeepEmitter.sampleProps()
        assertEquals(ListItemDeepEmitter.emit(sample).code, ListItemDeepEmitter.emit(sample).code)
        assertEquals("", ListItemDeepEmitter.semanticsSpec(sample).role)
        assertTrue(ListItemDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the HorizontalPager emitter. */
class HorizontalPagerDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = HorizontalPagerDeepEmitter.emit(HorizontalPagerDeepEmitter.sampleProps())
        assertEquals(
            """
HorizontalPager(
    state = rememberPagerState(initialPage = 0) { 3 },
    modifier = Modifier.fillMaxSize(),
) { page ->
    Text("Page " + page)
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxSize",
                "androidx.compose.foundation.pager.HorizontalPager",
                "androidx.compose.foundation.pager.rememberPagerState",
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
        val preview = HorizontalPagerDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"HorizontalPager\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = HorizontalPagerDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = HorizontalPagerDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = HorizontalPagerDeepEmitter.sampleProps()
        assertEquals(HorizontalPagerDeepEmitter.emit(sample).code, HorizontalPagerDeepEmitter.emit(sample).code)
        assertEquals("", HorizontalPagerDeepEmitter.semanticsSpec(sample).role)
        assertTrue(HorizontalPagerDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the VerticalPager emitter. */
class VerticalPagerDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = VerticalPagerDeepEmitter.emit(VerticalPagerDeepEmitter.sampleProps())
        assertEquals(
            """
VerticalPager(state = rememberPagerState(initialPage = 0) { 4 }, modifier = Modifier.fillMaxSize()) { page ->
    Text("Page " + page)
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxSize",
                "androidx.compose.foundation.pager.VerticalPager",
                "androidx.compose.foundation.pager.rememberPagerState",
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
        val preview = VerticalPagerDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"VerticalPager\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = VerticalPagerDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = VerticalPagerDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = VerticalPagerDeepEmitter.sampleProps()
        assertEquals(VerticalPagerDeepEmitter.emit(sample).code, VerticalPagerDeepEmitter.emit(sample).code)
        assertEquals("", VerticalPagerDeepEmitter.semanticsSpec(sample).role)
        assertTrue(VerticalPagerDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the PullToRefreshBox emitter. */
class PullToRefreshBoxDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = PullToRefreshBoxDeepEmitter.emit(PullToRefreshBoxDeepEmitter.sampleProps())
        assertEquals(
            """
PullToRefreshBox(
    isRefreshing = false,
    onRefresh = onRefresh,
    modifier = Modifier
        .fillMaxSize()
        .semantics() {
            stateDescription = "Pull to refresh"
        },
) {
    LazyColumn { }
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.layout.fillMaxSize",
                "androidx.compose.material3.pulltorefresh.PullToRefreshBox",
                "androidx.compose.ui.Modifier",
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
        val hoisted = PullToRefreshBoxDeepEmitter.emitHoisted(PullToRefreshBoxDeepEmitter.sampleProps())
        assertTrue(hoisted.code.startsWith("var isRefreshing by remember { mutableStateOf(false) }"))
        assertTrue(hoisted.imports.any { it.contains("remember") })
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = PullToRefreshBoxDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = PullToRefreshBoxDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = PullToRefreshBoxDeepEmitter.sampleProps()
        assertEquals(PullToRefreshBoxDeepEmitter.emit(sample).code, PullToRefreshBoxDeepEmitter.emit(sample).code)
        assertEquals("", PullToRefreshBoxDeepEmitter.semanticsSpec(sample).role)
        assertTrue(PullToRefreshBoxDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the SwipeToDismissBox emitter. */
class SwipeToDismissBoxDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted = SwipeToDismissBoxDeepEmitter.emit(SwipeToDismissBoxDeepEmitter.sampleProps())
        assertEquals(
            """
SwipeToDismissBox(
    state = rememberSwipeToDismissBoxState(confirmValueChange = { value -> if (value != SwipeToDismissBoxValue.Settled) onDismissItem()
        else false }),
    backgroundContent = { Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.errorContainer)) },
    modifier = Modifier.fillMaxWidth(),
) {
    ListItem(headlineContent = { Text("Swipe me") })
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.background",
                "androidx.compose.foundation.layout.Box",
                "androidx.compose.foundation.layout.fillMaxSize",
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.material3.MaterialTheme",
                "androidx.compose.material3.SwipeToDismissBox",
                "androidx.compose.material3.SwipeToDismissBoxValue",
                "androidx.compose.material3.Text",
                "androidx.compose.material3.rememberSwipeToDismissBoxState",
                "androidx.compose.ui.Modifier",
            ),
            emitted.imports,
        )
        assertTrue(emitted.isValid)
    }

    /** Preview emission wraps the sample in a Material theme. */
    @Test
    fun previewEmit() {
        val preview = SwipeToDismissBoxDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"SwipeToDismissBox\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = SwipeToDismissBoxDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = SwipeToDismissBoxDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = SwipeToDismissBoxDeepEmitter.sampleProps()
        assertEquals(SwipeToDismissBoxDeepEmitter.emit(sample).code, SwipeToDismissBoxDeepEmitter.emit(sample).code)
        assertEquals("", SwipeToDismissBoxDeepEmitter.semanticsSpec(sample).role)
        assertTrue(SwipeToDismissBoxDeepEmitter.propNames.isNotEmpty())
    }
}

/** Golden and validation tests for the HorizontalMultiBrowseCarousel emitter. */
class HorizontalMultiBrowseCarouselDeepEmitterTest {
    /** Sample emission matches the golden Compose code and imports. */
    @Test
    fun goldenEmit() {
        val emitted =
            HorizontalMultiBrowseCarouselDeepEmitter.emit(
                HorizontalMultiBrowseCarouselDeepEmitter
                    .sampleProps(),
            )
        assertEquals(
            """
HorizontalMultiBrowseCarousel(
    state = rememberCarouselState { 5 },
    contentPadding = PaddingValues(horizontal = 16.dp),
    modifier = Modifier.fillMaxWidth(),
) { index ->
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant))
}
            """.trimIndent(),
            emitted.code,
        )
        assertEquals(
            setOf(
                "androidx.compose.foundation.background",
                "androidx.compose.foundation.layout.Box",
                "androidx.compose.foundation.layout.PaddingValues",
                "androidx.compose.foundation.layout.fillMaxSize",
                "androidx.compose.foundation.layout.fillMaxWidth",
                "androidx.compose.material3.MaterialTheme",
                "androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel",
                "androidx.compose.material3.carousel.rememberCarouselState",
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
        val preview = HorizontalMultiBrowseCarouselDeepEmitter.emitPreview()
        assertTrue(preview.code.contains("@Preview(name = \"HorizontalMultiBrowseCarousel\""))
        assertTrue(preview.code.contains("MaterialTheme {"))
    }

    /** A whitespace test tag produces the semantics diagnostic. */
    @Test
    fun validateInvalid() {
        val invalid = HorizontalMultiBrowseCarouselDeepEmitter.sampleProps().copy(testTag = "bad tag")
        val diagnostics = HorizontalMultiBrowseCarouselDeepEmitter.validate(invalid)
        assertTrue(diagnostics.any { it.code == "semantics.testTagWhitespace" })
    }

    /** Emission is deterministic and semantics match the catalog role. */
    @Test
    fun deterministicAndSemantics() {
        val sample = HorizontalMultiBrowseCarouselDeepEmitter.sampleProps()
        assertEquals(
            HorizontalMultiBrowseCarouselDeepEmitter.emit(sample).code,
            HorizontalMultiBrowseCarouselDeepEmitter.emit(sample).code,
        )
        assertEquals("", HorizontalMultiBrowseCarouselDeepEmitter.semanticsSpec(sample).role)
        assertTrue(HorizontalMultiBrowseCarouselDeepEmitter.propNames.isNotEmpty())
    }
}
