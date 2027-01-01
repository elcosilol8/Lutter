package dev.rotalex.lutter.codegen.multitarget.reactweb

import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtScreen

/**
 * Vitest and Testing Library tests generated alongside screens and
 * components, querying by role, label and text the way users and
 * assistive technology perceive the page.
 */
internal object RwGeneratedTests {
    /**
     * Sample prop value for a declared parameter type.
     */
    fun sampleValue(param: MtParam): String {
        param.default?.let { return RwValue.expr(it) }
        val type = param.type.trim().lowercase()
        return when {
            type.startsWith("list") || type.endsWith("[]") -> {
                "[]"
            }

            type.startsWith("map") -> {
                "{}"
            }

            type.contains("->") || type in setOf("callback", "action", "handler") -> {
                "vi.fn()"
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
                RwFormat.stringLiteral("Sample " + RwNames.humanize(param.name))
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
                parts += RwNames.identifier(param.name) + "={" + sampleValue(param) + "}"
            }
        }
        for (action in actions) {
            parts += RwNames.callbackProp(action) + "={vi.fn()}"
        }
        return if (parts.isEmpty()) "" else " " + parts.joinToString(" ")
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
                parts += RwNames.identifier(param.name) + "={" + sampleValue(param) + "}"
            }
        }
        for (action in actions) {
            val prop = RwNames.callbackProp(action)
            parts +=
                if (prop == callback) {
                    prop + "={" + callback + "}"
                } else {
                    prop + "={vi.fn()}"
                }
        }
        return if (parts.isEmpty()) "" else " " + parts.joinToString(" ")
    }

    /**
     * Heading texts in a tree.
     */
    fun headings(root: MtNode): List<String> {
        val result = mutableListOf<String>()
        for (node in RwImports.walk(root)) {
            val isHeading =
                node.kind == "TopBar" ||
                    (
                        node.kind == "Text" &&
                            RwAccessibility.headingElement(node).startsWith("h")
                    )
            if (!isHeading) continue
            val value = RwValue.nodeText(node, "title", "text", "label")
            if (value.isNotEmpty() && value !in result) result += value
        }
        return result
    }

    /**
     * Button labels paired with action names.
     */
    fun buttons(root: MtNode): List<Pair<String, String?>> {
        val result = mutableListOf<Pair<String, String?>>()
        for (node in RwImports.walk(root)) {
            if (node.kind !in setOf("Button", "Chip", "Fab")) continue
            val label = RwAccessibility.labelFor(node)
            if (label.isEmpty()) continue
            val action = RwValue.textOrNull(node.prop("onClick"))
            result += label to action
        }
        return result.distinct()
    }

    /**
     * Form field labels in a tree.
     */
    fun fieldLabels(root: MtNode): List<String> {
        val result = mutableListOf<String>()
        for (node in RwImports.walk(root)) {
            if (node.kind !in setOf("TextField", "Checkbox", "Slider", "Switch")) {
                continue
            }
            val label = RwValue.nodeText(node, "label", "title")
            if (label.isNotEmpty() && label !in result) result += label
        }
        return result
    }

    /**
     * Image alt texts in a tree.
     */
    fun imageAlts(root: MtNode): List<String> {
        val result = mutableListOf<String>()
        for (node in RwImports.walk(root)) {
            if (node.kind != "Image" && node.kind != "Avatar") continue
            val alt = RwAccessibility.altFor(node)
            if (alt.isNotEmpty() && alt !in result) result += alt
        }
        return result
    }

    /**
     * Whether a tree needs a router wrapper in tests.
     */
    fun needsRouter(root: MtNode): Boolean = RwImports.usesNavigation(root)

    /**
     * Test file for one screen.
     */
    fun screenTest(screen: MtScreen): String {
        val component = RwNames.screenComponent(screen.name)
        return testFile(
            componentName = component,
            importPath = "../" + component,
            root = screen.root,
            params = emptyList(),
            description = "Screen " + screen.name + " smoke tests.",
        )
    }

    /**
     * Test file for one reusable component.
     */
    fun componentTest(component: MtComponent): String {
        val name = RwNames.pascal(component.name)
        return testFile(
            componentName = name,
            importPath = "../" + name,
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
        val actions = RwImports.referencedActions(root)
        val router = needsRouter(root)
        val builder = StringBuilder()
        builder.append(RwFormat.fileHeader(description))
        builder.append("\n\n")
        builder.append("import { render, screen } from '@testing-library/react';\n")
        builder.append("import userEvent from '@testing-library/user-event';\n")
        builder.append("import { describe, expect, it, vi } from 'vitest';\n")
        if (router) {
            builder.append("import { MemoryRouter } from 'react-router-dom';\n")
        }
        builder.append("\n")
        builder.append("import ").append(componentName)
        builder.append(" from '").append(importPath).append("';\n\n")
        builder.append(renderHelper(componentName, params, actions, router))
        builder.append("\n")
        builder.append("describe('").append(componentName).append("', () => {\n")
        builder.append("  it('renders without crashing', () => {\n")
        builder.append("    renderComponent();\n")
        builder.append("  });\n")
        for (heading in headings(root)) {
            builder.append("\n  it('shows heading ").append(escapeTestName(heading))
            builder.append("', () => {\n")
            builder.append("    renderComponent();\n")
            builder.append("    expect(screen.getByRole('heading', { name: ")
            builder.append(RwFormat.stringLiteral(heading))
            builder.append(" })).toBeTruthy();\n")
            builder.append("  });\n")
        }
        for (label in fieldLabels(root)) {
            builder.append("\n  it('labels the ").append(escapeTestName(label))
            builder.append(" field', () => {\n")
            builder.append("    renderComponent();\n")
            builder.append("    expect(screen.getByLabelText(")
            builder.append(RwFormat.stringLiteral(label)).append(")).toBeTruthy();\n")
            builder.append("  });\n")
        }
        for (alt in imageAlts(root)) {
            builder.append("\n  it('describes image ").append(escapeTestName(alt))
            builder.append("', () => {\n")
            builder.append("    renderComponent();\n")
            builder.append("    expect(screen.getByAltText(")
            builder.append(RwFormat.stringLiteral(alt)).append(")).toBeTruthy();\n")
            builder.append("  });\n")
        }
        for ((label, action) in buttons(root)) {
            if (action == null) {
                builder.append("\n  it('shows button ").append(escapeTestName(label))
                builder.append("', () => {\n")
                builder.append("    renderComponent();\n")
                builder.append("    expect(screen.getByRole('button', { name: ")
                builder.append(RwFormat.stringLiteral(label))
                builder.append(" })).toBeTruthy();\n")
                builder.append("  });\n")
            } else {
                val callback = RwNames.callbackProp(action)
                builder.append("\n  it('calls ").append(callback)
                builder.append(" when ").append(escapeTestName(label))
                builder.append(" is clicked', async () => {\n")
                builder.append("    const user = userEvent.setup();\n")
                builder.append("    const ").append(callback).append(" = vi.fn();\n")
                builder.append("    renderComponent({ ").append(callback)
                builder.append(" });\n")
                builder.append("    await user.click(screen.getByRole('button', { name: ")
                builder.append(RwFormat.stringLiteral(label)).append(" }));\n")
                builder.append("    expect(").append(callback)
                builder.append(").toHaveBeenCalledTimes(1);\n")
                builder.append("  });\n")
            }
        }
        builder.append("});\n")
        return builder.toString()
    }

    /**
     * Render helper with sample props and optional router wrapper.
     */
    fun renderHelper(
        componentName: String,
        params: List<MtParam>,
        actions: List<String>,
        router: Boolean,
    ): String {
        val builder = StringBuilder()
        builder.append("function renderComponent(overrides: Record<string, unknown> = {}) {\n")
        builder.append("  const element = (\n")
        builder.append("    <").append(componentName)
        builder.append(sampleProps(params, actions))
        builder.append(" {...overrides} />\n")
        builder.append("  );\n")
        if (router) {
            builder.append("  return render(<MemoryRouter>{element}</MemoryRouter>);\n")
        } else {
            builder.append("  return render(element);\n")
        }
        builder.append("}\n")
        return builder.toString()
    }

    /**
     * Escapes a test name.
     */
    fun escapeTestName(raw: String): String = RwFormat.escapeSingleQuoted(raw).replace("\n", " ")

    /**
     * Vitest setup importing jest-dom matchers.
     */
    fun vitestSetup(): String =
        RwFormat.fileHeader("Vitest setup.") + "\n\n" +
            "import '@testing-library/jest-dom/vitest';\n"
}
