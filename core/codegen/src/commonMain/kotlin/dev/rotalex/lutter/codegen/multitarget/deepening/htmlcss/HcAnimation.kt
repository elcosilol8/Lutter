package dev.rotalex.lutter.codegen.multitarget.deepening.htmlcss

import dev.rotalex.lutter.model.multitarget.MtNode

/** CSS animation, transition and view-transition generation. */
public object HcAnimation {
    /** Easing curve for an IR easing name. */
    public fun easing(raw: String): String =
        when (raw) {
            "linear" -> "linear"
            "easeIn" -> "cubic-bezier(0.42, 0, 1, 1)"
            "easeOut" -> "cubic-bezier(0, 0, 0.58, 1)"
            "easeInOut" -> "cubic-bezier(0.42, 0, 0.58, 1)"
            "emphasized" -> "cubic-bezier(0.2, 0, 0, 1)"
            "emphasizedDecelerate" -> "cubic-bezier(0.05, 0.7, 0.1, 1)"
            "emphasizedAccelerate" -> "cubic-bezier(0.3, 0, 0.8, 0.15)"
            "standard" -> "cubic-bezier(0.2, 0, 0, 1)"
            "spring" -> "cubic-bezier(0.34, 1.56, 0.64, 1)"
            else -> "ease"
        }

    /** Transition declaration for animated props of a node. */
    public fun transitionDecl(node: MtNode): HcDecl? {
        val duration = HcProps.num(node, "animationDuration", 0.0)
        if (duration <= 0.0) return null
        val properties = HcProps.text(node, "animatedProperties", "opacity, transform")
        val curve = easing(HcProps.text(node, "easing", "standard"))
        val delay = HcProps.num(node, "animationDelay", 0.0)
        val value =
            properties.split(',').joinToString(", ") { property ->
                property.trim() + " " + HcValues.duration(duration) + " " + curve +
                    if (delay > 0.0) " " + HcValues.duration(delay) else ""
            }
        return HcDecl("transition", value)
    }

    /** Keyframes stylesheet for the built-in entrance animations. */
    public fun keyframesCss(options: HcOptions): String {
        val prefix = options.classPrefix
        val lines = mutableListOf<String>()
        lines += "@keyframes " + prefix + "-fade-in {"
        lines += "  from { opacity: 0; }"
        lines += "  to { opacity: 1; }"
        lines += "}"
        lines += "@keyframes " + prefix + "-slide-up {"
        lines += "  from { opacity: 0; transform: translateY(16px); }"
        lines += "  to { opacity: 1; transform: translateY(0); }"
        lines += "}"
        lines += "@keyframes " + prefix + "-scale-in {"
        lines += "  from { opacity: 0; transform: scale(0.92); }"
        lines += "  to { opacity: 1; transform: scale(1); }"
        lines += "}"
        lines += "@keyframes " + prefix + "-spin {"
        lines += "  to { transform: rotate(360deg); }"
        lines += "}"
        lines += "@keyframes " + prefix + "-pulse {"
        lines += "  0%, 100% { opacity: 1; }"
        lines += "  50% { opacity: 0.45; }"
        lines += "}"
        lines += "@keyframes " + prefix + "-shimmer {"
        lines += "  from { background-position: -200% 0; }"
        lines += "  to { background-position: 200% 0; }"
        lines += "}"
        lines += "." + prefix + "-animate-fade-in {"
        lines += "  animation: " + prefix + "-fade-in 240ms " + easing("emphasizedDecelerate") + " both;"
        lines += "}"
        lines += "." + prefix + "-animate-slide-up {"
        lines += "  animation: " + prefix + "-slide-up 320ms " + easing("emphasizedDecelerate") + " both;"
        lines += "}"
        lines += "." + prefix + "-animate-scale-in {"
        lines += "  animation: " + prefix + "-scale-in 240ms " + easing("emphasized") + " both;"
        lines += "}"
        lines += "." + prefix + "-progress.is-circular {"
        lines += "  width: 18px;"
        lines += "  height: 18px;"
        lines += "  border-radius: 50%;"
        lines += "  border: 2px solid currentColor;"
        lines += "  border-top-color: transparent;"
        lines += "  animation: " + prefix + "-spin 800ms linear infinite;"
        lines += "}"
        return lines.joinToString("\n") + "\n"
    }

    /** Entrance animation class for a node animation prop. */
    public fun entranceClass(
        node: MtNode,
        options: HcOptions,
    ): String? {
        val animation = HcProps.text(node, "enterAnimation")
        if (animation.isBlank()) return null
        return options.classPrefix + "-animate-" + HcNames.kebab(animation)
    }

    /** View transition name declaration for shared element transitions. */
    public fun viewTransitionDecl(node: MtNode): HcDecl? {
        val name = HcProps.text(node, "transitionName")
        if (name.isBlank()) return null
        return HcDecl("view-transition-name", HcEscape.cssIdent(HcNames.kebab(name)))
    }

    /** Scroll-driven animation rules for reveal-on-scroll nodes. */
    public fun scrollDrivenCss(options: HcOptions): String {
        val prefix = options.classPrefix
        val lines = mutableListOf<String>()
        lines += "@supports (animation-timeline: view()) {"
        lines += "  ." + prefix + "-reveal {"
        lines += "    animation: " + prefix + "-slide-up linear both;"
        lines += "    animation-timeline: view();"
        lines += "    animation-range: entry 0% entry 40%;"
        lines += "  }"
        lines += "}"
        return lines.joinToString("\n") + "\n"
    }
}
