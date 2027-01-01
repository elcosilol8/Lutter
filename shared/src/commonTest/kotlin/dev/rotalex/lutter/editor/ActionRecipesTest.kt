package dev.rotalex.lutter.editor

import dev.rotalex.lutter.builtins.compose.BuiltinEngine
import dev.rotalex.lutter.model.action.ActionStep
import dev.rotalex.lutter.model.doc.Page
import dev.rotalex.lutter.model.doc.ParamDecl
import dev.rotalex.lutter.model.doc.StateDecl
import dev.rotalex.lutter.model.expr.Expr
import dev.rotalex.lutter.model.expr.PropertyValue
import dev.rotalex.lutter.model.ids.ActionId
import dev.rotalex.lutter.model.ids.NodeId
import dev.rotalex.lutter.model.ids.PageId
import dev.rotalex.lutter.model.ids.ParamName
import dev.rotalex.lutter.model.ids.PropertyKey
import dev.rotalex.lutter.model.ids.StateId
import dev.rotalex.lutter.model.type.RefKind
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.Value
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * The quick-link recipes: plain words in, an ordinary step out.
 *
 * The catalog case walks the installed schema rather than a list kept here, so a recipe
 * naming an action the engine does not declare fails the day it is written. The rest pin
 * the exact step each recipe spells — action id and argument keys — because that spelling
 * is the contract with the builtin specs, and a recipe that drifted from it would insert
 * a step the analysis refuses.
 */
class ActionRecipesTest {
    @Test
    fun `every recipe names an action the installed schema declares`() {
        val installed =
            BuiltinEngine
                .schema()
                .actions
                .all()
                .map { it.id }
                .toSet()

        assertEquals(actionRecipes, availableRecipes(installed))
        for (recipe in actionRecipes) {
            assertTrue(recipe.title.isNotBlank(), "a recipe with no plain-words title: ${recipe.kind}")
            assertTrue(recipe.description.isNotBlank(), "a recipe with no description: ${recipe.kind}")
        }
    }

    @Test
    fun `a recipe whose action is not installed is not offered`() {
        val offered = availableRecipes(setOf(ActionId("ui.showDialog"), ActionId("nav.back")))

        assertEquals(listOf(RecipeKind.ShowDialog, RecipeKind.GoBack), offered.map { it.kind })
        assertEquals(emptyList(), availableRecipes(emptySet()))
    }

    @Test
    fun `show a dialog spells the dialog action with its heading and message`() {
        val result =
            buildRecipeStep(
                RecipeDraft(RecipeKind.ShowDialog, title = "  Saved  ", message = "Your work is safe."),
                pages = emptyList(),
                states = emptyList(),
            )

        val ready = assertIs<RecipeResult.Ready>(result)
        assertEquals(
            ActionStep(
                action = ActionId("ui.showDialog"),
                args =
                    mapOf(
                        PropertyKey("title") to PropertyValue.Const(Value.Str("Saved")),
                        PropertyKey("message") to PropertyValue.Const(Value.Str("Your work is safe.")),
                    ),
            ),
            ready.step,
        )
    }

    @Test
    fun `show a sheet spells the bottom sheet action with its heading and message`() {
        val result =
            buildRecipeStep(
                RecipeDraft(RecipeKind.ShowBottomSheet, title = "Options", message = "Pick one."),
                pages = emptyList(),
                states = emptyList(),
            )

        val ready = assertIs<RecipeResult.Ready>(result)
        assertEquals(ActionId("ui.showBottomSheet"), ready.step.action)
        assertEquals(PropertyValue.Const(Value.Str("Options")), ready.step.args[PropertyKey("title")])
        assertEquals(PropertyValue.Const(Value.Str("Pick one.")), ready.step.args[PropertyKey("message")])
    }

    @Test
    fun `a dialog without words is refused in plain words, not inserted empty`() {
        val noHeading =
            buildRecipeStep(
                RecipeDraft(RecipeKind.ShowDialog, message = "Hello."),
                pages = emptyList(),
                states = emptyList(),
            )
        val noMessage =
            buildRecipeStep(
                RecipeDraft(RecipeKind.ShowDialog, title = "Hello"),
                pages = emptyList(),
                states = emptyList(),
            )
        val blankMessage =
            buildRecipeStep(
                RecipeDraft(RecipeKind.ShowMessage, message = "   "),
                pages = emptyList(),
                states = emptyList(),
            )

        assertEquals("Type a heading for it first.", assertIs<RecipeResult.Invalid>(noHeading).message)
        assertEquals(
            "Type the message it should show first.",
            assertIs<RecipeResult.Invalid>(noMessage).message,
        )
        assertEquals(
            "Type the message it should show first.",
            assertIs<RecipeResult.Invalid>(blankMessage).message,
        )
    }

    @Test
    fun `show a message spells the snackbar action`() {
        val result =
            buildRecipeStep(
                RecipeDraft(RecipeKind.ShowMessage, message = "Done!"),
                pages = emptyList(),
                states = emptyList(),
            )

        val ready = assertIs<RecipeResult.Ready>(result)
        assertEquals(
            ActionStep(
                action = ActionId("ui.showSnackbar"),
                args = mapOf(PropertyKey("message") to PropertyValue.Const(Value.Str("Done!"))),
            ),
            ready.step,
        )
    }

    @Test
    fun `go to page names the chosen page by reference`() {
        val result =
            buildRecipeStep(
                RecipeDraft(RecipeKind.GoToPage, page = PROFILE),
                pages = listOf(HOME_PAGE, PROFILE_PAGE),
                states = emptyList(),
            )

        val ready = assertIs<RecipeResult.Ready>(result)
        assertEquals(
            ActionStep(
                action = ActionId("nav.navigate"),
                args =
                    mapOf(
                        PropertyKey("page") to PropertyValue.Const(Value.Ref(RefKind.Page, PROFILE.value)),
                    ),
            ),
            ready.step,
        )
        assertEquals("Go to Profile", ready.summary)
    }

    @Test
    fun `go to page refuses no choice, a vanished page and a page that needs extra information`() {
        val pages = listOf(HOME_PAGE, DETAIL_PAGE)

        val noChoice = buildRecipeStep(RecipeDraft(RecipeKind.GoToPage), pages, emptyList())
        val vanished =
            buildRecipeStep(
                RecipeDraft(RecipeKind.GoToPage, page = PageId("p_gone")),
                pages,
                emptyList(),
            )
        val needsInfo =
            buildRecipeStep(
                RecipeDraft(RecipeKind.GoToPage, page = DETAIL),
                pages,
                emptyList(),
            )

        assertEquals("Choose the page it should open first.", assertIs<RecipeResult.Invalid>(noChoice).message)
        assertTrue(assertIs<RecipeResult.Invalid>(vanished).message.contains("no longer in this app"))
        assertTrue(assertIs<RecipeResult.Invalid>(needsInfo).message.contains("'Detail' needs extra information"))
    }

    @Test
    fun `go back needs nothing filled in`() {
        val result = buildRecipeStep(RecipeDraft(RecipeKind.GoBack), emptyList(), emptyList())

        val ready = assertIs<RecipeResult.Ready>(result)
        assertEquals(ActionStep(ActionId("nav.back")), ready.step)
    }

    @Test
    fun `change a value writes plain words without quotes into a words value`() {
        val result =
            buildRecipeStep(
                RecipeDraft(RecipeKind.ChangeValue, state = GREETING, valueText = "Hello there"),
                pages = emptyList(),
                states = listOf(GREETING_DECL),
            )

        val ready = assertIs<RecipeResult.Ready>(result)
        assertEquals(
            ActionStep(
                action = ActionId("state.set"),
                args =
                    mapOf(
                        PropertyKey("target") to stateReference(GREETING),
                        PropertyKey("value") to PropertyValue.Const(Value.Str("Hello there")),
                    ),
            ),
            ready.step,
        )
    }

    @Test
    fun `change a value reads the typed text against the declared kind`() {
        val states = listOf(COUNT_DECL, RATIO_DECL, LIKED_DECL, GAP_DECL)

        assertEquals(
            PropertyValue.Const(Value.Int32(3)),
            changedValue(states, COUNT, "3"),
        )
        assertEquals(
            PropertyValue.Const(Value.Float64(2.5)),
            changedValue(states, RATIO, "2.5"),
        )
        assertEquals(
            PropertyValue.Const(Value.Bool(true)),
            changedValue(states, LIKED, "on"),
        )
        assertEquals(
            PropertyValue.Const(Value.Bool(false)),
            changedValue(states, LIKED, "off"),
        )
        assertEquals(
            PropertyValue.Const(Value.Dp(16f)),
            changedValue(states, GAP, "16"),
        )
    }

    @Test
    fun `change a value refuses text that does not fit the chosen value`() {
        val states = listOf(COUNT_DECL, LIKED_DECL, ITEMS_DECL)

        val wordsIntoCount =
            buildRecipeStep(
                RecipeDraft(RecipeKind.ChangeValue, state = COUNT, valueText = "three"),
                pages = emptyList(),
                states = states,
            )
        val numberIntoLiked =
            buildRecipeStep(
                RecipeDraft(RecipeKind.ChangeValue, state = LIKED, valueText = "3"),
                pages = emptyList(),
                states = states,
            )
        val intoList =
            buildRecipeStep(
                RecipeDraft(RecipeKind.ChangeValue, state = ITEMS, valueText = "one"),
                pages = emptyList(),
                states = states,
            )
        val noChoice =
            buildRecipeStep(
                RecipeDraft(RecipeKind.ChangeValue, valueText = "3"),
                pages = emptyList(),
                states = states,
            )

        assertTrue(assertIs<RecipeResult.Invalid>(wordsIntoCount).message.contains("holds a whole number"))
        assertTrue(assertIs<RecipeResult.Invalid>(numberIntoLiked).message.contains("is on or off"))
        assertTrue(assertIs<RecipeResult.Invalid>(intoList).message.contains("cannot be set from here yet"))
        assertEquals(
            "Choose which value it should change first.",
            assertIs<RecipeResult.Invalid>(noChoice).message,
        )
    }

    @Test
    fun `flip on off names the chosen on off value and nothing else`() {
        val result =
            buildRecipeStep(
                RecipeDraft(RecipeKind.FlipOnOff, state = LIKED),
                pages = emptyList(),
                states = listOf(LIKED_DECL, COUNT_DECL),
            )

        val ready = assertIs<RecipeResult.Ready>(result)
        assertEquals(
            ActionStep(
                action = ActionId("state.toggle"),
                args = mapOf(PropertyKey("target") to stateReference(LIKED)),
            ),
            ready.step,
        )
    }

    @Test
    fun `flip on off refuses a value that is not on off`() {
        val result =
            buildRecipeStep(
                RecipeDraft(RecipeKind.FlipOnOff, state = COUNT),
                pages = emptyList(),
                states = listOf(LIKED_DECL, COUNT_DECL),
            )

        assertTrue(assertIs<RecipeResult.Invalid>(result).message.contains("not an on/off value"))
    }

    @Test
    fun `only writable values are offered, and flip offers only on off ones`() {
        val states = listOf(GREETING_DECL, LIKED_DECL, DERIVED_DECL)

        assertEquals(
            listOf(GREETING, LIKED),
            recipeStates(RecipeKind.ChangeValue, states).map { it.id },
        )
        assertEquals(
            listOf(LIKED),
            recipeStates(RecipeKind.FlipOnOff, states).map { it.id },
        )
        assertEquals(emptyList(), recipeStates(RecipeKind.ShowDialog, states))
    }

    @Test
    fun `a worked out value cannot be changed even when named directly`() {
        val result =
            buildRecipeStep(
                RecipeDraft(RecipeKind.ChangeValue, state = DERIVED, valueText = "3"),
                pages = emptyList(),
                states = listOf(DERIVED_DECL),
            )

        assertTrue(assertIs<RecipeResult.Invalid>(result).message.contains("cannot be changed from here"))
    }

    @Test
    fun `events and value hints are said in plain words`() {
        assertEquals("this is tapped", recipeEventLabel("onClick"))
        assertEquals("the value changes", recipeEventLabel("onValueChange"))
        assertEquals("onCustomThing", recipeEventLabel("onCustomThing"))
        assertEquals("Type a whole number, like 3.", recipeValueHint(COUNT_DECL))
        assertEquals("Type on or off.", recipeValueHint(LIKED_DECL))
        assertEquals("Type the new words.", recipeValueHint(GREETING_DECL))
    }

    /** The `value` argument a change recipe spells for [state] from [text], asserting it is ready. */
    private fun changedValue(
        states: List<StateDecl>,
        state: StateId,
        text: String,
    ): PropertyValue? {
        val result =
            buildRecipeStep(
                RecipeDraft(RecipeKind.ChangeValue, state = state, valueText = text),
                pages = emptyList(),
                states = states,
            )
        return assertIs<RecipeResult.Ready>(result).step.args[PropertyKey("value")]
    }

    private companion object {
        val HOME: PageId = PageId("p_home")
        val PROFILE: PageId = PageId("p_profile")
        val DETAIL: PageId = PageId("p_detail")

        val HOME_PAGE: Page = Page(id = HOME, name = "Home", route = "home", root = NodeId("n_home"))
        val PROFILE_PAGE: Page = Page(id = PROFILE, name = "Profile", route = "profile", root = NodeId("n_profile"))
        val DETAIL_PAGE: Page =
            Page(
                id = DETAIL,
                name = "Detail",
                route = "detail",
                params = listOf(ParamDecl(ParamName("id"), TypeRef.Str, required = true)),
                root = NodeId("n_detail"),
            )

        val GREETING: StateId = StateId("s_greeting")
        val COUNT: StateId = StateId("s_count")
        val RATIO: StateId = StateId("s_ratio")
        val LIKED: StateId = StateId("s_liked")
        val GAP: StateId = StateId("s_gap")
        val ITEMS: StateId = StateId("s_items")
        val DERIVED: StateId = StateId("s_derived")

        val GREETING_DECL: StateDecl = StateDecl(GREETING, "greeting", TypeRef.Str, Value.Str("Hi"))
        val COUNT_DECL: StateDecl = StateDecl(COUNT, "count", TypeRef.Int32, Value.Int32(0))
        val RATIO_DECL: StateDecl = StateDecl(RATIO, "ratio", TypeRef.Float64, Value.Float64(1.0))
        val LIKED_DECL: StateDecl = StateDecl(LIKED, "liked", TypeRef.Bool, Value.Bool(false))
        val GAP_DECL: StateDecl = StateDecl(GAP, "gap", TypeRef.Dp, Value.Dp(8f))
        val ITEMS_DECL: StateDecl = StateDecl(ITEMS, "items", TypeRef.ListOf(TypeRef.Str))
        val DERIVED_DECL: StateDecl =
            StateDecl(
                DERIVED,
                "doubled",
                TypeRef.Int32,
                derived = Expr.Const(Value.Int32(2)),
            )
    }
}
