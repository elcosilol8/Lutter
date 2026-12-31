package dev.rotalex.lutter.codegen.multitarget

import dev.rotalex.lutter.codegen.multitarget.reactnative.ReactNativeBackend
import dev.rotalex.lutter.codegen.multitarget.reactnative.RnOptions
import dev.rotalex.lutter.codegen.multitarget.reactweb.ReactWebBackend
import dev.rotalex.lutter.codegen.multitarget.reactweb.RwOptions
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Tests for generated Storybook stories and accessibility audits.
 */
class RnRwStoriesAuditTest {
    /**
     * React Native stories carry meta, controls and variants.
     */
    @Test
    fun reactNativeStories() {
        val result =
            ReactNativeBackend().generate(
                RnRwTestFixtures.everyKindDocument(),
            )
        val paths = RnRwTestFixtures.paths(result)
        assertTrue("stories/HomeScreen.stories.tsx" in paths)
        assertTrue("stories/ProfileCard.stories.tsx" in paths)
        assertTrue(".storybook/main.js" in paths)
        assertTrue(".storybook/preview.tsx" in paths)
        val story =
            RnRwTestFixtures.fileContent(
                result,
                "stories/ProfileCard.stories.tsx",
            )
        assertTrue(story.contains("title: 'Components/ProfileCard'"))
        assertTrue(story.contains("title: { control: 'text' }"))
        assertTrue(story.contains("count: { control: 'number' }"))
        assertTrue(story.contains("export const Default: Story"))
        assertTrue(story.contains("export const Dark: Story"))
        assertTrue(story.contains("export const LongContent: Story"))
        assertTrue(story.contains("<ThemeProvider forceDark>"))
        val main = RnRwTestFixtures.fileContent(result, ".storybook/main.js")
        assertTrue(main.contains("stories/**/*.stories.@(ts|tsx)"))
        val packageJson = RnRwTestFixtures.fileContent(result, "package.json")
        assertTrue(packageJson.contains("@storybook/react-native"))
    }

    /**
     * React web stories use CSF3 with autodocs and theme globals.
     */
    @Test
    fun reactWebStories() {
        val result =
            ReactWebBackend().generate(
                RnRwTestFixtures.everyKindDocument(),
            )
        val paths = RnRwTestFixtures.paths(result)
        assertTrue("src/stories/HomeScreen.stories.tsx" in paths)
        assertTrue("src/stories/ProfileCard.stories.tsx" in paths)
        assertTrue(".storybook/main.ts" in paths)
        assertTrue(".storybook/preview.tsx" in paths)
        val story =
            RnRwTestFixtures.fileContent(
                result,
                "src/stories/ProfileCard.stories.tsx",
            )
        assertTrue(story.contains("from '@storybook/react'"))
        assertTrue(story.contains("tags: ['autodocs']"))
        assertTrue(story.contains("globals: { theme: 'dark' }"))
        assertTrue(story.contains("export const LongContent: Story"))
        val preview = RnRwTestFixtures.fileContent(result, ".storybook/preview.tsx")
        assertTrue(preview.contains("document.documentElement.dataset.theme"))
        assertTrue(preview.contains("theme.css"))
        val main = RnRwTestFixtures.fileContent(result, ".storybook/main.ts")
        assertTrue(main.contains("@storybook/addon-a11y"))
    }

    /**
     * Router screens get a MemoryRouter decorator in stories.
     */
    @Test
    fun reactWebStoryRouterDecorator() {
        val result =
            ReactWebBackend().generate(
                RnRwTestFixtures.multiScreenDocument(),
            )
        val story =
            RnRwTestFixtures.fileContent(
                result,
                "src/stories/HomeScreen.stories.tsx",
            )
        assertTrue(story.contains("MemoryRouter"))
    }

    /**
     * Stories can be disabled.
     */
    @Test
    fun storiesOptOut() {
        val document = RnRwTestFixtures.multiScreenDocument()
        val rn =
            ReactNativeBackend(RnOptions(includeStories = false))
                .generate(document)
        assertFalse(RnRwTestFixtures.paths(rn).any { it.contains("stories") })
        val rw =
            ReactWebBackend(RwOptions(includeStories = false))
                .generate(document)
        assertFalse(RnRwTestFixtures.paths(rw).any { it.contains("stories") })
    }

    /**
     * React Native audit lists roles, labels and issues.
     */
    @Test
    fun reactNativeAudit() {
        val root =
            RnRwTestFixtures.node(
                "root",
                "Column",
                children =
                    listOf(
                        RnRwTestFixtures.node(
                            "bare-image",
                            "Image",
                            RnRwTestFixtures.text("src", "https://example.com/x.png"),
                        ),
                        RnRwTestFixtures.everyKindNode("Button"),
                        RnRwTestFixtures.everyKindNode("Switch"),
                    ),
            )
        val result =
            ReactNativeBackend().generate(
                RnRwTestFixtures.document(root),
            )
        val audit = RnRwTestFixtures.fileContent(result, "ACCESSIBILITY.md")
        assertTrue(audit.contains("# Accessibility audit (React Native)"))
        assertTrue(audit.contains("image without contentDescription"))
        assertTrue(audit.contains("| `n-button` | Button | button | Save |"))
        assertTrue(audit.contains("Elements with issues:"))
    }

    /**
     * React web audit lists semantic elements and heading issues.
     */
    @Test
    fun reactWebAudit() {
        val root =
            RnRwTestFixtures.node(
                "root",
                "Column",
                children =
                    listOf(
                        RnRwTestFixtures.node(
                            "title",
                            "Text",
                            RnRwTestFixtures.text("text", "Title"),
                            RnRwTestFixtures.text("variant", "h1"),
                        ),
                        RnRwTestFixtures.node(
                            "deep",
                            "Text",
                            RnRwTestFixtures.text("text", "Deep"),
                            RnRwTestFixtures.text("variant", "h4"),
                        ),
                        RnRwTestFixtures.node(
                            "bare-image",
                            "Image",
                            RnRwTestFixtures.text("src", "x.png"),
                        ),
                    ),
            )
        val result =
            ReactWebBackend().generate(
                RnRwTestFixtures.document(root),
            )
        val audit = RnRwTestFixtures.fileContent(result, "ACCESSIBILITY.md")
        assertTrue(audit.contains("# Accessibility audit (React web)"))
        assertTrue(audit.contains("heading jumps from h1 to h4"))
        assertTrue(audit.contains("image without alt text"))
        assertTrue(audit.contains("<h1>"))
    }

    /**
     * Audit is suppressed together with the README.
     */
    @Test
    fun auditFollowsReadmeOption() {
        val document = RnRwTestFixtures.multiScreenDocument()
        val rn =
            ReactNativeBackend(RnOptions(includeReadme = false))
                .generate(document)
        assertFalse("ACCESSIBILITY.md" in RnRwTestFixtures.paths(rn))
        val rw =
            ReactWebBackend(RwOptions(includeReadme = false))
                .generate(document)
        assertFalse("ACCESSIBILITY.md" in RnRwTestFixtures.paths(rw))
    }
}
