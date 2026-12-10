import SwiftUI

extension Color {
    /// Màu từ số ARGB 0xAARRGGBB.
    init(argb: UInt32) {
        let a = Double((argb >> 24) & 0xFF) / 255
        let r = Double((argb >> 16) & 0xFF) / 255
        let g = Double((argb >> 8) & 0xFF) / 255
        let b = Double(argb & 0xFF) / 255
        self.init(.sRGB, red: r, green: g, blue: b, opacity: a)
    }
}

private struct EffectsAnimatedKey: EnvironmentKey {
    static let defaultValue = true
}

extension EnvironmentValues {
    /// Tắt cho thumbnail trong app để khỏi chạy hoạt ảnh hàng loạt.
    var effectsAnimated: Bool {
        get { self[EffectsAnimatedKey.self] }
        set { self[EffectsAnimatedKey.self] = newValue }
    }
}

/// Màu cầu vồng theo vị trí t (vòng lặp).
func rainbowColor(_ t: Double) -> Color {
    Color(hue: t - floor(t), saturation: 0.85, brightness: 1)
}

/// Cấp pha 0..1 chạy liên tục (8 giây một vòng) cho hiệu ứng động, chỉ khi cần để tiết kiệm pin.
struct EffectPhase<Content: View>: View {
    @Environment(\.effectsAnimated) private var animated
    let content: (Double) -> Content

    var body: some View {
        if animated {
            TimelineView(.animation(minimumInterval: 1.0 / 15.0)) { ctx in
                content((ctx.date.timeIntervalSinceReferenceDate / 8).truncatingRemainder(dividingBy: 1))
            }
        } else {
            content(0)
        }
    }
}

func keyCornerRadius(_ theme: KeyboardTheme) -> CGFloat {
    switch theme.keyShape {
    case .flat: return 6
    case .rounded: return 8
    case .mechanical: return 6
    }
}

/// Màu chữ của phím: theme PRESS_BADGE đổi màu theo cột.
func keyTextColorFor(_ theme: KeyboardTheme, col: Double, function: Bool) -> Color {
    let accents = theme.accentColors
    if theme.effect == .pressBadge && accents.count > 1 && !function {
        let i = min(max(Int(col * Double(accents.count)), 0), accents.count - 1)
        return Color(argb: accents[i])
    }
    return Color(argb: theme.keyTextColor)
}

/// Nền gradient của theme, kèm khói chuyển động cho theme SMOKE (xấp xỉ).
struct ThemeBackground: View {
    let theme: KeyboardTheme

    var body: some View {
        let colors = theme.backgroundColors.map { Color(argb: $0) }
        ZStack {
            LinearGradient(colors: colors.count == 1 ? [colors[0], colors[0]] : colors, startPoint: .top, endPoint: .bottom)
            if theme.effect == .smoke && !theme.accentColors.isEmpty {
                EffectPhase { phase in
                    SmokeLayer(accents: theme.accentColors, phase: phase)
                }
                .allowsHitTesting(false)
            }
        }
    }
}

private struct SmokeLayer: View {
    let accents: [UInt32]
    let phase: Double

    var body: some View {
        Canvas { context, size in
            for (i, argb) in accents.enumerated() {
                let fi = Double(i)
                let cx = size.width * ((fi * 0.37 + phase * (0.6 + fi * 0.2)).truncatingRemainder(dividingBy: 1))
                let cy = size.height * (0.25 + 0.25 * fi)
                let r = size.width * 0.38
                let color = Color(argb: argb)
                context.fill(
                    Path(ellipseIn: CGRect(x: cx - r, y: cy - r, width: 2 * r, height: 2 * r)),
                    with: .radialGradient(
                        Gradient(colors: [color.opacity(0.35), color.opacity(0)]),
                        center: CGPoint(x: cx, y: cy), startRadius: 0, endRadius: r
                    )
                )
            }
        }
    }
}

/// Nền, viền, ánh sáng của một phím theo theme; [col] là vị trí ngang trong hàng (0..1).
struct KeyBackground: View {
    let theme: KeyboardTheme
    let pressed: Bool
    let function: Bool
    var highlighted = false
    let col: Double

    var body: some View {
        let shape = RoundedRectangle(cornerRadius: keyCornerRadius(theme), style: .continuous)
        ZStack {
            fill
            effectOverlay(shape)
            if theme.keyShape == .mechanical {
                // Mép dưới tối tạo cảm giác phím cơ.
                VStack(spacing: 0) {
                    Spacer(minLength: 0)
                    RoundedRectangle(cornerRadius: 3).fill(Color.black.opacity(0.35)).frame(height: 3)
                }
            }
        }
        .clipShape(shape)
    }

    @ViewBuilder private var fill: some View {
        let accents = theme.accentColors
        if highlighted {
            Color(argb: theme.keyTextColor)
        } else if pressed && theme.effect == .pressBadge && !accents.isEmpty {
            LinearGradient(
                colors: [Color(argb: accents[0]), Color(argb: accents.count > 1 ? accents[1] : accents[0])],
                startPoint: .topLeading, endPoint: .bottomTrailing
            )
        } else if pressed {
            Color(argb: theme.keyPressedColor)
        } else if function {
            Color(argb: theme.functionKeyColor)
        } else {
            Color(argb: theme.keyColor)
        }
    }

    @ViewBuilder private func effectOverlay(_ shape: RoundedRectangle) -> some View {
        let accents = theme.accentColors
        switch theme.effect {
        case .keyGlow where !accents.isEmpty:
            let c = Color(argb: accents[min(max(Int(col * Double(accents.count)), 0), accents.count - 1)])
            ZStack {
                RadialGradient(colors: [c.opacity(0.22), Color.clear], center: .center, startRadius: 0, endRadius: 30)
                shape.strokeBorder(c.opacity(0.9), lineWidth: 1.5)
            }
        case .rgbBorder:
            EffectPhase { phase in
                shape.strokeBorder(rainbowColor(col + phase), lineWidth: 2)
            }
        default:
            EmptyView()
        }
    }
}
