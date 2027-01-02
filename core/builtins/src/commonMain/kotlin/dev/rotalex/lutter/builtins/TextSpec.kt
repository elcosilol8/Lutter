package dev.rotalex.lutter.builtins

import dev.rotalex.lutter.model.doc.ResourceKind
import dev.rotalex.lutter.model.doc.TokenName
import dev.rotalex.lutter.model.ids.ComponentType
import dev.rotalex.lutter.model.type.TokenKind
import dev.rotalex.lutter.model.type.TypeRef
import dev.rotalex.lutter.model.value.ColorArgb
import dev.rotalex.lutter.schema.component.Category
import dev.rotalex.lutter.schema.component.ComponentSpec
import dev.rotalex.lutter.schema.component.EditorHints
import dev.rotalex.lutter.schema.component.EmitCase
import dev.rotalex.lutter.schema.component.KotlinSymbol
import dev.rotalex.lutter.schema.component.Positional
import dev.rotalex.lutter.schema.component.PropertySpec
import dev.rotalex.lutter.schema.component.ValueEmit
import dev.rotalex.lutter.schema.component.componentSpec
import dev.rotalex.lutter.schema.component.prop

/**
 * The `m3.Text` spec, worked example transcribed.
 *
 * Handles stay on the object so the spec and its renderer read the same keys.
 */
public object TextSpec {
    /**
     * The text, as a literal or as a reference to a `String` resource.
     *
     * A literal is the common spelling and the one the palette fills. The other is
     * `Value.Ref(kind = Resource, id)`: naming [ResourceKind.String] here is what makes
     * analysis accept a resource reference where the type says `Str`, the same declaration
     * `m3.Image`'s `source` carries for [ResourceKind.Image]. The runtime answers it through
     * `ResourceProvider.stringFor` for the environment's locale, which is that member's
     * first production caller. Required, so a Text always says something.
     */
    public val text: PropertySpec<String> =
        prop(
            "text",
            TypeRef.Str,
            required = true,
            resourceKind = ResourceKind.String,
            editor = EditorHints.Text(multiline = true),
        )

    /** A literal colour override; tokens stay on [style]. */
    public val color: PropertySpec<ColorArgb?> =
        prop("color", TypeRef.Nullable(TypeRef.Color), editor = EditorHints.Color())

    /** A typography token from the selected theme. */
    public val style: PropertySpec<TokenName?> =
        prop("style", TypeRef.Nullable(TypeRef.Token(TokenKind.Typography)), editor = EditorHints.TokenPicker)

    /** A font resource override; absent or unresolved draws the style's family. */
    public val fontFamily: PropertySpec<String> =
        prop("fontFamily", TypeRef.Str, resourceKind = ResourceKind.Font, editor = EditorHints.ResourcePicker)

    /** Text size in sp. */
    public val fontSize: PropertySpec<Float?> =
        prop(
            "fontSize",
            TypeRef.Nullable(TypeRef.Sp),
            editor =
                EditorHints.Numeric(
                    min = 8.0,
                    max = 72.0,
                    step = 1.0,
                    slider = true,
                    unit = EditorHints.Numeric.Unit.Sp,
                ),
        )

    /** How heavy the text draws. */
    public val fontWeight: PropertySpec<String> = choiceProp("fontWeight", FontWeightSpec.Type)

    /** Where text sits inside its box. */
    public val textAlign: PropertySpec<String> = choiceProp("textAlign", TextAlignSpec.Type)

    /** What happens when text does not fit. */
    public val overflow: PropertySpec<String> = choiceProp("overflow", TextOverflowSpec.Type)

    /** Most lines before overflowing. */
    public val maxLines: PropertySpec<Int?> = intProp("maxLines", max = 20.0)

    /** Fewest lines the box reserves. */
    public val minLines: PropertySpec<Int?> = intProp("minLines", max = 20.0)

    /** Whether text wraps at soft breaks. */
    public val softWrap: PropertySpec<Boolean> = boolProp("softWrap", default = true)

    /** Extra space between letters, in sp. */
    public val letterSpacing: PropertySpec<Float?> =
        prop(
            "letterSpacing",
            TypeRef.Nullable(TypeRef.Sp),
            editor = EditorHints.Numeric(min = 0.0, max = 8.0, step = 0.1, unit = EditorHints.Numeric.Unit.Sp),
        )

    /** Line height in sp. */
    public val lineHeight: PropertySpec<Float?> =
        prop(
            "lineHeight",
            TypeRef.Nullable(TypeRef.Sp),
            editor = EditorHints.Numeric(min = 8.0, max = 96.0, step = 1.0, unit = EditorHints.Numeric.Unit.Sp),
        )

    /** Spell the text as annotated text instead of a plain string. */
    public val asAnnotated: PropertySpec<Boolean> = boolProp("asAnnotated", default = false)

    /** The spec renderers, validation and codegen share. */
    public val spec: ComponentSpec =
        componentSpec(ComponentType("m3.Text"), version = 1) {
            metadata(displayName = "Text", category = Category.Basic)
            property(text)
            property(color)
            property(style)
            property(fontFamily)
            property(fontSize)
            property(fontWeight)
            property(textAlign)
            property(overflow)
            property(maxLines)
            property(minLines)
            property(softWrap)
            property(letterSpacing)
            property(lineHeight)
            property(asAnnotated)
            composeCall(KotlinSymbol("androidx.compose.material3", "Text")) {
                param(
                    "text",
                    from = listOf(text.key, asAnnotated.key),
                    emit =
                        ValueEmit.Cases(
                            listOf(
                                EmitCase(
                                    setOf(text.key, asAnnotated.key),
                                    "AnnotatedString({text})",
                                    listOf(
                                        KotlinSymbol(
                                            "androidx.compose.ui.text",
                                            "AnnotatedString",
                                        ),
                                    ),
                                ),
                                EmitCase(setOf(text.key), "{text}"),
                            ),
                        ),
                    positional = Positional.WhenSole,
                )
                param("color", from = color)
                param("style", from = style)
                param("fontFamily", from = fontFamily, emit = ValueEmit.Resource)
                param("fontSize", from = fontSize)
                param("fontWeight", from = fontWeight)
                param("textAlign", from = textAlign)
                param("overflow", from = overflow)
                param("maxLines", from = maxLines)
                param("minLines", from = minLines)
                param("softWrap", from = softWrap)
                param("letterSpacing", from = letterSpacing)
                param("lineHeight", from = lineHeight)
            }
        }
}
