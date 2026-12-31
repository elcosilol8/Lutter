package dev.rotalex.lutter.editor.multitarget

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PrototypePreviewTest {
    private fun document(): MtDocument {
        val home =
            MtScreen(
                MtId("home"),
                "Home",
                MtNode(
                    MtId("home-root"),
                    "Column",
                    children =
                        listOf(
                            MtNode(
                                MtId("go-details"),
                                "Button",
                                listOf(
                                    MtProp("label", MtValue.Text("Details")),
                                    MtProp("route", MtValue.Text("details")),
                                ),
                            ),
                            MtNode(
                                MtId("save"),
                                "Button",
                                listOf(
                                    MtProp("label", MtValue.Text("Save")),
                                    MtProp("onClick", MtValue.Text("saveForm")),
                                ),
                            ),
                        ),
                ),
                route = "home",
            )
        val details =
            MtScreen(
                MtId("details"),
                "Details",
                MtNode(
                    MtId("details-root"),
                    "Column",
                    children =
                        listOf(
                            MtNode(
                                MtId("go-home"),
                                "Button",
                                listOf(
                                    MtProp("label", MtValue.Text("Home")),
                                    MtProp("route", MtValue.Text("home")),
                                ),
                            ),
                        ),
                ),
                route = "details",
            )
        return MtDocument(
            MtId("doc"),
            "App",
            screens = listOf(home, details),
        )
    }

    @Test
    fun sessionNavigateAndBack() {
        var session = MtPrototypeSession("cfg", MtId("home"))
        assertFalse(session.canGoBack)
        session = session.navigate(MtId("details"))
        assertEquals(MtId("details"), session.currentScreenId)
        assertTrue(session.canGoBack)
        assertEquals(
            listOf(MtId("home"), MtId("details")),
            session.breadcrumb(),
        )
        session = session.back()
        assertEquals(MtId("home"), session.currentScreenId)
        session = session.back()
        assertEquals(MtId("home"), session.currentScreenId)
    }

    @Test
    fun loopDetection() {
        var session = MtPrototypeSession("cfg", MtId("home"))
        session = session.navigate(MtId("details")).navigate(MtId("home"))
        assertTrue(session.hasLooped)
        val restarted = session.restart(MtId("home"))
        assertFalse(restarted.hasLooped)
        assertEquals(1, restarted.depth)
    }

    @Test
    fun tapResolutionPrefersRoute() {
        val document = document()
        val nodes =
            listOf(
                MtHitNode(
                    MtId("home-root"),
                    "Column",
                    MtRect(0.0, 0.0, 360.0, 640.0),
                    0,
                    0,
                ),
                MtHitNode(
                    MtId("go-details"),
                    "Button",
                    MtRect(16.0, 16.0, 160.0, 48.0),
                    1,
                    1,
                    MtId("home-root"),
                ),
                MtHitNode(
                    MtId("save"),
                    "Button",
                    MtRect(16.0, 80.0, 160.0, 48.0),
                    1,
                    2,
                    MtId("home-root"),
                ),
            )
        val lookup = { id: MtId -> mtFindNode(document, id) }
        val navigate = MtPrototypeTap.resolve(nodes, MtPoint(40.0, 40.0), lookup)
        assertTrue(navigate is MtPrototypeTap.Result.Navigate)
        assertEquals(
            "details",
            (navigate as MtPrototypeTap.Result.Navigate).route,
        )
        val action = MtPrototypeTap.resolve(nodes, MtPoint(40.0, 100.0), lookup)
        assertTrue(action is MtPrototypeTap.Result.Action)
        assertEquals(
            "saveForm",
            (action as MtPrototypeTap.Result.Action).name,
        )
        val none = MtPrototypeTap.resolve(nodes, MtPoint(300.0, 500.0), lookup)
        assertEquals(MtPrototypeTap.Result.None, none)
    }

    @Test
    fun tapAppliesThroughGraph() {
        val document = document()
        val graph = MtNavigationGraph.fromDocument(document)
        var session = MtPrototypeSession("cfg", MtId("home"))
        session =
            MtPrototypeTap.apply(
                session,
                MtPrototypeTap.Result.Navigate("details", MtId("go-details")),
                graph,
            )
        assertEquals(MtId("details"), session.currentScreenId)
        val unchanged =
            MtPrototypeTap.apply(
                session,
                MtPrototypeTap.Result.Navigate("missing", MtId("x")),
                graph,
            )
        assertEquals(session, unchanged)
    }

    @Test
    fun hotspotsListTappableNodes() {
        val document = document()
        val placed =
            listOf(
                MtPlacedNode(
                    MtId("go-details"),
                    "Button",
                    MtRect(16.0, 16.0, 160.0, 48.0),
                    1,
                    MtId("home-root"),
                    0,
                ),
                MtPlacedNode(
                    MtId("save"),
                    "Button",
                    MtRect(16.0, 80.0, 160.0, 48.0),
                    1,
                    MtId("home-root"),
                    1,
                ),
            )
        val hotspots =
            MtHotspots.compute(placed) { id ->
                mtFindNode(document, id)
            }
        assertEquals(2, hotspots.size)
        assertTrue(hotspots[0].isNavigation)
        assertFalse(hotspots[1].isNavigation)
        assertEquals("saveForm", hotspots[1].label)
    }
}
