package dev.rotalex.lutter.codegen.multitarget.reactnative

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtScreen

/**
 * Storybook stories for generated screens and components.
 *
 * Each story file declares typed meta with argTypes derived from
 * component params, a default story with sample args, and variants for
 * dark theme and long content where the tree contains text.
 */
internal object RnStories {
    /**
     * Storybook control type for a parameter.
     */
    fun controlFor(param: MtParam): String {
        val type = param.type.trim().lowercase()
        return when {
            type in setOf("bool", "boolean") -> {
                "boolean"
            }

            type in setOf("int", "integer", "long", "double", "float", "number") -> {
                "number"
            }

            type == "color" -> {
                "color"
            }

            type.startsWith("list") || type.endsWith("[]") -> {
                "object"
            }

            type.startsWith("map") -> {
                "object"
            }

            type.contains("->") -> {
                "action"
            }

            else -> {
                "text"
            }
        }
    }

    /**
     * argTypes object literal for params and actions.
     */
    fun argTypes(
        params: List<MtParam>,
        actions: List<String>,
    ): String {
        if (params.isEmpty() && actions.isEmpty()) return "{}"
        val builder = StringBuilder()
        builder.append("{\n")
        for (param in params) {
            val name = RnNames.identifier(param.name)
            builder.append("    ").append(name).append(": { control: '")
            builder.append(controlFor(param)).append("' },\n")
        }
        for (action in actions) {
            builder.append("    ").append(RnNames.callbackProp(action))
            builder.append(": { action: '").append(action).append("' },\n")
        }
        builder.append("  }")
        return builder.toString()
    }

    /**
     * Sample args object literal.
     */
    fun sampleArgs(params: List<MtParam>): String {
        val entries =
            params.map { param ->
                RnNames.identifier(param.name) + ": " +
                    RnGeneratedTests.sampleValue(param)
            }
        if (entries.isEmpty()) return "{}"
        return "{ " + entries.joinToString(", ") + " }"
    }

    /**
     * Long-content args stretching text params.
     */
    fun longContentArgs(params: List<MtParam>): String {
        val entries =
            params.map { param ->
                val type = param.type.trim().lowercase()
                val value =
                    if (type in setOf("string", "text")) {
                        RnFormat.stringLiteral(
                            "A considerably longer " + RnNames.humanize(param.name) +
                                " value that wraps across several lines on narrow screens",
                        )
                    } else {
                        RnGeneratedTests.sampleValue(param)
                    }
                RnNames.identifier(param.name) + ": " + value
            }
        if (entries.isEmpty()) return "{}"
        return "{ " + entries.joinToString(", ") + " }"
    }

    /**
     * Whether a tree contains visible text worth a long-content story.
     */
    fun hasText(root: MtNode): Boolean = RnGeneratedTests.visibleTexts(root).isNotEmpty()

    /**
     * Story file for a reusable component.
     */
    fun componentStory(component: MtComponent): String {
        val name = RnNames.pascal(component.name)
        return storyFile(
            componentName = name,
            importPath = "../components/$name",
            title = "Components/$name",
            root = component.root,
            params = component.params,
            description = "Stories for component " + component.name + ".",
        )
    }

    /**
     * Story file for a screen.
     */
    fun screenStory(screen: MtScreen): String {
        val name = RnNames.screenComponent(screen.name)
        return storyFile(
            componentName = name,
            importPath = "../screens/$name",
            title = "Screens/" + RnNames.humanize(screen.name),
            root = screen.root,
            params = emptyList(),
            description = "Stories for screen " + screen.name + ".",
        )
    }

    /**
     * Shared story file assembly.
     */
    fun storyFile(
        componentName: String,
        importPath: String,
        title: String,
        root: MtNode,
        params: List<MtParam>,
        description: String,
    ): String {
        val actions = RnImports.referencedActions(root)
        val builder = StringBuilder()
        builder.append(RnFormat.fileHeader(description))
        builder.append("\n\n")
        builder.append("import type { Meta, StoryObj } from '@storybook/react-native';\n\n")
        builder.append("import ").append(componentName)
        builder.append(" from '").append(importPath).append("';\n")
        builder.append("import { ThemeProvider } from '../theme/theme';\n\n")
        builder.append("const meta: Meta<typeof ").append(componentName)
        builder.append("> = {\n")
        builder.append("  title: ").append(RnFormat.stringLiteral(title)).append(",\n")
        builder.append("  component: ").append(componentName).append(",\n")
        builder.append("  argTypes: ").append(argTypes(params, actions)).append(",\n")
        builder.append("  decorators: [\n")
        builder.append("    (Story) => (\n")
        builder.append("      <ThemeProvider>\n")
        builder.append("        <Story />\n")
        builder.append("      </ThemeProvider>\n")
        builder.append("    ),\n")
        builder.append("  ],\n")
        builder.append("};\n\n")
        builder.append("export default meta;\n\n")
        builder.append("type Story = StoryObj<typeof ").append(componentName)
        builder.append(">;\n\n")
        builder.append("export const Default: Story = {\n")
        builder.append("  args: ").append(sampleArgs(params)).append(",\n")
        builder.append("};\n\n")
        builder.append("export const Dark: Story = {\n")
        builder.append("  args: ").append(sampleArgs(params)).append(",\n")
        builder.append("  decorators: [\n")
        builder.append("    (Story) => (\n")
        builder.append("      <ThemeProvider forceDark>\n")
        builder.append("        <Story />\n")
        builder.append("      </ThemeProvider>\n")
        builder.append("    ),\n")
        builder.append("  ],\n")
        builder.append("};\n")
        if (hasText(root) &&
            params.any {
                it.type.trim().lowercase() in setOf("string", "text")
            }
        ) {
            builder.append("\nexport const LongContent: Story = {\n")
            builder.append("  args: ").append(longContentArgs(params)).append(",\n")
            builder.append("};\n")
        }
        return builder.toString()
    }

    /**
     * Storybook main configuration.
     */
    fun storybookMain(document: MtDocument): String {
        val builder = StringBuilder()
        builder.append("module.exports = {\n")
        builder.append("  stories: ['../stories/**/*.stories.@(ts|tsx)'],\n")
        builder.append("  addons: [\n")
        builder.append("    '@storybook/addon-ondevice-controls',\n")
        builder.append("    '@storybook/addon-ondevice-actions',\n")
        builder.append("  ],\n")
        builder.append("};\n")
        return builder.toString()
    }

    /**
     * Storybook preview with theme decorator.
     */
    fun storybookPreview(): String {
        val builder = StringBuilder()
        builder.append(RnFormat.fileHeader("Storybook preview."))
        builder.append("\n\n")
        builder.append("import type { Preview } from '@storybook/react-native';\n\n")
        builder.append("import { ThemeProvider } from '../theme/theme';\n\n")
        builder.append("const preview: Preview = {\n")
        builder.append("  decorators: [\n")
        builder.append("    (Story) => (\n")
        builder.append("      <ThemeProvider>\n")
        builder.append("        <Story />\n")
        builder.append("      </ThemeProvider>\n")
        builder.append("    ),\n")
        builder.append("  ],\n")
        builder.append("};\n\n")
        builder.append("export default preview;\n")
        return builder.toString()
    }
}
