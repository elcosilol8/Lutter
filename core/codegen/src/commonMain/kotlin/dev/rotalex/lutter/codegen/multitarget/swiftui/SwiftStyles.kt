package dev.rotalex.lutter.codegen.multitarget.swiftui

/**
 * Shared SwiftUI styles emitted as Styles.swift: a wrapping FlowLayout for
 * rows, a card view modifier, chip and primary button styles, and view
 * extensions for cards and minimum touch targets. All values read the
 * environment theme palette.
 */
public object SwiftStyles {
    /** Complete Styles.swift content. */
    public val stylesFile: String = """import SwiftUI

struct FlowLayout: Layout {
    var spacing: CGFloat = 8

    func sizeThatFits(proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) -> CGSize {
        let maxWidth = proposal.width ?? .infinity
        var x: CGFloat = 0
        var y: CGFloat = 0
        var rowHeight: CGFloat = 0
        var totalWidth: CGFloat = 0
        for subview in subviews {
            let size = subview.sizeThatFits(.unspecified)
            if x > 0 && x + size.width > maxWidth {
                totalWidth = max(totalWidth, x - spacing)
                x = 0
                y += rowHeight + spacing
                rowHeight = 0
            }
            x += size.width + spacing
            rowHeight = max(rowHeight, size.height)
        }
        totalWidth = max(totalWidth, x - spacing)
        let width = maxWidth.isFinite ? maxWidth : totalWidth
        return CGSize(width: width, height: y + rowHeight)
    }

    func placeSubviews(in bounds: CGRect, proposal: ProposedViewSize, subviews: Subviews, cache: inout ()) {
        var x = bounds.minX
        var y = bounds.minY
        var rowHeight: CGFloat = 0
        for subview in subviews {
            let size = subview.sizeThatFits(.unspecified)
            if x > bounds.minX && x + size.width > bounds.maxX {
                x = bounds.minX
                y += rowHeight + spacing
                rowHeight = 0
            }
            subview.place(
                at: CGPoint(x: x, y: y),
                anchor: .topLeading,
                proposal: ProposedViewSize(size)
            )
            x += size.width + spacing
            rowHeight = max(rowHeight, size.height)
        }
    }
}

struct MtCardModifier: ViewModifier {
    @Environment(\.mtTheme) private var theme
    var cornerRadius: CGFloat = Theme.radiusLarge
    var elevated: Bool = false

    func body(content: Content) -> some View {
        content
            .padding(Theme.spacingMd)
            .background(theme.surface, in: RoundedRectangle(cornerRadius: cornerRadius))
            .overlay(
                RoundedRectangle(cornerRadius: cornerRadius)
                    .stroke(theme.outlineVariant, lineWidth: elevated ? 0 : 1)
            )
            .shadow(
                color: Color.black.opacity(elevated ? 0.16 : 0),
                radius: elevated ? 8 : 0,
                x: 0,
                y: elevated ? 4 : 0
            )
    }
}

struct MtChipButtonStyle: ButtonStyle {
    @Environment(\.mtTheme) private var theme
    var selected: Bool = false

    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .padding(.horizontal, 14)
            .padding(.vertical, 8)
            .background(
                selected ? theme.secondaryContainer : theme.surface,
                in: Capsule()
            )
            .overlay(
                Capsule().stroke(
                    selected ? Color.clear : theme.outlineVariant,
                    lineWidth: 1
                )
            )
            .opacity(configuration.isPressed ? 0.75 : 1)
            .scaleEffect(configuration.isPressed ? 0.97 : 1)
            .animation(.easeOut(duration: 0.12), value: configuration.isPressed)
    }
}

struct MtPrimaryButtonStyle: ButtonStyle {
    @Environment(\.mtTheme) private var theme

    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(.headline)
            .padding(.horizontal, 24)
            .frame(minHeight: Theme.touchTarget)
            .background(theme.primary, in: Capsule())
            .foregroundStyle(theme.onPrimary)
            .opacity(configuration.isPressed ? 0.85 : 1)
            .scaleEffect(configuration.isPressed ? 0.98 : 1)
            .animation(.easeOut(duration: 0.12), value: configuration.isPressed)
    }
}

extension View {
    func mtCard(cornerRadius: CGFloat = Theme.radiusLarge, elevated: Bool = false) -> some View {
        modifier(MtCardModifier(cornerRadius: cornerRadius, elevated: elevated))
    }

    func mtTouchTarget() -> some View {
        frame(minWidth: Theme.touchTarget, minHeight: Theme.touchTarget)
            .contentShape(Rectangle())
    }
}
struct MtTextFieldModifier: ViewModifier {
    @Environment(\.mtTheme) private var theme
    var isError: Bool = false

    func body(content: Content) -> some View {
        content
            .padding(.horizontal, Theme.spacingMd)
            .frame(minHeight: 56)
            .background(theme.surface, in: RoundedRectangle(cornerRadius: Theme.radiusSmall))
            .overlay(
                RoundedRectangle(cornerRadius: Theme.radiusSmall)
                    .stroke(isError ? theme.error : theme.outline, lineWidth: 1)
            )
    }
}

struct MtSectionHeader: View {
    @Environment(\.mtTheme) private var theme
    let title: String

    var body: some View {
        Text(title)
            .font(.subheadline.weight(.semibold))
            .foregroundStyle(theme.onSurfaceVariant)
            .textCase(.uppercase)
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.top, Theme.spacingLg)
            .padding(.bottom, Theme.spacingSm)
            .accessibilityAddTraits(.isHeader)
    }
}

struct MtEmptyState: View {
    @Environment(\.mtTheme) private var theme
    var systemImage: String = "tray"
    var message: String = "Nothing here yet"

    var body: some View {
        VStack(spacing: Theme.spacingSm) {
            Image(systemName: systemImage)
                .font(.largeTitle)
                .foregroundStyle(theme.onSurfaceVariant)
            Text(message)
                .foregroundStyle(theme.onSurfaceVariant)
                .multilineTextAlignment(.center)
        }
        .frame(maxWidth: .infinity)
        .padding(Theme.spacingLg)
        .accessibilityElement(children: .combine)
    }
}

extension View {
    func mtTextField(isError: Bool = false) -> some View {
        modifier(MtTextFieldModifier(isError: isError))
    }

    func mtElevation(_ level: Double) -> some View {
        shadow(
            color: Color.black.opacity(level > 0 ? 0.18 : 0),
            radius: CGFloat(level * 1.5),
            x: 0,
            y: CGFloat(level * 0.5)
        )
    }
}
"""
}
