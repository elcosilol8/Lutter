package dev.rotalex.lutter.builtins.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.rotalex.lutter.builtins.FocusableModifier
import dev.rotalex.lutter.builtins.SelectableModifier
import dev.rotalex.lutter.builtins.TestTagModifier
import dev.rotalex.lutter.builtins.ToggleableModifier
import dev.rotalex.lutter.runtime.ModifierApplier
import dev.rotalex.lutter.runtime.ResolvedArgs
import dev.rotalex.lutter.runtime.ScopeBag
import dev.rotalex.lutter.runtime.reader

/**
 * The press affordance: ripple, semantics and hit region.
 *
 * The empty lambda is the whole handler question — actions arrive with events, and a node
 * that takes presses is already tappable before it does anything.
 */
internal object ClickableApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.clickable { }
}

/**
 * The selection affordance: ripple, semantics and hit region, drawn selected or not.
 *
 * The empty lambda is [ClickableApplier]'s inert handler on the selection axis: the state
 * draws, and the press that would change it arrives with events.
 */
internal object SelectableApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val selected = args.reader()[SelectableModifier.selected] ?: return modifier
        return modifier.selectable(selected = selected) { }
    }
}

/** The toggle affordance, [SelectableApplier]'s shape on the toggle axis. */
internal object ToggleableApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val value = args.reader()[ToggleableModifier.value] ?: return modifier
        return modifier.toggleable(value = value) { }
    }
}

/** Focus lands here unless the document turned it off, which is Compose's own default. */
internal object FocusableApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.focusable(enabled = args.reader()[FocusableModifier.enabled] ?: true)
}

/** The tag applies only when written; an unnamed node stays unnamed. */
internal object TestTagApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier {
        val tag = args.reader()[TestTagModifier.tag] ?: return modifier
        return modifier.testTag(tag)
    }
}

/** The group is unconditional: the spec carries no arguments to read. */
internal object SelectableGroupApplier : ModifierApplier {
    override fun apply(
        modifier: Modifier,
        args: ResolvedArgs,
        scopes: ScopeBag,
    ): Modifier = modifier.selectableGroup()
}
