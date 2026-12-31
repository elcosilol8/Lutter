package dev.rotalex.lutter.codegen.multitarget.reactweb

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtScreen

/**
 * Storybook CSF3 stories for generated screens and components, with
 * argTypes from params, dark-theme and long-content variants, and a
 * router decorator when the tree navigates.
 */
internal object RwStories {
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
     * argTypes object literal.
     */
    fun argTypes(
        params: List<MtParam>,
        actions: List<String>,
    ): String {
        if (params.isEmpty() && actions.isEmpty()) return "{}"
        val builder = StringBuilder()
        builder.append("{\n")
        for (param in params) {
            builder.append("    ").append(RwNames.identifier(param.name))
            builder.append(": { control: '").append(controlFor(param))
            builder.append("' },\n")
        }
        for (action in actions) {
            builder.append("    ").append(RwNames.callbackProp(action))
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
                RwNames.identifier(param.name) + ": " +
                    RwGeneratedTests.sampleValue(param)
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
                        RwFormat.stringLiteral(
                            "A considerably longer " + RwNames.humanize(param.name) +
                                " value that wraps across several lines on narrow viewports",
                        )
                    } else {
                        RwGeneratedTests.sampleValue(param)
                    }
                RwNames.identifier(param.name) + ": " + value
            }
        if (entries.isEmpty()) return "{}"
        return "{ " + entries.joinToString(", ") + " }"
    }

    /**
     * Story file for a reusable component.
     */
    fun componentStory(component: MtComponent): String {
        val name = RwNames.pascal(component.name)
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
        val name = RwNames.screenComponent(screen.name)
        return storyFile(
            componentName = name,
            importPath = "../screens/$name",
            title = "Screens/" + RwNames.humanize(screen.name),
            root = screen.root,
            params = emptyList(),
            description = "Stories for screen " + screen.name + ".",
        )
    }

    /**
     * Shared story assembly.
     */
    fun storyFile(
        componentName: String,
        importPath: String,
        title: String,
        root: MtNode,
        params: List<MtParam>,
        description: String,
    ): String {
        val actions = RwImports.referencedActions(root)
        val router = RwImports.usesNavigation(root)
        val builder = StringBuilder()
        builder.append(RwFormat.fileHeader(description))
        builder.append("\n\n")
        builder.append("import type { Meta, StoryObj } from '@storybook/react';\n")
        if (router) {
            builder.append("import { MemoryRouter } from 'react-router-dom';\n")
        }
        builder.append("\n")
        builder.append("import ").append(componentName)
        builder.append(" from '").append(importPath).append("';\n\n")
        builder.append("const meta: Meta<typeof ").append(componentName)
        builder.append("> = {\n")
        builder.append("  title: ").append(RwFormat.stringLiteral(title)).append(",\n")
        builder.append("  component: ").append(componentName).append(",\n")
        builder.append("  tags: ['autodocs'],\n")
        builder.append("  argTypes: ").append(argTypes(params, actions)).append(",\n")
        if (router) {
            builder.append("  decorators: [\n")
            builder.append("    (Story) => (\n")
            builder.append("      <MemoryRouter>\n")
            builder.append("        <Story />\n")
            builder.append("      </MemoryRouter>\n")
            builder.append("    ),\n")
            builder.append("  ],\n")
        }
        builder.append("};\n\n")
        builder.append("export default meta;\n\n")
        builder.append("type Story = StoryObj<typeof ").append(componentName)
        builder.append(">;\n\n")
        builder.append("export const Default: Story = {\n")
        builder.append("  args: ").append(sampleArgs(params)).append(",\n")
        builder.append("};\n\n")
        builder.append("export const Dark: Story = {\n")
        builder.append("  args: ").append(sampleArgs(params)).append(",\n")
        builder.append("  globals: { theme: 'dark' },\n")
        builder.append("};\n")
        if (params.any { it.type.trim().lowercase() in setOf("string", "text") }) {
            builder.append("\nexport const LongContent: Story = {\n")
            builder.append("  args: ").append(longContentArgs(params)).append(",\n")
            builder.append("};\n")
        }
        return builder.toString()
    }

    /**
     * Storybook main configuration for the Vite builder.
     */
    fun storybookMain(): String {
        val builder = StringBuilder()
        builder.append(RwFormat.fileHeader("Storybook configuration."))
        builder.append("\n\n")
        builder.append("import type { StorybookConfig } from '@storybook/react-vite';\n\n")
        builder.append("const config: StorybookConfig = {\n")
        builder.append("  stories: ['../src/stories/**/*.stories.@(ts|tsx)'],\n")
        builder.append("  addons: [\n")
        builder.append("    '@storybook/addon-essentials',\n")
        builder.append("    '@storybook/addon-a11y',\n")
        builder.append("  ],\n")
        builder.append("  framework: {\n")
        builder.append("    name: '@storybook/react-vite',\n")
        builder.append("    options: {},\n")
        builder.append("  },\n")
        builder.append("};\n\n")
        builder.append("export default config;\n")
        return builder.toString()
    }

    /**
     * Storybook preview importing the theme and toggling data-theme.
     */
    fun storybookPreview(): String {
        val builder = StringBuilder()
        builder.append(RwFormat.fileHeader("Storybook preview."))
        builder.append("\n\n")
        builder.append("import type { Preview } from '@storybook/react';\n\n")
        builder.append("import '../src/theme/theme.css';\n\n")
        builder.append("const preview: Preview = {\n")
        builder.append("  globalTypes: {\n")
        builder.append("    theme: {\n")
        builder.append("      description: 'Color theme',\n")
        builder.append("      toolbar: {\n")
        builder.append("        title: 'Theme',\n")
        builder.append("        items: ['light', 'dark'],\n")
        builder.append("        dynamicTitle: true,\n")
        builder.append("      },\n")
        builder.append("    },\n")
        builder.append("  },\n")
        builder.append("  decorators: [\n")
        builder.append("    (Story, context) => {\n")
        builder.append("      document.documentElement.dataset.theme =\n")
        builder.append("        context.globals.theme === 'dark' ? 'dark' : 'light';\n")
        builder.append("      return <Story />;\n")
        builder.append("    },\n")
        builder.append("  ],\n")
        builder.append("};\n\n")
        builder.append("export default preview;\n")
        return builder.toString()
    }
}
