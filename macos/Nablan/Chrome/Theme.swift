import SwiftUI

enum Paper {
    static let stage = Color(red: 242 / 255, green: 239 / 255, blue: 230 / 255)
    static let sheet = Color(red: 237 / 255, green: 237 / 255, blue: 237 / 255)
    static let card = Color.white
    static let ink = Color(red: 35 / 255, green: 35 / 255, blue: 35 / 255)
    static let intro = Color(red: 16 / 255, green: 16 / 255, blue: 16 / 255)
    static let muted = Color(red: 98 / 255, green: 98 / 255, blue: 98 / 255)
    static let line = Color(red: 222 / 255, green: 222 / 255, blue: 222 / 255)
    static let quiet = Color(red: 250 / 255, green: 250 / 255, blue: 250 / 255)

    static func serif(_ size: CGFloat) -> Font {
        .custom("Georgia", size: size)
    }
}

struct FillButton: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(.system(size: 14, weight: .medium))
            .foregroundStyle(Color.white)
            .padding(.horizontal, 16)
            .frame(minHeight: 40)
            .background(configuration.isPressed ? Color(white: 0.22) : Paper.intro)
    }
}

struct LineButton: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .font(.system(size: 14, weight: .medium))
            .foregroundStyle(Paper.ink)
            .padding(.horizontal, 16)
            .frame(minHeight: 40)
            .background(configuration.isPressed ? Paper.sheet : Color.white)
            .overlay(Rectangle().strokeBorder(Color(red: 199 / 255, green: 199 / 255, blue: 199 / 255), lineWidth: 1))
    }
}

struct PaperField: View {
    let label: String
    @Binding var text: String
    var secure = false

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(label)
                .font(.system(size: 13))
                .foregroundStyle(Paper.muted)
            Group {
                if secure {
                    SecureField("", text: $text)
                } else {
                    TextField("", text: $text)
                }
            }
            .textFieldStyle(.plain)
            .font(.system(size: 15))
            .padding(.horizontal, 12)
            .frame(height: 42)
            .background(Paper.quiet)
            .overlay(Rectangle().strokeBorder(Color(red: 200 / 255, green: 200 / 255, blue: 200 / 255), lineWidth: 1))
        }
    }
}

struct SectionTitle: View {
    let kicker: String
    let title: String
    var detail: String?

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(kicker)
                .font(.system(size: 12, weight: .semibold))
                .tracking(1.6)
                .foregroundStyle(Paper.muted)
            Text(title)
                .font(Paper.serif(40))
                .foregroundStyle(Paper.ink)
            if let detail {
                Text(detail)
                    .font(.system(size: 15))
                    .foregroundStyle(Paper.muted)
                    .fixedSize(horizontal: false, vertical: true)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}

struct StatusLine: View {
    let text: String

    var body: some View {
        Text(text)
            .font(.system(size: 12, weight: .medium))
            .tracking(0.4)
            .foregroundStyle(Paper.ink)
            .padding(.horizontal, 8)
            .padding(.vertical, 4)
            .overlay(Rectangle().strokeBorder(Paper.ink, lineWidth: 1))
    }
}
