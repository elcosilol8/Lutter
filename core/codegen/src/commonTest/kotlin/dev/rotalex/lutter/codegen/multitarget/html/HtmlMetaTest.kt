package dev.rotalex.lutter.codegen.multitarget.html

import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtValue
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Search metadata, sitemap and robots generation. */
class HtmlMetaTest {
    private fun document(privateScreen: Boolean = false): MtDocument =
        MtDocument(
            id = MtId("doc"),
            name = "Shop",
            screens =
                listOf(
                    MtScreen(
                        MtId("home"),
                        "Home",
                        MtNode(
                            MtId("root"),
                            "Column",
                            listOf(
                                MtProp("description", MtValue.Text("Buy things quickly and safely online today")),
                                MtProp("private", MtValue.Bool(privateScreen)),
                            ),
                            listOf(
                                MtNode(
                                    MtId("t"),
                                    "Text",
                                    listOf(MtProp("text", MtValue.Text("Welcome to the shop"))),
                                ),
                            ),
                        ),
                        route = "home",
                    ),
                ),
        )

    /** Description and social tags reach the head. */
    @Test
    fun metaTagsGolden() {
        val page =
            HtmlCssBackend()
                .generate(document())
                .files
                .first { it.path == "home.html" }
                .content
        assertContains(page, "<meta name=\"description\" content=\"Buy things quickly")
        assertContains(page, "<meta property=\"og:title\" content=\"Home\">")
        assertContains(page, "<meta property=\"og:type\" content=\"website\">")
        assertContains(page, "<meta name=\"twitter:card\" content=\"summary\">")
        assertContains(page, "<link rel=\"canonical\" href=\"home.html\">")
    }

    /** Private screens are noindexed and excluded from the sitemap. */
    @Test
    fun privateScreenHandling() {
        val result = HtmlCssBackend().generate(document(privateScreen = true))
        val page = result.files.first { it.path == "home.html" }.content
        assertContains(page, "noindex, nofollow")
        val sitemap = result.files.first { it.path == "sitemap.xml" }.content
        assertFalse(sitemap.contains("home.html"))
    }

    /** Sitemap and robots list public pages. */
    @Test
    fun sitemapAndRobots() {
        val result = HtmlCssBackend().generate(document())
        val sitemap = result.files.first { it.path == "sitemap.xml" }.content
        assertContains(sitemap, "<urlset")
        assertContains(sitemap, "<loc>home.html</loc>")
        val robots = result.files.first { it.path == "robots.txt" }.content
        assertContains(robots, "User-agent: *")
        assertContains(robots, "Sitemap: sitemap.xml")
    }

    /** Descriptions truncate on word boundaries. */
    @Test
    fun descriptionTruncation() {
        val long = "word ".repeat(60).trim()
        val truncated = HtmlMeta.truncate(long, 50)
        assertTrue(truncated.length <= 53)
        assertTrue(truncated.endsWith("..."))
        assertEquals("short", HtmlMeta.truncate("short", 50))
    }
}
