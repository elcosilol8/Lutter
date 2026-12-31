package dev.rotalex.lutter.codegen.multitarget.flutter

/**
 * Responsive layout support generated into every project:
 * `lib/theme/responsive.dart` with Material window size class breakpoints,
 * a builder that picks a layout per size class, and adaptive padding and
 * column count helpers screens can adopt incrementally.
 *
 * Breakpoints follow the Material 3 window size classes: compact below
 * 600dp, medium from 600dp, expanded from 840dp, large from 1200dp and
 * extra large from 1600dp.
 */
public object FlutterResponsive {
    /** File path of the generated responsive helpers. */
    public const val RESPONSIVE_PATH: String = "lib/theme/responsive.dart"

    /**
     * One window size class breakpoint.
     */
    public data class Breakpoint(
        val name: String,
        val minWidth: Double,
    )

    /**
     * Material 3 window size classes in ascending order.
     */
    public val breakpoints: List<Breakpoint> =
        listOf(
            Breakpoint("compact", 0.0),
            Breakpoint("medium", 600.0),
            Breakpoint("expanded", 840.0),
            Breakpoint("large", 1200.0),
            Breakpoint("extraLarge", 1600.0),
        )

    /**
     * Size class name for a width in logical pixels.
     */
    public fun sizeClassForWidth(width: Double): String =
        breakpoints.lastOrNull { width >= it.minWidth }?.name ?: "compact"

    /**
     * Adaptive page padding for a width: 16dp compact, 24dp medium, 32dp
     * expanded and above.
     */
    public fun pagePaddingForWidth(width: Double): Double =
        when {
            width < 600.0 -> 16.0
            width < 840.0 -> 24.0
            else -> 32.0
        }

    /**
     * Suggested grid column count for a width.
     */
    public fun gridColumnsForWidth(width: Double): Int =
        when {
            width < 600.0 -> 2
            width < 840.0 -> 3
            width < 1200.0 -> 4
            else -> 6
        }

    /**
     * Generates `responsive.dart`.
     */
    public fun generate(): String {
        val writer = DartWriter()
        writer.line("import 'package:flutter/widgets.dart';")
        writer.line()
        writer.doc(
            "Responsive helpers based on the Material 3 window size classes. " +
                "Use ResponsiveBuilder to pick a layout per size class and the " +
                "BuildContext extension for one-off checks.",
        )
        writer.braced("abstract final class Breakpoints") {
            for (breakpoint in breakpoints) {
                doc("Minimum width of the ${breakpoint.name} size class.")
                line(
                    "static const double ${breakpoint.name} = " +
                        "${DartLiteral.number(breakpoint.minWidth)};",
                )
                line()
            }
            doc("Adaptive page padding for a window [width].")
            braced("static double pagePadding(double width)") {
                line("if (width < medium) return 16.0;")
                line("if (width < expanded) return 24.0;")
                line("return 32.0;")
            }
            line()
            doc("Suggested grid column count for a window [width].")
            braced("static int gridColumns(double width)") {
                line("if (width < medium) return 2;")
                line("if (width < expanded) return 3;")
                line("if (width < large) return 4;")
                line("return 6;")
            }
        }
        writer.line()
        writer.doc("Window size class of the current window.")
        writer.braced("enum WindowSizeClass") {
            for (breakpoint in breakpoints) {
                line("${breakpoint.name},")
            }
        }
        writer.line()
        writer.doc(
            "Builds [compact] below the medium breakpoint, [medium] below the " +
                "expanded breakpoint when provided, and [expanded] otherwise.",
        )
        writer.braced("class ResponsiveBuilder extends StatelessWidget") {
            line("const ResponsiveBuilder({")
            writer.indented {
                line("super.key,")
                line("required this.compact,")
                line("this.medium,")
                line("required this.expanded,")
            }
            line("});")
            line()
            doc("Layout for compact windows.")
            line("final WidgetBuilder compact;")
            line()
            doc("Layout for medium windows, falling back to [expanded].")
            line("final WidgetBuilder? medium;")
            line()
            doc("Layout for expanded and larger windows.")
            line("final WidgetBuilder expanded;")
            line()
            line("@override")
            writer.braced("Widget build(BuildContext context)") {
                line("final width = MediaQuery.sizeOf(context).width;")
                line("if (width < Breakpoints.medium) return compact(context);")
                line("if (width < Breakpoints.expanded && medium != null) {")
                line("  return medium!(context);")
                line("}")
                line("return expanded(context);")
            }
        }
        writer.line()
        writer.doc("Convenience accessors for the current window size class.")
        writer.braced("extension ResponsiveContext on BuildContext") {
            doc("Current window width in logical pixels.")
            line("double get windowWidth => MediaQuery.sizeOf(this).width;")
            line()
            doc("Current window size class.")
            braced("WindowSizeClass get sizeClass") {
                line("final width = windowWidth;")
                line("if (width >= Breakpoints.extraLarge) {")
                line("  return WindowSizeClass.extraLarge;")
                line("}")
                line("if (width >= Breakpoints.large) return WindowSizeClass.large;")
                line("if (width >= Breakpoints.expanded) {")
                line("  return WindowSizeClass.expanded;")
                line("}")
                line("if (width >= Breakpoints.medium) return WindowSizeClass.medium;")
                line("return WindowSizeClass.compact;")
            }
            line()
            doc("True on compact windows, typically phones in portrait.")
            line("bool get isCompact => sizeClass == WindowSizeClass.compact;")
            line()
            doc("True on expanded or larger windows.")
            line(
                "bool get isExpanded => " +
                    "sizeClass.index >= WindowSizeClass.expanded.index;",
            )
            line()
            doc("Adaptive page padding for the current window.")
            line("double get pagePadding => Breakpoints.pagePadding(windowWidth);")
        }
        return writer.build()
    }
}
