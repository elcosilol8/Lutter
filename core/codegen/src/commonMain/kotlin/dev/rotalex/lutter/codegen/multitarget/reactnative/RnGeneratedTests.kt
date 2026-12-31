package dev.rotalex.lutter.codegen.multitarget.reactnative

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Jest and React Native Testing Library tests generated alongside the
 * screens and components, so a generated project arrives with a smoke
 * suite covering visible text, labels, placeholders and press actions.
 */
internal object RnGeneratedTests {
    /**
     * Sample prop value for a declared parameter type.
     */
    fun sampleValue(param: MtParam): String {
        param.default?.let { return RnValue.expr(it) }
        val type = param.type.trim().lowercase()
        return when {
            type.startsWith("list") || type.endsWith("[]") -> {
                "[]"
            }

            type.startsWith("map") -> {
                "{}"
            }

            type.contains("->") || type in setOf("callback", "action", "handler") -> {
                "jest.fn()"
            }

            type in setOf("int", "integer", "long", "double", "float", "number") -> {
                "1"
            }

            type in setOf("bool", "boolean") -> {
                "true"
            }

            type == "color" -> {
                "'#6750A4'"
            }

            else -> {
                RnFormat.stringLiteral("Sample " + RnNames.humanize(param.name))
            }
        }
    }

    /**
     * JSX props for rendering a component in a test.
     */
    fun sampleProps(
        params: List<MtParam>,
        actions: List<String>,
    ): String {
        val parts = mutableListOf<String>()
        for (param in params) {
            if (param.required || param.default == null) {
                parts += RnNames.identifier(param.name) + "={" + sampleValue(param) + "}"
            }
        }
        for (action in actions) {
            parts += RnNames.callbackProp(action) + "={jest.fn()}"
        }
        return if (parts.isEmpty()) "" else " " + parts.joinToString(" ")
    }

    /**
     * Visible literal texts in a tree, in document order.
     */
    fun visibleTexts(root: MtNode): List<String> {
        val texts = mutableListOf<String>()
        for (node in RnImports.walk(root)) {
            when (node.kind) {
                "Text", "Button", "Chip", "Badge", "ListItem", "TopBar" -> {
                    val value = RnValue.nodeText(node, "text", "label", "title")
                    if (value.isNotEmpty() && value !in texts) texts += value
                }

                "Tabs" -> {
                    val labels =
                        (node.prop("tabs") as? MtValue.ListValue)?.items
                            ?: (node.prop("items") as? MtValue.ListValue)?.items
                            ?: emptyList()
                    for (label in labels) {
                        val value = RnValue.textOrNull(label)
                        if (!value.isNullOrEmpty() && value !in texts) texts += value
                    }
                }
            }
        }
        return texts
    }

    /**
     * Accessibility labels in a tree.
     */
    fun accessibilityLabels(root: MtNode): List<String> {
        val labels = mutableListOf<String>()
        for (node in RnImports.walk(root)) {
            val label = RnValue.nodeText(node, "contentDescription")
            if (label.isNotEmpty() && label !in labels) labels += label
        }
        return labels
    }

    /**
     * Placeholders of text fields in a tree.
     */
    fun placeholders(root: MtNode): List<String> {
        val result = mutableListOf<String>()
        for (node in RnImports.walk(root)) {
            if (node.kind == "TextField") {
                val placeholder = RnValue.nodeText(node, "placeholder")
                if (placeholder.isNotEmpty() && placeholder !in result) {
                    result += placeholder
                }
            }
        }
        return result
    }

    /**
     * Pressable labels paired with their action names.
     */
    fun pressableActions(root: MtNode): List<Pair<String, String>> {
        val result = mutableListOf<Pair<String, String>>()
        for (node in RnImports.walk(root)) {
            if (node.kind !in setOf("Button", "Chip", "Fab", "ListItem", "Card")) {
                continue
            }
            val action = RnValue.textOrNull(node.prop("onClick")) ?: continue
            val label = RnAccessibility.labelFor(node)
            if (label.isNotEmpty()) result += label to action
        }
        return result.distinct()
    }

    /**
     * Test file for one screen.
     */
    fun screenTest(
        document: MtDocument,
        screen: MtScreen,
    ): String {
        val component = RnNames.screenComponent(screen.name)
        return testFile(
            componentName = component,
            importPath = "../screens/$component",
            root = screen.root,
            params = emptyList(),
            description = "Screen " + screen.name + " smoke tests.",
        )
    }

    /**
     * Test file for one reusable component.
     */
    fun componentTest(component: MtComponent): String {
        val name = RnNames.pascal(component.name)
        return testFile(
            componentName = name,
            importPath = "../components/$name",
            root = component.root,
            params = component.params,
            description = "Component " + component.name + " smoke tests.",
        )
    }

    /**
     * Shared test file assembly.
     */
    fun testFile(
        componentName: String,
        importPath: String,
        root: MtNode,
        params: List<MtParam>,
        description: String,
    ): String {
        val actions = RnImports.referencedActions(root)
        val texts = visibleTexts(root)
        val labels = accessibilityLabels(root)
        val placeholders = placeholders(root)
        val pressables = pressableActions(root)
        val builder = StringBuilder()
        builder.append(RnFormat.fileHeader(description))
        builder.append("\n\n")
        builder.append("import { fireEvent, render, screen } from ")
        builder.append("'@testing-library/react-native';\n\n")
        builder.append("import ").append(componentName)
        builder.append(" from '").append(importPath).append("';\n\n")
        builder.append("describe('").append(componentName).append("', () => {\n")
        builder.append("  it('renders without crashing', () => {\n")
        builder.append("    render(<").append(componentName)
        builder.append(sampleProps(params, actions)).append(" />);\n")
        builder.append("  });\n")
        for (text in texts) {
            builder.append("\n  it('shows ").append(escapeTestName(text))
            builder.append("', () => {\n")
            builder.append("    render(<").append(componentName)
            builder.append(sampleProps(params, actions)).append(" />);\n")
            builder.append("    expect(screen.getByText(")
            builder.append(RnFormat.stringLiteral(text)).append(")).toBeTruthy();\n")
            builder.append("  });\n")
        }
        for (label in labels) {
            builder.append("\n  it('exposes label ").append(escapeTestName(label))
            builder.append("', () => {\n")
            builder.append("    render(<").append(componentName)
            builder.append(sampleProps(params, actions)).append(" />);\n")
            builder.append("    expect(screen.getByLabelText(")
            builder.append(RnFormat.stringLiteral(label)).append(")).toBeTruthy();\n")
            builder.append("  });\n")
        }
        for (placeholder in placeholders) {
            builder.append("\n  it('shows placeholder ")
            builder.append(escapeTestName(placeholder)).append("', () => {\n")
            builder.append("    render(<").append(componentName)
            builder.append(sampleProps(params, actions)).append(" />);\n")
            builder.append("    expect(screen.getByPlaceholderText(")
            builder.append(RnFormat.stringLiteral(placeholder))
            builder.append(")).toBeTruthy();\n")
            builder.append("  });\n")
        }
        for ((label, action) in pressables) {
            val callback = RnNames.callbackProp(action)
            builder.append("\n  it('calls ").append(callback)
            builder.append(" when ").append(escapeTestName(label))
            builder.append(" is pressed', () => {\n")
            builder.append("    const ").append(callback).append(" = jest.fn();\n")
            builder.append("    render(<").append(componentName)
            builder.append(samplePropsWithCallback(params, actions, callback))
            builder.append(" />);\n")
            builder.append("    fireEvent.press(screen.getByText(")
            builder.append(RnFormat.stringLiteral(label)).append("));\n")
            builder.append("    expect(").append(callback)
            builder.append(").toHaveBeenCalledTimes(1);\n")
            builder.append("  });\n")
        }
        builder.append("});\n")
        return builder.toString()
    }

    /**
     * Sample props with one callback bound to a named mock.
     */
    fun samplePropsWithCallback(
        params: List<MtParam>,
        actions: List<String>,
        callback: String,
    ): String {
        val parts = mutableListOf<String>()
        for (param in params) {
            if (param.required || param.default == null) {
                parts += RnNames.identifier(param.name) + "={" + sampleValue(param) + "}"
            }
        }
        for (action in actions) {
            val prop = RnNames.callbackProp(action)
            parts +=
                if (prop == callback) {
                    prop + "={" + callback + "}"
                } else {
                    prop + "={jest.fn()}"
                }
        }
        return if (parts.isEmpty()) "" else " " + parts.joinToString(" ")
    }

    /**
     * Escapes a test name for a single-quoted string.
     */
    fun escapeTestName(raw: String): String = RnFormat.escapeSingleQuoted(raw).replace("\n", " ")

    /**
     * Jest configuration file content.
     */
    fun jestConfig(): String =
        """
            |module.exports = {
            |  preset: 'react-native',
            |  transformIgnorePatterns: [
            |    'node_modules/(?!(react-native|@react-native|@react-navigation)/)',
            |  ],
            |  setupFilesAfterEnv: ['<rootDir>/jest.setup.js'],
            |};
        """.trimMargin() + "\n"

    /**
     * Jest setup mocking native modules the generated code touches.
     */
    fun jestSetup(document: MtDocument): String {
        val kinds =
            (
                document.screens.map { it.root } +
                    document.components.map { it.root }
            ).flatMap { RnImports.walk(it) }
                .map { it.kind }
                .toSet()
        val builder = StringBuilder()
        builder.append("jest.mock('react-native-safe-area-context', () => {\n")
        builder.append("  const React = require('react');\n")
        builder.append("  return {\n")
        builder.append("    SafeAreaView: ({ children }) => ")
        builder.append("React.createElement(React.Fragment, null, children),\n")
        builder.append("    SafeAreaProvider: ({ children }) => ")
        builder.append("React.createElement(React.Fragment, null, children),\n")
        builder.append("    useSafeAreaInsets: () => ")
        builder.append("({ top: 0, bottom: 0, left: 0, right: 0 }),\n")
        builder.append("  };\n")
        builder.append("});\n")
        if ("Icon" in kinds || "Fab" in kinds) {
            builder.append("\njest.mock('react-native-vector-icons/MaterialIcons', () => {\n")
            builder.append("  const React = require('react');\n")
            builder.append("  const { Text } = require('react-native');\n")
            builder.append("  return ({ name }) => React.createElement(Text, null, name);\n")
            builder.append("});\n")
        }
        if ("Slider" in kinds) {
            builder.append("\njest.mock('@react-native-community/slider', () => {\n")
            builder.append("  const React = require('react');\n")
            builder.append("  const { View } = require('react-native');\n")
            builder.append("  return (props) => React.createElement(View, props);\n")
            builder.append("});\n")
        }
        return builder.toString()
    }
}
