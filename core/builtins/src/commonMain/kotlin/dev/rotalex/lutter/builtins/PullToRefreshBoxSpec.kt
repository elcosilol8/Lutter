package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.ids.EventKey
import dev.rotalex.lutter.model.ids.SlotName
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.schema.component.Cardinality
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.EventSpec
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.LambdaTarget
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.SlotSpec
import dev.rotalex.lutter.schema.component.componentSpec
import dev.rotalex.lutter.schema.component.prop

/**
 * The `m3.PullToRefreshBox` spec: pull the content down to ask for a refresh.
 *
 * The refreshing flag is the document's, the pull is an event — the split every input spec
 * makes. Material's `PullToRefreshState` stays its default in both backends: it only
 * animates the indicator, and the document's [isRefreshing] is what decides. The callee is
 * experimental, so the binding declares the opt-in the generated function must carry.
 */
public object PullToRefreshBoxSpec {
    /** Whether a refresh is running. Required: the indicator draws from it. */
    public val isRefreshing: PropertySpec<Boolean> =
        prop("isRefreshing", TypeRef.Bool, required = true, editor = EditorHints.Toggle)

    /** The pull past the threshold. No argument: Material's `onRefresh` carries none. */
    public val onRefresh: EventSpec = EventSpec(EventKey("onRefresh"), emptyList())

    /** The scrollable body the pull drags; no receiver. */
    public val content: SlotSpec = SlotSpec(SlotName("content"), Cardinality.Many)

    /** Where the content sits in the box. */
    public val contentAlignment: PropertySpec<String> = choiceProp("contentAlignment", AlignmentSpec.Type)

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.PullToRefreshBox"), version = 1) {
            metadata(
                displayName = "Pull to refresh",
                category = Category.Layout,
                description = "Pull the content down to refresh it, with Material's indicator.",
                keywords = listOf("pull", "refresh", "swipe", "reload"),
            )
            property(isRefreshing)
            property(contentAlignment)
            event(onRefresh)
            slot(content)
            composeCall(
                KotlinSymbol("androidx.compose.material3.pulltorefresh", "PullToRefreshBox"),
            ) {
                param("isRefreshing", from = isRefreshing)
                event(onRefresh, param = "onRefresh")
                param("contentAlignment", from = contentAlignment)
                slot("content", LambdaTarget.Trailing)
                requiresOptIn(KotlinSymbol("androidx.compose.material3", "ExperimentalMaterial3Api"))
            }
        }
}
