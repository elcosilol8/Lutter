package dev.rotalex.lutter.codegen.multitarget.registry

import dev.rotalex.lutter.model.multitarget.MtBackend
import dev.rotalex.lutter.model.multitarget.MtComponent
import dev.rotalex.lutter.model.multitarget.MtDiagnostic
import dev.rotalex.lutter.model.multitarget.MtDocument
import dev.rotalex.lutter.model.multitarget.MtGeneratedFile
import dev.rotalex.lutter.model.multitarget.MtGenerationResult
import dev.rotalex.lutter.model.multitarget.MtId
import dev.rotalex.lutter.model.multitarget.MtNode
import dev.rotalex.lutter.model.multitarget.MtNodeKinds
import dev.rotalex.lutter.model.multitarget.MtParam
import dev.rotalex.lutter.model.multitarget.MtProp
import dev.rotalex.lutter.model.multitarget.MtResource
import dev.rotalex.lutter.model.multitarget.MtScreen
import dev.rotalex.lutter.model.multitarget.MtTarget
import dev.rotalex.lutter.model.multitarget.MtTheme
import dev.rotalex.lutter.model.multitarget.MtValue

/**
 * Shared documents and fake backends for registry tests.
 */
object RegistryFixtures {
    /**
     * Small well formed document with two screens, one component, theme
     * tokens, a binding, an action and a resource.
     */
    fun shopDocument(): MtDocument {
        val home =
            MtScreen(
                id = MtId("home"),
                name = "Home",
                route = "/home",
                root =
                    MtNode(
                        id = MtId("home-root"),
                        kind = MtNodeKinds.COLUMN,
                        props = listOf(MtProp("padding", MtValue.Number(16.0))),
                        children =
                            listOf(
                                MtNode(
                                    id = MtId("home-title"),
                                    kind = MtNodeKinds.TEXT,
                                    props =
                                        listOf(
                                            MtProp("text", MtValue.Text("Welcome to the shop")),
                                            MtProp("color", MtValue.TokenRef("color.primary")),
                                        ),
                                ),
                                MtNode(
                                    id = MtId("home-buy"),
                                    kind = MtNodeKinds.BUTTON,
                                    props =
                                        listOf(
                                            MtProp("label", MtValue.Text("Buy now")),
                                            MtProp("onClick", MtValue.Text("onBuy")),
                                            MtProp("route", MtValue.Text("/detail")),
                                        ),
                                ),
                                MtNode(
                                    id = MtId("home-card"),
                                    kind = MtNodeKinds.COMPONENT_INSTANCE,
                                    props =
                                        listOf(
                                            MtProp("component", MtValue.Text("PriceCard")),
                                            MtProp("title", MtValue.Text("Featured")),
                                        ),
                                ),
                            ),
                    ),
            )
        val detail =
            MtScreen(
                id = MtId("detail"),
                name = "Detail",
                route = "/detail",
                root =
                    MtNode(
                        id = MtId("detail-root"),
                        kind = MtNodeKinds.COLUMN,
                        children =
                            listOf(
                                MtNode(
                                    id = MtId("detail-name"),
                                    kind = MtNodeKinds.TEXT_FIELD,
                                    props =
                                        listOf(
                                            MtProp("label", MtValue.Text("Name")),
                                            MtProp("placeholder", MtValue.Text("Your name")),
                                            MtProp("value", MtValue.Binding("form.name")),
                                        ),
                                ),
                                MtNode(
                                    id = MtId("detail-toggle"),
                                    kind = MtNodeKinds.SWITCH,
                                    props =
                                        listOf(
                                            MtProp("label", MtValue.Text("Notifications")),
                                            MtProp("checked", MtValue.Bool(true)),
                                        ),
                                ),
                            ),
                    ),
            )
        return MtDocument(
            id = MtId("shop"),
            name = "Shop",
            schemaVersion = 1,
            screens = listOf(home, detail),
            theme =
                MtTheme(
                    name = "shop",
                    tokens =
                        mapOf(
                            "color.primary" to MtValue.Color(0xFF2255AAL),
                            "color.surface" to MtValue.Color(0xFFFFFFFFL),
                        ),
                ),
            components =
                listOf(
                    MtComponent(
                        id = MtId("price-card"),
                        name = "PriceCard",
                        root =
                            MtNode(
                                id = MtId("price-card-root"),
                                kind = MtNodeKinds.CARD,
                                children =
                                    listOf(
                                        MtNode(
                                            id = MtId("price-card-title"),
                                            kind = MtNodeKinds.TEXT,
                                            props = listOf(MtProp("text", MtValue.Binding("title"))),
                                        ),
                                    ),
                            ),
                        params =
                            listOf(
                                MtParam("title", "String", MtValue.Text("Price"), required = true),
                            ),
                    ),
                ),
            resources =
                listOf(
                    MtResource(MtId("app-name"), "string", "app_name", "Shop"),
                ),
        )
    }

    /**
     * Document with no screens, components or resources.
     */
    fun emptyDocument(): MtDocument = MtDocument(id = MtId("empty"), name = "Empty")

    /**
     * Backend returning fixed files, diagnostics and losses.
     */
    class FakeBackend(
        override val target: MtTarget,
        private val files: List<MtGeneratedFile>,
        private val diagnostics: List<MtDiagnostic> = emptyList(),
        private val losses: List<String> = emptyList(),
    ) : MtBackend {
        override fun generate(document: MtDocument): MtGenerationResult =
            MtGenerationResult(target, files, diagnostics, losses)
    }

    /**
     * Backend that always throws.
     */
    class ThrowingBackend(
        override val target: MtTarget,
    ) : MtBackend {
        override fun generate(document: MtDocument): MtGenerationResult =
            throw IllegalStateException("boom from " + target.slug)
    }

    /**
     * Backend whose output changes on every call, to break determinism.
     */
    class UnstableBackend(
        override val target: MtTarget,
    ) : MtBackend {
        private var calls: Int = 0

        override fun generate(document: MtDocument): MtGenerationResult {
            calls++
            return MtGenerationResult(
                target = target,
                files =
                    listOf(
                        MtGeneratedFile("out.txt", "stable line\ncall " + calls + "\n"),
                    ),
            )
        }
    }

    /**
     * Registry of fake backends, one per target, each emitting one file that
     * mentions every screen and kind of the shop document.
     */
    fun fakeRegistry(): MtBackendRegistry {
        val content =
            "Home Detail PriceCard Column Text Button ComponentInstance " +
                "TextField Switch Card color.primary onBuy form.name app_name /home /detail\n"
        return MtBackendRegistry.of(
            MtTarget.entries.map { target ->
                FakeBackend(
                    target = target,
                    files =
                        listOf(
                            MtGeneratedFile("src/" + target.slug + ".txt", content),
                        ),
                    losses = listOf("Shared loss about navigation"),
                )
            },
        )
    }
}
